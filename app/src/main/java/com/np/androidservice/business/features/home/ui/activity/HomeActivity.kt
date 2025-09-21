package com.np.androidservice.business.features.home.ui.activity

import android.content.Intent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.np.androidservice.business.features.count_down_timer.ui.activity.CountDownCountDownTimerActivity
import com.np.androidservice.business.features.home.ui.activity.base.AbstractHomeLifecycleEventActivity
import com.np.androidservice.business.features.home.ui.viewmodel.HomeViewModel
import com.np.androidservice.business.features.timer.ui.activity.TimerActivity
import com.np.androidservice.core.common.ui.flow.toProduceState
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeActivity: AbstractHomeLifecycleEventActivity() {

    private val viewModel: HomeViewModel by viewModels()

    @Composable
    override fun View() = viewModel.run {
        val uiState by uiState.toProduceState("Loading...")
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.weight(1F),
                contentAlignment = Alignment.Center
            ) {
                Text(uiState)
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = { startActivity(Intent(this@HomeActivity, TimerActivity::class.java)) }
                ) {
                    Text(text = "Timer")
                }

                Button(
                    modifier = Modifier.weight(1f),
                    onClick = { startActivity(Intent(this@HomeActivity, CountDownCountDownTimerActivity::class.java)) }
                ) {
                    Text(text = "CountDown Timer")
                }
            }
        }
    }
}

