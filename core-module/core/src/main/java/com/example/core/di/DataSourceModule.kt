package com.example.core.di

import com.example.core.networkmonitor.ConnectivityManager
import com.example.core.networkmonitor.NetworkMonitor
import com.example.core.timezonemonitor.TimezoneMonitor
import com.example.core.timezonemonitor.TimezoneMonitorImpl
import com.example.network.di.NetworkDataSource
import com.example.network.di.RetrofitNetworkClient
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface DataSourceModule {

    @Binds
    fun bindNetworkDataSource(
        retrofitNetworkClient: RetrofitNetworkClient
    ): NetworkDataSource

    @Binds
    fun bindConnectivityManager(
        connectivityManager: ConnectivityManager
    ): NetworkMonitor

    @Binds
    fun bindTimeZoneMonitor(
        timeZoneMonitor: TimezoneMonitorImpl
    ): TimezoneMonitor
}