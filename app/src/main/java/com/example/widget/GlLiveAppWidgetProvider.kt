package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.AppLanguage
import com.example.data.Match
import com.example.data.MatchStatus
import com.example.data.SportsRepository
import com.example.notifications.NotificationHelper

class GlLiveAppWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val home = prefs.getString(KEY_HOME, null)
        val away = prefs.getString(KEY_AWAY, null)
        val score = prefs.getString(KEY_SCORE, null)
        val status = prefs.getString(KEY_STATUS, null)
        val league = prefs.getString(KEY_LEAGUE, null)
        val updated = prefs.getString(KEY_UPDATED, "") ?: ""
        val matchId = prefs.getString(KEY_MATCH_ID, null)

        val fHome = home ?: "GL Live"
        val fAway = away ?: ""
        val fScore = score ?: "—"
        val fStatus = status ?: "مباشر"
        val fLeague = league ?: "لا توجد مباريات محفوظة بعد"

        for (widgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_gl_live).apply {
                setTextViewText(R.id.widget_home_team, fHome)
                setTextViewText(R.id.widget_away_team, fAway)
                setTextViewText(R.id.widget_score, fScore)
                setTextViewText(R.id.widget_status, fStatus)
                setTextViewText(R.id.widget_league, fLeague)
                setTextViewText(R.id.widget_updated, updated)

                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    if (!matchId.isNullOrBlank()) {
                        putExtra(NotificationHelper.EXTRA_MATCH_ID, matchId)
                    }
                }
                val pending = PendingIntent.getActivity(
                    context,
                    widgetId,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_root, pending)
            }
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    companion object {
        private const val PREFS_NAME = "gl_live_widget_prefs"
        private const val KEY_HOME = "home"
        private const val KEY_AWAY = "away"
        private const val KEY_SCORE = "score"
        private const val KEY_STATUS = "status"
        private const val KEY_LEAGUE = "league"
        private const val KEY_UPDATED = "updated"
        private const val KEY_MATCH_ID = "match_id"

        fun updateFromMatches(
            context: Context,
            matches: List<Match>,
            favoriteTeamIds: Set<String>,
            language: AppLanguage,
            lastUpdatedLabel: String?
        ) {
            if (matches.isEmpty()) return
            val spotlight = matches.firstOrNull {
                (it.status == MatchStatus.LIVE || it.status == MatchStatus.HALFTIME) &&
                    (favoriteTeamIds.contains(it.homeTeamId) || favoriteTeamIds.contains(it.awayTeamId))
            } ?: matches.firstOrNull {
                it.status == MatchStatus.LIVE || it.status == MatchStatus.HALFTIME
            } ?: matches.firstOrNull {
                it.status == MatchStatus.UPCOMING &&
                    (favoriteTeamIds.contains(it.homeTeamId) || favoriteTeamIds.contains(it.awayTeamId))
            } ?: matches.firstOrNull {
                it.dayOffset == 0
            } ?: matches.first()

            val home = SportsRepository.teamById(spotlight.homeTeamId).displayShortName(language)
            val away = SportsRepository.teamById(spotlight.awayTeamId).displayShortName(language)
            val score = formatScore(spotlight)
            val status = formatStatus(spotlight, language)
            val league = SportsRepository.leagueById(spotlight.leagueId).displayName(language)
            val updated = if (!lastUpdatedLabel.isNullOrBlank()) {
                if (language == AppLanguage.AR) "تحديث $lastUpdatedLabel" else "Upd $lastUpdatedLabel"
            } else ""

            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                .putString(KEY_HOME, home)
                .putString(KEY_AWAY, away)
                .putString(KEY_SCORE, score)
                .putString(KEY_STATUS, status)
                .putString(KEY_LEAGUE, league)
                .putString(KEY_UPDATED, updated)
                .putString(KEY_MATCH_ID, spotlight.id)
                .apply()

            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, GlLiveAppWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                val intent = Intent(context, GlLiveAppWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        }

        private fun formatScore(match: Match): String {
            return if (match.homeScore != null && match.awayScore != null) {
                "${match.homeScore} - ${match.awayScore}"
            } else {
                "${match.hour24.toString().padStart(2, '0')}:${match.minute.toString().padStart(2, '0')}"
            }
        }

        private fun formatStatus(match: Match, lang: AppLanguage): String = when (match.status) {
            MatchStatus.LIVE -> "${match.liveMinute}' ${if (lang == AppLanguage.AR) "مباشر" else "LIVE"}"
            MatchStatus.HALFTIME -> if (lang == AppLanguage.AR) "شوط أول" else "HT"
            MatchStatus.FINISHED -> if (lang == AppLanguage.AR) "انتهت" else "FT"
            MatchStatus.UPCOMING -> if (lang == AppLanguage.AR) "قادمة" else "SOON"
        }
    }
}
