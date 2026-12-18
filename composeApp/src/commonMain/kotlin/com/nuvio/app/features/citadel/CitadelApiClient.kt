package com.nuvio.app.features.citadel

import com.nuvio.app.core.network.createApiHttpClient
import com.nuvio.app.core.network.readBoundedResponseBody
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object CitadelApiClient {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    private val client by lazy { createApiHttpClient() }

    private fun baseUrl(): String {
        val raw = CitadelSettingsRepository.current.workerUrl.trim()
        return if (raw.startsWith("http://") || raw.startsWith("https://")) {
            raw.trimEnd('/')
        } else {
            CitadelSettings.DEFAULT_CITADEL_WORKER_URL
        }
    }

    private fun byokHeaders(): Map<String, String> {
        val cfg = CitadelSettingsRepository.current
        val out = linkedMapOf<String, String>()
        out["X-Vision-Provider"] = cfg.visionProvider.ifBlank { "auto" }
        cfg.tmdbApiKey.trim().takeIf { it.isNotEmpty() }?.let { out["X-TMDB-Key"] = it }
        cfg.geminiApiKey.trim().takeIf { it.isNotEmpty() }?.let { out["X-Gemini-Key"] = it }
        cfg.groqApiKey.trim().takeIf { it.isNotEmpty() }?.let { out["X-Groq-Key"] = it }
        cfg.customAiBaseUrl.trim().takeIf { it.isNotEmpty() }?.let { out["X-Custom-AI-Url"] = it }
        cfg.customAiApiKey.trim().takeIf { it.isNotEmpty() }?.let { out["X-Custom-AI-Key"] = it }
        cfg.customAiModel.trim().takeIf { it.isNotEmpty() }?.let { out["X-Custom-AI-Model"] = it }
        return out
    }

    suspend fun analyzeXRay(request: CitadelXRayRequest): Result<CitadelXRayResponse> = runCatching {
        val res = client.post("${baseUrl()}/api/xray/analyze") {
            contentType(ContentType.Application.Json)
            byokHeaders().forEach { (k, v) -> header(k, v) }
            setBody(json.encodeToString(request))
        }
        val body = readBoundedResponseBody(res.bodyAsChannel(), null)
        if (!res.status.isSuccess()) {
            throw IllegalStateException("X-Ray HTTP ${res.status.value}: ${body.take(180)}")
        }
        json.decodeFromString<CitadelXRayResponse>(body)
    }

    suspend fun testVisionAi(): Result<CitadelVisionTestResponse> = runCatching {
        val res = client.post("${baseUrl()}/api/xray/test") {
            contentType(ContentType.Application.Json)
            byokHeaders().forEach { (k, v) -> header(k, v) }
        }
        val body = readBoundedResponseBody(res.bodyAsChannel(), null)
        json.decodeFromString<CitadelVisionTestResponse>(body)
    }

    suspend fun fetchActorProfile(personId: Int): Result<CitadelActorProfile> = runCatching {
        val res = client.get("${baseUrl()}/api/actors/$personId") {
            byokHeaders().forEach { (k, v) -> header(k, v) }
        }
        val body = readBoundedResponseBody(res.bodyAsChannel(), null)
        if (!res.status.isSuccess()) {
            throw IllegalStateException("Actor HTTP ${res.status.value}")
        }
        json.decodeFromString<CitadelActorProfile>(body)
    }

    suspend fun fetchWorkedWith(personId: Int): Result<List<CitadelWorkedWithCoStar>> = runCatching {
        val res = client.get("${baseUrl()}/api/actors/$personId/worked-with") {
            byokHeaders().forEach { (k, v) -> header(k, v) }
        }
        val body = readBoundedResponseBody(res.bodyAsChannel(), null)
        if (!res.status.isSuccess()) {
            throw IllegalStateException("Worked With HTTP ${res.status.value}")
        }
        json.decodeFromString<CitadelWorkedWithResponse>(body).coStars
    }
}
