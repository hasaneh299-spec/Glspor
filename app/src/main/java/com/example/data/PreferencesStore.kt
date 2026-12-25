package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "bala_shoot_prefs")

class PreferencesStore(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val VIEW_COMMENTS = booleanPreferencesKey("view_comments")
        val USE_24H = booleanPreferencesKey("use_24h")
        val SORT_MODE = stringPreferencesKey("sort_mode")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val GOAL_ALERTS = booleanPreferencesKey("goal_alerts")
        val KICKOFF_ALERTS = booleanPreferencesKey("kickoff_alerts")
        val RED_CARD_ALERTS = booleanPreferencesKey("red_card_alerts")
        val LINEUP_ALERTS = booleanPreferencesKey("lineup_alerts")
        val NEWS_ALERTS = booleanPreferencesKey("news_alerts")
        val TRANSFER_ALERTS = booleanPreferencesKey("transfer_alerts")
        val JOINED_COMP = booleanPreferencesKey("joined_comp")
        val FAV_TEAMS = stringSetPreferencesKey("fav_teams")
        val FAV_LEAGUES = stringSetPreferencesKey("fav_leagues")
        val HIDDEN_LEAGUES = stringSetPreferencesKey("hidden_leagues")
        val ALERTED_MATCHES = stringSetPreferencesKey("alerted_matches")
        val ALERTED_PLAYERS = stringSetPreferencesKey("alerted_players")
        val PREDICTIONS_RAW = stringSetPreferencesKey("predictions_raw")
        val ALERT_INBOX_RAW = stringPreferencesKey("alert_inbox_raw")
        val AUTO_LIVE_REFRESH = booleanPreferencesKey("auto_live_refresh")
        val BOOKMARKED_ARTICLES = stringSetPreferencesKey("bookmarked_articles")
        val MATCH_VOTES_RAW = stringSetPreferencesKey("match_votes_raw")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val lang = when (prefs[Keys.LANGUAGE]) {
            AppLanguage.EN.code -> AppLanguage.EN
            else -> AppLanguage.AR
        }
        val sort = runCatching {
            SortMatchesMode.valueOf(prefs[Keys.SORT_MODE] ?: SortMatchesMode.BY_LEAGUE.name)
        }.getOrDefault(SortMatchesMode.BY_LEAGUE)

        val predictions = prefs[Keys.PREDICTIONS_RAW].orEmpty().mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 3) {
                val h = parts[1].toIntOrNull()
                val a = parts[2].toIntOrNull()
                if (h != null && a != null) parts[0] to MatchPrediction(parts[0], h, a) else null
            } else null
        }.toMap()

        val inbox = decodeInbox(prefs[Keys.ALERT_INBOX_RAW])

        UserSettings(
            language = lang,
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            viewComments = prefs[Keys.VIEW_COMMENTS] ?: true,
            use24HourTime = prefs[Keys.USE_24H] ?: true,
            sortMode = sort,
            fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            displayName = prefs[Keys.DISPLAY_NAME] ?: if (lang == AppLanguage.AR) "مشجع GL Live" else "GL Live Fan",
            goalAlerts = prefs[Keys.GOAL_ALERTS] ?: true,
            kickoffAlerts = prefs[Keys.KICKOFF_ALERTS] ?: true,
            redCardAlerts = prefs[Keys.RED_CARD_ALERTS] ?: true,
            lineupAlerts = prefs[Keys.LINEUP_ALERTS] ?: false,
            breakingNewsAlerts = prefs[Keys.NEWS_ALERTS] ?: true,
            transferAlerts = prefs[Keys.TRANSFER_ALERTS] ?: true,
            joinedCompetition = prefs[Keys.JOINED_COMP] ?: false,
            favoriteTeamIds = prefs[Keys.FAV_TEAMS] ?: setOf("rm", "fcb", "hil"),
            favoriteLeagueIds = prefs[Keys.FAV_LEAGUES] ?: setOf("laliga", "epl", "spl", "ucl", "seriea", "bundes", "primeira"),
            hiddenLeagueIds = prefs[Keys.HIDDEN_LEAGUES] ?: emptySet(),
            alertedMatchIds = prefs[Keys.ALERTED_MATCHES] ?: emptySet(),
            alertedPlayerIds = prefs[Keys.ALERTED_PLAYERS] ?: setOf("p_vini"),
            predictions = predictions,
            alertInbox = inbox,
            autoLiveRefresh = prefs[Keys.AUTO_LIVE_REFRESH] ?: true,
            bookmarkedArticleIds = prefs[Keys.BOOKMARKED_ARTICLES] ?: emptySet(),
            matchVotes = prefs[Keys.MATCH_VOTES_RAW].orEmpty().mapNotNull { entry ->
                val parts = entry.split(":")
                if (parts.size == 2) parts[0] to parts[1] else null
            }.toMap()
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setViewComments(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VIEW_COMMENTS] = enabled }
    }

    suspend fun setUse24Hour(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_24H] = enabled }
    }

    suspend fun setSortMode(mode: SortMatchesMode) {
        context.dataStore.edit { it[Keys.SORT_MODE] = mode.name }
    }

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale }
    }

    suspend fun setDisplayName(name: String) {
        context.dataStore.edit { it[Keys.DISPLAY_NAME] = name.trim().ifEmpty { "مشجع GL Live" } }
    }

    suspend fun setJoinedCompetition(joined: Boolean) {
        context.dataStore.edit { it[Keys.JOINED_COMP] = joined }
    }

    suspend fun setAlertToggle(type: NotificationType, enabled: Boolean) {
        context.dataStore.edit {
            when (type) {
                NotificationType.GOAL -> it[Keys.GOAL_ALERTS] = enabled
                NotificationType.KICKOFF -> it[Keys.KICKOFF_ALERTS] = enabled
                NotificationType.RED_CARD -> it[Keys.RED_CARD_ALERTS] = enabled
                NotificationType.LINEUP -> it[Keys.LINEUP_ALERTS] = enabled
                NotificationType.BREAKING_NEWS -> it[Keys.NEWS_ALERTS] = enabled
                NotificationType.TRANSFER -> it[Keys.TRANSFER_ALERTS] = enabled
            }
        }
    }

    suspend fun toggleFavoriteTeam(teamId: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.FAV_TEAMS] ?: setOf("rm", "fcb", "hil")).toMutableSet()
            if (!current.add(teamId)) current.remove(teamId)
            prefs[Keys.FAV_TEAMS] = current
        }
    }

    suspend fun toggleFavoriteLeague(leagueId: String) {
        context.dataStore.edit { prefs ->
            val favs = (prefs[Keys.FAV_LEAGUES] ?: setOf("laliga", "epl", "spl", "ucl", "seriea", "bundes", "primeira")).toMutableSet()
            val hidden = (prefs[Keys.HIDDEN_LEAGUES] ?: emptySet()).toMutableSet()
            if (favs.contains(leagueId)) {
                favs.remove(leagueId)
                hidden.add(leagueId)
            } else {
                hidden.remove(leagueId)
                favs.add(leagueId)
            }
            prefs[Keys.FAV_LEAGUES] = favs
            prefs[Keys.HIDDEN_LEAGUES] = hidden
        }
    }

    suspend fun toggleAlertedMatch(matchId: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.ALERTED_MATCHES] ?: emptySet()).toMutableSet()
            if (!current.add(matchId)) current.remove(matchId)
            prefs[Keys.ALERTED_MATCHES] = current
        }
    }

    suspend fun toggleAlertedPlayer(playerId: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.ALERTED_PLAYERS] ?: setOf("p_vini")).toMutableSet()
            if (!current.add(playerId)) current.remove(playerId)
            prefs[Keys.ALERTED_PLAYERS] = current
        }
    }

    suspend fun savePrediction(matchId: String, homeGoals: Int, awayGoals: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.PREDICTIONS_RAW].orEmpty()
                .filterNot { it.startsWith("$matchId:") }
                .toMutableSet()
            current.add("$matchId:$homeGoals:$awayGoals")
            prefs[Keys.PREDICTIONS_RAW] = current
        }
    }

    suspend fun addAlertToInbox(alert: AlertNotification) {
        context.dataStore.edit { prefs ->
            val existing = decodeInbox(prefs[Keys.ALERT_INBOX_RAW]).toMutableList()
            existing.add(0, alert)
            prefs[Keys.ALERT_INBOX_RAW] = encodeInbox(existing.take(30))
        }
    }

    suspend fun markAllAlertsRead() {
        context.dataStore.edit { prefs ->
            val existing = decodeInbox(prefs[Keys.ALERT_INBOX_RAW]).map { it.copy(isRead = true) }
            prefs[Keys.ALERT_INBOX_RAW] = encodeInbox(existing)
        }
    }

    suspend fun clearAlertsInbox() {
        context.dataStore.edit { prefs ->
            prefs[Keys.ALERT_INBOX_RAW] = ""
        }
    }

    suspend fun setAutoLiveRefresh(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_LIVE_REFRESH] = enabled }
    }

    suspend fun toggleBookmarkArticle(articleId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_ARTICLES].orEmpty().toMutableSet()
            if (!current.add(articleId)) current.remove(articleId)
            prefs[Keys.BOOKMARKED_ARTICLES] = current
        }
    }

    suspend fun setMatchVote(matchId: String, pick: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.MATCH_VOTES_RAW].orEmpty()
                .filterNot { it.startsWith("$matchId:") }
                .toMutableSet()
            current.add("$matchId:$pick")
            prefs[Keys.MATCH_VOTES_RAW] = current
        }
    }

    private fun encodeInbox(items: List<AlertNotification>): String =
        items.joinToString(separator = "\n") { item ->
            fun clean(s: String) = s.replace("|", "/").replace("\n", " ")
            listOf(
                clean(item.id),
                item.type.name,
                clean(item.titleAr),
                clean(item.titleEn),
                clean(item.bodyAr),
                clean(item.bodyEn),
                clean(item.timestamp),
                clean(item.matchId ?: ""),
                item.isRead.toString()
            ).joinToString("|")
        }

    private fun decodeInbox(raw: String?): List<AlertNotification> {
        if (raw.isNullOrBlank()) return defaultInitialAlerts()
        return raw.lineSequence().mapNotNull { line ->
            val p = line.split("|")
            if (p.size < 9) return@mapNotNull null
            val type = runCatching { NotificationType.valueOf(p[1]) }.getOrDefault(NotificationType.GOAL)
            AlertNotification(
                id = p[0],
                type = type,
                titleAr = p[2],
                titleEn = p[3],
                bodyAr = p[4],
                bodyEn = p[5],
                timestamp = p[6],
                matchId = p[7].ifBlank { null },
                isRead = p[8].toBooleanStrictOrNull() ?: false
            )
        }.toList()
    }

    private fun defaultInitialAlerts(): List<AlertNotification> = listOf(
        AlertNotification(
            id = "init_goal_1",
            type = NotificationType.GOAL,
            titleAr = "⚽ هدف مباشر! ريال مدريد 2 - 1 برشلونة",
            titleEn = "⚽ GOAL! Real Madrid 2 - 1 Barcelona",
            bodyAr = "الدقيقة 67': فينيسيوس جونيور يسجل هدف التقدم بتسديدة رائعة في الزاوية البعيدة!",
            bodyEn = "67': Vinicius Junior curls a brilliant finish into the far corner!",
            timestamp = "الآن",
            matchId = "m_live_1",
            isRead = false
        ),
        AlertNotification(
            id = "init_kickoff_1",
            type = NotificationType.KICKOFF,
            titleAr = "تذكير: تشيلسي × أستون فيلا",
            titleEn = "Kickoff Reminder: Chelsea vs Aston Villa",
            bodyAr = "تبدأ القمة المرتقبة على ملعب ستامفورد بريدج الساعة 21:00 بتعليق حفيظ دراجي",
            bodyEn = "Big clash at Stamford Bridge kicks off at 21:00 on beIN Sport 1",
            timestamp = "منذ 12 د",
            matchId = "m_chelsea_villa",
            isRead = false
        ),
        AlertNotification(
            id = "init_transfer_1",
            type = NotificationType.TRANSFER,
            titleAr = "صفقة جديدة في سوق الانتقالات",
            titleEn = "Transfer Update",
            bodyAr = "بايرن ميونخ يجهز عرضاً رسمياً جديداً لتعزيز خط الهجوم في يناير",
            bodyEn = "Bayern Munich prepare an improved bid to reinforce their attack in January",
            timestamp = "منذ 45 د",
            matchId = null,
            isRead = true
        )
    )
}
