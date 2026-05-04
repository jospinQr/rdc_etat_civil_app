package org.megamind.rdc_etat_civil_app.utilis

import android.content.Context


object ContextProvider {
    lateinit var appContext: Context
        private set

    fun init(context: Context) {
        appContext = context.applicationContext
    }
}
