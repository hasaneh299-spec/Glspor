package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.League
import com.example.data.Match
import com.example.data.SportsRepository
import com.example.data.LeagueLeadersData
import com.example.data.LiveRosterPlayer
import com.example.data.PlayerPositionGroup
import com.example.data.ScorerStat
import com.example.data.StandingRow
import com.example.data.UserSettings
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LeagueBadge
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.TeamCrest
import com.example.ui.components.TopBackHeader
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.GoldStar
import com.example.ui.theme.RankBlue
import com.example.ui.theme.RankOrange
import com.example.ui.theme.TealPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeagueDetailScreen(
    league: League,
    allMatches: List<Match>,
    liveStandings: List<StandingRow>? = null,
    liveLeaders: LeagueLeadersData? = null,
    isLoadingStandings: Boolean = false,
    settings: UserSettings,
    strings: AppStrings,
    formatTime: (Int, Int) -> String,
    onBack: () -> Unit,
    onToggleLeagueFav: (String) -> Unit,
    onMatchClick: (String) -> Unit,
    onTeamClick: (String) -> Unit,
    onPlayerClick: (String) -> Unit,
    onToggleMatchAlert: (Match) -> Unit = {},
    onLoadStandings: () -> Unit = {},
    onRefreshStandings: () -> Unit = onLoadStandings
) {
    BackHandler(onBack = onBack)
    LaunchedEffect(league.id) { onLoadStandings() }
    val lang = settings.language
    var selectedTab by remember { mutableIntStateOf(1) }
    var showCompareDialog by remember { mutableStateOf(false) }
    var selectedLeaderPlayer by remember { mutableStateOf<Pair<LiveRosterPlayer, String>?>(null) }
    val isHidden = settings.hiddenLeagueIds.contains(league.id)
    val tabs = listOf(strings.matches, strings.teams, strings.scorers, strings.assists)
    val activeTable = liveStandings.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column {
                TopBackHeader(
                    title = league.displayName(lang),
                    onBack = onBack,
                    trailing = {
                        if (activeTable.size >= 2) {
                            IconButton(onClick = { showCompareDialog = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.CompareArrows,
                                    contentDescription = strings.compareTeams,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        LeagueBadge(league = league, size = 28.dp)
                        IconButton(onClick = { onToggleLeagueFav(league.id) }) {
                            Icon(
                                imageVector = if (!isHidden) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = strings.favorites,
                                tint = if (!isHidden) GoldStar else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 12.dp,
                    containerColor = MaterialTheme.colorScheme.surface,
                    indicator = { tabPositions ->
                        if (selectedTab < tabPositions.size) {
                            SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                ) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = {
                                Text(
                                    title,
                                    fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selectedTab == idx) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        )
                    }
                }
            }
        }

        PullToRefreshBox(
            isRefreshing = isLoadingStandings,
            onRefresh = onRefreshStandings,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (selectedTab) {
                        0 -> {
                            val lMatches = allMatches.filter { it.leagueId == league.id }
                            if (lMatches.isEmpty()) {
                                item { EmptyStateCard(strings.noMatchesTitle, strings.noMatchesSubtitle) }
                            } else {
                                items(lMatches, key = { it.id }) { m ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                                    ) {
                                        MatchRowItem(
                                            match = m,
                                            language = lang,
                                            strings = strings,
                                            isAlerted = settings.alertedMatchIds.contains(m.id),
                                            formatTime = formatTime,
                                            onClick = { onMatchClick(m.id) },
                                            onToggleAlert = { onToggleMatchAlert(m) }
                                        )
                                    }
                                }
                            }
                        }
                        1 -> {
                            if (activeTable.size >= 3) {
                                item(key = "podium_top3") {
                                    LeagueTop3Podium(
                                        rows = activeTable.take(3),
                                        language = lang,
                                        ptsLabel = strings.ptsCol,
                                        onTeamClick = onTeamClick
                                    )
                                }
                            }
                            if (isLoadingStandings) {
                                item {
                                    LinearProgressIndicator(
                                        modifier = Modifier.fillMaxWidth().height(2.5.dp),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            item { StandingsTableHeader(strings) }
                            items(activeTable, key = { "${it.rank}_${it.teamId}" }) { row ->
                                StandingTableRowItem(row = row, language = lang, onClick = { onTeamClick(row.teamId) })
                            }
                            if (activeTable.isNotEmpty()) {
                                item(key = "zone_legend") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp, bottom = 12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Box(Modifier.size(10.dp).clip(CircleShape).background(RankBlue))
                                            Text(strings.uclZone, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Box(Modifier.size(10.dp).clip(CircleShape).background(RankOrange))
                                            Text(strings.uelZone, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                                if (activeTable.size >= 3) {
                                    item(key = "league_insights") {
                                        LeagueSeasonInsightsCard(
                                            rows = activeTable,
                                            language = lang,
                                            onTeamClick = onTeamClick
                                        )
                                    }
                                }
                            }
                        }
                    2 -> {
                        val scorers = liveLeaders?.scorers.orEmpty()
                        if (scorers.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    title = strings.scorers,
                                    subtitle = if (isLoadingStandings) {
                                        if (lang == AppLanguage.AR) "جاري تحميل الهدافين المباشرين..." else "Loading live scorers..."
                                    } else {
                                        if (lang == AppLanguage.AR) "لا توجد إحصاءات هدافين مباشرة متاحة حالياً" else "No live scorers data available right now"
                                    }
                                )
                            }
                        } else {
                            item(key = "live_scorers_badge") {
                                Text(
                                    text = if (lang == AppLanguage.AR) "● إحصاءات مباشرة" else "● Live stats",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TealPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                            items(scorers, key = { "sc_${it.rank}_${it.nameEn}" }) { s ->
                                val team = SportsRepository.teamById(s.teamId)
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth().clickable(
                                        enabled = s.espnAthleteId != null || s.playerId != null
                                    ) {
                                        if (s.espnAthleteId != null) {
                                            selectedLeaderPlayer = LiveRosterPlayer(
                                                id = s.espnAthleteId,
                                                name = s.displayName(lang),
                                                number = 0,
                                                position = strings.attackers,
                                                positionGroup = PlayerPositionGroup.ATTACKER,
                                                age = null,
                                                nationality = "",
                                                headshotUrl = s.headshotUrl
                                            ) to s.teamId
                                        } else {
                                            s.playerId?.let(onPlayerClick)
                                        }
                                    }
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(s.rank.toString(), fontFamily = DisplayLatinFontFamily, fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp))
                                        PlayerAvatar(
                                            headshotUrl = s.headshotUrl,
                                            contentDescription = s.displayName(lang),
                                            playerName = s.nameEn,
                                            teamHint = team.nameEn,
                                            size = 42.dp
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(s.displayName(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                                TeamCrest(team, size = 16.dp)
                                                Text(team.displayShortName(lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        Text(s.value.toString(), fontFamily = DisplayLatinFontFamily, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary, fontSize = 18.sp)
                                    }
                                }
                            }
                        }
                    }
                    3 -> {
                        val assists = liveLeaders?.assists.orEmpty()
                        if (assists.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    title = strings.assists,
                                    subtitle = if (isLoadingStandings) {
                                        if (lang == AppLanguage.AR) "جاري تحميل صانعي الأهداف المباشرين..." else "Loading live assists..."
                                    } else {
                                        if (lang == AppLanguage.AR) "لا توجد إحصاءات صناعة أهداف مباشرة متاحة حالياً" else "No live assists data available right now"
                                    }
                                )
                            }
                        } else {
                            item(key = "live_assists_badge") {
                                Text(
                                    text = if (lang == AppLanguage.AR) "● إحصاءات مباشرة" else "● Live stats",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RankBlue,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                            items(assists, key = { "as_${it.rank}_${it.nameEn}" }) { a ->
                                val team = SportsRepository.teamById(a.teamId)
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth().clickable(
                                        enabled = a.espnAthleteId != null || a.playerId != null
                                    ) {
                                        if (a.espnAthleteId != null) {
                                            selectedLeaderPlayer = LiveRosterPlayer(
                                                id = a.espnAthleteId,
                                                name = a.displayName(lang),
                                                number = 0,
                                                position = strings.midfielders,
                                                positionGroup = PlayerPositionGroup.MIDFIELDER,
                                                age = null,
                                                nationality = "",
                                                headshotUrl = a.headshotUrl
                                            ) to a.teamId
                                        } else {
                                            a.playerId?.let(onPlayerClick)
                                        }
                                    }
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(a.rank.toString(), fontFamily = DisplayLatinFontFamily, fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp))
                                        PlayerAvatar(
                                            headshotUrl = a.headshotUrl,
                                            contentDescription = a.displayName(lang),
                                            playerName = a.nameEn,
                                            teamHint = team.nameEn,
                                            size = 42.dp
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(a.displayName(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                                TeamCrest(team, size = 16.dp)
                                                Text(team.displayShortName(lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        Text(a.value.toString(), fontFamily = DisplayLatinFontFamily, fontWeight = FontWeight.ExtraBold, color = RankBlue, fontSize = 18.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    }

    if (showCompareDialog && activeTable.size >= 2) {
        TeamCompareDialog(
            rows = activeTable,
            language = lang,
            strings = strings,
            onDismiss = { showCompareDialog = false }
        )
    }

    selectedLeaderPlayer?.let { (lp, tId) ->
        LivePlayerStatsBottomSheet(
            player = lp,
            team = SportsRepository.teamById(tId),
            leagueSlug = league.espnSlug,
            settings = settings,
            strings = strings,
            onDismiss = { selectedLeaderPlayer = null }
        )
    }
}

@Composable
private fun LeagueTop3Podium(
    rows: List<StandingRow>,
    language: AppLanguage,
    ptsLabel: String,
    onTeamClick: (String) -> Unit
) {
    val ordered = listOf(rows[1], rows[0], rows[2]) // 2nd, 1st, 3rd
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                androidx.compose.ui.graphics.Brush.linearGradient(
                    listOf(Color(0xFF0A2536), Color(0xFF0D4454), Color(0xFF0FA391))
                )
            )
            .padding(horizontal = 12.dp, vertical = 16.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ordered.forEach { row ->
            val club = SportsRepository.teamById(row.teamId)
            val isFirst = row.rank == 1
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = if (isFirst) 0.18f else 0.10f))
                    .clickable { onTeamClick(row.teamId) }
                    .padding(vertical = if (isFirst) 14.dp else 10.dp, horizontal = 6.dp)
            ) {
                if (isFirst) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = Color(0xFFFFD166),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                }
                TeamCrest(team = club, size = if (isFirst) 42.dp else 34.dp)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "#${row.rank} ${club.displayShortName(language)}",
                    color = Color.White,
                    fontSize = if (isFirst) 11.5.sp else 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${row.points} $ptsLabel",
                    fontFamily = DisplayLatinFontFamily,
                    color = if (isFirst) Color(0xFFFFD166) else Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun TeamCompareDialog(
    rows: List<StandingRow>,
    language: AppLanguage,
    strings: AppStrings,
    onDismiss: () -> Unit
) {
    var idxA by remember { mutableIntStateOf(0) }
    var idxB by remember { mutableIntStateOf(1.coerceAtMost(rows.lastIndex)) }
    val rowA = rows[idxA]
    val rowB = rows[idxB]
    val teamA = SportsRepository.teamById(rowA.teamId)
    val teamB = SportsRepository.teamById(rowB.teamId)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.compareTeams, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { idxA = (idxA + 1) % rows.size }
                            .padding(6.dp)
                    ) {
                        TeamCrest(teamA, size = 38.dp)
                        Spacer(Modifier.height(4.dp))
                        Text(teamA.displayShortName(language), fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text("VS", fontFamily = DisplayLatinFontFamily, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { idxB = (idxB + 1) % rows.size }
                            .padding(6.dp)
                    ) {
                        TeamCrest(teamB, size = 38.dp)
                        Spacer(Modifier.height(4.dp))
                        Text(teamB.displayShortName(language), fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                CompareMetricBar(strings.pointsLabel, rowA.points, rowB.points)
                CompareMetricBar(strings.wonCol, rowA.won, rowB.won)
                CompareMetricBar(strings.goals, rowA.goalsFor, rowB.goalsFor)
                CompareMetricBar(strings.goalsConceded, rowA.goalsAgainst, rowB.goalsAgainst)
                CompareMetricBar(strings.diffCol, rowA.diff.coerceAtLeast(0), rowB.diff.coerceAtLeast(0), "${rowA.diff}", "${rowB.diff}")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
private fun CompareMetricBar(
    label: String,
    valA: Int,
    valB: Int,
    dispA: String = valA.toString(),
    dispB: String = valB.toString()
) {
    val total = (valA + valB).coerceAtLeast(1).toFloat()
    val fracA = (valA / total).coerceIn(0.08f, 0.92f)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(dispA, fontFamily = DisplayLatinFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(dispB, fontFamily = DisplayLatinFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
        }
        Row(modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Box(Modifier.weight(fracA).height(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
            Box(Modifier.weight(1f - fracA).height(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondary))
        }
    }
}

@Composable
fun StandingsTableHeader(strings: AppStrings) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(strings.rankCol, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(26.dp), textAlign = TextAlign.Center)
        Text(strings.teamCol, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(strings.playedCol, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(26.dp), textAlign = TextAlign.Center)
        Text(strings.wonCol, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
        Text(strings.drawnCol, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
        Text(strings.lostCol, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
        Text(strings.goalsCol, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(42.dp), textAlign = TextAlign.Center)
        Text(strings.diffCol, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(28.dp), textAlign = TextAlign.Center)
        Text(strings.ptsCol, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.width(30.dp), textAlign = TextAlign.Center)
    }
}

@Composable
fun StandingTableRowItem(
    row: StandingRow,
    language: AppLanguage,
    highlight: Boolean = false,
    onClick: () -> Unit
) {
    val team = SportsRepository.teamById(row.teamId)
    val zoneColor = when (row.zone) {
        "ucl" -> TealPrimary
        "uel" -> RankOrange
        else -> Color.Transparent
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (highlight) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(zoneColor))
            Text(
                text = row.rank.toString(),
                fontFamily = DisplayLatinFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.width(24.dp),
                textAlign = TextAlign.Center
            )
            TeamCrest(team = team, size = 24.dp)
            Spacer(Modifier.width(6.dp))
            Text(
                text = team.displayShortName(language),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(row.played.toString(), fontFamily = DisplayLatinFontFamily, fontSize = 11.5.sp, modifier = Modifier.width(26.dp), textAlign = TextAlign.Center)
            Text(row.won.toString(), fontFamily = DisplayLatinFontFamily, fontSize = 11.5.sp, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
            Text(row.drawn.toString(), fontFamily = DisplayLatinFontFamily, fontSize = 11.5.sp, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
            Text(row.lost.toString(), fontFamily = DisplayLatinFontFamily, fontSize = 11.5.sp, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
            Text("${row.goalsFor}:${row.goalsAgainst}", fontFamily = DisplayLatinFontFamily, fontSize = 11.sp, modifier = Modifier.width(42.dp), textAlign = TextAlign.Center)
            Text(
                text = if (row.diff > 0) "+${row.diff}" else row.diff.toString(),
                fontFamily = DisplayLatinFontFamily,
                fontSize = 11.5.sp,
                modifier = Modifier.width(28.dp),
                textAlign = TextAlign.Center
            )
            Text(
                text = row.points.toString(),
                fontFamily = DisplayLatinFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.width(30.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun LeagueSeasonInsightsCard(
    rows: List<StandingRow>,
    language: AppLanguage,
    onTeamClick: (String) -> Unit
) {
    val bestAttack = remember(rows) { rows.maxByOrNull { it.goalsFor } }
    val bestDefense = remember(rows) { rows.filter { it.played > 0 }.minByOrNull { it.goalsAgainst } }
    val totalGames = remember(rows) { rows.sumOf { it.played }.coerceAtLeast(1) / 2.coerceAtLeast(1) }
    val totalGoals = remember(rows) { rows.sumOf { it.goalsFor } }
    val avgGoals = remember(totalGames, totalGoals) {
        String.format(java.util.Locale.US, "%.2f", totalGoals.toFloat() / totalGames.coerceAtLeast(1).toFloat())
    }
    val bestWinRate = remember(rows) {
        rows.filter { it.played > 0 }.maxByOrNull { it.won.toFloat() / it.played.toFloat() }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = if (language == AppLanguage.AR) "إحصائيات البطولة المباشرة" else "Live League Insights",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                bestAttack?.let { row ->
                    val club = SportsRepository.teamById(row.teamId)
                    InsightClubTile(
                        title = if (language == AppLanguage.AR) "أقوى هجوم" else "Best Attack",
                        value = "${row.goalsFor} ${if (language == AppLanguage.AR) "هدف" else "GF"}",
                        team = club,
                        language = language,
                        onClick = { onTeamClick(club.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
                bestDefense?.let { row ->
                    val club = SportsRepository.teamById(row.teamId)
                    InsightClubTile(
                        title = if (language == AppLanguage.AR) "أقوى دفاع" else "Best Defense",
                        value = "${row.goalsAgainst} ${if (language == AppLanguage.AR) "عليه" else "GA"}",
                        team = club,
                        language = language,
                        onClick = { onTeamClick(club.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.7f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(avgGoals, fontFamily = DisplayLatinFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = if (language == AppLanguage.AR) "معدل الأهداف / مباراة" else "Avg Goals / Game",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                bestWinRate?.let { row ->
                    val pct = (row.won * 100) / row.played.coerceAtLeast(1)
                    val club = SportsRepository.teamById(row.teamId)
                    InsightClubTile(
                        title = if (language == AppLanguage.AR) "أعلى نسبة فوز" else "Top Win Rate",
                        value = "$pct%",
                        team = club,
                        language = language,
                        onClick = { onTeamClick(club.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun InsightClubTile(
    title: String,
    value: String,
    team: com.example.data.Team,
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.7f),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TeamCrest(team = team, size = 28.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                Text(team.displayShortName(language), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(value, fontFamily = DisplayLatinFontFamily, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

