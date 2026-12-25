package com.vrcn.app.service

internal actual suspend fun postHeartbeat(url: String, anonId: String, version: String) = Unit

internal actual fun todayString(): String = ""