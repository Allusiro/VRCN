package com.vrcn.app.presentation.screens.home.dialog

import androidx.compose.runtime.Composable
import com.vrcn.app.presentation.designsystem.AppAlert
import com.vrcn.app.presentation.designsystem.AppButton
import com.vrcn.app.presentation.designsystem.AppButtonStyle
import com.vrcn.app.presentation.designsystem.AppText
import com.vrcn.app.presentation.settings.locale.strings

@Composable
fun LogoutConfirmationDialog(
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
) {
    AppAlert(
        onDismissRequest = onDismissRequest,
        title = { AppText(strings.logoutConfirmTitle) },
        text = { AppText(strings.logoutConfirmMessage) },
        confirmButton = {
            AppButton(onClick = onConfirm, style = AppButtonStyle.Plain) { AppText(strings.confirm) }
        },
        dismissButton = {
            AppButton(onClick = onDismissRequest, style = AppButtonStyle.Plain) { AppText(strings.cancel) }
        },
    )
}
