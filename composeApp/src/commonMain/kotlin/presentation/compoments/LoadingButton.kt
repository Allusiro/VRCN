package com.vrcn.app.presentation.compoments

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vrcn.app.presentation.designsystem.AppActivityIndicator
import com.vrcn.app.presentation.designsystem.AppButton
import com.vrcn.app.presentation.designsystem.AppButtonRole
import com.vrcn.app.presentation.designsystem.AppButtonSize
import com.vrcn.app.presentation.designsystem.AppButtonStyle
import com.vrcn.app.presentation.designsystem.AppText
import com.vrcn.app.presentation.designsystem.LocalContentColor

@Composable
fun LoadingButton(
    modifier: Modifier = Modifier,
    text: String,
    enabled: Boolean = true,
    isLoading: Boolean,
    style: AppButtonStyle = AppButtonStyle.Prominent,
    role: AppButtonRole = AppButtonRole.Default,
    onClick: () -> Unit
) {
    AppButton(
        modifier = modifier,
        onClick = onClick,
        enabled = enabled,
        style = style,
        role = role,
        size = AppButtonSize.Large,
    ) {
        if (isLoading) {
            // 转圈跟随按钮的前景色，换样式 / 角色时不用另配
            AppActivityIndicator(
                modifier = Modifier.size(24.dp),
                color = LocalContentColor.current
            )
        } else {
            AppText(text = text)
        }
    }
}