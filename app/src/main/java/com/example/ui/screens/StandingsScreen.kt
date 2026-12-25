package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.LeagueRegion
import com.example.data.SportsRepository
import com.example.data.matchesNormalizedQuery
import com.example.data.StandingRow
import com.example.data.UserSettings
import com.example.ui.components.BalaShootLogo
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LeagueBadge
import com.example.ui.components.TeamCrest
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.GoldStar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StandingsScreen(
    searchQuery: String,
    liveStandings: Map<String, List<StandingRow>> = emptyMap(),
    isLoadingStandings: Boolean = false,
    settings: UserSettings,
    strings: AppStrings,
    onSearchChange: (String) -> Unit,
    onToggleLeagueFav: (String) -> Unit,
    onLeagueClick: (String) -> Unit,
    onRefreshStandings: () -> Unit = {}
) {
    var showHidden by remember { mutableStateOf(false) }
    var selectedRegion by remember { mutableStateOf<LeagueRegion?>(null) }
    val lang = settings.language
    LaunchedEffect(Unit) {
        if (liveStandings.isEmpty()) onRefreshStandings()
    }

    val favLeagues = remember(settings.favoriteLeagueIds, settings.hiddenLeagueIds) {
        SportsRepository.leagues.filter { !settings.hiddenLeagueIds.contains(it.id) }
    }
    val hiddenLeagues = remember(settings.hiddenLeagueIds) {
        SportsRepository.leagues.filter { settings.hiddenLeagueIds.contains(it.id) }
    }

    val shown = remember(showHidden, favLeagues, hiddenLeagues, searchQuery, selectedRegion) {
        val base = if (showHidden) hiddenLeagues else favLeagues
        val byRegion = if (selectedRegion == null) base else base.filter { it.region == selectedRegion }
        if (searchQuery.isBlank()) byRegion else byRegion.filter {
            matchesNormalizedQuery(searchQuery, it.nameAr, it.nameEn, it.countryAr, it.countryEn)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Logo Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BalaShootLogo(size = 32.dp)
            Spacer(Modifier.width(10.dp))
            Text(
                text = strings.tabStandings,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onRefreshStandings,
                modifier = Modifier.testTag("standings_refresh_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = if (lang == AppLanguage.AR) "تحديث الترتيب" else "Refresh standings",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        if (isLoadingStandings) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(2.5.dp),
                color = MaterialTheme.colorScheme.primary
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Search Box
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text(strings.searchHint, style = MaterialTheme.typography.bodyMedium) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            // Segmented Toggle: Favorites / Hidden
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(4.dp)
            ) {
                SegmentedCountTab(
                    label = strings.favorites,
                    count = favLeagues.size,
                    selected = !showHidden,
                    iconTint = GoldStar,
                    filledStar = true,
                    onClick = { showHidden = false },
                    modifier = Modifier.weight(1f)
                )
                SegmentedCountTab(
                    label = strings.hidden,
                    count = hiddenLeagues.size,
                    selected = showHidden,
                    iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                    filledStar = false,
                    onClick = { showHidden = true },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(10.dp))

            // Regional Filter Chips
            val regionOptions = remember(lang) {
                listOf(
                    null to (if (lang == AppLanguage.AR) "الكل" else "All"),
                    LeagueRegion.ARAB_REGIONAL to (if (lang == AppLanguage.AR) "عربية وقارية" else "Arab & Regional"),
                    LeagueRegion.EUROPE to (if (lang == AppLanguage.AR) "أوروبا" else "Europe"),
                    LeagueRegion.CUPS to (if (lang == AppLanguage.AR) "الكؤوس" else "Cups"),
                    LeagueRegion.WORLD to (if (lang == AppLanguage.AR) "العالم" else "World")
                )
            }
            val baseForCounts = if (showHidden) hiddenLeagues else favLeagues
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(regionOptions, key = { it.first?.name ?: "ALL" }) { (region, label) ->
                    val count = if (region == null) baseForCounts.size else baseForCounts.count { it.region == region }
                    val isSelected = selectedRegion == region
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedRegion = region },
                        label = {
                            Text(
                                text = "$label ($count)",
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("standings_region_${region?.name?.lowercase() ?: "all"}")
                    )
                }
            }
        }

        PullToRefreshBox(
            isRefreshing = isLoadingStandings,
            onRefresh = onRefreshStandings,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                if (shown.isEmpty()) {
                    EmptyStateCard(
                        title = if (showHidden) strings.hidden else strings.favorites,
                        subtitle = strings.searchHint
                    )
                } else {
                    LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(shown, key = { it.id }) { league ->
                        val isHidden = settings.hiddenLeagueIds.contains(league.id)
                        val topThree = liveStandings[league.id].orEmpty().take(3)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                                .clickable { onLeagueClick(league.id) }
                                .testTag("standings_league_${league.id}")
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    LeagueBadge(league = league, size = 34.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = league.displayName(lang),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = league.displayCountry(lang),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onToggleLeagueFav(league.id) }) {
                                        Icon(
                                            imageVector = if (!isHidden) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                            contentDescription = strings.favorites,
                                            tint = if (!isHidden) GoldStar else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (topThree.isNotEmpty()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f))
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        topThree.forEach { row ->
                                            val club = SportsRepository.teamById(row.teamId)
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = row.rank.toString(),
                                                    fontFamily = DisplayLatinFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.width(18.dp)
                                                )
                                                TeamCrest(team = club, size = 20.dp)
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    text = club.displayShortName(lang),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Text(
                                                    text = "${row.points} ${strings.ptsCol}",
                                                    fontFamily = DisplayLatinFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.5.sp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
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
    }
}

@Composable
private fun SegmentedCountTab(
    label: String,
    count: Int,
    selected: Boolean,
    iconTint: Color,
    filledStar: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (filledStar) Icons.Rounded.Star else Icons.Rounded.StarOutline,
            contentDescription = null,
            tint = if (selected) GoldStar else iconTint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(if (selected) Color.White.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface)
                .padding(horizontal = 7.dp, vertical = 1.dp)
        ) {
            Text(
                text = count.toString(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
