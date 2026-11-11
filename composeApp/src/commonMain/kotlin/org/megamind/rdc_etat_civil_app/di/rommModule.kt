package org.megamind.rdc_etat_civil_app.di

import org.koin.dsl.module
import org.megamind.rdc_etat_civil_app.data.local.dao.CertificatNaissanceDao
import org.megamind.rdc_etat_civil_app.data.local.dao.EtablissementSanteDao
import org.megamind.rdc_etat_civil_app.data.local.dao.TerritoireDao
import org.megamind.rdc_etat_civil_app.data.local.db.AppDatabase
import org.megamind.rdc_etat_civil_app.data.local.db.createDatabase

val databaseModule = module {
    single<AppDatabase> { createDatabase() }
    single<TerritoireDao> { get<AppDatabase>().provinceDao() }
    single<CertificatNaissanceDao> { get<AppDatabase>().certificatNaissanceDao() }
    single<EtablissementSanteDao> { get<AppDatabase>().etablissementSanteDao() }
}
