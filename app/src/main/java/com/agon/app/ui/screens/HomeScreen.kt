
package com.agon.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Launch
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agon.app.data.BookmarkItem
import com.agon.app.data.DAppItem
import com.agon.app.data.RecentVisitedItem
import com.agon.app.data.SpeedDialItem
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
    val tabCount by viewModel.tabCount.collectAsState()
    val tabs by viewModel.tabs.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()

    var showQuickSettings by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showAddDial by remember { mutableStateOf(false) }
    var showProfile by remember { mutableStateOf(false) }
    var showTabs by remember { mutableStateOf(false) }
    var showBookmarks by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newUrl by remember { mutableStateOf("") }

    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            snackbar.showSnackbar(it)
            viewModel.clearToast()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            HomeNavigationDock(
                onHome = {},
                onApps = { showMoreMenu = true },
                onBookmarks = { showBookmarks = true },
                onDownloads = {
                    viewModel.submitSearch("chrome://downloads")
                    onNavigateBrowserView()
                },
                onSettings = { showQuickSettings = true }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 12.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            "BeeBrowser",
                            fontSize = 27.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            "A smarter way to explore",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        HomeRoundButton("🐝") { showProfile = true }
                        HomeRoundButton("⚙️") { showQuickSettings = true }
                    }
                }
            }

            item {
                FloatingAddressBar(
                    query = searchQuery,
                    selectedEngine = searchEngine,
                    onQueryChange = { viewModel.setSearchQuery(it) },
                    onSearchSubmit = {
                        viewModel.submitSearch(it)
                        onNavigateBrowserView()
                    },
                    onEngineSelected = { viewModel.setSearchEngine(it) },
                    onVoiceSearchClick = {
                        viewModel.submitSearch("Voice Search")
                        onNavigateBrowserView()
                    }
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Explore",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                "Your digital world, one tap away",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { showMoreMenu = true }) {
                            Text("Apps")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeServiceCard(
                            "🖼️", "Images", Color(0xFFFF8A65),
                            Modifier.weight(1f)
                        ) {
                            viewModel.submitSearch("Google Images")
                            onNavigateBrowserView()
                        }
                        HomeServiceCard(
                            "🎬", "Movies", Color(0xFF8B80F9),
                            Modifier.weight(1f)
                        ) {
                            viewModel.submitSearch("Movies")
                            onNavigateBrowserView()
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeServiceCard(
                            "🎵", "Music", Color(0xFF26BFA6),
                            Modifier.weight(1f)
                        ) {
                            viewModel.submitSearch("Music")
                            onNavigateBrowserView()
                        }
                        HomeServiceCard(
                            "⚽", "Sports", Color(0xFFFFB74D),
                            Modifier.weight(1f)
                        ) {
                            viewModel.submitSearch("Sports")
                            onNavigateBrowserView()
                        }
                    }
                }
            }

            if (visibility.speedDial) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        HomeSectionTitle(
                            "Speed Dial",
                            "+ Add",
                            { showAddDial = true }
                        )
                        if (speedDials.isEmpty()) {
                            HomeEmptyCard(
                                "No shortcuts yet",
                                "Add your favorite websites here."
                            )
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
                                                .size(58.dp)
                                                .clip(RoundedCornerShape(20.dp))
                                                .background(dial.color.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                dial.iconLetter,
                                                fontSize = 22.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = dial.color
                                            )
                                        }
                                        Spacer(Modifier.height(7.dp))
                                        Text(
                                            dial.title,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = MaterialTheme.colorScheme.onSurface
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
                                GlassSurface(
                                    modifier = Modifier.clickable {
                                        viewModel.submitSearch(site.url)
                                        onNavigateBrowserView()
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    elevation = 3.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            horizontal = 14.dp,
                                            vertical = 11.dp
                                        ),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            site.iconLetter,
                                            color = site.color,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            site.title,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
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
                        HomeSectionTitle(
                            "Web3 Discovery",
                            "Explore",
                            {
                                viewModel.submitSearch("https://dappradar.com")
                                onNavigateBrowserView()
                            }
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(dApps) { app ->
                                GlassCard(
                                    modifier = Modifier.width(205.dp),
                                    onClick = {
                                        viewModel.submitSearch(app.url)
                                        onNavigateBrowserView()
                                    },
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Column(Modifier.padding(14.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                Modifier
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(12.dp))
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
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    app.chain,
                                                    fontSize = 10.sp,
                                                    color = Web3Green
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        Text(
                                            app.description,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            app.usersCount,
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        HomeSectionTitle(
                            "Bookmarks",
                            "View All (${bookmarks.size})",
                            { showBookmarks = true }
                        )
                        bookmarks.take(3).forEach { bookmark ->
                            HomeBookmarkRow(
                                bookmark,
                                onClick = {
                                    viewModel.submitSearch(bookmark.url)
                                    onNavigateBrowserView()
                                },
                                onDelete = { viewModel.removeBookmark(bookmark.id) }
                            )
                        }
                        if (bookmarks.isEmpty()) {
                            HomeEmptyCard("No bookmarks saved", "Your saved pages will appear here.")
                        }
                    }
                }
            }

            if (visibility.recentVisited) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HomeSectionTitle(
                            "Recently Visited",
                            "Clear",
                            { viewModel.clearHistory() }
                        )
                        recents.take(5).forEach { recent ->
                            HomeRecentRow(recent) {
                                viewModel.submitSearch(recent.url)
                                onNavigateBrowserView()
                            }
                        }
                        if (recents.isEmpty()) {
                            HomeEmptyCard("Nothing visited yet", "Websites you visit will appear here.")
                        }
                    }
                }
            }
        }
    }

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
            Column(
                Modifier.fillMaxWidth().padding(18.dp).padding(bottom = 24.dp)
            ) {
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
                                bookmark,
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
            Column(
                Modifier.fillMaxWidth().padding(18.dp).padding(bottom = 24.dp)
            ) {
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

    if (showMoreMenu) {
        ModalBottomSheet(
            onDismissRequest = { showMoreMenu = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            BrowserMoreMenuSheet(
                onAddBookmark = {
                    showMoreMenu = false
                    viewModel.addBookmark("Current Page", "https://bee.browser/current")
                },
                onAddSpeedDial = {
                    showMoreMenu = false
                    showAddDial = true
                },
                onOpenHistory = {
                    showMoreMenu = false
                    showHistory = true
                },
                onOpenDownloads = {
                    showMoreMenu = false
                    viewModel.submitSearch("chrome://downloads")
                    onNavigateBrowserView()
                },
                onOpenExtensions = {
                    showMoreMenu = false
                    viewModel.submitSearch("chrome://extensions")
                    onNavigateBrowserView()
                },
                onPrivacyShield = {
                    showMoreMenu = false
                    viewModel.togglePrivacyShield()
                },
                onOpenSettings = {
                    showMoreMenu = false
                    showQuickSettings = true
                }
            )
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
                    Text("🐝  Bee User", fontWeight = FontWeight.Bold)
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
private fun HomeNavigationDock(
    onHome: () -> Unit,
    onApps: () -> Unit,
    onBookmarks: () -> Unit,
    onDownloads: () -> Unit,
    onSettings: () -> Unit
) {
    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(30.dp),
        elevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomeDockItem("⌂", "Home", true, onHome)
            HomeDockItem("▦", "Apps", false, onApps)
            HomeDockItem("♡", "Saved", false, onBookmarks)
            HomeDockItem("↓", "Files", false, onDownloads)
            HomeDockItem("⚙", "Settings", false, onSettings)
        }
    }
}

@Composable
private fun HomeDockItem(
    symbol: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .background(
                if (selected) ElectricBlue.copy(alpha = 0.15f)
                else Color.Transparent
            )
            .padding(horizontal = 13.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            symbol,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) ElectricBlue
            else MaterialTheme.colorScheme.onSurface
        )
        Text(
            label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) ElectricBlue
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun HomeRoundButton(
    symbol: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(symbol, fontSize = 19.sp)
    }
}

@Composable
private fun HomeServiceCard(
    icon: String,
    title: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassSurface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(23.dp),
        elevation = 5.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(43.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(accent.copy(alpha = 0.17f)),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 23.sp)
            }
            Spacer(Modifier.width(11.dp))
            Text(
                title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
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
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (action != null && onAction != null) {
            Text(
                action,
                modifier = Modifier.clickable { onAction() },
                color = ElectricBlue,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun HomeEmptyCard(title: String, subtitle: String) {
    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        elevation = 2.dp
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(
                subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HomeBookmarkRow(
    bookmark: BookmarkItem,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Bookmark,
                contentDescription = null,
                tint = ElectricBlue
            )
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    bookmark.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    bookmark.url,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Close, contentDescription = "Remove")
            }
        }
    }
}

@Composable
private fun HomeRecentRow(
    recent: RecentVisitedItem,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            Modifier.padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(SoftCyan.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    recent.faviconText,
                    color = SoftCyan,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    recent.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    recent.url,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                recent.timestamp,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
