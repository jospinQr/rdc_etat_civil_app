package org.megamind.rdc_etat_civil_app

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import org.megamind.rdc_etat_civil_app.di.databaseModule
import org.megamind.rdc_etat_civil_app.di.initKoin
import org.megamind.rdc_etat_civil_app.di.ktorModule
import org.megamind.rdc_etat_civil_app.di.mainModule
import org.megamind.rdc_etat_civil_app.utilis.ContextProvider

class MyApp : Application() {


    override fun onCreate() {
        super.onCreate()
        ContextProvider.init(this)
        initKoin {
            androidContext(this@MyApp)
            modules(mainModule, ktorModule, databaseModule)
        }
    }
}