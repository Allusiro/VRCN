package com.vrcn.app.presentation.screens.search

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vrcn.app.presentation.adaptive.LocalWindowControlsTopInset
import com.vrcn.app.presentation.designsystem.AppIcon
import com.vrcn.app.presentation.designsystem.AppIconButton
import com.vrcn.app.presentation.designsystem.AppNavBar
import com.vrcn.app.presentation.designsystem.AppScaffold
import com.vrcn.app.presentation.designsystem.AppText
import com.vrcn.app.presentation.designsystem.AppTheme
import com.vrcn.app.presentation.extensions.currentNavigator
import com.vrcn.app.presentation.navigation.AppListRoute
import com.vrcn.app.presentation.navigation.LocalAppListDetailPane
import com.vrcn.app.presentation.screens.home.pager.PublicSearchContent
import com.vrcn.app.presentation.settings.locale.strings
import com.vrcn.app.presentation.supports.AppIcons
import kotlinx.serialization.Serializable

@Serializable
object GlobalSearchScreen : AppListRoute {
    @Composable
    override fun Content() {
        val navigator = currentNavigator
        AppScaffold(
            containerColor = AppTheme.colors.systemBackground,
            topBar = {
                AppNavBar(
                    modifier = Modifier.padding(top = LocalWindowControlsTopInset.current),
                    edgeColor = AppTheme.colors.systemBackground,
                    title = { AppText(strings.fiendListPagerSearch) },
                    navigationIcon = {
                        AppIconButton(onClick = navigator::pop) {
                            if (LocalAppListDetailPane.current) {
                                AppIcon(AppIcons.Close, strings.close)
                            } else {
                                AppIcon(AppIcons.ArrowBackIosNew, strings.back)
                            }
                        }
                    },
                )
            },
        ) { padding ->
            // 顶部留白做外边距（标签条与搜索框固定在导航栏下方）；底部留白交给列表，结果能滚到系统导航条下面
            PublicSearchContent(
                modifier = Modifier.fillMaxSize().padding(top = padding.calculateTopPadding()),
                bottomContentPadding = padding.calculateBottomPadding() + 24.dp,
            )
        }
    }
}
