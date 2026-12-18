package com.vrcn.app.presentation.compoments

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vrcn.app.presentation.designsystem.AppButton
import com.vrcn.app.presentation.designsystem.AppButtonStyle
import com.vrcn.app.presentation.designsystem.AppProgressBar
import com.vrcn.app.presentation.designsystem.AppText
import com.vrcn.app.presentation.designsystem.AppTheme

/** 等级标签底色分段（模仿小黑盒）：1~4 绿、5~9 蓝、10~19 粉、20~29 橙、30~39 紫、40~49 红、50~59 黑、60 炫彩流光。 */
fun levelColor(level: Int): Color = when {
    level >= 60 -> Color.Transparent
    level >= 50 -> Color(0xFF1B1B1B)
    level >= 40 -> Color(0xFFE03E3E)
    level >= 30 -> Color(0xFF8A5CC9)
    level >= 20 -> Color(0xFFE8862E)
    level >= 10 -> Color(0xFFF26BA6)
    level >= 5 -> Color(0xFF3B7DD8)
    else -> Color(0xFF4CAF50)
}

/** 等级标签：Lv.N + 分段底色（60 级动态流光）。 */
@Composable
fun LevelBadge(level: Int, modifier: Modifier = Modifier) {
    if (level >= 60) {
        Level60Badge(level, modifier = modifier)
        return
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(levelColor(level)),
        contentAlignment = Alignment.Center,
    ) {
        AppText(
            text = "Lv.$level",
            style = TextStyle(
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = AppTheme.type.caption1.fontSize,
            ),
        )
    }
}

/** 60 级：动态炫彩流光（颜色持续流动）。 */
@Composable
private fun Level60Badge(level: Int, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "level60")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween<Float>(durationMillis = 3000, easing = LinearEasing),
        ),
        label = "angle",
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF1B1B1B)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier.size(22.dp),
        ) {
            val colors = listOf(
                Color(0xFFFF4E8E), Color(0xFFFFC542), Color(0xFF41E0C3),
                Color(0xFF4FA3FF), Color(0xFFB56EFF), Color(0xFFFF4E8E),
            )
            val rad = Math.toRadians((angle % 360).toDouble()).toFloat()
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.width
            drawRect(
                brush = Brush.linearGradient(
                    colors = colors,
                    start = Offset(cx - kotlin.math.cos(rad) * r, cy - kotlin.math.sin(rad) * r),
                    end = Offset(cx + kotlin.math.cos(rad) * r, cy + kotlin.math.sin(rad) * r),
                ),
            )
        }
        AppText(
            text = "Lv.$level",
            style = TextStyle(
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = AppTheme.type.caption1.fontSize,
            ),
        )
    }
}

/** V币展示：等级 UI 上方一点，纯文本 "V币：100"，不可点。 */
@Composable
fun VCoinsText(vCoins: Int, modifier: Modifier = Modifier) {
    AppText(
        text = "V币：$vCoins",
        style = AppTheme.type.caption1,
        color = AppTheme.colors.secondaryLabel,
        modifier = modifier,
    )
}

/** 签到区域：签到按钮 + 右边"已连续签到x天"。 */
@Composable
fun SignInSection(
    streak: Int,
    canSignIn: Boolean,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AppButton(
            onClick = onSignIn,
            enabled = canSignIn,
            style = AppButtonStyle.Tinted,
        ) {
            AppText(text = if (canSignIn) "签到" else "已签到")
        }
        AppText(
            text = "已连续签到${streak}天",
            style = AppTheme.type.caption1,
            color = AppTheme.colors.secondaryLabel,
        )
    }
}

/** 等级进度条：左 Lv.N + 距升级经验，右 当前/所需，下方横条。 */
@Composable
fun LevelProgressRow(
    level: Int,
    exp: Long,
    expToNext: Long,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            AppText(
                text = "Lv.$level",
                style = TextStyle(
                    color = levelColor(level),
                    fontWeight = FontWeight.Bold,
                    fontSize = AppTheme.type.caption1.fontSize,
                ),
            )
            AppText(
                text = "距离升级还需要 ${(expToNext - exp).coerceAtLeast(0)} EXP",
                style = AppTheme.type.caption1,
                color = AppTheme.colors.secondaryLabel,
            )
            AppText(
                text = "$exp / $expToNext",
                style = AppTheme.type.caption1,
                color = AppTheme.colors.secondaryLabel,
            )
        }
        Spacer(Modifier.height(4.dp))
        AppProgressBar(
            progress = {
                if (expToNext == 0L) 1f
                else (exp.toFloat() / expToNext.toFloat()).coerceIn(0f, 1f)
            },
        )
    }
}
