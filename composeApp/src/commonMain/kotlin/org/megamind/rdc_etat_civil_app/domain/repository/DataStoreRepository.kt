package org.megamind.rdc_etat_civil_app.domain.repository

import kotlinx.coroutines.flow.Flow

interface DataStoreRepository {
    suspend fun saveToken(token: String)
    val Token: Flow<String?>

    suspend fun clearToken()
}