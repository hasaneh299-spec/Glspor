package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.data.PlayerPhotoResolver
import com.example.ui.theme.DisplayLatinFontFamily

/**
 * Displays a real footballer portrait photo using a multi-source live chain:
 * 1. Cached verified photo URL (TheSportsDB / Wikimedia)
 * 2. Provided primary headshot URL (e.g., ESPN)
 * 3. Live lookup via [PlayerPhotoResolver] if primary URL is missing or returns 404
 */
@Composable
fun PlayerAvatar(
    headshotUrl: String?,
    contentDescription: String,
    playerName: String = contentDescription,
    teamHint: String? = null,
    size: Dp = 40.dp,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    fallbackText: String? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lookupKey = remember(playerName, teamHint) { playerName.trim() }
    val cachedUrl = remember(lookupKey) { PlayerPhotoResolver.getCachedUrl(lookupKey) }

    var resolvedUrl by remember(lookupKey) { mutableStateOf(cachedUrl) }
    var primaryFailed by remember(headshotUrl, lookupKey) { mutableStateOf(false) }
    var resolvedFailed by remember(resolvedUrl) { mutableStateOf(false) }

    LaunchedEffect(lookupKey, teamHint, headshotUrl, primaryFailed) {
        val needLookup = lookupKey.length >= 3 &&
            resolvedUrl == null &&
            (headshotUrl.isNullOrBlank() || primaryFailed)
        if (needLookup) {
            val found = PlayerPhotoResolver.resolvePlayerPhoto(lookupKey, teamHint)
            if (!found.isNullOrBlank()) {
                resolvedUrl = found
                resolvedFailed = false
            }
        }
    }

    val activeUrl = when {
        !resolvedUrl.isNullOrBlank() && !resolvedFailed -> resolvedUrl
        !headshotUrl.isNullOrBlank() && !primaryFailed -> headshotUrl
        else -> null
    }

    val fallbackContent: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(containerColor),
            contentAlignment = Alignment.Center
        ) {
            if (!fallbackText.isNullOrBlank()) {
                Text(
                    text = fallbackText,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontFamily = DisplayLatinFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (size.value * 0.31f).coerceIn(9f, 18f).sp
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    modifier = Modifier.size(size * 0.56f),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        if (activeUrl != null) {
            val isUsingResolved = activeUrl == resolvedUrl
            SubcomposeAsyncImage(
                model = remember(activeUrl) { PlayerPhotoResolver.buildPlayerImageRequest(context, activeUrl) },
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize(),
                loading = { fallbackContent() },
                error = { fallbackContent() },
                onError = {
                    if (isUsingResolved) {
                        resolvedFailed = true
                    } else {
                        primaryFailed = true
                    }
                }
            )
        } else {
            fallbackContent()
        }
    }
}
