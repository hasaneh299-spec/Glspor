package com.example.ui.screens

import android.content.Intent
import android.provider.CalendarContract
import androidx.activity.compose.BackHandler
import java.util.Calendar
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.CommentaryItem
import com.example.data.FanComment
import com.example.data.H2HMatch
import com.example.data.LeagueLeadersData
import com.example.data.LiveRosterPlayer
import com.example.data.Match
import com.example.data.MatchEvent
import com.example.data.MatchStatItem
import com.example.data.MatchStatus
import com.example.data.MatchSummaryData
import com.example.data.PlayerPositionGroup
import com.example.data.SportsRepository
import com.example.data.StandingRow
import com.example.data.SubPlayerItem
import com.example.data.UserSettings
import com.example.ui.components.AnimatedLivePulseDot
import com.example.ui.components.CommentaryRowCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExactScorePredictorCard
import com.example.ui.components.FootballPitchView
import com.example.ui.components.FormResultRow
import com.example.ui.components.H2HRowItem
import com.example.ui.components.LeagueBadge
import com.example.ui.components.MatchClockTimelineBar
import com.example.ui.components.MatchWinPollCard
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.SubPlayerRow
import com.example.ui.components.TeamCrest
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.GoldStar
import com.example.ui.theme.LiveCoral

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailScreen(
    match: Match,
    comments: List<FanComment>,
    liveStandings: List<StandingRow>? = null,
    liveLeaders: LeagueLeadersData? = null,
    matchSummary: MatchSummaryData? = null,
    isLoadingSummary: Boolean = false,
    settings: UserSettings,
    strings: AppStrings,
    formatTime: (Int, Int) -> String,
    onBack: () -> Unit,
    onToggleAlert: (Match) -> Unit,
    onTeamClick: (String) -> Unit,
    onPlayerClick: (String) -> Unit,
    onLeagueClick: (String) -> Unit,
    onAddComment: (String) -> Unit,
    onVoteMatch: (String) -> Unit = {},
    onSavePrediction: (Int, Int) -> Unit = { _, _ -> },
    onLoadStandings: () -> Unit = {},
    onLoadSummary: () -> Unit = {},
    onForceRefreshSummary: () -> Unit = {}
) {
    BackHandler(onBack = onBack)
    LaunchedEffect(match.leagueId) { onLoadStandings() }
    LaunchedEffect(match.id) { onLoadSummary() }
    val context = LocalContext.current
    val lang = settings.language
    val league = SportsRepository.leagueById(match.leagueId)
    val home = SportsRepository.teamById(match.homeTeamId)
    val away = SportsRepository.teamById(match.awayTeamId)
    val isAlerted = settings.alertedMatchIds.contains(match.id)

    var selectedTab by remember { mutableIntStateOf(0) }
    var lineupShowHome by remember { mutableStateOf(true) }
    var showPositionMode by remember { mutableStateOf(false) }
    var commentDraft by remember { mutableStateOf("") }
    var selectedScorerPlayer by remember { mutableStateOf<Pair<LiveRosterPlayer, String>?>(null) }

    val tabs = listOf(strings.details, strings.statistics, strings.playByPlay, strings.probableLineups, strings.standings, strings.scorers)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Match Top Header Card
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onLeagueClick(league.id) },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LeagueBadge(league = league, size = 22.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = league.displayName(lang),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (match.status == MatchStatus.UPCOMING) {
                        IconButton(
                            onClick = {
                                val startCal = Calendar.getInstance().apply {
                                    add(Calendar.DAY_OF_YEAR, match.dayOffset)
                                    set(Calendar.HOUR_OF_DAY, match.hour24)
                                    set(Calendar.MINUTE, match.minute)
                                    set(Calendar.SECOND, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }
                                val startMillis = startCal.timeInMillis
                                val endMillis = startMillis + 2L * 60L * 60L * 1000L
                                val stadiumPart = matchSummary?.venue ?: match.displayStadium(lang)
                                val calIntent = Intent(Intent.ACTION_INSERT).apply {
                                    data = CalendarContract.Events.CONTENT_URI
                                    putExtra(CalendarContract.Events.TITLE, "${home.displayShortName(lang)} vs ${away.displayShortName(lang)}")
                                    putExtra(CalendarContract.Events.EVENT_LOCATION, stadiumPart)
                                    putExtra(CalendarContract.Events.DESCRIPTION, "${league.displayName(lang)} • ${match.displayRound(lang)} — ${strings.appName}")
                                    putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMillis)
                                    putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
                                }
                                runCatching { context.startActivity(calIntent) }
                            },
                            modifier = Modifier.testTag("match_add_calendar_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EventAvailable,
                                contentDescription = if (lang == com.example.data.AppLanguage.AR) "إضافة للتقويم" else "Add to calendar",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    IconButton(onClick = { onToggleAlert(match) }) {
                        Icon(
                            imageVector = if (isAlerted) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                            contentDescription = strings.notifications,
                            tint = if (isAlerted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = {
                        val scorePart = when (match.status) {
                            MatchStatus.LIVE, MatchStatus.HALFTIME -> " ${match.homeScore ?: 0} - ${match.awayScore ?: 0} (${if (match.status == MatchStatus.HALFTIME) strings.halftime else "${match.liveMinute}'"})"
                            MatchStatus.FINISHED -> " ${match.homeScore ?: 0} - ${match.awayScore ?: 0} (${strings.finished})"
                            MatchStatus.UPCOMING -> " • ${formatTime(match.hour24, match.minute)}"
                        }
                        val stadiumPart = matchSummary?.venue ?: match.displayStadium(lang)
                        val shareText = "${strings.shareMatchText}\n${home.displayShortName(lang)} vs ${away.displayShortName(lang)}$scorePart\n${league.displayName(lang)} • $stadiumPart\n— ${strings.appName}"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, strings.appName))
                    }) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share")
                    }
                }

                // Teams & Score / Countdown
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onTeamClick(home.id) }
                    ) {
                        Text(
                            text = home.displayShortName(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(8.dp))
                        TeamCrest(team = home, size = 56.dp)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(124.dp)
                    ) {
                        when (match.status) {
                            MatchStatus.LIVE, MatchStatus.HALFTIME -> {
                                Text(
                                    text = "${match.homeScore ?: 0}  -  ${match.awayScore ?: 0}",
                                    fontFamily = DisplayLatinFontFamily,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(LiveCoral.copy(alpha = 0.14f))
                                        .padding(horizontal = 10.dp, vertical = 3.dp)
                                ) {
                                    AnimatedLivePulseDot(size = 7.dp)
                                    Text(
                                        text = if (match.status == MatchStatus.HALFTIME) strings.halftime else "${match.liveMinute}' • ${strings.live}",
                                        color = LiveCoral,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            MatchStatus.FINISHED -> {
                                Text(
                                    text = "${match.homeScore ?: 0}  -  ${match.awayScore ?: 0}",
                                    fontFamily = DisplayLatinFontFamily,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(strings.finished, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                            }
                            MatchStatus.UPCOMING -> {
                                Text(
                                    text = formatTime(match.hour24, match.minute),
                                    fontFamily = DisplayLatinFontFamily,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(6.dp))
                                val h = (match.countdownSeconds / 3600).toString().padStart(2, '0')
                                val m = ((match.countdownSeconds % 3600) / 60).toString().padStart(2, '0')
                                val s = (match.countdownSeconds % 60).toString().padStart(2, '0')
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = "$h : $m : $s",
                                        fontFamily = DisplayLatinFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onTeamClick(away.id) }
                    ) {
                        Text(
                            text = away.displayShortName(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(8.dp))
                        TeamCrest(team = away, size = 56.dp)
                    }
                }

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
            isRefreshing = isLoadingSummary,
            onRefresh = onForceRefreshSummary,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 700.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (selectedTab) {
                        0 -> {
                            val effectiveEvents = matchSummary?.events?.takeIf { it.isNotEmpty() } ?: match.events

                            // Visual 90-Minute Match Timeline Bar
                            if (effectiveEvents.isNotEmpty() || match.status == MatchStatus.LIVE || match.status == MatchStatus.FINISHED) {
                                item {
                                    MatchClockTimelineBar(
                                        events = effectiveEvents,
                                        status = match.status,
                                        liveMinute = match.liveMinute,
                                        homeColor = MaterialTheme.colorScheme.primary,
                                        awayColor = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }

                            // Interactive Fan Win Poll
                            item {
                                MatchWinPollCard(
                                    matchId = match.id,
                                    homeName = home.displayShortName(lang),
                                    awayName = away.displayShortName(lang),
                                    drawLabel = strings.drawLabel,
                                    title = strings.whoWillWin,
                                    votesLabel = strings.votesCount,
                                    selectedPick = settings.matchVotes[match.id],
                                    homeProb = matchSummary?.homeWinProb,
                                    drawProb = matchSummary?.drawProb,
                                    awayProb = matchSummary?.awayWinProb,
                                    onVote = onVoteMatch
                                )
                            }

                            // Interactive Exact-Score Predictor Card
                            item {
                                ExactScorePredictorCard(
                                    matchId = match.id,
                                    homeName = home.displayShortName(lang),
                                    awayName = away.displayShortName(lang),
                                    title = strings.predictMatch,
                                    saveLabel = strings.savePrediction,
                                    savedLabel = strings.predictionSaved,
                                    existingPrediction = settings.predictions[match.id],
                                    isFinished = match.status == MatchStatus.FINISHED,
                                    actualHomeScore = match.homeScore,
                                    actualAwayScore = match.awayScore,
                                    onSave = onSavePrediction
                                )
                            }

                            // Match Events (if any)
                            if (effectiveEvents.isNotEmpty()) {
                                item {
                                    Text(strings.matchEvents, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        effectiveEvents.forEach { ev ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = if (ev.isHome) Arrangement.Start else Arrangement.End,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (ev.type == "goal") {
                                                    Icon(Icons.Rounded.SportsSoccer, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                } else {
                                                    Box(
                                                        Modifier
                                                            .size(width = 10.dp, height = 14.dp)
                                                            .clip(RoundedCornerShape(2.dp))
                                                            .background(if (ev.type == "red") LiveCoral else GoldStar)
                                                    )
                                                    Spacer(Modifier.width(6.dp))
                                                }
                                                Text(
                                                    text = "${ev.displayPlayer(lang)}  ${ev.minute}'",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Match Details Info Rows
                        item {
                            Text(strings.details, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        item {
                            InfoDetailCard(strings.competition, league.displayName(lang), clickable = true) { onLeagueClick(league.id) }
                        }
                        item { InfoDetailCard(strings.round, match.displayRound(lang)) }
                        item { InfoDetailCard(strings.stadium, matchSummary?.venue ?: match.displayStadium(lang)) }
                        item { InfoDetailCard(strings.referee, matchSummary?.referee ?: match.displayReferee(lang)) }
                        if (matchSummary?.attendance != null) {
                            item { InfoDetailCard(strings.attendance, String.format(java.util.Locale.US, "%,d", matchSummary.attendance)) }
                        }
                        item { InfoDetailCard(strings.time, formatTime(match.hour24, match.minute)) }
                        item { InfoDetailCard(strings.date, match.dateLabel) }

                        item {
                            Spacer(Modifier.height(4.dp))
                            Text(strings.channelsAndCommentators, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        items(match.channels) { (channel, commentator) ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(channel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    Text(commentator, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        // Real Head-to-Head History
                        val h2h = matchSummary?.headToHead.orEmpty()
                        if (h2h.isNotEmpty()) {
                            item {
                                Spacer(Modifier.height(4.dp))
                                Text(strings.headToHead, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        h2h.forEachIndexed { idx, h ->
                                            H2HRowItem(h)
                                            if (idx < h2h.lastIndex) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(1.dp)
                                                        .background(MaterialTheme.colorScheme.outlineVariant)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Last 5 Matches (prefers real ESPN form strings when present)
                        item {
                            Spacer(Modifier.height(4.dp))
                            Text(strings.lastFiveMatches, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            val hForm = matchSummary?.homeForm?.takeIf { it.isNotEmpty() } ?: home.lastFive
                            val aForm = matchSummary?.awayForm?.takeIf { it.isNotEmpty() } ?: away.lastFive
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FormResultRow(hForm)
                                    FormResultRow(aForm)
                                }
                            }
                        }

                        // Fan Comments (controlled by Settings -> View Comments)
                        if (settings.viewComments) {
                            item {
                                Spacer(Modifier.height(6.dp))
                                Text(strings.fanComments, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = commentDraft,
                                        onValueChange = { commentDraft = it },
                                        placeholder = { Text(strings.addCommentHint, fontSize = 13.sp) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    IconButton(
                                        onClick = {
                                            if (commentDraft.isNotBlank()) {
                                                onAddComment(commentDraft)
                                                commentDraft = ""
                                            }
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = strings.send, tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                            items(comments.filter { it.matchId == match.id }, key = { it.id }) { cm ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(cm.author, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                            Text(if (lang == com.example.data.AppLanguage.AR) cm.timeAgoAr else cm.timeAgoEn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(if (lang == com.example.data.AppLanguage.AR) cm.textAr else cm.textEn, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        if (isLoadingSummary) {
                            item {
                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth().height(2.5.dp),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        val stats = matchSummary?.stats.orEmpty()
                        if (stats.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    title = strings.statsEmptyTitle,
                                    subtitle = strings.statsEmptySubtitle
                                )
                            }
                        } else {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        stats.forEach { st ->
                                            MatchStatComparisonRow(
                                                stat = st,
                                                language = lang,
                                                homeColor = MaterialTheme.colorScheme.primary,
                                                awayColor = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        val commentaryItems = matchSummary?.commentary.orEmpty()
                        if (commentaryItems.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    title = strings.playByPlay,
                                    subtitle = strings.commentaryEmpty
                                )
                            }
                        } else {
                            items(commentaryItems) { item ->
                                CommentaryRowCard(item)
                            }
                        }
                    }

                    3 -> {
                        // Probable / Confirmed Lineups Pitch
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainer)
                                    .padding(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (lineupShowHome) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        .clickable { lineupShowHome = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        home.displayShortName(lang),
                                        fontWeight = FontWeight.Bold,
                                        color = if (lineupShowHome) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (!lineupShowHome) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        .clickable { lineupShowHome = false },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        away.displayShortName(lang),
                                        fontWeight = FontWeight.Bold,
                                        color = if (!lineupShowHome) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        item {
                            val activeTeam = if (lineupShowHome) home else away
                            val lineup = if (lineupShowHome) {
                                matchSummary?.homeLineup?.takeIf { it.isNotEmpty() } ?: match.homeLineup
                            } else {
                                matchSummary?.awayLineup?.takeIf { it.isNotEmpty() } ?: match.awayLineup
                            }
                            val formation = if (lineupShowHome) {
                                matchSummary?.homeFormation ?: match.homeFormation
                            } else {
                                matchSummary?.awayFormation ?: match.awayFormation
                            }
                            if (lineup.isEmpty()) {
                                EmptyStateCard(
                                    title = strings.probableLineups,
                                    subtitle = if (lang == com.example.data.AppLanguage.AR) "التشكيلة الرسمية ستظهر فور صدورها" else "Official lineup will appear once confirmed"
                                )
                            } else {
                                FootballPitchView(
                                    players = lineup,
                                    formationLabel = formation,
                                    showPositionMode = showPositionMode,
                                    modeLabel = if (showPositionMode) strings.byPosition else strings.byNumber,
                                    language = lang,
                                    teamColor = if (activeTeam.primaryColor == Color.White) activeTeam.accentColor else activeTeam.primaryColor,
                                    onToggleMode = { showPositionMode = !showPositionMode },
                                    onPlayerClick = onPlayerClick,
                                    teamHint = activeTeam.nameEn
                                )
                            }
                        }
                        item {
                            val coach = if (lineupShowHome) home.displayCoach(lang) else away.displayCoach(lang)
                            Text(strings.coach, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val coachEn = if (lineupShowHome) home.coachEn else away.coachEn
                                    PlayerAvatar(
                                        headshotUrl = null,
                                        contentDescription = coach,
                                        playerName = coachEn.ifBlank { coach },
                                        size = 42.dp
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(coach, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        val subsList = if (lineupShowHome) matchSummary?.homeSubs.orEmpty() else matchSummary?.awaySubs.orEmpty()
                        if (subsList.isNotEmpty()) {
                            item {
                                Spacer(Modifier.height(6.dp))
                                Text(strings.substitutes, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                                ) {
                                    val activeTeamName = if (lineupShowHome) home.nameEn else away.nameEn
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        subsList.forEach { sub ->
                                            SubPlayerRow(sub, teamHint = activeTeamName)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    4 -> {
                        val rows = liveStandings.orEmpty()
                        if (rows.isEmpty()) {
                            item(key = "empty_match_standings") {
                                EmptyStateCard(
                                    title = strings.standings,
                                    subtitle = if (lang == AppLanguage.AR) "لا يوجد ترتيب مباشر متاح حالياً" else "No live standings available right now"
                                )
                            }
                        } else {
                            item { StandingsTableHeader(strings) }
                            items(rows, key = { "${it.rank}_${it.teamId}" }) { row ->
                                StandingTableRowItem(
                                    row = row,
                                    language = lang,
                                    highlight = row.teamId == match.homeTeamId || row.teamId == match.awayTeamId,
                                    onClick = { onTeamClick(row.teamId) }
                                )
                            }
                        }
                    }

                    5 -> {
                        val scorers = liveLeaders?.scorers.orEmpty()
                        if (scorers.isEmpty()) {
                            item(key = "empty_match_scorers") {
                                EmptyStateCard(
                                    title = strings.scorers,
                                    subtitle = if (lang == AppLanguage.AR) "لا توجد إحصاءات هدافين مباشرة متاحة حالياً" else "No live scorers data available right now"
                                )
                            }
                        }
                        items(scorers, key = { "msc_${it.rank}_${it.nameEn}" }) { sc ->
                            val team = SportsRepository.teamById(sc.teamId)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = sc.espnAthleteId != null || sc.playerId != null) {
                                        if (sc.espnAthleteId != null) {
                                            selectedScorerPlayer = LiveRosterPlayer(
                                                id = sc.espnAthleteId,
                                                name = sc.displayName(lang),
                                                number = 0,
                                                position = strings.attackers,
                                                positionGroup = PlayerPositionGroup.ATTACKER,
                                                age = null,
                                                nationality = "",
                                                headshotUrl = sc.headshotUrl
                                            ) to sc.teamId
                                        } else {
                                            sc.playerId?.let(onPlayerClick)
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(sc.rank.toString(), fontFamily = DisplayLatinFontFamily, fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp))
                                    PlayerAvatar(
                                        headshotUrl = sc.headshotUrl,
                                        contentDescription = sc.displayName(lang),
                                        playerName = sc.nameEn,
                                        teamHint = team.nameEn,
                                        size = 42.dp
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(sc.displayName(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            TeamCrest(team = team, size = 16.dp)
                                            Text(team.displayShortName(lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer)
                                            .padding(horizontal = 12.dp, vertical = 5.dp)
                                    ) {
                                        Text(sc.value.toString(), fontFamily = DisplayLatinFontFamily, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }

    selectedScorerPlayer?.let { (lp, tId) ->
        LivePlayerStatsBottomSheet(
            player = lp,
            team = SportsRepository.teamById(tId),
            leagueSlug = league.espnSlug,
            settings = settings,
            strings = strings,
            onDismiss = { selectedScorerPlayer = null }
        )
    }
}

@Composable
private fun InfoDetailCard(
    label: String,
    value: String,
    clickable: Boolean = false,
    onClick: () -> Unit = {}
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .let { if (clickable) it.clickable(onClick = onClick) else it }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(116.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Start
            )
            if (clickable) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun MatchStatComparisonRow(
    stat: MatchStatItem,
    language: com.example.data.AppLanguage,
    homeColor: Color,
    awayColor: Color
) {
    val total = (stat.homeValue + stat.awayValue).coerceAtLeast(1f)
    val homeFrac = (stat.homeValue / total).coerceIn(0.05f, 0.95f)
    val awayFrac = 1f - homeFrac

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stat.homeDisplay,
                fontFamily = DisplayLatinFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.5.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stat.displayLabel(language),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stat.awayDisplay,
                fontFamily = DisplayLatinFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.5.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(if (stat.homeValue + stat.awayValue == 0f) 0.5f else homeFrac)
                    .height(7.dp)
                    .clip(CircleShape)
                    .background(if (stat.homeValue >= stat.awayValue) homeColor else homeColor.copy(alpha = 0.45f))
            )
            Box(
                modifier = Modifier
                    .weight(if (stat.homeValue + stat.awayValue == 0f) 0.5f else awayFrac)
                    .height(7.dp)
                    .clip(CircleShape)
                    .background(if (stat.awayValue > stat.homeValue) awayColor else awayColor.copy(alpha = 0.45f))
            )
        }
    }
}
