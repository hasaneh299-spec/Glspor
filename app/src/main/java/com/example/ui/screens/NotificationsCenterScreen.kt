package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.SportsScore
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppStrings
import com.example.data.NotificationType
import com.example.data.UserSettings
import com.example.notifications.NotificationHelper
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TopBackHeader
import com.example.ui.theme.IndigoSecondary
import com.example.ui.theme.LiveCoral
import com.example.ui.theme.RankBlue
import com.example.ui.theme.TealPrimary

@Composable
fun NotificationsCenterScreen(
    settings: UserSettings,
    strings: AppStrings,
    permissionRefreshKey: Int,
    onBack: () -> Unit,
    onToggleAlert: (NotificationType, Boolean) -> Unit,
    onSendTestAlert: (NotificationType) -> Unit,
    onMarkAllRead: () -> Unit,
    onClearAll: () -> Unit,
    onOpenMatch: (String) -> Unit,
    onPermissionUpdated: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var hasPermission by remember(permissionRefreshKey) {
        mutableStateOf(NotificationHelper.hasNotificationPermission(context))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted || NotificationHelper.hasNotificationPermission(context)
        onPermissionUpdated()
    }

    val lang = settings.language

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            TopBackHeader(
                title = strings.instantNotifications,
                onBack = onBack,
                trailing = {
                    if (settings.alertInbox.isNotEmpty()) {
                        IconButton(onClick = onMarkAllRead) {
                            Icon(Icons.Rounded.DoneAll, contentDescription = strings.markAllRead, tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = onClearAll) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.clearAll, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            )
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 700.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Runtime Permission Status Card
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (hasPermission) MaterialTheme.colorScheme.primaryContainer
                        else LiveCoral.copy(alpha = 0.12f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (hasPermission) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                else LiveCoral.copy(alpha = 0.35f),
                                RoundedCornerShape(18.dp)
                            )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (hasPermission) Icons.Rounded.CheckCircle else Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = if (hasPermission) MaterialTheme.colorScheme.primary else LiveCoral,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = if (hasPermission) strings.notifEnabledBanner else strings.enableNotifPermission,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (!hasPermission) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = strings.enableNotifDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("grant_notifications_button")
                                ) {
                                    Text(strings.grantPermission, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Instant Test Notification Triggers
                item {
                    Text(
                        text = strings.testInstantAlerts,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InstantAlertButton(
                            label = strings.sendGoalAlert,
                            icon = Icons.Rounded.SportsSoccer,
                            color = TealPrimary,
                            onClick = { onSendTestAlert(NotificationType.GOAL) },
                            modifier = Modifier.weight(1f).testTag("send_test_goal_alert")
                        )
                        InstantAlertButton(
                            label = strings.sendKickoffAlert,
                            icon = Icons.Rounded.SportsScore,
                            color = RankBlue,
                            onClick = { onSendTestAlert(NotificationType.KICKOFF) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InstantAlertButton(
                            label = strings.sendNewsAlert,
                            icon = Icons.Rounded.Campaign,
                            color = LiveCoral,
                            onClick = { onSendTestAlert(NotificationType.BREAKING_NEWS) },
                            modifier = Modifier.weight(1f)
                        )
                        InstantAlertButton(
                            label = strings.sendTransferAlert,
                            icon = Icons.Rounded.SwapHoriz,
                            color = IndigoSecondary,
                            onClick = { onSendTestAlert(NotificationType.TRANSFER) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Channel Toggles
                item {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.alertTypes,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                    ) {
                        Column {
                            AlertToggleRow(strings.goalAlerts, settings.goalAlerts) { onToggleAlert(NotificationType.GOAL, it) }
                            AlertToggleRow(strings.kickoffAlerts, settings.kickoffAlerts) { onToggleAlert(NotificationType.KICKOFF, it) }
                            AlertToggleRow(strings.redCardAlerts, settings.redCardAlerts) { onToggleAlert(NotificationType.RED_CARD, it) }
                            AlertToggleRow(strings.lineupAlerts, settings.lineupAlerts) { onToggleAlert(NotificationType.LINEUP, it) }
                            AlertToggleRow(strings.breakingNewsAlerts, settings.breakingNewsAlerts) { onToggleAlert(NotificationType.BREAKING_NEWS, it) }
                            AlertToggleRow(strings.transferAlerts, settings.transferAlerts, last = true) { onToggleAlert(NotificationType.TRANSFER, it) }
                        }
                    }
                }

                // Inbox History
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.recentAlerts,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (settings.alertInbox.any { !it.isRead }) {
                            TextButton(onClick = onMarkAllRead) { Text(strings.markAllRead) }
                        }
                    }
                }

                if (settings.alertInbox.isEmpty()) {
                    item {
                        EmptyStateCard(title = strings.recentAlerts, subtitle = strings.noAlertsYet)
                    }
                } else {
                    items(settings.alertInbox, key = { it.id }) { alert ->
                        val accent = when (alert.type) {
                            NotificationType.GOAL -> TealPrimary
                            NotificationType.RED_CARD -> LiveCoral
                            NotificationType.KICKOFF -> RankBlue
                            NotificationType.TRANSFER -> IndigoSecondary
                            else -> TealPrimary
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (!alert.isRead) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                            else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                                .clickable(enabled = alert.matchId != null) {
                                    alert.matchId?.let(onOpenMatch)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(accent.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (alert.type == NotificationType.GOAL) Icons.Rounded.SportsSoccer
                                        else if (alert.type == NotificationType.TRANSFER) Icons.Rounded.SwapHoriz
                                        else Icons.Rounded.NotificationsActive,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = alert.displayTitle(lang),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (!alert.isRead) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(accent)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = alert.displayBody(lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = alert.timestamp,
                                        fontSize = 10.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }
}

@Composable
private fun InstantAlertButton(
    label: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.12f),
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, color.copy(alpha = 0.30f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, color = color, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
        }
    }
}

@Composable
private fun AlertToggleRow(
    title: String,
    checked: Boolean,
    last: Boolean = false,
    onCheckedChange: (Boolean) -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!checked) }
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
            )
        }
        if (!last) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
        }
    }
}
