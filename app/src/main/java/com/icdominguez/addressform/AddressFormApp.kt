package com.icdominguez.addressform

import android.app.Application
import com.icdominguez.addressform.di.AppModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class AddressFormApp: Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@AddressFormApp)
            modules(
                AppModule
            )
        }
    }
}