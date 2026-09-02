package org.megamind.rdc_etat_civil_app.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import org.megamind.rdc_etat_civil_app.data.local.dao.CertificatNaissanceDao
import org.megamind.rdc_etat_civil_app.data.local.dao.EtablissementSanteDao
import org.megamind.rdc_etat_civil_app.data.local.dao.PersonneDao
import org.megamind.rdc_etat_civil_app.data.local.dao.TerritoireDao
import org.megamind.rdc_etat_civil_app.data.local.entity.CertificatNaissanceEntity
import org.megamind.rdc_etat_civil_app.data.local.entity.CommuneEntity
import org.megamind.rdc_etat_civil_app.data.local.entity.EntiteEntity
import org.megamind.rdc_etat_civil_app.data.local.entity.EtablissementSanteEntity
import org.megamind.rdc_etat_civil_app.data.local.entity.PersonneEntity
import org.megamind.rdc_etat_civil_app.data.local.entity.ProvinceEntity


@Database(
    entities = [
        ProvinceEntity::class,
        EntiteEntity::class,
        CommuneEntity::class,
        PersonneEntity::class,
        EtablissementSanteEntity::class,
        CertificatNaissanceEntity::class
    ],
    version = 4,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun provinceDao(): TerritoireDao
    abstract fun certificatNaissanceDao(): CertificatNaissanceDao
    abstract fun personneDao(): PersonneDao
    abstract fun etablissementSanteDao(): EtablissementSanteDao
}
