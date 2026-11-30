package com.agon.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import com.agon.app.ui.theme.ElectricBlue
import com.agon.app.ui.theme.SoftCyan
import com.agon.app.ui.theme.Web3Green
import com.agon.app.viewmodel.BrowserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: BrowserViewModel,
    onNavigateBrowserView: () -> Unit,
    onNavigateSettingsScreen: () -> Unit
) {
    val themeMode by viewModel.themeMode.collectAsState()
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

    var showQuickSettings by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showAddDial by remember { mutableStateOf(false) }
    var showProfile by remember { mutableStateOf(false) }
    var showTabs by remember { mutableStateOf(false) }
    var showBookmarks by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var isMusicPlaying by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newUrl by remember { mutableStateOf("") }

    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            snackbar.showSnackbar(it)
            viewModel.clearToast()
        }
    }

    val heroGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF9EAAB3),
            Color(0xFF6B7780),
            Color(0xFF2B343B),
            Color(0xFF14191D),
            Color(0xFF0E1215)
        )
    )

    Scaffold(
        containerColor = Color(0xFF0E1215),
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            ReferenceBottomBar(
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(heroGradient)
                .padding(padding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top Header: Avatar + Filter/QuickSettings Button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE5C7A8))
                            .border(1.5.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                            .clickable { showProfile = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "TB",
                            color = Color(0xFF1A1D20),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f))
                            .clickable { showQuickSettings = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = "Quick Settings",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Hero Headline (Matches "Hi Sadegh! Check The Breaking News Today...")
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Hi Techie!",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White.copy(alpha = 0.88f),
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Check The Breaking",
                        fontSize = 31.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White.copy(alpha = 0.68f),
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "News Today...",
                        fontSize = 31.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White.copy(alpha = 0.52f),
                        letterSpacing = (-0.5).sp
                    )
                }
            }

            // White Pill Search Bar (G + Search or enter an address + Lens + Mic)
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .shadow(10.dp, RoundedCornerShape(28.dp)),
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White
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
                                .clickable {
                                    viewModel.setSearchEngine(searchEngine)
                                    viewModel.submitSearch(searchQuery.ifBlank { "https://www.google.com" })
                                    onNavigateBrowserView()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "G",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFEA4335)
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
                                    color = Color(0xFF9AA0A6),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                Text(
                                    text = searchQuery,
                                    fontSize = 14.sp,
                                    color = Color(0xFF1F1F1F),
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
                                tint = Color(0xFF5F6368),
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
                                tint = Color(0xFF5F6368),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // 3-Column Feature Row (Music Card, Club Score & Win Card, Image Search Card)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. Music Card
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(152.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF5B1B68), Color(0xFF230A2E))
                                )
                            )
                            .clickable {
                                viewModel.submitSearch("Music")
                                onNavigateBrowserView()
                            }
                            .padding(11.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.align(Alignment.TopStart)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "Music",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Column(
                            modifier = Modifier.align(Alignment.BottomStart)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.22f))
                                    .clickable { isMusicPlaying = !isMusicPlaying },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isMusicPlaying) Icons.Default.PlayArrow else Icons.Default.Pause,
                                    contentDescription = "Play/Pause",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Paranoia",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "BeeStream",
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // 2. Club / Score and Win Card
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(152.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF2E4D2B), Color(0xFF162615))
                                )
                            )
                            .clickable { showMoreMenu = true }
                            .padding(11.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.align(Alignment.TopStart)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Groups,
                                contentDescription = null,
                                tint = Color(0xFFB8E986),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "Club",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .align(Alignment.Center)
                                .clip(CircleShape)
                                .background(Color(0xFFD4AF37).copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stars,
                                contentDescription = null,
                                tint = Color(0xFFFFD54F),
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        Text(
                            "Score and Win",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }

                    // 3. Image Search Card
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(152.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF5D666E), Color(0xFF2A3036))
                                )
                            )
                            .clickable {
                                viewModel.submitSearch("Google Images")
                                onNavigateBrowserView()
                            }
                            .padding(11.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.align(Alignment.TopStart)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Language,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "Image",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .align(Alignment.Center)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Image,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Text(
                            "Search",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }

            // "Scroll down for more" Indicator
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.TouchApp,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Scroll down for more",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.78f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Optional Sections controlled by ViewModel visibility
            if (visibility.speedDial) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HomeSectionTitle("Speed Dial", "+ Add") { showAddDial = true }
                        if (speedDials.isEmpty()) {
                            HomeEmptyCard("No shortcuts yet", "Add your favorite websites here.")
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
                                                .background(dial.color.copy(alpha = 0.22f)),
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
                                            color = Color.White,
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

            if (visibility.frequentSites) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HomeSectionTitle("Frequently Visited", null, null)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(frequentSites) { site ->
                                Surface(
                                    modifier = Modifier.clickable {
                                        viewModel.submitSearch(site.url)
                                        onNavigateBrowserView()
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White.copy(alpha = 0.10f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(site.iconLetter, color = site.color, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.width(8.dp))
                                        Text(site.title, fontSize = 12.sp, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (visibility.web3DApps) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HomeSectionTitle("Web3 Discovery", "Explore") {
                            viewModel.submitSearch("https://dappradar.com")
                            onNavigateBrowserView()
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(dApps) { app ->
                                Surface(
                                    modifier = Modifier
                                        .width(205.dp)
                                        .clickable {
                                            viewModel.submitSearch(app.url)
                                            onNavigateBrowserView()
                                        },
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color.White.copy(alpha = 0.10f)
                                ) {
                                    Column(Modifier.padding(14.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(11.dp))
                                                    .background(ElectricBlue),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(app.iconLetter, color = Color.White, fontWeight = FontWeight.Bold)
                                            }
                                            Spacer(Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    app.title,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    color = Color.White
                                                )
                                                Text(app.chain, fontSize = 10.sp, color = Web3Green)
                                            }
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            app.description,
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.72f),
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (visibility.bookmarks) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HomeSectionTitle("Bookmarks", "View All (${bookmarks.size})") {
                            showBookmarks = true
                        }
                        bookmarks.take(3).forEach { bookmark ->
                            HomeBookmarkRow(
                                bookmark = bookmark,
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

            if (visibility.recentVisited) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HomeSectionTitle("Recently Visited", "Clear") {
                            viewModel.clearHistory()
                        }
                        recents.take(5).forEach { recent ->
                            HomeRecentRow(recent) {
                                viewModel.submitSearch(recent.url)
                                onNavigateBrowserView()
                            }
                        }
                    }
                }
            }
        }
    }

    // Bottom Navigation Dock matching screenshot (Home, Search, Center Purple Orb, Tabs, Apps)
    if (showTabs) {
        ModalBottomSheet(
            onDismissRequest = { showTabs = false },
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

    if (showBookmarks) {
        ModalBottomSheet(
            onDismissRequest = { showBookmarks = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(Modifier.fillMaxWidth().padding(18.dp).padding(bottom = 24.dp)) {
                Text(
                    "All Bookmarks (${bookmarks.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(14.dp))
                if (bookmarks.isEmpty()) {
                    HomeEmptyCard("No bookmarks saved", "Save pages to find them here.")
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 500.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(bookmarks, key = { it.id }) { bookmark ->
                            HomeBookmarkRow(
                                bookmark = bookmark,
                                onClick = {
                                    viewModel.submitSearch(bookmark.url)
                                    showBookmarks = false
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

    if (showHistory) {
        ModalBottomSheet(
            onDismissRequest = { showHistory = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(Modifier.fillMaxWidth().padding(18.dp).padding(bottom = 24.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Browsing History",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { viewModel.clearHistory() }) {
                        Text("Clear All")
                    }
                }
                if (recents.isEmpty()) {
                    HomeEmptyCard("History is empty", "Your browsing history will appear here.")
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 500.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(recents, key = { it.id }) { recent ->
                            HomeRecentRow(recent) {
                                viewModel.submitSearch(recent.url)
                                showHistory = false
                                onNavigateBrowserView()
                            }
                        }
                    }
                }
            }
        }
    }

    if (showQuickSettings) {
        ModalBottomSheet(
            onDismissRequest = { showQuickSettings = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            QuickSettingsSheet(
                currentTheme = themeMode,
                sectionVisibility = visibility,
                onThemeChange = { viewModel.setThemeMode(it) },
                onToggleSection = { key, show -> viewModel.toggleSection(key, show) },
                onOpenFullSettings = {
                    showQuickSettings = false
                    onNavigateSettingsScreen()
                }
            )
        }
    }

    // Right-side reference sheet style menu (Downloads, History, Bookmarks, Services: Image/Movie/Music/Sport, Utilities)
    if (showMoreMenu) {
        ModalBottomSheet(
            onDismissRequest = { showMoreMenu = false },
            containerColor = Color(0xFFF6F4FA),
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
                        color = Color.White,
                        modifier = Modifier
                            .size(42.dp)
                            .clickable {
                                showMoreMenu = false
                                onNavigateSettingsScreen()
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = Color(0xFF2B2B2B))
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        modifier = Modifier
                            .size(42.dp)
                            .clickable {
                                showMoreMenu = false
                                showProfile = true
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.CardGiftcard, contentDescription = "Rewards", tint = Color(0xFF2B2B2B))
                        }
                    }
                }

                // Sign up / Special features banner
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFE7DCF7),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showMoreMenu = false
                            showProfile = true
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Sign up to access special features",
                            color = Color(0xFF5D3FD3),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF5D3FD3))
                    }
                }

                // Score and Win card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("SCORE AND WIN", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Color(0xFF1E1E1E))
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Register, collect points and get rewards.",
                                fontSize = 11.sp,
                                color = Color(0xFF6E6E6E)
                            )
                        }
                        Icon(
                            Icons.Default.Stars,
                            contentDescription = null,
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                // Quick action row: Downloads, History, Bookmarks
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SheetMiniAction(
                        icon = Icons.Outlined.Download,
                        label = "Downloads",
                        modifier = Modifier.weight(1f)
                    ) {
                        showMoreMenu = false
                        viewModel.submitSearch("chrome://downloads")
                        onNavigateBrowserView()
                    }
                    SheetMiniAction(
                        icon = Icons.Outlined.History,
                        label = "History",
                        modifier = Modifier.weight(1f)
                    ) {
                        showMoreMenu = false
                        showHistory = true
                    }
                    SheetMiniAction(
                        icon = Icons.Outlined.BookmarkBorder,
                        label = "Bookmarks",
                        modifier = Modifier.weight(1f)
                    ) {
                        showMoreMenu = false
                        showBookmarks = true
                    }
                }

                // Services grid: Image, Movie, Music, Sport
                Text("Services", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1E1E1E))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ServiceTile(Icons.Outlined.Image, "Image", Color(0xFFDCEBFF), Color(0xFF2B6CB0), Modifier.weight(1f)) {
                        showMoreMenu = false
                        viewModel.submitSearch("Google Images")
                        onNavigateBrowserView()
                    }
                    ServiceTile(Icons.Outlined.Movie, "Movie", Color(0xFFFFF3CD), Color(0xFFD69E2E), Modifier.weight(1f)) {
                        showMoreMenu = false
                        viewModel.submitSearch("Movies")
                        onNavigateBrowserView()
                    }
                    ServiceTile(Icons.Outlined.MusicNote, "Music", Color(0xFFFFE0E0), Color(0xFFC53030), Modifier.weight(1f)) {
                        showMoreMenu = false
                        viewModel.submitSearch("Music")
                        onNavigateBrowserView()
                    }
                    ServiceTile(Icons.Outlined.SportsSoccer, "Sport", Color(0xFFDFF7E6), Color(0xFF2F855A), Modifier.weight(1f)) {
                        showMoreMenu = false
                        viewModel.submitSearch("Sports")
                        onNavigateBrowserView()
                    }
                }

                // Bottom utility row: Calender, Weather, Calculator, Add
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UtilityTile(Icons.Outlined.CalendarMonth, "Calender", Modifier.weight(1f)) {
                        showMoreMenu = false
                        viewModel.submitSearch("Calendar")
                        onNavigateBrowserView()
                    }
                    UtilityTile(Icons.Outlined.WbCloudy, "Weather", Modifier.weight(1f)) {
                        showMoreMenu = false
                        viewModel.submitSearch("Weather")
                        onNavigateBrowserView()
                    }
                    UtilityTile(Icons.Outlined.Calculate, "Calculator", Modifier.weight(1f)) {
                        showMoreMenu = false
                        viewModel.submitSearch("Calculator")
                        onNavigateBrowserView()
                    }
                    UtilityTile(Icons.Default.Add, "Add", Modifier.weight(1f)) {
                        showMoreMenu = false
                        showAddDial = true
                    }
                }
            }
        }
    }

    if (showAddDial) {
        AlertDialog(
            onDismissRequest = { showAddDial = false },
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
                    newTitle = ""
                    newUrl = ""
                    showAddDial = false
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDial = false }) { Text("Cancel") }
            }
        )
    }

    if (showProfile) {
        AlertDialog(
            onDismissRequest = { showProfile = false },
            title = { Text("BeeBrowser Profile") },
            text = {
                Column {
                    Text("🐝  TechieBeeOP", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Your browser profile and Web3 identity")
                    Spacer(Modifier.height(10.dp))
                    Text("• Built-in AdBlocker")
                    Text("• Web3 browsing")
                    Text("• Privacy protection")
                }
            },
            confirmButton = {
                TextButton(onClick = { showProfile = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun ReferenceBottomBar(
    onHome: () -> Unit,
    onSearch: () -> Unit,
    onCenterAction: () -> Unit,
    onTabs: () -> Unit,
    onApps: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFFF7F5FA),
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(Icons.Filled.Home, "Home", active = true, onClick = onHome)
            BottomNavItem(Icons.Outlined.Search, "Search", active = false, onClick = onSearch)

            // Center Purple Orb Button
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF9C4DF4), Color(0xFF6C3CE9))
                        )
                    )
                    .clickable { onCenterAction() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Quick Actions",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            BottomNavItem(Icons.Outlined.Tab, "Tabs", active = false, onClick = onTabs)
            BottomNavItem(Icons.Outlined.GridView, "Apps", active = false, onClick = onApps)
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val tint = if (active) Color(0xFF1F1F1F) else Color(0xFF9AA0A6)
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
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
private fun SheetMiniAction(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = Color(0xFF2B2B2B), modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(6.dp))
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color(0xFF2B2B2B))
        }
    }
}

@Composable
private fun ServiceTile(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(containerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color(0xFF2B2B2B))
    }
}

@Composable
private fun UtilityTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = Color(0xFF6C3CE9), modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            label,
            fontSize = 11.sp,
            color = Color(0xFF3A3A3A),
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
    onAction: (() -> Unit)?
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        if (action != null && onAction != null) {
            Text(
                action,
                modifier = Modifier.clickable { onAction() },
                color = SoftCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun HomeEmptyCard(title: String, subtitle: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.08f)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = Color.White)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
        }
    }
}

@Composable
private fun HomeBookmarkRow(
    bookmark: BookmarkItem,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.10f)
    ) {
        Row(
            Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Bookmark, contentDescription = null, tint = SoftCyan)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    bookmark.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    bookmark.url,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.68f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.White.copy(alpha = 0.75f))
            }
        }
    }
}

@Composable
private fun HomeRecentRow(
    recent: RecentVisitedItem,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.10f)
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(SoftCyan.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Text(recent.faviconText, color = SoftCyan, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    recent.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    recent.url,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.68f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(recent.timestamp, fontSize = 10.sp, color = Color.White.copy(alpha = 0.65f))
        }
    }
}
