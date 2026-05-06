package org.megamind.rdc_etat_civil_app.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import org.megamind.rdc_etat_civil_app.data.local.dao.TerritoireDao
import org.megamind.rdc_etat_civil_app.data.local.entity.CommuneEntite
import org.megamind.rdc_etat_civil_app.data.local.entity.EntiteEntity
import org.megamind.rdc_etat_civil_app.data.local.entity.ProvinceEntity


@Database(
    entities = [ProvinceEntity::class, EntiteEntity::class, CommuneEntite::class],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun provinceDao(): TerritoireDao
}
