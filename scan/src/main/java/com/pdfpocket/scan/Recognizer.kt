package com.pdfpocket.scan

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.googlecode.tesseract.android.TessBaseAPI
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * English via ML Kit, Arabic via on-device Tesseract with bundled ara.traineddata.
 * All heavy work (decode, ML Kit, Tesseract) runs on a single background worker;
 * results are delivered on the main thread. One in-flight OCR is enforced.
 */
object Recognizer {
    private val worker = Executors.newSingleThreadExecutor { Thread(it, "pdfpocket-ocr") }
    private val main = Handler(Looper.getMainLooper())
    private val inflight = AtomicBoolean(false)

    fun recognize(context: Context, jpeg: ByteArray, onResult: (String) -> Unit) {
        if (!inflight.compareAndSet(false, true)) {
            main.post { onResult("OCR already running - try again in a moment") }
            return
        }
        worker.execute {
            val bitmap = try {
                BitmapFactory.decodeByteArray(jpeg, 0, jpeg.size)
            } catch (e: Exception) {
                null
            }
            if (bitmap == null) {
                finish("OCR failed: image could not be decoded", null, onResult)
                return@execute
            }
            val recognizer: TextRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            recognizer.process(InputImage.fromBitmap(bitmap, 0))
                .addOnSuccessListener { latin ->
                    // Callback arrives on a background executor in practice, but never rely on
                    // it: the heavy Arabic pass runs on our own worker regardless.
                    worker.execute {
                        val arabic = runCatching { arabicText(context, bitmap) }
                            .onFailure { android.util.Log.e("PDFPocketOcr", "arabic failed", it) }
                            .getOrDefault("")
                        val parts = listOf(latin.text, arabic)
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                            .distinct()
                        recognizer.close()
                        finish(parts.joinToString("\n").ifBlank { "No text found" }, bitmap, onResult)
                    }
                }
                .addOnFailureListener { error ->
                    worker.execute {
                        val arabic = runCatching { arabicText(context, bitmap) }
                            .onFailure { android.util.Log.e("PDFPocketOcr", "arabic failed", it) }
                            .getOrDefault("")
                        recognizer.close()
                        finish(arabic.ifBlank { "OCR failed: ${error.message}" }, bitmap, onResult)
                    }
                }
        }
    }

    private fun finish(text: String, bitmap: Bitmap?, onResult: (String) -> Unit) {
        main.post {
            runCatching { onResult(text) }
            if (bitmap != null && !bitmap.isRecycled) bitmap.recycle()
            inflight.set(false)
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
