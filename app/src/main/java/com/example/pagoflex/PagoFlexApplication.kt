package com.example.pagoflex

import android.app.Application

class PagoFlexApplication : Application() {
    companion object {
        lateinit var instance: PagoFlexApplication
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}