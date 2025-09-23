package com.np.androidservice.core.common.ui.flow

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

context(Fragment)
fun <T> Flow<T>.collectWithLifecycle(
    lifeCycleState: Lifecycle.State = Lifecycle.State.STARTED,
    collector: FlowCollector<T>
) = this@Fragment.run {
    viewLifecycleOwner.lifecycleScope.launch {
        viewLifecycleOwner.repeatOnLifecycle(lifeCycleState) { collect(collector) }
    }
}

context(ComponentActivity)
fun <T> Flow<T>.collectWithLifecycle(
    lifeCycleState: Lifecycle.State = Lifecycle.State.STARTED,
    collector: FlowCollector<T>
) = this@ComponentActivity.run {
    lifecycleScope.launch {
        repeatOnLifecycle(lifeCycleState) { collect(collector) }
    }
}

@Composable
fun <T> Flow<T>.toProduceState(
    initial: T,
    lifecycle: Lifecycle = LocalLifecycleOwner.current.lifecycle,
    lifeCycleState: Lifecycle.State = Lifecycle.State.STARTED,
    context: CoroutineContext = EmptyCoroutineContext
): State<T> = produceState(initial, this, lifecycle, lifeCycleState, context) {
    lifecycle.repeatOnLifecycle(lifeCycleState) {
        withContext(context) {
            this@toProduceState.collect { value = it }
        }
    }
}

@Composable
fun <T> StateFlow<T>.toProduceState(
    lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current,
    lifeCycleState: Lifecycle.State = Lifecycle.State.STARTED,
    context: CoroutineContext = EmptyCoroutineContext
): State<T> {
    val initial = remember(this) { value }
    return produceState(initial, this, lifecycleOwner, lifeCycleState, context) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(lifeCycleState) {
            withContext(context) {
                this@toProduceState.collect{
                    this@produceState.value = it
                }
            }
        }
    }
}

@Composable
fun <T> SharedFlow<T>.toProduceState(
    lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current,
    lifeCycleState: Lifecycle.State = Lifecycle.State.STARTED,
    context: CoroutineContext = EmptyCoroutineContext,
    initial: T
): State<T> = produceState(initial, this, lifecycleOwner, lifeCycleState, context) {
    lifecycleOwner.lifecycle.repeatOnLifecycle(lifeCycleState) {
        withContext(context) {
            this@toProduceState.collect { value ->
                this@produceState.value = value
            }
        }
    }
}

context(ViewModel)
fun <T> Flow<T>.toStateFlow(initialValue: T?): StateFlow<T?> = stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), initialValue)

context(ViewModel)
fun <T> Flow<T>.toNonNullStateFlow(initialValue: T): StateFlow<T> = stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), initialValue)