package com.np.androidservice.business.features.count_down_timer.service.di

import android.content.Context
import com.np.androidservice.business.features.count_down_timer.service.CountDownTimerService
import com.np.androidservice.core.common.services.ServiceConnectionHandler
import com.np.androidservice.core.common.services.ServiceManager
import com.np.androidservice.core.common.services.base.AbstractBoundService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.qualifiers.ActivityContext
import dagger.hilt.android.scopes.ActivityRetainedScoped
import dagger.hilt.android.scopes.ActivityScoped

@Module
@InstallIn(ActivityRetainedComponent::class)
object ServiceConnectionHandlerModule {

    @Provides
    @ActivityRetainedScoped
    fun provideCountDownTimerServiceHandler(): ServiceConnectionHandler<AbstractBoundService<CountDownTimerService>.LocalBinder> =
        ServiceConnectionHandler()
}

@Module
@InstallIn(ActivityComponent::class)
object ServiceManagerModule {

    @Provides
    @ActivityScoped
    fun provideCountDownTimerServiceManager(
        @ActivityContext context: Context,
        connection: ServiceConnectionHandler<AbstractBoundService<CountDownTimerService>.LocalBinder>
    ): ServiceManager<CountDownTimerService, AbstractBoundService<CountDownTimerService>.LocalBinder> =
        ServiceManager(context, connection, CountDownTimerService::class.java)
}
