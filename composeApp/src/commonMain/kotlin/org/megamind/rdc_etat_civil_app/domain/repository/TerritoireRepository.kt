package org.megamind.rdc_etat_civil_app.domain.repository

import kotlinx.coroutines.flow.Flow
import org.megamind.rdc_etat_civil_app.domain.model.Commune
import org.megamind.rdc_etat_civil_app.domain.model.Entite
import org.megamind.rdc_etat_civil_app.domain.model.Province
import org.megamind.rdc_etat_civil_app.utilis.Result

interface TerritoireRepository {

    suspend fun getAllProvinceFromServer(): Result<List<Province>>

    fun getProvinceByIdFormLocal(id: Long): Flow<Province?>


   suspend fun getAllEntiteFromServer(): Result<List<Entite>>

    fun getEntiteByIdFromLocal(id: Long): Flow<Entite?>


   suspend fun getAllCommuneFromServer(): Result<List<Commune>>

    fun getCommuneByIdFromLocal(id: Long): Flow<Commune?>

    suspend fun hasProvincesInLocal(): Boolean
    suspend fun hasEntitesInLocal(): Boolean
    suspend fun hasCommunesInLocal(): Boolean


}
