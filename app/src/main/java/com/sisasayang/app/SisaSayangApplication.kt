package com.sisasayang.app

import android.app.Application
import com.sisasayang.app.di.AppContainer
import com.sisasayang.app.di.DefaultAppContainer

class SisaSayangApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
