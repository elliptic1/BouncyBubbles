package app.toddbsmith.bouncybubbles.analytics

import android.content.Context
import android.os.Bundle
import android.util.Log
import com.google.firebase.analytics.FirebaseAnalytics

/** Logs usage events with fixed event names and no user-provided values. */
object Analytics {

    private fun log(context: Context, event: String, params: Bundle.() -> Unit = {}) {
        try {
            FirebaseAnalytics.getInstance(context.applicationContext)
                .logEvent(event, Bundle().apply(params))
        } catch (e: IllegalStateException) {
            // Firebase may be uninitialized in local test environments.
            Log.w("BouncyBubbles", "Analytics unavailable", e)
        }
    }

    fun screenView(context: Context, screenName: String, screenClass: String) =
        log(context, FirebaseAnalytics.Event.SCREEN_VIEW) {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
            putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenClass)
        }

    /** User turned on "Display over other apps" (logged on the false → true transition). */
    fun overlayPermissionGranted(context: Context) = log(context, "overlay_permission_granted")

    fun bubblesSpawned(context: Context, count: Int) =
        log(context, "bubble_spawned") { putLong("count", count.toLong()) }

    private fun modeOf(vsAi: Boolean) = if (vsAi) "vs_ai" else "two_player"

    fun airHockeyStart(context: Context, vsAi: Boolean, floating: Boolean) =
        log(context, "air_hockey_start") {
            putString("mode", modeOf(vsAi))
            putLong("floating", if (floating) 1L else 0L)
        }

    /**
     * @param score goals by player 1 (the human in vs-AI mode, bottom player otherwise)
     * @param opponentScore goals by player 2 / the computer
     * @param result "win" / "loss" (first to 7) or "quit" (left mid-game)
     */
    fun airHockeyEnd(context: Context, vsAi: Boolean, score: Int, opponentScore: Int, result: String) =
        log(context, "air_hockey_end") {
            putString("mode", modeOf(vsAi))
            putLong("score", score.toLong())
            putLong("opponent_score", opponentScore.toLong())
            putString("result", result)
        }
}
