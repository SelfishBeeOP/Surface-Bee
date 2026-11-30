package com.agon.app.data

import androidx.compose.ui.graphics.Color

enum class WebPageState {
    NORMAL, LOADING, OFFLINE, ERROR, EMPTY
}

enum class ToolbarPosition {
    TOP, BOTTOM
}

enum class ToolbarSize(val iconSize: Int, val barPaddingVertical: Int) {
    COMPACT(18, 6),
    NORMAL(22, 10),
    LARGE(26, 14)
}

enum class GlassTint(val displayName: String, val color: Color) {
    ELECTRIC_BLUE("Electric Blue", Color(0xFF4285FF)),
    SOFT_CYAN("Soft Cyan", Color(0xFF38C8E8)),
    SAPPHIRE("Midnight Sapphire", Color(0xFF1E3A8A)),
    EMERALD("Web3 Emerald", Color(0xFF10B981)),
    FROSTED_WHITE("Frosted Glass", Color(0xFFFFFFFF))
}

enum class ToolbarActionEnum(val displayName: String, val iconName: String) {
    BACK("Back", "ArrowBack"),
    FORWARD("Forward", "ArrowForward"),
    RELOAD("Reload", "Refresh"),
    HOME("Home", "Home"),
    NEW_TAB("New Tab", "Add"),
    TABS("Tabs", "Square"),
    BOOKMARK("Bookmark", "Star"),
    DOWNLOADS("Downloads", "Download"),
    SHARE("Share", "Share"),
    EXTENSIONS("Extensions", "Extension"),
    WALLET("Wallet", "AccountBalanceWallet"),
    SETTINGS("Toolbar Config", "Tune"),
    MENU("Menu", "MoreVert")
}

data class ToolbarGlassConfig(
    val position: ToolbarPosition = ToolbarPosition.BOTTOM,
    val opacity: Float = 0.85f,
    val blurIntensity: Float = 0.8f,
    val glassTint: GlassTint = GlassTint.ELECTRIC_BLUE,
    val cornerRadius: Int = 32,
    val toolbarSize: ToolbarSize = ToolbarSize.NORMAL,
    val iconSpacing: Int = 8,
    val activeActions: List<ToolbarActionEnum> = listOf(
        ToolbarActionEnum.BACK,
        ToolbarActionEnum.FORWARD,
        ToolbarActionEnum.HOME,
        ToolbarActionEnum.TABS,
        ToolbarActionEnum.SHARE,
        ToolbarActionEnum.SETTINGS,
        ToolbarActionEnum.MENU
    )
) {
    val hiddenActions: List<ToolbarActionEnum>
        get() = ToolbarActionEnum.values().filterNot { activeActions.contains(it) }
}

data class TabItem(
    val id: String,
    val title: String,
    val url: String,
    val faviconLetter: String,
    val previewColor: Color,
    val isActive: Boolean = false
)

data class SearchEngine(
    val id: String,
    val name: String,
    val icon: String,
    val searchUrl: String
)

data class SpeedDialItem(
    val id: String,
    val title: String,
    val url: String,
    val iconLetter: String,
    val badge: String? = null,
    val color: Color,
    val category: String = "Favorite"
)

data class DAppItem(
    val id: String,
    val title: String,
    val category: String,
    val url: String,
    val iconLetter: String,
    val usersCount: String,
    val chain: String,
    val description: String
)

data class BookmarkItem(
    val id: String,
    val title: String,
    val url: String,
    val time: String,
    val folder: String
)

data class RecentVisitedItem(
    val id: String,
    val title: String,
    val url: String,
    val timestamp: String,
    val faviconText: String
)

data class SectionVisibility(
    val speedDial: Boolean = true,
    val frequentSites: Boolean = true,
    val bookmarks: Boolean = true,
    val recentVisited: Boolean = true,
    val web3DApps: Boolean = true,
    val quickNews: Boolean = true
)

object MockData {
    val searchEngines = listOf(
        SearchEngine("google", "Google", "🔍", "https://www.google.com/search?q="),
        SearchEngine("duckduckgo", "DuckDuckGo", "🦆", "https://duckduckgo.com/?q="),
        SearchEngine("bing", "Bing", "🅱️", "https://www.bing.com/search?q="),
        SearchEngine("brave", "Brave Search", "🦁", "https://search.brave.com/search?q="),
        SearchEngine("ecosia", "Ecosia", "🌱", "https://www.ecosia.org/search?q=")
    )

    val defaultSpeedDials = listOf(
        SpeedDialItem("1", "YouTube", "https://youtube.com", "Y", "Video", Color(0xFFFF0000)),
        SpeedDialItem("2", "X / Twitter", "https://x.com", "X", "Social", Color(0xFF1DA1F2)),
        SpeedDialItem("3", "GitHub", "https://github.com", "G", "Code", Color(0xFF6E40C9)),
        SpeedDialItem("4", "Reddit", "https://reddit.com", "R", "Forum", Color(0xFFFF4500)),
        SpeedDialItem("5", "Uniswap", "https://app.uniswap.org", "U", "Web3", Color(0xFFFF007A)),
        SpeedDialItem("6", "OpenSea", "https://opensea.io", "O", "NFT", Color(0xFF2081E2)),
        SpeedDialItem("7", "CoinMarketCap", "https://coinmarketcap.com", "C", "Crypto", Color(0xFF3861FB)),
        SpeedDialItem("8", "Medium", "https://medium.com", "M", "Blog", Color(0xFF000000))
    )

    val frequentSites = listOf(
        SpeedDialItem("f1", "Google News", "https://news.google.com", "N", null, Color(0xFF4285F4)),
        SpeedDialItem("f2", "Wikipedia", "https://wikipedia.org", "W", null, Color(0xFF636466)),
        SpeedDialItem("f3", "Amazon", "https://amazon.com", "A", null, Color(0xFFFF9900)),
        SpeedDialItem("f4", "Gmail", "https://mail.google.com", "M", null, Color(0xFFEA4335)),
        SpeedDialItem("f5", "ChatGPT", "https://chatgpt.com", "C", null, Color(0xFF10A37F))
    )

    val dApps = listOf(
        DAppItem("d1", "Uniswap V3", "DeFi", "https://app.uniswap.org", "U", "240k daily", "Ethereum", "Trade crypto token pairs decentralized"),
        DAppItem("d2", "OpenSea NFT", "Marketplace", "https://opensea.io", "O", "95k daily", "Polygon", "Discover, collect, and trade digital items"),
        DAppItem("d3", "Aave Protocol", "Lending", "https://aave.com", "A", "42k daily", "Arbitrum", "Earn interest on deposits and borrow crypto"),
        DAppItem("d4", "Bee Wallet Hub", "Security", "dapp://bee.wallet", "B", "Official", "Multi-Chain", "Connect BeeBrowser native Web3 identity"),
        DAppItem("d5", "PancakeSwap", "DEX", "https://pancakeswap.finance", "P", "180k daily", "BNB Chain", "Swap, earn, and win on BNB Smart Chain")
    )

    val bookmarks = listOf(
        BookmarkItem("b1", "Jetpack Compose Documentation", "https://developer.android.com/compose", "2h ago", "Android Dev"),
        BookmarkItem("b2", "Material Design 3 Guidelines", "https://m3.material.io", "1d ago", "Design System"),
        BookmarkItem("b3", "Kotlin Coroutines Masterclass", "https://kotlinlang.org/docs/coroutines-overview.html", "3d ago", "Learning"),
        BookmarkItem("b4", "Web3 Security Audit Standards", "https://ethereum.org/en/developers/docs/security/", "5d ago", "Crypto")
    )

    val recents = listOf(
        RecentVisitedItem("r1", "Hacker News Frontpage", "https://news.ycombinator.com", "12 mins ago", "H"),
        RecentVisitedItem("r2", "Android Developers Blog", "https://android-developers.googleblog.com", "45 mins ago", "A"),
        RecentVisitedItem("r3", "CoinDesk Live Prices", "https://coindesk.com", "2 hrs ago", "C"),
        RecentVisitedItem("r4", "GitHub Repository Trending", "https://github.com/trending", "4 hrs ago", "G")
    )

    val initialTabs = listOf(
        TabItem("t1", "Uniswap V3 DEX", "https://app.uniswap.org", "U", Color(0xFFFF007A), isActive = true),
        TabItem("t2", "GitHub Trending", "https://github.com/trending", "G", Color(0xFF6E40C9), isActive = false),
        TabItem("t3", "CoinDesk Crypto News", "https://coindesk.com", "C", Color(0xFF3861FB), isActive = false)
    )
}
