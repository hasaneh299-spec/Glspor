package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.CrestStyle
import com.example.data.FormResult
import com.example.data.League
import com.example.data.NotificationType
import com.example.data.Team
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.DrawSlate
import com.example.ui.theme.GoldStar
import com.example.ui.theme.IndigoSecondary
import com.example.ui.theme.LiveCoral
import com.example.ui.theme.LossRed
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.WinGreen
import com.example.viewmodel.InAppBanner

@Composable
fun BalaShootLogo(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    @Suppress("UNUSED_PARAMETER") runnerColor: Color = MaterialTheme.colorScheme.onBackground,
    @Suppress("UNUSED_PARAMETER") accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val cornerRadius = size * 0.24f
    Image(
        painter = painterResource(id = R.drawable.gl_live_icon_1798051061321),
        contentDescription = "GL Live logo",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .border(
                width = if (size >= 80.dp) 1.5.dp else 0.75.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                shape = RoundedCornerShape(cornerRadius)
            )
    )
}

@Composable
fun TeamCrest(
    team: Team,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    if (!team.logoUrl.isNullOrBlank()) {
        val context = LocalContext.current
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(team.logoUrl)
                .crossfade(true)
                .build(),
            contentDescription = team.nameEn,
            contentScale = ContentScale.Fit,
            modifier = modifier.size(size),
            loading = { TeamCrestFallback(team = team, size = size) },
            error = { TeamCrestFallback(team = team, size = size) }
        )
    } else {
        TeamCrestFallback(team = team, size = size, modifier = modifier)
    }
}

@Composable
private fun TeamCrestFallback(
    team: Team,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val textColor = if (team.primaryColor.luminance() > 0.55f) Color(0xFF0F172A) else Color.White
    val borderColor = if (team.primaryColor.luminance() > 0.8f) team.secondaryColor else Color.Transparent

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            when (team.crestStyle) {
                CrestStyle.CIRCLE -> {
                    drawCircle(color = team.primaryColor)
                    drawCircle(
                        color = team.secondaryColor,
                        radius = w * 0.42f,
                        style = Stroke(width = w * 0.08f)
                    )
                }
                CrestStyle.CROWN_CIRCLE -> {
                    drawCircle(color = team.primaryColor)
                    drawCircle(
                        color = team.secondaryColor,
                        radius = w * 0.42f,
                        style = Stroke(width = w * 0.09f)
                    )
                    // Gold crown top accent
                    val crown = Path().apply {
                        moveTo(w * 0.32f, h * 0.16f)
                        lineTo(w * 0.38f, h * 0.05f)
                        lineTo(w * 0.50f, h * 0.13f)
                        lineTo(w * 0.62f, h * 0.05f)
                        lineTo(w * 0.68f, h * 0.16f)
                        close()
                    }
                    drawPath(crown, color = GoldStar)
                    // Diagonal royal sash
                    drawLine(
                        color = team.accentColor.copy(alpha = 0.25f),
                        start = Offset(w * 0.22f, h * 0.72f),
                        end = Offset(w * 0.78f, h * 0.28f),
                        strokeWidth = w * 0.11f
                    )
                }
                CrestStyle.SHIELD -> {
                    val shield = shieldPath(w, h)
                    drawPath(shield, color = team.primaryColor)
                    drawPath(
                        shield,
                        color = if (borderColor != Color.Transparent) borderColor else team.secondaryColor.copy(alpha = 0.65f),
                        style = Stroke(width = w * 0.06f)
                    )
                }
                CrestStyle.STRIPE_SHIELD -> {
                    val shield = shieldPath(w, h)
                    drawPath(shield, color = team.primaryColor)
                    // Vertical center stripe
                    drawRect(
                        color = team.secondaryColor.copy(alpha = 0.9f),
                        topLeft = Offset(w * 0.34f, h * 0.12f),
                        size = androidx.compose.ui.geometry.Size(w * 0.32f, h * 0.66f)
                    )
                    drawPath(shield, color = team.accentColor, style = Stroke(width = w * 0.065f))
                }
                CrestStyle.DIAMOND -> {
                    val diamond = Path().apply {
                        moveTo(w * 0.5f, h * 0.06f)
                        lineTo(w * 0.92f, h * 0.5f)
                        lineTo(w * 0.5f, h * 0.94f)
                        lineTo(w * 0.08f, h * 0.5f)
                        close()
                    }
                    drawPath(diamond, color = team.primaryColor)
                    drawPath(diamond, color = team.accentColor, style = Stroke(width = w * 0.06f))
                }
                CrestStyle.HEXAGON -> {
                    val hex = Path().apply {
                        moveTo(w * 0.5f, h * 0.05f)
                        lineTo(w * 0.90f, h * 0.26f)
                        lineTo(w * 0.90f, h * 0.74f)
                        lineTo(w * 0.5f, h * 0.95f)
                        lineTo(w * 0.10f, h * 0.74f)
                        lineTo(w * 0.10f, h * 0.26f)
                        close()
                    }
                    drawPath(hex, color = team.primaryColor)
                    drawPath(hex, color = team.accentColor, style = Stroke(width = w * 0.06f))
                }
            }
        }
        val textCol = if (team.crestStyle == CrestStyle.STRIPE_SHIELD) {
            if (team.secondaryColor.luminance() > 0.55f) Color(0xFF0F172A) else Color.White
        } else textColor

        Text(
            text = team.monogram.take(3),
            fontFamily = DisplayLatinFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.27f).sp,
            color = textCol,
            maxLines = 1
        )
    }
}

private fun shieldPath(w: Float, h: Float): Path = Path().apply {
    moveTo(w * 0.50f, h * 0.06f)
    lineTo(w * 0.88f, h * 0.18f)
    lineTo(w * 0.84f, h * 0.58f)
    quadraticTo(w * 0.78f, h * 0.82f, w * 0.50f, h * 0.95f)
    quadraticTo(w * 0.22f, h * 0.82f, w * 0.16f, h * 0.58f)
    lineTo(w * 0.12f, h * 0.18f)
    close()
}

@Composable
fun LeagueBadge(
    league: League,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    if (!league.logoUrl.isNullOrBlank()) {
        val context = LocalContext.current
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(league.logoUrl)
                .crossfade(true)
                .build(),
            contentDescription = league.nameEn,
            contentScale = ContentScale.Fit,
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.22f)),
            loading = { LeagueBadgeFallback(league = league, size = size) },
            error = { LeagueBadgeFallback(league = league, size = size) }
        )
    } else {
        LeagueBadgeFallback(league = league, size = size, modifier = modifier)
    }
}

@Composable
private fun LeagueBadgeFallback(
    league: League,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(league.primaryColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = league.monogram.take(3),
            fontFamily = DisplayLatinFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.30f).sp,
            color = Color.White,
            maxLines = 1
        )
    }
}

@Composable
fun AnimatedLivePulseDot(
    color: Color = LiveCoral,
    size: Dp = 8.dp
) {
    val transition = rememberInfiniteTransition(label = "live_pulse")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "pulse_alpha"
    )
    Box(
        modifier = Modifier
            .size(size)
            .alpha(alpha)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
fun FormResultRow(results: List<FormResult>, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        results.forEach { res ->
            val bg = when (res) {
                FormResult.W -> WinGreen
                FormResult.D -> DrawSlate
                FormResult.L -> LossRed
            }
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = res.name,
                    color = Color.White,
                    fontFamily = DisplayLatinFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun TopBackHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
        )
        trailing()
    }
}

@Composable
fun NotificationToastBanner(
    banner: InAppBanner?,
    onTap: (InAppBanner) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = banner != null,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier
    ) {
        if (banner != null) {
            val accent = when (banner.type) {
                NotificationType.GOAL -> TealPrimary
                NotificationType.RED_CARD -> LiveCoral
                NotificationType.TRANSFER -> IndigoSecondary
                else -> TealPrimary
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .clickable { onTap(banner) },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp,
                tonalElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        val icon = when (banner.type) {
                            NotificationType.GOAL -> Icons.Rounded.SportsSoccer
                            NotificationType.TRANSFER -> Icons.Rounded.SwapHoriz
                            else -> Icons.Rounded.NotificationsActive
                        }
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = banner.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = banner.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(20.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SportsSoccer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
