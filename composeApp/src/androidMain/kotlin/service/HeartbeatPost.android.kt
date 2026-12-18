package com.vrcn.app.service

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.post
import io.ktor.client.request.header
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import java.time.LocalDate

internal actual fun todayString(): String = LocalDate.now().toString()

internal actual suspend fun postHeartbeat(url: String, anonId: String, version: String) {
    HttpClient(OkHttp) {
        install(HttpTimeout) {
            connectTimeoutMillis = 10_000
            socketTimeoutMillis = 15_000
        }
        install(io.ktor.client.plugins.contentnegotiation.ContentNegotiation) {
            json()
        }
    }.use { client ->
        client.post(url) {
            contentType(ContentType.Application.Json)
            header(HttpHeaders.UserAgent, "VRCN/$version")
            setBody(mapOf("id" to anonId, "version" to version))
        }
    }
}
