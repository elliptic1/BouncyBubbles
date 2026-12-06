package app.toddbsmith.bouncybubbles

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import app.toddbsmith.bouncybubbles.analytics.Analytics
import app.toddbsmith.bouncybubbles.game.AirHockeyActivity
import app.toddbsmith.bouncybubbles.overlay.BubbleOverlayService
import app.toddbsmith.bouncybubbles.ui.BouncyTheme
import app.toddbsmith.bouncybubbles.ui.LauncherScreen
import app.toddbsmith.bouncybubbles.ui.LauncherSettings
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private var lastOverlayGranted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lastOverlayGranted = savedInstanceState?.getBoolean("overlayGranted")
            ?: Settings.canDrawOverlays(this)

        val notifPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission(),
        ) { /* result ignored — the user can decline; the FGS still runs. */ }

        setContent {
            // Compose state. Re-checked each time the launcher screen recomposes
            // (re-enters foreground).
            var overlayGranted by remember { mutableStateOf(Settings.canDrawOverlays(this)) }
            var running by remember { mutableStateOf(BubbleOverlayService.running) }
            // Explain WHY we need "display over other apps" before sending the
            // user to the system settings screen (Play prominent-disclosure style).
            var showOverlayRationale by remember { mutableStateOf(false) }

            // Tick to refresh state — covers returning from system settings and
            // the service starting/stopping itself.
            LaunchedEffect(Unit) {
                while (true) {
                    overlayGranted = checkOverlayPermission()
                    running = BubbleOverlayService.running
                    delay(400)
                }
            }

            LauncherScreen(
                overlayGranted = overlayGranted,
                running = running,
                onRequestOverlay = { showOverlayRationale = true },
                onStart = { settings ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        if (ContextCompat.checkSelfPermission(
                                this,
                                Manifest.permission.POST_NOTIFICATIONS,
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                    // Re-check at tap time: the permission can be revoked from
                    // settings while the launcher is open.
                    if (Settings.canDrawOverlays(this)) startBubbleService(settings)
                    else showOverlayRationale = true
                },
                onStop = { stopBubbleService() },
                onPlayAirHockey = {
                    startActivity(Intent(this, AirHockeyActivity::class.java))
                },
            )

            if (showOverlayRationale) BouncyTheme {
                AlertDialog(
                    onDismissRequest = { showOverlayRationale = false },
                    title = { Text("Allow display over other apps?") },
                    text = {
                        Text(
                            "BouncyBubbles draws small bubbles (and an optional air hockey table) " +
                                "on top of whatever app you are using. Android only allows that if you " +
                                "turn on \"Display over other apps\" for BouncyBubbles.\n\n" +
                                "The bubbles never read, record or change what is on your screen, and " +
                                "taps that miss a bubble go to the app underneath.\n\n" +
                                "You can stop the bubbles at any time, and turn this permission off again " +
                                "in system settings. Without it, you can still play full-screen Air Hockey.",
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            showOverlayRationale = false
                            openOverlaySettings()
                        }) { Text("Open settings") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showOverlayRationale = false }) { Text("Not now") }
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        Analytics.screenView(this, "launcher", "MainActivity")
        checkOverlayPermission()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("overlayGranted", lastOverlayGranted)
    }

    private fun checkOverlayPermission(): Boolean {
        val granted = Settings.canDrawOverlays(this)
        if (granted && !lastOverlayGranted) Analytics.overlayPermissionGranted(this)
        lastOverlayGranted = granted
        return granted
    }

    private fun openOverlaySettings() {
        // Some OEM builds lack the per-app overlay screen; fall back to the
        // global list, then to the app-details page, so the button never crashes.
        val candidates = listOf(
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")),
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION),
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")),
        )
        for (intent in candidates) {
            try {
                startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return
            } catch (_: android.content.ActivityNotFoundException) {
                // try the next one
            }
        }
        android.widget.Toast.makeText(
            this,
            "Open Settings > Apps > BouncyBubbles > Display over other apps",
            android.widget.Toast.LENGTH_LONG,
        ).show()
    }

    private fun startBubbleService(s: LauncherSettings) {
        val intent = Intent(this, BubbleOverlayService::class.java).apply {
            putExtra(BubbleOverlayService.EXTRA_INITIAL_COUNT, s.initialCount)
            putExtra(BubbleOverlayService.EXTRA_RADIUS_MIN_DP, s.radiusMinDp)
            putExtra(BubbleOverlayService.EXTRA_RADIUS_MAX_DP, s.radiusMaxDp)
            putExtra(BubbleOverlayService.EXTRA_GRAVITY_SCALE, s.gravityScale)
            putExtra(BubbleOverlayService.EXTRA_BOUNCINESS, s.bounciness)
        }
        ContextCompat.startForegroundService(this, intent)
    }

    private fun stopBubbleService() {
        val intent = Intent(this, BubbleOverlayService::class.java).apply {
            action = BubbleOverlayService.ACTION_STOP
        }
        startService(intent)
    }
}
