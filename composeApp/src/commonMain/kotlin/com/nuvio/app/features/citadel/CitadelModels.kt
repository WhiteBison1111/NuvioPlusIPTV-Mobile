package com.nuvio.app.features.citadel

import kotlinx.serialization.Serializable

@Serializable
data class CitadelSettings(
    val workerUrl: String = DEFAULT_CITADEL_WORKER_URL,
    val tmdbApiKey: String = "",
    val visionProvider: String = "auto",
    val geminiApiKey: String = "",
    val groqApiKey: String = "",
    val customAiBaseUrl: String = "",
    val customAiApiKey: String = "",
    val customAiModel: String = "gpt-4o-mini",
    val xrayEnabled: Boolean = true,
    val autoXRayOnPause: Boolean = true,
) {
    companion object {
        const val DEFAULT_CITADEL_WORKER_URL = "https://normandy-tv-worker.ztwy6dzb7p.workers.dev"
    }
}

@Serializable
data class CitadelCastCandidate(
    val id: Int,
    val name: String,
    val character: String,
    val profilePath: String? = null,
    val roleKind: String? = null,
    val order: Int = 0,
)

@Serializable
data class CitadelXRayRequest(
    val mediaId: String,
    val title: String,
    val releaseYear: String? = null,
    val mediaType: String = "movie",
    val season: Int? = null,
    val episode: Int? = null,
    val timestampSec: Double,
    val frameBase64: String? = null,
    val dialogueContext: String? = null,
    val forceRescan: Boolean = false,
    val cast: List<CitadelCastCandidate> = emptyList(),
)

@Serializable
data class CitadelXRayActor(
    val id: Int,
    val name: String,
    val character: String = "Featured Role",
    val profilePath: String? = null,
    val roleKind: String = "live_action",
    val confidence: Double = 0.85,
    val bio: String = "",
)

@Serializable
data class CitadelXRayResponse(
    val mediaId: String = "",
    val timestampSec: Double = 0.0,
    val provider: String = "cast-fallback",
    val frameCaptured: Boolean = false,
    val note: String? = null,
    val signalsUsed: List<String> = emptyList(),
    val actors: List<CitadelXRayActor> = emptyList(),
)

@Serializable
data class CitadelVisionTestResponse(
    val ok: Boolean = false,
    val provider: String = "auto",
    val model: String? = null,
    val visionVerified: Boolean = false,
    val error: String? = null,
)

@Serializable
data class CitadelAwardItem(
    val year: Int = 0,
    val status: String = "nominated",
    val name: String = "",
    val work: String? = null,
)

@Serializable
data class CitadelActorProfile(
    val id: Int = 0,
    val name: String = "",
    val subtitle: String = "",
    val biography: String = "",
    val birthday: String? = null,
    val age: Int? = null,
    val placeOfBirth: String? = null,
    val profilePath: String? = null,
    val trendingRank: Int? = null,
    val awardsWon: Int = 0,
    val awardsNominated: Int = 0,
    val awards: List<CitadelAwardItem> = emptyList(),
    val movieCount: Int = 0,
    val seriesCount: Int = 0,
    val firstRoleYear: Int? = null,
)

@Serializable
data class CitadelSharedTitle(
    val id: Int = 0,
    val mediaType: String = "movie",
    val title: String = "",
    val year: Int? = null,
    val poster: String? = null,
    val coStarCharacter: String? = null,
)

@Serializable
data class CitadelWorkedWithCoStar(
    val id: Int = 0,
    val name: String = "",
    val profilePath: String? = null,
    val titlesTogether: Int = 0,
    val firstYear: Int? = null,
    val latestYear: Int? = null,
    val sharedTitles: List<CitadelSharedTitle> = emptyList(),
)

@Serializable
data class CitadelWorkedWithResponse(
    val coStars: List<CitadelWorkedWithCoStar> = emptyList(),
    val source: String? = null,
)
