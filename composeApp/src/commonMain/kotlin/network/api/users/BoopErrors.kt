package com.vrcn.app.network.api.users

import com.vrcn.app.network.supports.VRCApiException

fun Throwable.isBoopCooldown(): Boolean = this is VRCApiException && code == 429

fun Throwable.isBoopDisabled(): Boolean = this is VRCApiException && code == 403
