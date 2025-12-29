package com.example.core.networkmonitor

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.example.core.common.Dispatcher
import com.example.core.common.DispatcherType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class ConnectivityManager @Inject constructor(
    @ApplicationContext val context: Context,
    @Dispatcher(DispatcherType.IO) val ioDispatcher: CoroutineDispatcher
) : NetworkMonitor {
    override val isOnline: Flow<Boolean>
        get() = callbackFlow {
            val connectivityManager = context.getSystemService<ConnectivityManager>(
                ConnectivityManager::class.java
            )
            if (connectivityManager == null) {
                channel.trySend(false)
                channel.close()
                return@callbackFlow
            }

            val callback = object : ConnectivityManager.NetworkCallback() {
                private val networks = mutableSetOf<Network>()
                override fun onAvailable(network: Network) {
                    networks += network
                    channel.trySend(true)
                }

                override fun onLost(network: Network) {
                    networks -= network
                    channel.trySend(networks.isNotEmpty())
                }

                override fun onUnavailable() {
                    super.onUnavailable()
                }

            }

            val request =
                NetworkRequest.Builder().addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build()
            connectivityManager.registerNetworkCallback(request, callback)

            channel.trySend(connectivityManager.isCurrentlyConnected())
            awaitClose {
                connectivityManager.unregisterNetworkCallback(callback)
            }
        }
            .flowOn(ioDispatcher)
            .conflate()

    private fun ConnectivityManager.isCurrentlyConnected(): Boolean {
        return activeNetwork?.let(::getNetworkCapabilities)
            ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            ?: activeNetworkInfo?.isConnected() ?: false
    }
}

