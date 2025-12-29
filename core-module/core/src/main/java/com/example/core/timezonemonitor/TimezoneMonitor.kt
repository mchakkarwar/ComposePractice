package com.example.core.timezonemonitor

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import com.example.core.common.Dispatcher
import com.example.core.common.DispatcherType
import com.example.core.di.CoroutineApplicationScope
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toKotlinTimeZone
import java.time.ZoneId
import javax.inject.Inject

interface TimezoneMonitor {
    val currentTimezone: Flow<TimeZone>
}

class TimezoneMonitorImpl @Inject constructor(
    @ApplicationContext val context: Context, @Dispatcher(
        DispatcherType.IO
    ) val ioDispatcher: CoroutineDispatcher, @CoroutineApplicationScope val appScope: CoroutineScope
) :
    TimezoneMonitor {
    override val currentTimezone: SharedFlow<TimeZone>
        get() = callbackFlow {
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(
                    context: Context?,
                    intent: Intent?
                ) {
                    if (intent?.action != Intent.ACTION_TIMEZONE_CHANGED) return
                    val timeZoneId = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        intent.getStringExtra(Intent.EXTRA_TIMEZONE)?.let { timeZoneId ->
                            val zoneId = ZoneId.of(timeZoneId, ZoneId.SHORT_IDS)
                            zoneId.toKotlinTimeZone()
                        }
                    } else {
                        null
                    }
                    trySend(timeZoneId ?: TimeZone.currentSystemDefault())
                }
            }
            context.registerReceiver(
                receiver,
                IntentFilter(Intent.ACTION_TIMEZONE_CHANGED)
            )
            trySend(TimeZone.currentSystemDefault())

            awaitClose { context.unregisterReceiver(receiver) }

        }.distinctUntilChanged().conflate().flowOn(ioDispatcher)
            .shareIn(appScope, started = SharingStarted.WhileSubscribed(5000), replay = 1)

}