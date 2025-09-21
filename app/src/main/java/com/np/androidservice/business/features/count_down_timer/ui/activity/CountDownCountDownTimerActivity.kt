package com.np.androidservice.business.features.count_down_timer.ui.activity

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
import com.np.androidservice.business.features.count_down_timer.ui.activity.base.AbstractCountDownTimerLifecycleEventActivity
import com.np.androidservice.business.features.count_down_timer.ui.viewmodel.CountDownTimerViewModel
import com.np.androidservice.core.common.ui.flow.collectWithLifecycle
import com.np.androidservice.core.common.ui.flow.toProduceState
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CountDownCountDownTimerActivity: AbstractCountDownTimerLifecycleEventActivity() {

    private val viewModel: CountDownTimerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.actions.collectWithLifecycle(this) {
            when(it) {
                CountDownTimerViewModel.Actions.Initial -> Unit
                is CountDownTimerViewModel.Actions.Start -> startCountDownService(it.limit)
                CountDownTimerViewModel.Actions.Stop -> stopCountDownService()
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
            val actions by actions.toProduceState(CountDownTimerViewModel.Actions.Initial)
            val uiState by uiState.toProduceState()

            Text("$uiState")

            Button(onClick = { increaseLimit() }) {
                Text("++5 Seconds")
            }

            if (actions is CountDownTimerViewModel.Actions.Initial) {
                Button(onClick = { start() }) {
                    Text("Start")
                }
            } else {
                Button(onClick = { stop() }) {
                    Text("Stop & Reset")
                }
            }
        }
    }

    private fun startCountDownService(limit: Int) = countDownServiceManager.startAndBind(Bundle().apply { putInt("Limit", limit) })

    private fun stopCountDownService() = countDownServiceManager.unbindAndStop()
}

