package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.LivePlayerStats
import com.example.data.LiveRosterPlayer
import com.example.data.LiveSportsApi
import com.example.data.Match
import com.example.data.NewsArticle
import com.example.data.Player
import com.example.data.PlayerPositionGroup
import com.example.data.SportsRepository
import com.example.data.StandingRow
import com.example.data.Team
import com.example.data.TeamFixtureItem
import com.example.data.TeamLiveData
import com.example.data.UserSettings
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FormResultRow
import com.example.ui.components.LeagueBadge
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.TeamCrest
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.GoldStar
import com.example.ui.theme.LiveCoral
import com.example.ui.theme.WinGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamDetailScreen(
    team: Team,
    allMatches: List<Match>,
    liveStandings: List<StandingRow>? = null,
    teamLiveData: TeamLiveData? = null,
    isLoadingTeam: Boolean = false,
    newsArticles: List<NewsArticle> = emptyList(),
    settings: UserSettings,
    strings: AppStrings,
    formatTime: (Int, Int) -> String,
    onBack: () -> Unit,
    onToggleFav: (String) -> Unit,
    onMatchClick: (String) -> Unit,
    onPlayerClick: (String) -> Unit,
    onToggleMatchAlert: (Match) -> Unit = {},
    onTeamClick: (String) -> Unit = {},
    onLoadTeamLiveData: () -> Unit = {},
    onLoadStandings: () -> Unit = {},
    onArticleClick: (NewsArticle) -> Unit = {}
) {
    BackHandler(onBack = onBack)
    LaunchedEffect(team.id) {
        onLoadTeamLiveData()
        onLoadStandings()
    }
    val context = LocalContext.current
    val lang = settings.language
    val isFav = settings.favoriteTeamIds.contains(team.id)
    var selectedTab by remember { mutableIntStateOf(3) }
    var selectedStatLeague by remember { mutableIntStateOf(0) }
    var selectedLivePlayer by remember { mutableStateOf<LiveRosterPlayer?>(null) }

    val tabs = listOf(
        strings.matches, strings.news, strings.standings,
        strings.players, strings.statistics, strings.information
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Team Header Banner matching reference screenshot
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            team.primaryColor.copy(alpha = 0.10f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { onToggleFav(team.id) }) {
                        Icon(
                            imageVector = if (isFav) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = strings.favorites,
                            tint = if (isFav) GoldStar else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "${team.displayName(lang)} - ${strings.appName}")
                        }
                        context.startActivity(Intent.createChooser(intent, strings.appName))
                    }) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share")
                    }
                }
                TeamCrest(team = team, size = 66.dp)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${team.displayName(lang)} - ${team.displayCountry(lang)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                val standingRow = remember(liveStandings, team.id) {
                    liveStandings?.find { it.teamId == team.id }
                }
                if (standingRow != null || teamLiveData?.recordSummary != null) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.8f))
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        if (standingRow != null) {
                            BigStatCell("#${standingRow.rank}", strings.rankLabel, Modifier.weight(1f), MaterialTheme.colorScheme.primary)
                            BigStatCell("${standingRow.points}", strings.pointsLabel, Modifier.weight(1f))
                            val winPct = if (standingRow.played > 0) ((standingRow.won * 100) / standingRow.played) else 0
                            BigStatCell("$winPct%", strings.winRate, Modifier.weight(1f), WinGreen)
                        } else if (teamLiveData?.recordSummary != null) {
                            BigStatCell(teamLiveData.recordSummary, strings.seasonRecord, Modifier.weight(1f), MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                if (isLoadingTeam) {
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().height(2.5.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(8.dp))
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 12.dp,
                    containerColor = Color.Transparent,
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

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        val liveFixtures = teamLiveData?.fixtures.orEmpty()
                        val tMatches = allMatches.filter { it.homeTeamId == team.id || it.awayTeamId == team.id }
                        if (tMatches.isNotEmpty()) {
                            items(tMatches, key = { it.id }) { m ->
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
                        if (liveFixtures.isNotEmpty()) {
                            items(liveFixtures, key = { "fx_${it.id}" }) { fx ->
                                LiveFixtureRowCard(fx)
                            }
                        } else if (tMatches.isEmpty()) {
                            item { EmptyStateCard(strings.noMatchesTitle, strings.noMatchesSubtitle) }
                        }
                    }
                    1 -> {
                        val tNews = newsArticles.filter { it.teamIds.contains(team.id) }
                            .ifEmpty { newsArticles.take(6) }
                        items(tNews, key = { it.id }) { article ->
                            NewsCompactRow(article = article, language = lang, onClick = {
                                onArticleClick(article)
                            })
                        }
                    }
                    2 -> {
                        val rows = liveStandings.orEmpty()
                        if (rows.isEmpty()) {
                            item(key = "empty_team_standings") {
                                EmptyStateCard(
                                    title = strings.standings,
                                    subtitle = if (lang == AppLanguage.AR) "لا يوجد ترتيب مباشر متاح حالياً" else "No live standings available right now"
                                )
                            }
                        } else {
                            item { StandingsTableHeader(strings) }
                            items(rows, key = { "${it.rank}_${it.teamId}" }) { r ->
                                StandingTableRowItem(row = r, language = lang, highlight = r.teamId == team.id, onClick = { onTeamClick(r.teamId) })
                            }
                        }
                    }
                    3 -> {
                        val liveRoster = teamLiveData?.roster.orEmpty()
                        val groups = listOf(
                            PlayerPositionGroup.ATTACKER to strings.attackers,
                            PlayerPositionGroup.MIDFIELDER to strings.midfielders,
                            PlayerPositionGroup.DEFENDER to strings.defenders,
                            PlayerPositionGroup.GOALKEEPER to strings.goalkeepers
                        )
                        if (liveRoster.isNotEmpty()) {
                            groups.forEach { (group, title) ->
                                val list = liveRoster.filter { it.positionGroup == group }
                                if (list.isNotEmpty()) {
                                    item(key = "hdr_live_${group.name}") {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainer,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = title,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 8.dp)
                                            )
                                        }
                                    }
                                    items(list, key = { "lr_${it.id}" }) { p ->
                                        LiveRosterRowCard(
                                            player = p,
                                            teamHint = team.nameEn,
                                            onClick = { selectedLivePlayer = p }
                                        )
                                    }
                                }
                            }
                        } else if (isLoadingTeam) {
                            item(key = "loading_roster") {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                    Text(
                                        text = if (lang == AppLanguage.AR) "جاري تحميل اللاعبين وصورهم وإحصاءاتهم..." else "Loading players, photos & stats...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            item(key = "empty_live_roster") {
                                EmptyStateCard(
                                    title = strings.players,
                                    subtitle = if (lang == AppLanguage.AR) "لا توجد قائمة لاعبين مباشرة متاحة حالياً لهذا الفريق" else "No live squad data available for this team right now"
                                )
                            }
                        }
                    }
                    4 -> {
                        val liveRoster = teamLiveData?.roster.orEmpty()
                        val liveRow = liveStandings?.find { it.teamId == team.id }
                        if (liveRow == null && liveRoster.isEmpty()) {
                            item(key = "team_stats_state") {
                                if (isLoadingTeam) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                        Text(
                                            text = if (lang == AppLanguage.AR) "جاري تحميل الإحصاءات المباشرة..." else "Loading live statistics...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else {
                                    EmptyStateCard(
                                        title = strings.seasonStats,
                                        subtitle = if (lang == AppLanguage.AR) "لا توجد إحصاءات مباشرة متاحة حالياً لهذا الفريق" else "No live team statistics available right now"
                                    )
                                }
                            }
                        } else {
                            if (liveRow != null) {
                                item(key = "live_league_stats_hdr") {
                                    Text(
                                        text = if (lang == AppLanguage.AR) "● إحصاءات الموسم المباشرة" else "● Live Season Stats",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                item(key = "live_league_stats_grid") {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                            Row(Modifier.fillMaxWidth()) {
                                                BigStatCell("#${liveRow.rank}", strings.rankLabel, Modifier.weight(1f), MaterialTheme.colorScheme.primary)
                                                BigStatCell(liveRow.played.toString(), strings.matches, Modifier.weight(1f))
                                                BigStatCell(liveRow.points.toString(), strings.pointsLabel, Modifier.weight(1f), WinGreen)
                                            }
                                            Row(Modifier.fillMaxWidth()) {
                                                BigStatCell(liveRow.won.toString(), if (lang == AppLanguage.AR) "فوز" else "Wins", Modifier.weight(1f), WinGreen)
                                                BigStatCell(liveRow.drawn.toString(), if (lang == AppLanguage.AR) "تعادل" else "Draws", Modifier.weight(1f), GoldStar)
                                                BigStatCell(liveRow.lost.toString(), if (lang == AppLanguage.AR) "خسارة" else "Losses", Modifier.weight(1f), LiveCoral)
                                            }
                                            Row(Modifier.fillMaxWidth()) {
                                                BigStatCell(liveRow.goalsFor.toString(), strings.goals, Modifier.weight(1f), WinGreen)
                                                BigStatCell(liveRow.goalsAgainst.toString(), strings.goalsConceded, Modifier.weight(1f), LiveCoral)
                                                val diffLabel = if (liveRow.diff >= 0) "+${liveRow.diff}" else liveRow.diff.toString()
                                                BigStatCell(diffLabel, if (lang == AppLanguage.AR) "الفارق" else "Diff", Modifier.weight(1f), MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                    }
                                }
                            }
                            if (liveRoster.isNotEmpty()) {
                                val ages = liveRoster.mapNotNull { it.age }
                                val avgAgeText = if (ages.isNotEmpty()) String.format(java.util.Locale.US, "%.1f", ages.average()) else "-"
                                val natCounts = liveRoster.map { it.nationality }.filter { it.isNotBlank() }.groupingBy { it }.eachCount()
                                val mainNat = natCounts.maxByOrNull { it.value }?.key
                                val foreignCount = if (mainNat != null) liveRoster.count { it.nationality.isNotBlank() && it.nationality != mainNat } else null
                                item(key = "live_squad_stats") {
                                    Text(
                                        text = if (lang == AppLanguage.AR) "إحصاءات القائمة الحالية" else "Live Squad Breakdown",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                            Row(Modifier.fillMaxWidth()) {
                                                BigStatCell(liveRoster.size.toString(), strings.squadSize, Modifier.weight(1f))
                                                BigStatCell(avgAgeText, strings.averageAge, Modifier.weight(1f), MaterialTheme.colorScheme.primary)
                                                BigStatCell(foreignCount?.toString() ?: "-", strings.foreignPlayers, Modifier.weight(1f))
                                            }
                                            Row(Modifier.fillMaxWidth()) {
                                                BigStatCell(liveRoster.count { it.positionGroup == PlayerPositionGroup.ATTACKER }.toString(), strings.attackers, Modifier.weight(1f), LiveCoral)
                                                BigStatCell(liveRoster.count { it.positionGroup == PlayerPositionGroup.MIDFIELDER }.toString(), strings.midfielders, Modifier.weight(1f), WinGreen)
                                                BigStatCell(liveRoster.count { it.positionGroup == PlayerPositionGroup.DEFENDER }.toString(), strings.defenders, Modifier.weight(1f), MaterialTheme.colorScheme.primary)
                                                BigStatCell(liveRoster.count { it.positionGroup == PlayerPositionGroup.GOALKEEPER }.toString(), strings.goalkeepers, Modifier.weight(1f), GoldStar)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    5 -> {
                        item { TeamInfoRow(strings.stadium, teamLiveData?.venueName ?: team.displayStadium(lang)) }
                        item { TeamInfoRow(strings.coach, teamLiveData?.coachName ?: team.displayCoach(lang)) }
                        item { TeamInfoRow(strings.country, team.displayCountry(lang)) }
                        item { TeamInfoRow(strings.founded, team.founded.toString()) }
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(strings.lastFiveMatches, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(10.dp))
                                    FormResultRow(team.lastFive)
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    selectedLivePlayer?.let { player ->
        LivePlayerStatsBottomSheet(
            player = player,
            team = team,
            leagueSlug = SportsRepository.leagueById(team.leagueId).espnSlug,
            settings = settings,
            strings = strings,
            onDismiss = { selectedLivePlayer = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LivePlayerStatsBottomSheet(
    player: LiveRosterPlayer,
    team: Team,
    leagueSlug: String,
    settings: UserSettings,
    strings: AppStrings,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lang = settings.language
    var liveStats by remember(player.id) { mutableStateOf<LivePlayerStats?>(player.stats) }
    var isLoadingStats by remember(player.id) { mutableStateOf(false) }

    LaunchedEffect(player.id, leagueSlug) {
        if (player.stats == null && player.id.all(Char::isDigit)) {
            isLoadingStats = true
            try {
                liveStats = LiveSportsApi.fetchPlayerLiveStats(leagueSlug, player.id)
            } finally {
                isLoadingStats = false
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                PlayerAvatar(
                    headshotUrl = player.headshotUrl,
                    contentDescription = player.name,
                    playerName = player.name,
                    teamHint = team.nameEn,
                    size = 108.dp,
                    modifier = Modifier.border(2.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                )
                if (player.number > 0) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = player.number.toString(),
                            color = Color.White,
                            fontFamily = DisplayLatinFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Text(
                text = player.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TeamCrest(team = team, size = 24.dp)
                Text(
                    text = team.displayName(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Bio pills row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlayerInfoChip(player.position, strings.position, Modifier.weight(1.2f))
                if (player.age != null) {
                    PlayerInfoChip("${player.age}", strings.age, Modifier.weight(0.75f))
                }
                if (player.heightCm != null) {
                    PlayerInfoChip("${player.heightCm} cm", strings.height, Modifier.weight(0.85f))
                }
                if (player.weightKg != null) {
                    PlayerInfoChip("${player.weightKg} kg", strings.weight, Modifier.weight(0.85f))
                }
            }
            if (player.nationality.isNotBlank()) {
                Text(
                    text = "${strings.country}: ${player.nationality}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Full Player Statistics Section
            Text(
                text = if (lang == AppLanguage.AR) "إحصاءات اللاعب" else "Player Statistics",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )

            when {
                isLoadingStats -> {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = if (lang == AppLanguage.AR) "جاري تحميل إحصاءات اللاعب..." else "Loading player statistics...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                liveStats != null -> {
                    val s = liveStats!!
                    val statTiles = buildList<Triple<String, String, Color>> {
                        s.appearances?.let { add(Triple(it.toString(), strings.matches, MaterialTheme.colorScheme.onSurface)) }
                        s.starts?.let { add(Triple(it.toString(), if (lang == AppLanguage.AR) "أساسي" else "Starts", MaterialTheme.colorScheme.onSurface)) }
                        s.minutes?.let { add(Triple("$it'", if (lang == AppLanguage.AR) "دقائق" else "Minutes", MaterialTheme.colorScheme.primary)) }
                        s.goals?.let { add(Triple(it.toString(), strings.goals, WinGreen)) }
                        s.assists?.let { add(Triple(it.toString(), strings.assists, MaterialTheme.colorScheme.primary)) }
                        s.shots?.let { add(Triple(it.toString(), if (lang == AppLanguage.AR) "تسديدات" else "Shots", MaterialTheme.colorScheme.onSurface)) }
                        s.shotsOnTarget?.let { add(Triple(it.toString(), if (lang == AppLanguage.AR) "على المرمى" else "On Target", WinGreen)) }
                        s.saves?.let { add(Triple(it.toString(), if (lang == AppLanguage.AR) "تصديات" else "Saves", MaterialTheme.colorScheme.primary)) }
                        s.cleanSheets?.let { add(Triple(it.toString(), strings.cleanSheets, WinGreen)) }
                        s.goalsConceded?.let { add(Triple(it.toString(), strings.goalsConceded, LiveCoral)) }
                        s.yellowCards?.let { add(Triple(it.toString(), strings.yellowCards, GoldStar)) }
                        s.redCards?.let { add(Triple(it.toString(), strings.redCards, LiveCoral)) }
                        s.foulsCommitted?.let { add(Triple(it.toString(), if (lang == AppLanguage.AR) "أخطاء مرتكبة" else "Fouls", MaterialTheme.colorScheme.onSurface)) }
                        s.foulsSuffered?.let { add(Triple(it.toString(), if (lang == AppLanguage.AR) "أخطاء محتسبة" else "Fouled", MaterialTheme.colorScheme.onSurface)) }
                        s.offsides?.let { add(Triple(it.toString(), if (lang == AppLanguage.AR) "تسلل" else "Offsides", MaterialTheme.colorScheme.onSurface)) }
                        s.passPct?.let { add(Triple("$it%", if (lang == AppLanguage.AR) "دقة التمرير" else "Pass %", WinGreen)) }
                        s.extraStats.forEach { (label, valStr) ->
                            add(Triple(valStr, label, MaterialTheme.colorScheme.onSurface))
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            statTiles.chunked(3).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowItems.forEach { (value, label, color) ->
                                        BigStatCell(
                                            value = value,
                                            label = label,
                                            modifier = Modifier.weight(1f),
                                            accent = color
                                        )
                                    }
                                    repeat(3 - rowItems.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (lang == AppLanguage.AR)
                                "لا توجد إحصاءات تفصيلية متاحة حالياً لهذا اللاعب"
                            else
                                "No detailed season stats available for this player right now",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val s = liveStats
                    val statsLine = if (s != null) {
                        buildString {
                            s.appearances?.let { append(" • ${strings.matches}: $it") }
                            s.goals?.let { append(" • ${strings.goals}: $it") }
                            s.assists?.let { append(" • ${strings.assists}: $it") }
                        }
                    } else ""
                    val txt = "${player.name} (#${if (player.number > 0) player.number else "-"}) — ${team.displayName(lang)} • ${player.position}$statsLine | ${strings.appName}"
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, txt)
                    }
                    context.startActivity(Intent.createChooser(intent, strings.appName))
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (lang == AppLanguage.AR) "مشاركة بطاقة اللاعب" else "Share Player Card",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun PlayerInfoChip(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = DisplayLatinFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PlayerSquadRow(player: Player, language: com.example.data.AppLanguage, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    player.number.toString(),
                    fontFamily = DisplayLatinFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(player.displayName(language), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(player.displayRole(language), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(player.nationalityFlag, fontSize = 18.sp)
        }
    }
}

@Composable
private fun BigStatCell(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    accent: Color = Color.Unspecified
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Text(
            text = value,
            fontFamily = DisplayLatinFontFamily,
            fontSize = 21.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (accent == Color.Unspecified) MaterialTheme.colorScheme.onSurface else accent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun TeamInfoRow(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            Text(value, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun LiveRosterRowCard(
    player: LiveRosterPlayer,
    teamHint: String? = null,
    onClick: () -> Unit = {}
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (player.number > 0) player.number.toString() else "-",
                    fontFamily = DisplayLatinFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
            Spacer(Modifier.width(12.dp))
            PlayerAvatar(
                headshotUrl = player.headshotUrl,
                contentDescription = player.name,
                playerName = player.name,
                teamHint = teamHint,
                size = 44.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(player.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    text = buildString {
                        append(player.position)
                        if (player.age != null) append(" • ${player.age}y")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (player.nationality.isNotBlank()) {
                Text(player.nationality.take(12), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun LiveFixtureRowCard(fx: TeamFixtureItem) {
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!fx.opponentLogo.isNullOrBlank()) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context).data(fx.opponentLogo).crossfade(true).build(),
                    contentDescription = fx.opponentName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(30.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${if (fx.isHome) "vs" else "@"} ${fx.opponentName}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${fx.competition} • ${fx.dateLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (fx.isFinished) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = fx.scoreOrTime,
                    fontFamily = DisplayLatinFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = if (fx.isFinished) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}
