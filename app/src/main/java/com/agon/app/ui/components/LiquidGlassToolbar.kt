package com.agon.app.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.StarBorder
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

    val baseAlpha = config.opacity.coerceIn(0.35f, 0.95f)
    val tintColor = config.glassTint.color

    // Dark mode: deep emerald-tinted glass; Light mode: crisp frosted crystal glass
    val baseSurfaceColor = if (isDark) {
        Color(0xFF0A1D18).copy(alpha = (baseAlpha * 0.88f).coerceAtMost(0.92f))
    } else {
        Color(0xFFF6FAF8).copy(alpha = (baseAlpha * 0.90f).coerceAtMost(0.94f))
    }

    val liquidWashBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isDark) 0.08f else 0.42f),
            tintColor.copy(alpha = if (isDark) 0.16f else 0.10f),
            if (isDark) Color(0xFF06120F).copy(alpha = 0.25f) else Color(0xFF0F172A).copy(alpha = 0.04f)
        )
    )

    val rimBorderBrush = Brush.verticalGradient(
        colors = if (isDark) {
            listOf(
                Color.White.copy(alpha = 0.30f),
                tintColor.copy(alpha = 0.28f),
                Color.White.copy(alpha = 0.06f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.96f),
                tintColor.copy(alpha = 0.24f),
                Color(0xFF0F172A).copy(alpha = 0.10f)
            )
        }
    )

    val tileBgColor = if (isDark) {
        Color(0xFF13332A).copy(alpha = 0.62f)
    } else {
        Color.White.copy(alpha = 0.72f)
    }

    // Chunky, generous iOS 27-style floating bar dimensions while honoring user customization
    val extraVertical = (config.toolbarSize.barPaddingVertical + 6).dp
    val effectiveIconSize = (config.toolbarSize.iconSize + 2).dp
    val effectiveRadius = config.cornerRadius.coerceAtLeast(28).dp
    val effectiveElevation = (12f + (config.blurIntensity * 6f)).coerceAtMost(24f).dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp),
            shape = RoundedCornerShape(effectiveRadius),
            color = baseSurfaceColor,
            shadowElevation = effectiveElevation,
            border = BorderStroke(1.2.dp, rimBorderBrush)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(liquidWashBrush)
                    .padding(
                        horizontal = config.iconSpacing.coerceAtLeast(8).dp,
                        vertical = extraVertical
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
    val tileShape = RoundedCornerShape(16.dp)
    val tileSize = (iconSize + 22.dp).coerceAtLeast(44.dp)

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
                    .size(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(tintColor.copy(alpha = if (isDark) 0.24f else 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tabCount.coerceAtLeast(1).toString(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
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
