package com.pangora.app

import android.app.Application
import com.pangora.app.core.di.AppContainer
import com.pangora.app.core.notification.MealReminderScheduler

class PangoraApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        MealReminderScheduler.ensureChannel(this)
    }
}
