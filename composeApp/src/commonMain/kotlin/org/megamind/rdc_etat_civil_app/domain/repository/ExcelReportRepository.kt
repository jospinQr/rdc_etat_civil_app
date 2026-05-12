package org.megamind.rdc_etat_civil_app.domain.repository

import org.megamind.rdc_etat_civil_app.utilis.Result

interface ExcelReportRepository {
    suspend fun generateNaissanceRegister(): Result<ByteArray>
    suspend fun generateMariageRegister(): Result<ByteArray>
    suspend fun generateDecesRegister(): Result<ByteArray>
    suspend fun generateGlobalRegister(): Result<ByteArray>
}
