package com.pdfpocket.app

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pdfpocket.pdf.PdfRepository
import com.pdfpocket.pdf.PdfUiState
import com.pdfpocket.pdf.PdfViewModel
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream
import java.io.File

@RunWith(AndroidJUnit4::class)
class OpenDocumentTest {
    @Test
    fun openDocumentRegistersUriAndEncryptedPdfCanBeUnlocked() {
        runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = PdfRepository(context)
        val plain = PDDocument().use { doc ->
            repeat(2) { doc.addPage(PDPage()) }
            ByteArrayOutputStream().use { out -> doc.save(out); out.toByteArray() }
        }
        val protected = repo.protect(plain, "secret")
        val file = File(context.cacheDir, "open-document-test.pdf")
        file.writeBytes(protected)

        val vm = PdfViewModel(context.applicationContext as Application)
        vm.openDocument(Uri.fromFile(file))
        val opened = waitFor(vm) { it.files.size == 1 && it.needsPassword }
        assertEquals(1, opened.files.size)
        assertTrue(opened.needsPassword)

        vm.unlockAndOpen("secret")
        val unlocked = waitFor(vm) { !it.needsPassword && it.viewPath != null }
        assertNotNull(unlocked.viewPath)
        assertEquals(2, unlocked.pageCount)
        vm.dispose()
            file.delete()
        }
    }

    private suspend fun waitFor(vm: PdfViewModel, predicate: (PdfUiState) -> Boolean): PdfUiState {
        repeat(50) {
            val state = vm.state.first()
            if (predicate(state)) return state
            delay(100)
        }
        throw AssertionError("condition not met")
    }
}
