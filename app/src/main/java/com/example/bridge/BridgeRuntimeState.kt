package com.example.bridge

import android.os.SystemClock
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

enum class LogSeverity {
    INFO,
    TRIGGER,
    SUCCESS,
    WARNING
}

data class BridgeLogEntry(
    val id: Long,
    val timestamp: String,
    val title: String,
    val detail: String,
    val severity: LogSeverity
)

enum class ScoAudioState {
    IDLE,
    ROUTING,
    ACTIVE
}

enum class PendingAccessibilityAction {
    NONE,
    START_CALL,
    END_CALL
}

object BridgeRuntimeState {
    const val MUSE_PACKAGE_NAME = "com.facebook.aura"

    private val idCounter = AtomicLong(1L)
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)

    private val _isServiceRunning = MutableStateFlow(false)
    val isServiceRunning: StateFlow<Boolean> = _isServiceRunning.asStateFlow()

    private val _isAccessibilityConnected = MutableStateFlow(false)
    val isAccessibilityConnected: StateFlow<Boolean> = _isAccessibilityConnected.asStateFlow()

    private val _isCallSessionActive = MutableStateFlow(false)
    val isCallSessionActive: StateFlow<Boolean> = _isCallSessionActive.asStateFlow()

    private val _cooldownRemainingSec = MutableStateFlow(0)
    val cooldownRemainingSec: StateFlow<Int> = _cooldownRemainingSec.asStateFlow()

    private val _scoAudioState = MutableStateFlow(ScoAudioState.IDLE)
    val scoAudioState: StateFlow<ScoAudioState> = _scoAudioState.asStateFlow()

    private val _triggerCount = MutableStateFlow(0)
    val triggerCount: StateFlow<Int> = _triggerCount.asStateFlow()

    private val _eventLogs = MutableStateFlow<List<BridgeLogEntry>>(emptyList())
    val eventLogs: StateFlow<List<BridgeLogEntry>> = _eventLogs.asStateFlow()

    private val _userNotices = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val userNotices: SharedFlow<String> = _userNotices.asSharedFlow()

    @Volatile
    private var pendingAction: PendingAccessibilityAction = PendingAccessibilityAction.NONE

    @Volatile
    private var pendingActionExpiresAtMs: Long = 0L

    @Volatile
    private var relockAfterCallExpiresAtMs: Long = 0L

    @Volatile
    var callSessionStartedAtMs: Long = 0L
        private set

    fun setServiceRunning(running: Boolean) {
        _isServiceRunning.value = running
    }

    fun setAccessibilityConnected(connected: Boolean) {
        _isAccessibilityConnected.value = connected
    }

    fun setCallSessionActive(active: Boolean) {
        val wasActive = _isCallSessionActive.value
        _isCallSessionActive.value = active
        if (active && !wasActive) {
            callSessionStartedAtMs = SystemClock.elapsedRealtime()
        } else if (!active) {
            callSessionStartedAtMs = 0L
        }
    }

    fun setCooldownRemainingSec(seconds: Int) {
        _cooldownRemainingSec.value = seconds.coerceAtLeast(0)
    }

    fun setScoAudioState(state: ScoAudioState) {
        _scoAudioState.value = state
    }

    fun incrementTriggerCount() {
        _triggerCount.update { it + 1 }
    }

    fun markStartedFromLockedScreen(startedLocked: Boolean, windowMs: Long = 30_000L) {
        relockAfterCallExpiresAtMs = if (startedLocked) {
            SystemClock.elapsedRealtime() + windowMs
        } else {
            0L
        }
    }

    fun consumeRelockAfterCall(): Boolean {
        val expiresAt = relockAfterCallExpiresAtMs
        relockAfterCallExpiresAtMs = 0L
        return expiresAt > 0L && SystemClock.elapsedRealtime() <= expiresAt
    }

    fun armAccessibilityAction(action: PendingAccessibilityAction, windowMs: Long = 12_000L) {
        pendingAction = action
        pendingActionExpiresAtMs = if (action == PendingAccessibilityAction.NONE) {
            0L
        } else {
            SystemClock.elapsedRealtime() + windowMs
        }
    }

    fun getActivePendingAction(): PendingAccessibilityAction {
        val current = pendingAction
        if (current == PendingAccessibilityAction.NONE) return PendingAccessibilityAction.NONE
        if (SystemClock.elapsedRealtime() > pendingActionExpiresAtMs) {
            pendingAction = PendingAccessibilityAction.NONE
            return PendingAccessibilityAction.NONE
        }
        return current
    }

    fun clearPendingAction() {
        pendingAction = PendingAccessibilityAction.NONE
        pendingActionExpiresAtMs = 0L
    }

    fun emitNotice(message: String) {
        _userNotices.tryEmit(message)
    }

    fun addLog(
        title: String,
        detail: String,
        severity: LogSeverity = LogSeverity.INFO
    ) {
        val formattedTime = synchronized(timeFormat) {
            timeFormat.format(Date())
        }
        val entry = BridgeLogEntry(
            id = idCounter.getAndIncrement(),
            timestamp = formattedTime,
            title = title,
            detail = detail,
            severity = severity
        )
        _eventLogs.update { current ->
            (listOf(entry) + current).take(40)
        }
    }

    fun clearLogs() {
        _eventLogs.value = emptyList()
    }
}
