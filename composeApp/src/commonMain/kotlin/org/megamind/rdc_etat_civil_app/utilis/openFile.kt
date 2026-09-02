package org.megamind.rdc_etat_civil_app.utilis

expect suspend fun openFile(
    fileName: String,
    bytes: ByteArray,
    mimeType: String? = null
): Result<Unit>
