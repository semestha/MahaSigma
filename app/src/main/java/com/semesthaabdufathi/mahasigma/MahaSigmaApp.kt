package com.semesthaabdufathi.mahasigma

import android.app.Application
import com.semesthaabdufathi.mahasigma.di.AppContainer

class MahaSigmaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer()
    }
}