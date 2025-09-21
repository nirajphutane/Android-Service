package com.np.androidservice.business.features.count_down_timer.service

import android.content.Intent
import androidx.lifecycle.lifecycleScope
import com.np.androidservice.core.common.platform.notification.Notification
import com.np.androidservice.core.common.services.base.AbstractBoundService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class CountDownTimerService: AbstractBoundService<CountDownTimerService>() {

    private val id = 3
    private val title = "Timer"
    private var job: Job? = null
    private val _timer = MutableStateFlow(1)
    val timer = _timer.asStateFlow()

    @Inject
    lateinit var notification: Notification

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        startForegroundService(id, notification.create(title, "Initialize"))
        intent?.run {
            job?.cancel()
            markRunning(true)
            job = lifecycleScope.launch {
                counter(
                    getIntExtra("Limit", 0),
                    getLongExtra("Delay", 1000)
                ).collect { count ->
                    _timer.value = count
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

    private fun counter(limit: Int, delayMillis: Long): Flow<Int> = flow {
        var count = limit
        while (count >= 0) {
            emit(count--)
            delay(delayMillis)
        }
        stop()
    }

//    private fun counter(limit: Int, delayMillis: Long): Flow<Int> = callbackFlow {
//        var count = limit
//        val job = launch {
//            while (count >= 0 && isActive) {
//                AppLogs.debugLog("$count --> $isActive")
//                trySend(count--)
//                delay(delayMillis)
//            }
//            close()
//        }
//        awaitClose {
//            job.cancel()
//            stopSelf()
//        }
//    }
}