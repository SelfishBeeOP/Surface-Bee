package com.agon.app.ui.screens

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.agon.app.data.BookmarkItem
import com.agon.app.data.RecentVisitedItem
import com.agon.app.ui.components.*
import com.agon.app.ui.theme.*
import com.agon.app.viewmodel.BrowserViewModel

private const val DAY_CITY_WALLPAPER =
    "https://images.unsplash.com/photo-1477959858617-67f85cf4f1df?auto=format&fit=crop&w=1080&q=80"
private const val NIGHT_CITY_WALLPAPER =
    "https://images.unsplash.com/photo-1519501025264-65ba15a82390?auto=format&fit=crop&w=1080&q=80"

private data class HomePalette(
    val isDark: Boolean,
    val baseBg: Color,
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
            baseBg = Color(0xFF0A0D14),
            surfaceGlass = Color(0xFF151C2B).copy(alpha = 0.80f),
            surfaceElevated = Color(0xFF1D263B),
            sheetBg = Color(0xFF111622),
            accentPrimary = Color(0xFF60A5FA),
            accentViolet = Color(0xFFA855F7),
            textPrimary = Color(0xFFF8FAFC),
            textSecondary = Color(0xFFCBD5E1),
            glassBorder = Color.White.copy(alpha = 0.16f)
        )
    } else {
        HomePalette(
            isDark = false,
            baseBg = Color(0xFFF4F6FA),
            surfaceGlass = Color.White.copy(alpha = 0.86f),
            surfaceElevated = Color.White,
            sheetBg = Color(0xFFF8FAFC),
            accentPrimary = Color(0xFF2563EB),
            accentViolet = Color(0xFF7C3AED),
            textPrimary = Color(0xFF0F172A),
            textSecondary = Color(0xFF334155),
            glassBorder = Color.White.copy(alpha = 0.90f)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: BrowserViewModel,
    onNavigateBrowserView: () -> Unit,
    onNavigateSettingsScreen: () -> Unit
) {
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

    var userName by remember { mutableStateOf("Techie") }
    var tempUserName by remember { mutableStateOf("Techie") }

    var showCanvasSpeedDial by remember { mutableStateOf(false) }
    var showCanvasMarket by remember { mutableStateOf(false) }
    var showCanvasHistory by remember { mutableStateOf(false) }
    var showCanvasBookmarks by remember { mutableStateOf(false) }
    var showCanvasWeb3 by remember { mutableStateOf(false) }

    var showWidgetCustomizer by remember { mutableStateOf(false) }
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
            FrostedGlassyReflectionBottomBar(
                isDark = isDark,
                palette = palette,
                onHome = {},
                onSearch = {
                    viewModel.setSearchQuery("")
                    onNavigateBrowserView()
                },
                onCenterAction = {
                    viewModel.submitSearch("https://chatgpt.com")
                    onNavigateBrowserView()
                },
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(430.dp)
            ) {
                AsyncImage(
                    model = if (isDark) NIGHT_CITY_WALLPAPER else DAY_CITY_WALLPAPER,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = if (isDark) listOf(
                                    Color(0xFF0A0D14).copy(alpha = 0.72f),
                                    Color(0xFF0A0D14).copy(alpha = 0.52f),
                                    palette.baseBg
                                ) else listOf(
                                    Color.White.copy(alpha = 0.78f),
                                    Color.White.copy(alpha = 0.48f),
                                    palette.baseBg
                                )
                            )
                        )
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(
                    start = 18.dp,
                    end = 18.dp,
                    top = 6.dp,
                    bottom = 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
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
                                        listOf(Color(0xFF3B82F6), Color(0xFF8B5CF6))
                                    )
                                )
                                .border(1.2.dp, palette.glassBorder, CircleShape)
                                .clickable {
                                    tempUserName = userName
                                    showProfile = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "Profile",
                                tint = Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassIconPill(
                                icon = Icons.Outlined.DashboardCustomize,
                                contentDescription = "Customize Home Widgets",
                                tint = Color(0xFF38BDF8),
                                palette = palette
                            ) {
                                showWidgetCustomizer = true
                            }

                            GlassIconPill(
                                icon = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                contentDescription = "Toggle Day/Night",
                                tint = if (isDark) Color(0xFFFBBF24) else Color(0xFF6366F1),
                                palette = palette
                            ) {
                                viewModel.setThemeMode(if (isDark) ThemeMode.LIGHT else ThemeMode.DARK)
                            }

                            GlassIconPill(
                                icon = Icons.Outlined.Settings,
                                contentDescription = "Settings",
                                tint = Color(0xFFC084FC),
                                palette = palette
                            ) {
                                onNavigateSettingsScreen()
                            }
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Hi $userName!",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.textPrimary,
                            letterSpacing = (-0.6).sp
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
                                    if (isDark) Color(0xFF171F32).copy(alpha = 0.90f)
                                    else Color.White.copy(alpha = 0.96f)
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
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            viewModel.setSearchEngine(searchEngine)
                                            viewModel.submitSearch(
                                                searchQuery.ifBlank { "https://www.google.com" }
                                            )
                                            onNavigateBrowserView()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    GradientGoogleGIcon(modifier = Modifier.size(24.dp))
                                }

                                Spacer(Modifier.width(11.dp))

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
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        viewModel.submitSearch("Google Lens")
                                        onNavigateBrowserView()
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    GoogleLensIcon(modifier = Modifier.size(21.dp))
                                }

                                IconButton(
                                    onClick = {
                                        viewModel.submitSearch("Voice Search")
                                        onNavigateBrowserView()
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    GoogleWidgetMicIcon(modifier = Modifier.size(21.dp))
                                }
                            }
                        }
                    }
                }

                if (showCanvasSpeedDial) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            HomeSectionTitle("Favorites", "+ Add", palette) { showAddDial = true }
                            if (speedDials.isEmpty()) {
                                HomeEmptyCard("No shortcuts pinned", "Tap + Add to save your go-to websites.", palette)
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    speedDials.take(4).forEach { dial ->
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable {
                                                    viewModel.submitSearch(dial.url)
                                                    onNavigateBrowserView()
                                                },
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(58.dp)
                                                    .shadow(
                                                        elevation = if (isDark) 10.dp else 6.dp,
                                                        shape = RoundedCornerShape(20.dp),
                                                        spotColor = dial.color.copy(alpha = 0.45f)
                                                    )
                                                    .clip(RoundedCornerShape(20.dp))
                                                    .background(
                                                        Brush.verticalGradient(
                                                            colors = if (isDark) listOf(
                                                                dial.color.copy(alpha = 0.28f),
                                                                Color(0xFF151C2C)
                                                            ) else listOf(
                                                                Color.White,
                                                                dial.color.copy(alpha = 0.14f)
                                                            )
                                                        )
                                                    )
                                                    .border(
                                                        width = 1.dp,
                                                        brush = Brush.verticalGradient(
                                                            listOf(
                                                                dial.color.copy(alpha = 0.55f),
                                                                dial.color.copy(alpha = 0.12f)
                                                            )
                                                        ),
                                                        shape = RoundedCornerShape(20.dp)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = dial.iconLetter,
                                                    fontSize = 22.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = if (isDark) Color.White else dial.color
                                                )
                                            }
                                            Spacer(Modifier.height(7.dp))
                                            Text(
                                                text = dial.title,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = palette.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (showCanvasMarket) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            HomeSectionTitle("Market Watch", "Charts", palette) {
                                viewModel.submitSearch("https://www.tradingview.com")
                                onNavigateBrowserView()
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(marketWatchList) { ticker ->
                                    val trendColor = if (ticker.isPositive) Color(0xFF10B981) else Color(0xFFF43F5E)
                                    Box(
                                        modifier = Modifier
                                            .width(156.dp)
                                            .shadow(if (isDark) 8.dp else 4.dp, RoundedCornerShape(22.dp))
                                            .clip(RoundedCornerShape(22.dp))
                                            .background(
                                                Brush.verticalGradient(
                                                    if (isDark) listOf(
                                                        Color(0xFF182034),
                                                        Color(0xFF111624)
                                                    ) else listOf(
                                                        Color.White,
                                                        Color(0xFFF8FAFC)
                                                    )
                                                )
                                            )
                                            .border(1.dp, palette.glassBorder, RoundedCornerShape(22.dp))
                                            .clickable {
                                                viewModel.submitSearch(ticker.searchQuery)
                                                onNavigateBrowserView()
                                            }
                                            .padding(14.dp)
                                    ) {
                                        Column {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = ticker.symbol,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 14.sp,
                                                    color = palette.textPrimary
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(trendColor.copy(alpha = 0.16f))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = ticker.change,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.sp,
                                                        color = trendColor
                                                    )
                                                }
                                            }
                                            Text(
                                                text = ticker.name,
                                                fontSize = 11.sp,
                                                color = palette.textSecondary
                                            )
                                            Spacer(Modifier.height(10.dp))

                                            SparklineChart(
                                                points = ticker.points,
                                                lineColor = trendColor,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(28.dp)
                                            )

                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                text = ticker.price,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 16.sp,
                                                color = palette.textPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (showCanvasHistory) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HomeSectionTitle("Recent History", "All", palette) {
                                showHistorySheet = true
                            }
                            if (recents.isEmpty()) {
                                HomeEmptyCard("No browsing history", "Pages you visit will appear here.", palette)
                            } else {
                                recents.take(4).forEach { recent ->
                                    HomeRecentRow(recent, palette) {
                                        viewModel.submitSearch(recent.url)
                                        onNavigateBrowserView()
                                    }
                                }
                            }
                        }
                    }
                }

                if (showCanvasBookmarks) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HomeSectionTitle("Bookmarks", "All (${bookmarks.size})", palette) {
                                showBookmarksSheet = true
                            }
                            if (bookmarks.isEmpty()) {
                                HomeEmptyCard("No bookmarks saved", "Saved pages will show up here.", palette)
                            } else {
                                bookmarks.take(3).forEach { bookmark ->
                                    HomeBookmarkRow(
                                        bookmark = bookmark,
                                        palette = palette,
                                        onClick = {
                                            viewModel.submitSearch(bookmark.url)
                                            onNavigateBrowserView()
                                        },
                                        onDelete = { viewModel.removeBookmark(bookmark.id) }
                                    )
                                }
                            }
                        }
                    }
                }

                if (showCanvasWeb3) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HomeSectionTitle("Web3 Discovery", "Explore", palette) {
                                viewModel.submitSearch("https://dappradar.com")
                                onNavigateBrowserView()
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(dApps) { app ->
                                    Box(
                                        modifier = Modifier
                                            .width(205.dp)
                                            .shadow(if (isDark) 8.dp else 4.dp, RoundedCornerShape(22.dp))
                                            .clip(RoundedCornerShape(22.dp))
                                            .background(palette.surfaceElevated)
                                            .border(1.dp, palette.glassBorder, RoundedCornerShape(22.dp))
                                            .clickable {
                                                viewModel.submitSearch(app.url)
                                                onNavigateBrowserView()
                                            }
                                            .padding(14.dp)
                                    ) {
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    Modifier
                                                        .size(36.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(
                                                            Brush.linearGradient(
                                                                listOf(palette.accentPrimary, palette.accentViolet)
                                                            )
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        app.iconLetter,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                Spacer(Modifier.width(10.dp))
                                                Column {
                                                    Text(
                                                        app.title,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.5.sp,
                                                        color = palette.textPrimary
                                                    )
                                                    Text(
                                                        app.chain,
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = palette.accentPrimary
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                app.description,
                                                fontSize = 11.sp,
                                                color = palette.textSecondary,
                                                maxLines = 2
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showWidgetCustomizer) {
        ModalBottomSheet(
            onDismissRequest = { showWidgetCustomizer = false },
            containerColor = palette.sheetBg,
            contentColor = palette.textPrimary,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Home Canvas Layout",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary
                )
                Text(
                    text = "Toggle widgets on or off—turn all off for a pure minimal canvas.",
                    fontSize = 12.sp,
                    color = palette.textSecondary
                )

                WidgetToggleRow(
                    icon = Icons.Outlined.Apps,
                    title = "Favorites / Speed Dial",
                    subtitle = "Quick-launch tiles for your top sites",
                    checked = showCanvasSpeedDial,
                    palette = palette,
                    onCheckedChange = { showCanvasSpeedDial = it }
                )

                WidgetToggleRow(
                    icon = Icons.Outlined.ShowChart,
                    title = "Stock & Crypto Market",
                    subtitle = "Live sparkline cards (BTC, ETH, NVDA, AAPL)",
                    checked = showCanvasMarket,
                    palette = palette,
                    onCheckedChange = { showCanvasMarket = it }
                )

                WidgetToggleRow(
                    icon = Icons.Outlined.History,
                    title = "History",
                    subtitle = "Recently visited pages",
                    checked = showCanvasHistory,
                    palette = palette,
                    onCheckedChange = { showCanvasHistory = it }
                )

                WidgetToggleRow(
                    icon = Icons.Outlined.BookmarkBorder,
                    title = "Bookmarks",
                    subtitle = "Your saved favorite pages",
                    checked = showCanvasBookmarks,
                    palette = palette,
                    onCheckedChange = { showCanvasBookmarks = it }
                )

                WidgetToggleRow(
                    icon = Icons.Outlined.Explore,
                    title = "Web3 Discovery",
                    subtitle = "Decentralized apps & tools",
                    checked = showCanvasWeb3,
                    palette = palette,
                    onCheckedChange = { showCanvasWeb3 = it }
                )
            }
        }
    }

    if (showTabs) {
        ModalBottomSheet(
            onDismissRequest = { showTabs = false },
            containerColor = palette.sheetBg,
            contentColor = palette.textPrimary,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            TabSwitcherSheet(
                tabs = tabs,
                onSelectTab = {
                    viewModel.openTab(it)
                    showTabs = false
                    onNavigateBrowserView()
                },
                onCloseTab = { viewModel.closeTab(it) },
                onNewTab = {
                    viewModel.addNewTab()
                    showTabs = false
                    onNavigateBrowserView()
                }
            )
        }
    }

    if (showBookmarksSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBookmarksSheet = false },
            containerColor = palette.sheetBg,
            contentColor = palette.textPrimary,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    "All Bookmarks (${bookmarks.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
                Spacer(Modifier.height(14.dp))
                if (bookmarks.isEmpty()) {
                    HomeEmptyCard("No bookmarks saved", "Save pages to find them here.", palette)
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 500.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(bookmarks, key = { it.id }) { bookmark ->
                            HomeBookmarkRow(
                                bookmark = bookmark,
                                palette = palette,
                                onClick = {
                                    viewModel.submitSearch(bookmark.url)
                                    showBookmarksSheet = false
                                    onNavigateBrowserView()
                                },
                                onDelete = { viewModel.removeBookmark(bookmark.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            containerColor = palette.sheetBg,
            contentColor = palette.textPrimary,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Browsing History",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    TextButton(onClick = { viewModel.clearHistory() }) {
                        Text("Clear All", color = palette.accentPrimary)
                    }
                }
                if (recents.isEmpty()) {
                    HomeEmptyCard("History is empty", "Your browsing history will appear here.", palette)
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 500.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(recents, key = { it.id }) { recent ->
                            HomeRecentRow(recent, palette) {
                                viewModel.submitSearch(recent.url)
                                showHistorySheet = false
                                onNavigateBrowserView()
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMoreMenu) {
        ModalBottomSheet(
            onDismissRequest = { showMoreMenu = false },
            containerColor = palette.sheetBg,
            contentColor = palette.textPrimary,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = palette.surfaceElevated,
                        modifier = Modifier
                            .size(42.dp)
                            .clickable {
                                showMoreMenu = false
                                onNavigateSettingsScreen()
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Outlined.Settings,
                                contentDescription = "Settings",
                                tint = Color(0xFFC084FC)
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = palette.surfaceElevated,
                        modifier = Modifier
                            .size(42.dp)
                            .clickable {
                                showMoreMenu = false
                                tempUserName = userName
                                showProfile = true
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Outlined.Person,
                                contentDescription = "Account",
                                tint = Color(0xFF38BDF8)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdaptiveSheetMiniAction(
                        icon = Icons.Outlined.Download,
                        label = "Downloads",
                        iconTint = Color(0xFF38BDF8),
                        palette = palette,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showMoreMenu = false
                            viewModel.submitSearch("chrome://downloads")
                            onNavigateBrowserView()
                        }
                    )
                    AdaptiveSheetMiniAction(
                        icon = Icons.Outlined.History,
                        label = "History",
                        iconTint = Color(0xFFF59E0B),
                        palette = palette,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showMoreMenu = false
                            showHistorySheet = true
                        }
                    )
                    AdaptiveSheetMiniAction(
                        icon = Icons.Outlined.BookmarkBorder,
                        label = "Bookmarks",
                        iconTint = Color(0xFFA855F7),
                        palette = palette,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showMoreMenu = false
                            showBookmarksSheet = true
                        }
                    )
                }

                Text(
                    "Quick Controls",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = palette.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdaptiveUtilityTile(
                        icon = Icons.Outlined.DashboardCustomize,
                        label = "Widgets",
                        iconTint = Color(0xFF38BDF8),
                        palette = palette,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showMoreMenu = false
                            showWidgetCustomizer = true
                        }
                    )
                    AdaptiveUtilityTile(
                        icon = Icons.Outlined.ShowChart,
                        label = "Markets",
                        iconTint = Color(0xFF10B981),
                        palette = palette,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showMoreMenu = false
                            showCanvasMarket = true
                        }
                    )
                    AdaptiveUtilityTile(
                        icon = Icons.Outlined.AddLink,
                        label = "Add Dial",
                        iconTint = Color(0xFFF59E0B),
                        palette = palette,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showMoreMenu = false
                            showAddDial = true
                        }
                    )
                    AdaptiveUtilityTile(
                        icon = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        label = if (isDark) "Day Mode" else "Night Mode",
                        iconTint = if (isDark) Color(0xFFFBBF24) else Color(0xFF6366F1),
                        palette = palette,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            viewModel.setThemeMode(if (isDark) ThemeMode.LIGHT else ThemeMode.DARK)
                            showMoreMenu = false
                        }
                    )
                }
            }
        }
    }

    if (showAddDial) {
        AlertDialog(
            onDismissRequest = { showAddDial = false },
            containerColor = palette.surfaceElevated,
            titleContentColor = palette.textPrimary,
            textContentColor = palette.textSecondary,
            title = { Text("Add Favorite Site") },
            text = {
                Column {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Website Title") },
                        singleLine = true
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newUrl,
                        onValueChange = { newUrl = it },
                        label = { Text("Website URL") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.addSpeedDial(newTitle, newUrl)
                    showCanvasSpeedDial = true
                    newTitle = ""
                    newUrl = ""
                    showAddDial = false
                }) { Text("Add", color = palette.accentPrimary) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDial = false }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            }
        )
    }

    if (showProfile) {
        AlertDialog(
            onDismissRequest = { showProfile = false },
            containerColor = palette.surfaceElevated,
            titleContentColor = palette.textPrimary,
            textContentColor = palette.textSecondary,
            title = { Text("Account & Greeting") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Set your display name for the home screen:",
                        fontSize = 12.sp,
                        color = palette.textSecondary
                    )
                    OutlinedTextField(
                        value = tempUserName,
                        onValueChange = { tempUserName = it },
                        label = { Text("Your Name") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (tempUserName.isNotBlank()) {
                        userName = tempUserName.trim()
                    }
                    showProfile = false
                }) {
                    Text("Save", color = palette.accentPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showProfile = false }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun GradientGoogleGIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeW = size.minDimension * 0.19f
        val inset = strokeW * 0.55f
        val arcSize = Size(size.width - inset * 2, size.height - inset * 2)

        val gradientBrush = Brush.sweepGradient(
            colors = listOf(
                Color(0xFF4285F4),
                Color(0xFFEA4335),
                Color(0xFFFBBC05),
                Color(0xFF34A853),
                Color(0xFF4285F4)
            )
        )

        drawArc(
            brush = gradientBrush,
            startAngle = 36f,
            sweepAngle = 296f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )

        drawLine(
            brush = Brush.horizontalGradient(
                listOf(Color(0xFF4285F4), Color(0xFF34A853))
            ),
            start = Offset(size.width * 0.52f, size.height * 0.50f),
            end = Offset(size.width - inset * 0.4f, size.height * 0.50f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun GoogleLensIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeW = size.minDimension * 0.11f
        val pad = size.minDimension * 0.12f
        val bracketLen = size.minDimension * 0.24f
        val r = size.minDimension * 0.18f

        val red = Color(0xFFEA4335)
        val yellow = Color(0xFFFBBC05)
        val blue = Color(0xFF4285F4)
        val green = Color(0xFF34A853)

        drawPath(
            path = Path().apply {
                moveTo(pad, pad + bracketLen)
                lineTo(pad, pad + r)
                quadraticTo(pad, pad, pad + r, pad)
                lineTo(pad + bracketLen, pad)
            },
            color = red,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )

        drawPath(
            path = Path().apply {
                moveTo(size.width - pad - bracketLen, pad)
                lineTo(size.width - pad - r, pad)
                quadraticTo(size.width - pad, pad, size.width - pad, pad + r)
                lineTo(size.width - pad, pad + bracketLen)
            },
            color = yellow,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )

        drawPath(
            path = Path().apply {
                moveTo(pad, size.height - pad - bracketLen)
                lineTo(pad, size.height - pad - r)
                quadraticTo(pad, size.height - pad, pad + r, size.height - pad)
                lineTo(pad + bracketLen, size.height - pad)
            },
            color = blue,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )

        drawCircle(
            color = blue,
            radius = size.minDimension * 0.21f,
            center = Offset(size.width * 0.5f, size.height * 0.5f),
            style = Stroke(width = strokeW)
        )

        drawCircle(
            color = green,
            radius = size.minDimension * 0.085f,
            center = Offset(
                size.width - pad - size.minDimension * 0.06f,
                size.height - pad - size.minDimension * 0.06f
            )
        )
    }
}

@Composable
private fun GoogleWidgetMicIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val capsuleW = w * 0.34f
        val capsuleH = h * 0.48f
        val capsuleLeft = (w - capsuleW) / 2f
        val capsuleTop = h * 0.10f
        val strokeW = w * 0.11f

        drawRoundRect(
            color = Color(0xFF4285F4),
            topLeft = Offset(capsuleLeft, capsuleTop),
            size = Size(capsuleW, capsuleH),
            cornerRadius = CornerRadius(capsuleW / 2f, capsuleW / 2f)
        )

        drawRect(
            color = Color(0xFFEA4335),
            topLeft = Offset(capsuleLeft, capsuleTop + capsuleH * 0.52f),
            size = Size(capsuleW * 0.55f, capsuleH * 0.22f)
        )
        drawRect(
            color = Color(0xFFFBBC05),
            topLeft = Offset(capsuleLeft + capsuleW * 0.45f, capsuleTop + capsuleH * 0.52f),
            size = Size(capsuleW * 0.55f, capsuleH * 0.22f)
        )

        drawArc(
            color = Color(0xFF34A853),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.24f, h * 0.34f),
            size = Size(w * 0.52f, h * 0.42f),
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )

        drawLine(
            color = Color(0xFFEA4335),
            start = Offset(w * 0.5f, h * 0.76f),
            end = Offset(w * 0.5f, h * 0.90f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(w * 0.34f, h * 0.90f),
            end = Offset(w * 0.66f, h * 0.90f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun SparklineChart(
    points: List<Float>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val stepX = size.width / (points.size - 1)
        val path = Path()
        val fillPath = Path()

        points.forEachIndexed { index, value ->
            val x = index * stepX
            val y = size.height * (1f - value.coerceIn(0.05f, 0.95f))
            if (index == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, size.height)
                fillPath.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
            if (index == points.lastIndex) {
                fillPath.lineTo(x, size.height)
                fillPath.close()
            }
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                listOf(lineColor.copy(alpha = 0.25f), Color.Transparent)
            )
        )
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun GlassIconPill(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    palette: HomePalette,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(palette.surfaceGlass)
            .border(1.dp, palette.glassBorder, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(19.dp)
        )
    }
}

/**
 * Clear Frosted Glassy White Bottom Bar with Interactive Touch/Drag Reflection
 */
@Composable
private fun FrostedGlassyReflectionBottomBar(
    isDark: Boolean,
    palette: HomePalette,
    onHome: () -> Unit,
    onSearch: () -> Unit,
    onCenterAction: () -> Unit,
    onTabs: () -> Unit,
    onApps: () -> Unit
) {
    var selectedIndex by remember { mutableIntStateOf(0) }
    var barSize by remember { mutableStateOf(IntSize.Zero) }
    var touchX by remember { mutableFloatStateOf(0f) }
    var touchY by remember { mutableFloatStateOf(0f) }
    var isTouching by remember { mutableStateOf(false) }

    val animatedTouchX by animateFloatAsState(
        targetValue = if (barSize.width > 0) {
            if (isTouching) touchX else barSize.width * 0.5f
        } else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "reflectionX"
    )
    val animatedTouchY by animateFloatAsState(
        targetValue = if (barSize.height > 0) {
            if (isTouching) touchY else barSize.height * 0.25f
        } else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "reflectionY"
    )
    val reflectionAlpha by animateFloatAsState(
        targetValue = if (isTouching) 0.55f else 0.22f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "reflectionAlpha"
    )

    val barShape = RoundedCornerShape(30.dp)

    val frostyWhiteBody = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isDark) 0.24f else 0.78f),
            Color.White.copy(alpha = if (isDark) 0.14f else 0.62f),
            Color.White.copy(alpha = if (isDark) 0.18f else 0.70f)
        )
    )

    val glassEdgeBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isDark) 0.55f else 0.95f),
            Color.White.copy(alpha = if (isDark) 0.15f else 0.55f),
            Color.White.copy(alpha = if (isDark) 0.35f else 0.85f)
        )
    )

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.graphicsLayer {
            renderEffect = RenderEffect
                .createBlurEffect(18f, 18f, Shader.TileMode.CLAMP)
                .asComposeRenderEffect()
        }
    } else {
        Modifier
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .padding(top = 10.dp, bottom = 22.dp)
            .onSizeChanged {
                barSize = it
                if (touchX == 0f) {
                    touchX = it.width * 0.5f
                    touchY = it.height * 0.25f
                }
            }
            .shadow(
                elevation = if (isDark) 14.dp else 8.dp,
                shape = barShape,
                ambientColor = Color.Black.copy(alpha = 0.25f)
            )
            .clip(barShape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { offset ->
                        touchX = offset.x
                        touchY = offset.y
                        isTouching = true
                        tryAwaitRelease()
                        isTouching = false
                    }
                )
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        touchX = offset.x
                        touchY = offset.y
                        isTouching = true
                    },
                    onDragEnd = { isTouching = false },
                    onDragCancel = { isTouching = false },
                    onDrag = { change, _ ->
                        change.consume()
                        touchX = change.position.x
                        touchY = change.position.y
                    }
                )
            }
    ) {
        // Frosted Glassy White Layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(blurModifier)
                .background(frostyWhiteBody)
        )

        // Interactive Finger Reflection Highlight on the Glass
        Canvas(modifier = Modifier.matchParentSize()) {
            val radius = (size.width * 0.34f).coerceAtLeast(120f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = reflectionAlpha),
                        Color.White.copy(alpha = reflectionAlpha * 0.45f),
                        Color.Transparent
                    ),
                    center = Offset(animatedTouchX, animatedTouchY),
                    radius = radius
                ),
                radius = radius,
                center = Offset(animatedTouchX, animatedTouchY)
            )
        }

        // Crisp Glass Rim Border (No heavy inner pill around items)
        Box(
            modifier = Modifier
                .matchParentSize()
                .border(width = 1.1.dp, brush = glassEdgeBrush, shape = barShape)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CleanGlassNavItem(
                icon = if (selectedIndex == 0) Icons.Filled.Home else Icons.Outlined.Home,
                label = "Home",
                activeTint = Color(0xFF2563EB),
                selected = selectedIndex == 0,
                palette = palette,
                onClick = {
                    selectedIndex = 0
                    onHome()
                }
            )

            CleanGlassNavItem(
                icon = Icons.Outlined.Search,
                label = "Search",
                activeTint = Color(0xFF3B82F6),
                selected = selectedIndex == 1,
                palette = palette,
                onClick = {
                    selectedIndex = 1
                    onSearch()
                }
            )

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = CircleShape,
                        spotColor = Color(0xFF9333EA).copy(alpha = 0.55f)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFA855F7), Color(0xFF6D28D9))
                        )
                    )
                    .clickable { onCenterAction() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Quick Actions",
                    tint = Color.White,
                    modifier = Modifier.size(21.dp)
                )
            }

            CleanGlassNavItem(
                icon = Icons.Outlined.Tab,
                label = "Tabs",
                activeTint = Color(0xFF9333EA),
                selected = selectedIndex == 3,
                palette = palette,
                onClick = {
                    selectedIndex = 3
                    onTabs()
                }
            )

            CleanGlassNavItem(
                icon = Icons.Outlined.GridView,
                label = "Apps",
                activeTint = Color(0xFF6366F1),
                selected = selectedIndex == 4,
                palette = palette,
                onClick = {
                    selectedIndex = 4
                    onApps()
                }
            )
        }
    }
}

@Composable
private fun CleanGlassNavItem(
    icon: ImageVector,
    label: String,
    activeTint: Color,
    selected: Boolean,
    palette: HomePalette,
    onClick: () -> Unit
) {
    val contentTint = if (selected) activeTint else palette.textPrimary.copy(alpha = 0.72f)

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = contentTint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = contentTint
        )
    }
}

@Composable
private fun WidgetToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    palette: HomePalette,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.surfaceElevated,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, palette.glassBorder, RoundedCornerShape(18.dp))
            .clickable { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = palette.accentPrimary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = palette.textPrimary)
                Text(subtitle, fontSize = 11.sp, color = palette.textSecondary)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

@Composable
private fun AdaptiveSheetMiniAction(
    icon: ImageVector,
    label: String,
    iconTint: Color,
    palette: HomePalette,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.surfaceElevated,
        modifier = modifier
            .border(1.dp, palette.glassBorder, RoundedCornerShape(18.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = palette.textPrimary
            )
        }
    }
}

@Composable
private fun AdaptiveUtilityTile(
    icon: ImageVector,
    label: String,
    iconTint: Color,
    palette: HomePalette,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = palette.surfaceElevated,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .border(1.dp, palette.glassBorder, RoundedCornerShape(18.dp))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            label,
            fontSize = 11.sp,
            color = palette.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun HomeSectionTitle(
    title: String,
    action: String?,
    palette: HomePalette,
    onAction: (() -> Unit)?
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary
        )
        if (action != null && onAction != null) {
            Text(
                action,
                modifier = Modifier.clickable { onAction() },
                color = palette.accentPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun HomeEmptyCard(title: String, subtitle: String, palette: HomePalette) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, palette.glassBorder, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = palette.surfaceElevated
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, fontSize = 12.sp, color = palette.textSecondary)
        }
    }
}

@Composable
private fun HomeBookmarkRow(
    bookmark: BookmarkItem,
    palette: HomePalette,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, palette.glassBorder, RoundedCornerShape(18.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        color = palette.surfaceElevated
    ) {
        Row(
            Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Bookmark, contentDescription = null, tint = palette.accentPrimary)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    bookmark.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    bookmark.url,
                    fontSize = 11.sp,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Remove",
                    tint = palette.textSecondary
                )
            }
        }
    }
}

@Composable
private fun HomeRecentRow(
    recent: RecentVisitedItem,
    palette: HomePalette,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, palette.glassBorder, RoundedCornerShape(18.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        color = palette.surfaceElevated
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(palette.accentPrimary.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(recent.faviconText, color = palette.accentPrimary, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    recent.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    recent.url,
                    fontSize = 11.sp,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(recent.timestamp, fontSize = 10.sp, color = palette.textSecondary)
        }
    }
}
