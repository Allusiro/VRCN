package com.vrcn.app.network.api.favorite.data

import com.vrcn.app.network.api.attributes.FavoriteGroupVisibility
import kotlinx.serialization.Serializable

/** Editable metadata sent for an official favorite group. */
@Serializable
data class UpdateFavoriteGroupRequest(
    val displayName: String,
    val visibility: FavoriteGroupVisibility,
)
