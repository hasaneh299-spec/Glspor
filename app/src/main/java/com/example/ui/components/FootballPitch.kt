package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.PitchPlayerNode
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.GoldStar
import com.example.ui.theme.PitchDarkGrass
import com.example.ui.theme.PitchEdge
import com.example.ui.theme.PitchLightGrass

@Composable
fun FootballPitchView(
    players: List<PitchPlayerNode>,
    formationLabel: String,
    showPositionMode: Boolean,
    modeLabel: String,
    language: AppLanguage,
    teamColor: Color,
    onToggleMode: () -> Unit,
    onPlayerClick: (String) -> Unit,
    teamHint: String? = null,
    modifier: Modifier = Modifier
) {
    // Keep tactical left-right orientation consistent regardless of RTL
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(0.76f)
                .clip(RoundedCornerShape(18.dp))
                .border(2.dp, PitchEdge, RoundedCornerShape(18.dp))
        ) {
            val pitchW = maxWidth
            val pitchH = maxHeight

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Alternating lush mowed grass stripes
                val stripes = 10
                val stripeH = h / stripes
                for (i in 0 until stripes) {
                    drawRect(
                        color = if (i % 2 == 0) PitchLightGrass else PitchDarkGrass,
                        topLeft = Offset(0f, i * stripeH),
                        size = Size(w, stripeH + 1f)
                    )
                }

                val lineColor = Color.White.copy(alpha = 0.55f)
                val stroke = Stroke(width = 3f)
                val pad = w * 0.045f

                // Outer pitch touchline
                drawRect(
                    color = lineColor,
                    topLeft = Offset(pad, pad),
                    size = Size(w - pad * 2, h - pad * 2),
                    style = stroke
                )

                // Halfway line
                drawLine(
                    color = lineColor,
                    start = Offset(pad, h / 2f),
                    end = Offset(w - pad, h / 2f),
                    strokeWidth = 3f
                )

                // Center circle & spot
                drawCircle(
                    color = lineColor,
                    radius = w * 0.145f,
                    center = Offset(w / 2f, h / 2f),
                    style = stroke
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.8f),
                    radius = 5f,
                    center = Offset(w / 2f, h / 2f)
                )

                // Top penalty box
                drawRect(
                    color = lineColor,
                    topLeft = Offset(w * 0.22f, pad),
                    size = Size(w * 0.56f, h * 0.16f),
                    style = stroke
                )
                drawRect(
                    color = lineColor,
                    topLeft = Offset(w * 0.36f, pad),
                    size = Size(w * 0.28f, h * 0.065f),
                    style = stroke
                )

                // Bottom penalty box
                drawRect(
                    color = lineColor,
                    topLeft = Offset(w * 0.22f, h - pad - h * 0.16f),
                    size = Size(w * 0.56f, h * 0.16f),
                    style = stroke
                )
                drawRect(
                    color = lineColor,
                    topLeft = Offset(w * 0.36f, h - pad - h * 0.065f),
                    size = Size(w * 0.28f, h * 0.065f),
                    style = stroke
                )
            }

            // Player formation nodes
            players.forEach { node ->
                val nodeW = 68.dp
                val offsetX = (pitchW * node.xFraction) - (nodeW / 2)
                val offsetY = (pitchH * node.yFraction) - 24.dp

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .offset(x = offsetX, y = offsetY)
                        .width(nodeW)
                        .clickable(enabled = node.playerId != null) {
                            node.playerId?.let(onPlayerClick)
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        PlayerAvatar(
                            headshotUrl = node.headshotUrl,
                            contentDescription = node.displayName(language),
                            playerName = node.fullNameEn ?: node.nameEn,
                            teamHint = teamHint,
                            size = 42.dp,
                            containerColor = Color.White,
                            fallbackText = if (showPositionMode) node.positionCode else node.number.toString(),
                            modifier = Modifier
                                .border(2.5.dp, teamColor, CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(19.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(1.5.dp, teamColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (showPositionMode) node.positionCode.take(2) else node.number.toString(),
                                color = Color(0xFF0F172A),
                                fontFamily = DisplayLatinFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (showPositionMode) 7.5.sp else 9.sp
                            )
                        }
                        if (node.isCaptain) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(GoldStar)
                                    .border(1.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "C",
                                    color = Color(0xFF1F1300),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                    Text(
                        text = node.displayName(language),
                        color = Color.White,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.42f))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }

            // Bottom toggle chip (Number / Position)
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
                    .clickable(onClick = onToggleMode),
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.94f),
                shadowElevation = 2.dp
            ) {
                Text(
                    text = "$modeLabel ▾",
                    color = Color(0xFF0F172A),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            // Formation badge chip
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp),
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.94f),
                shadowElevation = 2.dp
            ) {
                Text(
                    text = formationLabel,
                    color = Color(0xFF0F172A),
                    fontFamily = DisplayLatinFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}
