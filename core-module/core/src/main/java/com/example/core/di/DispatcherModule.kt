package com.example.core.di

import com.example.core.common.Dispatcher
import com.example.core.common.DispatcherType
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

@Module
@InstallIn(SingletonComponent::class)
object DispatcherModule {

    @Provides
    @Dispatcher(DispatcherType.Default)
    fun providesDefaultDispatcher(): CoroutineDispatcher =
        Dispatchers.Default

    @Provides
    @Dispatcher(DispatcherType.IO)
    fun providesIODispatcher(): CoroutineDispatcher =
        Dispatchers.IO

    @Provides
    @Dispatcher(DispatcherType.Main)
    fun providesMainDispatcher(): CoroutineDispatcher =
        Dispatchers.Main

}