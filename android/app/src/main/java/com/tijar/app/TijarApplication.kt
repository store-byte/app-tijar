package com.tijar.app

import android.app.Application
import com.tijar.app.core.config.AppContainer

class TijarApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
