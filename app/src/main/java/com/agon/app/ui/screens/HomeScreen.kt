package com.agon.app.ui.screens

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val sheetBg: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val subtleBorder: Color
)

private fun getHomePalette(isDark: Boolean): HomePalette {
    return if (isDark) {
        HomePalette(
            isDark = true,
            bgTop = Color(0xFF131B2E),
            bgMid = Color(0xFF0B0F17),
            bgBottom = Color(0xFF070A10),
            surfaceCard = Color(0xFF151C28),
            surfaceElevated = Color(0xFF1C2635),
            sheetBg = Color(0xFF111722),
            accentPrimary = ElectricBlueLight,
            accentSecondary = SoftCyan,
            textPrimary = DarkTextPrimary,
            textSecondary = DarkTextSecondary,
            subtleBorder = Color.White.copy(alpha = 0.10f)
        )
    } else {
        HomePalette(
            isDark = false,
            bgTop = Color(0xFFE4ECFA),
            bgMid = Color(0xFFF2F6FC),
            bgBottom = Color(0xFFFFFFFF),
            surfaceCard = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFF1F5F9),
            sheetBg = Color(0xFFFFFFFF),
            accentPrimary = ElectricBlue,
            accentSecondary = Color(0xFF0284C7),
            textPrimary = LightTextPrimary,
            textSecondary = LightTextSecondary,
            subtleBorder = Color(0xFF0F172A).copy(alpha = 0.08f)
        )
    }
}

private data class MarketTicker(
    val symbol: String,
    val name: String,
    val price: String,
    val change: String,
    val isPositive: Boolean,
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
    val frequentSites by viewModel.frequentSites.collectAsState()
    val bookmarks by viewModel.bookmarks.collectAsState()
    val recents by viewModel.recents.collectAsState()
    val dApps by viewModel.dApps.collectAsState()
    val visibility by viewModel.sectionVisibility.collectAsState()
    val tabs by viewModel.tabs.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()

    // Logged-in / Profile Name (User can customize directly from Profile dialog)
    var userName by remember { mutableStateOf("Techie") }
    var tempUserName by remember { mutableStateOf("Techie") }

    // Custom Canvas Widget Toggles (Default clean/blank canvas; user turns on what they want)
    var showCanvasSpeedDial by remember { mutableStateOf(false) }
    var showCanvasHistory by remember { mutableStateOf(false) }
    var showCanvasMarket by remember { mutableStateOf(false) }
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
            MarketTicker("BTC", "Bitcoin", "$96,420", "+2.45%", true, "https://www.tradingview.com/symbols/BTCUSDT/"),
            MarketTicker("ETH", "Ethereum", "$3,410", "+1.82%", true, "https://www.tradingview.com/symbols/ETHUSDT/"),
            MarketTicker("NVDA", "NVIDIA", "$142.60", "-0.64%", false, "https://www.tradingview.com/symbols/NASDAQ-NVDA/"),
            MarketTicker("AAPL", "Apple", "$234.15", "+0.95%", true, "https://www.tradingview.com/symbols/NASDAQ-AAPL/")
        )
    }

    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            snackbar.showSnackbar(it)
            viewModel.clearToast()
        }
    }

    val heroGradient = Brush.verticalGradient(
        colors = listOf(
            palette.bgTop,
            palette.bgMid,
            palette.bgBottom
        )
    )

    Scaffold(
        containerColor = palette.bgBottom,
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
                .background(heroGradient)
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 18.dp,
                    end = 18.dp,
                    top = 6.dp,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Top Bar: Man/Profile Icon (Left) & Settings Icon (Right) - Moved higher up
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (palette.isDark) Color.White.copy(alpha = 0.08f)
                                    else Color.Black.copy(alpha = 0.05f)
                                )
                                .border(1.dp, palette.subtleBorder, CircleShape)
                                .clickable {
                                    tempUserName = userName
                                    showProfile = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = "Profile",
                                tint = palette.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Quick Day/Night Theme Toggle Pill
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (palette.isDark) Color.White.copy(alpha = 0.08f)
                                        else Color.Black.copy(alpha = 0.05f)
                                    )
                                    .border(1.dp, palette.subtleBorder, CircleShape)
                                    .clickable {
                                        val nextMode = if (isDark) ThemeMode.LIGHT else ThemeMode.DARK
                                        viewModel.setThemeMode(nextMode)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                    contentDescription = "Switch Day/Night Theme",
                                    tint = palette.accentPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }

                            // Settings Icon
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (palette.isDark) Color.White.copy(alpha = 0.08f)
                                        else Color.Black.copy(alpha = 0.05f)
                                    )
                                    .border(1.dp, palette.subtleBorder, CircleShape)
                                    .clickable { onNavigateSettingsScreen() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = "Settings",
                                    tint = palette.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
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
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.textPrimary,
                            letterSpacing = (-0.5).sp
                        )

                        // Sleek Glass Search Bar right under "Hi [Name]!"
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .shadow(
                                    elevation = if (palette.isDark) 10.dp else 4.dp,
                                    shape = RoundedCornerShape(28.dp),
                                    ambientColor = Color.Black.copy(alpha = 0.25f)
                                )
                                .border(
                                    width = 1.dp,
                                    brush = getGlassSpecularBorder(isDark),
                                    shape = RoundedCornerShape(28.dp)
                                ),
                            shape = RoundedCornerShape(28.dp),
                            color = if (palette.isDark) Color(0xFF182030).copy(alpha = 0.92f)
                            else Color.White.copy(alpha = 0.96f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(palette.accentPrimary.copy(alpha = 0.14f))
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
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = palette.accentPrimary
                                    )
                                }

                                Spacer(Modifier.width(10.dp))

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onNavigateBrowserView() },
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Search or enter an address",
                                            fontSize = 14.sp,
                                            color = palette.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    } else {
                                        Text(
                                            text = searchQuery,
                                            fontSize = 14.sp,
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
                                    modifier = Modifier.size(34.dp)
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
                                    modifier = Modifier.size(34.dp)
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

                // 3. Minimal Subtle Canvas Control Bar (So user can add/arrange widgets whenever desired)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (palette.isDark) Color.White.copy(alpha = 0.05f)
                                    else Color.Black.copy(alpha = 0.04f)
                                )
                                .border(1.dp, palette.subtleBorder, RoundedCornerShape(20.dp))
                                .clickable { showWidgetCustomizer = true }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DashboardCustomize,
                                contentDescription = "Customize Layout",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Widgets",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.textSecondary
                            )
                        }
                    }
                }

                // 4. Modular Blank Canvas Below Search Bar (Only renders widgets user enables)

                // Optional Widget A: Speed Dial
                if (showCanvasSpeedDial) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HomeSectionTitle("Speed Dial", "+ Add", palette) { showAddDial = true }
                            if (speedDials.isEmpty()) {
                                HomeEmptyCard("No shortcuts yet", "Tap + Add to pin your favorite websites.", palette)
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                                                    .size(54.dp)
                                                    .clip(RoundedCornerShape(18.dp))
                                                    .background(palette.surfaceElevated)
                                                    .border(
                                                        1.dp,
                                                        dial.color.copy(alpha = 0.35f),
                                                        RoundedCornerShape(18.dp)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    dial.iconLetter,
                                                    fontSize = 20.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = dial.color
                                                )
                                            }
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                dial.title,
                                                fontSize = 11.sp,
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

                // Optional Widget B: Stock & Crypto Market Watch
                if (showCanvasMarket) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HomeSectionTitle("Market Watch", "Live", palette) {
                                viewModel.submitSearch("https://www.tradingview.com")
                                onNavigateBrowserView()
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(marketWatchList) { ticker ->
                                    val changeColor = if (ticker.isPositive) Color(0xFF10B981) else Color(0xFFEF4444)
                                    Surface(
                                        modifier = Modifier
                                            .width(138.dp)
                                            .border(1.dp, palette.subtleBorder, RoundedCornerShape(18.dp))
                                            .clickable {
                                                viewModel.submitSearch(ticker.searchQuery)
                                                onNavigateBrowserView()
                                            },
                                        shape = RoundedCornerShape(18.dp),
                                        color = palette.surfaceCard
                                    ) {
                                        Column(Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    ticker.symbol,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 13.sp,
                                                    color = palette.textPrimary
                                                )
                                                Text(
                                                    ticker.change,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    color = changeColor
                                                )
                                            }
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                ticker.name,
                                                fontSize = 10.sp,
                                                color = palette.textSecondary
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                ticker.price,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = palette.textPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Optional Widget C: History / Recently Visited
                if (showCanvasHistory) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HomeSectionTitle("History", "View All", palette) {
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

                // Optional Widget D: Bookmarks
                if (showCanvasBookmarks) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HomeSectionTitle("Bookmarks", "View All (${bookmarks.size})", palette) {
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

                // Optional Widget E: Web3 Discovery
                if (showCanvasWeb3) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HomeSectionTitle("Web3 Discovery", "Explore", palette) {
                                viewModel.submitSearch("https://dappradar.com")
                                onNavigateBrowserView()
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(dApps) { app ->
                                    Surface(
                                        modifier = Modifier
                                            .width(200.dp)
                                            .clickable {
                                                viewModel.submitSearch(app.url)
                                                onNavigateBrowserView()
                                            }
                                            .border(
                                                1.dp,
                                                palette.subtleBorder,
                                                RoundedCornerShape(18.dp)
                                            ),
                                        shape = RoundedCornerShape(18.dp),
                                        color = palette.surfaceCard
                                    ) {
                                        Column(Modifier.padding(14.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    Modifier
                                                        .size(34.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(palette.accentPrimary),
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
                                                        fontSize = 13.sp,
                                                        color = palette.textPrimary
                                                    )
                                                    Text(
                                                        app.chain,
                                                        fontSize = 10.sp,
                                                        color = palette.accentSecondary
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

    // Home Canvas Widget Customizer Sheet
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
                    text = "Customize Home Canvas",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
                Text(
                    text = "Turn widgets on or off to build your preferred layout.",
                    fontSize = 12.sp,
                    color = palette.textSecondary
                )

                WidgetToggleRow(
                    icon = Icons.Outlined.Apps,
                    title = "Speed Dial",
                    subtitle = "Quick access to your pinned sites",
                    checked = showCanvasSpeedDial,
                    palette = palette
                ) { showCanvasSpeedDial = it }

                WidgetToggleRow(
                    icon = Icons.Outlined.ShowChart,
                    title = "Stock & Crypto Market",
                    subtitle = "Live market tickers (BTC, ETH, NVDA, AAPL)",
                    checked = showCanvasMarket,
                    palette = palette
                ) { showCanvasMarket = it }

                WidgetToggleRow(
                    icon = Icons.Outlined.History,
                    title = "History",
                    subtitle = "Recently visited web pages",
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
                    subtitle = "Explore decentralized apps",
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
                    "Quick Tools",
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
            title = { Text("Add Speed Dial") },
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

    // Profile / Display Name Dialog (Updates "Hi [Name]!" live)
    if (showProfile) {
        AlertDialog(
            onDismissRequest = { showProfile = false },
            containerColor = palette.surfaceElevated,
            titleContentColor = palette.textPrimary,
            textContentColor = palette.textSecondary,
            title = { Text("Profile & Greeting Name") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Enter the name displayed on your home screen greeting:",
                        fontSize = 12.sp,
                        color = palette.textSecondary
                    )
                    OutlinedTextField(
                        value = tempUserName,
                        onValueChange = { tempUserName = it },
                        label = { Text("Display Name") },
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

/**
 * iOS 27 Inspired Liquid Frosted Reflection Glass Bottom Bar
 */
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
    val barShape = RoundedCornerShape(32.dp)

    // Multi-layered liquid glass gradient
    val liquidBodyBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF232E45).copy(alpha = 0.72f),
                Color(0xFF131A29).copy(alpha = 0.84f),
                Color(0xFF0D121D).copy(alpha = 0.90f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.88f),
                Color(0xFFF1F5FB).copy(alpha = 0.78f),
                Color(0xFFE6EEF9).copy(alpha = 0.85f)
            )
        )
    }

    // Specular reflection rim light (bright top-left light catch, subtle bottom edge)
    val liquidRimBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.34f),
                Color(0xFF66A0FF).copy(alpha = 0.16f),
                Color.White.copy(alpha = 0.06f),
                Color.White.copy(alpha = 0.18f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.95f),
                Color(0xFF4285FF).copy(alpha = 0.18f),
                Color(0xFFCBD5E1).copy(alpha = 0.45f),
                Color.White.copy(alpha = 0.85f)
            )
        )
    }

    // Top inner glass reflection sheen
    val topSheenBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isDark) 0.14f else 0.65f),
            Color.Transparent
        )
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .shadow(
                elevation = if (isDark) 18.dp else 10.dp,
                shape = barShape,
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.15f),
                spotColor = Color(0xFF4285FF).copy(alpha = if (isDark) 0.22f else 0.12f)
            )
            .clip(barShape)
            .background(liquidBodyBrush)
            .border(width = 1.2.dp, brush = liquidRimBrush, shape = barShape)
    ) {
        // Subtle top inner liquid highlight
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
            AdaptiveBottomNavItem(Icons.Filled.Home, "Home", active = true, palette = palette, onClick = onHome)
            AdaptiveBottomNavItem(Icons.Outlined.Search, "Search", active = false, palette = palette, onClick = onSearch)

            // Center Floating Purple AI Sparkle Orb with Glass Specular Ring
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = CircleShape,
                        spotColor = Color(0xFF9333EA).copy(alpha = 0.6f)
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
                            listOf(Color.White.copy(alpha = 0.65f), Color.Transparent)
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

            AdaptiveBottomNavItem(Icons.Outlined.Tab, "Tabs", active = false, palette = palette, onClick = onTabs)
            AdaptiveBottomNavItem(Icons.Outlined.GridView, "Apps", active = false, palette = palette, onClick = onApps)
        }
    }
}

@Composable
private fun AdaptiveBottomNavItem(
    icon: ImageVector,
    label: String,
    active: Boolean,
    palette: HomePalette,
    onClick: () -> Unit
) {
    val tint = if (active) palette.accentPrimary else palette.textSecondary
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (active) palette.accentPrimary.copy(alpha = if (palette.isDark) 0.16f else 0.10f)
                else Color.Transparent
            )
            .clickable { onClick() }
            .padding(horizontal = 11.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(21.dp))
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            color = tint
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
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceCard,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, palette.subtleBorder, RoundedCornerShape(16.dp))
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
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceCard,
        modifier = modifier
            .border(1.dp, palette.subtleBorder, RoundedCornerShape(16.dp))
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
            shape = RoundedCornerShape(16.dp),
            color = palette.surfaceCard,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .border(1.dp, palette.subtleBorder, RoundedCornerShape(16.dp))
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
            .border(1.dp, palette.subtleBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceCard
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
            .border(1.dp, palette.subtleBorder, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceCard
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
            .border(1.dp, palette.subtleBorder, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceCard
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
