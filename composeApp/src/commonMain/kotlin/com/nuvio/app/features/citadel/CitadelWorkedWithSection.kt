package com.nuvio.app.features.citadel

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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage

enum class CitadelActorTab(val label: String) {
    Overview("Filmography"),
    WorkedWith("Worked With"),
}

@Composable
fun CitadelActorTabBar(
    selectedTab: CitadelActorTab,
    onSelect: (CitadelActorTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = MaterialTheme.colorScheme.primary
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(50))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        CitadelActorTab.entries.forEach { tab ->
            val active = tab == selectedTab
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (active) accent else Color.Transparent)
                    .clickable { onSelect(tab) }
                    .padding(horizontal = 18.dp, vertical = 8.dp),
            ) {
                Text(
                    text = tab.label,
                    color = if (active) Color(0xFF09090B) else Color.White.copy(alpha = 0.8f),
                    fontSize = 13.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
fun CitadelActorHighlightsStrip(
    personId: Int,
    modifier: Modifier = Modifier,
) {
    var profile by remember(personId) { mutableStateOf<CitadelActorProfile?>(null) }

    LaunchedEffect(personId) {
        CitadelApiClient.fetchActorProfile(personId)
            .onSuccess { profile = it }
    }

    val p = profile ?: return
    val hasStats = p.movieCount > 0 || p.seriesCount > 0 || p.awardsWon > 0 || p.awardsNominated > 0 || p.trendingRank != null
    if (!hasStats) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (p.movieCount > 0) {
                StatChip("Movies", "${p.movieCount}", Modifier.weight(1f))
            }
            if (p.seriesCount > 0) {
                StatChip("Series", "${p.seriesCount}", Modifier.weight(1f))
            }
            if (p.firstRoleYear != null) {
                StatChip("Since", "${p.firstRoleYear}", Modifier.weight(1f))
            }
            if (p.trendingRank != null) {
                StatChip("Trend", "#${p.trendingRank}", Modifier.weight(1f))
            }
        }

        if (p.awardsWon > 0 || p.awardsNominated > 0) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF1A1812))
                    .border(1.dp, Color(0xFFF5C518).copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = Color(0xFFF5C518),
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "${p.awardsWon} won · ${p.awardsNominated} nominated",
                    color = Color(0xFFFDE68A),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = label,
            color = Color(0xFFA1A1AA),
            fontSize = 10.sp,
            maxLines = 1,
        )
    }
}

@Composable
fun CitadelWorkedWithSection(
    personId: Int,
    onOpenPerson: (personId: Int, name: String, profilePath: String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var loading by remember(personId) { mutableStateOf(true) }
    var errorMsg by remember(personId) { mutableStateOf<String?>(null) }
    var coStars by remember(personId) { mutableStateOf<List<CitadelWorkedWithCoStar>>(emptyList()) }

    LaunchedEffect(personId) {
        loading = true
        errorMsg = null
        CitadelApiClient.fetchWorkedWith(personId)
            .onSuccess { coStars = it }
            .onFailure { errorMsg = it.message ?: "Could not load Worked With graph" }
        loading = false
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = "Frequent Co-Stars & Collaborators",
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        when {
            loading -> {
                Row(
                    modifier = Modifier.padding(vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    Text("Calculating co-star graph via Citadel Worker…", color = Color(0xFFA1A1AA), fontSize = 13.sp)
                }
            }
            errorMsg != null -> {
                Text(
                    text = "${errorMsg.orEmpty()}\nSet a TMDB API key in Settings › Citadel X-Ray & AI if needed.",
                    color = Color(0xFFFCD34D),
                    fontSize = 13.sp,
                )
            }
            coStars.isEmpty() -> {
                Text(
                    text = "No shared credits found yet for this actor.",
                    color = Color(0xFFA1A1AA),
                    fontSize = 13.sp,
                )
            }
            else -> {
                coStars.forEach { star ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White.copy(alpha = 0.06f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(18.dp))
                            .clickable { onOpenPerson(star.id, star.name, star.profilePath) },
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF27272A)),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (!star.profilePath.isNullOrBlank()) {
                                    AsyncImage(
                                        model = star.profilePath,
                                        contentDescription = star.name,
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
                                Text(
                                    text = star.name,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                val count = if (star.titlesTogether > 0) star.titlesTogether else star.sharedTitles.size
                                val span = if (star.firstYear != null && star.latestYear != null && star.firstYear != star.latestYear) {
                                    " (${star.firstYear}–${star.latestYear})"
                                } else {
                                    star.firstYear?.let { " ($it)" } ?: ""
                                }
                                Text(
                                    text = "$count shared ${if (count == 1) "title" else "titles"}$span",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                val titlesPreview = star.sharedTitles
                                    .take(3)
                                    .mapNotNull { it.title.takeIf(String::isNotBlank) }
                                    .joinToString(" · ")
                                if (titlesPreview.isNotBlank()) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = titlesPreview,
                                        color = Color(0xFFA1A1AA),
                                        fontSize = 11.sp,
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
    }
}
