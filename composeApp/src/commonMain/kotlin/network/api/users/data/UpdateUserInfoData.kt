package com.vrcn.app.network.api.users.data

import com.vrcn.app.network.api.attributes.UserStatus
import kotlinx.serialization.Serializable

@Serializable
data class UpdateUserInfoData(
    val allowAvatarCopying: Boolean? = null,
    val isBoopingEnabled: Boolean? = null,
    val homeLocation: String? = null,
    val status: UserStatus? = null,
    val statusDescription: String? = null,
    val pronouns: String? = null,
    val email: String? = null,
    val password: String? = null,
    val currentPassword: String? = null,
)
