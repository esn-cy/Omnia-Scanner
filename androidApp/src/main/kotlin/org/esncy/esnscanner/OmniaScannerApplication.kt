package org.esncy.esnscanner

import android.app.Application
import qrgenerator.AppContext

class OmniaScannerApplication : Application() {
    companion object {
        lateinit var INSTANCE: OmniaScannerApplication
    }

    override fun onCreate() {
        super.onCreate()
        INSTANCE = this
        AppContext.apply { set(applicationContext) }
    }
}