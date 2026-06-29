package com.sancasite.pneumotrack

import android.app.Application
import com.sancasite.pneumotrack.notification.ResultNotifier

class PneumoApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        ResultNotifier.ensureChannel(this)
    }
}
