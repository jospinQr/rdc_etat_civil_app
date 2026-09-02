package org.megamind.rdc_etat_civil_app.utilis

import android.content.Intent
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

actual suspend fun openFile(fileName: String, bytes: ByteArray, mimeType: String?): Result<Unit> {
    return try {
        val context = ContextProvider.appContext
        val file = withContext(Dispatchers.IO) {
            File(context.cacheDir, fileName).apply {
                writeBytes(bytes)
            }
        }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType ?: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        Result.Success(Unit)
    } catch (e: Exception) {
        Result.Error(e)
    }
}
