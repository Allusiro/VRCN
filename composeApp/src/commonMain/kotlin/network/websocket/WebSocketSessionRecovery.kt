package com.vrcn.app.network.websocket

import com.vrcn.app.core.shared.AccountSessionToken

/** Restores or invalidates an account after realtime authentication rejects its session. */
fun interface WebSocketSessionRecovery {
    suspend fun recoverExpiredSession(sessionToken: AccountSessionToken)
}
