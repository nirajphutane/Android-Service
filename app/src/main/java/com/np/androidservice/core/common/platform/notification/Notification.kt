package com.np.androidservice.core.common.platform.notification

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class Notification @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val channelName = "My Channel"
    private val channelId = "1"

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun create(title: String, message: String, ongoing: Boolean = false): android.app.Notification = NotificationCompat.Builder(context, channelId)
        .setContentTitle(title)
        .setContentText(message)
        .setSmallIcon(android.R.mipmap.sym_def_app_icon)
        .setOnlyAlertOnce(true)
        .setOngoing(ongoing)
        .build()

    fun createAndNotify(id: Int, title: String, message: String, ongoing: Boolean = false) = notificationManager.notify(id, create(title, message, ongoing))
}