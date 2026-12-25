package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.LivePlayerStats
import com.example.data.LiveSportsApi
import com.example.data.Player
import com.example.data.PlayerPhotoResolver
import com.example.data.SportsRepository
import com.example.data.UserSettings
import com.example.ui.components.LeagueBadge
import com.example.ui.components.TeamCrest
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.GoldStar
import com.example.ui.theme.LiveCoral
import com.example.ui.theme.RankBlue
import com.example.ui.theme.WinGreen

@Composable
fun PlayerDetailScreen(
    player: Player,
    headshotUrl: String? = null,
    espnAthleteId: String? = null,
    settings: UserSettings,
    strings: AppStrings,
    onBack: () -> Unit,
    onTogglePlayerAlert: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val lang = settings.language
    val team = SportsRepository.teamById(player.teamId)
    val teamLeague = SportsRepository.leagueById(team.leagueId)
    var liveStats by remember(espnAthleteId) { mutableStateOf<LivePlayerStats?>(null) }
    var isLoadingStats by remember(espnAthleteId) { mutableStateOf(false) }
    var resolvedPhotoUrl by remember(player.nameEn) { mutableStateOf(PlayerPhotoResolver.getCachedUrl(player.nameEn)) }
    var primaryPhotoFailed by remember(headshotUrl, player.nameEn) { mutableStateOf(false) }
    var resolvedPhotoFailed by remember(resolvedPhotoUrl) { mutableStateOf(false) }

    LaunchedEffect(player.nameEn, team.nameEn, headshotUrl, primaryPhotoFailed) {
        if (resolvedPhotoUrl == null && (headshotUrl.isNullOrBlank() || primaryPhotoFailed)) {
            val found = PlayerPhotoResolver.resolvePlayerPhoto(player.nameEn, team.nameEn)
            if (!found.isNullOrBlank()) {
                resolvedPhotoUrl = found
                resolvedPhotoFailed = false
            }
        }
    }

    LaunchedEffect(espnAthleteId, teamLeague.espnSlug) {
        if (!espnAthleteId.isNullOrBlank() && espnAthleteId.all(Char::isDigit)) {
            isLoadingStats = true
            try {
                liveStats = LiveSportsApi.fetchPlayerLiveStats(teamLeague.espnSlug, espnAthleteId)
            } finally {
                isLoadingStats = false
            }
        }
    }
    val ucl = SportsRepository.leagueById("ucl")
    val isAlerted = settings.alertedPlayerIds.contains(player.id)
    var selectedComp by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                // Hero Player Banner matching Vinicius / Nico Williams screenshot
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.surface,
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                    )
                                )
                            )
                    ) {
                        val activeHeroPhoto = when {
                            !resolvedPhotoUrl.isNullOrBlank() && !resolvedPhotoFailed -> resolvedPhotoUrl
                            !headshotUrl.isNullOrBlank() && !primaryPhotoFailed -> headshotUrl
                            else -> null
                        }
                        if (!activeHeroPhoto.isNullOrBlank()) {
                            val usingResolved = activeHeroPhoto == resolvedPhotoUrl
                            SubcomposeAsyncImage(
                                model = remember(activeHeroPhoto) {
                                    PlayerPhotoResolver.buildPlayerImageRequest(context, activeHeroPhoto)
                                },
                                contentDescription = player.displayName(lang),
                                contentScale = ContentScale.Crop,
                                alignment = Alignment.TopCenter,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(width = 185.dp, height = 220.dp)
                                    .clip(RoundedCornerShape(topStart = 28.dp)),
                                onError = {
                                    if (usingResolved) resolvedPhotoFailed = true
                                    else primaryPhotoFailed = true
                                },
                                error = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        TeamCrest(team = team, size = 84.dp)
                                    }
                                }
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(width = 185.dp, height = 220.dp)
                                    .clip(RoundedCornerShape(topStart = 28.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                                contentAlignment = Alignment.Center
                            ) {
                                TeamCrest(team = team, size = 84.dp)
                            }
                        }

                        // Top action bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                            }
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "${player.displayName(lang)} (${team.displayShortName(lang)}) - ${player.marketValue}")
                                }
                                context.startActivity(Intent.createChooser(intent, strings.appName))
                            }) {
                                Icon(Icons.Rounded.Share, contentDescription = "Share")
                            }
                            IconButton(onClick = { onTogglePlayerAlert(player.id) }) {
                                Icon(
                                    imageVector = if (isAlerted) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                                    contentDescription = strings.notifications,
                                    tint = if (isAlerted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Player Name & Club Info
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 18.dp, bottom = 22.dp, end = 170.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        player.number.toString(),
                                        color = Color.White,
                                        fontFamily = DisplayLatinFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    )
                                }
                                TeamCrest(team = team, size = 28.dp)
                                Text(player.nationalityFlag, fontSize = 20.sp)
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = player.displayName(lang),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = team.displayName(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${strings.marketValue}: ${player.marketValue}",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // 4 Attribute Cards Row (Position, Age, Weight, Height)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AttrCard(player.displayRole(lang), strings.position, Modifier.weight(1.2f))
                        AttrCard("${player.age}", strings.age, Modifier.weight(0.9f))
                        AttrCard("${player.weightKg} kg", strings.weight, Modifier.weight(0.95f))
                        AttrCard("${player.heightCm} cm", strings.height, Modifier.weight(0.95f))
                    }
                }

                // Live Statistics Section (No fake numbers)
                item {
                    Text(
                        text = if (lang == AppLanguage.AR) "● إحصاءات اللاعب المباشرة" else "● Live Player Statistics",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                    ) {
                        when {
                            isLoadingStats -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = if (lang == AppLanguage.AR) "جاري تحميل الإحصاءات المباشرة..." else "Loading live stats...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            liveStats != null -> {
                                val s = liveStats!!
                                val tiles = buildList<Triple<String, String, Color>> {
                                    s.appearances?.let { add(Triple(it.toString(), strings.appearances, MaterialTheme.colorScheme.onSurface)) }
                                    s.starts?.let { add(Triple(it.toString(), if (lang == AppLanguage.AR) "أساسي" else "Starts", MaterialTheme.colorScheme.onSurface)) }
                                    s.minutes?.let { add(Triple("$it'", if (lang == AppLanguage.AR) "دقائق" else "Minutes", MaterialTheme.colorScheme.primary)) }
                                    s.goals?.let { add(Triple(it.toString(), strings.goals, WinGreen)) }
                                    s.assists?.let { add(Triple(it.toString(), strings.assists, RankBlue)) }
                                    s.shots?.let { add(Triple(it.toString(), if (lang == AppLanguage.AR) "تسديدات" else "Shots", MaterialTheme.colorScheme.onSurface)) }
                                    s.shotsOnTarget?.let { add(Triple(it.toString(), if (lang == AppLanguage.AR) "على المرمى" else "On Target", WinGreen)) }
                                    s.saves?.let { add(Triple(it.toString(), if (lang == AppLanguage.AR) "تصديات" else "Saves", RankBlue)) }
                                    s.cleanSheets?.let { add(Triple(it.toString(), strings.cleanSheets, WinGreen)) }
                                    s.goalsConceded?.let { add(Triple(it.toString(), strings.goalsConceded, LiveCoral)) }
                                    s.yellowCards?.let { add(Triple(it.toString(), strings.yellowCards, GoldStar)) }
                                    s.redCards?.let { add(Triple(it.toString(), strings.redCards, LiveCoral)) }
                                    s.foulsCommitted?.let { add(Triple(it.toString(), if (lang == AppLanguage.AR) "أخطاء" else "Fouls", MaterialTheme.colorScheme.onSurface)) }
                                    s.passPct?.let { add(Triple("$it%", if (lang == AppLanguage.AR) "دقة التمرير" else "Pass %", WinGreen)) }
                                    s.extraStats.forEach { (label, v) ->
                                        add(Triple(v, label, MaterialTheme.colorScheme.onSurface))
                                    }
                                }
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                    tiles.chunked(3).forEach { rowItems ->
                                        Row(Modifier.fillMaxWidth()) {
                                            rowItems.forEach { (v, lbl, clr) ->
                                                PlayerStatCell(v, lbl, clr, Modifier.weight(1f))
                                            }
                                            repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                                        }
                                    }
                                }
                            }
                            else -> {
                                Text(
                                    text = if (lang == AppLanguage.AR)
                                        "لا توجد إحصاءات مباشرة متاحة حالياً لهذا اللاعب. افتح الفريق أو قائمة الهدافين لتحديث البيانات المباشرة."
                                    else
                                        "No live stats available for this player right now. Open their team or league leaders to load live data.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(20.dp)
                                )
                            }
                        }
                    }
                }

                // Transfers Section
                item {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = strings.transfers,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (lang == AppLanguage.AR) "من ${player.transferFromAr}" else "From ${player.transferFromEn}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${player.transferDate} • ${player.contractUntil}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TeamCrest(team = team, size = 28.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = player.transferFee,
                                fontFamily = DisplayLatinFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AttrCard(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(2.dp))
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
private fun PlayerStatCell(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Text(
            text = value,
            fontFamily = DisplayLatinFontFamily,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
