package com.np.androidservice.core.common.services

import android.content.ComponentName
import android.content.ServiceConnection
import android.os.IBinder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ServiceConnectionHandler<B : IBinder>: ServiceConnection {

    private val _binderState = MutableStateFlow<B?>(null)
    val binderState: StateFlow<B?> = _binderState

    override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
        @Suppress("UNCHECKED_CAST")
        _binderState.value = service as? B
    }

    override fun onServiceDisconnected(name: ComponentName?) {
        _binderState.value = null
    }

    fun unBind() {
        _binderState.value = null
    }
}

//class ServiceConnectionHandler<T : AbstractBaseLifecycleService, B>(
//    private val binderClass: Class<B>
//) : ServiceConnection where B : IBinder, B : ServiceBinder<T> {
//
//    private val _binderState = MutableStateFlow<B?>(null)
//    val binderState: StateFlow<B?> = _binderState
//
//    override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
//        @Suppress("UNCHECKED_CAST")
//        _binderState.value = service as? B
//    }
//
//    override fun onServiceDisconnected(name: ComponentName?) {
//        _binderState.value = null
//    }
//}