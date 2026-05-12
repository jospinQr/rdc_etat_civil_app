package org.megamind.rdc_etat_civil_app.utilis

import java.awt.Desktop
import java.io.File

actual fun openFile(fileName: String, bytes: ByteArray, mimeType: String?) {
    runCatching {
        val file = File(System.getProperty("java.io.tmpdir"), fileName)
        file.writeBytes(bytes)
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().open(file)
        }
    }
}