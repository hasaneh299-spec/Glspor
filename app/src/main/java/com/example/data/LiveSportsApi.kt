package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.StringReader
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import android.text.Html
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

object LiveSportsApi {

    private data class CachedResponse(val body: String, val timestampMs: Long)

    private const val SCOREBOARD_LIVE_TTL_MS = 45_000L
    private const val SCOREBOARD_OTHER_TTL_MS = 5 * 60_000L
    private const val NEWS_RSS_TTL_MS = 10 * 60_000L
    private const val STANDINGS_TTL_MS = 10 * 60_000L

    private const val RSS_BBC_SPORT = "https://feeds.bbci.co.uk/sport/football/rss.xml"
    private const val RSS_SKY_SPORTS = "https://www.skysports.com/rss/12040"
    private const val RSS_GUARDIAN_FOOTBALL = "https://www.theguardian.com/football/rss"
    private const val RSS_AAWSAT_SPORT = "https://aawsat.com/feed/sport"
    private const val RSS_AL_ARABIYA_SPORT = "https://www.alarabiya.net/rss/sports.xml"
    private const val RSS_YOUM7_SPORT = "https://www.youm7.com/rss/SectionRss?SectionID=298"

    private val responseCache = ConcurrentHashMap<String, CachedResponse>()

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private const val BASE_SITE = "https://site.api.espn.com/apis/site/v2/sports/soccer"
    private const val BASE_V2 = "https://site.api.espn.com/apis/v2/sports/soccer"

    private fun getTextCached(
        url: String,
        ttlMs: Long = 0L,
        forceRefresh: Boolean = false
    ): String? {
        val now = System.currentTimeMillis()
        if (!forceRefresh && ttlMs > 0L) {
            val cached = responseCache[url]
            if (cached != null && now - cached.timestampMs < ttlMs) {
                return cached.body
            }
        }
        val fetched = runCatching {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "GLLiveAndroid/1.0")
                .build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                resp.body?.string()
            }
        }.getOrNull()
        if (!fetched.isNullOrBlank()) {
            responseCache[url] = CachedResponse(fetched, now)
            return fetched
        }
        // On transient network failure or 429 rate-limit, serve stale cached copy if available
        return responseCache[url]?.body
    }

    private fun getJson(
        url: String,
        ttlMs: Long = 0L,
        forceRefresh: Boolean = false
    ): JSONObject? {
        val raw = getTextCached(url, ttlMs = ttlMs, forceRefresh = forceRefresh) ?: return null
        return runCatching { JSONObject(raw) }.getOrNull()
    }

    data class ScoreboardResult(
        val matches: List<Match>,
        val anyRequestSucceeded: Boolean
    )

    suspend fun fetchMatchesForDayOffset(
        dayOffset: Int,
        forceRefresh: Boolean = false
    ): List<Match> = fetchMatchesResultForDayOffset(dayOffset, forceRefresh).matches

    suspend fun fetchMatchesResultForDayOffset(
        dayOffset: Int,
        forceRefresh: Boolean = false
    ): ScoreboardResult = withContext(Dispatchers.IO) {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, dayOffset) }
        val dateParam = SimpleDateFormat("yyyyMMdd", Locale.US).format(cal.time)
        val dateDisplay = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        val ttl = if (dayOffset == 0) SCOREBOARD_LIVE_TTL_MS else SCOREBOARD_OTHER_TTL_MS

        val semaphore = kotlinx.coroutines.sync.Semaphore(8)
        coroutineScope {
            val s365Deferred = async {
                runCatching { LiveSports365Api.fetchMatchesResultForDayOffset(dayOffset, forceRefresh) }
                    .getOrDefault(ScoreboardResult(emptyList(), false))
            }
            val perLeague = SportsRepository.leagues
                .filter { it.espnSlug.isNotBlank() }
                .map { league ->
                    async {
                        semaphore.acquire()
                        try {
                            parseScoreboard(league, dateParam, dateDisplay, dayOffset, ttl, forceRefresh)
                        } finally {
                            semaphore.release()
                        }
                    }
                }
                .awaitAll()
            val s365Result = s365Deferred.await()
            ScoreboardResult(
                matches = perLeague.flatMap { it.first } + s365Result.matches,
                anyRequestSucceeded = perLeague.any { it.second } || s365Result.anyRequestSucceeded
            )
        }
    }

    private fun extractScoreInt(competitor: JSONObject): Int? {
        val rawObj = competitor.opt("score") ?: return null
        return when (rawObj) {
            is Number -> rawObj.toInt()
            is String -> rawObj.trim().toDoubleOrNull()?.toInt()
            is JSONObject -> rawObj.optString("displayValue").trim().toDoubleOrNull()?.toInt()
                ?: rawObj.optDouble("value", Double.NaN).takeIf { !it.isNaN() }?.toInt()
            else -> null
        }
    }

    private fun parseScoreboard(
        league: League,
        dateParam: String,
        dateDisplay: String,
        dayOffset: Int,
        ttlMs: Long = SCOREBOARD_LIVE_TTL_MS,
        forceRefresh: Boolean = false
    ): Pair<List<Match>, Boolean> {
        val url = "$BASE_SITE/${league.espnSlug}/scoreboard?dates=$dateParam"
        val root = getJson(url, ttlMs = ttlMs, forceRefresh = forceRefresh) ?: return emptyList<Match>() to false
        val events = root.optJSONArray("events") ?: return emptyList<Match>() to true
        val results = mutableListOf<Match>()

        for (i in 0 until events.length()) {
            val ev = events.optJSONObject(i) ?: continue
            val eventId = ev.optString("id").ifBlank { continue }
            val dateIso = ev.optString("date")
            val (hourLocal, minuteLocal, countdownSec) = parseKickoffLocal(dateIso)

            val comp = ev.optJSONArray("competitions")?.optJSONObject(0) ?: continue
            val competitors = comp.optJSONArray("competitors") ?: continue
            var homeObj: JSONObject? = null
            var awayObj: JSONObject? = null
            for (c in 0 until competitors.length()) {
                val item = competitors.optJSONObject(c) ?: continue
                if (item.optString("homeAway") == "home") homeObj = item else awayObj = item
            }
            if (homeObj == null || awayObj == null) continue

            val homeTeam = registerTeamFromJson(homeObj, league)
            val awayTeam = registerTeamFromJson(awayObj, league)

            val statusObj = ev.optJSONObject("status") ?: comp.optJSONObject("status")
            val statusType = statusObj?.optJSONObject("type")
            val state = statusType?.optString("state")?.lowercase() ?: "pre"
            val statusName = statusType?.optString("name")?.uppercase() ?: ""
            val completed = statusType?.optBoolean("completed") ?: false
            val displayClock = statusObj?.optString("displayClock") ?: ""
            val detail = statusType?.optString("shortDetail") ?: ""

            val matchStatus = when {
                completed || state == "post" || statusName.contains("FINAL") || statusName.contains("FULL_TIME") -> MatchStatus.FINISHED
                state == "in" && (detail.equals("HT", ignoreCase = true) || statusName.contains("HALFTIME")) -> MatchStatus.HALFTIME
                state == "in" || statusName.contains("IN_PROGRESS") -> MatchStatus.LIVE
                else -> MatchStatus.UPCOMING
            }

            val liveMin = Regex("(\\d+)").find(displayClock)?.groupValues?.get(1)?.toIntOrNull()
                ?: Regex("(\\d+)").find(detail)?.groupValues?.get(1)?.toIntOrNull()
                ?: 0

            val homeScore = extractScoreInt(homeObj)
            val awayScore = extractScoreInt(awayObj)

            val venue = comp.optJSONObject("venue")?.optString("fullName").orEmpty().ifBlank { league.displayCountry(AppLanguage.EN) }
            val broadcast = comp.optJSONArray("broadcasts")
                ?.optJSONObject(0)
                ?.optJSONArray("names")
                ?.optString(0)
                .orEmpty()
                .trim()

            val roundName = ev.optJSONObject("season")?.optString("type").orEmpty()
                .let { if (it.isBlank()) league.nameEn else "${league.nameEn} • Live" }

            val matchEvents = parseDetailsEvents(comp.optJSONArray("details"), homeTeam.id)

            results.add(
                Match(
                    id = "espn_$eventId",
                    leagueId = league.id,
                    homeTeamId = homeTeam.id,
                    awayTeamId = awayTeam.id,
                    dayOffset = dayOffset,
                    hour24 = hourLocal,
                    minute = minuteLocal,
                    dateLabel = dateDisplay,
                    status = matchStatus,
                    liveMinute = liveMin,
                    homeScore = if (matchStatus == MatchStatus.UPCOMING) null else homeScore,
                    awayScore = if (matchStatus == MatchStatus.UPCOMING) null else awayScore,
                    roundAr = league.nameAr,
                    roundEn = roundName,
                    stadiumAr = venue,
                    stadiumEn = venue,
                    channels = if (broadcast.isNotBlank()) listOf(broadcast to league.nameEn) else emptyList(),
                    refereeAr = "تحكيم رسمي",
                    refereeEn = "Official Referee",
                    homeFormation = "4-3-3",
                    awayFormation = "4-2-3-1",
                    homeLineup = emptyList(),
                    awayLineup = emptyList(),
                    events = matchEvents,
                    countdownSeconds = if (matchStatus == MatchStatus.UPCOMING) countdownSec else 0,
                    externalEventId = eventId,
                    isFromApi = true
                )
            )
        }
        return results to true
    }

    private fun parseDetailsEvents(details: JSONArray?, homeEspnId: String): List<MatchEvent> {
        if (details == null) return emptyList()
        val out = mutableListOf<MatchEvent>()
        for (i in 0 until details.length()) {
            val d = details.optJSONObject(i) ?: continue
            val text = d.optJSONObject("type")?.optString("text")?.lowercase().orEmpty()
            val isGoal = d.optBoolean("scoringPlay") || text.contains("goal")
            val isRed = d.optBoolean("redCard") || text.contains("red")
            val isYellow = d.optBoolean("yellowCard") || text.contains("yellow")
            if (!isGoal && !isRed && !isYellow) continue
            val clock = d.optJSONObject("clock")?.optString("displayValue").orEmpty()
            val min = Regex("(\\d+)").find(clock)?.groupValues?.get(1)?.toIntOrNull() ?: continue
            val teamId = d.optJSONObject("team")?.optString("id").orEmpty()
            val isHome = "espn_t_$teamId" == homeEspnId
            val athlete = d.optJSONArray("athletesInvolved")?.optJSONObject(0)?.optString("displayName")
                ?.ifBlank { null } ?: if (isGoal) "Goal" else "Card"
            val evType = when {
                isGoal -> "goal"
                isRed -> "red"
                else -> "yellow"
            }
            out.add(MatchEvent(minute = min, isHome = isHome, type = evType, playerAr = athlete, playerEn = athlete))
        }
        return out.sortedBy { it.minute }
    }

    suspend fun fetchLiveNews(forceRefresh: Boolean = false): List<NewsArticle> = withContext(Dispatchers.IO) {
        val slugs = listOf("eng.1", "esp.1", "uefa.champions", "ksa.1", "ita.1", "fra.1", "uefa.europa")
        coroutineScope {
            val bbcDeferred = async {
                getTextCached(RSS_BBC_SPORT, ttlMs = NEWS_RSS_TTL_MS, forceRefresh = forceRefresh)
                    ?.let { parseRssFeed(it, NewsLanguage.EN, defaultSource = "BBC Sport", requireFootballKeyword = false) }
                    .orEmpty()
            }
            val skyDeferred = async {
                getTextCached(RSS_SKY_SPORTS, ttlMs = NEWS_RSS_TTL_MS, forceRefresh = forceRefresh)
                    ?.let { parseRssFeed(it, NewsLanguage.EN, defaultSource = "Sky Sports", requireFootballKeyword = false) }
                    .orEmpty()
            }
            val espnDeferred = slugs.map { slug ->
                async { parseNews(slug, forceRefresh = forceRefresh) }
            }

            val combined = bbcDeferred.await().take(10) +
                skyDeferred.await().take(10) +
                espnDeferred.awaitAll().flatten()

            combined.distinctBy { it.titleEn.lowercase() }
                .take(28)
                .mapIndexed { idx, article ->
                    article.copy(isHero = idx == 0)
                }
        }
    }

    suspend fun fetchLiveNewsForLanguage(
        lang: NewsLanguage,
        forceRefresh: Boolean = false
    ): List<NewsArticle> = withContext(Dispatchers.IO) {
        if (lang == NewsLanguage.EN) {
            return@withContext fetchLiveNews(forceRefresh = forceRefresh)
        }
        coroutineScope {
            if (lang == NewsLanguage.AR) {
                val aawsatDeferred = async {
                    getTextCached(RSS_AAWSAT_SPORT, ttlMs = NEWS_RSS_TTL_MS, forceRefresh = forceRefresh)
                        ?.let { parseRssFeed(it, lang, defaultSource = "الشرق الأوسط", requireFootballKeyword = true) }
                        .orEmpty()
                }
                val arabiyaDeferred = async {
                    getTextCached(RSS_AL_ARABIYA_SPORT, ttlMs = NEWS_RSS_TTL_MS, forceRefresh = forceRefresh)
                        ?.let { parseRssFeed(it, lang, defaultSource = "العربية", requireFootballKeyword = true) }
                        .orEmpty()
                }
                val youm7Deferred = async {
                    getTextCached(RSS_YOUM7_SPORT, ttlMs = NEWS_RSS_TTL_MS, forceRefresh = forceRefresh)
                        ?.let { parseRssFeed(it, lang, defaultSource = "اليوم السابع", requireFootballKeyword = true) }
                        .orEmpty()
                }
                val encodedQuery = runCatching { URLEncoder.encode(lang.query, "UTF-8") }.getOrDefault(lang.query)
                val rssUrl = "https://news.google.com/rss/search?q=$encodedQuery&hl=${lang.hl}&gl=${lang.gl}&ceid=${lang.ceid}"
                val googleDeferred = async {
                    getTextCached(rssUrl, ttlMs = NEWS_RSS_TTL_MS, forceRefresh = forceRefresh)
                        ?.let { parseRssFeed(it, lang, defaultSource = "", requireFootballKeyword = true) }
                        .orEmpty()
                }

                val directItems = aawsatDeferred.await().take(12) +
                    arabiyaDeferred.await().take(10) +
                    youm7Deferred.await().take(10)
                val combined = (directItems + googleDeferred.await().take(10))
                    .distinctBy { it.titleAr.lowercase() }
                    .take(28)
                return@coroutineScope combined.mapIndexed { idx, art -> art.copy(isHero = idx == 0) }
            }

            val encodedQuery = runCatching { URLEncoder.encode(lang.query, "UTF-8") }.getOrDefault(lang.query)
            val rssUrl = "https://news.google.com/rss/search?q=$encodedQuery&hl=${lang.hl}&gl=${lang.gl}&ceid=${lang.ceid}"
            val googleDeferred = async {
                getTextCached(rssUrl, ttlMs = NEWS_RSS_TTL_MS, forceRefresh = forceRefresh)
                    ?.let { parseRssFeed(it, lang, defaultSource = "", requireFootballKeyword = true) }
                    .orEmpty()
            }
            val guardianFallback = async {
                getTextCached(RSS_GUARDIAN_FOOTBALL, ttlMs = NEWS_RSS_TTL_MS, forceRefresh = forceRefresh)
                    ?.let { parseRssFeed(it, lang, defaultSource = "The Guardian", requireFootballKeyword = false) }
                    .orEmpty()
            }

            val items = googleDeferred.await().ifEmpty { guardianFallback.await() }
            items.distinctBy { it.titleEn.lowercase() }
                .take(28)
                .mapIndexed { idx, art -> art.copy(isHero = idx == 0) }
        }
    }

    private val excludedNonFootballKeywords = listOf(
        // Other sports
        "nba", "nfl", "nhl", "mlb", "tennis", "atp", "wta", "wimbledon", "roland garros",
        "formula 1", "formula one", "f1 ", "motogp", "grand prix", "ufc", "mma", "boxing",
        "cricket", "rugby", "golf", "cycling", "tour de france", "swimming", "olympic",
        "volleyball", "handball", "snooker", "darts", "baseball", "ice hockey", "super bowl",
        "padel", "basketball", "baloncesto", "basket-ball", "pallacanestro", "voley",
        "voleybol", "vôlei", "tenis", "boks",
        "كرة السلة", "السلة", "تنس", "كرة المضرب", "ملاكمة", "مصارعة", "فورمولا",
        "كريكيت", "رغبي", "غولف", "جولف", "سباحة", "أولمبياد", "اولمبياد",
        "كرة اليد", "الكرة الطائرة", "الطائرة", "دراجات", "ألعاب القوى", "شطرنج",
        "سنوكر", "بيسبول", "هوكي", "فنون قتالية", "بادل", "موتو جي بي",
        // Politics, war, conflict, diplomacy, government
        "سياسة", "سياسي", "سياسية", "السياسة", "رئيس", "الرئيس", "وزير", "الوزير", "وزراء",
        "حكومة", "الحكومة", "برلمان", "البرلمان", "انتخابات", "الانتخابات", "مرشح",
        "حرب", "الحرب", "جيش", "الجيش", "قصف", "غارة", "غارات", "قتلى", "ضحايا", "شهداء",
        "إسرائيل", "اسرائيل", "غزة", "فلسطين", "لبنان", "سوريا", "اليمن", "السودان", "ليبيا",
        "أوكرانيا", "اوكرانيا", "روسيا", "إيران", "ايران", "أمريكا", "البيت الأبيض",
        "ترامب", "بايدن", "بوتين", "نتنياهو", "حماس", "حزب الله", "داعش", "الحوثي",
        "عسكري", "عسكرية", "صاروخ", "صواريخ", "طائرة مسيرة", "مسيرة", "دبلوماسي", "خارجية",
        "معاهدة", "هدنة", "وقف إطلاق النار", "الأمم المتحدة", "مجلس الأمن", "الناتو",
        "الاتحاد الأوروبي", "عقوبات", "انقلاب", "مظاهرات", "احتجاجات", "اعتقال", "سجن",
        "محكمة", "نيابة", "قضاء", "شرطة", "الأمن", "جريمة", "مقتل", "اغتيال", "هجوم",
        "اقتصاد", "تضخم", "دولار", "أسهم", "بورصة", "نفط", "غاز", "بنك مركزي", "فائدة",
        "زلزال", "فيضان", "إعصار", "حريق", "حادث سير", "طقس", "أرصاد",
        "politics", "political", "president", "prime minister", "minister", "government",
        "parliament", "senate", "congress", "election", "diplomacy", "ceasefire",
        "airstrike", "missile", "military", "army", "troops", "invasion", "sanctions",
        "trump", "biden", "putin", "netanyahu", "zelensky", "gaza", "israel", "hamas",
        "hezbollah", "ukraine", "russia", "iran", "nato", "united nations", "white house",
        "protest", "arrest", "murder", "killed", "earthquake", "hurricane", "flood",
        "inflation", "stock market", "crypto", "bitcoin", "oil price",
        "politique", "gouvernement", "élection", "guerre", "armée", "política", "gobierno",
        "elecciones", "guerra", "ejército", "politik", "regierung", "wahl", "krieg",
        "politica", "governo", "elezioni", "savaş", "hükümet", "seçim"
    )

    // Unambiguous football-only terms (no generic words like الاتحاد / النصر / الهلال / هدف / صفقة / مباراة)
    private val positiveFootballKeywords = listOf(
        "كرة القدم", "دوري أبطال أوروبا", "دوري ابطال اوروبا", "الدوري الأوروبي",
        "الدوري الإنجليزي", "الدوري الانجليزي", "الدوري الإسباني", "الدوري الاسباني",
        "الدوري الإيطالي", "الدوري الايطالي", "الدوري الفرنسي", "الدوري الألماني", "الدوري الالماني",
        "الدوري السعودي", "دوري روشن", "الدوري المصري", "الدوري المغربي", "الدوري الجزائري",
        "الدوري التونسي", "الدوري القطري", "الدوري الإماراتي", "دوري أبطال إفريقيا", "دوري ابطال افريقيا",
        "دوري أبطال آسيا", "دوري ابطال اسيا", "كأس العالم لكرة القدم", "مونديال",
        "كأس أمم إفريقيا", "كأس أمم أوروبا", "كوبا أمريكا", "كأس ملك إسبانيا", "كأس الاتحاد الإنجليزي",
        "الكلاسيكو", "الليغا", "البريميرليغ", "الكالتشيو", "البوندسليغا", "ليغ 1",
        "ريال مدريد", "برشلونة", "ليفربول", "أرسنال", "ارسنال", "تشيلسي",
        "مانشستر يونايتد", "مانشستر سيتي", "توتنهام", "نيوكاسل", "أستون فيلا",
        "بايرن ميونخ", "بايرن ميونيخ", "بوروسيا دورتموند", "باير ليفركوزن",
        "باريس سان جيرمان", "يوفنتوس", "ميلان", "إنتر ميلان", "انتر ميلان", "نابولي", "روما",
        "أتلتيكو مدريد", "اتلتيكو مدريد", "الهلال السعودي", "النصر السعودي", "الاتحاد السعودي",
        "الأهلي المصري", "الاهلي المصري", "الأهلي السعودي", "نادي الهلال", "نادي النصر",
        "نادي الاتحاد", "نادي الأهلي", "نادي الزمالك", "الزمالك", "الوداد الرياضي", "الرجاء الرياضي",
        "الترجي التونسي", "مولودية الجزائر", "شباب بلوزداد", "بيراميدز",
        "كريستيانو رونالدو", "ليونيل ميسي", "كيليان مبابي", "محمد صلاح", "إيرلينغ هالاند",
        "فينيسيوس جونيور", "لامين يامال", "جود بيلينغهام", "أشرف حكيمي", "رياض محرز",
        "ركلة جزاء", "ضربة جزاء", "حارس مرمى", "حارس المرمى", "تسلل", "بطاقة حمراء",
        "ميركاتو", "انتقالات اللاعبين", "الفيفا", "فيفا", "يويفا", "كرة قدم",
        "football", "soccer", "premier league", "la liga", "laliga", "champions league",
        "europa league", "serie a", "bundesliga", "ligue 1", "fifa", "uefa",
        "fútbol", "futbol", "calcio", "fußball", "futebol", "süper lig", "mercato", "calciomercato"
    )

    private fun isFootballOnly(
        title: String,
        description: String,
        requirePositiveMatch: Boolean
    ): Boolean {
        val text = "${title.lowercase()} ${description.lowercase()}"
        if (excludedNonFootballKeywords.any { text.contains(it) }) return false
        return if (requirePositiveMatch) {
            positiveFootballKeywords.any { text.contains(it) }
        } else true
    }

    private fun parseRssFeed(
        xml: String,
        lang: NewsLanguage,
        defaultSource: String,
        requireFootballKeyword: Boolean = false
    ): List<NewsArticle> {
        val articles = mutableListOf<NewsArticle>()
        val fallbackPool = listOf(
            R.drawable.img_news_hero_1798042454973,
            R.drawable.img_news_transfer_1798042456046,
            R.drawable.img_news_match_1798042454959
        )
        runCatching {
            val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = false }
            val parser = factory.newPullParser()
            parser.setInput(StringReader(xml))

            var inItem = false
            var currentTag = ""
            var title = ""
            var link = ""
            var description = ""
            var pubDate = ""
            var sourceName = ""
            var contentEncoded = ""
            var imageUrl = ""
            var eventType = parser.eventType

            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        val tagName = parser.name?.lowercase() ?: ""
                        currentTag = tagName
                        when (tagName) {
                            "item" -> {
                                inItem = true
                                title = ""
                                link = ""
                                description = ""
                                pubDate = ""
                                sourceName = ""
                                contentEncoded = ""
                                imageUrl = ""
                            }
                            "media:thumbnail", "media:content" -> {
                                if (inItem && imageUrl.isBlank()) {
                                    val attrUrl = parser.getAttributeValue(null, "url").orEmpty()
                                    if (attrUrl.startsWith("http")) imageUrl = attrUrl
                                }
                            }
                            "enclosure" -> {
                                if (inItem && imageUrl.isBlank()) {
                                    val type = parser.getAttributeValue(null, "type").orEmpty()
                                    val attrUrl = parser.getAttributeValue(null, "url").orEmpty()
                                    if (attrUrl.startsWith("http") && (type.isBlank() || type.startsWith("image"))) {
                                        imageUrl = attrUrl
                                    }
                                }
                            }
                        }
                    }
                    XmlPullParser.TEXT -> {
                        if (inItem) {
                            val txt = parser.text ?: ""
                            when (currentTag) {
                                "title" -> title += txt
                                "link" -> link += txt
                                "description" -> description += txt
                                "content:encoded" -> contentEncoded += txt
                                "pubdate" -> pubDate += txt
                                "source" -> sourceName += txt
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        if (parser.name?.equals("item", ignoreCase = true) == true && inItem) {
                            val cleanSource = cleanHtmlText(sourceName).trim().ifBlank { defaultSource }
                            val rawTitle = cleanHtmlText(title).trim()
                            val cleanTitle = stripAllSiteNames(rawTitle, cleanSource, forceStripTrailingPublisher = requireFootballKeyword)
                            val rawDesc = cleanHtmlText(description).trim().ifBlank { cleanTitle }
                            val cleanDesc = stripAllSiteNames(rawDesc, cleanSource, forceStripTrailingPublisher = requireFootballKeyword)
                                .ifBlank { cleanTitle }
                            val rawFull = cleanHtmlParagraphs(contentEncoded).trim()
                            val cleanFull = stripAllSiteNames(rawFull, cleanSource, forceStripTrailingPublisher = false)
                            val bestBody = if (cleanFull.length > cleanDesc.length) cleanFull else cleanDesc
                            val finalLink = link.trim().ifBlank { null }
                            val finalImage = imageUrl.trim().ifBlank { null }
                            if (cleanTitle.isNotEmpty() && isFootballOnly(cleanTitle, cleanDesc, requireFootballKeyword)) {
                                val lower = (cleanTitle + " " + cleanDesc).lowercase()
                                val cat = when {
                                    lower.contains("transfer") || lower.contains("انتقال") || lower.contains("صفقة") ||
                                        lower.contains("mercato") || lower.contains("fichaje") || lower.contains("calciomercato") ||
                                        lower.contains("sign") || lower.contains("deal") -> "transfers"
                                    lower.contains("analysis") || lower.contains("تحليل") || lower.contains("tactic") ||
                                        lower.contains("تكتيك") || lower.contains("análisis") || lower.contains("analyse") -> "analysis"
                                    else -> "matches"
                                }
                                val timePair = formatRssDateAgo(pubDate.trim())
                                val imgRes = fallbackPool[articles.size % fallbackPool.size]
                                articles.add(
                                    NewsArticle(
                                        id = "rss_${lang.code}_${articles.size}_${cleanTitle.hashCode()}",
                                        titleAr = cleanTitle,
                                        titleEn = cleanTitle,
                                        summaryAr = cleanDesc,
                                        summaryEn = cleanDesc,
                                        bodyAr = bestBody,
                                        bodyEn = bestBody,
                                        timeAgoAr = timePair.first,
                                        timeAgoEn = timePair.second,
                                        category = cat,
                                        teamIds = emptyList(),
                                        imageRes = imgRes,
                                        isHero = false,
                                        imageUrl = finalImage,
                                        articleUrl = finalLink,
                                        isFromApi = true
                                    )
                                )
                            }
                            inItem = false
                        }
                        currentTag = ""
                    }
                }
                eventType = parser.next()
            }
        }
        return articles
    }

    private fun cleanHtmlText(raw: String): String {
        if (raw.isBlank()) return ""
        return runCatching {
            Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY).toString().replace("\u00A0", " ").trim()
        }.getOrDefault(raw.replace(Regex("<[^>]*>"), "").trim())
    }

    private val knownSiteNamesRegex = Regex(
        pattern = "(?iu)(?:" +
            "\\bBBC\\s+Sports?\\b|\\bBBC\\s+News\\b|\\bBBC\\b|" +
            "\\bSky\\s+Sports\\s+News\\b|\\bSky\\s+Sports\\b|\\bSky\\s+News\\b|" +
            "\\bThe\\s+Guardian\\b|\\bGuardian\\b|" +
            "\\bESPN\\s*FC\\b|\\bESPN\\b|" +
            "\\bReuters\\b|\\bAssociated\\s+Press\\b|\\bAFP\\b|" +
            "\\bGoal\\.com\\b|\\bThe\\s+Athletic\\b|\\btalkSPORT\\b|" +
            "\\bThe\\s+Mirror\\b|\\bDaily\\s+Mail\\b|\\bMailOnline\\b|\\bMail\\s+Sport\\b|" +
            "\\bThe\\s+Sun\\b|\\bThe\\s+Telegraph\\b|\\bTelegraph\\b|" +
            "\\bThe\\s+Independent\\b|\\bIndependent\\b|\\bDaily\\s+Express\\b|" +
            "\\bEvening\\s+Standard\\b|\\b90min\\b|\\bFootball365\\b|" +
            "\\bOneFootball\\b|\\bTransfermarkt\\b|\\bSofascore\\b|\\bFlashscore\\b|\\b365Scores\\b|" +
            "\\bMarca\\b|\\bMundo\\s+Deportivo\\b|\\bSPORTbible\\b|\\bSport\\s+Bible\\b|" +
            "\\bGiveMeSport\\b|\\bCaughtOffside\\b|\\bTEAMtalk\\b|\\bFootball\\s+Insider\\b|" +
            "\\bGoogle\\s+News\\b|\\bYahoo\\s+Sports\\b|\\bCBS\\s+Sports\\b|\\bNBC\\s+Sports\\b|" +
            "\\bFox\\s+Sports\\b|\\bTNT\\s+Sports\\b|\\bBT\\s+Sport\\b|\\bDAZN\\b|" +
            "\\bFrance\\s*24\\b|\\bEuronews\\b|\\bAl\\s+Jazeera\\b|\\bAl\\s+Arabiya\\b|" +
            "\\bKooora\\b|\\bFilGoal\\b|\\bYallaKora\\b|\\bErem\\s+News\\b|\\bArriyadiyah\\b|\\bwinwin\\b|" +
            "بي\\s*بي\\s*سي\\s*(?:عربي|سبورتس|سبورت)?|" +
            "سكاي\\s*نيوز\\s*(?:عربية)?|سكاي\\s*سبورتس?|الغارديان|الجارديان|" +
            "إي\\s*إس\\s*بي\\s*إن|رويترز|وكالة\\s*فرانس\\s*برس|فرانس\\s*برس|أسوشيتد\\s*برس|" +
            "كووورة|كورة\\s*بوابة|في\\s*الجول|فيلجول|يلا\\s*كورة|يلاكورة|وين\\s*وين|" +
            "إرم\\s*نيوز|العين\\s*(?:الإخبارية|الرياضية)|الشرق\\s*الأوسط|الشرق\\s*رياضة|" +
            "سبورت\\s*360|هاي\\s*كورة|القاهرة\\s*24|اليوم\\s*السابع|المصري\\s*اليوم|" +
            "صدى\\s*البلد|مصراوي|بوابة\\s*الأهرام|الأهرام\\s*الرياضي|الوطن\\s*سبورت|" +
            "الجزيرة\\s*نت|العربية\\s*نت|سبوتنيك|روسيا\\s*اليوم|دويتشه\\s*فيله|" +
            "الأناضول|عربي\\s*21|عربي\\s*بوست|إندبندنت\\s*عربية|مونت\\s*كارلو|سوبر\\s*كورة" +
            ")"
    )

    private val urlOrDomainRegex = Regex(
        "(?i)(?:https?://\\S+|www\\.\\S+|\\b[a-z0-9-]+\\.(?:com|net|org|co\\.uk|uk|tv|info|me|io|news|sport|sports|fr|es|de|it|pt|tr|ae|sa|eg|qa|ma|dz|tn|lb|jo|kw|bh|om|ps|iq)(?:/\\S*)?)"
    )

    private fun stripAllSiteNames(
        text: String,
        extraSource: String = "",
        forceStripTrailingPublisher: Boolean = false
    ): String {
        var result = text.trim()
        if (result.isEmpty()) return ""

        // 1. Strip exact dynamic RSS <source> or feed default name
        if (extraSource.isNotBlank() && extraSource.length >= 2) {
            val escaped = Regex.escape(extraSource.trim())
            result = result
                .replace(Regex("(?i)\\s*[-–—|•:]\\s*$escaped\\s*$"), "")
                .replace(Regex("(?i)^\\s*$escaped\\s*[-–—|•:]\\s*"), "")
                .replace(Regex("(?i)[(\\[{]\\s*$escaped\\s*[)\\]}]"), "")
                .replace(Regex("(?i)(?:المصدر|مصدر|source|via|from|عبر)\\s*[:\\-–]?\\s*$escaped"), "")
                .replace(Regex("(?i)\\b$escaped\\b"), "")
                .trim()
            if (result.equals(extraSource.trim(), ignoreCase = true)) return ""
        }

        // 2. Strip trailing publisher suffix (especially for Google News RSS "Headline - SiteName")
        val trailingRegex = Regex("\\s+[-–—|•]\\s+([^-–—|•]{2,42})$")
        var strippedTrailing = true
        while (strippedTrailing) {
            strippedTrailing = false
            val match = trailingRegex.find(result)
            if (match != null) {
                val tail = match.groupValues[1].trim()
                val looksLikePublisher = forceStripTrailingPublisher ||
                    urlOrDomainRegex.containsMatchIn(tail) ||
                    knownSiteNamesRegex.containsMatchIn(tail) ||
                    tail.contains("موقع") || tail.contains("صحيفة") || tail.contains("وكالة") ||
                    tail.contains("جريدة") || tail.contains("شبكة") || tail.contains("بوابة") ||
                    tail.contains("نيوز") || tail.contains("أخبار") ||
                    tail.contains("news", ignoreCase = true) || tail.contains("times", ignoreCase = true) ||
                    tail.contains("post", ignoreCase = true) || tail.contains("sport", ignoreCase = true) ||
                    tail.contains("media", ignoreCase = true) || tail.contains("journal", ignoreCase = true)
                if (looksLikePublisher) {
                    result = result.removeRange(match.range).trim()
                    strippedTrailing = true
                }
            }
        }

        // 3. Strip source attribution prefixes/clauses, URLs, bare domains, and known website names
        result = result
            .replace(Regex("(?iu)(?:^|\\s)(?:(?:المصدر|مصدر|source|via)\\s*[:\\-–]|نقلاً\\s*عن|بحسب\\s*موقع|وفقاً\\s*لموقع|وفق\\s*موقع)\\s*[^\\n.,،؛]{2,36}(?=$|[\\n.,،؛])"), " ")
            .replace(urlOrDomainRegex, " ")
            .replace(knownSiteNamesRegex, " ")
            .replace(Regex("\\(\\s*[-–—|•:,،]*\\s*\\)"), " ")
            .replace(Regex("\\[\\s*[-–—|•:,،]*\\s*]"), " ")
            .replace(Regex("(?m)^\\s*[-–—|•:]+\\s*"), "")
            .replace(Regex("\\s*[-–—|•:]+\\s*$"), "")
            .replace(Regex("\\s+([.,،؛:])"), "$1")
            .replace(Regex("[ \\t]{2,}"), " ")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()

        return result
    }

    private fun cleanHtmlParagraphs(raw: String): String {
        if (raw.isBlank()) return ""
        val withBreaks = raw
            .replace(Regex("(?is)<(script|style|noscript)[^>]*>.*?</\\1>"), " ")
            .replace(Regex("(?is)<br\\s*/?>"), "\n")
            .replace(Regex("(?is)</(p|div|li|h[1-6]|blockquote)>"), "\n\n")
        return cleanHtmlText(withBreaks)
            .lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString("\n\n")
    }

    private val articleBodyCache = ConcurrentHashMap<String, String>()
    private const val BROWSER_UA =
        "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

    suspend fun fetchFullArticleBody(url: String?): String? = withContext(Dispatchers.IO) {
        val rawUrl = url?.trim()?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
            ?: return@withContext null
        articleBodyCache[rawUrl]?.let { return@withContext it }

        // 1. Resolve Google News RSS wrapper URLs (which otherwise return a JS redirect shell)
        val resolvedUrl = if (rawUrl.contains("news.google.com/")) {
            resolveGoogleNewsUrl(rawUrl) ?: rawUrl
        } else {
            rawUrl
        }
        articleBodyCache[resolvedUrl]?.let {
            articleBodyCache[rawUrl] = it
            return@withContext it
        }

        // 2. For ESPN articles, use the direct JSON story API which returns the full article body cleanly
        if (resolvedUrl.contains("espn.com", ignoreCase = true)) {
            val espnStory = fetchEspnStoryBody(resolvedUrl)
            if (!espnStory.isNullOrBlank()) {
                articleBodyCache[rawUrl] = espnStory
                articleBodyCache[resolvedUrl] = espnStory
                return@withContext espnStory
            }
        }

        // 3. Fetch full HTML page with realistic mobile browser headers
        val pagePair = runCatching {
            val req = Request.Builder()
                .url(resolvedUrl)
                .header("User-Agent", BROWSER_UA)
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .header("Accept-Language", "ar,en-US;q=0.9,en;q=0.8")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val finalUrl = resp.request.url.toString()
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) null else (finalUrl to body)
            }
        }.getOrNull() ?: return@withContext null

        val finalUrl = pagePair.first
        val html = pagePair.second

        val hostLabel = runCatching {
            android.net.Uri.parse(finalUrl).host.orEmpty()
                .removePrefix("www.")
                .substringBefore(".")
                .takeIf { it.length >= 3 && it != "news" && it != "sport" && it != "sports" }
                .orEmpty()
        }.getOrDefault("")

        val extracted = extractFullArticleText(html, hostLabel) ?: return@withContext null
        articleBodyCache[rawUrl] = extracted
        articleBodyCache[resolvedUrl] = extracted
        extracted
    }

    private fun resolveGoogleNewsUrl(rssUrl: String): String? {
        return runCatching {
            val req = Request.Builder()
                .url(rssUrl)
                .header("User-Agent", BROWSER_UA)
                .header("Accept-Language", "ar,en-US;q=0.9,en;q=0.8")
                .build()
            val htmlAndUrl = client.newCall(req).execute().use { resp ->
                val landed = resp.request.url.toString()
                if (!landed.contains("news.google.com/")) return@use landed to ""
                if (!resp.isSuccessful) return@use null
                landed to resp.body?.string().orEmpty()
            } ?: return@runCatching null

            if (htmlAndUrl.second.isEmpty() && !htmlAndUrl.first.contains("news.google.com/")) {
                return@runCatching htmlAndUrl.first
            }

            val html = htmlAndUrl.second
            val sg = Regex("data-n-a-sg=\"([^\"]+)\"").find(html)?.groupValues?.get(1) ?: return@runCatching null
            val ts = Regex("data-n-a-ts=\"([^\"]+)\"").find(html)?.groupValues?.get(1) ?: return@runCatching null
            val artId = rssUrl.substringAfterLast("/").substringBefore("?").takeIf { it.isNotBlank() }
                ?: return@runCatching null

            val rprData = JSONArray().apply {
                put("garturlreq")
                put(
                    JSONArray().apply {
                        put(
                            JSONArray().apply {
                                put("X"); put("X")
                                put(JSONArray().apply { put("X"); put("X") })
                                put(JSONObject.NULL); put(JSONObject.NULL)
                                put(1); put(1); put("US:en"); put(JSONObject.NULL); put(1)
                            }
                        )
                        put("X"); put("X"); put(1)
                        put(JSONArray().apply { put(1); put(1); put(1) })
                        put(1); put(1); put(JSONObject.NULL); put(0); put(0); put(JSONObject.NULL); put(0)
                    }
                )
                put(artId)
                put(ts)
                put(sg)
            }
            val innerPayload = JSONArray().apply {
                put(
                    JSONArray().apply {
                        put(
                            JSONArray().apply {
                                put("Fbv4je")
                                put(rprData.toString())
                                put(JSONObject.NULL)
                                put("generic")
                            }
                        )
                    }
                )
            }
            val formBody = FormBody.Builder()
                .add("f.req", innerPayload.toString())
                .build()
            val postReq = Request.Builder()
                .url("https://news.google.com/_/DotsSplashUi/data/batchexecute?rpcids=Fbv4je")
                .header("User-Agent", BROWSER_UA)
                .header("Referer", "https://news.google.com/")
                .post(formBody)
                .build()

            val postText = client.newCall(postReq).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                resp.body?.string()
            } ?: return@runCatching null

            val line = postText.lines().firstOrNull { it.contains("Fbv4je") && it.startsWith("[") }
                ?: return@runCatching null
            val outerArr = JSONArray(line)
            val innerJsonStr = outerArr.optJSONArray(0)?.optString(2).orEmpty()
            if (innerJsonStr.isBlank()) return@runCatching null
            val innerArr = JSONArray(innerJsonStr)
            val targetUrl = innerArr.optString(1).trim()
            if (targetUrl.startsWith("http")) targetUrl else null
        }.getOrNull()
    }

    private fun fetchEspnStoryBody(url: String): String? {
        val idMatch = Regex("(?:story/_/id/|/id/|/story/)(\\d{5,})").find(url)
            ?: return null
        val storyId = idMatch.groupValues[1]
        val apiUrl = "https://now.core.api.espn.com/v1/sports/news/$storyId"
        val json = getJson(apiUrl, ttlMs = NEWS_RSS_TTL_MS) ?: return null
        val headlines = json.optJSONArray("headlines") ?: return null
        val storyHtml = headlines.optJSONObject(0)?.optString("story").orEmpty()
        if (storyHtml.isBlank()) return null

        val cleaned = cleanHtmlParagraphs(storyHtml)
        val filtered = cleaned.split("\n\n")
            .map { stripAllSiteNames(it.trim(), "ESPN", forceStripTrailingPublisher = false) }
            .filter { it.length >= 25 }
            .distinct()
            .joinToString("\n\n")
        return filtered.takeIf { it.length >= 120 }
    }

    private fun extractFullArticleText(html: String, hostLabel: String = ""): String? {
        val fromJsonLd = extractArticleBodyFromJsonLd(html, hostLabel)
        val fromParagraphs = extractBestParagraphBlock(html, hostLabel)

        val best = listOfNotNull(fromJsonLd, fromParagraphs)
            .maxByOrNull { it.length }
        if (!best.isNullOrBlank() && best.length >= 140) return best

        // Fallback to og:description if page is JS-rendered
        val ogDesc = Regex("(?is)<meta[^>]+property=[\"']og:description[\"'][^>]+content=[\"']([^\"']+)[\"']")
            .find(html)?.groupValues?.get(1)
            ?: Regex("(?is)<meta[^>]+content=[\"']([^\"']+)[\"'][^>]+property=[\"']og:description[\"']")
                .find(html)?.groupValues?.get(1)
        if (!ogDesc.isNullOrBlank()) {
            val cleanedOg = stripAllSiteNames(cleanHtmlText(ogDesc), hostLabel, forceStripTrailingPublisher = false)
            if (cleanedOg.length >= 100) return cleanedOg
        }
        return best
    }

    private fun extractArticleBodyFromJsonLd(html: String, hostLabel: String): String? {
        val candidates = mutableListOf<String>()
        val scriptRegex = Regex("(?is)<script[^>]*type=[\"']application/ld\\+json[\"'][^>]*>(.*?)</script>")
        for (m in scriptRegex.findAll(html)) {
            val rawJson = m.groupValues[1].trim()
            if (rawJson.isBlank()) continue
            runCatching {
                when {
                    rawJson.startsWith("{") -> collectArticleBodies(JSONObject(rawJson), candidates)
                    rawJson.startsWith("[") -> {
                        val arr = JSONArray(rawJson)
                        for (i in 0 until arr.length()) {
                            arr.optJSONObject(i)?.let { collectArticleBodies(it, candidates) }
                        }
                    }
                }
            }
        }
        val rawBest = candidates.maxByOrNull { it.length } ?: return null
        val formatted = cleanHtmlParagraphs(rawBest)
            .split("\n\n")
            .map { stripAllSiteNames(it.trim(), hostLabel, forceStripTrailingPublisher = false) }
            .filter { it.length >= 25 }
            .distinct()
            .joinToString("\n\n")
        return formatted.takeIf { it.length >= 160 }
    }

    private fun collectArticleBodies(obj: JSONObject, out: MutableList<String>) {
        val body = obj.optString("articleBody").trim()
        if (body.length >= 160) out.add(body)
        obj.optJSONArray("@graph")?.let { graph ->
            for (i in 0 until graph.length()) {
                graph.optJSONObject(i)?.let { collectArticleBodies(it, out) }
            }
        }
    }

    private fun extractBestParagraphBlock(html: String, hostLabel: String = ""): String? {
        val stripped = html
            .replace(Regex("(?is)<(script|style|noscript|header|footer|nav|aside|form|svg|iframe)[^>]*>.*?</\\1>"), " ")
            .replace(Regex("(?is)<!--.*?-->"), " ")

        val noiseWords = listOf(
            "cookie", "privacy policy", "terms of use", "all rights reserved",
            "subscribe", "sign up for", "newsletter", "javascript", "accept all",
            "follow us on", "read more on", "read more at", "download the app", "©",
            "skip to content", "accessibility help", "comments are closed", "advertisement",
            "سياسة الخصوصية", "ملفات تعريف الارتباط", "جميع الحقوق محفوظة", "اشترك في النشرة",
            "تابعنا على", "اقرأ أيضاً", "اقرأ ايضا", "اقرأ المزيد", "للمزيد من الأخبار", "شاهد أيضاً",
            "تصفح أيضاً", "قد يهمك أيضاً", "حمل التطبيق", "سجل الدخول"
        )

        fun scoreBlock(blockHtml: String): String? {
            val paragraphs = Regex("(?is)<p[^>]*>(.*?)</p>")
                .findAll(blockHtml)
                .map { cleanHtmlText(it.groupValues[1]).replace(Regex("\\s+"), " ").trim() }
                .filter { p ->
                    p.length >= 30 &&
                        !noiseWords.any { p.lowercase().contains(it) } &&
                        !p.startsWith("http")
                }
                .map { p -> stripAllSiteNames(p, hostLabel, forceStripTrailingPublisher = false) }
                .filter { it.length >= 25 }
                .distinct()
                .take(40)
                .toList()
            val joined = paragraphs.joinToString("\n\n")
            return if (paragraphs.size >= 2 || joined.length >= 220) joined else null
        }

        // Gather all candidate containers rather than blindly picking the first <article> teaser card
        val candidates = mutableListOf<String>()
        val textBlocks = Regex("(?is)<div[^>]*data-component=[\"']text-block[\"'][^>]*>(.*?)</div>")
            .findAll(stripped)
            .map { it.groupValues[1] }
            .joinToString("\n")
        if (textBlocks.isNotBlank()) scoreBlock(textBlocks)?.let { candidates.add(it) }

        Regex("(?is)<article[^>]*>(.*?)</article>").findAll(stripped).forEach { m ->
            scoreBlock(m.groupValues[1])?.let { candidates.add(it) }
        }
        Regex("(?is)<main[^>]*>(.*?)</main>").findAll(stripped).forEach { m ->
            scoreBlock(m.groupValues[1])?.let { candidates.add(it) }
        }
        scoreBlock(stripped)?.let { candidates.add(it) }

        return candidates.maxByOrNull { it.length }
    }

    private fun formatRssDateAgo(pubDate: String): Pair<String, String> {
        return runCatching {
            val sdf = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US)
            val parsed = sdf.parse(pubDate) ?: return@runCatching ("اليوم" to "Today")
            val mins = ((System.currentTimeMillis() - parsed.time) / 60000L).coerceAtLeast(1)
            when {
                mins < 60 -> "منذ $mins د" to "${mins}m ago"
                mins < 1440 -> "منذ ${mins / 60} س" to "${mins / 60}h ago"
                else -> "منذ ${mins / 1440} ي" to "${mins / 1440}d ago"
            }
        }.getOrDefault("اليوم" to "Today")
    }

    private fun parseNews(slug: String, forceRefresh: Boolean = false): List<NewsArticle> {
        val url = "$BASE_SITE/$slug/news?limit=6"
        val root = getJson(url, ttlMs = NEWS_RSS_TTL_MS, forceRefresh = forceRefresh) ?: return emptyList()
        val arr = root.optJSONArray("articles") ?: return emptyList()
        val out = mutableListOf<NewsArticle>()

        for (i in 0 until arr.length()) {
            val a = arr.optJSONObject(i) ?: continue
            val rawHeadline = a.optString("headline").trim()
            val headline = stripAllSiteNames(rawHeadline, "ESPN", forceStripTrailingPublisher = false)
            if (headline.isEmpty()) continue
            val rawDescription = a.optString("description").trim()
            val description = stripAllSiteNames(rawDescription, "ESPN", forceStripTrailingPublisher = false)
            if (!isFootballOnly(headline, description, requirePositiveMatch = false)) continue
            val published = a.optString("published")
            val timeLabel = formatPublishedAgo(published)
            val link = a.optJSONObject("links")?.optJSONObject("web")?.optString("href").orEmpty().ifBlank { null }
            val imageUrl = a.optJSONArray("images")?.optJSONObject(0)?.optString("url").orEmpty().ifBlank { null }

            val lower = (headline + " " + description).lowercase()
            val cat = when {
                lower.contains("transfer") || lower.contains("sign") || lower.contains("bid") || lower.contains("deal") -> "transfers"
                lower.contains("analysis") || lower.contains("tactic") || lower.contains("why ") || lower.contains("how ") -> "analysis"
                else -> "matches"
            }

            val fallbackImg = when (cat) {
                "transfers" -> R.drawable.img_news_transfer_1798042456046
                "analysis" -> R.drawable.img_news_match_1798042454959
                else -> R.drawable.img_news_hero_1798042454973
            }

            out.add(
                NewsArticle(
                    id = "news_${slug}_${a.optString("dataSourceIdentifier").ifBlank { "$i" }}_${headline.hashCode()}",
                    titleAr = headline,
                    titleEn = headline,
                    summaryAr = description.ifBlank { headline },
                    summaryEn = description.ifBlank { headline },
                    bodyAr = description.ifBlank { headline },
                    bodyEn = description.ifBlank { headline },
                    timeAgoAr = timeLabel.first,
                    timeAgoEn = timeLabel.second,
                    category = cat,
                    teamIds = emptyList(),
                    imageRes = fallbackImg,
                    isHero = false,
                    imageUrl = imageUrl,
                    articleUrl = link,
                    isFromApi = true
                )
            )
        }
        return out
    }

    suspend fun fetchStandings(league: League): List<StandingRow> = withContext(Dispatchers.IO) {
        if (league.scores365Id > 0) return@withContext LiveSports365Api.fetchStandings(league)
        if (league.espnSlug.isBlank()) return@withContext emptyList()
        val url = "$BASE_V2/${league.espnSlug}/standings"
        val root = getJson(url, ttlMs = STANDINGS_TTL_MS) ?: return@withContext emptyList()
        val entries = root.optJSONArray("children")
            ?.optJSONObject(0)
            ?.optJSONObject("standings")
            ?.optJSONArray("entries")
            ?: return@withContext emptyList()

        val rows = mutableListOf<StandingRow>()
        for (i in 0 until entries.length()) {
            val e = entries.optJSONObject(i) ?: continue
            val teamJson = e.optJSONObject("team") ?: continue
            val logoUrl = teamJson.optJSONArray("logos")?.optJSONObject(0)?.optString("href").orEmpty().ifBlank { null }
            val teamId = teamJson.optString("id")
            val name = teamJson.optString("displayName").ifBlank { teamJson.optString("name") }
            val shortName = teamJson.optString("shortDisplayName").ifBlank { name }
            val abbr = teamJson.optString("abbreviation").ifBlank { name.take(3).uppercase() }

            val registered = SportsRepository.registerDynamicTeam(
                id = "espn_t_$teamId",
                name = name,
                shortName = shortName,
                monogram = abbr.take(3),
                league = league,
                logoUrl = logoUrl
            )

            val stats = e.optJSONArray("stats") ?: continue
            fun statInt(statName: String): Int {
                for (s in 0 until stats.length()) {
                    val so = stats.optJSONObject(s) ?: continue
                    if (so.optString("name") == statName) {
                        return so.optDouble("value", 0.0).toInt()
                    }
                }
                return 0
            }

            val rank = statInt("rank").let { if (it <= 0) i + 1 else it }
            val played = statInt("gamesPlayed")
            val won = statInt("wins")
            val drawn = statInt("ties")
            val lost = statInt("losses")
            val gf = statInt("pointsFor")
            val ga = statInt("pointsAgainst")
            val pts = statInt("points")

            val zone = when {
                rank <= 4 -> "ucl"
                rank == 5 || rank == 6 -> "uel"
                else -> "none"
            }

            rows.add(
                StandingRow(
                    rank = rank,
                    teamId = registered.id,
                    played = played,
                    won = won,
                    drawn = drawn,
                    lost = lost,
                    goalsFor = gf,
                    goalsAgainst = ga,
                    points = pts,
                    zone = zone
                )
            )
        }
        rows.sortedBy { it.rank }
    }

    private fun registerTeamFromJson(competitor: JSONObject, league: League): Team {
        val teamJson = competitor.optJSONObject("team") ?: JSONObject()
        val rawId = teamJson.optString("id").ifBlank { teamJson.optString("name").hashCode().toString() }
        val name = teamJson.optString("displayName").ifBlank { teamJson.optString("name").ifBlank { "Club" } }
        val shortName = teamJson.optString("shortDisplayName").ifBlank { name }
        val abbr = teamJson.optString("abbreviation").ifBlank { shortName.take(3).uppercase() }
        val logo = teamJson.optString("logo").ifBlank {
            teamJson.optJSONArray("logos")?.optJSONObject(0)?.optString("href").orEmpty()
        }.ifBlank { null }

        val hex = teamJson.optString("color").trim()
        val color = runCatching {
            if (hex.isNotBlank()) Color(android.graphics.Color.parseColor("#${hex.removePrefix("#")}"))
            else league.primaryColor
        }.getOrDefault(league.primaryColor)

        return SportsRepository.registerDynamicTeam(
            id = "espn_t_$rawId",
            name = name,
            shortName = shortName,
            monogram = abbr.take(3),
            league = league,
            logoUrl = logo,
            primaryColor = color
        )
    }

    private fun parseKickoffLocal(iso: String): Triple<Int, Int, Int> {
        return runCatching {
            val cleaned = iso.trim()
            val patterns = listOf(
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd'T'HH:mm'Z'",
                "yyyy-MM-dd'T'HH:mm:ssX",
                "yyyy-MM-dd'T'HH:mmX"
            )
            var parsed: java.util.Date? = null
            for (pat in patterns) {
                parsed = runCatching {
                    SimpleDateFormat(pat, Locale.US).apply {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }.parse(cleaned)
                }.getOrNull()
                if (parsed != null) break
            }
            if (parsed == null) return Triple(20, 0, 0)
            val cal = Calendar.getInstance().apply { time = parsed }
            val diffSec = ((parsed.time - System.currentTimeMillis()) / 1000L).toInt().coerceAtLeast(0)
            Triple(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), diffSec)
        }.getOrDefault(Triple(20, 0, 0))
    }

    private fun formatPublishedAgo(iso: String): Pair<String, String> {
        return runCatching {
            val pattern = if (iso.length > 20) "yyyy-MM-dd'T'HH:mm:ss'Z'" else "yyyy-MM-dd'T'HH:mm'Z'"
            val sdf = SimpleDateFormat(pattern, Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
            val parsed = sdf.parse(iso.take(20).let { if (it.endsWith("Z")) it else "${it}Z" }) ?: return "الآن" to "Now"
            val mins = ((System.currentTimeMillis() - parsed.time) / 60000L).coerceAtLeast(1)
            when {
                mins < 60 -> "منذ $mins د" to "${mins}m ago"
                mins < 1440 -> "منذ ${mins / 60} س" to "${mins / 60}h ago"
                else -> "منذ ${mins / 1440} ي" to "${mins / 1440}d ago"
            }
        }.getOrDefault("اليوم" to "Today")
    }

    suspend fun fetchMatchSummary(
        league: League,
        eventId: String,
        homeTeamId: String
    ): MatchSummaryData? = withContext(Dispatchers.IO) {
        if (eventId.startsWith("s365_") || league.scores365Id > 0) {
            return@withContext LiveSports365Api.fetchMatchSummary(league, eventId, homeTeamId)
        }
        if (league.espnSlug.isBlank() || eventId.isBlank()) return@withContext null
        val url = "$BASE_SITE/${league.espnSlug}/summary?event=$eventId"
        val root = getJson(url) ?: return@withContext null

        // Venue, attendance, referee
        val gameInfo = root.optJSONObject("gameInfo")
        val venue = gameInfo?.optJSONObject("venue")?.optString("fullName")?.ifBlank { null }
        val attendance = gameInfo?.optInt("attendance", 0)?.takeIf { it > 0 }
        val referee = gameInfo?.optJSONArray("officials")
            ?.optJSONObject(0)
            ?.optString("fullName")
            ?.ifBlank { null }

        // Team Boxscore stats
        val statMap = listOf(
            "possessionPct" to ("الاستحواذ" to "Possession"),
            "totalShots" to ("التسديدات" to "Total Shots"),
            "shotsOnTarget" to ("تسديدات على المرمى" to "Shots on Target"),
            "wonCorners" to ("الركنيات" to "Corners"),
            "foulsCommitted" to ("الأخطاء" to "Fouls"),
            "yellowCards" to ("بطاقات صفراء" to "Yellow Cards"),
            "redCards" to ("بطاقات حمراء" to "Red Cards"),
            "offsides" to ("التسلل" to "Offsides"),
            "saves" to ("تصديات الحارس" to "Saves")
        )

        val stats = mutableListOf<MatchStatItem>()
        val boxTeams = root.optJSONObject("boxscore")?.optJSONArray("teams")
        if (boxTeams != null && boxTeams.length() >= 2) {
            val t0 = boxTeams.optJSONObject(0)
            val t1 = boxTeams.optJSONObject(1)
            val t0IsHome = "espn_t_${t0?.optJSONObject("team")?.optString("id")}" == homeTeamId
            val homeStatsArr = (if (t0IsHome) t0 else t1)?.optJSONArray("statistics")
            val awayStatsArr = (if (t0IsHome) t1 else t0)?.optJSONArray("statistics")

            fun findStat(arr: JSONArray?, key: String): String? {
                if (arr == null) return null
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    if (o.optString("name") == key) return o.optString("displayValue").ifBlank { null }
                }
                return null
            }

            statMap.forEach { (key, labels) ->
                val hv = findStat(homeStatsArr, key) ?: return@forEach
                val av = findStat(awayStatsArr, key) ?: return@forEach
                val hNum = hv.replace("%", "").toFloatOrNull() ?: 0f
                val aNum = av.replace("%", "").toFloatOrNull() ?: 0f
                val displayH = if (key == "possessionPct" && !hv.contains("%")) "$hv%" else hv
                val displayA = if (key == "possessionPct" && !av.contains("%")) "$av%" else av
                stats.add(MatchStatItem(labels.first, labels.second, displayH, displayA, hNum, aNum))
            }
        }

        // Lineups / Rosters + Substitutes
        var homeFormation: String? = null
        var awayFormation: String? = null
        var homeLineup: List<PitchPlayerNode> = emptyList()
        var awayLineup: List<PitchPlayerNode> = emptyList()
        var homeSubs: List<SubPlayerItem> = emptyList()
        var awaySubs: List<SubPlayerItem> = emptyList()
        val rosters = root.optJSONArray("rosters")
        if (rosters != null) {
            for (r in 0 until rosters.length()) {
                val ro = rosters.optJSONObject(r) ?: continue
                val isHome = ro.optString("homeAway") == "home"
                val formation = ro.optString("formation").ifBlank { null }
                val entries = ro.optJSONArray("roster")
                val nodes = parseRosterToNodes(entries)
                val subs = parseSubsFromRoster(entries)
                if (isHome) {
                    homeFormation = formation
                    homeLineup = nodes
                    homeSubs = subs
                } else {
                    awayFormation = formation
                    awayLineup = nodes
                    awaySubs = subs
                }
            }
        }

        // Key Events + Play-by-Play Commentary
        val events = mutableListOf<MatchEvent>()
        val commentary = mutableListOf<CommentaryItem>()
        val keyEvents = root.optJSONArray("keyEvents")
        if (keyEvents != null) {
            for (i in 0 until keyEvents.length()) {
                val ev = keyEvents.optJSONObject(i) ?: continue
                val typeText = ev.optJSONObject("type")?.optString("text").orEmpty()
                val textLower = typeText.lowercase()
                val isGoal = ev.optBoolean("scoringPlay") || textLower.contains("goal")
                val isRed = textLower.contains("red card")
                val isYellow = textLower.contains("yellow card")
                val clock = ev.optJSONObject("clock")?.optString("displayValue").orEmpty()
                val commentaryText = ev.optString("text").ifBlank { typeText }
                if (commentaryText.isNotBlank()) {
                    commentary.add(
                        CommentaryItem(
                            minuteLabel = clock.ifBlank { "•" },
                            text = commentaryText,
                            isScoring = isGoal,
                            isCard = isRed || isYellow
                        )
                    )
                }

                if (!isGoal && !isRed && !isYellow) continue
                val min = Regex("(\\d+)").find(clock)?.groupValues?.get(1)?.toIntOrNull() ?: continue
                val teamId = ev.optJSONObject("team")?.optString("id").orEmpty()
                val isHome = "espn_t_$teamId" == homeTeamId
                val athlete = ev.optJSONArray("participants")
                    ?.optJSONObject(0)
                    ?.optJSONObject("athlete")
                    ?.optString("displayName")
                    ?.ifBlank { null } ?: if (isGoal) "Goal" else "Card"
                val evType = when {
                    isGoal -> "goal"
                    isRed -> "red"
                    else -> "yellow"
                }
                events.add(MatchEvent(min, isHome, evType, athlete, athlete))
            }
        }

        // Real Head-to-Head History (headToHeadGames)
        val h2hList = mutableListOf<H2HMatch>()
        val h2hRoot = root.optJSONArray("headToHeadGames")
        if (h2hRoot != null) {
            for (g in 0 until h2hRoot.length()) {
                val group = h2hRoot.optJSONObject(g) ?: continue
                val eventsArr = group.optJSONArray("events") ?: continue
                for (i in 0 until eventsArr.length()) {
                    val item = eventsArr.optJSONObject(i) ?: continue
                    val score = item.optString("score").ifBlank { continue }
                    val rawDate = item.optString("gameDate").take(10)
                    val comp = item.optString("leagueName").ifBlank { league.nameEn }
                    val vsName = item.optString("opponentName").ifBlank { continue }
                    val homeAway = item.optString("atVs")
                    val teamObj = group.optJSONObject("team")?.optString("shortDisplayName")
                        ?: group.optJSONObject("team")?.optString("displayName")
                        ?: "Team"
                    val (hName, aName) = if (homeAway.contains("vs", ignoreCase = true)) {
                        teamObj to vsName
                    } else {
                        vsName to teamObj
                    }
                    h2hList.add(H2HMatch(rawDate, hName, aName, score, comp))
                }
                if (h2hList.isNotEmpty()) break
            }
        }

        // Real Form Strings from header competitors (if ESPN returns form)
        var homeForm: List<FormResult> = emptyList()
        var awayForm: List<FormResult> = emptyList()
        val headerCompetitors = root.optJSONObject("header")
            ?.optJSONArray("competitions")
            ?.optJSONObject(0)
            ?.optJSONArray("competitors")
        if (headerCompetitors != null) {
            for (c in 0 until headerCompetitors.length()) {
                val co = headerCompetitors.optJSONObject(c) ?: continue
                val formStr = co.optString("form").uppercase()
                val parsedForm = formStr.mapNotNull { ch ->
                    when (ch) {
                        'W' -> FormResult.W
                        'D', 'T' -> FormResult.D
                        'L' -> FormResult.L
                        else -> null
                    }
                }.take(5)
                if (co.optString("homeAway") == "home") homeForm = parsedForm
                else awayForm = parsedForm
            }
        }

        // Win Probability / Predictor (if ESPN includes it)
        var homeProb: Float? = null
        var drawProb: Float? = null
        var awayProb: Float? = null
        val predictor = root.optJSONObject("predictor")
        if (predictor != null) {
            val hPct = predictor.optJSONObject("homeTeam")?.optString("gameProjection")?.toFloatOrNull()
            val aPct = predictor.optJSONObject("awayTeam")?.optString("gameProjection")?.toFloatOrNull()
            if (hPct != null && aPct != null) {
                homeProb = (hPct / 100f).coerceIn(0.05f, 0.90f)
                awayProb = (aPct / 100f).coerceIn(0.05f, 0.90f)
                drawProb = (1f - homeProb - awayProb).coerceAtLeast(0.05f)
            }
        }

        MatchSummaryData(
            stats = stats,
            referee = referee,
            venue = venue,
            attendance = attendance,
            homeFormation = homeFormation,
            awayFormation = awayFormation,
            homeLineup = homeLineup,
            awayLineup = awayLineup,
            homeSubs = homeSubs,
            awaySubs = awaySubs,
            events = events.sortedBy { it.minute },
            commentary = commentary.reversed(),
            headToHead = h2hList.take(5),
            homeForm = homeForm,
            awayForm = awayForm,
            homeWinProb = homeProb,
            drawProb = drawProb,
            awayWinProb = awayProb
        )
    }

    private fun parseSubsFromRoster(entries: JSONArray?): List<SubPlayerItem> {
        if (entries == null) return emptyList()
        val subs = mutableListOf<SubPlayerItem>()
        for (i in 0 until entries.length()) {
            val e = entries.optJSONObject(i) ?: continue
            if (e.optBoolean("starter", false)) continue
            val athlete = e.optJSONObject("athlete") ?: continue
            val fullName = athlete.optString("displayName").ifBlank { athlete.optString("fullName") }
            val name = athlete.optString("shortName").ifBlank { fullName.ifBlank { continue } }
            val num = e.optString("jersey").toIntOrNull() ?: 0
            val pos = e.optJSONObject("position")?.optString("abbreviation").orEmpty().ifBlank { "SUB" }
            val athleteId = athlete.optString("id").ifBlank { null }
            val headshot = athlete.optJSONObject("headshot")?.optString("href")?.ifBlank { null }
                ?: athleteId?.takeIf { it.all(Char::isDigit) }
                    ?.let { "https://a.espncdn.com/i/headshots/soccer/players/full/$it.png" }
            subs.add(
                SubPlayerItem(
                    name = name,
                    number = num,
                    position = pos,
                    espnAthleteId = athleteId,
                    headshotUrl = headshot,
                    fullNameEn = fullName.ifBlank { name }
                )
            )
        }
        return subs.take(12)
    }

    private fun parseRosterToNodes(entries: JSONArray?): List<PitchPlayerNode> {
        if (entries == null) return emptyList()
        data class StarterEntry(
            val shortName: String,
            val fullName: String,
            val num: Int,
            val pos: String,
            val athleteId: String?,
            val headshot: String?
        )
        val starters = mutableListOf<StarterEntry>()
        for (i in 0 until entries.length()) {
            val e = entries.optJSONObject(i) ?: continue
            if (!e.optBoolean("starter", false)) continue
            val athlete = e.optJSONObject("athlete") ?: continue
            val fullName = athlete.optString("displayName").ifBlank { athlete.optString("fullName") }
            val name = athlete.optString("shortName").ifBlank { fullName.ifBlank { "Player" } }
            val num = e.optString("jersey").toIntOrNull() ?: (i + 1)
            val pos = e.optJSONObject("position")?.optString("abbreviation").orEmpty().ifBlank { "CM" }
            val athleteId = athlete.optString("id").ifBlank { null }
            val headshot = athlete.optJSONObject("headshot")?.optString("href")?.ifBlank { null }
                ?: athleteId?.takeIf { it.all(Char::isDigit) }
                    ?.let { "https://a.espncdn.com/i/headshots/soccer/players/full/$it.png" }
            starters.add(StarterEntry(name, fullName.ifBlank { name }, num, pos, athleteId, headshot))
        }
        if (starters.isEmpty()) return emptyList()

        val gks = starters.filter { it.pos.startsWith("G") }
        val defs = starters.filter { it.pos in listOf("D", "DF", "CB", "LB", "RB", "CD", "WB", "LWB", "RWB") || it.pos.endsWith("B") }
        val fwds = starters.filter { it.pos in listOf("F", "FW", "ST", "CF", "LW", "RW", "SS", "LF", "RF") }
        val used = (gks + defs + fwds).toSet()
        val mids = starters.filter { it !in used }

        val nodes = mutableListOf<PitchPlayerNode>()
        fun placeRow(list: List<StarterEntry>, y: Float) {
            if (list.isEmpty()) return
            list.forEachIndexed { idx, s ->
                val x = if (list.size == 1) 0.5f else 0.14f + (0.72f * idx / (list.size - 1))
                nodes.add(
                    PitchPlayerNode(
                        playerId = null,
                        nameAr = s.shortName,
                        nameEn = s.shortName,
                        number = s.num,
                        positionCode = s.pos,
                        xFraction = x,
                        yFraction = y,
                        espnAthleteId = s.athleteId,
                        headshotUrl = s.headshot,
                        fullNameEn = s.fullName
                    )
                )
            }
        }
        placeRow(gks.take(1), 0.89f)
        placeRow(defs.take(5), 0.71f)
        placeRow(mids.take(5), 0.48f)
        placeRow(fwds.take(4), 0.20f)
        return nodes
    }

    suspend fun fetchTeamLiveData(league: League, espnTeamId: String): TeamLiveData? = withContext(Dispatchers.IO) {
        if (league.espnSlug.isBlank() || espnTeamId.isBlank()) return@withContext null
        coroutineScope {
            val infoDeferred = async { getJson("$BASE_SITE/${league.espnSlug}/teams/$espnTeamId") }
            val rosterDeferred = async { getJson("$BASE_SITE/${league.espnSlug}/teams/$espnTeamId/roster") }
            val scheduleDeferred = async { getJson("$BASE_SITE/${league.espnSlug}/teams/$espnTeamId/schedule") }

            val infoJson = infoDeferred.await()?.optJSONObject("team")
            val venueName = infoJson?.optJSONObject("franchise")?.optJSONObject("venue")?.optString("fullName")?.ifBlank { null }
            val recordSummary = infoJson?.optJSONObject("record")?.optJSONArray("items")?.optJSONObject(0)?.optString("summary")?.ifBlank { null }

            val rosterRoot = rosterDeferred.await()
            val coachName = rosterRoot?.optJSONArray("coach")?.optJSONObject(0)?.let {
                "${it.optString("firstName")} ${it.optString("lastName")}".trim().ifBlank { null }
            }
            val rosterList = mutableListOf<LiveRosterPlayer>()
            val athletes = rosterRoot?.optJSONArray("athletes")
            if (athletes != null) {
                for (i in 0 until athletes.length()) {
                    val a = athletes.optJSONObject(i) ?: continue
                    val fullName = a.optString("fullName").ifBlank { a.optString("displayName").ifBlank { continue } }
                    val num = a.optString("jersey").toIntOrNull() ?: 0
                    val posAbbr = a.optJSONObject("position")?.optString("abbreviation").orEmpty().ifBlank { "CM" }
                    val posName = a.optJSONObject("position")?.optString("name").orEmpty().ifBlank { posAbbr }
                    val group = when {
                        posAbbr.startsWith("G") || posName.contains("Goalkeeper", ignoreCase = true) -> PlayerPositionGroup.GOALKEEPER
                        posAbbr in listOf("D", "DF", "CB", "LB", "RB", "WB", "CD") || posName.contains("Defender", ignoreCase = true) -> PlayerPositionGroup.DEFENDER
                        posAbbr in listOf("F", "FW", "ST", "CF", "LW", "RW", "SS") || posName.contains("Forward", ignoreCase = true) || posName.contains("Attacker", ignoreCase = true) -> PlayerPositionGroup.ATTACKER
                        else -> PlayerPositionGroup.MIDFIELDER
                    }
                    val age = a.optInt("age", 0).takeIf { it > 0 }
                    val nat = a.optJSONObject("citizenship")?.optString("displayName")
                        ?: a.optJSONObject("birthPlace")?.optString("country")
                        ?: ""
                    val athleteId = a.optString("id").ifBlank { "p_$i" }
                    val headshot = a.optJSONObject("headshot")?.optString("href")?.ifBlank { null }
                        ?: athleteId.takeIf { it.isNotBlank() && it.all(Char::isDigit) }
                            ?.let { "https://a.espncdn.com/i/headshots/soccer/players/full/$it.png" }
                    val heightIn = a.optDouble("height", Double.NaN)
                    val heightCm = if (!heightIn.isNaN() && heightIn > 40 && heightIn < 95) (heightIn * 2.54).toInt()
                    else parseHeightCm(a.optString("displayHeight"))
                    val weightLb = a.optDouble("weight", Double.NaN)
                    val weightKg = if (!weightLb.isNaN() && weightLb > 80 && weightLb < 320) (weightLb * 0.453592).toInt()
                    else parseWeightKg(a.optString("displayWeight"))
                    val inlineStats = a.optJSONObject("statistics")?.let { parseLivePlayerStats(it) }
                    rosterList.add(
                        LiveRosterPlayer(
                            id = athleteId,
                            name = fullName,
                            number = num,
                            position = posName,
                            positionGroup = group,
                            age = age,
                            nationality = nat,
                            headshotUrl = headshot,
                            heightCm = heightCm,
                            weightKg = weightKg,
                            stats = inlineStats
                        )
                    )
                }
            }

            val fixturesList = mutableListOf<TeamFixtureItem>()
            val events = scheduleDeferred.await()?.optJSONArray("events")
            if (events != null) {
                for (i in 0 until events.length()) {
                    val ev = events.optJSONObject(i) ?: continue
                    val comp = ev.optJSONArray("competitions")?.optJSONObject(0) ?: continue
                    val comps = comp.optJSONArray("competitors") ?: continue
                    var mine: JSONObject? = null
                    var opp: JSONObject? = null
                    for (c in 0 until comps.length()) {
                        val item = comps.optJSONObject(c) ?: continue
                        if (item.optJSONObject("team")?.optString("id") == espnTeamId) mine = item else opp = item
                    }
                    if (opp == null) continue
                    val oppTeam = opp.optJSONObject("team") ?: continue
                    val oppName = oppTeam.optString("shortDisplayName").ifBlank { oppTeam.optString("displayName") }
                    val oppLogo = oppTeam.optJSONArray("logos")?.optJSONObject(0)?.optString("href")?.ifBlank { null }
                    val statusType = comp.optJSONObject("status")?.optJSONObject("type")
                    val completed = statusType?.optBoolean("completed") ?: false
                    val isHome = mine?.optString("homeAway") == "home"
                    val myScore = mine?.optJSONObject("score")?.optString("displayValue") ?: mine?.optString("score").orEmpty()
                    val oppScore = opp.optJSONObject("score")?.optString("displayValue") ?: opp.optString("score").orEmpty()
                    val dateIso = ev.optString("date").take(10)
                    val scoreOrTime = if (completed && myScore.isNotBlank() && oppScore.isNotBlank()) {
                        if (isHome) "$myScore - $oppScore" else "$oppScore - $myScore"
                    } else {
                        statusType?.optString("shortDetail")?.ifBlank { dateIso } ?: dateIso
                    }
                    val compName = ev.optJSONObject("seasonType")?.optString("name")?.ifBlank { league.nameEn } ?: league.nameEn
                    fixturesList.add(
                        TeamFixtureItem(
                            id = ev.optString("id").ifBlank { "fx_$i" },
                            dateLabel = dateIso,
                            opponentName = oppName,
                            opponentLogo = oppLogo,
                            scoreOrTime = scoreOrTime,
                            isHome = isHome,
                            isFinished = completed,
                            competition = compName
                        )
                    )
                }
            }

            if (rosterList.isEmpty() && fixturesList.isEmpty() && coachName == null && venueName == null) {
                null
            } else {
                TeamLiveData(
                    roster = rosterList,
                    fixtures = fixturesList.take(12),
                    coachName = coachName,
                    venueName = venueName,
                    recordSummary = recordSummary
                )
            }
        }
    }

    suspend fun fetchLeagueLeaders(league: League): LeagueLeadersData? = withContext(Dispatchers.IO) {
        if (league.scores365Id > 0) return@withContext LiveSports365Api.fetchLeagueLeaders(league)
        if (league.espnSlug.isBlank()) return@withContext null
        val curYear = Calendar.getInstance().get(Calendar.YEAR)
        val candidateUrls = listOf(
            "$BASE_SITE/${league.espnSlug}/statistics",
            "$BASE_SITE/${league.espnSlug}/leaders",
            "https://site.web.api.espn.com/apis/site/v3/sports/soccer/${league.espnSlug}/leaders",
            "https://sports.core.api.espn.com/v2/sports/soccer/leagues/${league.espnSlug}/seasons/$curYear/types/1/leaders",
            "https://sports.core.api.espn.com/v2/sports/soccer/leagues/${league.espnSlug}/seasons/${curYear - 1}/types/1/leaders"
        )

        val scorers = mutableListOf<ScorerStat>()
        val assists = mutableListOf<ScorerStat>()

        for (url in candidateUrls) {
            val statsRoot = getJson(url, ttlMs = STANDINGS_TTL_MS) ?: continue
            val categories = statsRoot.optJSONArray("stats")
                ?: statsRoot.optJSONArray("categories")
                ?: statsRoot.optJSONArray("leaders")
                ?: statsRoot.optJSONObject("leaders")?.optJSONArray("categories")
                ?: JSONArray()

            for (i in 0 until categories.length()) {
                val cat = categories.optJSONObject(i) ?: continue
                val name = cat.optString("name").lowercase()
                val display = cat.optString("displayName").lowercase()
                val entries = cat.optJSONArray("leaders") ?: continue
                when {
                    scorers.isEmpty() && ((name.contains("goal") && !name.contains("assist") && !name.contains("against")) || display.contains("top scorer") || display == "goals") -> {
                        val parsed = parseLeaderEntries(entries, league)
                        if (parsed.isNotEmpty()) scorers.addAll(parsed)
                    }
                    assists.isEmpty() && (name.contains("assist") || display.contains("assist")) -> {
                        val parsed = parseLeaderEntries(entries, league)
                        if (parsed.isNotEmpty()) assists.addAll(parsed)
                    }
                }
            }
            if (scorers.isNotEmpty() && assists.isNotEmpty()) break
        }

        if (scorers.isEmpty() && assists.isEmpty()) null
        else LeagueLeadersData(scorers = scorers, assists = assists)
    }

    private fun parseLeaderEntries(entries: JSONArray, league: League): List<ScorerStat> {
        val result = mutableListOf<ScorerStat>()
        val limit = entries.length().coerceAtMost(15)
        for (i in 0 until limit) {
            val item = entries.optJSONObject(i) ?: continue
            val athlete = item.optJSONObject("athlete") ?: continue
            val playerName = athlete.optString("displayName")
                .ifBlank { athlete.optString("shortName") }
                .ifBlank { continue }
            val value = item.optDouble("value", Double.NaN).takeIf { !it.isNaN() }?.toInt()
                ?: item.optString("displayValue").trim().toDoubleOrNull()?.toInt()
                ?: continue
            val teamObj = item.optJSONObject("team") ?: athlete.optJSONObject("team")
            val teamId = if (teamObj != null) {
                val espnId = teamObj.optString("id").ifBlank { "lg_${league.id}_$i" }
                val teamName = teamObj.optString("displayName").ifBlank { teamObj.optString("name") }.ifBlank { league.nameEn }
                val shortName = teamObj.optString("shortDisplayName").ifBlank { teamObj.optString("abbreviation") }.ifBlank { teamName.take(12) }
                val abbr = teamObj.optString("abbreviation").ifBlank { shortName.take(3).uppercase() }
                val logo = teamObj.optJSONArray("logos")?.optJSONObject(0)?.optString("href")?.ifBlank { null }
                    ?: teamObj.optString("logo").ifBlank { null }
                SportsRepository.registerDynamicTeam(
                    id = "espn_t_$espnId",
                    name = teamName,
                    shortName = shortName,
                    monogram = abbr,
                    league = league,
                    logoUrl = logo
                ).id
            } else {
                SportsRepository.teams.firstOrNull { it.leagueId == league.id }?.id ?: SportsRepository.teams.first().id
            }
            val athleteId = athlete.optString("id").ifBlank { null }
            val headshotUrl = athlete.optJSONObject("headshot")?.optString("href")?.ifBlank { null }
                ?: athleteId?.takeIf { it.all(Char::isDigit) }
                    ?.let { "https://a.espncdn.com/i/headshots/soccer/players/full/$it.png" }
            val matchedLocalPlayer = SportsRepository.players.find {
                it.nameEn.equals(playerName, ignoreCase = true) ||
                    it.nameEn.contains(playerName.substringAfterLast(' '), ignoreCase = true)
            }
            result.add(
                ScorerStat(
                    rank = i + 1,
                    playerId = matchedLocalPlayer?.id,
                    nameAr = matchedLocalPlayer?.nameAr ?: playerName,
                    nameEn = playerName,
                    teamId = teamId,
                    value = value,
                    espnAthleteId = athleteId,
                    headshotUrl = headshotUrl
                )
            )
        }
        return result
    }

    private val playerStatsCache = ConcurrentHashMap<String, LivePlayerStats>()

    suspend fun fetchPlayerLiveStats(leagueSlug: String, athleteId: String): LivePlayerStats? = withContext(Dispatchers.IO) {
        val cleanId = athleteId.trim()
        if (cleanId.isBlank() || !cleanId.all(Char::isDigit)) return@withContext null
        val cacheKey = "${leagueSlug}_$cleanId"
        playerStatsCache[cacheKey]?.let { return@withContext it }

        val curYear = Calendar.getInstance().get(Calendar.YEAR)
        val candidateUrls = buildList {
            if (leagueSlug.isNotBlank()) {
                add("https://site.web.api.espn.com/apis/common/v3/sports/soccer/$leagueSlug/athletes/$cleanId/overview")
                add("https://site.web.api.espn.com/apis/common/v3/sports/soccer/$leagueSlug/athletes/$cleanId/statistics")
                add("https://site.web.api.espn.com/apis/common/v3/sports/soccer/$leagueSlug/athletes/$cleanId/stats")
                add("https://sports.core.api.espn.com/v2/sports/soccer/leagues/$leagueSlug/seasons/$curYear/athletes/$cleanId/statistics")
                add("https://sports.core.api.espn.com/v2/sports/soccer/leagues/$leagueSlug/seasons/${curYear - 1}/athletes/$cleanId/statistics")
                add("$BASE_SITE/$leagueSlug/athletes/$cleanId/statistics")
            }
            add("https://site.web.api.espn.com/apis/common/v3/sports/soccer/athletes/$cleanId/overview")
        }

        for (url in candidateUrls) {
            val json = getJson(url, ttlMs = STANDINGS_TTL_MS) ?: continue
            val parsed = parseLivePlayerStats(json)
            if (parsed != null) {
                playerStatsCache[cacheKey] = parsed
                return@withContext parsed
            }
        }
        null
    }

    private fun parseHeightCm(raw: String): Int? {
        if (raw.isBlank()) return null
        val ftIn = Regex("(\\d+)\\s*'\\s*(\\d+)").find(raw)
        if (ftIn != null) {
            val ft = ftIn.groupValues[1].toIntOrNull() ?: return null
            val inch = ftIn.groupValues[2].toIntOrNull() ?: 0
            return ((ft * 12 + inch) * 2.54).toInt()
        }
        val m = Regex("(\\d\\.\\d{2})\\s*m", RegexOption.IGNORE_CASE).find(raw)
        if (m != null) return ((m.groupValues[1].toDoubleOrNull() ?: return null) * 100).toInt()
        return Regex("(\\d{3})\\s*cm", RegexOption.IGNORE_CASE).find(raw)?.groupValues?.get(1)?.toIntOrNull()
    }

    private fun parseWeightKg(raw: String): Int? {
        if (raw.isBlank()) return null
        val lbs = Regex("(\\d+)\\s*lbs?", RegexOption.IGNORE_CASE).find(raw)?.groupValues?.get(1)?.toIntOrNull()
        if (lbs != null) return (lbs * 0.453592).toInt()
        return Regex("(\\d{2,3})\\s*kg", RegexOption.IGNORE_CASE).find(raw)?.groupValues?.get(1)?.toIntOrNull()
    }

    private fun parseLivePlayerStats(root: JSONObject): LivePlayerStats? {
        val statMap = linkedMapOf<String, String>()
        val labelMap = linkedMapOf<String, String>()

        fun putStat(key: String, displayLabel: String, value: String) {
            val k = key.trim().lowercase()
            val v = value.trim()
            if (k.isBlank() || v.isBlank() || v == "-" || v == "null") return
            if (!statMap.containsKey(k)) {
                statMap[k] = v
                if (displayLabel.isNotBlank()) labelMap[k] = displayLabel.trim()
            }
        }

        // Schema A: { statistics: { names: [...], displayNames: [...], splits: [{ stats: [...] }] } }
        fun readParallelNamesSplits(obj: JSONObject) {
            val names = obj.optJSONArray("names") ?: return
            val displayNames = obj.optJSONArray("displayNames") ?: obj.optJSONArray("labels")
            val splits = obj.optJSONArray("splits") ?: return
            val firstSplit = splits.optJSONObject(0) ?: return
            val vals = firstSplit.optJSONArray("stats") ?: return
            val len = minOf(names.length(), vals.length())
            for (i in 0 until len) {
                val n = names.optString(i)
                val d = displayNames?.optString(i).orEmpty()
                val v = vals.optString(i)
                putStat(n, d, v)
            }
        }

        // Schema B: { categories: [ { stats: [ { name, displayName, displayValue, value } ] } ] }
        fun readCategories(cats: JSONArray?) {
            if (cats == null) return
            for (c in 0 until cats.length()) {
                val cat = cats.optJSONObject(c) ?: continue
                val statsArr = cat.optJSONArray("stats") ?: continue
                for (s in 0 until statsArr.length()) {
                    val item = statsArr.optJSONObject(s) ?: continue
                    val name = item.optString("name").ifBlank { item.optString("abbreviation") }
                    val label = item.optString("displayName").ifBlank { item.optString("shortDisplayName") }
                    val value = item.optString("displayValue").ifBlank { item.optString("value") }
                    putStat(name, label, value)
                }
            }
        }

        readParallelNamesSplits(root)
        root.optJSONObject("statistics")?.let { statsObj ->
            readParallelNamesSplits(statsObj)
            readCategories(statsObj.optJSONArray("categories"))
            readCategories(statsObj.optJSONObject("splits")?.optJSONArray("categories"))
        }
        readCategories(root.optJSONArray("categories"))
        readCategories(root.optJSONObject("splits")?.optJSONArray("categories"))
        root.optJSONArray("stats")?.let { arr ->
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                val name = item.optString("name").ifBlank { item.optString("abbreviation") }
                val label = item.optString("displayName").ifBlank { item.optString("shortDisplayName") }
                val value = item.optString("displayValue").ifBlank { item.optString("value") }
                putStat(name, label, value)
            }
        }

        if (statMap.isEmpty()) return null

        fun intOf(vararg keys: String): Int? {
            for (k in keys) {
                val exact = statMap[k.lowercase()]
                if (exact != null) {
                    val parsed = exact.replace(",", "").toDoubleOrNull()?.toInt()
                    if (parsed != null) return parsed
                }
            }
            for ((mapKey, v) in statMap) {
                if (keys.any { mapKey.equals(it, ignoreCase = true) }) {
                    val parsed = v.replace(",", "").toDoubleOrNull()?.toInt()
                    if (parsed != null) return parsed
                }
            }
            return null
        }

        fun strOf(vararg keys: String): String? {
            for (k in keys) {
                val exact = statMap[k.lowercase()]
                if (exact != null) return exact
            }
            return null
        }

        val usedKeys = setOf(
            "appearances", "gamesplayed", "matches", "gp",
            "starts", "gs", "minutes", "min", "minutesplayed",
            "totalgoals", "goals", "g",
            "goalassists", "assists", "a",
            "totalshots", "shots", "sh",
            "shotsontarget", "sog", "st", "shotsongoal",
            "yellowcards", "yc", "redcards", "rc",
            "foulscommitted", "fc", "foulssuffered", "fs", "foulsdrawn",
            "offsides", "of",
            "saves", "sv", "goalsconceded", "goalsagainst", "ga", "cleansheets", "cs",
            "passpct", "passcompletionpercentage"
        )

        val extra = statMap.entries
            .filter { it.key !in usedKeys && labelMap[it.key] != null && it.value.length <= 10 }
            .take(8)
            .map { (labelMap[it.key] ?: it.key) to it.value }

        val stats = LivePlayerStats(
            appearances = intOf("appearances", "gamesplayed", "matches", "gp"),
            starts = intOf("starts", "gs"),
            minutes = intOf("minutes", "minutesplayed", "min"),
            goals = intOf("totalgoals", "goals", "g"),
            assists = intOf("goalassists", "assists", "a"),
            shots = intOf("totalshots", "shots", "sh"),
            shotsOnTarget = intOf("shotsontarget", "shotsongoal", "sog", "st"),
            yellowCards = intOf("yellowcards", "yc"),
            redCards = intOf("redcards", "rc"),
            foulsCommitted = intOf("foulscommitted", "fc"),
            foulsSuffered = intOf("foulssuffered", "foulsdrawn", "fs"),
            offsides = intOf("offsides", "of"),
            saves = intOf("saves", "sv"),
            goalsConceded = intOf("goalsconceded", "goalsagainst", "ga"),
            cleanSheets = intOf("cleansheets", "cs"),
            passPct = strOf("passpct", "passcompletionpercentage"),
            extraStats = extra
        )

        val hasAny = listOf(
            stats.appearances, stats.starts, stats.minutes, stats.goals, stats.assists,
            stats.shots, stats.shotsOnTarget, stats.yellowCards, stats.redCards,
            stats.foulsCommitted, stats.foulsSuffered, stats.offsides,
            stats.saves, stats.goalsConceded, stats.cleanSheets
        ).any { it != null } || stats.passPct != null || stats.extraStats.isNotEmpty()

        return if (hasAny) stats else null
    }
}
