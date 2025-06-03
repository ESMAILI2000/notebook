package com.medatisco.atisel.ui.Application

import android.app.admin.DeviceAdminReceiver
import android.content.ComponentName
import android.content.Context

class MyDeviceAdminReceiver : DeviceAdminReceiver() {
    companion object {
        fun getComponentName(context: Context): ComponentName {
            return ComponentName(context.applicationContext, MyDeviceAdminReceiver::class.java)
        }
    }
//    adb devices
//    adb push C:\Users\NP\Desktop\Android\white.png /sdcard/Download/white.png
//    adb install -t -r C:\Users\NP\Desktop\android\app-debug.apk
//    adb shell dpm set-device-owner com.medatisco.atisel/.ui.Application.MyDeviceAdminReceiver
}