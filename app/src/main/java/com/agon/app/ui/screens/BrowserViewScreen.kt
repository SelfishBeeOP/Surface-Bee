// package com.agon.app.ui.screens
package com.agon.app.ui.screens

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SignalWifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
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

    val reloadTrigger by viewModel.reloadTrigger.collectAsState()
    val backTrigger by viewModel.backTrigger.collectAsState()
    val forwardTrigger by viewModel.forwardTrigger.collectAsState()

    val isPrivacyShieldActive by viewModel.isPrivacyShieldActive.collectAsState()
    val isBookmarked by viewModel.isBookmarked.collectAsState()
    val tabs by viewModel.tabs.collectAsState()
    val tabCount by viewModel.tabCount.collectAsState()
    val toolbarConfig by viewModel.toolbarConfig.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    var isToolbarVisible by remember { mutableStateOf(true) }
    var showTabSwitcherSheet by remember { mutableStateOf(false) }
    var showMenuSheet by remember { mutableStateOf(false) }
    var showCustomizerSheet by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }
    var showPageInfoDialog by remember { mutableStateOf(false) }
    var showWalletDialog by remember { mutableStateOf(false) }
    var showExtensionsDialog by remember { mutableStateOf(false) }

    val statusBarTop: Dp = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom: Dp = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val toolbarHeightApprox: Dp = (toolbarConfig.toolbarSize.barPaddingVertical * 2 + 24).dp
    val topBarHeightApprox: Dp = 56.dp

    val topGlassInset: Dp = statusBarTop + topBarHeightApprox +
        if (toolbarConfig.position == ToolbarPosition.TOP && isToolbarVisible) toolbarHeightApprox else 0.dp

    val bottomGlassInset: Dp = navBarBottom +
        if (toolbarConfig.position == ToolbarPosition.BOTTOM && isToolbarVisible) toolbarHeightApprox else 0.dp

    val stateViewPadding = PaddingValues(
        top = topGlassInset + 8.dp,
        bottom = bottomGlassInset + 12.dp
    )

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = bottomGlassInset)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = innerPadding.calculateLeftPadding(LayoutDirection.Ltr),
                    end = innerPadding.calculateRightPadding(LayoutDirection.Ltr)
                )
        ) {
            // মূল ব্রাউজার কন্টেন্ট (আগের মতোই পূর্ণ স্ক্রিনে থাকবে)
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                when (webPageState) {
                    WebPageState.NORMAL,
                    WebPageState.LOADING -> {
                        RealWebViewContent(
                            url = activeUrl,
                            isDesktopSite = isDesktopSite,
                            reloadTrigger = reloadTrigger,
                            backTrigger = backTrigger,
                            forwardTrigger = forwardTrigger,
                            onPageStarted = {
                                viewModel.onWebPageStarted()
                            },
                            onProgressChanged = { progress ->
                                viewModel.onWebProgressChanged(progress)
                            },
                            onPageFinished = { pageUrl, title ->
                                viewModel.onWebPageFinished(
                                    pageUrl,
                                    title
                                )
                            },
                            onPageError = {
                                viewModel.onWebPageError()
                            }
                        )
                    }

                    WebPageState.OFFLINE -> {
                        RenderOfflineStateView(
                            contentPadding = stateViewPadding,
                            onRetry = {
                                viewModel.reloadPage()
                            }
                        )
                    }

                    WebPageState.ERROR -> {
                        RenderErrorStateView(
                            url = activeUrl,
                            contentPadding = stateViewPadding,
                            onReload = {
                                viewModel.reloadPage()
                            },
                            onGoHome = onGoHome
                        )
                    }

                    WebPageState.EMPTY -> {
                        RenderEmptyPageStateView(
                            searchEngineName = searchEngine.name,
                            contentPadding = stateViewPadding,
                            onSearch = {
                                viewModel.submitSearch(it)
                            }
                        )
                    }
                }
            }

            // ১. আলাদা TOPBAR গ্লাস ব্লার ক্যাপসুল (স্ট্যাটাস বারের নিচে নিরাপদভাবে)
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassCapsuleBlur(
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LiquidGlassTopBar(
                        url = activeUrl,
                        searchEngine = searchEngine,
                        isLoading = isLoading,
                        progress = pageProgress,
                        isBookmarked = isBookmarked,
                        onQuerySubmit = {
                            viewModel.submitSearch(it)
                        },
                        onEngineSelected = {
                            viewModel.setSearchEngine(it)
                        },
                        onReload = {
                            viewModel.reloadPage()
                        },
                        onBookmarkToggle = {
                            viewModel.toggleBookmarkActivePage()
                        }
                    )
                }

                // টপ টুলবার (যদি পজিশন TOP হয়, তবে আলাদা গ্লাস ক্যাপসুলে)
                if (toolbarConfig.position == ToolbarPosition.TOP) {
                    AnimatedVisibility(
                        visible = isToolbarVisible,
                        enter = slideInVertically(initialOffsetY = { -it }),
                        exit = slideOutVertically(targetOffsetY = { -it })
                    ) {
                        GlassCapsuleBlur(
                            shape = RoundedCornerShape(26.dp),
                            modifier = Modifier.fillMaxWidth()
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

            // ২. আলাদা BOTTOM TOOLBAR গ্লাস ব্লার ক্যাপসুল
            if (toolbarConfig.position == ToolbarPosition.BOTTOM) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(bottom = navBarBottom)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    AnimatedVisibility(
                        visible = isToolbarVisible,
                        enter = slideInVertically(initialOffsetY = { it }),
                        exit = slideOutVertically(targetOffsetY = { it })
                    ) {
                        GlassCapsuleBlur(
                            shape = RoundedCornerShape(28.dp),
                            modifier = Modifier.fillMaxWidth()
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
        }
    }

    if (showCustomizerSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showCustomizerSheet = false
            },
            sheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = true
            )
        ) {
            ToolbarCustomizationSheet(
                config = toolbarConfig,
                onPositionChange = {
                    viewModel.setToolbarPosition(it)
                },
                onOpacityChange = {
                    viewModel.setToolbarOpacity(it)
                },
                onBlurChange = {
                    viewModel.setToolbarBlur(it)
                },
                onTintChange = {
                    viewModel.setToolbarTint(it)
                },
                onCornerRadiusChange = {
                    viewModel.setToolbarCornerRadius(it)
                },
                onSizeChange = {
                    viewModel.setToolbarSize(it)
                },
                onIconSpacingChange = {
                    viewModel.setToolbarIconSpacing(it)
                },
                onMoveActionLeft = {
                    viewModel.moveActionLeft(it)
                },
                onMoveActionRight = {
                    viewModel.moveActionRight(it)
                },
                onAddAction = {
                    viewModel.addActionToToolbar(it)
                },
                onRemoveAction = {
                    viewModel.removeActionFromToolbar(it)
                },
                onResetDefaults = {
                    viewModel.resetToolbarToDefaults()
                }
            )
        }
    }

    if (showTabSwitcherSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showTabSwitcherSheet = false
            },
            sheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = true
            )
        ) {
            TabSwitcherSheet(
                tabs = tabs,
                onSelectTab = { id ->
                    viewModel.openTab(id)
                    showTabSwitcherSheet = false
                },
                onCloseTab = { id ->
                    viewModel.closeTab(id)
                },
                onNewTab = {
                    viewModel.addNewTab()
                    showTabSwitcherSheet = false
                }
            )
        }
    }

    if (showMenuSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showMenuSheet = false
            },
            sheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = true
            )
        ) {
            PageMenuGlassSheet(
                isDesktopSite = isDesktopSite,
                isPrivacyShieldActive = isPrivacyShieldActive,
                currentState = webPageState,
                onToggleDesktopSite = {
                    viewModel.toggleDesktopSite()
                },
                onTogglePrivacyShield = {
                    viewModel.togglePrivacyShield()
                },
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
                    viewModel.submitSearch(
                        "Translating page to English..."
                    )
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

    if (showShareDialog) {
        AlertDialog(
            onDismissRequest = {
                showShareDialog = false
            },
            title = {
                Text("Share Page Link")
            },
            text = {
                Column {
                    Text(
                        text = activeTitle,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = activeUrl,
                        fontSize = 12.sp,
                        color = ElectricBlue
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        "Share to X, Telegram, WhatsApp, or Copy Link to Clipboard.",
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showShareDialog = false
                    }
                ) {
                    Text("Copy Link", color = ElectricBlue)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showShareDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showWalletDialog) {
        AlertDialog(
            onDismissRequest = {
                showWalletDialog = false
            },
            title = {
                Text("BeeBrowser Web3 Wallet")
            },
            text = {
                Column {
                    Text(
                        "Address: 0x71C...3B92",
                        fontWeight = FontWeight.Bold,
                        color = ElectricBlue
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        "Connected to Ethereum Mainnet (Chain ID 1)",
                        fontSize = 12.sp
                    )

                    Text(
                        "Provider status: Active injection",
                        fontSize = 12.sp,
                        color = Web3Green
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showWalletDialog = false
                    }
                ) {
                    Text("Close", color = ElectricBlue)
                }
            }
        )
    }

    if (showExtensionsDialog) {
        AlertDialog(
            onDismissRequest = {
                showExtensionsDialog = false
            },
            title = {
                Text("BeeBrowser Extensions")
            },
            text = {
                Column {
                    Text(
                        "• BeeShield AdBlocker (v2.4 - Enabled)",
                        fontSize = 13.sp
                    )
                    Text(
                        "• Web3 Provider Injection (v1.8 - Enabled)",
                        fontSize = 13.sp
                    )
                    Text(
                        "• IPFS Resolver (v0.9 - Active)",
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExtensionsDialog = false
                    }
                ) {
                    Text("Done", color = ElectricBlue)
                }
            }
        )
    }

    if (showPageInfoDialog) {
        AlertDialog(
            onDismissRequest = {
                showPageInfoDialog = false
            },
            title = {
                Text("Page Security Info")
            },
            text = {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = null,
                            tint = SecureLockGreen
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            "Connection is Secure",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        "Issuer: BeeShield Global Authority",
                        fontSize = 12.sp
                    )
                    Text(
                        "Protocol: TLS 1.3, AES_256_GCM",
                        fontSize = 12.sp
                    )
                    Text(
                        "Cookies: 3 First-Party, 0 Third-Party",
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        "BeeShield has blocked 14 trackers on this site.",
                        fontSize = 11.sp,
                        color = SoftCyan
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPageInfoDialog = false
                    }
                ) {
                    Text("Close", color = ElectricBlue)
                }
            }
        )
    }
}

/**
 * রেফারেন্স ছবির মতো স্বতন্ত্র ফ্রস্টেড গ্লাস ক্যাপসুল র‍্যাপার (TopBar ও Toolbar-এ আলাদাভাবে ব্যবহৃত)
 */
@Composable
private fun GlassCapsuleBlur(
    shape: Shape,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val glassGradient = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.24f),
            Color.White.copy(alpha = 0.12f)
        )
    )

    Box(
        modifier = modifier
            .shadow(elevation = 10.dp, shape = shape, clip = false)
            .clip(shape)
            .background(Color(0xFF141B1F).copy(alpha = 0.62f))
            .background(glassGradient)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.42f),
                        Color.White.copy(alpha = 0.12f)
                    )
                ),
                shape = shape
            )
            .graphicsLayer {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    renderEffect = RenderEffect
                        .createBlurEffect(18f, 18f, Shader.TileMode.CLAMP)
                        .asComposeRenderEffect()
                }
            }
    ) {
        content()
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
        ToolbarActionEnum.BACK ->
            viewModel.goBack()

        ToolbarActionEnum.FORWARD ->
            viewModel.goForward()

        ToolbarActionEnum.RELOAD ->
            viewModel.reloadPage()

        ToolbarActionEnum.HOME ->
            onGoHome()

        ToolbarActionEnum.NEW_TAB ->
            viewModel.addNewTab()

        ToolbarActionEnum.TABS ->
            onOpenTabs()

        ToolbarActionEnum.BOOKMARK ->
            viewModel.toggleBookmarkActivePage()

        ToolbarActionEnum.DOWNLOADS ->
            viewModel.showToast("Opening Downloads Manager...")

        ToolbarActionEnum.SHARE ->
            onOpenShare()

        ToolbarActionEnum.EXTENSIONS ->
            onOpenExtensions()

        ToolbarActionEnum.WALLET ->
            onOpenWallet()

        ToolbarActionEnum.SETTINGS ->
            onOpenSettings()

        ToolbarActionEnum.MENU ->
            onOpenMenu()
    }
}

@Composable
private fun RenderOfflineStateView(
    contentPadding: PaddingValues,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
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

                Text(
                    "No Internet Connection",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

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
                        .clickable {
                            onRetry()
                        }
                        .padding(
                            horizontal = 24.dp,
                            vertical = 12.dp
                        )
                ) {
                    Text(
                        "Retry Connection",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun RenderErrorStateView(
    url: String,
    contentPadding: PaddingValues,
    onReload: () -> Unit,
    onGoHome: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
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

                Text(
                    "This site can't be reached",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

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
                            .clickable {
                                onReload()
                            }
                            .padding(
                                horizontal = 16.dp,
                                vertical = 10.dp
                            )
                    ) {
                        Text(
                            "Reload",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .clickable {
                                onGoHome()
                            }
                            .padding(
                                horizontal = 16.dp,
                                vertical = 10.dp
                            )
                    ) {
                        Text(
                            "Return Home",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RenderEmptyPageStateView(
    searchEngineName: String,
    contentPadding: PaddingValues,
    onSearch: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Text("🐝", fontSize = 48.sp)

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                "BeeBrowser New Tab",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                "Type address or search with $searchEngineName above",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable {
                            onSearch("https://github.com/trending")
                        }
                        .padding(
                            horizontal = 12.dp,
                            vertical = 8.dp
                        )
                ) {
                    Text("GitHub Trending", fontSize = 12.sp)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable {
                            onSearch("https://app.uniswap.org")
                        }
                        .padding(
                            horizontal = 12.dp,
                            vertical = 8.dp
                        )
                ) {
                    Text("Uniswap V3", fontSize = 12.sp)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable {
                            onSearch("https://news.ycombinator.com")
                        }
                        .padding(
                            horizontal = 12.dp,
                            vertical = 8.dp
                        )
                ) {
                    Text("Hacker News", fontSize = 12.sp)
                }
            }
        }
    }
}
