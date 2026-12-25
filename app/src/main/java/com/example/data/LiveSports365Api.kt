package com.example.data

import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.math.max

/**
 * Live football data provider backed by 365Scores public JSON API (keyless)
 * used for competitions not covered by ESPN such as the Algerian Ligue 1,
 * Algerian Cup, Algerian Super Cup, and Algerian Ligue 2.
 */
object LiveSports365Api {

    private const val BASE_WEB = "https://webws.365scores.com/web"
    private const val IMG_BASE = "https://imagecache.365scores.com/image/upload"
    private const val LANG_AR = 27
    private const val LANG_EN = 1
    private const val SCOREBOARD_LIVE_TTL_MS = 45_000L
    private const val SCOREBOARD_OTHER_TTL_MS = 10 * 60_000L
    private const val STANDINGS_TTL_MS = 5 * 60_000L

    private data class CachedEntry(val body: String, val timestampMs: Long)

    private val cache = ConcurrentHashMap<String, CachedEntry>()
    private val enTeamNames = ConcurrentHashMap<Int, String>()

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private fun getJson(
        url: String,
        ttlMs: Long = 0L,
        forceRefresh: Boolean = false
    ): JSONObject? {
        val now = System.currentTimeMillis()
        if (!forceRefresh && ttlMs > 0L) {
            val cached = cache[url]
            if (cached != null && now - cached.timestampMs < ttlMs) {
                return runCatching { JSONObject(cached.body) }.getOrNull()
            }
        }
        val fetched = runCatching {
            val req = Request.Builder()
                .url(url)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/120.0 Mobile Safari/537.36"
                )
                .header("Accept", "application/json")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                resp.body?.string()
            }
        }.getOrNull()
        val body = if (!fetched.isNullOrBlank()) {
            cache[url] = CachedEntry(fetched, now)
            fetched
        } else {
            cache[url]?.body
        } ?: return null
        return runCatching { JSONObject(body) }.getOrNull()
    }

    private fun competitorLogoUrl(competitorId: Int, imageVersion: Int): String {
        val v = max(1, imageVersion)
        return "$IMG_BASE/f_png,w_128,h_128,c_limit,q_auto:eco,dpr_2,d_Competitors:default1.png/v$v/Competitors/$competitorId"
    }

    private fun athletePhotoUrl(athleteId: Int, imageVersion: Int): String? {
        if (athleteId <= 0) return null
        val v = max(1, imageVersion)
        return "$IMG_BASE/f_png,w_128,h_128,c_limit,q_auto:eco,dpr_2/v$v/Athletes/$athleteId"
    }

    private fun parseColorOrDefault(raw: String?, fallback: Color): Color {
        if (raw.isNullOrBlank()) return fallback
        return runCatching {
            Color(android.graphics.Color.parseColor(raw.trim()))
        }.getOrDefault(fallback)
    }

    private fun registerCompetitor(comp: JSONObject, league: League): Team {
        val compId = comp.optInt("id", 0)
        val nameAr = comp.optString("name").ifBlank { "Club $compId" }
        val nameEn = enTeamNames[compId]?.takeIf { it.isNotBlank() } ?: nameAr
        val symbolic = comp.optString("symbolicName").trim()
        val monogram = symbolic.ifBlank {
            val words = nameEn.split(" ").filter { it.isNotBlank() }
            when {
                words.size >= 2 -> "${words[0].first()}${words[1].first()}"
                else -> nameEn.take(3)
            }.uppercase()
        }.take(3)
        val imgVer = comp.optInt("imageVersion", 1)
        val color = parseColorOrDefault(comp.optString("color"), league.primaryColor)
        return SportsRepository.registerDynamicTeam(
            id = "s365_t_$compId",
            name = nameEn,
            shortName = if (nameEn.length > 18) nameEn.take(18) else nameEn,
            monogram = monogram,
            league = league,
            logoUrl = if (compId > 0) competitorLogoUrl(compId, imgVer) else null,
            primaryColor = color,
            nameAr = nameAr,
            nameEn = nameEn,
            shortNameAr = nameAr,
            shortNameEn = if (nameEn.length > 18) nameEn.take(18) else nameEn
        )
    }

    private fun parseIsoToMillis(iso: String): Long? {
        if (iso.isBlank()) return null
        val cleaned = iso.trim()
            .replace(Regex("\\.\\d+"), "")
            .replace("Z", "+00:00")
        val normalized = if (Regex("[+-]\\d{2}:\\d{2}$").containsMatchIn(cleaned)) {
            cleaned.dropLast(3) + cleaned.takeLast(2)
        } else {
            cleaned
        }
        val patterns = listOf("yyyy-MM-dd'T'HH:mm:ssZ", "yyyy-MM-dd'T'HH:mm:ss")
        for (p in patterns) {
            val parsed = runCatching {
                val sdf = SimpleDateFormat(p, Locale.US)
                if (!p.endsWith("Z")) sdf.timeZone = TimeZone.getTimeZone("UTC")
                sdf.parse(normalized)?.time
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }

    private fun parseKickoffLocal(iso: String): Triple<Int, Int, Int> {
        val ms = parseIsoToMillis(iso) ?: return Triple(20, 0, 0)
        val cal = Calendar.getInstance().apply { timeInMillis = ms }
        val countdownSec = max(0L, (ms - System.currentTimeMillis()) / 1000L).toInt()
        return Triple(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), countdownSec)
    }

    private fun mapStatus(statusGroup: Int, statusText: String): MatchStatus {
        val st = statusText.lowercase()
        return when (statusGroup) {
            3 -> if (st.contains("استراحة") || st.contains("الشوطين") || st.contains("half")) {
                MatchStatus.HALFTIME
            } else {
                MatchStatus.LIVE
            }
            4 -> MatchStatus.FINISHED
            else -> MatchStatus.UPCOMING
        }
    }

    suspend fun fetchMatchesResultForDayOffset(
        dayOffset: Int,
        forceRefresh: Boolean = false
    ): LiveSportsApi.ScoreboardResult = withContext(Dispatchers.IO) {
        val s365Leagues = SportsRepository.leagues.filter { it.scores365Id > 0 }
        if (s365Leagues.isEmpty()) {
            return@withContext LiveSportsApi.ScoreboardResult(emptyList(), false)
        }
        val byCompId = s365Leagues.associateBy { it.scores365Id }
        val csv = byCompId.keys.joinToString(",")
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, dayOffset) }
        val ddmmyyyy = SimpleDateFormat("dd/MM/yyyy", Locale.US).format(cal.time)
        val dateDisplay = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        val tzId = TimeZone.getDefault().id.ifBlank { "Africa/Algiers" }
        val ttl = if (dayOffset == 0) SCOREBOARD_LIVE_TTL_MS else SCOREBOARD_OTHER_TTL_MS

        val urlAr = "$BASE_WEB/games/allscores/?appTypeId=5&langId=$LANG_AR&competitions=$csv&startDate=$ddmmyyyy&endDate=$ddmmyyyy&timezoneName=$tzId"
        val urlEn = "$BASE_WEB/games/allscores/?appTypeId=5&langId=$LANG_EN&competitions=$csv&startDate=$ddmmyyyy&endDate=$ddmmyyyy&timezoneName=$tzId"

        val enRoot = getJson(urlEn, ttlMs = ttl, forceRefresh = forceRefresh)
        val enGames = enRoot?.optJSONArray("games")
        if (enGames != null) {
            for (i in 0 until enGames.length()) {
                val g = enGames.optJSONObject(i) ?: continue
                listOfNotNull(g.optJSONObject("homeCompetitor"), g.optJSONObject("awayCompetitor")).forEach { c ->
                    val cid = c.optInt("id", 0)
                    val cname = c.optString("name")
                    if (cid > 0 && cname.isNotBlank()) enTeamNames[cid] = cname
                }
            }
        }

        val root = getJson(urlAr, ttlMs = ttl, forceRefresh = forceRefresh)
            ?: return@withContext LiveSportsApi.ScoreboardResult(emptyList(), false)
        val games = root.optJSONArray("games")
            ?: return@withContext LiveSportsApi.ScoreboardResult(emptyList(), true)

        val matches = mutableListOf<Match>()
        for (i in 0 until games.length()) {
            val g = games.optJSONObject(i) ?: continue
            val gameId = g.optLong("id", 0L)
            if (gameId <= 0L) continue
            val compId = g.optInt("competitionId", 0)
            val league = byCompId[compId] ?: continue
            val homeObj = g.optJSONObject("homeCompetitor") ?: continue
            val awayObj = g.optJSONObject("awayCompetitor") ?: continue

            val homeTeam = registerCompetitor(homeObj, league)
            val awayTeam = registerCompetitor(awayObj, league)

            val startTime = g.optString("startTime")
            val (hourLocal, minuteLocal, countdownSec) = parseKickoffLocal(startTime)
            val statusGroup = g.optInt("statusGroup", 2)
            val statusText = g.optString("statusText")
            val status = mapStatus(statusGroup, statusText)
            val liveMin = g.optDouble("gameTime", 0.0).toInt().coerceIn(0, 130)

            val rawHomeScore = homeObj.optDouble("score", -1.0)
            val rawAwayScore = awayObj.optDouble("score", -1.0)
            val homeScore = if (rawHomeScore >= 0.0 && status != MatchStatus.UPCOMING) rawHomeScore.toInt() else null
            val awayScore = if (rawAwayScore >= 0.0 && status != MatchStatus.UPCOMING) rawAwayScore.toInt() else null

            val roundNum = g.optInt("roundNum", 0)
            val roundAr = if (roundNum > 0) "الجولة $roundNum" else league.nameAr
            val roundEn = if (roundNum > 0) "Round $roundNum" else league.nameEn
            val venueName = g.optJSONObject("venue")?.optString("name")?.ifBlank { null }
                ?: league.countryAr

            matches.add(
                Match(
                    id = "s365_$gameId",
                    leagueId = league.id,
                    homeTeamId = homeTeam.id,
                    awayTeamId = awayTeam.id,
                    dayOffset = dayOffset,
                    hour24 = hourLocal,
                    minute = minuteLocal,
                    dateLabel = dateDisplay,
                    status = status,
                    liveMinute = liveMin,
                    homeScore = homeScore,
                    awayScore = awayScore,
                    roundAr = roundAr,
                    roundEn = roundEn,
                    stadiumAr = venueName,
                    stadiumEn = venueName,
                    channels = emptyList(),
                    refereeAr = "",
                    refereeEn = "",
                    homeFormation = "",
                    awayFormation = "",
                    homeLineup = emptyList(),
                    awayLineup = emptyList(),
                    countdownSeconds = countdownSec,
                    externalEventId = "s365_$gameId",
                    isFromApi = true
                )
            )
        }
        LiveSportsApi.ScoreboardResult(matches = matches, anyRequestSucceeded = true)
    }

    suspend fun fetchStandings(league: League): List<StandingRow> = withContext(Dispatchers.IO) {
        if (league.scores365Id <= 0) return@withContext emptyList()
        val url = "$BASE_WEB/standings/?appTypeId=5&langId=$LANG_AR&competitions=${league.scores365Id}"
        val root = getJson(url, ttlMs = STANDINGS_TTL_MS) ?: return@withContext emptyList()
        val rowsJson = root.optJSONArray("standings")
            ?.optJSONObject(0)
            ?.optJSONArray("rows")
            ?: return@withContext emptyList()

        // Opportunistically fetch English names in parallel only if cache is cold
        if (enTeamNames.isEmpty()) {
            val enRoot = getJson("$BASE_WEB/standings/?appTypeId=5&langId=$LANG_EN&competitions=${league.scores365Id}", ttlMs = STANDINGS_TTL_MS)
            val enRows = enRoot?.optJSONArray("standings")?.optJSONObject(0)?.optJSONArray("rows")
            if (enRows != null) {
                for (i in 0 until enRows.length()) {
                    val comp = enRows.optJSONObject(i)?.optJSONObject("competitor") ?: continue
                    val cid = comp.optInt("id", 0)
                    val cname = comp.optString("name")
                    if (cid > 0 && cname.isNotBlank()) enTeamNames[cid] = cname
                }
            }
        }

        val total = rowsJson.length()
        val result = mutableListOf<StandingRow>()
        for (i in 0 until total) {
            val r = rowsJson.optJSONObject(i) ?: continue
            val comp = r.optJSONObject("competitor") ?: continue
            val team = registerCompetitor(comp, league)
            val rank = r.optInt("position", i + 1)
            val zone = when {
                rank <= 2 -> "ucl"
                rank == 3 -> "uel"
                total >= 12 && rank >= total - 1 -> "relegation"
                else -> "none"
            }
            result.add(
                StandingRow(
                    rank = rank,
                    teamId = team.id,
                    played = r.optInt("gamePlayed", 0),
                    won = r.optInt("gamesWon", 0),
                    drawn = r.optInt("gamesEven", 0),
                    lost = r.optInt("gamesLost", 0),
                    goalsFor = r.optInt("for", 0),
                    goalsAgainst = r.optInt("against", 0),
                    points = r.optDouble("points", 0.0).toInt(),
                    zone = zone
                )
            )
        }
        result.sortedBy { it.rank }
    }

    suspend fun fetchLeagueLeaders(league: League): LeagueLeadersData? = withContext(Dispatchers.IO) {
        if (league.scores365Id <= 0) return@withContext null
        val url = "$BASE_WEB/stats/?appTypeId=5&langId=$LANG_AR&competitions=${league.scores365Id}"
        val root = getJson(url, ttlMs = STANDINGS_TTL_MS) ?: return@withContext null
        val competitorsArr = root.optJSONArray("competitors")
        if (competitorsArr != null) {
            for (i in 0 until competitorsArr.length()) {
                val c = competitorsArr.optJSONObject(i) ?: continue
                registerCompetitor(c, league)
            }
        }
        val tables = root.optJSONObject("stats")
            ?.optJSONObject("athletesStats")
            ?.optJSONArray("tables")
            ?: return@withContext null

        val scorers = mutableListOf<ScorerStat>()
        val assists = mutableListOf<ScorerStat>()

        for (t in 0 until tables.length()) {
            val table = tables.optJSONObject(t) ?: continue
            val tableId = table.optInt("id", -1)
            val targetList = when (tableId) {
                1 -> scorers
                2 -> assists
                else -> continue
            }
            val rows = table.optJSONArray("rows") ?: continue
            for (r in 0 until rows.length()) {
                val row = rows.optJSONObject(r) ?: continue
                val entity = row.optJSONObject("entity") ?: continue
                val athleteId = entity.optInt("id", 0)
                val name = entity.optString("name").ifBlank { entity.optString("shortName") }
                if (name.isBlank()) continue
                val imgVer = entity.optInt("imageVersion", 1)
                val compId = entity.optInt("competitorId", 0)
                val value = row.optJSONArray("stats")
                    ?.optJSONObject(0)
                    ?.optString("value")
                    ?.toDoubleOrNull()
                    ?.toInt()
                    ?: continue
                if (value <= 0) continue
                targetList.add(
                    ScorerStat(
                        rank = r + 1,
                        playerId = null,
                        nameAr = name,
                        nameEn = name,
                        teamId = "s365_t_$compId",
                        value = value,
                        espnAthleteId = null,
                        headshotUrl = athletePhotoUrl(athleteId, imgVer)
                    )
                )
            }
        }
        if (scorers.isEmpty() && assists.isEmpty()) null
        else LeagueLeadersData(scorers = scorers.take(15), assists = assists.take(15))
    }

    suspend fun fetchMatchSummary(
        league: League,
        rawEventId: String,
        homeTeamId: String
    ): MatchSummaryData? = withContext(Dispatchers.IO) {
        val gameId = rawEventId.removePrefix("s365_").toLongOrNull() ?: return@withContext null
        val url = "$BASE_WEB/game/?appTypeId=5&langId=$LANG_AR&gameId=$gameId"
        val root = getJson(url) ?: return@withContext null
        val g = root.optJSONObject("game") ?: return@withContext null

        val homeComp = g.optJSONObject("homeCompetitor")
        val awayComp = g.optJSONObject("awayCompetitor")
        val homeCompId = homeComp?.optInt("id", 0) ?: 0
        if (homeComp != null) registerCompetitor(homeComp, league)
        if (awayComp != null) registerCompetitor(awayComp, league)

        // Index members by memberId so events & lineups resolve names & photos
        data class MemberInfo(val name: String, val shortName: String, val jersey: Int, val athleteId: Int, val imgVer: Int, val nameEn: String)
        val memberMap = mutableMapOf<Long, MemberInfo>()
        val membersArr = g.optJSONArray("members")
        if (membersArr != null) {
            for (i in 0 until membersArr.length()) {
                val m = membersArr.optJSONObject(i) ?: continue
                val mid = m.optLong("id", 0L)
                val fullName = m.optString("name").ifBlank { m.optString("shortName") }
                val shortName = m.optString("shortName").ifBlank { fullName }
                val urlName = m.optString("nameForURL").replace("-", " ").split(" ")
                    .joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }
                memberMap[mid] = MemberInfo(
                    name = fullName,
                    shortName = shortName,
                    jersey = m.optInt("jerseyNumber", 0),
                    athleteId = m.optInt("athleteId", 0),
                    imgVer = m.optInt("imageVersion", 1),
                    nameEn = urlName.ifBlank { fullName }
                )
            }
        }

        val venueObj = g.optJSONObject("venue")
        val venue = venueObj?.optString("name")?.ifBlank { null }
        val attendance = venueObj?.optInt("attendance", 0)?.takeIf { it > 0 }
        val referee = g.optJSONArray("officials")?.optJSONObject(0)?.optString("name")?.ifBlank { null }

        // Events
        val events = mutableListOf<MatchEvent>()
        val eventsArr = g.optJSONArray("events")
        if (eventsArr != null) {
            for (i in 0 until eventsArr.length()) {
                val ev = eventsArr.optJSONObject(i) ?: continue
                val compId = ev.optInt("competitorId", 0)
                val isHome = if (homeCompId > 0) compId == homeCompId else homeTeamId == "s365_t_$compId"
                val minute = ev.optDouble("gameTime", 0.0).toInt()
                val typeId = ev.optJSONObject("eventType")?.optInt("id", -1) ?: -1
                val mappedType = when (typeId) {
                    1 -> "goal"
                    2 -> "yellow"
                    3 -> "red"
                    1000 -> "sub"
                    else -> continue
                }
                val pInfo = memberMap[ev.optLong("playerId", 0L)]
                val pName = pInfo?.name ?: continue
                events.add(
                    MatchEvent(
                        minute = minute,
                        isHome = isHome,
                        type = mappedType,
                        playerAr = pName,
                        playerEn = pInfo.nameEn
                    )
                )
            }
        }

        fun parseLineup(compObj: JSONObject?): Triple<String?, List<PitchPlayerNode>, List<SubPlayerItem>> {
            val lu = compObj?.optJSONObject("lineups") ?: return Triple(null, emptyList(), emptyList())
            val formation = lu.optString("formation").ifBlank { null }
            val arr = lu.optJSONArray("members") ?: return Triple(formation, emptyList(), emptyList())
            val starters = mutableListOf<PitchPlayerNode>()
            val subs = mutableListOf<SubPlayerItem>()
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                val status = item.optInt("status", 0)
                val mId = item.optLong("id", 0L)
                val info = memberMap[mId] ?: continue
                val posShort = item.optJSONObject("position")?.optString("shortName") ?: ""
                val posCode = when {
                    posShort.contains("Goalkeeper", true) -> "GK"
                    posShort.contains("Defender", true) -> "DEF"
                    posShort.contains("Midfielder", true) -> "MID"
                    posShort.contains("Forward", true) || posShort.contains("Attacker", true) -> "FWD"
                    else -> posShort.take(3).uppercase()
                }
                val photo = athletePhotoUrl(info.athleteId, info.imgVer)
                if (status == 1) {
                    val yard = item.optJSONObject("yardFormation")
                    val fieldLine = yard?.optDouble("fieldLine", 50.0)?.toFloat() ?: 50f
                    val fieldSide = yard?.optDouble("fieldSide", 50.0)?.toFloat() ?: 50f
                    // Flip so GK is at bottom (y near 0.90) and strikers near top (y near 0.15)
                    val yFrac = (1f - (fieldLine / 100f)).coerceIn(0.12f, 0.92f)
                    val xFrac = (fieldSide / 100f).coerceIn(0.10f, 0.90f)
                    starters.add(
                        PitchPlayerNode(
                            playerId = "s365_p_${info.athleteId}",
                            nameAr = info.shortName,
                            nameEn = info.nameEn,
                            number = info.jersey,
                            positionCode = posCode,
                            xFraction = xFrac,
                            yFraction = yFrac,
                            headshotUrl = photo,
                            fullNameEn = info.nameEn
                        )
                    )
                } else {
                    subs.add(
                        SubPlayerItem(
                            name = info.name,
                            number = info.jersey,
                            position = posCode,
                            headshotUrl = photo,
                            fullNameEn = info.nameEn
                        )
                    )
                }
            }
            return Triple(formation, starters, subs)
        }

        val (homeFormStr, homeLineup, homeSubs) = parseLineup(homeComp)
        val (awayFormStr, awayLineup, awaySubs) = parseLineup(awayComp)

        MatchSummaryData(
            venue = venue,
            attendance = attendance,
            referee = referee,
            homeFormation = homeFormStr,
            awayFormation = awayFormStr,
            homeLineup = homeLineup,
            awayLineup = awayLineup,
            homeSubs = homeSubs,
            awaySubs = awaySubs,
            events = events.sortedBy { it.minute }
        )
    }

    suspend fun fetchTeamLiveData(league: League, competitorId: Int): TeamLiveData? = withContext(Dispatchers.IO) {
        if (competitorId <= 0) return@withContext null
        val squadRoot = getJson("$BASE_WEB/squads/?appTypeId=5&langId=$LANG_AR&competitors=$competitorId", ttlMs = STANDINGS_TTL_MS)
        val athletes = squadRoot?.optJSONArray("squads")
            ?.optJSONObject(0)
            ?.optJSONArray("athletes")

        var coachName: String? = null
        val roster = mutableListOf<LiveRosterPlayer>()
        if (athletes != null) {
            for (i in 0 until athletes.length()) {
                val a = athletes.optJSONObject(i) ?: continue
                val formPos = a.optJSONObject("formationPosition")?.optString("name").orEmpty()
                val formPosId = a.optJSONObject("formationPosition")?.optInt("id", 0) ?: 0
                val posId = a.optJSONObject("position")?.optInt("id", 0) ?: 0
                val name = a.optString("name").ifBlank { continue }
                if (formPosId == 16 || formPos.contains("المدرب") || formPos.contains("Coach", true)) {
                    coachName = name
                    continue
                }
                val group = when (posId) {
                    1 -> PlayerPositionGroup.GOALKEEPER
                    2 -> PlayerPositionGroup.DEFENDER
                    3 -> PlayerPositionGroup.MIDFIELDER
                    4 -> PlayerPositionGroup.ATTACKER
                    else -> PlayerPositionGroup.MIDFIELDER
                }
                val athleteId = a.optInt("id", 0)
                val imgVer = a.optInt("imageVersion", 1)
                val height = a.optInt("height", 0).takeIf { it in 140..220 }
                val age = a.optInt("age", 0).takeIf { it in 15..55 }
                roster.add(
                    LiveRosterPlayer(
                        id = "s365_p_$athleteId",
                        name = name,
                        number = a.optInt("jerseyNumber", 0),
                        position = formPos.ifBlank { a.optJSONObject("position")?.optString("name").orEmpty() },
                        positionGroup = group,
                        age = age,
                        nationality = "",
                        headshotUrl = athletePhotoUrl(athleteId, imgVer),
                        heightCm = height
                    )
                )
            }
        }

        // Also pull recent/upcoming games from standings detailed list or league fixtures
        val fixtures = mutableListOf<TeamFixtureItem>()
        if (league.scores365Id > 0) {
            val gamesArr = JSONArray()
            val cur = getJson("$BASE_WEB/games/current/?appTypeId=5&langId=$LANG_AR&competitions=${league.scores365Id}", ttlMs = SCOREBOARD_OTHER_TTL_MS)
            cur?.optJSONArray("games")?.let { arr ->
                for (i in 0 until arr.length()) gamesArr.put(arr.optJSONObject(i))
            }
            for (i in 0 until gamesArr.length()) {
                val g = gamesArr.optJSONObject(i) ?: continue
                val h = g.optJSONObject("homeCompetitor") ?: continue
                val a = g.optJSONObject("awayCompetitor") ?: continue
                val hid = h.optInt("id", 0)
                val aid = a.optInt("id", 0)
                if (hid != competitorId && aid != competitorId) continue
                val isHome = hid == competitorId
                val opp = if (isHome) a else h
                val oppLogo = competitorLogoUrl(opp.optInt("id", 0), opp.optInt("imageVersion", 1))
                val statusGroup = g.optInt("statusGroup", 2)
                val isFinished = statusGroup == 4
                val hScore = h.optDouble("score", -1.0)
                val aScore = a.optDouble("score", -1.0)
                val startMs = parseIsoToMillis(g.optString("startTime"))
                val dateFmt = startMs?.let { SimpleDateFormat("dd MMM", Locale.getDefault()).format(it) }.orEmpty()
                val timeFmt = startMs?.let { SimpleDateFormat("HH:mm", Locale.US).format(it) }.orEmpty()
                val scoreOrTime = if (isFinished && hScore >= 0 && aScore >= 0) {
                    "${hScore.toInt()} - ${aScore.toInt()}"
                } else {
                    timeFmt
                }
                fixtures.add(
                    TeamFixtureItem(
                        id = "s365_${g.optLong("id", 0L)}",
                        dateLabel = dateFmt,
                        opponentName = opp.optString("name"),
                        opponentLogo = oppLogo,
                        scoreOrTime = scoreOrTime,
                        isHome = isHome,
                        isFinished = isFinished,
                        competition = league.nameAr
                    )
                )
            }
        }

        if (roster.isEmpty() && fixtures.isEmpty() && coachName == null) null
        else TeamLiveData(
            roster = roster,
            fixtures = fixtures,
            coachName = coachName
        )
    }
}
