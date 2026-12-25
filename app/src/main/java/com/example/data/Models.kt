package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

enum class AppLanguage(val code: String, val isRtl: Boolean) {
    AR("ar", true),
    EN("en", false)
}

enum class SortMatchesMode {
    BY_LEAGUE, BY_TIME, FAVORITES_FIRST
}

enum class MatchFilterMode {
    ALL, LIVE, UPCOMING, FINISHED, FAVORITES
}

enum class MatchStatus {
    UPCOMING, LIVE, HALFTIME, FINISHED
}

enum class CrestStyle {
    SHIELD, CIRCLE, DIAMOND, STRIPE_SHIELD, CROWN_CIRCLE, HEXAGON
}

enum class PlayerPositionGroup {
    ATTACKER, MIDFIELDER, DEFENDER, GOALKEEPER
}

enum class FormResult { W, D, L }

enum class NotificationType {
    GOAL, KICKOFF, RED_CARD, LINEUP, BREAKING_NEWS, TRANSFER
}

enum class BottomTab(val routeId: String) {
    MATCHES("matches"),
    NEWS("news"),
    STANDINGS("standings"),
    MORE("more")
}

sealed interface AppRoute {
    data object MainTabs : AppRoute
    data class MatchDetail(val matchId: String) : AppRoute
    data class TeamDetail(val teamId: String) : AppRoute
    data class PlayerDetail(val playerId: String) : AppRoute
    data class LeagueDetail(val leagueId: String) : AppRoute
    data object FavoritesManager : AppRoute
    data object TransfersMarket : AppRoute
    data object NotificationsCenter : AppRoute
    data class NewsDetail(val articleId: String) : AppRoute
    data object AiAssistant : AppRoute
}

enum class LeagueRegion {
    ARAB_REGIONAL, EUROPE, CUPS, WORLD
}

data class League(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val countryAr: String,
    val countryEn: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val monogram: String,
    val priority: Int,
    val defaultFavorite: Boolean = true,
    val espnSlug: String = "",
    val logoUrl: String? = null,
    val region: LeagueRegion = LeagueRegion.EUROPE,
    val scores365Id: Int = 0
) {
    fun displayName(lang: AppLanguage) = if (lang == AppLanguage.AR) nameAr else nameEn
    fun displayCountry(lang: AppLanguage) = if (lang == AppLanguage.AR) countryAr else countryEn
}

data class Team(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val shortNameAr: String,
    val shortNameEn: String,
    val countryAr: String,
    val countryEn: String,
    val leagueId: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val monogram: String,
    val crestStyle: CrestStyle,
    val isTrending: Boolean = false,
    val stadiumAr: String,
    val stadiumEn: String,
    val coachAr: String,
    val coachEn: String,
    val founded: Int,
    val squadSize: Int,
    val foreignPlayers: Int,
    val averageAge: Float,
    val marketValue: String,
    val seasonGoals: Int,
    val goalsConceded: Int,
    val matchesPlayed: Int,
    val penaltyGoals: Int,
    val missedPenalties: Int,
    val cleanSheets: Int,
    val yellowCards: Int,
    val redCards: Int,
    val disallowedGoals: Int,
    val ownGoals: Int,
    val hitCrossbar: Int,
    val lastFive: List<FormResult>,
    val logoUrl: String? = null
) {
    fun displayName(lang: AppLanguage) = if (lang == AppLanguage.AR) nameAr else nameEn
    fun displayShortName(lang: AppLanguage) = if (lang == AppLanguage.AR) shortNameAr else shortNameEn
    fun displayCountry(lang: AppLanguage) = if (lang == AppLanguage.AR) countryAr else countryEn
    fun displayStadium(lang: AppLanguage) = if (lang == AppLanguage.AR) stadiumAr else stadiumEn
    fun displayCoach(lang: AppLanguage) = if (lang == AppLanguage.AR) coachAr else coachEn
    fun resolveEspnTeamId(): String? {
        if (id.startsWith("espn_t_")) return id.removePrefix("espn_t_").takeIf { it.isNotBlank() }
        val url = logoUrl ?: return null
        return Regex("/(?:500|teamlogos/soccer/\\d+)/(\\d+)\\.png").find(url)?.groupValues?.get(1)
    }

    fun resolveScores365TeamId(): Int? {
        if (!id.startsWith("s365_t_")) return null
        return id.removePrefix("s365_t_").toIntOrNull()
    }
}

data class Player(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val teamId: String,
    val number: Int,
    val positionGroup: PlayerPositionGroup,
    val roleAr: String,
    val roleEn: String,
    val nationalityFlag: String,
    val nationalityAr: String,
    val nationalityEn: String,
    val age: Int,
    val weightKg: Int,
    val heightCm: Int,
    val marketValue: String,
    val appearances: Int,
    val goals: Int,
    val assists: Int,
    val yellowCards: Int,
    val redCards: Int,
    val ownGoals: Int,
    val mvpAwards: Int,
    val penaltiesScored: Int,
    val penaltiesMissed: Int,
    val transferFromAr: String,
    val transferFromEn: String,
    val transferDate: String,
    val contractUntil: String,
    val transferFee: String,
    val isCaptain: Boolean = false
) {
    fun displayName(lang: AppLanguage) = if (lang == AppLanguage.AR) nameAr else nameEn
    fun displayRole(lang: AppLanguage) = if (lang == AppLanguage.AR) roleAr else roleEn
    fun displayNationality(lang: AppLanguage) = if (lang == AppLanguage.AR) nationalityAr else nationalityEn
}

data class PitchPlayerNode(
    val playerId: String?,
    val nameAr: String,
    val nameEn: String,
    val number: Int,
    val positionCode: String,
    val xFraction: Float, // 0..1 left to right
    val yFraction: Float, // 0..1 top (attacker) to bottom (goalkeeper)
    val isCaptain: Boolean = false,
    val espnAthleteId: String? = null,
    val headshotUrl: String? = null,
    val fullNameEn: String? = null
) {
    fun displayName(lang: AppLanguage) = if (lang == AppLanguage.AR) nameAr else nameEn
}

data class MatchEvent(
    val minute: Int,
    val isHome: Boolean,
    val type: String, // "goal", "yellow", "red", "sub"
    val playerAr: String,
    val playerEn: String
) {
    fun displayPlayer(lang: AppLanguage) = if (lang == AppLanguage.AR) playerAr else playerEn
}

data class Match(
    val id: String,
    val leagueId: String,
    val homeTeamId: String,
    val awayTeamId: String,
    val dayOffset: Int, // -1 yesterday, 0 today, 1 tomorrow, etc.
    val hour24: Int,
    val minute: Int,
    val dateLabel: String,
    val status: MatchStatus,
    val liveMinute: Int = 0,
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val roundAr: String,
    val roundEn: String,
    val stadiumAr: String,
    val stadiumEn: String,
    val channels: List<Pair<String, String>>, // channel name to commentator
    val refereeAr: String,
    val refereeEn: String,
    val homeFormation: String,
    val awayFormation: String,
    val homeLineup: List<PitchPlayerNode>,
    val awayLineup: List<PitchPlayerNode>,
    val events: List<MatchEvent> = emptyList(),
    val countdownSeconds: Int = 0,
    val externalEventId: String? = null,
    val isFromApi: Boolean = false
) {
    fun displayRound(lang: AppLanguage) = if (lang == AppLanguage.AR) roundAr else roundEn
    fun displayStadium(lang: AppLanguage) = if (lang == AppLanguage.AR) stadiumAr else stadiumEn
    fun displayReferee(lang: AppLanguage) = if (lang == AppLanguage.AR) refereeAr else refereeEn
}

data class MatchStatItem(
    val labelAr: String,
    val labelEn: String,
    val homeDisplay: String,
    val awayDisplay: String,
    val homeValue: Float,
    val awayValue: Float
) {
    fun displayLabel(lang: AppLanguage) = if (lang == AppLanguage.AR) labelAr else labelEn
}

data class H2HMatch(
    val dateLabel: String,
    val homeName: String,
    val awayName: String,
    val scoreText: String,
    val competition: String
)

data class CommentaryItem(
    val minuteLabel: String,
    val text: String,
    val isScoring: Boolean = false,
    val isCard: Boolean = false
)

data class SubPlayerItem(
    val name: String,
    val number: Int,
    val position: String,
    val espnAthleteId: String? = null,
    val headshotUrl: String? = null,
    val fullNameEn: String? = null
)

data class MatchSummaryData(
    val stats: List<MatchStatItem> = emptyList(),
    val referee: String? = null,
    val venue: String? = null,
    val attendance: Int? = null,
    val homeFormation: String? = null,
    val awayFormation: String? = null,
    val homeLineup: List<PitchPlayerNode> = emptyList(),
    val awayLineup: List<PitchPlayerNode> = emptyList(),
    val homeSubs: List<SubPlayerItem> = emptyList(),
    val awaySubs: List<SubPlayerItem> = emptyList(),
    val events: List<MatchEvent> = emptyList(),
    val commentary: List<CommentaryItem> = emptyList(),
    val headToHead: List<H2HMatch> = emptyList(),
    val homeForm: List<FormResult> = emptyList(),
    val awayForm: List<FormResult> = emptyList(),
    val homeWinProb: Float? = null,
    val drawProb: Float? = null,
    val awayWinProb: Float? = null
)

data class LivePlayerStats(
    val appearances: Int? = null,
    val starts: Int? = null,
    val minutes: Int? = null,
    val goals: Int? = null,
    val assists: Int? = null,
    val shots: Int? = null,
    val shotsOnTarget: Int? = null,
    val yellowCards: Int? = null,
    val redCards: Int? = null,
    val foulsCommitted: Int? = null,
    val foulsSuffered: Int? = null,
    val offsides: Int? = null,
    val saves: Int? = null,
    val goalsConceded: Int? = null,
    val cleanSheets: Int? = null,
    val passPct: String? = null,
    val extraStats: List<Pair<String, String>> = emptyList()
)

data class LiveRosterPlayer(
    val id: String,
    val name: String,
    val number: Int,
    val position: String,
    val positionGroup: PlayerPositionGroup,
    val age: Int?,
    val nationality: String,
    val headshotUrl: String?,
    val heightCm: Int? = null,
    val weightKg: Int? = null,
    val stats: LivePlayerStats? = null
)

data class TeamFixtureItem(
    val id: String,
    val dateLabel: String,
    val opponentName: String,
    val opponentLogo: String?,
    val scoreOrTime: String,
    val isHome: Boolean,
    val isFinished: Boolean,
    val competition: String
)

data class TeamLiveData(
    val roster: List<LiveRosterPlayer> = emptyList(),
    val fixtures: List<TeamFixtureItem> = emptyList(),
    val coachName: String? = null,
    val venueName: String? = null,
    val recordSummary: String? = null
)

data class StandingRow(
    val rank: Int,
    val teamId: String,
    val played: Int,
    val won: Int,
    val drawn: Int,
    val lost: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val points: Int,
    val zone: String = "none" // "ucl", "uel", "relegation", "none"
) {
    val diff: Int get() = goalsFor - goalsAgainst
}

data class ScorerStat(
    val rank: Int,
    val playerId: String?,
    val nameAr: String,
    val nameEn: String,
    val teamId: String,
    val value: Int,
    val espnAthleteId: String? = null,
    val headshotUrl: String? = null
) {
    fun displayName(lang: AppLanguage) = if (lang == AppLanguage.AR) nameAr else nameEn
}

data class LeagueLeadersData(
    val scorers: List<ScorerStat> = emptyList(),
    val assists: List<ScorerStat> = emptyList()
)

data class NewsArticle(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val summaryAr: String,
    val summaryEn: String,
    val bodyAr: String,
    val bodyEn: String,
    val timeAgoAr: String,
    val timeAgoEn: String,
    val category: String, // "transfers", "matches", "analysis"
    val teamIds: List<String>,
    @DrawableRes val imageRes: Int,
    val isHero: Boolean = false,
    val imageUrl: String? = null,
    val articleUrl: String? = null,
    val isFromApi: Boolean = false
) {
    fun displayTitle(lang: AppLanguage) = if (lang == AppLanguage.AR) titleAr else titleEn
    fun displaySummary(lang: AppLanguage) = if (lang == AppLanguage.AR) summaryAr else summaryEn
    fun displayBody(lang: AppLanguage) = if (lang == AppLanguage.AR) bodyAr else bodyEn
    fun displayTime(lang: AppLanguage) = if (lang == AppLanguage.AR) timeAgoAr else timeAgoEn
}

data class TransferItem(
    val id: String,
    val playerNameAr: String,
    val playerNameEn: String,
    val fromTeamId: String,
    val toTeamId: String,
    val fee: String,
    val dateLabel: String,
    val isConfirmed: Boolean,
    val contractUntil: String
) {
    fun displayName(lang: AppLanguage) = if (lang == AppLanguage.AR) playerNameAr else playerNameEn
}

data class Contestant(
    val id: String,
    val name: String,
    val points: Int,
    val avatarColor: Color,
    val isCurrentUser: Boolean = false
)

data class FanComment(
    val id: String,
    val matchId: String,
    val author: String,
    val textAr: String,
    val textEn: String,
    val timeAgoAr: String,
    val timeAgoEn: String,
    val likes: Int
)

data class MatchPrediction(
    val matchId: String,
    val homeGoals: Int,
    val awayGoals: Int
)

data class AlertNotification(
    val id: String,
    val type: NotificationType,
    val titleAr: String,
    val titleEn: String,
    val bodyAr: String,
    val bodyEn: String,
    val timestamp: String,
    val matchId: String? = null,
    val isRead: Boolean = false
) {
    fun displayTitle(lang: AppLanguage) = if (lang == AppLanguage.AR) titleAr else titleEn
    fun displayBody(lang: AppLanguage) = if (lang == AppLanguage.AR) bodyAr else bodyEn
}

data class UserSettings(
    val language: AppLanguage = AppLanguage.AR,
    val darkMode: Boolean = false,
    val viewComments: Boolean = true,
    val use24HourTime: Boolean = true,
    val sortMode: SortMatchesMode = SortMatchesMode.BY_LEAGUE,
    val fontScale: Float = 1.0f,
    val displayName: String = "مشجع GL Live",
    val goalAlerts: Boolean = true,
    val kickoffAlerts: Boolean = true,
    val redCardAlerts: Boolean = true,
    val lineupAlerts: Boolean = false,
    val breakingNewsAlerts: Boolean = true,
    val transferAlerts: Boolean = true,
    val joinedCompetition: Boolean = false,
    val favoriteTeamIds: Set<String> = setOf("rm", "fcb", "hil"),
    val favoriteLeagueIds: Set<String> = setOf("laliga", "epl", "spl", "ucl", "seriea", "bundes", "primeira"),
    val hiddenLeagueIds: Set<String> = emptySet(),
    val alertedMatchIds: Set<String> = emptySet(),
    val alertedPlayerIds: Set<String> = setOf("p_vini"),
    val predictions: Map<String, MatchPrediction> = emptyMap(),
    val alertInbox: List<AlertNotification> = emptyList(),
    val autoLiveRefresh: Boolean = true,
    val bookmarkedArticleIds: Set<String> = emptySet(),
    val matchVotes: Map<String, String> = emptyMap()
)
