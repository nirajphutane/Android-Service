package com.np.androidservice.core.common.ui.activity.base

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresPermission
import androidx.core.content.ContextCompat

abstract class AbstractPermissionHelperActivity: AbstractBaseActivity() {

    private lateinit var permissionsLauncher: ActivityResultLauncher<Array<String>>
    private var permissionsCallback: ((Map<String, Boolean>) -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        permissionsLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results -> permissionsCallback?.invoke(results) }
    }

    fun hasPermission(requestPermission: RequestPermission) = requestPermission.run {
        if (minApiLevel != null && Build.VERSION.SDK_INT < minApiLevel) {
            true
        } else {
            ContextCompat.checkSelfPermission(this@AbstractPermissionHelperActivity, permission) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun requestPermissions(requestPermissions: List<RequestPermission>, status: (status: Map<String, Boolean>) -> Unit) {
        val permissionsToRequest = mutableListOf<String>()
        requestPermissions.forEachIndexed { _, permission ->
            if(!hasPermission(permission)) {
                permissionsToRequest.add(permission.permission)
            }
        }
        permissionsCallback = status
        permissionsLauncher.launch(permissionsToRequest.toTypedArray())
    }
}

data class RequestPermission(@RequiresPermission val permission: String, val minApiLevel: Int? = null)