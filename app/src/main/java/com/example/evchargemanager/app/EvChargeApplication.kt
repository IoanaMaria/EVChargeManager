package com.example.evchargemanager.app

import android.app.Application
import com.example.evchargemanager.app.di.AppContainer

class EvChargeApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        // Created here, not in the constructor: the application context does not exist before onCreate.
        container = AppContainer(this)
    }
}
