package com.np.androidservice.core.common.services

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.IBinder
import dagger.hilt.android.qualifiers.ActivityContext

class ServiceManager<T : Service, B : IBinder>(
    @ActivityContext private val context: Context,
    private val connection: ServiceConnectionHandler<B>,
    serviceClass: Class<T>
) {
    private val intent = Intent(context, serviceClass)

    fun startOnly(bundle: Bundle? = null) = context.run{
        intent.apply {
            bundle?.let { putExtras(it) }
            startForegroundService(this)
        }
    }

    fun stopOnly(bundle: Bundle? = null) = context.run{
        intent.apply {
            bundle?.let { putExtras(it) }
            stopService(this)
        }
    }

    fun startAndBind(bundle: Bundle? = null) = context.run{
        intent.apply {
            bundle?.let { putExtras(it) }
            startForegroundService(this)
            bindService(this, connection, Context.BIND_AUTO_CREATE)
        }
    }

    fun bindOnly(bundle: Bundle? = null) = intent.apply {
        bundle?.let { putExtras(it) }
        context.bindService(this, connection, Context.BIND_AUTO_CREATE)
    }

    fun unbindAndStop() = connection.run {
        binderState.value?.let {
            context.run{
                unbindService(connection)
                stopService(intent)
                unBind()
            }
        }
    }

    fun unbindOnly() = connection.run {
        binderState.value?.let {
            context.unbindService(this)
            unBind()
        }
    }
}
