package com.np.androidservice.business.features.home.ui.activity.base

import com.np.androidservice.business.features.home.service.service.ClockService
import com.np.androidservice.core.common.services.ServiceManager
import com.np.androidservice.core.common.services.base.AbstractBoundService
import com.np.androidservice.core.common.ui.activity.base.AbstractAppActivity
import javax.inject.Inject

abstract class AbstractHomeLifecycleEventActivity: AbstractAppActivity() {

    @Inject
    lateinit var clockServiceManager: ServiceManager<ClockService, AbstractBoundService<ClockService>.LocalBinder>

    override fun onStart() {
        super.onStart()
        clockServiceManager.bindOnly()
    }

    override fun onStop() {
        super.onStop()
        clockServiceManager.unbindOnly()
    }
}