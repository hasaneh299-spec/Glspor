package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.Match
import com.example.data.MatchStatus
import com.example.data.NewsArticle
import com.example.data.SportsRepository
import com.example.data.matchesNormalizedQuery
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.LiveCoral

@Composable
fun MiniLiveScoreBar(
    match: Match,
    language: AppLanguage,
    strings: AppStrings,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val home = SportsRepository.teamById(match.homeTeamId)
    val away = SportsRepository.teamById(match.awayTeamId)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF0A2536), Color(0xFF0D4454), Color(0xFF0FA391))
                )
            )
            .clickable(onClick = onTap)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(LiveCoral)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                AnimatedLivePulseDot(size = 5.dp, color = Color.White)
                Text(
                    text = if (match.status == MatchStatus.HALFTIME) strings.halftime else "${match.liveMinute}'",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
            TeamCrest(team = home, size = 22.dp)
            Text(
                text = home.displayShortName(language),
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${match.homeScore ?: 0} - ${match.awayScore ?: 0}",
                fontFamily = DisplayLatinFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = Color(0xFFFFD166)
            )
            Text(
                text = away.displayShortName(language),
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            TeamCrest(team = away, size = 22.dp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchSheet(
    matches: List<Match>,
    news: List<NewsArticle>,
    language: AppLanguage,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onMatchClick: (String) -> Unit,
    onTeamClick: (String) -> Unit,
    onLeagueClick: (String) -> Unit,
    onArticleClick: (NewsArticle) -> Unit = {}
) {
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()

    val matchedLeagues = remember(q) {
        if (q.isEmpty()) SportsRepository.leagues.take(5)
        else SportsRepository.leagues.filter {
            matchesNormalizedQuery(q, it.nameAr, it.nameEn, it.countryAr, it.countryEn)
        }
    }
    val matchedTeams = remember(q, matches) {
        val pool = SportsRepository.allKnownTeams()
        if (q.isEmpty()) pool.take(6)
        else pool.filter {
            matchesNormalizedQuery(q, it.nameAr, it.nameEn, it.shortNameAr, it.shortNameEn)
        }.take(8)
    }
    val matchedMatches = remember(q, matches) {
        if (q.isEmpty()) matches.filter { it.status == MatchStatus.LIVE || it.status == MatchStatus.HALFTIME }.take(4)
        else matches.filter { m ->
            val h = SportsRepository.teamById(m.homeTeamId)
            val a = SportsRepository.teamById(m.awayTeamId)
            val l = SportsRepository.leagueById(m.leagueId)
            matchesNormalizedQuery(q, h.nameAr, h.nameEn, a.nameAr, a.nameEn, l.nameAr, l.nameEn)
        }.take(6)
    }
    val matchedNews = remember(q, news) {
        if (q.isEmpty()) emptyList()
        else news.filter {
            matchesNormalizedQuery(q, it.titleAr, it.titleEn, it.summaryAr, it.summaryEn)
        }.take(4)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
                .heightIn(min = 320.dp, max = 560.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = strings.globalSearchTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.searchHint) },
                singleLine = true,
                shape = CircleShape,
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (matchedLeagues.isNotEmpty()) {
                    item {
                        SearchSectionLabel(strings.competition)
                    }
                    items(matchedLeagues, key = { "lg_${it.id}" }) { lg ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onDismiss()
                                    onLeagueClick(lg.id)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LeagueBadge(league = lg, size = 28.dp)
                                Spacer(Modifier.width(12.dp))
                                Text(lg.displayName(language), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(lg.displayCountry(language), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                if (matchedTeams.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(4.dp))
                        SearchSectionLabel(strings.teams)
                    }
                    items(matchedTeams, key = { "tm_${it.id}" }) { team ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onDismiss()
                                    onTeamClick(team.id)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TeamCrest(team = team, size = 28.dp)
                                Spacer(Modifier.width(12.dp))
                                Text(team.displayName(language), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(team.displayCountry(language), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                if (matchedMatches.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(4.dp))
                        SearchSectionLabel(strings.matches)
                    }
                    items(matchedMatches, key = { "m_${it.id}" }) { m ->
                        val h = SportsRepository.teamById(m.homeTeamId)
                        val a = SportsRepository.teamById(m.awayTeamId)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                                .clickable {
                                    onDismiss()
                                    onMatchClick(m.id)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.SportsSoccer, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Text("${h.displayShortName(language)} vs ${a.displayShortName(language)}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (m.status == MatchStatus.LIVE || m.status == MatchStatus.FINISHED) {
                                    Text("${m.homeScore ?: 0} - ${m.awayScore ?: 0}", fontFamily = DisplayLatinFontFamily, fontWeight = FontWeight.ExtraBold, color = if (m.status == MatchStatus.LIVE) LiveCoral else MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }

                if (matchedNews.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(4.dp))
                        SearchSectionLabel(strings.news)
                    }
                    items(matchedNews, key = { "nw_${it.id}" }) { art ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onDismiss()
                                    onArticleClick(art)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(art.displayTitle(language), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(art.displayTime(language), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchSectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
    )
}
