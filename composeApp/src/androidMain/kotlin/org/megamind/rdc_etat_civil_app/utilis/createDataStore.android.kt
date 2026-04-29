package org.megamind.rdc_etat_civil_app.utilis

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences

actual object AppDataStore {
    actual val dataStore: DataStore<Preferences>
        get() = TODO("Not yet implemented")

    actual fun createDataStore(): DataStore<Preferences> {
        TODO("Not yet implemented")
    }
}