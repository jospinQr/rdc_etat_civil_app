package org.megamind.rdc_etat_civil_app.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import org.megamind.rdc_etat_civil_app.data.local.dao.ProvinceDao
import org.megamind.rdc_etat_civil_app.data.local.entity.ProvinceEntity


@Database(
    entities = [ProvinceEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun provinceDao(): ProvinceDao
}