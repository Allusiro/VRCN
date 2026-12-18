package com.vrcn.app.presentation.compoments

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import com.vrcn.app.presentation.designsystem.AppSheet
import com.vrcn.app.presentation.designsystem.AppSheetState
import com.vrcn.app.presentation.designsystem.rememberAppSheetState

@Composable
fun ABottomSheet(
    isVisible: Boolean,
    sheetState: AppSheetState = rememberAppSheetState(),
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (isVisible) {
        // 底部系统栏的内边距由 AppSheet 自己处理
        AppSheet(
            onDismissRequest = onDismissRequest,
            sheetState = sheetState,
            content = content,
        )
    }
}
