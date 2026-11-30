// package com.agon.app.ui.components
package com.agon.app.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agon.app.data.MockData
import com.agon.app.data.SearchEngine
import com.agon.app.ui.theme.SecureLockGreen

private fun Modifier.glassLayerBlur(radiusPx: Float = 22f): Modifier {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        this.graphicsLayer {
            renderEffect = RenderEffect.createBlurEffect(
                radiusPx,
                radiusPx,
                Shader.TileMode.CLAMP
            ).asComposeRenderEffect()
        }
    } else {
        this
    }
}

@Composable
fun LiquidGlassTopBar(
    url: String,
    searchEngine: SearchEngine,
    isLoading: Boolean,
    progress: Float,
    isBookmarked: Boolean,
    onQuerySubmit: (String) -> Unit,
    onEngineSelected: (SearchEngine) -> Unit,
    onReload: () -> Unit,
    onBookmarkToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    var engineMenuExpanded by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    var textInput by remember(url) { mutableStateOf(url) }

    val isDark = MaterialTheme.colorScheme.background.red < 0.5f

    val glassPillColor = if (isDark) {
        Color(0xFF0A1D18).copy(alpha = 0.52f)
    } else {
        Color(0xFFF8FAFC).copy(alpha = 0.62f)
    }

    val glassButtonColor = if (isDark) {
        Color(0xFF0D241E).copy(alpha = 0.56f)
    } else {
        Color.White.copy(alpha = 0.66f)
    }

    val glassHighlightBorder = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.30f),
                Color(0xFF34D399).copy(alpha = 0.14f),
                Color.White.copy(alpha = 0.06f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.90f),
                Color(0xFF0F172A).copy(alpha = 0.10f)
            )
        )
    }

    val accentColor = if (isDark) {
        Color(0xFF34D399)
    } else {
        Color(0xFF059669)
    }

    val textColor = MaterialTheme.colorScheme.onSurface

    val normalizedProgress = if (progress > 1f) {
        (progress / 100f).coerceIn(0f, 1f)
    } else {
        progress.coerceIn(0f, 1f)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Left floating glass circle
            Box(modifier = Modifier.size(46.dp)) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(CircleShape)
                        .glassLayerBlur(20f)
                        .background(glassButtonColor)
                )
                Surface(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { engineMenuExpanded = true },
                    shape = CircleShape,
                    color = Color.Transparent,
                    shadowElevation = 0.dp,
                    border = BorderStroke(1.dp, glassHighlightBorder)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(searchEngine.icon, fontSize = 13.sp)
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Engine",
                            modifier = Modifier.size(12.dp),
                            tint = textColor.copy(alpha = 0.78f)
                        )
                    }
                }

                DropdownMenu(
                    expanded = engineMenuExpanded,
                    onDismissRequest = { engineMenuExpanded = false },
                    modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                ) {
                    MockData.searchEngines.forEach { engine ->
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(engine.icon, fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = engine.name,
                                        fontWeight = if (engine.id == searchEngine.id) FontWeight.Bold else FontWeight.Normal,
                                        color = if (engine.id == searchEngine.id) accentColor else textColor
                                    )
                                }
                            },
                            onClick = {
                                onEngineSelected(engine)
                                engineMenuExpanded = false
                            }
                        )
                    }
                }
            }

            // Center Liquid Glass Address Pill
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(CircleShape)
                        .glassLayerBlur(22f)
                        .background(glassPillColor)
                )
                Surface(
                    modifier = Modifier.matchParentSize(),
                    shape = CircleShape,
                    color = Color.Transparent,
                    shadowElevation = 0.dp,
                    border = BorderStroke(1.dp, glassHighlightBorder)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp)
                    ) {
                        if (textInput.startsWith("https://")) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "SSL Secure",
                                tint = SecureLockGreen,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .onFocusChanged { focusState -> isFocused = focusState.isFocused },
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (textInput.isEmpty()) {
                                Text(
                                    text = "Search or enter address...",
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = textColor.copy(alpha = 0.55f)
                                )
                            }

                            BasicTextField(
                                value = textInput,
                                onValueChange = { updated -> textInput = updated },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = textColor,
                                    fontSize = 12.5.sp
                                ),
                                cursorBrush = SolidColor(accentColor),
                                keyboardOptions = KeyboardOptions(
                                    imeAction = ImeAction.Search,
                                    keyboardType = KeyboardType.Uri
                                ),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        focusManager.clearFocus()
                                        onQuerySubmit(textInput)
                                    }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (isFocused && textInput.isNotEmpty()) {
                            IconButton(
                                onClick = { textInput = "" },
                                modifier = Modifier.size(26.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Clear,
                                    contentDescription = "Clear",
                                    tint = textColor.copy(alpha = 0.75f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(4.dp))

                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(accentColor)
                                    .clickable {
                                        focusManager.clearFocus()
                                        onQuerySubmit(textInput)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Go",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        } else {
                            IconButton(
                                onClick = onBookmarkToggle,
                                modifier = Modifier.size(26.dp)
                            ) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                                    contentDescription = "Bookmark",
                                    tint = if (isBookmarked) accentColor else textColor.copy(alpha = 0.8f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Right floating glass circle
            Box(modifier = Modifier.size(46.dp)) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(CircleShape)
                        .glassLayerBlur(20f)
                        .background(glassButtonColor)
                )
                Surface(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { onReload() },
                    shape = CircleShape,
                    color = Color.Transparent,
                    shadowElevation = 0.dp,
                    border = BorderStroke(1.dp, glassHighlightBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Reload",
                            tint = textColor.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        if (isLoading) {
            Spacer(modifier = Modifier.height(3.dp))
            LinearProgressIndicator(
                progress = { normalizedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .padding(horizontal = 14.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = accentColor,
                trackColor = accentColor.copy(alpha = 0.18f)
            )
        }
    }
}
