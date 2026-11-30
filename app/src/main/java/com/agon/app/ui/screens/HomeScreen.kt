
package com.agon.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Launch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.agon.app.ui.components.BeeBottomNav
import com.agon.app.ui.components.BrandHeader
import com.agon.app.ui.components.BrowserMoreMenuSheet
import com.agon.app.ui.components.FloatingAddressBar
import com.agon.app.ui.components.GlassCard
import com.agon.app.ui.components.GlassSurface
import com.agon.app.ui.components.QuickSettingsSheet
import com.agon.app.ui.components.TabSwitcherSheet
import com.agon.app.ui.theme.ElectricBlue
import com.agon.app.ui.theme.SoftCyan
import com.agon.app.ui.theme.Web3Green
import com.agon.app.viewmodel.BrowserViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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

    val snackbarHostState = remember { SnackbarHostState() }

    var showQuickSettingsSheet by remember { mutableStateOf(false) }
    var showMoreMenuSheet by remember { mutableStateOf(false) }
    var showAddSpeedDialDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showTabSwitcherSheet by remember { mutableStateOf(false) }
    var showBookmarksSheet by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }

    var newDialTitle by remember { mutableStateOf("") }
    var newDialUrl by remember { mutableStateOf("") }

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            BeeBottomNav(
                activeTab = "home",
                tabCount = tabCount,
                onHomeClick = {},
                onBackClick = { viewModel.goBack() },
                onForwardClick = { viewModel.goForward() },
                onNewTabClick = { viewModel.addNewTab() },
                onTabsCounterClick = { showTabSwitcherSheet = true },
                onMenuClick = { showMoreMenuSheet = true }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                BrandHeader(
                    onProfileClick = { showProfileDialog = true },
                    onSettingsClick = { showQuickSettingsSheet = true }
                )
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
                        viewModel.submitSearch("Voice Search Triggered")
                        onNavigateBrowserView()
                    }
                )
            }

            if (visibility.speedDial) {
                item {
                    SectionHeader(
                        title = "Speed Dial",
                        actionLabel = "+ Add Shortcut",
                        onActionClick = { showAddSpeedDialDialog = true }
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        maxItemsInEachRow = 4,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        speedDials.forEach { dial ->
                            SpeedDialCard(
                                item = dial,
                                onClick = {
                                    viewModel.submitSearch(dial.url)
                                    onNavigateBrowserView()
                                },
                                onDelete = {
                                    viewModel.removeSpeedDial(dial.id)
                                }
                            )
                        }
                    }
                }
            }

            if (visibility.frequentSites) {
                item {
                    SectionHeader(
                        title = "Frequently Visited",
                        actionLabel = null,
                        onActionClick = null
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(frequentSites) { item ->
                            FrequentSitePill(
                                item = item,
                                onClick = {
                                    viewModel.submitSearch(item.url)
                                    onNavigateBrowserView()
                                }
                            )
                        }
                    }
                }
            }

            if (visibility.web3DApps) {
                item {
                    SectionHeader(
                        title = "Web3 DApps Discovery",
                        actionLabel = "Explore All",
                        onActionClick = {
                            viewModel.submitSearch("https://dappradar.com")
                            onNavigateBrowserView()
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(dApps) { dapp ->
                            DAppCard(
                                dapp = dapp,
                                onClick = {
                                    viewModel.submitSearch(dapp.url)
                                    onNavigateBrowserView()
                                }
                            )
                        }
                    }
                }
            }

            if (visibility.bookmarks) {
                item {
                    SectionHeader(
                        title = "Bookmarks",
                        actionLabel = "View All (${bookmarks.size})",
                        onActionClick = { showBookmarksSheet = true }
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        bookmarks.take(3).forEach { bookmark ->
                            BookmarkRow(
                                bookmark = bookmark,
                                onClick = {
                                    viewModel.submitSearch(bookmark.url)
                                    onNavigateBrowserView()
                                },
                                onDelete = {
                                    viewModel.removeBookmark(bookmark.id)
                                }
                            )
                        }
                    }
                }
            }

            if (visibility.recentVisited) {
                item {
                    SectionHeader(
                        title = "Recently Visited",
                        actionLabel = "Clear History",
                        onActionClick = { viewModel.clearHistory() }
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        recents.forEach { recent ->
                            RecentVisitedRow(
                                recent = recent,
                                onClick = {
                                    viewModel.submitSearch(recent.url)
                                    onNavigateBrowserView()
                                }
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Tab Switcher
    if (showTabSwitcherSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTabSwitcherSheet = false },
            sheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = true
            )
        ) {
            TabSwitcherSheet(
                tabs = tabs,
                onSelectTab = { id ->
                    viewModel.openTab(id)
                    showTabSwitcherSheet = false
                    onNavigateBrowserView()
                },
                onCloseTab = { id ->
                    viewModel.closeTab(id)
                },
                onNewTab = {
                    viewModel.addNewTab()
                    showTabSwitcherSheet = false
                    onNavigateBrowserView()
                }
            )
        }
    }

    // All Bookmarks
    if (showBookmarksSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBookmarksSheet = false },
            sheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = true
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "All Bookmarks (${bookmarks.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (bookmarks.isEmpty()) {
                    Text(
                        text = "No bookmarks saved yet.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(450.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(bookmarks, key = { it.id }) { bookmark ->
                            BookmarkRow(
                                bookmark = bookmark,
                                onClick = {
                                    viewModel.submitSearch(bookmark.url)
                                    showBookmarksSheet = false
                                    onNavigateBrowserView()
                                },
                                onDelete = {
                                    viewModel.removeBookmark(bookmark.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Browsing History
    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = true
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Browsing History (${recents.size})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    TextButton(
                        onClick = { viewModel.clearHistory() },
                        enabled = recents.isNotEmpty()
                    ) {
                        Text("Clear All", color = ElectricBlue)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (recents.isEmpty()) {
                    Text(
                        text = "Your browsing history is empty.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(450.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(recents, key = { it.id }) { recent ->
                            RecentVisitedRow(
                                recent = recent,
                                onClick = {
                                    viewModel.submitSearch(recent.url)
                                    showHistorySheet = false
                                    onNavigateBrowserView()
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Quick Settings
    if (showQuickSettingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showQuickSettingsSheet = false },
            sheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = true
            )
        ) {
            QuickSettingsSheet(
                currentTheme = themeMode,
                sectionVisibility = visibility,
                onThemeChange = { viewModel.setThemeMode(it) },
                onToggleSection = { key, show ->
                    viewModel.toggleSection(key, show)
                },
                onOpenFullSettings = {
                    showQuickSettingsSheet = false
                    onNavigateSettingsScreen()
                }
            )
        }
    }

    // More Menu
    if (showMoreMenuSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMoreMenuSheet = false },
            sheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = true
            )
        ) {
            BrowserMoreMenuSheet(
                onAddBookmark = {
                    showMoreMenuSheet = false
                    viewModel.addBookmark(
                        "Current Page",
                        "https://bee.browser/current"
                    )
                },
                onAddSpeedDial = {
                    showMoreMenuSheet = false
                    showAddSpeedDialDialog = true
                },
                onOpenHistory = {
                    showMoreMenuSheet = false
                    showHistorySheet = true
                },
                onOpenDownloads = {
                    showMoreMenuSheet = false
                    viewModel.submitSearch("chrome://downloads")
                    onNavigateBrowserView()
                },
                onOpenExtensions = {
                    showMoreMenuSheet = false
                    viewModel.submitSearch("chrome://extensions")
                    onNavigateBrowserView()
                },
                onPrivacyShield = {
                    showMoreMenuSheet = false
                    viewModel.togglePrivacyShield()
                },
                onOpenSettings = {
                    showMoreMenuSheet = false
                    showQuickSettingsSheet = true
                }
            )
        }
    }

    // Add Speed Dial Dialog
    if (showAddSpeedDialDialog) {
        AlertDialog(
            onDismissRequest = { showAddSpeedDialDialog = false },
            title = { Text("Add Speed Dial Shortcut") },
            text = {
                Column {
                    OutlinedTextField(
                        value = newDialTitle,
                        onValueChange = { newDialTitle = it },
                        label = { Text("Website Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newDialUrl,
                        onValueChange = { newDialUrl = it },
                        label = { Text("Website URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.addSpeedDial(newDialTitle, newDialUrl)
                        newDialTitle = ""
                        newDialUrl = ""
                        showAddSpeedDialDialog = false
                    }
                ) {
                    Text("Add", color = ElectricBlue)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddSpeedDialDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Profile Dialog
    if (showProfileDialog) {
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text("BeeBrowser Profile & Web3 Identity") },
            text = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(ElectricBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🐝", fontSize = 24.sp)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                "Bee User #8842",
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "0x71C...3B92",
                                fontSize = 12.sp,
                                color = SoftCyan
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Features enabled:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• Built-in AdBlocker Active", fontSize = 13.sp)
                    Text("• Web3 Provider Wallet Connected", fontSize = 13.sp)
                    Text("• Encrypted Cloud Sync", fontSize = 13.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showProfileDialog = false }) {
                    Text("Close", color = ElectricBlue)
                }
            }
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String?,
    onActionClick: (() -> Unit)?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = ElectricBlue,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { onActionClick() }
            )
        }
    }
}

@Composable
private fun SpeedDialCard(
    item: SpeedDialItem,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(76.dp)
            .clickable { onClick() }
    ) {
        GlassSurface(
            modifier = Modifier.size(58.dp),
            shape = RoundedCornerShape(18.dp),
            elevation = 4.dp
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(item.color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.iconLetter,
                    color = item.color,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = item.title,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun FrequentSitePill(
    item: SpeedDialItem,
    onClick: () -> Unit
) {
    GlassSurface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        elevation = 4.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(item.color.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.iconLetter,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = item.color
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = item.title,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun DAppCard(
    dapp: DAppItem,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.width(200.dp),
        onClick = onClick,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ElectricBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dapp.iconLetter,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = dapp.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = dapp.chain,
                        fontSize = 10.sp,
                        color = Web3Green,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = dapp.description,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 14.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dapp.usersCount,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Icon(
                    imageVector = Icons.Default.Launch,
                    contentDescription = "Open DApp",
                    tint = ElectricBlue,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun BookmarkRow(
    bookmark: BookmarkItem,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Bookmark,
                contentDescription = null,
                tint = ElectricBlue,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bookmark.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = bookmark.url,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove Bookmark",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun RecentVisitedRow(
    recent: RecentVisitedItem,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = recent.faviconText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoftCyan
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = recent.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = recent.url,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = recent.timestamp,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
