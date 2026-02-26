package com.uriolus.agenda2agenda

import android.app.Application
import com.uriolus.agenda2agenda.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class AgendaApp : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@AgendaApp)
            modules(appModule)
        }
    }
}
