package com.np.androidservice.business.features.home.service.di

import android.content.Context
import com.np.androidservice.business.features.home.service.service.ClockService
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
    fun provideClockServiceHandler(): ServiceConnectionHandler<AbstractBoundService<ClockService>.LocalBinder> = ServiceConnectionHandler()
}

@Module
@InstallIn(ActivityComponent::class)
object ServiceManagerModule {

    @Provides
    @ActivityScoped
    fun provideClockServiceManager(
        @ActivityContext context: Context,
        connection: ServiceConnectionHandler<AbstractBoundService<ClockService>.LocalBinder>
    ): ServiceManager<ClockService, AbstractBoundService<ClockService>.LocalBinder> = ServiceManager(context, connection, ClockService::class.java)
}

//@Module
//@InstallIn(SingletonComponent::class)
//object ServiceConnectionHandlerModule {
//
//    @Provides
//    @Singleton
//    fun provideClockServiceHandler(): ServiceConnectionHandler<ClockService.LocalBinder> = ServiceConnectionHandler()
//}
//
//@Module
//@InstallIn(ActivityComponent::class)
//object ServiceManagerModule {
//
//    @Provides
//    fun provideClockServiceManager(
//        @ActivityContext context: Context,
//        connection: ServiceConnectionHandler<ClockService.LocalBinder>
//    ): ServiceManager<ClockService, ClockService.LocalBinder> = ServiceManager(context, connection, ClockService::class.java)
//}

