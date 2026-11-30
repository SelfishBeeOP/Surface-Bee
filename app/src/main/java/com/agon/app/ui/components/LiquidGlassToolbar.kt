package com.agon.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agon.app.data.GlassTint
import com.agon.app.data.ToolbarActionEnum
import com.agon.app.data.ToolbarGlassConfig
import com.agon.app.ui.theme.ElectricBlue

@Composable
fun LiquidGlassToolbar(
    config: ToolbarGlassConfig,
    tabCount: Int,
    isBookmarked: Boolean,
    onActionClick: (ToolbarActionEnum) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.red < 0.5f

    val baseAlpha = config.opacity
    val tintColor = config.glassTint.color

    val glassBg = if (isDark) {
        Color(0xFF151C28).copy(alpha = baseAlpha)
    } else {
        Color(0xFFFFFFFF).copy(alpha = baseAlpha)
    }

    val tintGradientColor = tintColor.copy(alpha = if (isDark) 0.18f * baseAlpha else 0.12f * baseAlpha)
    val glassBorder = tintColor.copy(alpha = 0.35f * baseAlpha)

    val paddingVertical = config.toolbarSize.barPaddingVertical.dp
    val iconSize = config.toolbarSize.iconSize.dp
    val shapeRadius = config.cornerRadius.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = (12 * config.blurIntensity).dp,
                    shape = RoundedCornerShape(shapeRadius),
                    spotColor = tintColor.copy(alpha = 0.25f)
                )
                .clip(RoundedCornerShape(shapeRadius))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(glassBg, tintGradientColor)
                    )
                )
                .border(1.2.dp, glassBorder, RoundedCornerShape(shapeRadius))
                .padding(horizontal = config.iconSpacing.dp, vertical = paddingVertical),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            config.activeActions.forEach { action ->
                ToolbarActionItem(
                    action = action,
                    iconSize = iconSize,
                    tabCount = tabCount,
                    isBookmarked = isBookmarked,
                    tintColor = tintColor,
                    onClick = { onActionClick(action) }
                )
            }
        }
    }
}

@Composable
private fun ToolbarActionItem(
    action: ToolbarActionEnum,
    iconSize: androidx.compose.ui.unit.Dp,
    tabCount: Int,
    isBookmarked: Boolean,
    tintColor: Color,
    onClick: () -> Unit
) {
    if (action == ToolbarActionEnum.TABS) {
        // Tab Counter Pill
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .border(
                    width = 1.8.dp,
                    color = tintColor,
                    shape = RoundedCornerShape(10.dp)
                )
                .clickable { onClick() }
                .padding(horizontal = 9.dp, vertical = 3.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$tabCount",
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = tintColor
            )
        }
    } else {
        val icon = when (action) {
            ToolbarActionEnum.BACK -> Icons.AutoMirrored.Filled.ArrowBack
            ToolbarActionEnum.FORWARD -> Icons.AutoMirrored.Filled.ArrowForward
            ToolbarActionEnum.RELOAD -> Icons.Default.Refresh
            ToolbarActionEnum.HOME -> Icons.Default.Home
            ToolbarActionEnum.NEW_TAB -> Icons.Default.Add
            ToolbarActionEnum.BOOKMARK -> if (isBookmarked) Icons.Default.Star else Icons.Outlined.StarBorder
            ToolbarActionEnum.DOWNLOADS -> Icons.Default.Download
            ToolbarActionEnum.SHARE -> Icons.Default.Share
            ToolbarActionEnum.EXTENSIONS -> Icons.Default.Extension
            ToolbarActionEnum.WALLET -> Icons.Default.AccountBalanceWallet
            ToolbarActionEnum.SETTINGS -> Icons.Default.Tune
            ToolbarActionEnum.MENU -> Icons.Default.MoreVert
            else -> Icons.Default.Home
        }

        val iconTint = if (action == ToolbarActionEnum.BOOKMARK && isBookmarked) {
            ElectricBlue
        } else {
            MaterialTheme.colorScheme.onSurface
        }

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .clickable { onClick() }
                .padding(6.dp),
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
