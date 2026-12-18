package com.nuvio.app.features.citadel

expect object CitadelSettingsStorage {
    fun loadRaw(): String?
    fun saveRaw(json: String)
}
