package com.np.androidservice.business.features.timer.ui.viewmodel

import com.np.androidservice.core.common.ui.viewmodel.base.AbstractBaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class TimerViewModel @Inject constructor(): AbstractBaseViewModel() {

    private val incrementFactor = 5

    private val _uiState = MutableStateFlow(incrementFactor)
    val uiState = _uiState.asStateFlow()

    private val _actions = MutableSharedFlow<Action>(extraBufferCapacity = 1)
    val actions = _actions.asSharedFlow()

    fun increaseLimit() {
        _uiState.value += incrementFactor
    }

    fun start() {
        _actions.tryEmit(Action.Start(_uiState.value))
    }

    fun stop() {
        _actions.tryEmit(Action.Stop)
        _uiState.value = incrementFactor
    }

    sealed interface Action {
        data class Start(val limit: Int) : Action
        data object Stop : Action
    }
}