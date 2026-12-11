package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.museBridgeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "muse_bridge_preferences"
)

enum class TriggerMode(
    val id: String,
    val shortBadge: String,
    val requiresMediaSession: Boolean
) {
    DOUBLE_TAP(
        id = "DOUBLE_TAP",
        shortBadge = "2× TAP",
        requiresMediaSession = true
    ),
    TRIPLE_TAP(
        id = "TRIPLE_TAP",
        shortBadge = "3× TAP",
        requiresMediaSession = true
    ),
    LONG_PRESS_ASSIST(
        id = "LONG_PRESS_ASSIST",
        shortBadge = "HOLD ASSIST",
        requiresMediaSession = false
    );

    companion object {
        fun fromId(id: String?): TriggerMode {
            // Migrate any legacy SINGLE_TAP or unknown value cleanly to DOUBLE_TAP
            return entries.firstOrNull { it.id == id } ?: DOUBLE_TAP
        }
    }
}

data class MuseBridgeSettings(
    val triggerMode: TriggerMode = TriggerMode.DOUBLE_TAP,
    val routeBluetoothSco: Boolean = false,
    val wakeScreenOnTrigger: Boolean = true,
    val triggerAgainToEndSession: Boolean = true,
    val volumeSwipeToEndCall: Boolean = true,
    val primeSilentAudio: Boolean = true,
    val autoReclaimMediaFocus: Boolean = true,
    val cooldownSeconds: Int = 5,
    val autoUnlockAndRelock: Boolean = false,
    val autoConfirmPin: Boolean = true,
    val keepMusicFocusedAfterHangUp: Boolean = false
)

class MuseBridgePreferences(private val context: Context) {

    private object Keys {
        val TRIGGER_MODE = stringPreferencesKey("trigger_mode")
        val FORCE_LEGACY_SCO = booleanPreferencesKey("force_legacy_sco_routing")
        val WAKE_SCREEN_ON_TRIGGER = booleanPreferencesKey("wake_screen_on_trigger")
        val VOLUME_SWIPE_TO_END = booleanPreferencesKey("volume_swipe_to_end_call")
        val AUTO_UNLOCK_AND_RELOCK = booleanPreferencesKey("auto_unlock_and_relock")
        val AUTO_CONFIRM_PIN = booleanPreferencesKey("auto_confirm_pin")
        val KEEP_MUSIC_FOCUSED_AFTER_HANGUP = booleanPreferencesKey("keep_music_focused_after_hangup")
    }

    val settingsFlow: Flow<MuseBridgeSettings> = context.museBridgeDataStore.data.map { prefs ->
        MuseBridgeSettings(
            triggerMode = TriggerMode.fromId(prefs[Keys.TRIGGER_MODE]),
            routeBluetoothSco = prefs[Keys.FORCE_LEGACY_SCO] ?: false,
            wakeScreenOnTrigger = prefs[Keys.WAKE_SCREEN_ON_TRIGGER] ?: true,
            // Always enabled behind the scenes for reliable hands-free operation
            triggerAgainToEndSession = true,
            volumeSwipeToEndCall = prefs[Keys.VOLUME_SWIPE_TO_END] ?: true,
            primeSilentAudio = true,
            autoReclaimMediaFocus = true,
            cooldownSeconds = 5,
            autoUnlockAndRelock = prefs[Keys.AUTO_UNLOCK_AND_RELOCK] ?: false,
            autoConfirmPin = prefs[Keys.AUTO_CONFIRM_PIN] ?: true,
            keepMusicFocusedAfterHangUp = prefs[Keys.KEEP_MUSIC_FOCUSED_AFTER_HANGUP] ?: false
        )
    }

    suspend fun setTriggerMode(mode: TriggerMode) {
        context.museBridgeDataStore.edit { it[Keys.TRIGGER_MODE] = mode.id }
    }

    suspend fun setRouteBluetoothSco(enabled: Boolean) {
        context.museBridgeDataStore.edit { it[Keys.FORCE_LEGACY_SCO] = enabled }
    }

    suspend fun setWakeScreenOnTrigger(enabled: Boolean) {
        context.museBridgeDataStore.edit { it[Keys.WAKE_SCREEN_ON_TRIGGER] = enabled }
    }

    suspend fun setVolumeSwipeToEndCall(enabled: Boolean) {
        context.museBridgeDataStore.edit { it[Keys.VOLUME_SWIPE_TO_END] = enabled }
    }

    suspend fun setAutoUnlockAndRelock(enabled: Boolean) {
        context.museBridgeDataStore.edit { it[Keys.AUTO_UNLOCK_AND_RELOCK] = enabled }
    }

    suspend fun setAutoConfirmPin(enabled: Boolean) {
        context.museBridgeDataStore.edit { it[Keys.AUTO_CONFIRM_PIN] = enabled }
    }

    suspend fun setKeepMusicFocusedAfterHangUp(enabled: Boolean) {
        context.museBridgeDataStore.edit { it[Keys.KEEP_MUSIC_FOCUSED_AFTER_HANGUP] = enabled }
    }
}
