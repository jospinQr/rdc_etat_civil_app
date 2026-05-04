package org.megamind.rdc_etat_civil_app.data.local.db

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import java.io.File

actual fun createDatabase(): AppDatabase {
    val dbPath = File(System.getProperty("user.home"), ".rdc_etat_civil/rdc_etat_civil.db")
    dbPath.parentFile?.mkdirs()
    return Room.databaseBuilder<AppDatabase>(
        name = dbPath.absolutePath
    )
        .setDriver(BundledSQLiteDriver())
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()
}