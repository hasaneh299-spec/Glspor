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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.NewsArticle
import com.example.data.SportsRepository
import com.example.data.UserSettings
import com.example.ui.components.TeamCrest
import com.example.ui.components.TopBackHeader
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.GoldStar
import com.example.ui.theme.WinGreen

@Composable
fun TransfersScreen(
    settings: UserSettings,
    strings: AppStrings,
    newsArticles: List<NewsArticle> = emptyList(),
    onBack: () -> Unit,
    onTeamClick: (String) -> Unit,
    onArticleClick: (NewsArticle) -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val lang = settings.language
    var filter by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }

    val confirmedCount = remember { SportsRepository.transfers.count { it.isConfirmed } }
    val rumorCount = remember { SportsRepository.transfers.count { !it.isConfirmed } }
    val transferNews = remember(newsArticles, searchQuery) {
        val q = searchQuery.trim().lowercase()
        newsArticles.filter {
            val isTransfer = it.category == "transfers" ||
                it.titleEn.contains("transfer", ignoreCase = true) ||
                it.titleEn.contains("sign", ignoreCase = true) ||
                it.titleEn.contains("deal", ignoreCase = true) ||
                it.titleAr.contains("انتقال") || it.titleAr.contains("صفقة")
            val qOk = q.isEmpty() || it.titleAr.lowercase().contains(q) || it.titleEn.lowercase().contains(q)
            isTransfer && qOk
        }.take(6)
    }

    val items = remember(filter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        SportsRepository.transfers.filter { tr ->
            val fOk = when (filter) {
                "confirmed" -> tr.isConfirmed
                "rumors" -> !tr.isConfirmed
                else -> true
            }
            val from = SportsRepository.teamById(tr.fromTeamId)
            val to = SportsRepository.teamById(tr.toTeamId)
            val qOk = q.isEmpty() || tr.playerNameAr.lowercase().contains(q) || tr.playerNameEn.lowercase().contains(q) ||
                from.nameAr.lowercase().contains(q) || from.nameEn.lowercase().contains(q) ||
                to.nameAr.lowercase().contains(q) || to.nameEn.lowercase().contains(q)
            fOk && qOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column {
                TopBackHeader(title = strings.transfers, onBack = onBack)
                // Market KPI Summary Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TransferKpiPill(
                        value = confirmedCount.toString(),
                        label = strings.confirmed,
                        color = WinGreen,
                        modifier = Modifier.weight(1f)
                    )
                    TransferKpiPill(
                        value = rumorCount.toString(),
                        label = strings.rumors,
                        color = GoldStar,
                        modifier = Modifier.weight(1f)
                    )
                    TransferKpiPill(
                        value = transferNews.size.toString(),
                        label = if (lang == AppLanguage.AR) "أخبار السوق" else "Live News",
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(if (lang == AppLanguage.AR) "ابحث عن لاعب أو نادي..." else "Search player or club...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("all" to strings.all, "confirmed" to strings.confirmed, "rumors" to strings.rumors).forEach { (k, label) ->
                FilterChip(
                    selected = filter == k,
                    onClick = { filter = k },
                    label = { Text(label, fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items, key = { it.id }) { tr ->
                    val from = SportsRepository.teamById(tr.fromTeamId)
                    val to = SportsRepository.teamById(tr.toTeamId)
                    val badgeColor = if (tr.isConfirmed) WinGreen else GoldStar
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr.displayName(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(badgeColor.copy(alpha = 0.14f))
                                        .padding(horizontal = 10.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = if (tr.isConfirmed) strings.confirmed else strings.rumors,
                                        color = badgeColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable { onTeamClick(from.id) }
                                ) {
                                    TeamCrest(from, size = 30.dp)
                                    Spacer(Modifier.width(6.dp))
                                    Text(from.displayShortName(lang), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                }
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable { onTeamClick(to.id) }
                                ) {
                                    TeamCrest(to, size = 30.dp)
                                    Spacer(Modifier.width(6.dp))
                                    Text(to.displayShortName(lang), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                }
                                Text(
                                    text = tr.fee,
                                    fontFamily = DisplayLatinFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${tr.dateLabel} • ${tr.contractUntil}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (transferNews.isNotEmpty()) {
                    item(key = "live_transfer_news_header") {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (lang == AppLanguage.AR) "أحدث أخبار السوق المباشرة" else "Latest Live Transfer News",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(transferNews, key = { "tn_${it.id}" }) { article ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                                .clickable { onArticleClick(article) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (!article.imageUrl.isNullOrBlank()) {
                                    SubcomposeAsyncImage(
                                        model = ImageRequest.Builder(context).data(article.imageUrl).crossfade(true).build(),
                                        contentDescription = article.displayTitle(lang),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp))
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = article.displayTitle(lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = article.displayTime(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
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

@Composable
private fun TransferKpiPill(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.11f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = DisplayLatinFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
