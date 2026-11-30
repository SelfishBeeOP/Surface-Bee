package com.agon.app.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agon.app.data.BookmarkItem
import com.agon.app.data.RecentVisitedItem
import com.agon.app.ui.components.*
import com.agon.app.ui.theme.*
import com.agon.app.viewmodel.BrowserViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

private data class HomePalette(
    val isDark: Boolean,
    val baseBg: Color,
    val heroTop: Color,
    val heroMid: Color,
    val surfaceGlass: Color,
    val surfaceElevated: Color,
    val sheetBg: Color,
    val accentPrimary: Color,
    val accentViolet: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val glassBorder: Color
)

private fun getHomePalette(isDark: Boolean): HomePalette {
    return if (isDark) {
        HomePalette(
            isDark = true,
            baseBg = Color(0xFF090C14),
            heroTop = Color(0xFF1A233A),
            heroMid = Color(0xFF111726),
            surfaceGlass = Color(0xFF161D2E).copy(alpha = 0.80f),
            surfaceElevated = Color(0xFF1E273D),
            sheetBg = Color(0xFF111622),
            accentPrimary = Color(0xFF60A5FA),
            accentViolet = Color(0xFFA855F7),
            textPrimary = Color(0xFFF8FAFC),
            textSecondary = Color(0xFF94A3B8),
            glassBorder = Color.White.copy(alpha = 0.16f)
        )
    } else {
        HomePalette(
            isDark = false,
            baseBg = Color(0xFFF3F6FC),
            heroTop = Color(0xFFD5E3FA),
            heroMid = Color(0xFFE7EFFC),
            surfaceGlass = Color.White.copy(alpha = 0.88f),
            surfaceElevated = Color.White,
            sheetBg = Color(0xFFF8FAFC),
            accentPrimary = Color(0xFF2563EB),
            accentViolet = Color(0xFF7C3AED),
            textPrimary = Color(0xFF0F172A),
            textSecondary = Color(0xFF475569),
            glassBorder = Color.White.copy(alpha = 0.88f)
        )
    }
}

private data class MarketTicker(
    val symbol: String,
    val name: String,
    val price: String,
    val change: String,
    val isPositive: Boolean,
    val points: List<Float>,
    val searchQuery: String
)

private enum class WallpaperPreset {
    DEFAULT_AMBIENT,
    MIDNIGHT_AURORA,
    DAYLIGHT_SKY,
    CUSTOM_IMAGE
}

private fun extractDomain(rawUrl: String): String {
    val cleaned = rawUrl
        .removePrefix("https://")
        .removePrefix("http://")
        .removePrefix("www.")
    return cleaned.substringBefore("/").substringBefore("?").trim()
}

private fun buildFaviconUrl(rawUrl: String): String {
    val domain = extractDomain(rawUrl)
    if (domain.isBlank()) return ""
    return "https://www.google.com/s2/favicons?sz=128&domain=$domain"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: BrowserViewModel,
    onNavigateBrowserView: () -> Unit,
    onNavigateSettingsScreen: () -> Unit
) {
    val context = LocalContext.current
    val themeMode by viewModel.themeMode.collectAsState()
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemDark
    }
    val palette = remember(isDark) { getHomePalette(isDark) }

    val searchEngine by viewModel.searchEngine.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val speedDials by viewModel.speedDials.collectAsState()
    val bookmarks by viewModel.bookmarks.collectAsState()
    val recents by viewModel.recents.collectAsState()
    val dApps by viewModel.dApps.collectAsState()
    val tabs by viewModel.tabs.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()

    // Profile / Display Name
    var userName by remember { mutableStateOf("Techie") }
    var tempUserName by remember { mutableStateOf("Techie") }

    // Background Wallpaper State
    var wallpaperPreset by remember { mutableStateOf(WallpaperPreset.DEFAULT_AMBIENT) }
    var customWallpaperUri by remember { mutableStateOf<Uri?>(null) }
    var customWallpaperBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var wallpaperDimAlpha by remember { mutableFloatStateOf(0.42f) }

    val wallpaperPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            customWallpaperUri = uri
            wallpaperPreset = WallpaperPreset.CUSTOM_IMAGE
        }
    }

    LaunchedEffect(customWallpaperUri) {
        val uri = customWallpaperUri ?: return@LaunchedEffect
        val decoded = withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            } catch (_: Exception) {
                null
            }
        }
        if (decoded != null) {
            customWallpaperBitmap = decoded
        }
    }

    // Customizable Canvas Widgets
    var showCanvasSpeedDial by remember { mutableStateOf(true) }
    var showCanvasMarket by remember { mutableStateOf(false) }
    var showCanvasHistory by remember { mutableStateOf(false) }
    var showCanvasBookmarks by remember { mutableStateOf(false) }
    var showCanvasWeb3 by remember { mutableStateOf(false) }

    var showWidgetCustomizer by remember { mutableStateOf(false) }
    var showWallpaperSheet by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showAddDial by remember { mutableStateOf(false) }
    var showProfile by remember { mutableStateOf(false) }
    var showTabs by remember { mutableStateOf(false) }
    var showBookmarksSheet by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newUrl by remember { mutableStateOf("") }

    val marketWatchList = remember {
        listOf(
            MarketTicker(
                "BTC", "Bitcoin", "$96,420", "+2.45%", true,
                listOf(0.25f, 0.35f, 0.30f, 0.55f, 0.50f, 0.78f, 0.92f),
                "https://www.tradingview.com/symbols/BTCUSDT/"
            ),
            MarketTicker(
                "ETH", "Ethereum", "$3,410", "+1.82%", true,
                listOf(0.30f, 0.28f, 0.45f, 0.42f, 0.65f, 0.70f, 0.85f),
                "https://www.tradingview.com/symbols/ETHUSDT/"
            ),
            MarketTicker(
                "NVDA", "NVIDIA", "$142.60", "-0.64%", false,
                listOf(0.82f, 0.75f, 0.78f, 0.60f, 0.55f, 0.48f, 0.40f),
                "https://www.tradingview.com/symbols/NASDAQ-NVDA/"
            ),
            MarketTicker(
                "AAPL", "Apple", "$234.15", "+0.95%", true,
                listOf(0.40f, 0.45f, 0.42f, 0.58f, 0.62f, 0.74f, 0.80f),
                "https://www.tradingview.com/symbols/NASDAQ-AAPL/"
            )
        )
    }

    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            snackbar.showSnackbar(it)
            viewModel.clearToast()
        }
    }

    Scaffold(
        containerColor = palette.baseBg,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            LiquidFrostedBottomBar(
                isDark = isDark,
                palette = palette,
                onHome = {},
                onSearch = {
                    viewModel.setSearchQuery("")
                    onNavigateBrowserView()
                },
                onCenterAction = { showMoreMenu = true },
                onTabs = { showTabs = true },
                onApps = { showMoreMenu = true }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.baseBg)
        ) {
            // Rich Background Layer: Custom Gallery Wallpaper OR Preset / Ambient Cityscape
            RichWallpaperBackground(
                isDark = isDark,
                palette = palette,
                preset = wallpaperPreset,
                customBitmap = customWallpaperBitmap,
                dimAlpha = wallpaperDimAlpha,
                modifier = Modifier.fillMaxSize()
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(
                    start = 18.dp,
                    end = 18.dp,
                    top = 8.dp,
                    bottom = 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 1. Top Bar: Profile Icon (Left) + Widgets, Wallpaper, Day/Night, Settings (Right)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .shadow(if (isDark) 8.dp else 4.dp, CircleShape)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            palette.accentPrimary.copy(alpha = 0.28f),
                                            palette.accentViolet.copy(alpha = 0.28f)
                                        )
                                    )
                                )
                                .background(palette.surfaceGlass)
                                .border(1.dp, palette.glassBorder, CircleShape)
                                .clickable {
                                    tempUserName = userName
                                    showProfile = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "Profile",
                                tint = palette.textPrimary,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            GlassIconPill(
                                icon = Icons.Outlined.Wallpaper,
                                contentDescription = "Change Wallpaper",
                                tint = palette.textPrimary,
                                palette = palette
                            ) {
                                showWallpaperSheet = true
                            }

                            GlassIconPill(
                                icon = Icons.Outlined.DashboardCustomize,
                                contentDescription = "Customize Home Widgets",
                                tint = palette.textPrimary,
                                palette = palette
                            ) {
                                showWidgetCustomizer = true
                            }

                            GlassIconPill(
                                icon = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                contentDescription = "Toggle Day/Night",
                                tint = if (isDark) Color(0xFFFBBF24) else Color(0xFF4F46E5),
                                palette = palette
                            ) {
                                viewModel.setThemeMode(if (isDark) ThemeMode.LIGHT else ThemeMode.DARK)
                            }

                            GlassIconPill(
                                icon = Icons.Outlined.Settings,
                                contentDescription = "Settings",
                                tint = palette.textPrimary,
                                palette = palette
                            ) {
                                onNavigateSettingsScreen()
                            }
                        }
                    }
                }

                // 2. Greeting ("Hi [Name]!") + Search Bar Directly Underneath
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Hi $userName!",
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.textPrimary,
                            letterSpacing = (-0.8).sp
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .shadow(
                                    elevation = if (isDark) 16.dp else 10.dp,
                                    shape = RoundedCornerShape(28.dp),
                                    ambientColor = Color.Black.copy(alpha = if (isDark) 0.5f else 0.12f),
                                    spotColor = palette.accentPrimary.copy(alpha = 0.18f)
                                )
                                .clip(RoundedCornerShape(28.dp))
                                .background(
                                    if (isDark) Color(0xFF171F32).copy(alpha = 0.88f)
                                    else Color.White.copy(alpha = 0.94f)
                                )
                                .border(
                                    width = 1.2.dp,
                                    brush = Brush.linearGradient(
                                        if (isDark) listOf(
                                            Color.White.copy(alpha = 0.28f),
                                            Color.White.copy(alpha = 0.06f)
                                        ) else listOf(
                                            Color.White,
                                            Color(0xFFCBD5E1).copy(alpha = 0.5f)
                                        )
                                    ),
                                    shape = RoundedCornerShape(28.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    Color(0xFF4285F4).copy(alpha = 0.18f),
                                                    Color(0xFF34A853).copy(alpha = 0.15f)
                                                )
                                            )
                                        )
                                        .clickable {
                                            viewModel.setSearchEngine(searchEngine)
                                            viewModel.submitSearch(
                                                searchQuery.ifBlank { "https://www.google.com" }
                                            )
                                            onNavigateBrowserView()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "G",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF4285F4)
                                    )
                                }

                                Spacer(Modifier.width(12.dp))

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onNavigateBrowserView() },
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Search or enter an address",
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = palette.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    } else {
                                        Text(
                                            text = searchQuery,
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Medium,
                               
