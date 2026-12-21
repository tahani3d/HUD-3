package com.tahani3d.hud3

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class NavNotificationListener : NotificationListenerService() {
    private val supportedPackages = setOf(
        "com.google.android.apps.maps",
        "com.baladmaps",
        "org.rajman.neshan.traffic.tehran.navigator"
    )

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null || !supportedPackages.contains(sbn.packageName)) return
        val extras = sbn.notification.extras
        val values = arrayListOf<String>()
        extras.getCharSequence("android.title")?.let { values.add(it.toString()) }
        extras.getCharSequence("android.text")?.let { values.add(it.toString()) }
        extras.getCharSequence("android.bigText")?.let { values.add(it.toString()) }
        extras.getCharSequenceArray("android.textLines")?.forEach { values.add(it.toString()) }
        NavState.updateNotification(values, sbn.packageName)
    }
}
