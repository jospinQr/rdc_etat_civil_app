package org.megamind.rdc_etat_civil_app.data.repositoryImp

import org.megamind.rdc_etat_civil_app.data.remote.service.ExcelReportService
import org.megamind.rdc_etat_civil_app.domain.repository.ExcelReportRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

class ExcelReportRepositoryImp(
    private val service: ExcelReportService
) : ExcelReportRepository {

    override suspend fun generateNaissanceRegister(): Result<ByteArray> =
        service.generateNaissanceRegister()

    override suspend fun generateMariageRegister(): Result<ByteArray> =
        service.generateMariageRegister()

    override suspend fun generateDecesRegister(): Result<ByteArray> =
        service.generateDecesRegister()

    override suspend fun generateGlobalRegister(): Result<ByteArray> =
        service.generateGlobalRegister()
}
