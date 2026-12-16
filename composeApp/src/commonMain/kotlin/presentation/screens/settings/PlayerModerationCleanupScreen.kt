package com.vrcn.app.presentation.screens.settings

import androidx.compose.runtime.Composable
import com.vrcn.app.presentation.navigation.AppDetailRoute
import kotlinx.serialization.Serializable

/**
 * Retained so a saved navigation stack from an earlier app version still restores into the
 * consolidated player management page.
 */
@Serializable
object PlayerModerationCleanupScreen : AppDetailRoute {
    @Composable
    override fun Content() {
        PlayerModerationScreenContent()
    }
}
