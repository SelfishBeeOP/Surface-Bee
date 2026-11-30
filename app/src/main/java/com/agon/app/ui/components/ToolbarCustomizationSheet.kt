package com.agon.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RotateLeft
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agon.app.data.GlassTint
import com.agon.app.data.ToolbarActionEnum
import com.agon.app.data.ToolbarGlassConfig
import com.agon.app.data.ToolbarPosition
import com.agon.app.data.ToolbarSize
import com.agon.app.ui.theme.ElectricBlue
import com.agon.app.ui.theme.SoftCyan

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ToolbarCustomizationSheet(
    config: ToolbarGlassConfig,
    onPositionChange: (ToolbarPosition) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onBlurChange: (Float) -> Unit,
    onTintChange: (GlassTint) -> Unit,
    onCornerRadiusChange: (Int) -> Unit,
    onSizeChange: (ToolbarSize) -> Unit,
    onIconSpacingChange: (Int) -> Unit,
    onMoveActionLeft: (ToolbarActionEnum) -> Unit,
    onMoveActionRight: (ToolbarActionEnum) -> Unit,
    onAddAction: (ToolbarActionEnum) -> Unit,
    onRemoveAction: (ToolbarActionEnum) -> Unit,
    onResetDefaults: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = null,
                    tint = ElectricBlue,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Toolbar Customization Center",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            TextButton(onClick = onResetDefaults) {
                Icon(
                    imageVector = Icons.Default.RotateLeft,
                    contentDescription = "Reset",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Reset", fontSize = 12.sp, color = ElectricBlue)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Live Preview Box
        Text(
            text = "LIVE PREVIEW",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(vertical = 12.dp)
        ) {
            LiquidGlassToolbar(
                config = config,
                tabCount = 3,
                isBookmarked = true,
                onActionClick = {}
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        Spacer(modifier = Modifier.height(16.dp))

        // Position Picker (TOP vs BOTTOM)
        SectionTitle("1. Toolbar Placement")
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            ChoiceChip(
                label = "TOP Floating",
                selected = config.position == ToolbarPosition.TOP,
                onClick = { onPositionChange(ToolbarPosition.TOP) },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            ChoiceChip(
                label = "BOTTOM Floating",
                selected = config.position == ToolbarPosition.BOTTOM,
                onClick = { onPositionChange(ToolbarPosition.BOTTOM) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Toolbar Actions Reorder & Toggle
        SectionTitle("2. Action Items & Reordering")
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Tap arrows to move, tap (X) to remove, or tap (+) to add to toolbar",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Active Actions on Toolbar (${config.activeActions.size})",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = ElectricBlue
        )
        Spacer(modifier = Modifier.height(6.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            config.activeActions.forEachIndexed { index, action ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${index + 1}. ${action.displayName}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = { onMoveActionLeft(action) },
                        enabled = index > 0,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Left",
                            tint = if (index > 0) ElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    IconButton(
                        onClick = { onMoveActionRight(action) },
                        enabled = index < config.activeActions.size - 1,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Right",
                            tint = if (index < config.activeActions.size - 1) ElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    IconButton(
                        onClick = { onRemoveAction(action) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove",
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        if (config.hiddenActions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Available Actions Pool (Tap to Add)",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = SoftCyan
            )
            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                config.hiddenActions.forEach { action ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onAddAction(action) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = SoftCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(action.displayName, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        Spacer(modifier = Modifier.height(16.dp))

        // Glass Aesthetics Sliders
        SectionTitle("3. Liquid Glass Transparency & Blur")
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Glass Opacity: ${(config.opacity * 100).toInt()}%",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        Slider(
            value = config.opacity,
            onValueChange = onOpacityChange,
            valueRange = 0.3f..1.0f,
            colors = SliderDefaults.colors(thumbColor = ElectricBlue, activeTrackColor = ElectricBlue)
        )

        Text(
            text = "Frosted Blur Intensity: ${(config.blurIntensity * 100).toInt()}%",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        Slider(
            value = config.blurIntensity,
            onValueChange = onBlurChange,
            valueRange = 0.2f..1.0f,
            colors = SliderDefaults.colors(thumbColor = SoftCyan, activeTrackColor = SoftCyan)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Glass Tint Picker
        SectionTitle("4. Glass Tint Color")
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            GlassTint.values().forEach { tint ->
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(tint.color)
                        .border(
                            width = if (config.glassTint == tint) 3.dp else 1.dp,
                            color = if (config.glassTint == tint) Color.White else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable { onTintChange(tint) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Size & Shape Customization
        SectionTitle("5. Size, Shape & Spacing")
        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            ToolbarSize.values().forEach { size ->
                ChoiceChip(
                    label = size.name.lowercase().capitalize(),
                    selected = config.toolbarSize == size,
                    onClick = { onSizeChange(size) },
                    modifier = Modifier.weight(1f).padding(horizontal = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Corner Radius: ${config.cornerRadius}dp",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        Slider(
            value = config.cornerRadius.toFloat(),
            onValueChange = { onCornerRadiusChange(it.toInt()) },
            valueRange = 16f..40f,
            colors = SliderDefaults.colors(thumbColor = ElectricBlue, activeTrackColor = ElectricBlue)
        )

        Text(
            text = "Icon Padding: ${config.iconSpacing}dp",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        Slider(
            value = config.iconSpacing.toFloat(),
            onValueChange = { onIconSpacingChange(it.toInt()) },
            valueRange = 4f..16f,
            colors = SliderDefaults.colors(thumbColor = SoftCyan, activeTrackColor = SoftCyan)
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun ChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (selected) ElectricBlue else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = textColor
        )
    }
}

private fun String.capitalize() = this.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
