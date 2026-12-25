package com.example.data

import android.content.Context
import android.content.SharedPreferences
import coil.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.text.Normalizer
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Resolves real, live footballer portrait URLs from public no-key APIs
 * (TheSportsDB cutouts/thumbs + Wikipedia/Wikimedia pageimages).
 *
 * Uses a persistent cache for discovered URLs so photos appear immediately
 * across squad lists, lineups, scorers, and player detail screens.
 */
object PlayerPhotoResolver {

    const val IMAGE_USER_AGENT = "GLLiveAndroid/1.0 (https://github.com/gl-live; football-app) OkHttp"
    private const val PREFS_NAME = "gl_live_player_photos_v1"
    private const val NEGATIVE_TTL_MS = 10 * 60 * 1000L // Retry failed lookups after 10 min

    private val client = OkHttpClient.Builder()
        .connectTimeout(7, TimeUnit.SECONDS)
        .readTimeout(9, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val memoryCache = ConcurrentHashMap<String, String>()
    private val failedTimestamps = ConcurrentHashMap<String, Long>()
    private val requestSemaphore = Semaphore(4)
    private val sportsDbSemaphore = Semaphore(2)

    @Volatile
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = p
        p.all.forEach { (k, v) ->
            val s = v as? String
            if (!s.isNullOrBlank() && s.startsWith("http")) {
                memoryCache[k] = s
            }
        }
    }

    /**
     * Builds a Coil [ImageRequest] with a descriptive User-Agent header so
     * Wikimedia / TheSportsDB / CDN hosts never reject requests with HTTP 403.
     */
    fun buildPlayerImageRequest(context: Context, url: String): ImageRequest {
        return ImageRequest.Builder(context)
            .data(url)
            .addHeader("User-Agent", IMAGE_USER_AGENT)
            .crossfade(true)
            .build()
    }

    fun getCachedUrl(playerName: String): String? {
        val key = normalizeKey(playerName)
        if (key.length < 3) return null
        return memoryCache[key] ?: prefs?.getString(key, null)?.takeIf { it.startsWith("http") }
    }

    suspend fun resolvePlayerPhoto(
        playerName: String,
        teamHint: String? = null
    ): String? = withContext(Dispatchers.IO) {
        val cleanName = cleanPlayerQuery(playerName)
        val key = normalizeKey(cleanName)
        if (key.length < 3) return@withContext null

        getCachedUrl(cleanName)?.let { return@withContext it }

        val lastFail = failedTimestamps[key]
        if (lastFail != null && System.currentTimeMillis() - lastFail < NEGATIVE_TTL_MS) {
            return@withContext null
        }

        requestSemaphore.withPermit {
            getCachedUrl(cleanName)?.let { return@withPermit it }

            val isArabic = cleanName.any { it in '\u0600'..'\u06FF' }

            val resolved = if (isArabic) {
                fetchFromWikipediaSearch(cleanName, "ar", requireFootballDesc = false)
                    ?: fetchFromWikipediaSearch(cleanName, "en", requireFootballDesc = true)
            } else {
                // Prefer crisp jersey cutout from TheSportsDB, fallback to Wikipedia high-coverage portraits
                fetchFromTheSportsDb(cleanName, teamHint)
                    ?: fetchFromWikipediaSummary(cleanName)
                    ?: fetchFromWikipediaSearch(cleanName, "en", requireFootballDesc = true)
            }

            if (!resolved.isNullOrBlank() && resolved.startsWith("https://")) {
                memoryCache[key] = resolved
                failedTimestamps.remove(key)
                prefs?.edit()?.putString(key, resolved)?.apply()
                resolved
            } else {
                failedTimestamps[key] = System.currentTimeMillis()
                null
            }
        }
    }

    private fun fetchFromTheSportsDb(name: String, teamHint: String?): String? {
        if (!sportsDbSemaphore.tryAcquire()) return null
        return try {
            val encoded = URLEncoder.encode(name, "UTF-8")
            val url = "https://www.thesportsdb.com/api/v1/json/3/searchplayers.php?p=$encoded"
            val body = httpGet(url) ?: return null
            val players = JSONObject(body).optJSONArray("player") ?: return null
            val queryTokens = nameTokens(name)
            val teamTokens = teamHint?.let { nameTokens(it) }.orEmpty()

            var bestUrl: String? = null
            var bestScore = -1

            for (i in 0 until players.length().coerceAtMost(8)) {
                val p = players.optJSONObject(i) ?: continue
                val sport = p.optString("strSport").lowercase(Locale.ROOT)
                if (sport.isNotBlank() && !sport.contains("soccer") && !sport.contains("football")) continue
                if (sport.contains("american football") || sport.contains("australian")) continue

                val pName = p.optString("strPlayer")
                if (!tokensMatch(queryTokens, nameTokens(pName))) continue

                val cutout = p.optString("strCutout").takeIf { it.startsWith("https://") }
                val thumb = p.optString("strThumb").takeIf { it.startsWith("https://") }
                val render = p.optString("strRender").takeIf { it.startsWith("https://") }
                val img = cutout ?: thumb ?: render ?: continue

                var score = when {
                    cutout != null -> 30
                    thumb != null -> 20
                    else -> 10
                }
                if (normalizeKey(pName) == normalizeKey(name)) score += 25
                val pTeam = p.optString("strTeam")
                if (teamTokens.isNotEmpty() && teamTokens.any { pTeam.lowercase(Locale.ROOT).contains(it) }) {
                    score += 15
                }
                if (score > bestScore) {
                    bestScore = score
                    bestUrl = img
                }
            }
            bestUrl
        } catch (_: Throwable) {
            null
        } finally {
            sportsDbSemaphore.release()
        }
    }

    private fun fetchFromWikipediaSummary(name: String): String? {
        return try {
            val title = name.trim().replace(Regex("\\s+"), "_")
            val encoded = URLEncoder.encode(title, "UTF-8").replace("+", "%20")
            val url = "https://en.wikipedia.org/api/rest_v1/page/summary/$encoded"
            val body = httpGet(url) ?: return null
            val json = JSONObject(body)
            val type = json.optString("type").lowercase(Locale.ROOT)
            if (type == "disambiguation") return null
            val desc = (json.optString("description") + " " + json.optString("extract")).lowercase(Locale.ROOT)
            if (!looksLikeFootballPerson(desc)) return null
            val thumb = json.optJSONObject("thumbnail")?.optString("source")?.takeIf { isUsablePhotoUrl(it) }
            thumb
        } catch (_: Throwable) {
            null
        }
    }

    private fun fetchFromWikipediaSearch(
        name: String,
        langCode: String,
        requireFootballDesc: Boolean
    ): String? {
        return try {
            val query = if (langCode == "en") "$name footballer" else "$name كرة قدم"
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = "https://$langCode.wikipedia.org/w/api.php" +
                "?action=query&generator=search&gsrsearch=$encoded&gsrlimit=4" +
                "&prop=pageimages|description&pithumbsize=360&piprop=thumbnail&format=json&origin=*"
            val body = httpGet(url) ?: return null
            val pagesObj = JSONObject(body).optJSONObject("query")?.optJSONObject("pages") ?: return null
            val queryTokens = nameTokens(name)

            var bestUrl: String? = null
            var bestScore = -1
            val keys = pagesObj.keys()
            while (keys.hasNext()) {
                val page = pagesObj.optJSONObject(keys.next()) ?: continue
                val pageTitle = page.optString("title")
                val desc = page.optString("description").lowercase(Locale.ROOT)
                val thumb = page.optJSONObject("thumbnail")?.optString("source") ?: continue
                if (!isUsablePhotoUrl(thumb)) continue
                if (requireFootballDesc && langCode == "en" && !looksLikeFootballPerson(desc)) continue

                val titleTokens = nameTokens(pageTitle)
                if (langCode == "en" && !tokensMatch(queryTokens, titleTokens)) continue

                val index = page.optInt("index", 5)
                var score = (10 - index).coerceAtLeast(0)
                if (looksLikeFootballPerson(desc)) score += 20
                if (normalizeKey(pageTitle) == normalizeKey(name)) score += 15
                if (score > bestScore) {
                    bestScore = score
                    bestUrl = thumb
                }
            }
            bestUrl
        } catch (_: Throwable) {
            null
        }
    }

    private fun httpGet(url: String): String? {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", IMAGE_USER_AGENT)
                .header("Accept", "application/json")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) null else resp.body?.string()
            }
        } catch (_: Throwable) {
            null
        }
    }

    private fun isUsablePhotoUrl(url: String): Boolean {
        val lower = url.lowercase(Locale.ROOT)
        if (!lower.startsWith("https://")) return false
        if (lower.endsWith(".svg") || lower.contains(".svg/")) return false
        if (lower.contains("flag_of_") || lower.contains("no_image") || lower.contains("placeholder")) return false
        return true
    }

    private fun looksLikeFootballPerson(text: String): Boolean {
        if (text.isBlank()) return false
        return text.contains("footballer") ||
            text.contains("soccer player") ||
            text.contains("goalkeeper") ||
            text.contains("midfielder") ||
            text.contains("defender") ||
            text.contains("forward") ||
            text.contains("striker") ||
            text.contains("winger") ||
            text.contains("football manager") ||
            text.contains("football coach") ||
            text.contains("soccer coach") ||
            text.contains("لاعب كرة") ||
            text.contains("مدرب كرة") ||
            text.contains("حارس مرمى")
    }

    private fun cleanPlayerQuery(raw: String): String {
        return raw
            .replace(Regex("\\([^)]*\\)"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun normalizeKey(raw: String): String {
        val nfd = Normalizer.normalize(raw.trim().lowercase(Locale.ROOT), Normalizer.Form.NFD)
        return nfd
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun nameTokens(raw: String): List<String> {
        return normalizeKey(raw)
            .split(' ')
            .filter { it.length >= 2 }
    }

    private fun tokensMatch(query: List<String>, candidate: List<String>): Boolean {
        if (query.isEmpty() || candidate.isEmpty()) return false
        val lastQuery = query.last()
        val hasLast = candidate.any { it == lastQuery || (lastQuery.length >= 4 && it.contains(lastQuery)) }
        if (!hasLast) return false
        if (query.size == 1) return true
        val firstQuery = query.first()
        val hasFirst = candidate.any { it == firstQuery || it.startsWith(firstQuery.take(1)) }
        return hasFirst
    }
}
