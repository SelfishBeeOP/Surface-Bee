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
import com.agon.app.ui.theme.ElectricBlue
import com.agon.app.ui.theme.SoftCyan
import com.agon.app.ui.theme.ThemeMode
import com.agon.app.ui.theme.Web3Green
import com.agon.app.viewmodel.BrowserViewModel

private data class HomePalette(
    val isDark: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val bgDeep: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val sheetBg: Color,
    val bottomBarGlass: Color,
    val emeraldAccent: Color,
    val emeraldBright: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val subtleBorder: Color
)

private fun getHomePalette(isDark: Boolean): HomePalette {
    return if (isDark) {
        HomePalette(
            isDark = true,
            bgTop = Color(0xFF172126),
            bgMid = Color(0xFF0E1418),
            bgBottom = Color(0xFF080B0E),
            bgDeep = Color(0xFF050709),
            surfaceCard = Color(0xFF151C21),
            surfaceElevated = Color(0xFF1D262D),
            sheetBg = Color(0xFF11171B),
            bottomBarGlass = Color(0xFF0F241F).copy(alpha = 0.88f),
            emeraldAccent = Color(0xFF10B981),
            emeraldBright = Color(0xFF34D399),
            textPrimary = Color(0xFFF3F6F8),
            textSecondary = Color(0xFF94A3B8),
            subtleBorder = Color.White.copy(alpha = 0.08f)
        )
    } else {
        HomePalette(
            isDark = false,
            bgTop = Color(0xFFEAF6F1),
            bgMid = Color(0xFFF4F9F7),
            bgBottom = Color(0xFFFFFFFF),
            bgDeep = Color(0xFFF8FAFC),
            surfaceCard = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFF1F5F9),
            sheetBg = Color(0xFFFFFFFF),
            bottomBarGlass = Color(0xFFF6FAF8).copy(alpha = 0.92f),
            emeraldAccent = Color(0xFF059669),
            emeraldBright = Color(0xFF059669),
            textPrimary = Color(0xFF0F172A),
            textSecondary = Color(0xFF475569),
            subtleBorder = Color(0xFF0F172A).copy(alpha = 0.08f)
        )
    }
}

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
            palette.bgTop,
            palette.bgMid,
            palette.bgBottom,
            palette.bgDeep
        )
    )

    Scaffold(
        containerColor = palette.bgBottom,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            AdaptiveBottomBar(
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
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Top Header: Avatar + Translucent Filter Button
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
                                .background(palette.surfaceElevated)
                                .border(1.5.dp, palette.emeraldAccent.copy(alpha = 0.55f), CircleShape)
                                .clickable { showProfile = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "TB",
                                color = palette.emeraldBright,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(
                                    if (palette.isDark) Color.White.copy(alpha = 0.08f)
                                    else Color.Black.copy(alpha = 0.05f)
                                )
                                .border(1.dp, palette.subtleBorder, CircleShape)
                                .clickable { showQuickSettings = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = "Quick Settings",
                                tint = palette.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Hero Headline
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
                            color = palette.textPrimary.copy(alpha = 0.94f),
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = "Check The Breaking",
                            fontSize = 31.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.textPrimary.copy(alpha = 0.62f),
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = "News Today...",
                            fontSize = 31.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.textPrimary.copy(alpha = 0.40f),
                            letterSpacing = (-0.5).sp
                        )
                    }
                }

                // Glass Search Bar
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .shadow(if (palette.isDark) 12.dp else 4.dp, RoundedCornerShape(28.dp))
                            .border(
                                1.dp,
                                palette.subtleBorder,
                                RoundedCornerShape(28.dp)
                            ),
                        shape = RoundedCornerShape(28.dp),
                        color = palette.surfaceCard.copy(alpha = 0.95f)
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
                                    .background(palette.emeraldAccent.copy(alpha = 0.12f))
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
                                    color = palette.emeraldBright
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
                                    tint = palette.emeraldBright,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // 3-Column Feature Cards (Music, Club Score & Win, Image Search)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 1. Music Card
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(154.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        if (palette.isDark) listOf(Color(0xFF3B1347), Color(0xFF14071A))
                                        else listOf(Color(0xFFF5D0FE), Color(0xFFFAE8FF))
                                    )
                                )
                                .border(1.dp, palette.subtleBorder, RoundedCornerShape(18.dp))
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
                                    tint = if (palette.isDark) Color(0xFFE879F9) else Color(0xFFA21CAF),
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "Music",
                                    color = palette.textPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (palette.isDark) Color.White.copy(alpha = 0.16f)
                                            else Color.Black.copy(alpha = 0.08f)
                                        )
                                        .clickable { isMusicPlaying = !isMusicPlaying },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isMusicPlaying) Icons.Default.PlayArrow else Icons.Default.Pause,
                                        contentDescription = "Play/Pause",
                                        tint = palette.textPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Paranoia",
                                    color = palette.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "BeeStream",
                                    color = palette.textSecondary,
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
                                .height(154.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        if (palette.isDark) listOf(Color(0xFF15382B), Color(0xFF0A1A14))
                                        else listOf(Color(0xFFD1FAE5), Color(0xFFECFDF5))
                                    )
                                )
                                .border(1.dp, palette.emeraldAccent.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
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
                                    tint = palette.emeraldBright,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "Club",
                                    color = palette.textPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .align(Alignment.Center)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFBBF24).copy(alpha = 0.20f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stars,
                                    contentDescription = null,
                                    tint = Color(0xFFF59E0B),
                                    modifier = Modifier.size(34.dp)
                                )
                            }

                            Text(
                                "Score and Win",
                                color = palette.textPrimary,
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
                                .height(154.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        if (palette.isDark) listOf(Color(0xFF232C35), Color(0xFF10151A))
                                        else listOf(Color(0xFFE0F2FE), Color(0xFFF0F9FF))
                                    )
                                )
                                .border(1.dp, palette.subtleBorder, RoundedCornerShape(18.dp))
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
                                    tint = if (palette.isDark) SoftCyan else ElectricBlue,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "Image",
                                    color = palette.textPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .align(Alignment.Center)
                                    .clip(CircleShape)
                                    .background(
                                        if (palette.isDark) Color.White.copy(alpha = 0.08f)
                                        else Color.Black.copy(alpha = 0.06f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Image,
                                    contentDescription = null,
                                    tint = palette.textPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            Text(
                                "Search",
                                color = palette.textPrimary,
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
                            tint = palette.emeraldBright.copy(alpha = 0.85f),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Scroll down for more",
                            fontSize = 12.sp,
                            color = palette.textSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Speed Dial Section
                if (visibility.speedDial) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HomeSectionTitle("Speed Dial", "+ Add", palette) { showAddDial = true }
                            if (speedDials.isEmpty()) {
                                HomeEmptyCard("No shortcuts yet", "Add your favorite websites here.", palette)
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

                // Frequently Visited
                if (visibility.frequentSites) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HomeSectionTitle("Frequently Visited", null, palette, null)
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
                                                palette.subtleBorder,
                                                RoundedCornerShape(16.dp)
                                            ),
                                        shape = RoundedCornerShape(16.dp),
                                        color = palette.surfaceCard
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
                                            Text(site.title, fontSize = 12.sp, color = palette.textPrimary)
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
                            HomeSectionTitle("Web3 Discovery", "Explore", palette) {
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
                                                        color = palette.textPrimary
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

                // Bookmarks
                if (visibility.bookmarks) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HomeSectionTitle("Bookmarks", "View All (${bookmarks.size})", palette) {
                                showBookmarks = true
                            }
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

                // Recently Visited
                if (visibility.recentVisited) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HomeSectionTitle("Recently Visited", "Clear", palette) {
                                viewModel.clearHistory()
                            }
                            recents.take(5).forEach { recent ->
                                HomeRecentRow(recent, palette) {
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

    if (showBookmarks) {
        ModalBottomSheet(
            onDismissRequest = { showBookmarks = false },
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
                        Text("Clear All", color = palette.emeraldBright)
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
            containerColor = palette.sheetBg,
            contentColor = palette.textPrimary,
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
                                showProfile = true
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Outlined.CardGiftcard,
                                contentDescription = "Rewards",
                                tint = palette.emeraldBright
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (palette.isDark) Color(0xFF231B38) else Color(0xFFF3E8FF),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFF7C3AED).copy(alpha = 0.35f), RoundedCornerShape(18.dp))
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
                            color = if (palette.isDark) Color(0xFFC4B5FD) else Color(0xFF6D28D9),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = if (palette.isDark) Color(0xFFC4B5FD) else Color(0xFF6D28D9)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surfaceCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, palette.subtleBorder, RoundedCornerShape(18.dp))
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
                                color = palette.textPrimary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Register, collect points and get rewards.",
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }
                        Icon(
                            Icons.Default.Stars,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(34.dp)
                        )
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
                        showHistory = true
                    }
                    AdaptiveSheetMiniAction(
                        icon = Icons.Outlined.BookmarkBorder,
                        label = "Bookmarks",
                        palette = palette,
                        modifier = Modifier.weight(1f)
                    ) {
                        showMoreMenu = false
                        showBookmarks = true
                    }
                }

                Text(
                    "Services",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = palette.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdaptiveServiceTile(
                        Icons.Outlined.Image,
                        "Image",
                        if (palette.isDark) Color(0xFF172B44) else Color(0xFFDBEAFE),
                        if (palette.isDark) Color(0xFF60A5FA) else Color(0xFF2563EB),
                        palette,
                        Modifier.weight(1f)
                    ) {
                        showMoreMenu = false
                        viewModel.submitSearch("Google Images")
                        onNavigateBrowserView()
                    }
                    AdaptiveServiceTile(
                        Icons.Outlined.Movie,
                        "Movie",
                        if (palette.isDark) Color(0xFF382B14) else Color(0xFFFEF3C7),
                        if (palette.isDark) Color(0xFFFBBF24) else Color(0xFFD97706),
                        palette,
                        Modifier.weight(1f)
                    ) {
                        showMoreMenu = false
                        viewModel.submitSearch("Movies")
                        onNavigateBrowserView()
                    }
                    AdaptiveServiceTile(
                        Icons.Outlined.MusicNote,
                        "Music",
                        if (palette.isDark) Color(0xFF3B1822) else Color(0xFFFEE2E2),
                        if (palette.isDark) Color(0xFFF87171) else Color(0xFFDC2626),
                        palette,
                        Modifier.weight(1f)
                    ) {
                        showMoreMenu = false
                        viewModel.submitSearch("Music")
                        onNavigateBrowserView()
                    }
                    AdaptiveServiceTile(
                        Icons.Outlined.SportsSoccer,
                        "Sport",
                        if (palette.isDark) Color(0xFF133326) else Color(0xFFD1FAE5),
                        palette.emeraldBright,
                        palette,
                        Modifier.weight(1f)
                    ) {
                        showMoreMenu = false
                        viewModel.submitSearch("Sports")
                        onNavigateBrowserView()
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdaptiveUtilityTile(Icons.Outlined.CalendarMonth, "Calender", palette, Modifier.weight(1f)) {
                        showMoreMenu = false
                        viewModel.submitSearch("Calendar")
                        onNavigateBrowserView()
                    }
                    AdaptiveUtilityTile(Icons.Outlined.WbCloudy, "Weather", palette, Modifier.weight(1f)) {
                        showMoreMenu = false
                        viewModel.submitSearch("Weather")
                        onNavigateBrowserView()
                    }
                    AdaptiveUtilityTile(Icons.Outlined.Calculate, "Calculator", palette, Modifier.weight(1f)) {
                        showMoreMenu = false
                        viewModel.submitSearch("Calculator")
                        onNavigateBrowserView()
                    }
                    AdaptiveUtilityTile(Icons.Default.Add, "Add", palette, Modifier.weight(1f)) {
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
                    newTitle = ""
                    newUrl = ""
                    showAddDial = false
                }) { Text("Add", color = palette.emeraldBright) }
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
            title = { Text("BeeBrowser Profile") },
            text = {
                Column {
                    Text("🐝  TechieBeeOP", fontWeight = FontWeight.Bold, color = palette.textPrimary)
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
                    Text("Close", color = palette.emeraldBright)
                }
            }
        )
    }
}

@Composable
private fun AdaptiveBottomBar(
    palette: HomePalette,
    onHome: () -> Unit,
    onSearch: () -> Unit,
    onCenterAction: () -> Unit,
    onTabs: () -> Unit,
    onApps: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(28.dp),
        color = palette.bottomBarGlass,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AdaptiveBottomNavItem(Icons.Filled.Home, "Home", active = true, palette = palette, onClick = onHome)
            AdaptiveBottomNavItem(Icons.Outlined.Search, "Search", active = false, palette = palette, onClick = onSearch)

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF9333EA), Color(0xFF5B21B6))
                        )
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
    val tint = if (active) palette.emeraldBright else palette.textSecondary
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
                tint = palette.emeraldBright,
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
private fun AdaptiveServiceTile(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    iconTint: Color,
    palette: HomePalette,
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
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary)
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
                    tint = Color(0xFFA78BFA),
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
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary
        )
        if (action != null && onAction != null) {
            Text(
                action,
                modifier = Modifier.clickable { onAction() },
                color = palette.emeraldBright,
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
            Icon(Icons.Default.Bookmark, contentDescription = null, tint = palette.emeraldBright)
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
                    .background(palette.emeraldAccent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Text(recent.faviconText, color = palette.emeraldBright, fontWeight = FontWeight.Bold)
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
