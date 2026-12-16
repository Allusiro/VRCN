package com.vrcn.app.network.api.attributes

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class AgeVerificationStatus {
    @SerialName("hidden")
    Hidden,

    @SerialName("verified")
    Verified,

    @SerialName("18+")
    EighteenPlus
}