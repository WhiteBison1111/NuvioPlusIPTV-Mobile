package com.nuvio.app.features.citadel

import platform.Foundation.NSUserDefaults

actual object CitadelSettingsStorage {
    private const val KEY_JSON = "citadel_settings_json_v1"

    actual fun loadRaw(): String? =
        NSUserDefaults.standardUserDefaults.stringForKey(KEY_JSON)

    actual fun saveRaw(json: String) {
        NSUserDefaults.standardUserDefaults.setObject(json, forKey = KEY_JSON)
    }
}
