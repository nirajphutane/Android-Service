package com.np.androidservice.business.features.home.service.service

import com.np.androidservice.core.common.services.base.AbstractBoundService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@AndroidEntryPoint
class ClockService: AbstractBoundService<ClockService>() {

    val now = flow {
        val oneSec = 1000L
        delay(oneSec - (System.currentTimeMillis() % oneSec))
        while (true) {
            delay(oneSec)
            emit(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm:ss a")))
        }
    }
}