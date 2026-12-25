package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.LiveSportsApi
import com.example.data.NewsArticle
import com.example.data.NewsLanguage
import com.example.data.SportsRepository
import com.example.data.matchesNormalizedQuery
import com.example.data.TranslationResult
import com.example.data.UserSettings
import com.example.ui.components.BalaShootLogo
import com.example.ui.components.TeamCrest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScreen(
    selectedCategory: String,
    newsArticles: List<NewsArticle> = emptyList(),
    selectedNewsLanguage: NewsLanguage = NewsLanguage.AR,
    translatedPreview: TranslationResult? = null,
    isLoading: Boolean = false,
    isLiveNewsLoaded: Boolean = false,
    newsError: String? = null,
    settings: UserSettings,
    strings: AppStrings,
    onSelectCategory: (String) -> Unit,
    onSelectNewsLanguage: (NewsLanguage) -> Unit = {},
    onTranslateArticle: (NewsArticle, NewsLanguage) -> Unit = { _, _ -> },
    onClearTranslation: () -> Unit = {},
    searchQuery: String = "",
    onSearchChange: (String) -> Unit = {},
    onToggleBookmark: (String) -> Unit = {},
    onTeamClick: (String) -> Unit,
    onOpenFavorites: () -> Unit,
    onSendNewsAlert: () -> Unit,
    onRefresh: () -> Unit = {},
    onArticleClick: (NewsArticle) -> Unit = {}
) {
    val context = LocalContext.current
    val lang = settings.language
    var showSearch by remember { mutableStateOf(false) }

    val filteredArticles = remember(selectedCategory, searchQuery, settings.favoriteTeamIds, settings.bookmarkedArticleIds, newsArticles) {
        val q = searchQuery.trim().lowercase()
        newsArticles.filter { article ->
            val catOk = when (selectedCategory) {
                "all" -> true
                "saved" -> settings.bookmarkedArticleIds.contains(article.id)
                "followed" -> if (article.teamIds.isEmpty()) true else article.teamIds.any { settings.favoriteTeamIds.contains(it) }
                else -> article.category == selectedCategory
            }
            val queryOk = if (q.isEmpty()) true else {
                matchesNormalizedQuery(q, article.titleAr, article.titleEn, article.summaryAr, article.summaryEn)
            }
            catOk && queryOk
        }
    }
    val heroArticle = filteredArticles.firstOrNull { it.isHero } ?: filteredArticles.firstOrNull()
    val secondaryPair = filteredArticles.filter { it.id != heroArticle?.id }.take(2)
    val restArticles = filteredArticles.filter { it.id != heroArticle?.id && it !in secondaryPair }
    val shortcutTeams = remember {
        listOf("fcb", "rm", "mun", "bay", "hil", "liv", "che", "ars").map { SportsRepository.teamById(it) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header matching reference screenshot
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BalaShootLogo(size = 32.dp)
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(22.dp)
                    .background(MaterialTheme.colorScheme.outline)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = strings.newsCustomization,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenFavorites)
            )
            IconButton(
                onClick = { showSearch = !showSearch },
                modifier = Modifier.testTag("news_search_button")
            ) {
                Icon(
                    imageVector = if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                    contentDescription = "Search news",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("news_refresh_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = if (lang == AppLanguage.AR) "تحديث الأخبار" else "Refresh news",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenFavorites)
                    .testTag("news_customize_add")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = strings.newsCustomization,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        if (isLoading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(2.5.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }

        AnimatedVisibility(visible = showSearch) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text(if (lang == AppLanguage.AR) "ابحث في الأخبار والانتقالات..." else "Search headlines & transfers...") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                } else null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        // Multilingual Live News Language Bar (8 World Languages)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Translate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            NewsLanguage.entries.forEach { nLang ->
                val selected = selectedNewsLanguage == nLang
                Surface(
                    shape = CircleShape,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onSelectNewsLanguage(nLang) }
                        .testTag("news_lang_${nLang.code}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(nLang.flag, fontSize = 13.sp)
                        Text(
                            text = nLang.nativeName,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Category Filter Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val savedCount = settings.bookmarkedArticleIds.size
            listOf(
                "all" to strings.allNews,
                "saved" to (if (savedCount > 0) "${strings.savedNews} ($savedCount)" else strings.savedNews),
                "followed" to strings.followedTeams,
                "transfers" to strings.transfers,
                "analysis" to strings.analysis
            ).forEach { (key, label) ->
                FilterChip(
                    selected = selectedCategory == key,
                    onClick = { onSelectCategory(key) },
                    label = { Text(label, fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        val feedDirection = if (selectedNewsLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides feedDirection) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Editorial Hero Feature Card with gradient overlay
                    if (heroArticle != null) {
                        item(key = "hero_${heroArticle.id}") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(225.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable { onArticleClick(heroArticle) }
                                    .testTag("news_hero_card")
                            ) {
                                NewsArticleImage(
                                    article = heroArticle,
                                    contentDescription = heroArticle.displayTitle(lang),
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    Color.Black.copy(alpha = 0.25f),
                                                    Color.Black.copy(alpha = 0.85f)
                                                )
                                            )
                                        )
                                )
                                val heroSaved = settings.bookmarkedArticleIds.contains(heroArticle.id)
                                IconButton(
                                    onClick = { onToggleBookmark(heroArticle.id) },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.45f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (heroSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                            contentDescription = strings.savedNews,
                                            tint = if (heroSaved) Color(0xFFFFD166) else Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val catLabel = when (heroArticle.category) {
                                            "transfers" -> strings.transfers
                                            "analysis" -> strings.analysis
                                            else -> strings.matches
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                                .padding(horizontal = 10.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = catLabel,
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(
                                            text = heroArticle.displayTime(lang),
                                            color = Color.White.copy(alpha = 0.85f),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = heroArticle.displayTitle(lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                // Dual Secondary Cards
                if (secondaryPair.isNotEmpty()) {
                    item(key = "pair") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            secondaryPair.forEach { article ->
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onArticleClick(article) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 1.dp
                                ) {
                                    Column {
                                        NewsArticleImage(
                                            article = article,
                                            contentDescription = article.displayTitle(lang),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(112.dp)
                                                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                        )
                                        Text(
                                            text = article.displayTitle(lang),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Circular Team Shortcut Strip
                item(key = "team_shortcuts") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        shortcutTeams.forEach { team ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(66.dp)
                                    .clickable { onTeamClick(team.id) }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surface)
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    TeamCrest(team = team, size = 38.dp)
                                }
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    text = team.displayShortName(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                if (filteredArticles.isEmpty()) {
                    item(key = "empty_news_state") {
                        when {
                            isLoading -> {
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
                                        text = if (lang == AppLanguage.AR) "جاري جلب أخبار كرة القدم الحقيقية..." else "Fetching live football news...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            newsError != null -> {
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
                                            text = newsError,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center
                                        )
                                        androidx.compose.material3.Button(
                                            onClick = onRefresh,
                                            modifier = Modifier.testTag("news_retry_button")
                                        ) {
                                            Text(if (lang == AppLanguage.AR) "إعادة المحاولة" else "Retry")
                                        }
                                    }
                                }
                            }
                            selectedCategory == "saved" -> {
                                com.example.ui.components.EmptyStateCard(
                                    title = strings.savedNews,
                                    subtitle = strings.noSavedNews
                                )
                            }
                            else -> {
                                com.example.ui.components.EmptyStateCard(
                                    title = if (lang == AppLanguage.AR) "لا توجد أخبار كرة قدم حالياً" else "No football news right now",
                                    subtitle = if (lang == AppLanguage.AR) "اسحب للأسفل لتحديث الأخبار" else "Pull down to refresh"
                                )
                            }
                        }
                    }
                }

                // Compact News Rows
                items(restArticles, key = { it.id }) { article ->
                    NewsCompactRow(
                        article = article,
                        language = lang,
                        onClick = { onArticleClick(article) }
                    )
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}
}
}

@Composable
fun NewsCompactRow(
    article: NewsArticle,
    language: AppLanguage,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NewsArticleImage(
                article = article,
                contentDescription = article.displayTitle(language),
                modifier = Modifier
                    .size(width = 96.dp, height = 70.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = article.displayTitle(language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = article.displayTime(language),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun NewsArticleImage(
    article: NewsArticle,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    if (!article.imageUrl.isNullOrBlank()) {
        val context = LocalContext.current
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(article.imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
            loading = {
                Image(
                    painter = painterResource(id = article.imageRes),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            },
            error = {
                Image(
                    painter = painterResource(id = article.imageRes),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        )
    } else {
        Image(
            painter = painterResource(id = article.imageRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}
