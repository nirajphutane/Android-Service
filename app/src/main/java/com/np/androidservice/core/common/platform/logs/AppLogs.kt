package com.np.androidservice.core.common.platform.logs

import android.util.Log

object AppLogs {
    fun debugLog(message: String, tag: String = "AppDebugLog",) = Log.d(tag, message)

    fun errorLog(message: String, tag: String = "AppErrorLog",) = Log.e(tag, message)
}