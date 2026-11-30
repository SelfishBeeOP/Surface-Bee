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

    // Borderless translucent dark emerald glass in dark mode; soft frosted glass in light mode
    val baseSurfaceColor = if (isDark) {
        Color(0xFF071A15).copy(alpha = (baseAlpha * 0.56f).coerceIn(0.32f, 0.68f))
    } else {
        Color(0xFFF6FAF8).copy(alpha = (baseAlpha * 0.72f).coerceIn(0.45f, 0.82f))
    }

    val liquidWashBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isDark) 0.05f else 0.30f),
            tintColor.copy(alpha = if (isDark) 0.12f else 0.08f),
            Color.Transparent
        )
    )

    val tileBgColor = if (isDark) {
        Color(0xFF102B24).copy(alpha = 0.38f)
    } else {
        Color.White.copy(alpha = 0.45f)
    }

    // Slim, clean floating bar dimensions without heavy border or thick shadow
    val effectiveVerticalPadding = config.toolbarSize.barPaddingVertical.coerceAtLeast(4).dp
    val effectiveIconSize = config.toolbarSize.iconSize.coerceAtLeast(18).dp
    val effectiveRadius = config.cornerRadius.coerceIn(18, 36).dp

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
                        horizontal = config.iconSpacing.coerceAtLeast(6).dp,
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
                        tileBgColor = tileBgColor,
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
    tileBgColor: Color,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val tileShape = RoundedCornerShape(12.dp)
    val tileSize = (iconSize + 14.dp).coerceAtLeast(36.dp)

    if (action == ToolbarActionEnum.TABS) {
        Box(
            modifier = Modifier
                .size(tileSize)
                .clip(tileShape)
                .background(tileBgColor)
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(tintColor.copy(alpha = if (isDark) 0.22f else 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tabCount.coerceAtLeast(1).toString(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) tintColor else MaterialTheme.colorScheme.onSurface
                )
            }
        }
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

        Box(
            modifier = Modifier
                .size(tileSize)
                .clip(tileShape)
                .background(tileBgColor)
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = action.displayName,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}
