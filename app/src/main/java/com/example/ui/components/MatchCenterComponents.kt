package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CommentaryItem
import com.example.data.H2HMatch
import com.example.data.MatchEvent
import com.example.data.MatchPrediction
import com.example.data.MatchStatus
import com.example.data.SubPlayerItem
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.GoldStar
import com.example.ui.theme.LiveCoral
import com.example.ui.theme.WinGreen
import kotlin.math.abs

@Composable
fun MatchClockTimelineBar(
    events: List<MatchEvent>,
    status: MatchStatus,
    liveMinute: Int,
    homeColor: Color,
    awayColor: Color
) {
    val progress = when (status) {
        MatchStatus.FINISHED -> 1f
        MatchStatus.HALFTIME -> 0.5f
        MatchStatus.LIVE -> (liveMinute / 90f).coerceIn(0.05f, 1f)
        MatchStatus.UPCOMING -> 0f
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("0'", fontFamily = DisplayLatinFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                Text("HT 45'", fontFamily = DisplayLatinFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                Text("90'", fontFamily = DisplayLatinFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    events.take(8).forEach { ev ->
                        val color = when (ev.type) {
                            "goal" -> if (ev.isHome) homeColor else awayColor
                            "red" -> LiveCoral
                            else -> GoldStar
                        }
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MatchWinPollCard(
    matchId: String,
    homeName: String,
    awayName: String,
    drawLabel: String,
    title: String,
    votesLabel: String,
    selectedPick: String?,
    homeProb: Float?,
    drawProb: Float?,
    awayProb: Float?,
    onVote: (String) -> Unit
) {
    val seed = abs(matchId.hashCode())
    val baseH = homeProb ?: (0.38f + ((seed % 20) / 100f))
    val baseD = drawProb ?: 0.24f
    val baseA = awayProb ?: (1f - baseH - baseD).coerceAtLeast(0.15f)
    val totalVotes = 140 + (seed % 320) + (if (selectedPick != null) 1 else 0)

    val hPct = ((baseH + if (selectedPick == "H") 0.04f else 0f) * 100).toInt().coerceIn(5, 88)
    val aPct = ((baseA + if (selectedPick == "A") 0.04f else 0f) * 100).toInt().coerceIn(5, 88)
    val dPct = (100 - hPct - aPct).coerceAtLeast(5)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("$totalVotes $votesLabel", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple("H", homeName, hPct),
                    Triple("D", drawLabel, dPct),
                    Triple("A", awayName, aPct)
                ).forEach { (code, label, pct) ->
                    val chosen = selectedPick == code
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (chosen) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = if (chosen) 1.5.dp else 1.dp,
                                color = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onVote(code) }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (selectedPick != null || homeProb != null) {
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = "$pct%",
                                    fontFamily = DisplayLatinFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
            if (selectedPick != null || homeProb != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(Modifier.weight(hPct.toFloat()).height(6.dp).background(MaterialTheme.colorScheme.primary))
                    Box(Modifier.weight(dPct.toFloat()).height(6.dp).background(MaterialTheme.colorScheme.outline))
                    Box(Modifier.weight(aPct.toFloat()).height(6.dp).background(MaterialTheme.colorScheme.secondary))
                }
            }
        }
    }
}

@Composable
fun CommentaryRowCard(item: CommentaryItem) {
    val badgeBg = when {
        item.isScoring -> MaterialTheme.colorScheme.primary
        item.isCard -> GoldStar
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val badgeFg = if (item.isScoring || item.isCard) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (item.isScoring) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(14.dp)
            )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(badgeBg)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = item.minuteLabel,
                    fontFamily = DisplayLatinFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = badgeFg
                )
            }
            Text(
                text = item.text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun H2HRowItem(item: H2HMatch) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(item.competition, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            Text(item.dateLabel, fontFamily = DisplayLatinFontFamily, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(item.homeName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                Text(
                    text = item.scoreText,
                    fontFamily = DisplayLatinFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
            Text(item.awayName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), textAlign = TextAlign.End, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun SubPlayerRow(sub: SubPlayerItem, teamHint: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (sub.number > 0) sub.number.toString() else "-",
                fontFamily = DisplayLatinFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
        PlayerAvatar(
            headshotUrl = sub.headshotUrl,
            contentDescription = sub.name,
            playerName = sub.fullNameEn ?: sub.name,
            teamHint = teamHint,
            size = 36.dp
        )
        Text(
            text = sub.name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = sub.position,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ExactScorePredictorCard(
    matchId: String,
    homeName: String,
    awayName: String,
    title: String,
    saveLabel: String,
    savedLabel: String,
    existingPrediction: MatchPrediction?,
    isFinished: Boolean,
    actualHomeScore: Int?,
    actualAwayScore: Int?,
    onSave: (Int, Int) -> Unit
) {
    var homeGoals by remember(matchId, existingPrediction) { mutableIntStateOf(existingPrediction?.homeGoals ?: 1) }
    var awayGoals by remember(matchId, existingPrediction) { mutableIntStateOf(existingPrediction?.awayGoals ?: 0) }
    val isSavedSame = existingPrediction != null &&
        existingPrediction.homeGoals == homeGoals &&
        existingPrediction.awayGoals == awayGoals
    val exactHit = isFinished && existingPrediction != null &&
        actualHomeScore == existingPrediction.homeGoals &&
        actualAwayScore == existingPrediction.awayGoals

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (exactHit) WinGreen else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (exactHit) Icons.Rounded.EmojiEvents else Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = if (exactHit) GoldStar else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (existingPrediction != null) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background((if (exactHit) WinGreen else MaterialTheme.colorScheme.primary).copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (exactHit) "🎯 ${existingPrediction.homeGoals} - ${existingPrediction.awayGoals}"
                            else "${existingPrediction.homeGoals} - ${existingPrediction.awayGoals}",
                            fontFamily = DisplayLatinFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (exactHit) WinGreen else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Home team stepper
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = homeName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (!isFinished && homeGoals > 0) homeGoals-- },
                            enabled = !isFinished
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease home score")
                        }
                        Text(
                            text = homeGoals.toString(),
                            fontFamily = DisplayLatinFontFamily,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(
                            onClick = { if (!isFinished && homeGoals < 15) homeGoals++ },
                            enabled = !isFinished
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase home score")
                        }
                    }
                }

                Text(
                    text = ":",
                    fontFamily = DisplayLatinFontFamily,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Away team stepper
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = awayName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (!isFinished && awayGoals > 0) awayGoals-- },
                            enabled = !isFinished
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease away score")
                        }
                        Text(
                            text = awayGoals.toString(),
                            fontFamily = DisplayLatinFontFamily,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(
                            onClick = { if (!isFinished && awayGoals < 15) awayGoals++ },
                            enabled = !isFinished
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase away score")
                        }
                    }
                }
            }

            if (!isFinished) {
                Button(
                    onClick = { onSave(homeGoals, awayGoals) },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSavedSame) WinGreen else MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(
                        text = if (isSavedSame) "$savedLabel ✓" else saveLabel,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

