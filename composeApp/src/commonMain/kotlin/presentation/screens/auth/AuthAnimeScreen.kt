package com.vrcn.app.presentation.screens.auth

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vrcn.app.presentation.designsystem.AppActivityIndicator
import com.vrcn.app.presentation.designsystem.AppTheme
import com.vrcn.app.presentation.navigation.AppRoute
import org.koin.compose.viewmodel.koinViewModel
import com.vrcn.app.presentation.navigation.LocalNavigator
import com.vrcn.app.presentation.navigation.currentOrThrow
import com.vrcn.app.presentation.compoments.AuthFold
import com.vrcn.app.presentation.compoments.authCardHeight
import com.vrcn.app.presentation.compoments.authIconYOffset
import com.vrcn.app.presentation.screens.home.HomeScreen
import kotlinx.serialization.Serializable

@Serializable
data class AuthAnimeScreen(
    private val isAuthed: Boolean,
) : AppRoute {
    @Composable
    override fun Content() {
        val currentNavigator = LocalNavigator.currentOrThrow
        val onNavigate: () -> Unit = {
            val screen = if (isAuthed) {
                HomeScreen
            } else {
                AuthScreen
            }
            currentNavigator replace screen
        }
        val authScreenModel = koinViewModel<AuthScreenModel>()
        BoxWithConstraints {
            var isAuthedState by remember { mutableStateOf(isAuthed) }
            val cardUpAnimationSpec = tween<Dp>(1200)
            val cardHeightDp by animateDpAsState(
                if (isAuthedState) authCardHeight(maxHeight) else maxHeight + 100.dp,
                cardUpAnimationSpec,
                label = "AuthCardHeightDp",
            )
            val shapeDp by animateDpAsState(
                if (isAuthedState) 30.dp else 0.dp,
                cardUpAnimationSpec,
                label = "AuthCardShapeDp",
            ) {
                onNavigate()
            }
            LaunchedEffect(Unit) {
                isAuthedState = !isAuthedState
            }
            AuthFold(
                authUIState = authScreenModel.uiState,
                enabledIconAnime = true,
                iconYOffset = authIconYOffset(maxHeight),
                cardHeightDp = cardHeightDp,
                shapeDp = shapeDp,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AppActivityIndicator(
                        modifier = Modifier
                            .size(60.dp)
                            .align(Alignment.Center),
                        color = AppTheme.colors.tint
                    )
                }
            }
        }
    }
}