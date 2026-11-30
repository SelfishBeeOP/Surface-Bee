package com.agon.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SignalWifiOff
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agon.app.data.ToolbarActionEnum
import com.agon.app.data.ToolbarPosition
import com.agon.app.data.WebPageState
import com.agon.app.ui.components.LiquidGlassTopBar
import com.agon.app.ui.components.LiquidGlassToolbar
import com.agon.app.ui.components.PageMenuGlassSheet
import com.agon.app.ui.components.TabSwitcherSheet
import com.agon.app.ui.components.ToolbarCustomizationSheet
import com.agon.app.ui.theme.ElectricBlue
import com.agon.app.ui.theme.SecureLockGreen
import com.agon.app.ui.theme.SoftCyan
import com.agon.app.ui.theme.Web3Green
import com.agon.app.viewmodel.BrowserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserViewScreen(
    viewModel: BrowserViewModel,
    onGoHome: () -> Unit
) {
    val activeUrl by viewModel.activeTabUrl.collectAsState()
    val activeTitle by viewModel.activeTabTitle.collectAsState()
    val searchEngine by viewModel.searchEngine.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val pageProgress by viewModel.pageProgress.collectAsState()
    val webPageState by viewModel.webPageState.collectAsState()
    val isDesktopSite by viewModel.isDesktopSite.collectAsState()
    val isPrivacyShieldActive by viewModel.isPrivacyShieldActive.collectAsState()
    val isBookmarked by viewModel.isBookmarked.collectAsState()
    val tabs by viewModel.tabs.collectAsState()
    val tabCount by viewModel.tabCount.collectAsState()
    val toolbarConfig by viewModel.toolbarConfig.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()

    var isToolbarVisible by remember { mutableStateOf(true) }

    var showTabSwitcherSheet by remember { mutableStateOf(false) }
    var showMenuSheet by remember { mutableStateOf(false) }
    var showCustomizerSheet by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }
    var showPageInfoDialog by remember { mutableStateOf(false) }
    var showWalletDialog by remember { mutableStateOf(false) }
    var showExtensionsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main Rendered Viewport Content according to state
            when (webPageState) {
                WebPageState.NORMAL -> {
                    RenderNormalWebPageContent(
                        url = activeUrl,
                        title = activeTitle,
                        isDesktopSite = isDesktopSite,
                        listState = listState,
                        onNavigateUrl = { viewModel.submitSearch(it) }
                    )
                }

                WebPageState.LOADING -> {
                    RenderLoadingStateView()
                }

                WebPageState.OFFLINE -> {
                    RenderOfflineStateView(
                        onRetry = { viewModel.reloadPage() }
                    )
                }

                WebPageState.ERROR -> {
                    RenderErrorStateView(
                        url = activeUrl,
                        onReload = { viewModel.reloadPage() },
                        onGoHome = onGoHome
                    )
                }

                WebPageState.EMPTY -> {
                    RenderEmptyPageStateView(
                        searchEngineName = searchEngine.name,
                        onSearch = { viewModel.submitSearch(it) }
                    )
                }
            }

            // Top Floating Liquid Glass Address Bar
            Column(modifier = Modifier.align(Alignment.TopCenter)) {
                LiquidGlassTopBar(
                    url = activeUrl,
                    searchEngine = searchEngine,
                    isLoading = isLoading,
                    progress = pageProgress,
                    isBookmarked = isBookmarked,
                    onQuerySubmit = { viewModel.submitSearch(it) },
                    onEngineSelected = { viewModel.setSearchEngine(it) },
                    onReload = { viewModel.reloadPage() },
                    onBookmarkToggle = { viewModel.toggleBookmarkActivePage() }
                )

                // If Toolbar Position is TOP, render floating toolbar right below top address bar!
                if (toolbarConfig.position == ToolbarPosition.TOP) {
                    AnimatedVisibility(
                        visible = isToolbarVisible,
                        enter = slideInVertically(initialOffsetY = { -it }),
                        exit = slideOutVertically(targetOffsetY = { -it })
                    ) {
                        LiquidGlassToolbar(
                            config = toolbarConfig,
                            tabCount = tabCount,
                            isBookmarked = isBookmarked,
                            onActionClick = { action ->
                                handleToolbarAction(
                                    action = action,
                                    viewModel = viewModel,
                                    onGoHome = onGoHome,
                                    onOpenTabs = { showTabSwitcherSheet = true },
                                    onOpenShare = { showShareDialog = true },
                                    onOpenMenu = { showMenuSheet = true },
                                    onOpenSettings = { showCustomizerSheet = true },
                                    onOpenWallet = { showWalletDialog = true },
                                    onOpenExtensions = { showExtensionsDialog = true }
                                )
                            }
                        )
                    }
                }
            }

            // If Toolbar Position is BOTTOM, render floating toolbar at bottom of screen!
            if (toolbarConfig.position == ToolbarPosition.BOTTOM) {
                AnimatedVisibility(
                    visible = isToolbarVisible,
                    enter = slideInVertically(initialOffsetY = { it }),
                    exit = slideOutVertically(targetOffsetY = { it }),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    LiquidGlassToolbar(
                        config = toolbarConfig,
                        tabCount = tabCount,
                        isBookmarked = isBookmarked,
                        onActionClick = { action ->
                            handleToolbarAction(
                                action = action,
                                viewModel = viewModel,
                                onGoHome = onGoHome,
                                onOpenTabs = { showTabSwitcherSheet = true },
                                onOpenShare = { showShareDialog = true },
                                onOpenMenu = { showMenuSheet = true },
                                onOpenSettings = { showCustomizerSheet = true },
                                onOpenWallet = { showWalletDialog = true },
                                onOpenExtensions = { showExtensionsDialog = true }
                            )
                        }
                    )
                }
            }
        }
    }

    // Dedicated Toolbar Customization Center Modal Sheet
    if (showCustomizerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCustomizerSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            ToolbarCustomizationSheet(
                config = toolbarConfig,
                onPositionChange = { viewModel.setToolbarPosition(it) },
                onOpacityChange = { viewModel.setToolbarOpacity(it) },
                onBlurChange = { viewModel.setToolbarBlur(it) },
                onTintChange = { viewModel.setToolbarTint(it) },
                onCornerRadiusChange = { viewModel.setToolbarCornerRadius(it) },
                onSizeChange = { viewModel.setToolbarSize(it) },
                onIconSpacingChange = { viewModel.setToolbarIconSpacing(it) },
                onMoveActionLeft = { viewModel.moveActionLeft(it) },
                onMoveActionRight = { viewModel.moveActionRight(it) },
                onAddAction = { viewModel.addActionToToolbar(it) },
                onRemoveAction = { viewModel.removeActionFromToolbar(it) },
                onResetDefaults = { viewModel.resetToolbarToDefaults() }
            )
        }
    }

    // Tab Switcher Modal Sheet
    if (showTabSwitcherSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTabSwitcherSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            TabSwitcherSheet(
                tabs = tabs,
                onSelectTab = { id ->
                    viewModel.openTab(id)
                    showTabSwitcherSheet = false
                },
                onCloseTab = { id -> viewModel.closeTab(id) },
                onNewTab = {
                    viewModel.addNewTab()
                    showTabSwitcherSheet = false
                }
            )
        }
    }

    // Three-Dot Glass Page Menu Sheet
    if (showMenuSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMenuSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            PageMenuGlassSheet(
                isDesktopSite = isDesktopSite,
                isPrivacyShieldActive = isPrivacyShieldActive,
                currentState = webPageState,
                onToggleDesktopSite = { viewModel.toggleDesktopSite() },
                onTogglePrivacyShield = { viewModel.togglePrivacyShield() },
                onSelectState = { state ->
                    viewModel.setPageState(state)
                    showMenuSheet = false
                },
                onFindInPage = {
                    showMenuSheet = false
                    viewModel.submitSearch("Find in page: Uniswap")
                },
                onTranslate = {
                    showMenuSheet = false
                    viewModel.submitSearch("Translating page to English...")
                },
                onShowPageInfo = {
                    showMenuSheet = false
                    showPageInfoDialog = true
                },
                onOpenToolbarCustomizer = {
                    showMenuSheet = false
                    showCustomizerSheet = true
                }
            )
        }
    }

    // Share Dialog
    if (showShareDialog) {
        AlertDialog(
            onDismissRequest = { showShareDialog = false },
            title = { Text("Share Page Link") },
            text = {
                Column {
                    Text(text = activeTitle, fontWeight = FontWeight.Bold)
                    Text(text = activeUrl, fontSize = 12.sp, color = ElectricBlue)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Share to X, Telegram, WhatsApp, or Copy Link to Clipboard.", fontSize = 12.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showShareDialog = false }) {
                    Text("Copy Link", color = ElectricBlue)
                }
            },
            dismissButton = {
                TextButton(onClick = { showShareDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Web3 Wallet Dialog
    if (showWalletDialog) {
        AlertDialog(
            onDismissRequest = { showWalletDialog = false },
            title = { Text("BeeBrowser Web3 Wallet") },
            text = {
                Column {
                    Text("Address: 0x71C...3B92", fontWeight = FontWeight.Bold, color = ElectricBlue)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Connected to Ethereum Mainnet (Chain ID 1)", fontSize = 12.sp)
                    Text("Provider status: Active injection", fontSize = 12.sp, color = Web3Green)
                }
            },
            confirmButton = {
                TextButton(onClick = { showWalletDialog = false }) {
                    Text("Close", color = ElectricBlue)
                }
            }
        )
    }

    // Extensions Dialog
    if (showExtensionsDialog) {
        AlertDialog(
            onDismissRequest = { showExtensionsDialog = false },
            title = { Text("BeeBrowser Extensions") },
            text = {
                Column {
                    Text("• BeeShield AdBlocker (v2.4 - Enabled)", fontSize = 13.sp)
                    Text("• Web3 Provider Injection (v1.8 - Enabled)", fontSize = 13.sp)
                    Text("• IPFS Resolver (v0.9 - Active)", fontSize = 13.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showExtensionsDialog = false }) {
                    Text("Done", color = ElectricBlue)
                }
            }
        )
    }

    // Page Info Security Dialog
    if (showPageInfoDialog) {
        AlertDialog(
            onDismissRequest = { showPageInfoDialog = false },
            title = { Text("Page Security Info") },
            text = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = SecureLockGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Connection is Secure", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Issuer: BeeShield Global Authority", fontSize = 12.sp)
                    Text("Protocol: TLS 1.3, AES_256_GCM", fontSize = 12.sp)
                    Text("Cookies: 3 First-Party, 0 Third-Party", fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("BeeShield has blocked 14 trackers on this site.", fontSize = 11.sp, color = SoftCyan)
                }
            },
            confirmButton = {
                TextButton(onClick = { showPageInfoDialog = false }) {
                    Text("Close", color = ElectricBlue)
                }
            }
        )
    }
}

private fun handleToolbarAction(
    action: ToolbarActionEnum,
    viewModel: BrowserViewModel,
    onGoHome: () -> Unit,
    onOpenTabs: () -> Unit,
    onOpenShare: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenExtensions: () -> Unit
) {
    when (action) {
        ToolbarActionEnum.BACK -> viewModel.reloadPage()
        ToolbarActionEnum.FORWARD -> viewModel.reloadPage()
        ToolbarActionEnum.RELOAD -> viewModel.reloadPage()
        ToolbarActionEnum.HOME -> onGoHome()
        ToolbarActionEnum.NEW_TAB -> viewModel.addNewTab()
        ToolbarActionEnum.TABS -> onOpenTabs()
        ToolbarActionEnum.BOOKMARK -> viewModel.toggleBookmarkActivePage()
        ToolbarActionEnum.DOWNLOADS -> viewModel.showToast("Opening Downloads Manager...")
        ToolbarActionEnum.SHARE -> onOpenShare()
        ToolbarActionEnum.EXTENSIONS -> onOpenExtensions()
        ToolbarActionEnum.WALLET -> onOpenWallet()
        ToolbarActionEnum.SETTINGS -> onOpenSettings()
        ToolbarActionEnum.MENU -> onOpenMenu()
    }
}

@Composable
private fun RenderNormalWebPageContent(
    url: String,
    title: String,
    isDesktopSite: Boolean,
    listState: androidx.compose.foundation.lazy.LazyListState,
    onNavigateUrl: (String) -> Unit
) {
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(72.dp)) // Clearance for floating top glass bar
        }

        // Webpage Header Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ElectricBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🦄", fontSize = 22.sp)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = SecureLockGreen,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = url,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Swap, earn, and build on the leading decentralized crypto trading protocol on Ethereum and Layer 2 chains.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(ElectricBlue)
                                .clickable { onNavigateUrl("https://app.uniswap.org/#/swap") }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("Launch App", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable { onNavigateUrl("https://docs.uniswap.org") }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("Developer Docs", color = SoftCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Live Protocol Metrics Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Protocol Analytics (Live)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricItem("24h Volume", "$1.42 Billion")
                        MetricItem("Total TVL", "$4.80 Billion")
                        MetricItem("Supported Chains", "11 Networks")
                    }
                }
            }
        }

        // Trending Web3 Pools / Feed
        item {
            Text(
                text = "Trending Liquidity Pools",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        items(4) { index ->
            val pairs = listOf("ETH / USDC (0.05%)", "WBTC / ETH (0.3%)", "UNI / ETH (1.0%)", "ARB / ETH (0.05%)")
            val tvls = listOf("$284M", "$192M", "$88M", "$64M")
            val aprs = listOf("18.4% APR", "12.1% APR", "24.6% APR", "15.8% APR")

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = Web3Green,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(pairs[index], fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("TVL: ${tvls[index]}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Text(aprs[index], fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Web3Green)
            }
        }

        item {
            Spacer(modifier = Modifier.height(84.dp)) // Clearance for floating bottom glass toolbar
        }
    }
}

@Composable
private fun MetricItem(label: String, value: String) {
    Column {
        Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ElectricBlue)
    }
}

@Composable
private fun RenderLoadingStateView() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(32.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = ElectricBlue, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("BeeBrowser Loading...", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Establishing secure connection to web server", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun RenderOfflineStateView(onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SignalWifiOff,
                        contentDescription = "Offline",
                        tint = SoftCyan,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("No Internet Connection", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Check your mobile data or Wi-Fi settings and try again.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(ElectricBlue)
                        .clickable { onRetry() }
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Text("Retry Connection", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun RenderErrorStateView(
    url: String,
    onReload: () -> Unit,
    onGoHome: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = "Error",
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(48.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text("This site can't be reached", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "ERR_NAME_NOT_RESOLVED: Server DNS address could not be found for $url",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElectricBlue)
                            .clickable { onReload() }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text("Reload", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .clickable { onGoHome() }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text("Return Home", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun RenderEmptyPageStateView(
    searchEngineName: String,
    onSearch: (String) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Text("🐝", fontSize = 48.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Text("BeeBrowser New Tab", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Type address or search with $searchEngineName above", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(modifier = Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { onSearch("https://github.com/trending") }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text("GitHub Trending", fontSize = 12.sp)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { onSearch("https://app.uniswap.org") }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text("Uniswap V3", fontSize = 12.sp)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { onSearch("https://news.ycombinator.com") }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text("Hacker News", fontSize = 12.sp)
                }
            }
        }
    }
}
