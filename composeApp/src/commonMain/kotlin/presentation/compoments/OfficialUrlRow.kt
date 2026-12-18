package com.vrcn.app.presentation.compoments

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.vrcn.app.getAppPlatform
import com.vrcn.app.core.shared.SharedFlowCentre
import com.vrcn.app.presentation.designsystem.AppIcon
import com.vrcn.app.presentation.designsystem.AppIconButton
import com.vrcn.app.presentation.designsystem.AppText
import com.vrcn.app.presentation.extensions.shareUrl
import com.vrcn.app.presentation.extensions.supportsSystemShare
import com.vrcn.app.presentation.settings.locale.strings
import com.vrcn.app.presentation.supports.AppIcons
import kotlinx.coroutines.launch

/** Shares a public VRChat URL, with a clipboard fallback on unsupported platforms. */
@Composable
fun OfficialUrlShareButton(
    url: String,
    modifier: Modifier = Modifier,
    forceSharePresentation: Boolean = false,
) {
    val platform = getAppPlatform()
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val markClipboardInspected = LocalOfficialLinkInspectionMarker.current
    val usesSystemShare = platform.supportsSystemShare
    val presentsShare = usesSystemShare || forceSharePresentation
    val actionDescription = if (presentsShare) strings.shareOfficialUrl else strings.copyOfficialUrl
    val copiedMessage = strings.officialUrlCopied
    val failedMessage = if (usesSystemShare) {
        strings.officialUrlShareFailed
    } else {
        strings.officialUrlCopyFailed
    }

    ATooltipBox(tooltip = { AppText(actionDescription) }) {
        AppIconButton(
            modifier = modifier,
            onClick = {
                if (usesSystemShare) {
                    if (runCatching { platform.shareUrl(url) }.getOrDefault(false)) {
                        markClipboardInspected(url)
                    } else {
                        scope.launch {
                            SharedFlowCentre.toastText.emit(ToastText.Error(failedMessage))
                        }
                    }
                } else {
                    val copied = runCatching {
                        clipboard.setText(AnnotatedString(url))
                    }.isSuccess
                    if (copied) {
                        markClipboardInspected(url)
                    }
                    scope.launch {
                        SharedFlowCentre.toastText.emit(
                            if (copied) {
                                ToastText.Success(copiedMessage)
                            } else {
                                ToastText.Error(failedMessage)
                            }
                        )
                    }
                }
            },
        ) {
            AppIcon(
                imageVector = if (presentsShare) AppIcons.Share else AppIcons.ContentCopy,
                contentDescription = actionDescription,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
