package org.megamind.rdc_etat_civil_app.utilis

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.FileStorage

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesSerializer
import org.koin.core.context.KoinContext
import org.koin.mp.KoinPlatformTools


actual object AppDataStore {


    actual val dataStore: DataStore<Preferences> by lazy {
        createDataStore()
    }

    actual fun createDataStore(): DataStore<Preferences> {

        return createDataStore(
            producePath = {
                ContextProvider.appContext.filesDir.resolve(dataStoreFileName).absolutePath
            }
        )


    }
}