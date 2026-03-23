package com.example.auto_bridge

import android.app.Application
import androidx.appfunctions.service.AppFunctionConfiguration

class AutoBridgeApplication : Application(), AppFunctionConfiguration.Provider {
    override val appFunctionConfiguration: AppFunctionConfiguration
        get() = AppFunctionConfiguration.Builder().build()
}
