package com.nuvio.app.features.citadel

import android.content.Context
import com.nuvio.app.features.player.PlayerSettingsStorage

actual object CitadelSettingsStorage {
    private const val PREFS_NAME = "citadel_settings"
    private const val KEY_JSON = "settings_json_v1"

    actual fun loadRaw(): String? {
        val ctx = PlayerSettingsStorage.applicationContext() ?: return null
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_JSON, null)
    }

    actual fun saveRaw(json: String) {
        val ctx = PlayerSettingsStorage.applicationContext() ?: return
        ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_JSON, json)
            .apply()
    }
}
