package com.example.core.common

import kotlin.annotation.AnnotationRetention.RUNTIME
import javax.inject.Qualifier

@Qualifier
@Retention(RUNTIME)
annotation class Dispatcher(val dispatcher: DispatcherType)

enum class DispatcherType {
    IO,
    Default,
    Main,
    Unconfined
}