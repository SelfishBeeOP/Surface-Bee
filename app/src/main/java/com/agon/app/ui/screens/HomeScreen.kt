package com.agon.app.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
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
            surfaceGlass = Color(0xFF161D2E).copy(alpha = 0.78f),
            surfaceElevated = Color(0xFF1E273D),
            sheetBg = Color(0xFF111622),
            accentPrimary = Color(0xFF60A5FA),
            accentViolet = Color(0xFFA855F7),
            textPrimary = Color(0xFFF8FAFC),
            textSecondary = Color(0xFF94A3B8),
            glassBorder = Color.White.copy(alpha = 0.14f)
        )
    } else {
        HomePalette(
            isDark = false,
            baseBg = Color(0xFFF3F6FC),
            heroTop = Color(0xFFD5E3FA),
            heroMid = Color(0xFFE7EFFC),
            surfaceGlass = Color.White.copy(alpha = 0.86f),
            surfaceElevated = Color.White,
            sheetBg = Color(0xFFF8FAFC),
            accentPrimary = Color(0xFF2563EB),
            accentViolet = Color(0xFF7C3AED),
            textPrimary = Color(0xFF0F172A),
            textSecondary = Color(0xFF475569),
            glassBorder = Color.White.copy(alpha = 0.85f)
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

    // Logged-in / Profile Name
    var userName by remember { mutableStateOf("Techie") }
    var tempUserName by remember { mutableStateOf("Techie") }

    // Modular Canvas Widget Toggles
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
            AmbientHeroBackdrop(
                isDark = isDark,
                palette = palette,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(330.dp)
            )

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
                // 1. Top Bar: Profile/Man Icon (Left) + Customize, Day/Night, Settings (Right)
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
                                            palette.accentPrimary.copy(alpha = 0.25f),
                                            palette.accentViolet.copy(alpha = 0.25f)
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

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

                // 2. Greeting ("Hi [Name]!") + Search Bar Directly Below It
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
                                    if (isDark) Color(0xFF171F32).copy(alpha = 0.86f)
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
                                    Icon(
                                        imageVector = Icons.Outlined.CenterFocusWeak,
                                        contentDescription = "Visual Search",
                                        tint = palette.textSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        viewModel.submitSearch("Voice Search")
                                        onNavigateBrowserView()
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Mic,
                                        contentDescription = "Voice Search",
                                        tint = palette.accentPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Customizable Widgets Below Search Bar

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
                    palette = palette
                ) { showCanvasSpeedDial = it }

                WidgetToggleRow(
                    icon = Icons.Outlined.ShowChart,
                    title = "Stock & Crypto Market",
                    subtitle = "Live sparkline cards (BTC, ETH, NVDA, AAPL)",
                    checked = showCanvasMarket,
                    palette = palette
                ) { showCanvasMarket = it }

                WidgetToggleRow(
                    icon = Icons.Outlined.History,
                    title = "History",
                    subtitle = "Recently visited pages",
                    checked = showCanvasHistory,
                    palette = palette
                ) { showCanvasHistory = it }

                WidgetToggleRow(
                    icon = Icons.Outlined.BookmarkBorder,
                    title = "Bookmarks",
                    subtitle = "Your saved favorite pages",
                    checked = showCanvasBookmarks,
                    palette = palette
                ) { showCanvasBookmarks = it }

                WidgetToggleRow(
                    icon = Icons.Outlined.Explore,
                    title = "Web3 Discovery",
                    subtitle = "Decentralized apps & tools",
                    checked = showCanvasWeb3,
                    palette = palette
                ) { showCanvasWeb3 = it }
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
                                tint = palette.textPrimary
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
                                tint = palette.accentPrimary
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
                        palette = palette,
                        modifier = Modifier.weight(1f)
                    ) {
                        showMoreMenu = false
                        viewModel.submitSearch("chrome://downloads")
                        onNavigateBrowserView()
                    }
                    AdaptiveSheetMiniAction(
                        icon = Icons.Outlined.History,
                        label = "History",
                        palette = palette,
                        modifier = Modifier.weight(1f)
                    ) {
                        showMoreMenu = false
                        showHistorySheet = true
                    }
                    AdaptiveSheetMiniAction(
                        icon = Icons.Outlined.BookmarkBorder,
                        label = "Bookmarks",
                        palette = palette,
                        modifier = Modifier.weight(1f)
                    ) {
                        showMoreMenu = false
                        showBookmarksSheet = true
                    }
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
                    AdaptiveUtilityTile(Icons.Outlined.DashboardCustomize, "Widgets", palette, Modifier.weight(1f)) {
                        showMoreMenu = false
                        showWidgetCustomizer = true
                    }
                    AdaptiveUtilityTile(Icons.Outlined.ShowChart, "Markets", palette, Modifier.weight(1f)) {
                        showMoreMenu = false
                        showCanvasMarket = true
                    }
                    AdaptiveUtilityTile(Icons.Outlined.AddLink, "Add Dial", palette, Modifier.weight(1f)) {
                        showMoreMenu = false
                        showAddDial = true
                    }
                    AdaptiveUtilityTile(
                        if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        if (isDark) "Day Mode" else "Night Mode",
                        palette,
                        Modifier.weight(1f)
                    ) {
                        viewModel.setThemeMode(if (isDark) ThemeMode.LIGHT else ThemeMode.DARK)
                        showMoreMenu = false
                    }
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
private fun AmbientHeroBackdrop(
    isDark: Boolean,
    palette: HomePalette,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = if (isDark) listOf(
                    Color(0xFF1E294B),
                    Color(0xFF131A30),
                    palette.baseBg
                ) else listOf(
                    Color(0xFFC7DAFA),
                    Color(0xFFE3ECFC),
                    palette.baseBg
                )
            )
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = if (isDark) listOf(
                    Color(0xFF6366F1).copy(alpha = 0.24f),
                    Color(0xFF38BDF8).copy(alpha = 0.08f),
                    Color.Transparent
                ) else listOf(
                    Color.White.copy(alpha = 0.85f),
                    Color(0xFF93C5FD).copy(alpha = 0.22f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.72f, size.height * 0.28f),
                radius = size.width * 0.65f
            ),
            radius = size.width * 0.65f,
            center = Offset(size.width * 0.72f, size.height * 0.28f)
        )

        val skylineColor = if (isDark) {
            Color(0xFF0E1322).copy(alpha = 0.75f)
        } else {
            Color(0xFF94A3B8).copy(alpha = 0.22f)
        }
        val buildingHeights = listOf(0.42f, 0.56f, 0.36f, 0.64f, 0.48f, 0.58f, 0.38f, 0.52f, 0.44f)
        val buildingWidth = size.width / buildingHeights.size
        buildingHeights.forEachIndexed { index, heightRatio ->
            val topY = size.height * (1f - heightRatio * 0.52f)
            drawRect(
                color = skylineColor,
                topLeft = Offset(index * buildingWidth + 2f, topY),
                size = Size(buildingWidth - 4f, size.height - topY)
            )
        }

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    palette.baseBg.copy(alpha = 0.85f),
                    palette.baseBg
                ),
                startY = size.height * 0.48f,
                endY = size.height
            )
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

@Composable
private fun LiquidFrostedBottomBar(
    isDark: Boolean,
    palette: HomePalette,
    onHome: () -> Unit,
    onSearch: () -> Unit,
    onCenterAction: () -> Unit,
    onTabs: () -> Unit,
    onApps: () -> Unit
) {
    var selectedIndex by remember { mutableIntStateOf(0) }
    val barShape = RoundedCornerShape(32.dp)

    val liquidBodyBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF25304A).copy(alpha = 0.76f),
                Color(0xFF141B2B).copy(alpha = 0.88f),
                Color(0xFF0D111C).copy(alpha = 0.94f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.92f),
                Color(0xFFF1F5FB).copy(alpha = 0.84f),
                Color(0xFFE5EDF9).copy(alpha = 0.90f)
            )
        )
    }

    val liquidRimBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.36f),
                Color(0xFF60A5FA).copy(alpha = 0.16f),
                Color.White.copy(alpha = 0.06f),
                Color.White.copy(alpha = 0.20f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White,
                Color(0xFF2563EB).copy(alpha = 0.16f),
                Color(0xFFCBD5E1).copy(alpha = 0.45f),
                Color.White.copy(alpha = 0.90f)
            )
        )
    }

    val topSheenBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isDark) 0.16f else 0.72f),
            Color.Transparent
        )
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .shadow(
                elevation = if (isDark) 20.dp else 12.dp,
                shape = barShape,
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.6f else 0.15f),
                spotColor = Color(0xFF3B82F6).copy(alpha = if (isDark) 0.24f else 0.14f)
            )
            .clip(barShape)
            .background(liquidBodyBrush)
            .border(width = 1.2.dp, brush = liquidRimBrush, shape = barShape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .align(Alignment.TopCenter)
                .background(topSheenBrush)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidNavSlot(
                icon = if (selectedIndex == 0) Icons.Filled.Home else Icons.Outlined.Home,
                label = "Home",
                selected = selectedIndex == 0,
                isDark = isDark,
                palette = palette,
                onClick = {
                    selectedIndex = 0
                    onHome()
                }
            )

            LiquidNavSlot(
                icon = Icons.Outlined.Search,
                label = "Search",
                selected = selectedIndex == 1,
                isDark = isDark,
                palette = palette,
                onClick = {
                    selectedIndex = 1
                    onSearch()
                }
            )

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .shadow(
                        elevation = 12.dp,
                        shape = CircleShape,
                        spotColor = Color(0xFF9333EA).copy(alpha = 0.65f)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFA855F7), Color(0xFF6D28D9))
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.7f), Color.Transparent)
                        ),
                        shape = CircleShape
                    )
                    .clickable { onCenterAction() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Quick Actions",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }

            LiquidNavSlot(
                icon = Icons.Outlined.Tab,
                label = "Tabs",
                selected = selectedIndex == 3,
                isDark = isDark,
                palette = palette,
                onClick = {
                    selectedIndex = 3
                    onTabs()
                }
            )

            LiquidNavSlot(
                icon = Icons.Outlined.GridView,
                label = "Apps",
                selected = selectedIndex == 4,
                isDark = isDark,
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
private fun LiquidNavSlot(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    isDark: Boolean,
    palette: HomePalette,
    onClick: () -> Unit
) {
    val pillShape = RoundedCornerShape(20.dp)
    val contentTint = if (selected) palette.accentPrimary else palette.textSecondary

    val activePillBg = if (selected) {
        if (isDark) {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.18f),
                    palette.accentPrimary.copy(alpha = 0.14f)
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.95f),
                    palette.accentPrimary.copy(alpha = 0.10f)
                )
            )
        }
    } else {
        Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
    }

    val activePillBorder = if (selected) {
        if (isDark) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.90f)
    } else {
        Color.Transparent
    }

    Column(
        modifier = Modifier
            .clip(pillShape)
            .background(activePillBg)
            .then(
                if (selected) Modifier.border(1.dp, activePillBorder, pillShape)
                else Modifier
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = contentTint, modifier = Modifier.size(21.dp))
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
                tint = palette.accentPrimary,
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
                    tint = palette.accentPrimary,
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
