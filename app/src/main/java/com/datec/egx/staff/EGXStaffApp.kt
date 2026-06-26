package com.datec.egx.staff

import android.app.Application
import com.datec.egx.staff.core.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class EGXStaffApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@EGXStaffApp)
            modules(appModule)
        }
    }
}
