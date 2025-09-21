package com.np.androidservice.core.common.services.base

import android.content.pm.ServiceInfo
import android.os.Build
import androidx.lifecycle.LifecycleService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

abstract class AbstractBaseLifecycleService: LifecycleService() {

    private val _isRunning = MutableStateFlow(value = false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    protected fun markRunning(running: Boolean) {
        _isRunning.value = running
    }

    protected fun startForegroundService(id: Int, notification: android.app.Notification) = notification.run {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(id, this, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(id, this)
        }
    }

    protected fun stop() {
        markRunning(false)
        stopSelf()
    }
}
