package com.vrcn.app.presentation.supports

import com.vrcn.app.network.api.attributes.RegionType
import com.vrcn.app.network.api.attributes.RegionType.*
import org.jetbrains.compose.resources.DrawableResource
import vrcn.composeapp.generated.resources.Res
import vrcn.composeapp.generated.resources.region_eu
import vrcn.composeapp.generated.resources.region_jp
import vrcn.composeapp.generated.resources.region_us

object RegionIcons {

    operator fun get(region: RegionType): DrawableResource =
        when (region) {
            Us -> Res.drawable.region_us
            Use -> Res.drawable.region_us
            Eu -> Res.drawable.region_eu
            Jp -> Res.drawable.region_jp
            Unknown -> Res.drawable.region_us
        }

}