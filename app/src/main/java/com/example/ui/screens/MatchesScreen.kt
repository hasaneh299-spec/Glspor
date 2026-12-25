package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stadium
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.League
import com.example.data.Match
import com.example.data.MatchFilterMode
import com.example.data.MatchStatus
import com.example.data.SortMatchesMode
import com.example.data.SportsRepository
import com.example.data.matchesNormalizedQuery
import com.example.data.UserSettings
import com.example.ui.components.AnimatedLivePulseDot
import com.example.ui.components.BalaShootLogo
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LeagueBadge
import com.example.ui.components.TeamCrest
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.LiveCoral
import com.example.viewmodel.MainUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchesScreen(
    uiState: MainUiState,
    settings: UserSettings,
    strings: AppStrings,
    onSelectDay: (Int) -> Unit,
    onSelectFilter: (MatchFilterMode) -> Unit,
    onSelectLeagueFilter: (String?) -> Unit = {},
    onSearchChange: (String) -> Unit,
    onMatchClick: (String) -> Unit,
    onLeagueClick: (String) -> Unit,
    onToggleMatchAlert: (Match) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenGlobalSearch: () -> Unit = {},
    onOpenAiAssistant: () -> Unit = {},
    onRefresh: () -> Unit = {},
    formatTime: (Int, Int) -> String
) {
    val unreadCount = settings.alertInbox.count { !it.isRead }
    val lang = settings.language
    val hasLiveMatches = remember(uiState.matches) {
        uiState.matches.any { it.status == MatchStatus.LIVE || it.status == MatchStatus.HALFTIME }
    }

    val dayMatches = remember(uiState.matches, uiState.selectedDayOffset, uiState.matchFilter, uiState.selectedLeagueFilterId, uiState.matchSearchQuery, settings.favoriteTeamIds, settings.sortMode, lang) {
        uiState.matches
            .filter { m ->
                val dayOk = if (uiState.matchFilter == MatchFilterMode.LIVE) true else m.dayOffset == uiState.selectedDayOffset
                val leagueFilterOk = uiState.selectedLeagueFilterId == null || m.leagueId == uiState.selectedLeagueFilterId
                val filterOk = when (uiState.matchFilter) {
                    MatchFilterMode.ALL -> true
                    MatchFilterMode.LIVE -> m.status == MatchStatus.LIVE || m.status == MatchStatus.HALFTIME
                    MatchFilterMode.UPCOMING -> m.status == MatchStatus.UPCOMING
                    MatchFilterMode.FINISHED -> m.status == MatchStatus.FINISHED
                    MatchFilterMode.FAVORITES -> settings.favoriteTeamIds.contains(m.homeTeamId) || settings.favoriteTeamIds.contains(m.awayTeamId)
                }
                val queryOk = if (uiState.matchSearchQuery.isBlank()) true else {
                    val h = SportsRepository.teamById(m.homeTeamId)
                    val a = SportsRepository.teamById(m.awayTeamId)
                    val l = SportsRepository.leagueById(m.leagueId)
                    matchesNormalizedQuery(
                        uiState.matchSearchQuery,
                        h.nameAr, h.nameEn, h.shortNameAr, h.shortNameEn,
                        a.nameAr, a.nameEn, a.shortNameAr, a.shortNameEn,
                        l.nameAr, l.nameEn
                    )
                }
                dayOk && leagueFilterOk && filterOk && queryOk
            }
            .sortedWith(
                when (settings.sortMode) {
                    SortMatchesMode.BY_TIME -> compareBy({ it.hour24 }, { it.minute })
                    SortMatchesMode.FAVORITES_FIRST -> compareByDescending<Match> {
                        settings.favoriteTeamIds.contains(it.homeTeamId) || settings.favoriteTeamIds.contains(it.awayTeamId)
                    }.thenBy { SportsRepository.leagueById(it.leagueId).priority }
                    SortMatchesMode.BY_LEAGUE -> compareBy<Match> {
                        SportsRepository.leagueById(it.leagueId).priority
                    }.thenBy { it.hour24 }
                }
            )
    }

    val grouped = remember(dayMatches) {
        dayMatches.groupBy { it.leagueId }.entries.toList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                BalaShootLogo(size = 34.dp)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = strings.appName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(
                onClick = onOpenAiAssistant,
                modifier = Modifier.testTag("matches_ai_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = if (lang == AppLanguage.AR) "مساعد الذكاء الاصطناعي" else "AI Assistant",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("matches_refresh_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = if (lang == AppLanguage.AR) "تحديث المباريات" else "Refresh matches",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(
                onClick = onOpenGlobalSearch,
                modifier = Modifier.testTag("matches_search_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = strings.globalSearchTitle,
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(
                onClick = onOpenNotifications,
                modifier = Modifier.testTag("matches_notif_button")
            ) {
                BadgedBox(
                    badge = {
                        if (unreadCount > 0) {
                            Badge(containerColor = LiveCoral, contentColor = Color.White) {
                                Text(unreadCount.toString(), fontSize = 9.sp)
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = strings.notifications,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Always-Visible Quick Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                MatchFilterMode.ALL to strings.all,
                MatchFilterMode.LIVE to strings.live,
                MatchFilterMode.UPCOMING to strings.upcoming,
                MatchFilterMode.FINISHED to strings.finished,
                MatchFilterMode.FAVORITES to strings.favoritesOnly
            ).forEach { (mode, label) ->
                FilterChip(
                    selected = uiState.matchFilter == mode,
                    onClick = { onSelectFilter(mode) },
                    label = { Text(label, fontWeight = FontWeight.SemiBold, fontSize = 12.sp) },
                    leadingIcon = if (mode == MatchFilterMode.LIVE && hasLiveMatches) {
                        { AnimatedLivePulseDot(size = 7.dp, color = if (uiState.matchFilter == mode) Color.White else LiveCoral) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (mode == MatchFilterMode.LIVE) LiveCoral else MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("filter_chip_${mode.name.lowercase()}")
                )
            }
        }

        if (uiState.isLoadingMatches) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(2.5.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }

        // Day Switcher (Arrows only)
        val locale = remember(lang) { if (lang == AppLanguage.AR) java.util.Locale("ar") else java.util.Locale.US }
        val selectedDayLabel = remember(uiState.selectedDayOffset, lang) {
            val cal = java.util.Calendar.getInstance().apply {
                add(java.util.Calendar.DAY_OF_YEAR, uiState.selectedDayOffset)
            }
            val dateText = java.text.SimpleDateFormat("d MMM", locale).format(cal.time)
            val prefix = when (uiState.selectedDayOffset) {
                -1 -> strings.yesterday
                0 -> strings.today
                1 -> strings.tomorrow
                else -> java.text.SimpleDateFormat("EEEE", locale).format(cal.time)
            }
            "$prefix • $dateText"
        }
        val hasLiveOnSelectedDay = remember(uiState.matches, uiState.selectedDayOffset) {
            uiState.matches.any {
                it.dayOffset == uiState.selectedDayOffset &&
                    (it.status == MatchStatus.LIVE || it.status == MatchStatus.HALFTIME)
            }
        }
        val canGoPrev = uiState.selectedDayOffset > -3
        val canGoNext = uiState.selectedDayOffset < 3

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(bottom = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { if (canGoPrev) onSelectDay(uiState.selectedDayOffset - 1) },
                    enabled = canGoPrev,
                    modifier = Modifier.testTag("day_prev_arrow")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = if (lang == AppLanguage.AR) "اليوم السابق" else "Previous day",
                        tint = if (canGoPrev) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                        modifier = Modifier.size(30.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = uiState.selectedDayOffset != 0) { onSelectDay(0) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("day_selected_label")
                ) {
                    Text(
                        text = selectedDayLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (hasLiveOnSelectedDay) {
                        AnimatedLivePulseDot(size = 6.dp, color = LiveCoral)
                    }
                }

                IconButton(
                    onClick = { if (canGoNext) onSelectDay(uiState.selectedDayOffset + 1) },
                    enabled = canGoNext,
                    modifier = Modifier.testTag("day_next_arrow")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = if (lang == AppLanguage.AR) "اليوم التالي" else "Next day",
                        tint = if (canGoNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            if (uiState.isLiveDataLoaded && uiState.lastUpdatedLabel != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        AnimatedLivePulseDot(size = 6.dp)
                        Text(
                            text = if (lang == AppLanguage.AR) "بث النتائج المباشر • آخر تحديث ${uiState.lastUpdatedLabel}" else "Live feed active • Updated ${uiState.lastUpdatedLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (settings.autoLiveRefresh) {
                        Text(
                            text = if (lang == AppLanguage.AR) "تحديث تلقائي" else "Auto 35s",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Spotlight Matches Carousel (up to 4 top live/upcoming matches)
        val spotlightMatches = remember(dayMatches, uiState.matchSearchQuery) {
            if (uiState.matchSearchQuery.isNotBlank()) emptyList()
            else dayMatches
                .filter { it.status == MatchStatus.LIVE || it.status == MatchStatus.HALFTIME || it.status == MatchStatus.UPCOMING }
                .sortedWith(
                    compareByDescending<Match> { it.status == MatchStatus.LIVE || it.status == MatchStatus.HALFTIME }
                        .thenBy { SportsRepository.leagueById(it.leagueId).priority }
                )
                .take(4)
        }
        val availableLeagues = remember(uiState.matches, uiState.selectedDayOffset) {
            SportsRepository.leagues.filter { lg ->
                uiState.matches.any { it.leagueId == lg.id && (uiState.matchFilter == MatchFilterMode.LIVE || it.dayOffset == uiState.selectedDayOffset) }
            }
        }

        PullToRefreshBox(
            isRefreshing = uiState.isLoadingMatches,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // League Quick-Jump Crest Strip
                    if (availableLeagues.size > 1) {
                        item(key = "league_quick_filter") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (uiState.selectedLeagueFilterId == null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .border(
                                            1.dp,
                                            if (uiState.selectedLeagueFilterId == null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                            CircleShape
                                        )
                                        .clickable { onSelectLeagueFilter(null) }
                                ) {
                                    Text(
                                        text = strings.allLeagues,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (uiState.selectedLeagueFilterId == null) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                    )
                                }
                                availableLeagues.forEach { lg ->
                                    val selected = uiState.selectedLeagueFilterId == lg.id
                                    Surface(
                                        shape = CircleShape,
                                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .border(
                                                1.dp,
                                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                CircleShape
                                            )
                                            .clickable { onSelectLeagueFilter(if (selected) null else lg.id) }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(start = 8.dp, end = 12.dp, top = 6.dp, bottom = 6.dp)
                                        ) {
                                            LeagueBadge(league = lg, size = 22.dp)
                                            Text(
                                                text = lg.displayName(lang),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (spotlightMatches.isNotEmpty() && uiState.matchFilter != MatchFilterMode.FINISHED && uiState.selectedLeagueFilterId == null) {
                        item(key = "spotlight_carousel") {
                            val pagerState = rememberPagerState(pageCount = { spotlightMatches.size })
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                HorizontalPager(
                                    state = pagerState,
                                    pageSpacing = 12.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) { page ->
                                    val m = spotlightMatches[page]
                                    FeaturedMatchHeroCard(
                                        match = m,
                                        language = lang,
                                        strings = strings,
                                        isAlerted = settings.alertedMatchIds.contains(m.id),
                                        formatTime = formatTime,
                                        onToggleAlert = { onToggleMatchAlert(m) },
                                        onClick = { onMatchClick(m.id) }
                                    )
                                }
                                if (spotlightMatches.size > 1) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        repeat(spotlightMatches.size) { i ->
                                            val active = pagerState.currentPage == i
                                            Box(
                                                modifier = Modifier
                                                    .padding(horizontal = 3.dp)
                                                    .height(5.dp)
                                                    .width(if (active) 18.dp else 5.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (active) MaterialTheme.colorScheme.primary
                                                        else MaterialTheme.colorScheme.outline
                                                    )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (grouped.isEmpty()) {
                        item(key = "empty_matches") {
                            when {
                                uiState.isLoadingMatches -> {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 48.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        androidx.compose.material3.CircularProgressIndicator(
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = if (lang == AppLanguage.AR) "جاري جلب النتائج المباشرة..." else "Fetching live scores...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                uiState.matchesError != null -> {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp)
                                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Text(
                                                text = uiState.matchesError,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center
                                            )
                                            androidx.compose.material3.Button(
                                                onClick = onRefresh,
                                                modifier = Modifier.testTag("matches_retry_button")
                                            ) {
                                                Text(if (lang == AppLanguage.AR) "إعادة المحاولة" else "Retry")
                                            }
                                        }
                                    }
                                }
                                else -> {
                                    EmptyStateCard(title = strings.noMatchesTitle, subtitle = strings.noMatchesSubtitle)
                                }
                            }
                        }
                    } else {
                        items(grouped, key = { it.key }) { (leagueId, leagueMatches) ->
                            val league = SportsRepository.leagueById(leagueId)
                            LeagueMatchesCard(
                                league = league,
                                matches = leagueMatches,
                                language = lang,
                                strings = strings,
                                alertedIds = settings.alertedMatchIds,
                                formatTime = formatTime,
                                onLeagueClick = { onLeagueClick(league.id) },
                                onMatchClick = onMatchClick,
                                onToggleAlert = onToggleMatchAlert
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedMatchHeroCard(
    match: Match,
    language: AppLanguage,
    strings: AppStrings,
    isAlerted: Boolean,
    formatTime: (Int, Int) -> String,
    onToggleAlert: () -> Unit,
    onClick: () -> Unit
) {
    val league = SportsRepository.leagueById(match.leagueId)
    val home = SportsRepository.teamById(match.homeTeamId)
    val away = SportsRepository.teamById(match.awayTeamId)
    val isLive = match.status == MatchStatus.LIVE || match.status == MatchStatus.HALFTIME

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0A2536),
                        Color(0xFF0D4454),
                        Color(0xFF0FA391)
                    )
                )
            )
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag("featured_match_hero")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    LeagueBadge(league = league, size = 22.dp)
                    Text(
                        text = league.displayName(language),
                        color = Color.White.copy(alpha = 0.92f),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isLive) LiveCoral else Color.White.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        if (isLive) {
                            AnimatedLivePulseDot(size = 6.dp, color = Color.White)
                        }
                        Text(
                            text = when (match.status) {
                                MatchStatus.LIVE -> "${strings.live} • ${match.liveMinute}'"
                                MatchStatus.HALFTIME -> strings.halftime
                                else -> strings.upcoming
                            },
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onToggleAlert) {
                        Icon(
                            imageVector = if (isAlerted) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                            contentDescription = strings.notifications,
                            tint = if (isAlerted) Color(0xFFFFD166) else Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        TeamCrest(team = home, size = 40.dp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = home.displayShortName(language),
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(
                    modifier = Modifier.width(104.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isLive || match.status == MatchStatus.FINISHED) {
                        Text(
                            text = "${match.homeScore ?: 0} - ${match.awayScore ?: 0}",
                            fontFamily = DisplayLatinFontFamily,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    } else {
                        Text(
                            text = formatTime(match.hour24, match.minute),
                            fontFamily = DisplayLatinFontFamily,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        if (match.countdownSeconds > 0) {
                            val h = (match.countdownSeconds / 3600).toString().padStart(2, '0')
                            val m = ((match.countdownSeconds % 3600) / 60).toString().padStart(2, '0')
                            Text(
                                text = "$h:$m",
                                fontFamily = DisplayLatinFontFamily,
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.78f),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        TeamCrest(team = away, size = 40.dp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = away.displayShortName(language),
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (isLive) {
                Spacer(Modifier.height(12.dp))
                val progress = (match.liveMinute / 90f).coerceIn(0.05f, 1f)
                LinearProgressIndicator(
                    progress = { progress },
                    color = Color(0xFFFFD166),
                    trackColor = Color.White.copy(alpha = 0.18f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                )
            } else {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Stadium,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = match.displayStadium(language),
                        color = Color.White.copy(alpha = 0.78f),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun LeagueMatchesCard(
    league: League,
    matches: List<Match>,
    language: AppLanguage,
    strings: AppStrings,
    alertedIds: Set<String>,
    formatTime: (Int, Int) -> String,
    onLeagueClick: () -> Unit,
    onMatchClick: (String) -> Unit,
    onToggleAlert: (Match) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
    ) {
        // League Header Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .clickable(onClick = onLeagueClick)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LeagueBadge(league = league, size = 26.dp)
            Spacer(Modifier.width(10.dp))
            Text(
                text = league.displayName(language),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.Rounded.MoreHoriz,
                contentDescription = league.displayName(language),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }

        matches.forEachIndexed { idx, match ->
            MatchRowItem(
                match = match,
                language = language,
                strings = strings,
                isAlerted = alertedIds.contains(match.id),
                formatTime = formatTime,
                onClick = { onMatchClick(match.id) },
                onToggleAlert = { onToggleAlert(match) }
            )
            if (idx < matches.lastIndex) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }
        }
    }
}

@Composable
fun MatchRowItem(
    match: Match,
    language: AppLanguage,
    strings: AppStrings,
    isAlerted: Boolean,
    formatTime: (Int, Int) -> String,
    onClick: () -> Unit,
    onToggleAlert: () -> Unit
) {
    val home = SportsRepository.teamById(match.homeTeamId)
    val away = SportsRepository.teamById(match.awayTeamId)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 10.dp, end = 4.dp, top = 12.dp, bottom = 12.dp)
            .testTag("match_row_${match.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Home side
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = home.displayShortName(language),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(Modifier.width(8.dp))
            TeamCrest(team = home, size = 32.dp)
        }

        // Center Score / Time Pill
        Column(
            modifier = Modifier.width(84.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (match.status) {
                MatchStatus.LIVE, MatchStatus.HALFTIME -> {
                    Text(
                        text = "${match.homeScore ?: 0}  -  ${match.awayScore ?: 0}",
                        fontFamily = DisplayLatinFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(LiveCoral.copy(alpha = 0.13f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        AnimatedLivePulseDot(size = 6.dp)
                        Text(
                            text = if (match.status == MatchStatus.HALFTIME) strings.halftime else "${match.liveMinute}'",
                            color = LiveCoral,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                MatchStatus.FINISHED -> {
                    Text(
                        text = "${match.homeScore ?: 0}  -  ${match.awayScore ?: 0}",
                        fontFamily = DisplayLatinFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = strings.finished,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                MatchStatus.UPCOMING -> {
                    Text(
                        text = formatTime(match.hour24, match.minute),
                        fontFamily = DisplayLatinFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Away side
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            TeamCrest(team = away, size = 32.dp)
            Spacer(Modifier.width(8.dp))
            Text(
                text = away.displayShortName(language),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
        }

        // Quick Notification Bell
        IconButton(onClick = onToggleAlert) {
            Icon(
                imageVector = if (isAlerted) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                contentDescription = strings.notifications,
                tint = if (isAlerted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(19.dp)
            )
        }
    }
}
