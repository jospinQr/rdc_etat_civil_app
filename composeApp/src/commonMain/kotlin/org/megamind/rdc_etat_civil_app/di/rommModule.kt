package org.megamind.rdc_etat_civil_app.di

import org.koin.core.annotation.Module
import org.koin.core.annotation.Single
import org.koin.dsl.module
import org.megamind.rdc_etat_civil_app.data.local.dao.ProvinceDao
import org.megamind.rdc_etat_civil_app.data.local.db.AppDatabase
import org.megamind.rdc_etat_civil_app.data.local.db.createDatabase

val databaseModule = module {
    single<AppDatabase> { createDatabase() }
    single<ProvinceDao> { get<AppDatabase>().provinceDao() }
}