package com.agon.app.ui.screens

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

// Dark Palette Constants
private val DarkBgTop = Color(0xFF172126)
private val DarkBgMid = Color(0xFF0E1418)
private val DarkBgBottom = Color(0xFF080B0E)
private val DarkSurfaceCard = Color(0xFF151C21)
private val DarkSurfaceElevated = Color(0xFF1D262D)
private val DarkSheetBg = Color(0xFF11171B)
private val DarkEmeraldGlass = Color(0xFF0F241F)
private val EmeraldAccent = Color(0xFF10B981)
private val EmeraldBright = Color(0xFF34D399)
private val TextPrimaryDark = Color(0xFFF3F6F8)
private val TextSecondaryDark = Color(0xFF94A3B8)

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

    val darkHeroGradient = Brush.verticalGradient(
        colors = listOf(
            DarkBgTop,
            DarkBgMid,
            DarkBgBottom,
            Color(0xFF050709)
        )
    )

    Scaffold(
        containerColor = DarkBgBottom,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            DarkReferenceBottomBar(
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
                .background(darkHeroGradient)
                .padding(padding)
        ) {
            // Optional: আপনার নিজের শহরের রাতের ছবি থাকলে নিচের অংশটি আনকমেন্ট করে বসিয়ে দিতে পারেন:
            /*
            Image(
                painter = painterResource(id = R.drawable.your_city_night_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().alpha(0.32f)
            )
            */

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Top Header: Dark Avatar + Translucent Filter Button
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
                                .background(DarkSurfaceElevated)
                                .border(1.5.dp, EmeraldAccent.copy(alpha = 0.55f), CircleShape)
                                .clickable { showProfile = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "TB",
                                color = EmeraldBright,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                                .clickable { showQuickSettings = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = "Quick Settings",
                                tint = TextPrimaryDark,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Hero Headline (Matches reference faded layered typography in Dark Mode)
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
                            color = TextPrimaryDark.copy(alpha = 0.92f),
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = "Check The Breaking",
                            fontSize = 31.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimaryDark.copy(alpha = 0.58f),
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = "News Today...",
                            fontSize = 31.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimaryDark.copy(alpha = 0.36f),
                            letterSpacing = (-0.5).sp
                        )
                    }
                }

                // Dark Glass Search Bar (G + Search or enter an address + Lens + Mic)
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .shadow(12.dp, RoundedCornerShape(28.dp))
                            .border(
                                1.dp,
                                Color.White.copy(alpha = 0.12f),
                                RoundedCornerShape(28.dp)
                            ),
                        shape = RoundedCornerShape(28.dp),
                        color = DarkSurfaceCard.copy(alpha = 0.92f)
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
                                    .background(Color.White.copy(alpha = 0.07f))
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
                                    color = EmeraldBright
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
                                        color = TextSecondaryDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                } else {
                                    Text(
                                        text = searchQuery,
                                        fontSize = 14.sp,
                                        color = TextPrimaryDark,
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
                                    tint = TextSecondaryDark,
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
                                    tint = EmeraldBright,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // 3-Column Dark Feature Cards (Music, Club Score & Win, Image Search)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 1. Dark Music Card
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(154.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF3B1347), Color(0xFF14071A))
                                    )
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(18.dp))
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
                                    tint = Color(0xFFE879F9),
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "Music",
                                    color = TextPrimaryDark,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.16f))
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
                                    color = TextPrimaryDark,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "BeeStream",
                                    color = TextSecondaryDark,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // 2. Dark Emerald Club / Score and Win Card
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(154.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF15382B), Color(0xFF0A1A14))
                                    )
                                )
                                .border(1.dp, EmeraldAccent.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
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
                                    tint = EmeraldBright,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "Club",
                                    color = TextPrimaryDark,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .align(Alignment.Center)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFBBF24).copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stars,
                                    contentDescription = null,
                                    tint = Color(0xFFFBBF24),
                                    modifier = Modifier.size(34.dp)
                                )
                            }

                            Text(
                                "Score and Win",
                                color = TextPrimaryDark,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }

                        // 3. Dark Slate Image Search Card
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(154.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF232C35), Color(0xFF10151A))
                                    )
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(18.dp))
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
                                    tint = SoftCyan,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "Image",
                                    color = TextPrimaryDark,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .align(Alignment.Center)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.08f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Image,
                                    contentDescription = null,
                                    tint = TextPrimaryDark,
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            Text(
                                "Search",
                                color = TextPrimaryDark,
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
                            .padding(top = 4.dp, bottom = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.TouchApp,
                            contentDescription = null,
                            tint = EmeraldBright.copy(alpha = 0.85f),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Scroll down for more",
                            fontSize = 12.sp,
                            color = TextSecondaryDark,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Speed Dial Section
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
                                                    .background(DarkSurfaceElevated)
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
                                                color = TextPrimaryDark,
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

                // Frequently Visited
                if (visibility.frequentSites) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HomeSectionTitle("Frequently Visited", null, null)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(frequentSites) { site ->
                                    Surface(
                                        modifier = Modifier
                                            .clickable {
                                                viewModel.submitSearch(site.url)
                                                onNavigateBrowserView()
                                            }
                                            .border(
                                                1.dp,
                                                Color.White.copy(alpha = 0.08f),
                                                RoundedCornerShape(16.dp)
                                            ),
                                        shape = RoundedCornerShape(16.dp),
                                        color = DarkSurfaceCard
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(
                                                horizontal = 14.dp,
                                                vertical = 10.dp
                                            ),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                site.iconLetter,
                                                color = site.color,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(site.title, fontSize = 12.sp, color = TextPrimaryDark)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Web3 Discovery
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
                                            }
                                            .border(
                                                1.dp,
                                                Color.White.copy(alpha = 0.08f),
                                                RoundedCornerShape(18.dp)
                                            ),
                                        shape = RoundedCornerShape(18.dp),
                                        color = DarkSurfaceCard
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
                                                        color = TextPrimaryDark
                                                    )
                                                    Text(
                                                        app.chain,
                                                        fontSize = 10.sp,
                                                        color = Web3Green
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                app.description,
                                                fontSize = 11.sp,
                                                color = TextSecondaryDark,
                                                maxLines = 2
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bookmarks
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

                // Recently Visited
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
    }

    if (showTabs) {
        ModalBottomSheet(
            onDismissRequest = { showTabs = false },
            containerColor = DarkSheetBg,
            contentColor = TextPrimaryDark,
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
            containerColor = DarkSheetBg,
            contentColor = TextPrimaryDark,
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
                    color = TextPrimaryDark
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
            containerColor = DarkSheetBg,
            contentColor = TextPrimaryDark,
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
                        color = TextPrimaryDark
                    )
                    TextButton(onClick = { viewModel.clearHistory() }) {
                        Text("Clear All", color = EmeraldBright)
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
            containerColor = DarkSheetBg,
            contentColor = TextPrimaryDark,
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

    // Dark Reference Apps & Services Drawer Sheet
    if (showMoreMenu) {
        ModalBottomSheet(
            onDismissRequest = { showMoreMenu = false },
            containerColor = DarkSheetBg,
            contentColor = TextPrimaryDark,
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
                        color = DarkSurfaceElevated,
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
                                tint = TextPrimaryDark
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = DarkSurfaceElevated,
                        modifier = Modifier
                            .size(42.dp)
                            .clickable {
                                showMoreMenu = false
                                showProfile = true
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Outlined.CardGiftcard,
                                contentDescription = "Rewards",
                                tint = EmeraldBright
                            )
                        }
                    }
                }

                // Dark Purple/Emerald Feature Banner
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF231B38),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFF7C3AED).copy(alpha = 0.4f), RoundedCornerShape(18.dp))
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
                            color = Color(0xFFC4B5FD),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = Color(0xFFC4B5FD)
                        )
                    }
                }

                // Dark Score and Win Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = DarkSurfaceCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "SCORE AND WIN",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = TextPrimaryDark
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Register, collect points and get rewards.",
                                fontSize = 11.sp,
                                color = TextSecondaryDark
                            )
                        }
                        Icon(
                            Icons.Default.Stars,
                            contentDescription = null,
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                // Quick Actions: Downloads, History, Bookmarks
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DarkSheetMiniAction(
                        icon = Icons.Outlined.Download,
                        label = "Downloads",
                        modifier = Modifier.weight(1f)
                    ) {
                        showMoreMenu = false
                        viewModel.submitSearch("chrome://downloads")
                        onNavigateBrowserView()
                    }
                    DarkSheetMiniAction(
                        icon = Icons.Outlined.History,
                        label = "History",
                        modifier = Modifier.weight(1f)
                    ) {
                        showMoreMenu = false
                        showHistory = true
                    }
                    DarkSheetMiniAction(
                        icon = Icons.Outlined.BookmarkBorder,
                        label = "Bookmarks",
                        modifier = Modifier.weight(1f)
                    ) {
                        showMoreMenu = false
                        showBookmarks = true
                    }
                }

                // Services: Image, Movie, Music, Sport
                Text(
                    "Services",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextPrimaryDark
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DarkServiceTile(
                        Icons.Outlined.Image,
                        "Image",
                        Color(0xFF172B44),
                        Color(0xFF60A5FA),
                        Modifier.weight(1f)
                    ) {
                        showMoreMenu = false
                        viewModel.submitSearch("Google Images")
                        onNavigateBrowserView()
                    }
                    DarkServiceTile(
                        Icons.Outlined.Movie,
                        "Movie",
                        Color(0xFF382B14),
                        Color(0xFFFBBF24),
                        Modifier.weight(1f)
                    ) {
                        showMoreMenu = false
                        viewModel.submitSearch("Movies")
                        onNavigateBrowserView()
                    }
                    DarkServiceTile(
                        Icons.Outlined.MusicNote,
                        "Music",
                        Color(0xFF3B1822),
                        Color(0xFFF87171),
                        Modifier.weight(1f)
                    ) {
                        showMoreMenu = false
                        viewModel.submitSearch("Music")
                        onNavigateBrowserView()
                    }
                    DarkServiceTile(
                        Icons.Outlined.SportsSoccer,
                        "Sport",
                        Color(0xFF133326),
                        EmeraldBright,
                        Modifier.weight(1f)
                    ) {
                        showMoreMenu = false
                        viewModel.submitSearch("Sports")
                        onNavigateBrowserView()
                    }
                }

                // Bottom Utility Row: Calender, Weather, Calculator, Add
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DarkUtilityTile(Icons.Outlined.CalendarMonth, "Calender", Modifier.weight(1f)) {
                        showMoreMenu = false
                        viewModel.submitSearch("Calendar")
                        onNavigateBrowserView()
                    }
                    DarkUtilityTile(Icons.Outlined.WbCloudy, "Weather", Modifier.weight(1f)) {
                        showMoreMenu = false
                        viewModel.submitSearch("Weather")
                        onNavigateBrowserView()
                    }
                    DarkUtilityTile(Icons.Outlined.Calculate, "Calculator", Modifier.weight(1f)) {
                        showMoreMenu = false
                        viewModel.submitSearch("Calculator")
                        onNavigateBrowserView()
                    }
                    DarkUtilityTile(Icons.Default.Add, "Add", Modifier.weight(1f)) {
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
            containerColor = DarkSurfaceElevated,
            titleContentColor = TextPrimaryDark,
            textContentColor = TextSecondaryDark,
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
                }) { Text("Add", color = EmeraldBright) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDial = false }) {
                    Text("Cancel", color = TextSecondaryDark)
                }
            }
        )
    }

    if (showProfile) {
        AlertDialog(
            onDismissRequest = { showProfile = false },
            containerColor = DarkSurfaceElevated,
            titleContentColor = TextPrimaryDark,
            textContentColor = TextSecondaryDark,
            title = { Text("BeeBrowser Profile") },
            text = {
                Column {
                    Text("🐝  TechieBeeOP", fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                    Spacer(Modifier.height(8.dp))
                    Text("Your browser profile and Web3 identity")
                    Spacer(Modifier.height(10.dp))
                    Text("• Built-in AdBlocker")
                    Text("• Web3 browsing")
                    Text("• Privacy protection")
                }
            },
            confirmButton = {
                TextButton(onClick = { showProfile = false }) {
                    Text("Close", color = EmeraldBright)
                }
            }
        )
    }
}

@Composable
private fun DarkReferenceBottomBar(
    onHome: () -> Unit,
    onSearch: () -> Unit,
    onCenterAction: () -> Unit,
    onTabs: () -> Unit,
    onApps: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .border(
                1.dp,
                EmeraldAccent.copy(alpha = 0.25f),
                RoundedCornerShape(28.dp)
            ),
        shape = RoundedCornerShape(28.dp),
        color = DarkEmeraldGlass.copy(alpha = 0.94f),
        shadowElevation = 14.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DarkBottomNavItem(Icons.Filled.Home, "Home", active = true, onClick = onHome)
            DarkBottomNavItem(Icons.Outlined.Search, "Search", active = false, onClick = onSearch)

            // Center Glowing Orb Button
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .shadow(10.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF9333EA), Color(0xFF5B21B6))
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                    .clickable { onCenterAction() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Quick Actions",
                    tint = Color.White,
                    modifier = Modifier.size(23.dp)
                )
            }

            DarkBottomNavItem(Icons.Outlined.Tab, "Tabs", active = false, onClick = onTabs)
            DarkBottomNavItem(Icons.Outlined.GridView, "Apps", active = false, onClick = onApps)
        }
    }
}

@Composable
private fun DarkBottomNavItem(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val tint = if (active) EmeraldBright else TextSecondaryDark
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 4.dp),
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
private fun DarkSheetMiniAction(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DarkSurfaceCard,
        modifier = modifier
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = EmeraldBright,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimaryDark
            )
        }
    }
}

@Composable
private fun DarkServiceTile(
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
                .background(containerColor)
                .border(1.dp, iconTint.copy(alpha = 0.25f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = TextPrimaryDark)
    }
}

@Composable
private fun DarkUtilityTile(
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
            color = DarkSurfaceCard,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    icon,
                    contentDescription = label,
                    tint = Color(0xFFA78BFA),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            label,
            fontSize = 11.sp,
            color = TextSecondaryDark,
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
            color = TextPrimaryDark
        )
        if (action != null && onAction != null) {
            Text(
                action,
                modifier = Modifier.clickable { onAction() },
                color = EmeraldBright,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun HomeEmptyCard(title: String, subtitle: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = DarkSurfaceCard
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = TextPrimaryDark)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, fontSize = 12.sp, color = TextSecondaryDark)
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
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = DarkSurfaceCard
    ) {
        Row(
            Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Bookmark, contentDescription = null, tint = EmeraldBright)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    bookmark.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimaryDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    bookmark.url,
                    fontSize = 11.sp,
                    color = TextSecondaryDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Remove",
                    tint = TextSecondaryDark
                )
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
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = DarkSurfaceCard
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(EmeraldAccent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Text(recent.faviconText, color = EmeraldBright, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    recent.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimaryDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    recent.url,
                    fontSize = 11.sp,
                    color = TextSecondaryDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(recent.timestamp, fontSize = 10.sp, color = TextSecondaryDark)
        }
    }
}
