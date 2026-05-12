package org.megamind.rdc_etat_civil_app.domain.use_case.stat

import org.megamind.rdc_etat_civil_app.domain.model.utils.DernierActe
import org.megamind.rdc_etat_civil_app.domain.repository.StatRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

class GetLastRecordsUseCase(private val respository: StatRepository) {


    suspend operator fun invoke(): Result<List<DernierActe>> = respository.findLastRecord()


}