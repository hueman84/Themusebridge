package com.example.bridge

import android.app.KeyguardManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import com.example.data.MuseBridgePreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Handles Mode D (Intent.ACTION_ASSIST / Intent.ACTION_VOICE_COMMAND) when the user long-presses
 * the glasses' Action button or temple touchpad, and also acts as a lock-screen wake trampoline
 * when waking the display to launch Meta Muse.
 */
class AssistTriggerActivity : ComponentActivity() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureLockScreenWake()

        val action = intent?.action
        if (action == ACTION_WAKE_AND_LAUNCH_MUSE && intent?.hasExtra(EXTRA_AUTO_UNLOCK_AND_RELOCK) == true) {
            val autoUnlock = intent.getBooleanExtra(EXTRA_AUTO_UNLOCK_AND_RELOCK, false)
            if (!autoUnlock) {
                requestUnlockIfNeeded()
            }
            MuseTriggerController.launchMuseApp(applicationContext)
            finish()
            return
        }

        scope.launch {
            val settings = MuseBridgePreferences(applicationContext).settingsFlow.first()

            if (action == ACTION_WAKE_AND_LAUNCH_MUSE) {
                if (!settings.autoUnlockAndRelock) {
                    requestUnlockIfNeeded()
                }
                MuseTriggerController.launchMuseApp(applicationContext)
            } else {
                if (!settings.autoUnlockAndRelock) {
                    requestUnlockIfNeeded()
                }
                MuseTriggerController.handleTrigger(
                    context = applicationContext,
                    source = TriggerSource.VOICE_ASSIST_INTENT,
                    settings = settings
                )
            }
            finish()
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    @Suppress("DEPRECATION")
    private fun configureLockScreenWake() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
    }

    private fun requestUnlockIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val keyguardManager = getSystemService(KeyguardManager::class.java)
            if (keyguardManager?.isKeyguardLocked == true) {
                runCatching {
                    keyguardManager.requestDismissKeyguard(this, null)
                }
            }
        }
    }

    companion object {
        const val ACTION_WAKE_AND_LAUNCH_MUSE = "com.example.bridge.action.WAKE_AND_LAUNCH_MUSE"
        const val EXTRA_AUTO_UNLOCK_AND_RELOCK = "com.example.bridge.extra.AUTO_UNLOCK_AND_RELOCK"
    }
}
