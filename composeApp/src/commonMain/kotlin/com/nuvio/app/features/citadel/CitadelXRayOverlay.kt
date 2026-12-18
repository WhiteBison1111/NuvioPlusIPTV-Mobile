package com.nuvio.app.features.citadel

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage

private fun roleBadgeLabel(kind: String): String = when (kind) {
    "live_action" -> "ON SCREEN"
    "in_scene" -> "IN SCENE"
    "voice" -> "VOICE ACTOR"
    "animated" -> "ANIMATED"
    "cgi" -> "CGI / MO-CAP"
    "masked" -> "MASKED"
    else -> "CAST"
}

private fun providerBadgeLabel(provider: String): String = when (provider) {
    "gemini" -> "Gemini Vision"
    "groq" -> "Groq Vision"
    "workers_ai" -> "Workers AI"
    "openai_compat" -> "Custom AI"
    "cache" -> "Cached"
    else -> "Billed Cast"
}

@Composable
fun CitadelXRayOverlay(
    title: String,
    response: CitadelXRayResponse?,
    loading: Boolean,
    errorMessage: String?,
    onRescan: () -> Unit,
    onDismiss: () -> Unit,
    onOpenPerson: (personId: Int, name: String, profilePath: String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val actors = response?.actors.orEmpty()
    var selectedIdx by remember(response?.timestampSec, actors.size) { mutableIntStateOf(0) }
    LaunchedEffect(actors.size) {
        if (selectedIdx >= actors.size) selectedIdx = 0
    }
    val selected = actors.getOrNull(selectedIdx)
    val accent = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0f to Color.Black.copy(alpha = 0.65f),
                        0.32f to Color.Transparent,
                        0.60f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.88f),
                    ),
                ),
            ),
    ) {
        // Top Header Pill
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xCC111116))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFFFCD34D),
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (loading) {
                        "Citadel X-Ray · Scanning frame…"
                    } else {
                        "Citadel X-Ray · ${providerBadgeLabel(response?.provider ?: "cast-fallback")}"
                    },
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = onRescan,
                    enabled = !loading,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xCC111116))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Rescan frame",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xCC111116))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close X-Ray",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        // Bottom X-Ray Strip + Selected Actor Floating Card
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(bottom = 22.dp, start = 20.dp, end = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage,
                    color = Color(0xFFFCD34D),
                    fontSize = 12.sp,
                    maxLines = 2,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xCC18140C))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            } else if (!response?.note.isNullOrBlank() && !loading) {
                Text(
                    text = response?.note.orEmpty(),
                    color = Color(0xFFE4E4E7),
                    fontSize = 11.sp,
                    maxLines = 2,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xBF121218))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }

            if (loading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xD9101014))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    CircularProgressIndicator(
                        color = accent,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Analyzing paused scene in $title…",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            } else if (selected != null) {
                // Floating Selected Actor Bio Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xDD111116),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(20.dp)),
                ) {
                    Row(
                        modifier = Modifier
                            .clickable {
                                onOpenPerson(selected.id, selected.name, selected.profilePath)
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF27272A)),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (!selected.profilePath.isNullOrBlank()) {
                                AsyncImage(
                                    model = selected.profilePath,
                                    contentDescription = selected.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = Color(0xFFA1A1AA),
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = selected.name,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = roleBadgeLabel(selected.roleKind),
                                    color = Color(0xFF09090B),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFF5C518))
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                            Text(
                                text = "as ${selected.character}",
                                color = Color(0xFFD4D4D8),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (selected.bio.isNotBlank()) {
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = selected.bio,
                                    color = Color(0xFFA1A1AA),
                                    fontSize = 11.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White)
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                        ) {
                            Text(
                                text = "Profile",
                                color = Color(0xFF09090B),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                // Bottom Circular Cast Strip
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(actors) { idx, actor ->
                        val isSelected = idx == selectedIdx
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(64.dp)
                                .clickable { selectedIdx = idx },
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) accent else Color.White.copy(alpha = 0.25f),
                                        shape = CircleShape,
                                    )
                                    .background(Color(0xFF27272A)),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (!actor.profilePath.isNullOrBlank()) {
                                    AsyncImage(
                                        model = actor.profilePath,
                                        contentDescription = actor.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = Color(0xFFA1A1AA),
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = actor.name.substringBefore(" "),
                                color = if (isSelected) Color.White else Color(0xFFB4B4BC),
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
