package com.example.evchargemanager.app

import android.app.Application
import com.example.evchargemanager.app.di.AppContainer

class EvChargeApplication : Application() {
    val container = AppContainer()
}