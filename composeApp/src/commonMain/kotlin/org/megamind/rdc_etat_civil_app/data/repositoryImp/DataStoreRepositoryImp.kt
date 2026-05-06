package org.megamind.rdc_etat_civil_app.data.repositoryImp

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.megamind.rdc_etat_civil_app.domain.repository.DataStoreRepository
import org.megamind.rdc_etat_civil_app.utilis.AppDataStore.dataStore

class DataStoreRepositoryImp : DataStoreRepository {

    override suspend fun saveToken(token: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.TOKEN] = token

        }
    }

    override val Token: Flow<String?> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.TOKEN]
        }

    override suspend fun clearToken() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }

}


object PreferencesKeys {
    val TOKEN = stringPreferencesKey("token")

}