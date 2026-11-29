package com.pdfpocket.scan

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.googlecode.tesseract.android.TessBaseAPI
import java.io.File
import java.util.concurrent.Executors

/** English via ML Kit, Arabic via on-device Tesseract with bundled ara.traineddata. */
object Recognizer {
    private val worker = Executors.newSingleThreadExecutor { Thread(it, "pdfpocket-ocr") }
    private val main = Handler(Looper.getMainLooper())

    fun recognize(context: Context, jpeg: ByteArray, onResult: (String) -> Unit) {
        val bitmap = BitmapFactory.decodeByteArray(jpeg, 0, jpeg.size)
        if (bitmap == null) {
            onResult("OCR failed: image could not be decoded")
            return
        }
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        recognizer.process(InputImage.fromBitmap(bitmap, 0))
            .addOnSuccessListener { latin ->
                worker.execute {
                    val arabic = runCatching { arabicText(context, bitmap) }
                        .onFailure { android.util.Log.e("PDFPocketOcr", "arabic failed", it) }
                        .getOrDefault("")
                    val parts = listOf(latin.text, arabic)
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .distinct()
                    deliver(parts.joinToString("\n").ifBlank { "No text found" }, bitmap, onResult)
                }
            }
            .addOnFailureListener { error ->
                worker.execute {
                    val arabic = runCatching { arabicText(context, bitmap) }
                        .onFailure { android.util.Log.e("PDFPocketOcr", "arabic failed", it) }
                        .getOrDefault("")
                    deliver(arabic.ifBlank { "OCR failed: ${error.message}" }, bitmap, onResult)
                }
            }
    }

    private fun deliver(text: String, bitmap: Bitmap, onResult: (String) -> Unit) {
        main.post {
            runCatching { onResult(text) }
            if (!bitmap.isRecycled) bitmap.recycle()
        }
    }

    private fun arabicText(context: Context, bitmap: Bitmap): String {
        val root = File(context.filesDir, "tesseract")
        val tessData = File(root, "tessdata")
        tessData.mkdirs()
        (context.assets.list("tessdata") ?: emptyArray()).forEach { name ->
            val target = File(tessData, name)
            val size = context.assets.open("tessdata/$name").use { it.available() }
            if (!target.exists() || target.length() != size.toLong()) {
                context.assets.open("tessdata/$name").use { input ->
                    target.outputStream().use { output -> input.copyTo(output) }
                }
            }
        }
        val api = TessBaseAPI()
        return try {
            if (!api.init(root.absolutePath, "ara")) return ""
            api.setImage(bitmap)
            api.getUTF8Text() ?: ""
        } finally {
            api.end()
        }
    }
}
