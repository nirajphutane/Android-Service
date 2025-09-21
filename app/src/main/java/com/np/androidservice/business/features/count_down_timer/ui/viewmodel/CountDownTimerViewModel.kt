package com.np.androidservice.business.features.count_down_timer.ui.viewmodel

import androidx.lifecycle.viewModelScope
import com.np.androidservice.business.features.count_down_timer.service.CountDownTimerService
import com.np.androidservice.core.common.services.ServiceConnectionHandler
import com.np.androidservice.core.common.services.base.AbstractBoundService
import com.np.androidservice.core.common.ui.flow.toStateFlow
import com.np.androidservice.core.common.ui.viewmodel.base.AbstractBaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CountDownTimerViewModel @Inject constructor(
    serviceConnectionHandler: ServiceConnectionHandler<AbstractBoundService<CountDownTimerService>.LocalBinder>
): AbstractBaseViewModel() {

    private val incrementFactor = 5

    private val service: StateFlow<CountDownTimerService?> = serviceConnectionHandler.binderState
        .map { binder -> binder?.getService() }
        .toStateFlow(viewModelScope, null)

    private val timer = service
        .filterNotNull()
        .flatMapLatest { it.timer }

    private val isRunning = MutableStateFlow(false)

    private val _uiState = MutableStateFlow(incrementFactor)
    val uiState = _uiState.asStateFlow()

    private val _actions = MutableSharedFlow<Actions>(extraBufferCapacity = 1)
    val actions = _actions.asSharedFlow()

    init {
        viewModelScope.launch {
            service.filterNotNull()
                .flatMapLatest { it.isRunning }
                .collect { isRunning.value = it }
        }

        viewModelScope.launch {
            isRunning.collectLatest {
                if (!it) {
                    _actions.emit(Actions.Initial)
                    _uiState.run {
                        value = 0
                        delay(500)
                        value = incrementFactor
                    }
                }
            }
        }

        viewModelScope.launch {
            timer.collect {
                _uiState.value = it
            }
        }
    }

    fun increaseLimit() {
        _uiState.value += incrementFactor
        if (isRunning.value) {
            start()
        }
    }

    fun start() {
        _actions.tryEmit(Actions.Start(uiState.value))
    }

    fun stop() {
        _actions.tryEmit(Actions.Stop)
        isRunning.value = false
    }

    sealed class Actions {
        data object Initial: Actions()
        data class Start(val limit: Int): Actions()
        data object Stop: Actions()
    }
}