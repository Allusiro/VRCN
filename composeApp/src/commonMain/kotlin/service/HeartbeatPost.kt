package com.vrcn.app.service

internal expect suspend fun postHeartbeat(url: String, anonId: String, version: String)

internal expect fun todayString(): String
