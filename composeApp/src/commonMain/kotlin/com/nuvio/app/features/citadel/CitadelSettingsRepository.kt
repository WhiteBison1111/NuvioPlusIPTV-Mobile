package com.nuvio.app.features.citadel

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object CitadelSettingsRepository {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    private var loaded = false
    private val _state = MutableStateFlow(CitadelSettings())
    val state: StateFlow<CitadelSettings> = _state.asStateFlow()

    val current: CitadelSettings
        get() {
            ensureLoaded()
            return _state.value
        }

    fun ensureLoaded() {
        if (loaded) return
        loaded = true
        val raw = runCatching { CitadelSettingsStorage.loadRaw() }.getOrNull()
        if (!raw.isNullOrBlank()) {
            runCatching { json.decodeFromString<CitadelSettings>(raw) }
                .onSuccess { decoded ->
                    _state.value = decoded.copy(
                        workerUrl = decoded.workerUrl.trim().ifBlank {
                            CitadelSettings.DEFAULT_CITADEL_WORKER_URL
                        },
                    )
                }
        }
    }

    fun update(transform: (CitadelSettings) -> CitadelSettings) {
        ensureLoaded()
        val updated = transform(_state.value)
        _state.value = updated
        runCatching {
            CitadelSettingsStorage.saveRaw(json.encodeToString(updated))
        }
    }
}
