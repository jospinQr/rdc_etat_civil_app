package org.megamind.rdc_etat_civil_app.domain.use_case.excel

import org.megamind.rdc_etat_civil_app.domain.repository.ExcelReportRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

class GenerateNaissanceReportUseCase(private val repository: ExcelReportRepository) {
    suspend operator fun invoke(): Result<ByteArray> = repository.generateNaissanceRegister()
}

class GenerateMariageReportUseCase(private val repository: ExcelReportRepository) {
    suspend operator fun invoke(): Result<ByteArray> = repository.generateMariageRegister()
}

class GenerateDecesReportUseCase(private val repository: ExcelReportRepository) {
    suspend operator fun invoke(): Result<ByteArray> = repository.generateDecesRegister()
}

class GenerateGlobalReportUseCase(private val repository: ExcelReportRepository) {
    suspend operator fun invoke(): Result<ByteArray> = repository.generateGlobalRegister()
}
