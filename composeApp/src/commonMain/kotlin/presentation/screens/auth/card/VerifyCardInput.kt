package com.vrcn.app.presentation.screens.auth.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vrcn.app.presentation.compoments.CodeTextField
import com.vrcn.app.presentation.compoments.LoadingButton
import com.vrcn.app.presentation.designsystem.AppButton
import com.vrcn.app.presentation.designsystem.AppButtonSize
import com.vrcn.app.presentation.designsystem.AppButtonStyle
import com.vrcn.app.presentation.designsystem.AppShapes
import com.vrcn.app.presentation.designsystem.AppText
import com.vrcn.app.presentation.designsystem.AppTextField
import com.vrcn.app.presentation.designsystem.AppTheme
import com.vrcn.app.presentation.screens.auth.data.AuthCardPage
import com.vrcn.app.presentation.screens.auth.data.AuthUIState
import com.vrcn.app.presentation.screens.auth.data.normalizeVerifyCode
import com.vrcn.app.presentation.settings.locale.strings

@Composable
fun VerifyCardInput(
    uiState: AuthUIState,
    onVerifyCodeChange: (String) -> Unit,
    onSwitchTwoFactorMethod: () -> Unit,
    onClick: () -> Unit
) {
    val verifyCode = uiState.verifyCode
    val cardState = uiState.cardState
    val focusManager = LocalFocusManager.current
    val canSubmit = cardState.normalizeVerifyCode(verifyCode) != null && !uiState.btnIsLoading
    val submit: () -> Unit = {
        if (canSubmit) {
            focusManager.clearFocus()
            onClick()
        }
    }
    val keyboardActions = KeyboardActions(onDone = { submit() })
    if (cardState == AuthCardPage.TFACode) {
        // 恢复码是字母数字混合，用普通输入框；提交前再整理成接口要求的格式
        AppTextField(
            value = verifyCode,
            onValueChange = onVerifyCodeChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            placeholder = { AppText(strings.authRecoveryCodeHint) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Ascii,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = keyboardActions,
        )
    } else {
        CodeTextField(
            modifier = Modifier
                .fillMaxWidth(),
            value = verifyCode,
            onValueChange = onVerifyCodeChange,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = keyboardActions,
            length = 6,
            boxWidth = 48.dp,
            boxHeight = 48.dp,
            boxMargin = 12.dp,
            boxShape = AppShapes.s,
            boxBackgroundColor = AppTheme.colors.secondaryGroupedBackground,
            textColor = AppTheme.colors.label
        )
    }
    // 验证按钮与切换入口作为一组参与卡片的均分布局
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LoadingButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 64.dp)
                .height(48.dp),
            text = strings.authVerifyButton,
            enabled = canSubmit,
            isLoading = uiState.btnIsLoading,
            onClick = submit
        )
        // 开启验证器 2FA 的账号可以在验证器验证码与一次性恢复码之间切换；邮箱验证码没有替代方式
        if (cardState == AuthCardPage.TTFACode || cardState == AuthCardPage.TFACode) {
            AppButton(
                text = if (cardState == AuthCardPage.TFACode) {
                    strings.authUseAuthenticatorCode
                } else {
                    strings.authUseRecoveryCode
                },
                onClick = onSwitchTwoFactorMethod,
                style = AppButtonStyle.Plain,
                size = AppButtonSize.Small,
                enabled = !uiState.btnIsLoading,
            )
        }
    }
}