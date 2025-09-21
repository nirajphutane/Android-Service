package com.np.androidservice.business.features.home.ui.viewmodel

import com.np.androidservice.business.features.home.service.service.ClockService
import com.np.androidservice.core.common.services.ServiceConnectionHandler
import com.np.androidservice.core.common.services.base.AbstractBoundService
import com.np.androidservice.core.common.ui.viewmodel.base.AbstractBaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    serviceConnectionHandler: ServiceConnectionHandler<AbstractBoundService<ClockService>.LocalBinder>
): AbstractBaseViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState = serviceConnectionHandler.binderState.filterNotNull().flatMapLatest { binder ->
        binder.getService().now.map { it }
    }
}