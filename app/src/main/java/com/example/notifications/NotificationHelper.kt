package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AppLanguage
import com.example.data.NotificationType
import java.util.concurrent.atomic.AtomicInteger

object NotificationHelper {

    const val CHANNEL_GOALS = "channel_goals"
    const val CHANNEL_KICKOFF = "channel_kickoff"
    const val CHANNEL_NEWS = "channel_news"
    const val CHANNEL_TRANSFERS = "channel_transfers"
    const val EXTRA_MATCH_ID = "extra_open_match_id"

    private val notifIdCounter = AtomicInteger(1001)

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .build()

        val goals = NotificationChannel(
            CHANNEL_GOALS,
            context.getString(R.string.notif_channel_goals_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notif_channel_goals_desc)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 180, 100, 180)
            setSound(soundUri, audioAttrs)
        }

        val kickoff = NotificationChannel(
            CHANNEL_KICKOFF,
            context.getString(R.string.notif_channel_kickoff_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notif_channel_kickoff_desc)
            enableVibration(true)
        }

        val news = NotificationChannel(
            CHANNEL_NEWS,
            context.getString(R.string.notif_channel_news_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notif_channel_news_desc)
        }

        val transfers = NotificationChannel(
            CHANNEL_TRANSFERS,
            context.getString(R.string.notif_channel_transfers_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notif_channel_transfers_desc)
        }

        manager.createNotificationChannels(listOf(goals, kickoff, news, transfers))
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun sendInstantNotification(
        context: Context,
        type: NotificationType,
        title: String,
        body: String,
        matchId: String? = null,
        language: AppLanguage = AppLanguage.AR
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createChannels(context)

        val channelId = when (type) {
            NotificationType.GOAL, NotificationType.RED_CARD -> CHANNEL_GOALS
            NotificationType.KICKOFF, NotificationType.LINEUP -> CHANNEL_KICKOFF
            NotificationType.BREAKING_NEWS -> CHANNEL_NEWS
            NotificationType.TRANSFER -> CHANNEL_TRANSFERS
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (matchId != null) putExtra(EXTRA_MATCH_ID, matchId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notifIdCounter.get(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val priority = when (type) {
            NotificationType.GOAL, NotificationType.RED_CARD, NotificationType.KICKOFF -> NotificationCompat.PRIORITY_HIGH
            else -> NotificationCompat.PRIORITY_DEFAULT
        }

        val accentColor = when (type) {
            NotificationType.GOAL -> 0xFF0FA391.toInt()
            NotificationType.RED_CARD -> 0xFFEF4444.toInt()
            NotificationType.KICKOFF -> 0xFF3B82F6.toInt()
            NotificationType.TRANSFER -> 0xFF6B4C9A.toInt()
            else -> 0xFF0FA391.toInt()
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setColor(accentColor)
            .setPriority(priority)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setSubText(if (language == AppLanguage.AR) "GL Live • إشعار فوري" else "GL Live • Live Alert")
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notifIdCounter.incrementAndGet(), notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
