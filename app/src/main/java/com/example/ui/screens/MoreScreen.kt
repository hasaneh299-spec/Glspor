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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.Match
import com.example.data.MatchStatus
import com.example.data.SortMatchesMode
import com.example.data.SportsRepository
import com.example.data.UserSettings
import com.example.ui.components.BalaShootLogo
import com.example.ui.components.TeamCrest
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.IndigoSecondary
import com.example.ui.theme.LiveCoral
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.WinGreen
import androidx.compose.ui.graphics.Brush

@Composable
fun MoreScreen(
    settings: UserSettings,
    strings: AppStrings,
    onOpenTransfers: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenNotifications: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onViewCommentsChange: (Boolean) -> Unit,
    onUse24HourChange: (Boolean) -> Unit,
    onSortModeChange: (SortMatchesMode) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onAutoLiveRefreshChange: (Boolean) -> Unit = {},
    loadedMatchesCount: Int = 0,
    matches: List<Match> = emptyList(),
    onMatchClick: (String) -> Unit = {},
    onOpenSavedNews: () -> Unit = {}
) {
    var showProfileDialog by remember { mutableStateOf(false) }
    var showLangDialog by remember { mutableStateOf(false) }
    var showTimeDialog by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }
    var showFontDialog by remember { mutableStateOf(false) }
    var showPredictionsDialog by remember { mutableStateOf(false) }
    val unreadCount = settings.alertInbox.count { !it.isRead }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 700.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Fan Profile Header Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = settings.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${loadedMatchesCount} ${strings.matches} • ${if (settings.autoLiveRefresh) (if (settings.language == AppLanguage.AR) "تحديث تلقائي" else "Auto Live") else strings.appName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clickable { showProfileDialog = true }
                                    .testTag("more_edit_profile_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (settings.language == AppLanguage.AR) "تعديل" else "Edit", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.72f))
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            FanStatMiniTile(
                                value = settings.favoriteTeamIds.size.toString(),
                                label = strings.favorites,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("more_favorites_stat_tile"),
                                onClick = onOpenFavorites
                            )
                            FanStatMiniTile(
                                value = settings.alertedMatchIds.size.toString(),
                                label = if (settings.language == AppLanguage.AR) "التنبيهات" else "Alerts",
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("more_alerts_stat_tile"),
                                onClick = onOpenNotifications
                            )
                            FanStatMiniTile(
                                value = settings.predictions.size.toString(),
                                label = if (settings.language == AppLanguage.AR) "التوقعات" else "Predictions",
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("more_predictions_stat_tile"),
                                onClick = { showPredictionsDialog = true }
                            )
                            FanStatMiniTile(
                                value = settings.bookmarkedArticleIds.size.toString(),
                                label = strings.savedNews,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("more_saved_news_stat_tile"),
                                onClick = onOpenSavedNews
                            )
                        }
                    }
                }
            }

            // Dual Signature Action Pills: Transfers (Teal) + Favorites (Purple)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = TealPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOpenTransfers)
                            .testTag("more_transfers_pill")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(strings.transfers, color = Color.White, fontWeight = FontWeight.Bold)
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = Color.White)
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = IndigoSecondary,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOpenFavorites)
                            .testTag("more_favorites_pill")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(strings.favorites, color = Color.White, fontWeight = FontWeight.Bold)
                            Icon(Icons.Rounded.StarOutline, contentDescription = null, tint = Color.White)
                        }
                    }
                }
            }

            // Settings Heading
            item {
                Text(
                    text = strings.settings,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp, start = 4.dp, end = 4.dp)
                )
            }

            item {
                SettingsRowCard(
                    icon = Icons.Rounded.Language,
                    title = strings.language,
                    subtitle = if (settings.language == AppLanguage.AR) strings.arabic else strings.english,
                    onClick = { showLangDialog = true }
                )
            }
            item {
                SettingsSwitchCard(
                    icon = Icons.Rounded.DarkMode,
                    title = strings.darkMode,
                    checked = settings.darkMode,
                    onCheckedChange = onDarkModeChange,
                    tag = "setting_dark_mode_switch"
                )
            }
            item {
                SettingsSwitchCard(
                    icon = Icons.Rounded.ChatBubbleOutline,
                    title = strings.viewComments,
                    checked = settings.viewComments,
                    onCheckedChange = onViewCommentsChange,
                    tag = "setting_comments_switch"
                )
            }
            item {
                SettingsSwitchCard(
                    icon = Icons.Rounded.Sync,
                    title = strings.autoLiveRefresh,
                    checked = settings.autoLiveRefresh,
                    onCheckedChange = onAutoLiveRefreshChange,
                    tag = "setting_auto_refresh_switch"
                )
            }
            item {
                SettingsRowCard(
                    icon = Icons.Rounded.NotificationsActive,
                    title = strings.notifications,
                    subtitle = if (unreadCount > 0) "$unreadCount" else null,
                    badgeColor = if (unreadCount > 0) LiveCoral else null,
                    onClick = onOpenNotifications,
                    tag = "more_notifications_row"
                )
            }
            item {
                SettingsRowCard(
                    icon = Icons.Rounded.AccessTime,
                    title = strings.matchTimes,
                    subtitle = if (settings.use24HourTime) strings.hour24 else strings.hour12,
                    onClick = { showTimeDialog = true }
                )
            }
            item {
                val sortLabel = when (settings.sortMode) {
                    SortMatchesMode.BY_LEAGUE -> strings.byLeague
                    SortMatchesMode.BY_TIME -> strings.byTime
                    SortMatchesMode.FAVORITES_FIRST -> strings.favoritesFirst
                }
                SettingsRowCard(
                    icon = Icons.Rounded.Sort,
                    title = strings.sortMatchesBy,
                    subtitle = sortLabel,
                    onClick = { showSortDialog = true }
                )
            }
            item {
                val fontLabel = when {
                    settings.fontScale < 0.95f -> strings.small
                    settings.fontScale > 1.05f -> strings.large
                    else -> strings.normal
                }
                SettingsRowCard(
                    icon = Icons.Rounded.FormatSize,
                    title = strings.fontSize,
                    subtitle = fontLabel,
                    onClick = { showFontDialog = true }
                )
            }
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0A2536), Color(0xFF0D4454), Color(0xFF0FA391))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            BalaShootLogo(size = 44.dp)
                            Column {
                                Text(
                                    text = strings.appName,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = strings.createdBy,
                                    color = Color.White.copy(alpha = 0.85f),
                                    style = MaterialTheme.typography.labelSmall,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BrandStatBadge(
                                value = loadedMatchesCount.toString(),
                                label = strings.matches,
                                modifier = Modifier.weight(1f)
                            )
                            BrandStatBadge(
                                value = settings.bookmarkedArticleIds.size.toString(),
                                label = strings.savedNews,
                                modifier = Modifier.weight(1f)
                            )
                            BrandStatBadge(
                                value = settings.favoriteTeamIds.size.toString(),
                                label = strings.favorites,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showProfileDialog) {
        var nameInput by remember { mutableStateOf(settings.displayName) }
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text(strings.editProfile, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text(strings.fanName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDisplayNameChange(nameInput)
                        showProfileDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showProfileDialog = false }) { Text(strings.cancel) } }
        )
    }

    if (showLangDialog) {
        OptionPickerDialog(
            title = strings.language,
            options = listOf(AppLanguage.AR to strings.arabic, AppLanguage.EN to strings.english),
            selected = settings.language,
            onSelect = { onLanguageChange(it); showLangDialog = false },
            onDismiss = { showLangDialog = false },
            cancelLabel = strings.cancel
        )
    }
    if (showTimeDialog) {
        OptionPickerDialog(
            title = strings.matchTimes,
            options = listOf(true to strings.hour24, false to strings.hour12),
            selected = settings.use24HourTime,
            onSelect = { onUse24HourChange(it); showTimeDialog = false },
            onDismiss = { showTimeDialog = false },
            cancelLabel = strings.cancel
        )
    }
    if (showSortDialog) {
        OptionPickerDialog(
            title = strings.sortMatchesBy,
            options = listOf(
                SortMatchesMode.BY_LEAGUE to strings.byLeague,
                SortMatchesMode.BY_TIME to strings.byTime,
                SortMatchesMode.FAVORITES_FIRST to strings.favoritesFirst
            ),
            selected = settings.sortMode,
            onSelect = { onSortModeChange(it); showSortDialog = false },
            onDismiss = { showSortDialog = false },
            cancelLabel = strings.cancel
        )
    }
    if (showFontDialog) {
        OptionPickerDialog(
            title = strings.fontSize,
            options = listOf(0.92f to strings.small, 1.0f to strings.normal, 1.12f to strings.large),
            selected = settings.fontScale,
            onSelect = { onFontScaleChange(it); showFontDialog = false },
            onDismiss = { showFontDialog = false },
            cancelLabel = strings.cancel
        )
    }

    if (showPredictionsDialog) {
        val isAr = settings.language == AppLanguage.AR
        val predictionsList = remember(settings.predictions) { settings.predictions.values.toList() }
        val scoringSummary = remember(predictionsList, matches) {
            var finished = 0
            var exact = 0
            var outcome = 0
            predictionsList.forEach { pred ->
                val m = matches.find { it.id == pred.matchId }
                    ?: SportsRepository.matches.find { it.id == pred.matchId }
                if (m != null && m.status == MatchStatus.FINISHED && m.homeScore != null && m.awayScore != null) {
                    finished++
                    if (m.homeScore == pred.homeGoals && m.awayScore == pred.awayGoals) {
                        exact++
                    } else if ((m.homeScore - m.awayScore).compareTo(0) == (pred.homeGoals - pred.awayGoals).compareTo(0)) {
                        outcome++
                    }
                }
            }
            val pts = exact * 3 + outcome
            val acc = if (finished > 0) ((exact + outcome) * 100) / finished else 0
            Triple(pts, exact, acc)
        }
        val totalPoints = scoringSummary.first
        val exactHits = scoringSummary.second
        val accuracyPct = scoringSummary.third
        AlertDialog(
            onDismissRequest = { showPredictionsDialog = false },
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isAr) "توقعاتي (${predictionsList.size})" else "My Predictions (${predictionsList.size})",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (isAr) "$totalPoints نقطة" else "$totalPoints pts",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    if (predictionsList.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .padding(vertical = 6.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$exactHits", fontFamily = DisplayLatinFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = WinGreen)
                                Text(if (isAr) "مطابق (+3)" else "Exact (+3)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$accuracyPct%", fontFamily = DisplayLatinFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = TealPrimary)
                                Text(if (isAr) "الدقة" else "Accuracy", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$totalPoints", fontFamily = DisplayLatinFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                                Text(if (isAr) "النقاط" else "Points", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            },
            text = {
                if (predictionsList.isEmpty()) {
                    Text(
                        text = if (isAr) {
                            "لم تقم بتسجيل أي توقع بعد. افتح أي مباراة وتوقع النتيجة الدقيقة لتظهر هنا."
                        } else {
                            "No predictions saved yet. Open any match and submit an exact score prediction to track it here."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(predictionsList, key = { it.matchId }) { pred ->
                            val match = matches.find { it.id == pred.matchId }
                                ?: SportsRepository.matches.find { it.id == pred.matchId }
                            val homeTeam = match?.let { SportsRepository.teamById(it.homeTeamId) }
                            val awayTeam = match?.let { SportsRepository.teamById(it.awayTeamId) }
                            val isExactHit = match != null &&
                                match.status == MatchStatus.FINISHED &&
                                match.homeScore == pred.homeGoals &&
                                match.awayScore == pred.awayGoals
                            val isOutcomeHit = match != null &&
                                match.status == MatchStatus.FINISHED &&
                                !isExactHit &&
                                match.homeScore != null && match.awayScore != null &&
                                (match.homeScore - match.awayScore).compareTo(0) ==
                                (pred.homeGoals - pred.awayGoals).compareTo(0)

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(
                                        1.dp,
                                        if (isExactHit) WinGreen.copy(alpha = 0.6f)
                                        else MaterialTheme.colorScheme.outlineVariant,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable(enabled = match != null) {
                                        showPredictionsDialog = false
                                        onMatchClick(pred.matchId)
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (match != null && homeTeam != null && awayTeam != null) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            TeamCrest(homeTeam, size = 24.dp)
                                            Text(
                                                text = homeTeam.displayName(settings.language),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "${pred.homeGoals} - ${pred.awayGoals}",
                                                fontFamily = DisplayLatinFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = awayTeam.displayName(settings.language),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.End,
                                                modifier = Modifier.weight(1f)
                                            )
                                            TeamCrest(awayTeam, size = 24.dp)
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            val actualText = if (match.homeScore != null && match.awayScore != null) {
                                                val prefix = when (match.status) {
                                                    MatchStatus.LIVE -> if (isAr) "مباشر" else "LIVE"
                                                    MatchStatus.HALFTIME -> if (isAr) "شوط أول" else "HT"
                                                    MatchStatus.FINISHED -> if (isAr) "النهاية" else "FT"
                                                    MatchStatus.UPCOMING -> if (isAr) "النتيجة" else "Score"
                                                }
                                                "$prefix: ${match.homeScore} - ${match.awayScore}"
                                            } else {
                                                if (isAr) "لم تبدأ بعد" else "Upcoming"
                                            }
                                            Text(
                                                text = actualText,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (match.status == MatchStatus.LIVE || match.status == MatchStatus.HALFTIME) LiveCoral else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            val badgePair = when {
                                                isExactHit -> (if (isAr) "توقع مطابق" else "Exact Hit") to WinGreen
                                                isOutcomeHit -> (if (isAr) "نتيجة صحيحة" else "Right Result") to TealPrimary
                                                match.status == MatchStatus.FINISHED -> (if (isAr) "غير مطابق" else "Missed") to MaterialTheme.colorScheme.onSurfaceVariant
                                                else -> (if (isAr) "قيد الانتظار" else "Pending") to MaterialTheme.colorScheme.primary
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(badgePair.second.copy(alpha = 0.14f))
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = badgePair.first,
                                                    color = badgePair.second,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (isAr) "مباراة سابقة" else "Past match",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "${pred.homeGoals} - ${pred.awayGoals}",
                                                fontFamily = DisplayLatinFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPredictionsDialog = false }) {
                    Text(if (isAr) "إغلاق" else "Close")
                }
            }
        )
    }
}

@Composable
private fun SettingsRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    badgeColor: Color? = null,
    onClick: () -> Unit,
    tag: String = ""
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .let { if (tag.isNotEmpty()) it.testTag(tag) else it }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            if (subtitle != null) {
                if (badgeColor != null) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(badgeColor)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(subtitle, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.width(6.dp))
            }
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsSwitchCard(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .clickable { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.testTag(tag)
            )
        }
    }
}

@Composable
private fun <T> OptionPickerDialog(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
    cancelLabel: String
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                options.forEach { (value, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelect(value) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = value == selected, onClick = { onSelect(value) })
                        Spacer(Modifier.width(8.dp))
                        Text(label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(cancelLabel) } }
    )
}

@Composable
private fun BrandStatBadge(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .padding(vertical = 8.dp, horizontal = 4.dp)
    ) {
        Text(
            text = value,
            fontFamily = DisplayLatinFontFamily,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.85f),
            maxLines = 1
        )
    }
}

@Composable
private fun FanStatMiniTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val clickableModifier = if (onClick != null) {
        modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    } else {
        modifier
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = clickableModifier.padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Text(
            text = value,
            fontFamily = DisplayLatinFontFamily,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

