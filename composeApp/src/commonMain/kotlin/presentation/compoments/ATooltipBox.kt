package com.vrcn.app.presentation.compoments

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vrcn.app.presentation.designsystem.AppTooltipBox

@Composable
fun ATooltipBox(
    modifier: Modifier = Modifier,
    tooltip: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    AppTooltipBox(
        tooltip = tooltip,
        modifier = modifier,
        content = content,
    )
}
