package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AlertNotification
import com.example.data.AppLanguage
import com.example.data.AppRoute
import com.example.data.BottomTab
import com.example.data.FanComment
import com.example.data.LeagueLeadersData
import com.example.data.LiveSports365Api
import com.example.data.LiveSportsApi
import com.example.data.LocalCacheStore
import com.example.data.Match
import com.example.data.MatchFilterMode
import com.example.data.MatchStatus
import com.example.data.MatchSummaryData
import com.example.data.NewsArticle
import com.example.data.NewsLanguage
import com.example.data.NewsTranslationRepository
import com.example.data.NotificationType
import com.example.data.PlaceholderNewsTranslationRepository
import com.example.data.PreferencesStore
import com.example.data.SortMatchesMode
import com.example.data.SportsRepository
import com.example.data.StandingRow
import com.example.data.Team
import com.example.data.TeamLiveData
import com.example.data.TranslationResult
import com.example.data.UserSettings
import com.example.notifications.NotificationHelper
import com.example.widget.GlLiveAppWidgetProvider
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class InAppBanner(
    val id: String,
    val type: NotificationType,
    val title: String,
    val body: String,
    val matchId: String? = null
)

data class MainUiState(
    val showSplash: Boolean = true,
    val selectedTab: BottomTab = BottomTab.MATCHES,
    val backStack: List<AppRoute> = listOf(AppRoute.MainTabs),
    val selectedDayOffset: Int = 0,
    val matchFilter: MatchFilterMode = MatchFilterMode.ALL,
    val matchSearchQuery: String = "",
    val selectedLeagueFilterId: String? = null,
    val standingsSearchQuery: String = "",
    val newsCategory: String = "all",
    val newsSearchQuery: String = "",
    val selectedNewsLanguage: NewsLanguage = NewsLanguage.AR,
    val newsByLanguage: Map<String, List<NewsArticle>> = emptyMap(),
    val translatedPreview: TranslationResult? = null,
    val liveClockSeconds: Int = 0,
    val matches: List<Match> = emptyList(),
    val matchesError: String? = null,
    val newsArticles: List<NewsArticle> = emptyList(),
    val newsError: String? = null,
    val liveStandings: Map<String, List<StandingRow>> = emptyMap(),
    val liveLeaders: Map<String, LeagueLeadersData> = emptyMap(),
    val matchSummaries: Map<String, MatchSummaryData> = emptyMap(),
    val teamLiveData: Map<String, TeamLiveData> = emptyMap(),
    val isLoadingMatches: Boolean = false,
    val isLoadingNews: Boolean = false,
    val isLoadingStandings: Boolean = false,
    val isLoadingSummary: Boolean = false,
    val isLoadingTeam: Boolean = false,
    val showGlobalSearch: Boolean = false,
    val isLiveDataLoaded: Boolean = false,
    val isLiveNewsLoaded: Boolean = false,
    val lastUpdatedLabel: String? = null,
    val loadedDayOffsets: Set<Int> = emptySet(),
    val comments: List<FanComment> = SportsRepository.initialComments,
    val activeBanner: InAppBanner? = null,
    val lastNotificationPermissionRefresh: Int = 0
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val store = PreferencesStore(application)
    private val cacheStore = LocalCacheStore(application)
    private val translationRepository: NewsTranslationRepository = PlaceholderNewsTranslationRepository()

    val settings: StateFlow<UserSettings> = store.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSettings()
    )

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    val currentRoute: AppRoute
        get() = _uiState.value.backStack.lastOrNull() ?: AppRoute.MainTabs

    init {
        // Dismiss splash smoothly after 1.15s
        viewModelScope.launch {
            delay(1150)
            _uiState.update { it.copy(showSplash = false) }
        }

        // Hydrate cached offline snapshot immediately so real data appears instantly
        viewModelScope.launch {
            val cached = cacheStore.loadSnapshot()
            if (cached != null) {
                _uiState.update { state ->
                    val realCachedMatches = cached.matches.filter { it.isFromApi }
                    val mergedMatches = if (!state.isLiveDataLoaded && realCachedMatches.isNotEmpty()) {
                        realCachedMatches
                    } else state.matches
                    val realCachedNews = cached.news.filter { it.isFromApi }
                    val mergedNews = if (!state.isLiveNewsLoaded && realCachedNews.isNotEmpty()) {
                        realCachedNews
                    } else state.newsArticles
                    val cachedLang = cached.newsLanguageCode?.let { code ->
                        NewsLanguage.entries.find { it.code == code }
                    }
                    state.copy(
                        matches = mergedMatches,
                        liveStandings = cached.standings + state.liveStandings,
                        liveLeaders = cached.leaders + state.liveLeaders,
                        newsArticles = mergedNews,
                        newsByLanguage = if (cachedLang != null && realCachedNews.isNotEmpty()) {
                            mapOf(cachedLang.code to realCachedNews) + state.newsByLanguage
                        } else state.newsByLanguage,
                        lastUpdatedLabel = state.lastUpdatedLabel ?: cached.lastUpdatedLabel
                    )
                }
                pushWidgetUpdate()
            }
        }

        // Fetch real live matches & real news from public ESPN API
        refreshAllLiveData()

        // Live match countdown & minute ticker
        viewModelScope.launch {
            while (isActive) {
                delay(1000)
                _uiState.update { state ->
                    val nextTick = state.liveClockSeconds + 1
                    val updatedMatches = if (nextTick % 60 == 0) {
                        state.matches.map { m ->
                            if (m.status == MatchStatus.LIVE && m.liveMinute < 90) {
                                m.copy(liveMinute = m.liveMinute + 1)
                            } else m
                        }
                    } else state.matches
                    state.copy(
                        liveClockSeconds = nextTick,
                        matches = updatedMatches.map { m ->
                            if (m.status == MatchStatus.UPCOMING && m.countdownSeconds > 0) {
                                m.copy(countdownSeconds = m.countdownSeconds - 1)
                            } else m
                        }
                    )
                }
            }
        }
        // Smart auto-poll: every 60 seconds when live/halftime matches exist, or 5 minutes when idle
        viewModelScope.launch {
            var idleCycles = 0
            while (isActive) {
                delay(60_000L)
                if (!settings.value.autoLiveRefresh) continue
                val hasActiveMatches = _uiState.value.matches.any {
                    it.status == MatchStatus.LIVE || it.status == MatchStatus.HALFTIME ||
                        (it.dayOffset == 0 && it.status == MatchStatus.UPCOMING)
                }
                if (hasActiveMatches || idleCycles >= 4) {
                    idleCycles = 0
                    refreshMatches(dayOffset = 0, silent = true)
                } else {
                    idleCycles++
                }
            }
        }
    }

    fun refreshAllLiveData() {
        refreshMatches(0)
        refreshMatches(-1, silent = true)
        refreshMatches(1, silent = true)
        refreshNews()
    }

    fun refreshMatches(
        dayOffset: Int = _uiState.value.selectedDayOffset,
        silent: Boolean = false,
        forceRefresh: Boolean = !silent
    ) {
        viewModelScope.launch {
            if (!silent) {
                _uiState.update { it.copy(isLoadingMatches = true, matchesError = null) }
            }
            val previousById = _uiState.value.matches.associateBy { it.id }
            val result = runCatching {
                LiveSportsApi.fetchMatchesResultForDayOffset(dayOffset, forceRefresh = forceRefresh)
            }.getOrDefault(LiveSportsApi.ScoreboardResult(emptyList(), anyRequestSucceeded = false))
            val timeNow = SimpleDateFormat("HH:mm", Locale.US).format(Date())

            if (result.anyRequestSucceeded && result.matches.isNotEmpty() && _uiState.value.isLiveDataLoaded) {
                detectAndDispatchRealLiveAlerts(previousById, result.matches, timeNow)
            }

            _uiState.update { state ->
                if (result.anyRequestSucceeded) {
                    val others = state.matches.filter { it.isFromApi && it.dayOffset != dayOffset }
                    state.copy(
                        matches = others + result.matches,
                        matchesError = null,
                        isLoadingMatches = false,
                        isLiveDataLoaded = true,
                        loadedDayOffsets = state.loadedDayOffsets + dayOffset,
                        lastUpdatedLabel = timeNow
                    )
                } else {
                    val msg = if (settings.value.language == AppLanguage.AR) {
                        "تعذّر الاتصال بخادم النتائج المباشرة. تحقق من الإنترنت وأعد المحاولة."
                    } else {
                        "Couldn't reach the live scores server. Check your connection and retry."
                    }
                    state.copy(
                        isLoadingMatches = false,
                        matchesError = if (state.matches.none { it.dayOffset == dayOffset }) msg else null
                    )
                }
            }
            if (result.anyRequestSucceeded) {
                persistOfflineCache()
                pushWidgetUpdate()
            }
        }
    }

    private fun persistOfflineCache() {
        val state = _uiState.value
        viewModelScope.launch {
            cacheStore.saveSnapshot(
                matches = state.matches,
                standings = state.liveStandings,
                leaders = state.liveLeaders,
                news = state.newsArticles,
                newsLanguageCode = state.selectedNewsLanguage.code,
                lastUpdatedLabel = state.lastUpdatedLabel
            )
        }
    }

    private fun pushWidgetUpdate() {
        val state = _uiState.value
        GlLiveAppWidgetProvider.updateFromMatches(
            context = getApplication(),
            matches = state.matches,
            favoriteTeamIds = settings.value.favoriteTeamIds,
            language = settings.value.language,
            lastUpdatedLabel = state.lastUpdatedLabel
        )
    }

    private fun detectAndDispatchRealLiveAlerts(
        previousById: Map<String, Match>,
        fresh: List<Match>,
        nowTime: String
    ) {
        val currentSettings = settings.value
        val lang = currentSettings.language
        fresh.forEach { updated ->
            val prev = previousById[updated.id] ?: return@forEach
            if (!updated.isFromApi) return@forEach

            val isWatched = currentSettings.alertedMatchIds.contains(updated.id) ||
                currentSettings.favoriteTeamIds.contains(updated.homeTeamId) ||
                currentSettings.favoriteTeamIds.contains(updated.awayTeamId)
            if (!isWatched) return@forEach

            val home = SportsRepository.teamById(updated.homeTeamId).displayShortName(lang)
            val away = SportsRepository.teamById(updated.awayTeamId).displayShortName(lang)
            val prevH = prev.homeScore ?: 0
            val prevA = prev.awayScore ?: 0
            val newH = updated.homeScore ?: 0
            val newA = updated.awayScore ?: 0

            val scoreChanged = (updated.status == MatchStatus.LIVE || updated.status == MatchStatus.HALFTIME || updated.status == MatchStatus.FINISHED) &&
                (newH > prevH || newA > prevA)
            val kickedOff = prev.status == MatchStatus.UPCOMING && updated.status == MatchStatus.LIVE
            val finished = prev.status != MatchStatus.FINISHED && updated.status == MatchStatus.FINISHED

            when {
                scoreChanged && currentSettings.goalAlerts -> {
                    val titleAr = "⚽ هدف مباشر! $home $newH - $newA $away"
                    val titleEn = "⚽ GOAL! $home $newH - $newA $away"
                    val bodyAr = "الدقيقة ${updated.liveMinute}' • تحديث فوري من GL Live"
                    val bodyEn = "${updated.liveMinute}' • Live score update from GL Live"
                    dispatchRealAlert(NotificationType.GOAL, titleAr, titleEn, bodyAr, bodyEn, updated.id, nowTime)
                }
                kickedOff && currentSettings.kickoffAlerts -> {
                    dispatchRealAlert(
                        NotificationType.KICKOFF,
                        "🔔 انطلاق المباراة: $home × $away",
                        "🔔 KICKOFF: $home vs $away",
                        "صافرة البداية الآن • تابع الإحصائيات المباشرة لحظة بلحظة",
                        "Match is underway • Follow live stats & play-by-play",
                        updated.id,
                        nowTime
                    )
                }
                finished && currentSettings.kickoffAlerts -> {
                    dispatchRealAlert(
                        NotificationType.KICKOFF,
                        "🏁 نهاية المباراة: $home $newH - $newA $away",
                        "🏁 FULL TIME: $home $newH - $newA $away",
                        "اضغط لعرض الإحصائيات الكاملة وأبرز الأحداث",
                        "Tap to view full match stats & timeline",
                        updated.id,
                        nowTime
                    )
                }
            }
        }
    }

    private fun dispatchRealAlert(
        type: NotificationType,
        titleAr: String,
        titleEn: String,
        bodyAr: String,
        bodyEn: String,
        matchId: String,
        nowTime: String
    ) {
        val lang = settings.value.language
        val title = if (lang == AppLanguage.AR) titleAr else titleEn
        val body = if (lang == AppLanguage.AR) bodyAr else bodyEn
        NotificationHelper.sendInstantNotification(
            context = getApplication(),
            type = type,
            title = title,
            body = body,
            matchId = matchId,
            language = lang
        )
        showInAppBanner(type, title, body, matchId)
        val entry = AlertNotification(
            id = UUID.randomUUID().toString(),
            type = type,
            titleAr = titleAr,
            titleEn = titleEn,
            bodyAr = bodyAr,
            bodyEn = bodyEn,
            timestamp = nowTime,
            matchId = matchId,
            isRead = false
        )
        viewModelScope.launch { store.addAlertToInbox(entry) }
    }

    fun refreshNews(
        forceLanguage: NewsLanguage = _uiState.value.selectedNewsLanguage,
        forceRefresh: Boolean = false
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingNews = true,
                    newsError = null,
                    selectedNewsLanguage = forceLanguage
                )
            }
            val fetched = runCatching {
                LiveSportsApi.fetchLiveNewsForLanguage(forceLanguage, forceRefresh = forceRefresh)
            }.getOrDefault(emptyList())
            _uiState.update { state ->
                if (fetched.isNotEmpty()) {
                    state.copy(
                        newsArticles = fetched,
                        newsError = null,
                        newsByLanguage = state.newsByLanguage + (forceLanguage.code to fetched),
                        isLoadingNews = false,
                        isLiveNewsLoaded = true
                    )
                } else {
                    val existing = state.newsByLanguage[forceLanguage.code].orEmpty()
                    val msg = if (settings.value.language == AppLanguage.AR) {
                        "تعذّر جلب أخبار كرة القدم الحقيقية حالياً. تحقق من الإنترنت وأعد المحاولة."
                    } else {
                        "Couldn't load live football news right now. Check your connection and retry."
                    }
                    state.copy(
                        newsArticles = existing,
                        isLoadingNews = false,
                        newsError = if (existing.isEmpty()) msg else null
                    )
                }
            }
            if (fetched.isNotEmpty()) {
                persistOfflineCache()
            }
        }
    }

    fun selectNewsLanguage(language: NewsLanguage) {
        val cached = _uiState.value.newsByLanguage[language.code]
        if (!cached.isNullOrEmpty()) {
            _uiState.update {
                it.copy(
                    selectedNewsLanguage = language,
                    newsArticles = cached,
                    newsError = null,
                    translatedPreview = null,
                    isLiveNewsLoaded = true
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    selectedNewsLanguage = language,
                    newsArticles = emptyList(),
                    newsError = null,
                    translatedPreview = null
                )
            }
            refreshNews(language)
        }
    }

    fun requestArticleTranslation(article: NewsArticle, target: NewsLanguage) {
        viewModelScope.launch {
            val result = translationRepository.translateArticle(article, target, settings.value.language)
            _uiState.update { it.copy(translatedPreview = result) }
        }
    }

    fun clearTranslatedPreview() {
        _uiState.update { it.copy(translatedPreview = null) }
    }

    fun loadStandingsForLeague(leagueId: String, forceRefresh: Boolean = false) {
        loadLeagueLeaders(leagueId, forceRefresh)
        if (!forceRefresh && _uiState.value.liveStandings.containsKey(leagueId)) return
        val league = SportsRepository.leagueById(leagueId)
        if (league.espnSlug.isBlank() && league.scores365Id <= 0) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingStandings = true) }
            val rows = runCatching { LiveSportsApi.fetchStandings(league) }.getOrDefault(emptyList())
            _uiState.update { state ->
                if (rows.isNotEmpty()) {
                    state.copy(
                        liveStandings = state.liveStandings + (leagueId to rows),
                        isLoadingStandings = false
                    )
                } else {
                    state.copy(isLoadingStandings = false)
                }
            }
            if (rows.isNotEmpty()) {
                persistOfflineCache()
            }
        }
    }

    fun loadLeagueLeaders(leagueId: String, forceRefresh: Boolean = false) {
        if (!forceRefresh && _uiState.value.liveLeaders.containsKey(leagueId)) return
        val league = SportsRepository.leagueById(leagueId)
        if (league.espnSlug.isBlank() && league.scores365Id <= 0) return
        viewModelScope.launch {
            val leaders = runCatching { LiveSportsApi.fetchLeagueLeaders(league) }.getOrNull()
            if (leaders != null) {
                _uiState.update { state ->
                    state.copy(liveLeaders = state.liveLeaders + (leagueId to leaders))
                }
                persistOfflineCache()
            }
        }
    }

    fun refreshTopStandings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingStandings = true) }
            val topLeagues = SportsRepository.leagues
                .filter { it.espnSlug.isNotBlank() || it.id == "alg1" }
                .take(8)
            val fetched = coroutineScope {
                topLeagues.map { lg ->
                    async {
                        val rows = runCatching { LiveSportsApi.fetchStandings(lg) }.getOrDefault(emptyList())
                        lg.id to rows
                    }
                }.awaitAll()
            }.filter { it.second.isNotEmpty() }.toMap()
            _uiState.update { state ->
                state.copy(
                    liveStandings = state.liveStandings + fetched,
                    isLoadingStandings = false
                )
            }
        }
    }

    fun loadTeamLiveData(team: Team, forceRefresh: Boolean = false) {
        val s365Id = team.resolveScores365TeamId()
        val espnId = team.resolveEspnTeamId()
        if (s365Id == null && espnId == null) return
        if (!forceRefresh && _uiState.value.teamLiveData.containsKey(team.id)) return
        val league = SportsRepository.leagueById(team.leagueId)
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingTeam = true) }
            val data = runCatching {
                if (s365Id != null) LiveSports365Api.fetchTeamLiveData(league, s365Id)
                else LiveSportsApi.fetchTeamLiveData(league, espnId!!)
            }.getOrNull()
            _uiState.update { state ->
                if (data != null) {
                    state.copy(
                        teamLiveData = state.teamLiveData + (team.id to data),
                        isLoadingTeam = false
                    )
                } else {
                    state.copy(isLoadingTeam = false)
                }
            }
        }
    }

    fun setGlobalSearchVisible(visible: Boolean) = _uiState.update { it.copy(showGlobalSearch = visible) }

    fun loadMatchSummary(match: Match, forceRefresh: Boolean = false) {
        val eventId = match.externalEventId ?: return
        if (!forceRefresh && _uiState.value.matchSummaries.containsKey(match.id)) return
        val league = SportsRepository.leagueById(match.leagueId)
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingSummary = true) }
            val summary = runCatching {
                LiveSportsApi.fetchMatchSummary(league, eventId, match.homeTeamId)
            }.getOrNull()
            _uiState.update { state ->
                if (summary != null) {
                    state.copy(
                        matchSummaries = state.matchSummaries + (match.id to summary),
                        isLoadingSummary = false
                    )
                } else {
                    state.copy(isLoadingSummary = false)
                }
            }
        }
    }

    // Navigation
    fun selectTab(tab: BottomTab) {
        _uiState.update { it.copy(selectedTab = tab, backStack = listOf(AppRoute.MainTabs)) }
    }

    fun openSavedNews() {
        _uiState.update {
            it.copy(
                selectedTab = BottomTab.NEWS,
                newsCategory = "saved",
                backStack = listOf(AppRoute.MainTabs)
            )
        }
    }

    fun navigate(route: AppRoute) {
        _uiState.update { state ->
            if (state.backStack.lastOrNull() == route) state
            else state.copy(backStack = state.backStack + route)
        }
    }

    fun navigateBack(): Boolean {
        val current = _uiState.value.backStack
        if (current.size <= 1) return false
        _uiState.update { it.copy(backStack = it.backStack.dropLast(1)) }
        return true
    }

    fun openMatchFromNotification(matchId: String) {
        if (_uiState.value.matches.any { it.id == matchId } || SportsRepository.matches.any { it.id == matchId }) {
            _uiState.update {
                it.copy(
                    showSplash = false,
                    backStack = listOf(AppRoute.MainTabs, AppRoute.MatchDetail(matchId))
                )
            }
        }
    }

    // Matches filters & search
    fun selectDayOffset(offset: Int) {
        _uiState.update { it.copy(selectedDayOffset = offset) }
        if (!_uiState.value.loadedDayOffsets.contains(offset)) {
            refreshMatches(offset)
        }
    }
    fun selectMatchFilter(filter: MatchFilterMode) = _uiState.update { it.copy(matchFilter = filter) }
    fun selectLeagueFilter(leagueId: String?) = _uiState.update { it.copy(selectedLeagueFilterId = leagueId) }
    fun updateMatchSearch(q: String) = _uiState.update { it.copy(matchSearchQuery = q) }
    fun updateStandingsSearch(q: String) = _uiState.update { it.copy(standingsSearchQuery = q) }
    fun selectNewsCategory(cat: String) = _uiState.update { it.copy(newsCategory = cat) }
    fun updateNewsSearch(q: String) = _uiState.update { it.copy(newsSearchQuery = q) }

    // Comments
    fun addComment(matchId: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val comment = FanComment(
            id = UUID.randomUUID().toString(),
            matchId = matchId,
            author = settings.value.displayName,
            textAr = trimmed,
            textEn = trimmed,
            timeAgoAr = "الآن",
            timeAgoEn = "Now",
            likes = 0
        )
        _uiState.update { it.copy(comments = listOf(comment) + it.comments) }
    }

    // Settings mutations (DataStore)
    fun setLanguage(lang: AppLanguage) = viewModelScope.launch { store.setLanguage(lang) }
    fun setDarkMode(enabled: Boolean) = viewModelScope.launch { store.setDarkMode(enabled) }
    fun setViewComments(enabled: Boolean) = viewModelScope.launch { store.setViewComments(enabled) }
    fun setUse24Hour(enabled: Boolean) = viewModelScope.launch { store.setUse24Hour(enabled) }
    fun setSortMode(mode: SortMatchesMode) = viewModelScope.launch { store.setSortMode(mode) }
    fun setFontScale(scale: Float) = viewModelScope.launch { store.setFontScale(scale) }
    fun setDisplayName(name: String) = viewModelScope.launch { store.setDisplayName(name) }
    fun setJoinedCompetition(joined: Boolean) = viewModelScope.launch { store.setJoinedCompetition(joined) }
    fun setAlertToggle(type: NotificationType, enabled: Boolean) =
        viewModelScope.launch { store.setAlertToggle(type, enabled) }

    fun toggleFavoriteTeam(teamId: String) = viewModelScope.launch { store.toggleFavoriteTeam(teamId) }
    fun toggleFavoriteLeague(leagueId: String) = viewModelScope.launch { store.toggleFavoriteLeague(leagueId) }
    fun setAutoLiveRefresh(enabled: Boolean) = viewModelScope.launch { store.setAutoLiveRefresh(enabled) }
    fun toggleBookmarkArticle(articleId: String) = viewModelScope.launch { store.toggleBookmarkArticle(articleId) }
    fun voteOnMatch(matchId: String, pick: String) = viewModelScope.launch { store.setMatchVote(matchId, pick) }

    fun toggleMatchAlert(match: Match) {
        viewModelScope.launch {
            val wasAlerted = settings.value.alertedMatchIds.contains(match.id)
            store.toggleAlertedMatch(match.id)
            val lang = settings.value.language
            val home = SportsRepository.teamById(match.homeTeamId).displayShortName(lang)
            val away = SportsRepository.teamById(match.awayTeamId).displayShortName(lang)
            if (!wasAlerted) {
                showInAppBanner(
                    type = NotificationType.KICKOFF,
                    title = if (lang == AppLanguage.AR) "تم تفعيل التنبيهات الفورية" else "Live Alerts Enabled",
                    body = if (lang == AppLanguage.AR) "ستصلك إشعارات الأهداف والأحداث لمباراة $home × $away"
                    else "You will receive instant goal alerts for $home vs $away",
                    matchId = match.id
                )
            }
        }
    }

    fun togglePlayerAlert(playerId: String) = viewModelScope.launch {
        store.toggleAlertedPlayer(playerId)
        val lang = settings.value.language
        val player = SportsRepository.playerById(playerId)
        showInAppBanner(
            type = NotificationType.GOAL,
            title = if (lang == AppLanguage.AR) "متابعة اللاعب" else "Player Alerts",
            body = if (lang == AppLanguage.AR) "تم تحديث تنبيهات أهداف وأخبار ${player.displayName(lang)}"
            else "Updated goal & news alerts for ${player.displayName(lang)}"
        )
    }

    fun savePrediction(matchId: String, homeGoals: Int, awayGoals: Int) {
        viewModelScope.launch {
            store.savePrediction(matchId, homeGoals, awayGoals)
            val lang = settings.value.language
            showInAppBanner(
                type = NotificationType.GOAL,
                title = if (lang == AppLanguage.AR) "تم حفظ توقعك بنجاح!" else "Prediction Saved!",
                body = if (lang == AppLanguage.AR) "نتيجتك المتوقعة: $homeGoals - $awayGoals • بالتوفيق في المسابقة"
                else "Your pick: $homeGoals - $awayGoals • Good luck in the ranking",
                matchId = matchId
            )
        }
    }

    // Instant Real Push Notification Trigger
    fun sendInstantAlert(type: NotificationType, customMatchId: String? = null) {
        val lang = settings.value.language
        val nowTime = SimpleDateFormat("HH:mm", Locale.US).format(Date())

        val (titleAr, titleEn, bodyAr, bodyEn, matchId) = when (type) {
            NotificationType.GOAL -> Quintuple(
                "⚽ هدف! ريال مدريد 3 - 1 برشلونة",
                "⚽ GOAL! Real Madrid 3 - 1 Barcelona",
                "الدقيقة ${(_uiState.value.matches.firstOrNull()?.liveMinute ?: 68)}': كيليان مبابي يطلق تسديدة صاروخية في سقف المرمى!",
                "Min ${(_uiState.value.matches.firstOrNull()?.liveMinute ?: 68)}': Kylian Mbappé rifles a rocket into the top corner!",
                customMatchId ?: "m_live_1"
            )
            NotificationType.KICKOFF -> Quintuple(
                "🔔 انطلاق المباراة: تشيلسي × أستون فيلا",
                "🔔 KICKOFF: Chelsea vs Aston Villa",
                "صافرة البداية الآن على ملعب ستامفورد بريدج • منقولة على beIN Sport 1",
                "Underway at Stamford Bridge • Live on beIN Sport 1",
                customMatchId ?: "m_chelsea_villa"
            )
            NotificationType.RED_CARD -> Quintuple(
                "🟥 بطاقة حمراء في الكلاسيكو",
                "🟥 RED CARD in El Clásico",
                "الحكم يشهر البطاقة الحمراء المباشرة وسط اعتراضات جماهيرية كبيرة!",
                "Referee shows a straight red card amid huge stadium drama!",
                customMatchId ?: "m_live_1"
            )
            NotificationType.LINEUP -> Quintuple(
                "📋 صدرت التشكيلة الرسمية: بيلباو × ريال بيتيس",
                "📋 Confirmed Lineups: A.Bilbao vs Real Betis",
                "الأخوان ويليامز يقودان هجوم بيلباو أمام إيسكو ورفاقه في سان ماميس",
                "Williams brothers lead Bilbao attack against Isco's Betis at San Mames",
                customMatchId ?: "m_bilbao_betis"
            )
            NotificationType.BREAKING_NEWS -> Quintuple(
                "📰 عاجل: تطور مهم في صدارة الدوري",
                "📰 BREAKING: Major Title Race Update",
                "ليفربول والهلال وريال مدريد يحققون أرقاماً تاريخية قبل جولة منتصف الموسم",
                "Liverpool, Al Hilal & Real Madrid hit record form entering the mid-season stretch",
                null
            )
            NotificationType.TRANSFER -> Quintuple(
                "🔁 صفقة جديدة في سوق الانتقالات",
                "🔁 Official Transfer Buzz",
                "بايرن ميونخ يتحرك رسمياً لحسم صفقة هجومية كبرى خلال الميركاتو الشتوي",
                "Bayern Munich step up official pursuit for marquee January forward",
                null
            )
        }

        val title = if (lang == AppLanguage.AR) titleAr else titleEn
        val body = if (lang == AppLanguage.AR) bodyAr else bodyEn

        // 1. Fire real Android system heads-up notification (if permission granted)
        NotificationHelper.sendInstantNotification(
            context = getApplication(),
            type = type,
            title = title,
            body = body,
            matchId = matchId,
            language = lang
        )

        // 2. Always show sleek live in-app banner too
        showInAppBanner(type, title, body, matchId)

        // 3. Persist in Notification Inbox
        val entry = AlertNotification(
            id = UUID.randomUUID().toString(),
            type = type,
            titleAr = titleAr,
            titleEn = titleEn,
            bodyAr = bodyAr,
            bodyEn = bodyEn,
            timestamp = nowTime,
            matchId = matchId,
            isRead = false
        )
        viewModelScope.launch { store.addAlertToInbox(entry) }

        // Real live scores are only updated from ESPN API responses (no fake score mutations).
    }

    fun markAllAlertsRead() = viewModelScope.launch { store.markAllAlertsRead() }
    fun clearAlertsInbox() = viewModelScope.launch { store.clearAlertsInbox() }
    fun dismissBanner() = _uiState.update { it.copy(activeBanner = null) }
    fun refreshNotificationPermissionState() = _uiState.update {
        it.copy(lastNotificationPermissionRefresh = it.lastNotificationPermissionRefresh + 1)
    }

    private fun showInAppBanner(
        type: NotificationType,
        title: String,
        body: String,
        matchId: String? = null
    ) {
        val bannerId = UUID.randomUUID().toString()
        _uiState.update { it.copy(activeBanner = InAppBanner(bannerId, type, title, body, matchId)) }
        viewModelScope.launch {
            delay(3800)
            _uiState.update { state ->
                if (state.activeBanner?.id == bannerId) state.copy(activeBanner = null) else state
            }
        }
    }

    fun formatMatchTime(hour24: Int, minute: Int, use24Hour: Boolean, lang: AppLanguage): String {
        val mm = minute.toString().padStart(2, '0')
        return if (use24Hour) {
            "${hour24.toString().padStart(2, '0')}:$mm"
        } else {
            val isPm = hour24 >= 12
            val h12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            val suffix = if (lang == AppLanguage.AR) (if (isPm) "م" else "ص") else (if (isPm) "PM" else "AM")
            "$h12:$mm $suffix"
        }
    }

    private data class Quintuple<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
}
