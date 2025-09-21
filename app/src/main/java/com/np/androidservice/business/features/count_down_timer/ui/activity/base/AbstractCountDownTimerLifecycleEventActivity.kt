package com.np.androidservice.business.features.count_down_timer.ui.activity.base

import com.np.androidservice.business.features.count_down_timer.service.CountDownTimerService
import com.np.androidservice.core.common.services.ServiceManager
import com.np.androidservice.core.common.services.base.AbstractBoundService
import com.np.androidservice.core.common.ui.activity.base.AbstractAppActivity
import javax.inject.Inject

abstract class AbstractCountDownTimerLifecycleEventActivity: AbstractAppActivity() {

    @Inject
    lateinit var countDownServiceManager: ServiceManager<CountDownTimerService, AbstractBoundService<CountDownTimerService>.LocalBinder>

    override fun onStop() {
        countDownServiceManager.unbindOnly()
        super.onStop()
    }
}