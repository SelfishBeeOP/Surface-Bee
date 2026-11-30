// package com.agon.app.ui.components
package com.agon.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agon.app.data.ToolbarActionEnum
import com.agon.app.data.ToolbarGlassConfig

@Composable
fun LiquidGlassToolbar(
    config: ToolbarGlassConfig,
    tabCount: Int,
    isBookmarked: Boolean,
    onActionClick: (ToolbarActionEnum) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.red < 0.5f

    val baseAlpha = config.opacity.coerceIn(0.25f, 0.85f)
    val tintColor = config.glassTint.color

    // Unified translucent glass pill: dark emerald glass in dark mode, frosted glass in light mode
    val baseSurfaceColor = if (isDark) {
        Color(0xFF071A15).copy(alpha = (baseAlpha * 0.58f).coerceIn(0.35f, 0.72f))
    } else {
        Color(0xFFF6FAF8).copy(alpha = (baseAlpha * 0.72f).coerceIn(0.45f, 0.82f))
    }

    val liquidWashBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isDark) 0.06f else 0.30f),
            tintColor.copy(alpha = if (isDark) 0.10f else 0.07f),
            Color.Transparent
        )
    )

    val effectiveVerticalPadding = config.toolbarSize.barPaddingVertical.coerceAtLeast(6).dp
    val effectiveIconSize = config.toolbarSize.iconSize.coerceAtLeast(18).dp
    val effectiveRadius = config.cornerRadius.coerceIn(22, 36).dp
    val effectiveSpacing = config.iconSpacing.coerceAtLeast(4).dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp),
            shape = RoundedCornerShape(effectiveRadius),
            color = baseSurfaceColor,
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(liquidWashBrush)
                    .padding(
                        horizontal = effectiveSpacing,
                        vertical = effectiveVerticalPadding
                    ),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                config.activeActions.forEach { action ->
                    ToolbarActionItem(
                        action = action,
                        iconSize = effectiveIconSize,
                        tabCount = tabCount,
                        isBookmarked = isBookmarked,
                        tintColor = tintColor,
                        isDark = isDark,
                        onClick = { onActionClick(action) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolbarActionItem(
    action: ToolbarActionEnum,
    iconSize: Dp,
    tabCount: Int,
    isBookmarked: Boolean,
    tintColor: Color,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val touchTargetSize = (iconSize + 16.dp).coerceAtLeast(38.dp)

    Box(
        modifier = Modifier
            .size(touchTargetSize)
            .clip(CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (action == ToolbarActionEnum.TABS) {
            Text(
                text = tabCount.coerceAtLeast(1).toString(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) tintColor else MaterialTheme.colorScheme.onSurface
            )
        } else {
            val icon = when (action) {
                ToolbarActionEnum.BACK -> Icons.AutoMirrored.Rounded.ArrowBack
                ToolbarActionEnum.FORWARD -> Icons.AutoMirrored.Rounded.ArrowForward
                ToolbarActionEnum.RELOAD -> Icons.Rounded.Refresh
                ToolbarActionEnum.HOME -> Icons.Rounded.Home
                ToolbarActionEnum.NEW_TAB -> Icons.Rounded.Add
                ToolbarActionEnum.BOOKMARK -> if (isBookmarked) Icons.Rounded.Star else Icons.Outlined.StarBorder
                ToolbarActionEnum.DOWNLOADS -> Icons.Rounded.Download
                ToolbarActionEnum.SHARE -> Icons.Rounded.Share
                ToolbarActionEnum.EXTENSIONS -> Icons.Rounded.Extension
                ToolbarActionEnum.WALLET -> Icons.Rounded.AccountBalanceWallet
                ToolbarActionEnum.SETTINGS -> Icons.Rounded.Tune
                ToolbarActionEnum.MENU -> Icons.Rounded.MoreHoriz
                else -> Icons.Rounded.Home
            }

            val iconTint = when {
                action == ToolbarActionEnum.BOOKMARK && isBookmarked -> tintColor
                action == ToolbarActionEnum.HOME -> tintColor
                else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f)
            }

            Icon(
                imageVector = icon,
                contentDescription = action.displayName,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}
