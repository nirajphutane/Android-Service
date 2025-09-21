package com.np.androidservice.core.common.ui.viewmodel.base

import androidx.lifecycle.ViewModel

abstract class AbstractBaseViewModel: ViewModel() {

    sealed interface UIState<out T, out E> {

        class Success<T>(val value: T): UIState<T, Nothing>

        data object Loading : UIState<Nothing, Nothing>

        class Error<E>(val error: E?) : UIState<Nothing, E>
    }
}