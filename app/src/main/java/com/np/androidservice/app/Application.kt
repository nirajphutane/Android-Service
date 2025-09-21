package com.np.androidservice.app

import com.np.androidservice.core.common.ui.di.qualifiers.ApplicationScope
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject

@HiltAndroidApp
class Application: android.app.Application() {

    @Inject
    @ApplicationScope
    lateinit var applicationScope: CoroutineScope
}
