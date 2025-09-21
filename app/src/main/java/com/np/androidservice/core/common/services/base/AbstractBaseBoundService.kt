package com.np.androidservice.core.common.services.base

import android.content.Intent
import android.os.Binder
import android.os.IBinder

abstract class AbstractBoundService<T : AbstractBoundService<T>> : AbstractBaseLifecycleService() {

    private interface ServiceBinder<T : AbstractBaseLifecycleService> {
        fun getService(): T
    }

    @Suppress("UNCHECKED_CAST")
    inner class LocalBinder : Binder(), ServiceBinder<T> {
        override fun getService(): T = this@AbstractBoundService as T
    }

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return LocalBinder()
    }
}