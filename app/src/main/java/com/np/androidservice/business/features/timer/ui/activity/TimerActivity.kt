package com.np.androidservice.business.features.timer.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.np.androidservice.business.features.timer.service.TimerService
import com.np.androidservice.business.features.timer.ui.viewmodel.TimerViewModel
import com.np.androidservice.core.common.ui.activity.base.AbstractAppActivity
import com.np.androidservice.core.common.ui.flow.collectWithLifecycle
import com.np.androidservice.core.common.ui.flow.toProduceState
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class TimerActivity: AbstractAppActivity() {

    private val viewModel: TimerViewModel by viewModels()
    private lateinit var timerServiceIntent: Intent

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        timerServiceIntent = Intent(this, TimerService::class.java)

        viewModel.actions.collectWithLifecycle(this) {
            when(it) {
                is TimerViewModel.Action.Start -> startCountDownService(it.limit)
                TimerViewModel.Action.Stop -> stopCountDownService()
            }
        }
    }

    @Composable
    override fun View() = viewModel.run {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val uiState by uiState.toProduceState()
            Button(
                onClick = { increaseLimit() }
            ) {
                Text("$uiState + 5sec")
            }

            Button(onClick = { start() }) {
                Text("Start")
            }

            Button(onClick = { stop() }) {
                Text("Stop & Reset")
            }
        }
    }

    private fun startCountDownService(limit: Int) = startForegroundService(
        timerServiceIntent.apply {
            putExtras(Bundle().apply { putInt("Limit", limit) })
        }
    )

    private fun stopCountDownService() = stopService(timerServiceIntent)
}