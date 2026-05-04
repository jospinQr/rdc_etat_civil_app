package org.megamind.rdc_etat_civil_app.data.local.db

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import org.megamind.rdc_etat_civil_app.utilis.ContextProvider

actual fun createDatabase(): AppDatabase =
    Room.databaseBuilder(
        ContextProvider.appContext,
        AppDatabase::class.java,
        "rdc_etat_civil.db"
    )
        .setDriver(BundledSQLiteDriver())
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()