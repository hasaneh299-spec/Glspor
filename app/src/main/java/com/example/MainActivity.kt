package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppRoute
import com.example.data.BottomTab
import com.example.data.MatchStatus
import com.example.data.SportsRepository
import com.example.data.appStrings
import com.example.notifications.NotificationHelper
import com.example.ui.components.GlobalSearchSheet
import com.example.ads.AdMobConfig
import com.example.data.PlaceholderAiRepository
import com.example.ui.components.AdMobBanner
import com.example.ui.components.MiniLiveScoreBar
import com.example.ui.components.NotificationToastBanner
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.LeagueDetailScreen
import com.example.ui.screens.MatchDetailScreen
import com.example.ui.screens.MatchesScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.NewsDetailScreen
import com.example.ui.screens.NewsScreen
import com.example.ui.screens.NotificationsCenterScreen
import com.example.ui.screens.PlayerDetailScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StandingsScreen
import com.example.ui.screens.TeamDetailScreen
import com.example.ui.screens.TransfersScreen
import com.example.ui.theme.BalaShootTheme
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        com.example.data.PlayerPhotoResolver.init(this)
        AdMobConfig.initialize(this)
        NotificationHelper.createChannels(this)
        handleNotificationIntent(intent)

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val strings = appStrings(settings.language)

            BalaShootTheme(
                darkTheme = settings.darkMode,
                isRtl = settings.language.isRtl,
                fontScale = settings.fontScale
            ) {
                if (uiState.showSplash) {
                    SplashScreen(appName = strings.appName)
                } else {
                    BalaShootAppShell(
                        viewModel = viewModel
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val matchId = intent?.getStringExtra(NotificationHelper.EXTRA_MATCH_ID)
        if (!matchId.isNullOrBlank()) {
            viewModel.openMatchFromNotification(matchId)
        }
    }
}

private data class NavTabMeta(
    val tab: BottomTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
private fun BalaShootAppShell(viewModel: MainViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = appStrings(settings.language)
    val route = uiState.backStack.lastOrNull() ?: AppRoute.MainTabs
    val showChrome = route is AppRoute.MainTabs

    val navItems = listOf(
        NavTabMeta(BottomTab.MATCHES, strings.tabMatches, Icons.Rounded.SportsSoccer, Icons.Outlined.SportsSoccer),
        NavTabMeta(BottomTab.NEWS, strings.tabNews, Icons.Rounded.Newspaper, Icons.Outlined.Newspaper),
        NavTabMeta(BottomTab.STANDINGS, strings.tabStandings, Icons.Rounded.BarChart, Icons.Outlined.BarChart),
        NavTabMeta(BottomTab.MORE, strings.tabMore, Icons.Rounded.MoreHoriz, Icons.Outlined.MoreHoriz)
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isExpanded = maxWidth >= 600.dp

        val activeLiveTickerMatch = uiState.matches.firstOrNull {
            it.status == MatchStatus.LIVE || it.status == MatchStatus.HALFTIME
        }
        val showMiniTicker = showChrome && uiState.selectedTab != BottomTab.MATCHES && activeLiveTickerMatch != null

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                Column {
                    if (showMiniTicker && activeLiveTickerMatch != null) {
                        MiniLiveScoreBar(
                            match = activeLiveTickerMatch,
                            language = settings.language,
                            strings = strings,
                            onTap = { viewModel.navigate(AppRoute.MatchDetail(activeLiveTickerMatch.id)) }
                        )
                    }
                    if (showChrome) {
                        AdMobBanner(
                            modifier = if (isExpanded) Modifier.navigationBarsPadding() else Modifier
                        )
                    }
                    if (showChrome && !isExpanded) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            navItems.forEach { item ->
                                val selected = uiState.selectedTab == item.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            fontSize = 10.5.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${item.tab.routeId}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && isExpanded) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navItems.forEach { item ->
                            val selected = uiState.selectedTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1, fontSize = 11.sp) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    AnimatedContent(
                        targetState = route,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "route_transition"
                    ) { current ->
                        when (current) {
                            is AppRoute.MainTabs -> {
                                when (uiState.selectedTab) {
                                    BottomTab.MATCHES -> MatchesScreen(
                                        uiState = uiState,
                                        settings = settings,
                                        strings = strings,
                                        onSelectDay = viewModel::selectDayOffset,
                                        onSelectFilter = viewModel::selectMatchFilter,
                                        onSelectLeagueFilter = viewModel::selectLeagueFilter,
                                        onSearchChange = viewModel::updateMatchSearch,
                                        onMatchClick = { viewModel.navigate(AppRoute.MatchDetail(it)) },
                                        onLeagueClick = { viewModel.navigate(AppRoute.LeagueDetail(it)) },
                                        onToggleMatchAlert = viewModel::toggleMatchAlert,
                                        onOpenNotifications = { viewModel.navigate(AppRoute.NotificationsCenter) },
                                        onOpenGlobalSearch = { viewModel.setGlobalSearchVisible(true) },
                                        onOpenAiAssistant = { viewModel.navigate(AppRoute.AiAssistant) },
                                        onRefresh = { viewModel.refreshMatches(uiState.selectedDayOffset) },
                                        formatTime = { h, m -> viewModel.formatMatchTime(h, m, settings.use24HourTime, settings.language) }
                                    )
                                    BottomTab.NEWS -> NewsScreen(
                                        selectedCategory = uiState.newsCategory,
                                        newsArticles = uiState.newsArticles,
                                        selectedNewsLanguage = uiState.selectedNewsLanguage,
                                        translatedPreview = uiState.translatedPreview,
                                        isLoading = uiState.isLoadingNews,
                                        isLiveNewsLoaded = uiState.isLiveNewsLoaded,
                                        newsError = uiState.newsError,
                                        settings = settings,
                                        strings = strings,
                                        onSelectCategory = viewModel::selectNewsCategory,
                                        onSelectNewsLanguage = viewModel::selectNewsLanguage,
                                        onTranslateArticle = viewModel::requestArticleTranslation,
                                        onClearTranslation = viewModel::clearTranslatedPreview,
                                        searchQuery = uiState.newsSearchQuery,
                                        onSearchChange = viewModel::updateNewsSearch,
                                        onToggleBookmark = viewModel::toggleBookmarkArticle,
                                        onTeamClick = { viewModel.navigate(AppRoute.TeamDetail(it)) },
                                        onOpenFavorites = { viewModel.navigate(AppRoute.FavoritesManager) },
                                        onSendNewsAlert = { viewModel.sendInstantAlert(com.example.data.NotificationType.BREAKING_NEWS) },
                                        onRefresh = { viewModel.refreshNews(forceRefresh = true) },
                                        onArticleClick = {
                                            viewModel.clearTranslatedPreview()
                                            viewModel.navigate(AppRoute.NewsDetail(it.id))
                                        }
                                    )
                                    BottomTab.STANDINGS -> StandingsScreen(
                                        searchQuery = uiState.standingsSearchQuery,
                                        liveStandings = uiState.liveStandings,
                                        isLoadingStandings = uiState.isLoadingStandings,
                                        settings = settings,
                                        strings = strings,
                                        onSearchChange = viewModel::updateStandingsSearch,
                                        onToggleLeagueFav = viewModel::toggleFavoriteLeague,
                                        onLeagueClick = { viewModel.navigate(AppRoute.LeagueDetail(it)) },
                                        onRefreshStandings = viewModel::refreshTopStandings
                                    )
                                    BottomTab.MORE -> MoreScreen(
                                        settings = settings,
                                        strings = strings,
                                        onOpenTransfers = { viewModel.navigate(AppRoute.TransfersMarket) },
                                        onOpenFavorites = { viewModel.navigate(AppRoute.FavoritesManager) },
                                        onOpenNotifications = { viewModel.navigate(AppRoute.NotificationsCenter) },
                                        onLanguageChange = viewModel::setLanguage,
                                        onDarkModeChange = viewModel::setDarkMode,
                                        onViewCommentsChange = viewModel::setViewComments,
                                        onUse24HourChange = viewModel::setUse24Hour,
                                        onSortModeChange = viewModel::setSortMode,
                                        onFontScaleChange = viewModel::setFontScale,
                                        onDisplayNameChange = viewModel::setDisplayName,
                                        onAutoLiveRefreshChange = viewModel::setAutoLiveRefresh,
                                        loadedMatchesCount = uiState.matches.size,
                                        matches = uiState.matches,
                                        onMatchClick = { viewModel.navigate(AppRoute.MatchDetail(it)) },
                                        onOpenSavedNews = viewModel::openSavedNews
                                    )
                                }
                            }
                            is AppRoute.MatchDetail -> {
                                val match = uiState.matches.find { it.id == current.matchId } ?: SportsRepository.matchById(current.matchId)
                                MatchDetailScreen(
                                    match = match,
                                    comments = uiState.comments,
                                    liveStandings = uiState.liveStandings[match.leagueId],
                                    liveLeaders = uiState.liveLeaders[match.leagueId],
                                    matchSummary = uiState.matchSummaries[match.id],
                                    isLoadingSummary = uiState.isLoadingSummary,
                                    settings = settings,
                                    strings = strings,
                                    formatTime = { h, m -> viewModel.formatMatchTime(h, m, settings.use24HourTime, settings.language) },
                                    onBack = { viewModel.navigateBack() },
                                    onToggleAlert = viewModel::toggleMatchAlert,
                                    onTeamClick = { viewModel.navigate(AppRoute.TeamDetail(it)) },
                                    onPlayerClick = { viewModel.navigate(AppRoute.PlayerDetail(it)) },
                                    onLeagueClick = { viewModel.navigate(AppRoute.LeagueDetail(it)) },
                                    onAddComment = { text -> viewModel.addComment(match.id, text) },
                                    onVoteMatch = { pick -> viewModel.voteOnMatch(match.id, pick) },
                                    onSavePrediction = { h, a -> viewModel.savePrediction(match.id, h, a) },
                                    onLoadStandings = { viewModel.loadStandingsForLeague(match.leagueId) },
                                    onLoadSummary = { viewModel.loadMatchSummary(match) },
                                    onForceRefreshSummary = { viewModel.loadMatchSummary(match, forceRefresh = true) }
                                )
                            }
                            is AppRoute.TeamDetail -> {
                                val team = SportsRepository.teamById(current.teamId)
                                TeamDetailScreen(
                                    team = team,
                                    allMatches = uiState.matches,
                                    liveStandings = uiState.liveStandings[team.leagueId],
                                    teamLiveData = uiState.teamLiveData[team.id],
                                    isLoadingTeam = uiState.isLoadingTeam,
                                    newsArticles = uiState.newsArticles,
                                    settings = settings,
                                    strings = strings,
                                    formatTime = { h, m -> viewModel.formatMatchTime(h, m, settings.use24HourTime, settings.language) },
                                    onBack = { viewModel.navigateBack() },
                                    onToggleFav = viewModel::toggleFavoriteTeam,
                                    onMatchClick = { viewModel.navigate(AppRoute.MatchDetail(it)) },
                                    onPlayerClick = { viewModel.navigate(AppRoute.PlayerDetail(it)) },
                                    onToggleMatchAlert = viewModel::toggleMatchAlert,
                                    onTeamClick = { viewModel.navigate(AppRoute.TeamDetail(it)) },
                                    onLoadTeamLiveData = { viewModel.loadTeamLiveData(team) },
                                    onLoadStandings = { viewModel.loadStandingsForLeague(team.leagueId) },
                                    onArticleClick = {
                                        viewModel.clearTranslatedPreview()
                                        viewModel.navigate(AppRoute.NewsDetail(it.id))
                                    }
                                )
                            }
                            is AppRoute.PlayerDetail -> {
                                val player = SportsRepository.playerById(current.playerId)
                                val matchedLeader = uiState.liveLeaders.values
                                    .flatMap { it.scorers + it.assists }
                                    .firstOrNull { it.playerId == player.id || it.nameEn.equals(player.nameEn, ignoreCase = true) }
                                val matchedRoster = uiState.teamLiveData[player.teamId]?.roster
                                    ?.firstOrNull { it.name.contains(player.nameEn.substringAfterLast(' '), ignoreCase = true) }
                                val matchedHeadshot = matchedLeader?.headshotUrl ?: matchedRoster?.headshotUrl
                                val matchedEspnId = matchedLeader?.espnAthleteId ?: matchedRoster?.id
                                PlayerDetailScreen(
                                    player = player,
                                    headshotUrl = matchedHeadshot,
                                    espnAthleteId = matchedEspnId,
                                    settings = settings,
                                    strings = strings,
                                    onBack = { viewModel.navigateBack() },
                                    onTogglePlayerAlert = viewModel::togglePlayerAlert
                                )
                            }
                            is AppRoute.LeagueDetail -> {
                                val league = SportsRepository.leagueById(current.leagueId)
                                LeagueDetailScreen(
                                    league = league,
                                    allMatches = uiState.matches,
                                    liveStandings = uiState.liveStandings[league.id],
                                    liveLeaders = uiState.liveLeaders[league.id],
                                    isLoadingStandings = uiState.isLoadingStandings,
                                    settings = settings,
                                    strings = strings,
                                    formatTime = { h, m -> viewModel.formatMatchTime(h, m, settings.use24HourTime, settings.language) },
                                    onBack = { viewModel.navigateBack() },
                                    onToggleLeagueFav = viewModel::toggleFavoriteLeague,
                                    onMatchClick = { viewModel.navigate(AppRoute.MatchDetail(it)) },
                                    onTeamClick = { viewModel.navigate(AppRoute.TeamDetail(it)) },
                                    onPlayerClick = { viewModel.navigate(AppRoute.PlayerDetail(it)) },
                                    onToggleMatchAlert = viewModel::toggleMatchAlert,
                                    onLoadStandings = { viewModel.loadStandingsForLeague(league.id) },
                                    onRefreshStandings = { viewModel.loadStandingsForLeague(league.id, forceRefresh = true) }
                                )
                            }
                            is AppRoute.FavoritesManager -> {
                                FavoritesScreen(
                                    settings = settings,
                                    strings = strings,
                                    onBack = { viewModel.navigateBack() },
                                    onToggleTeamFav = viewModel::toggleFavoriteTeam,
                                    onTeamClick = { viewModel.navigate(AppRoute.TeamDetail(it)) }
                                )
                            }
                            is AppRoute.TransfersMarket -> {
                                TransfersScreen(
                                    settings = settings,
                                    strings = strings,
                                    newsArticles = uiState.newsArticles,
                                    onBack = { viewModel.navigateBack() },
                                    onTeamClick = { viewModel.navigate(AppRoute.TeamDetail(it)) },
                                    onArticleClick = {
                                        viewModel.clearTranslatedPreview()
                                        viewModel.navigate(AppRoute.NewsDetail(it.id))
                                    }
                                )
                            }
                            is AppRoute.NotificationsCenter -> {
                                NotificationsCenterScreen(
                                    settings = settings,
                                    strings = strings,
                                    permissionRefreshKey = uiState.lastNotificationPermissionRefresh,
                                    onBack = { viewModel.navigateBack() },
                                    onToggleAlert = viewModel::setAlertToggle,
                                    onSendTestAlert = { type -> viewModel.sendInstantAlert(type) },
                                    onMarkAllRead = viewModel::markAllAlertsRead,
                                    onClearAll = viewModel::clearAlertsInbox,
                                    onOpenMatch = { viewModel.navigate(AppRoute.MatchDetail(it)) },
                                    onPermissionUpdated = viewModel::refreshNotificationPermissionState
                                )
                            }
                            is AppRoute.NewsDetail -> {
                                val article = uiState.newsArticles.firstOrNull { it.id == current.articleId }
                                if (article != null) {
                                    NewsDetailScreen(
                                        article = article,
                                        selectedNewsLanguage = uiState.selectedNewsLanguage,
                                        translatedPreview = uiState.translatedPreview,
                                        settings = settings,
                                        strings = strings,
                                        onBack = {
                                            viewModel.clearTranslatedPreview()
                                            viewModel.navigateBack()
                                        },
                                        onToggleBookmark = viewModel::toggleBookmarkArticle,
                                        onTranslateArticle = viewModel::requestArticleTranslation,
                                        onSendNewsAlert = { viewModel.sendInstantAlert(com.example.data.NotificationType.BREAKING_NEWS) }
                                    )
                                } else {
                                    androidx.compose.runtime.LaunchedEffect(current.articleId) {
                                        viewModel.navigateBack()
                                    }
                                }
                            }
                            is AppRoute.AiAssistant -> {
                                val aiRepo = androidx.compose.runtime.remember { PlaceholderAiRepository() }
                                AiAssistantScreen(
                                    aiRepository = aiRepo,
                                    matches = uiState.matches,
                                    settings = settings,
                                    onBack = { viewModel.navigateBack() }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Floating Live Heads-Up In-App Notification Banner
        NotificationToastBanner(
            banner = uiState.activeBanner,
            onTap = { banner ->
                viewModel.dismissBanner()
                if (banner.matchId != null) {
                    viewModel.navigate(AppRoute.MatchDetail(banner.matchId))
                } else {
                    viewModel.navigate(AppRoute.NotificationsCenter)
                }
            },
            onDismiss = viewModel::dismissBanner,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
        )

        if (uiState.showGlobalSearch) {
            GlobalSearchSheet(
                matches = uiState.matches,
                news = uiState.newsArticles,
                language = settings.language,
                strings = strings,
                onDismiss = { viewModel.setGlobalSearchVisible(false) },
                onMatchClick = { viewModel.navigate(AppRoute.MatchDetail(it)) },
                onTeamClick = { viewModel.navigate(AppRoute.TeamDetail(it)) },
                onLeagueClick = { viewModel.navigate(AppRoute.LeagueDetail(it)) },
                onArticleClick = {
                    viewModel.clearTranslatedPreview()
                    viewModel.navigate(AppRoute.NewsDetail(it.id))
                }
            )
        }
    }
}

