package org.megamind.rdc_etat_civil_app.utilis

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import java.io.File

actual object AppDataStore {
    actual val dataStore: DataStore<Preferences> by lazy {
        createDataStore()
    }

    actual fun createDataStore(): DataStore<Preferences> {
        return createDataStore(producePath = {
            val dir = File(System.getProperty("user.home"), ".rdc_etat_civil_app")
            dir.mkdirs() // créer le dossier si inexistant
            File(dir, dataStoreFileName).absolutePath
        })
    }
}