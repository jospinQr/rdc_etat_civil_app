package org.megamind.rdc_etat_civil_app.utilis

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.awt.Desktop
import java.io.File

actual suspend fun openFile(fileName: String, bytes: ByteArray, mimeType: String?): Result<Unit> {
    return try {
        val file = withContext(Dispatchers.IO) {
            File(System.getProperty("java.io.tmpdir"), fileName).apply {
                writeBytes(bytes)
            }
        }
        if (!Desktop.isDesktopSupported()) {
            return Result.Error(IllegalStateException("Desktop n'est pas supporte sur cette plateforme."))
        }
        Desktop.getDesktop().open(file)
        Result.Success(Unit)
    } catch (e: Exception) {
        Result.Error(e)
    }
}
