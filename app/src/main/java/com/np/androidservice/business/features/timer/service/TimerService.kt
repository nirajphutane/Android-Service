package com.np.androidservice.business.features.timer.service

import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.np.androidservice.core.common.platform.notification.Notification
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class TimerService: LifecycleService() {

    private val id = 2
    private val title = "Timer"
    private var job: Job? = null

    @Inject
    lateinit var notification: Notification

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        startForegroundService()

        intent?.run {
            job?.cancel()
            job = lifecycleScope.launch {
                counter(
                    getIntExtra("Limit", 0),
                    getLongExtra("Delay", 1000)
                ).collect { count ->
                    notification.createAndNotify(id, title, "$count")
                }
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        job = null
        super.onDestroy()
    }

    private fun startForegroundService() = notification.create(title, "Initialize").run {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(id, this, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(id, this)
        }
    }

    private fun counter(limit: Int, delayMillis: Long): Flow<Int> = flow {
        var count = limit
        while (count > 0) {
            emit(count--)
            delay(delayMillis)
        }
        stopSelf()
    }
}