package app.toddbsmith.bouncybubbles.screenshots

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.os.Looper
import android.view.View
import android.view.WindowManager
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import app.toddbsmith.bouncybubbles.MainActivity
import app.toddbsmith.bouncybubbles.game.AirHockeyActivity
import app.toddbsmith.bouncybubbles.overlay.BubbleOverlayService
import app.toddbsmith.bouncybubbles.overlay.BubbleView
import app.toddbsmith.bouncybubbles.overlay.FabView
import app.toddbsmith.bouncybubbles.physics.Bubble
import app.toddbsmith.bouncybubbles.physics.BubblePalette
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowSettings
import java.io.File
import java.io.FileOutputStream
import java.time.Duration

/**
 * Renders Play Store phone screenshots (exactly 1080x1920) from the app's real
 * UI code on Robolectric's native graphics runtime. Skipped unless
 * STORE_SCREENSHOTS=1 so normal test runs aren't slowed down.
 *
 *   STORE_SCREENSHOTS=1 ./gradlew :app:testDebugUnitTest --tests '*StoreScreenshotsTest*'
 *
 * Output: app/build/store-screenshots/
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h640dp-xxhdpi") // 1080x1920 px
class StoreScreenshotsTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val w = 1080
    private val h = 1920
    private val outDir = File("build/store-screenshots").apply { mkdirs() }

    @Before
    fun gate() {
        assumeTrue(System.getenv("STORE_SCREENSHOTS") == "1")
    }

    @Test
    fun phone1_bubblesOverLauncher() {
        ShadowSettings.setCanDrawOverlays(true)
        setRunning(true)
        settle()
        // Show the Stop button, the "how to stop" hint and Air Hockey.
        compose.onNodeWithText("Play Air Hockey", substring = true).performScrollTo()
        settle()
        val bmp = renderWindows()
        val c = Canvas(bmp)
        val pal = BubblePalette.pairs
        val spots = listOf(
            Triple(170f, 330f, 110f), Triple(430f, 250f, 85f), Triple(640f, 420f, 125f),
            Triple(300f, 560f, 90f), Triple(860f, 300f, 95f), Triple(520f, 700f, 70f),
        )
        drawBubbles(c, compose.activity, spots.mapIndexed { i, (x, y, r) ->
            val pp = pal[(i * 5 + 1) % pal.size]; Bubble(x, y, 0f, 0f, r, pp.top, pp.bottom)
        })
        drawFab(c, compose.activity, open = false, cy = h * 0.32f)
        save(bmp, "phone-1-bubbles-1080x1920.png")
        setRunning(false)
    }

    @Test
    fun phone2_floatingMenuWithStop() {
        ShadowSettings.setCanDrawOverlays(true)
        settle()
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        // Plain wallpaper (no third-party icons): the bubbles float over whatever is behind.
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), Paint().apply {
            shader = LinearGradient(0f, 0f, 0f, h.toFloat(),
                intArrayOf(Color.parseColor("#2B3A67"), Color.parseColor("#12131F")), null, Shader.TileMode.CLAMP)
        })
        // Keep the menu column clear so the labels are readable.
        drawBubbles(c, compose.activity, pileBubbles(seed = 11).filter { !(it.x > 600f && it.y < 1400f) })
        drawFab(c, compose.activity, open = true, cy = h * 0.55f)
        save(bmp, "phone-2-floating-menu-1080x1920.png")
    }

    @Test
    fun phone3_permissionExplanation() {
        ShadowSettings.setCanDrawOverlays(false)
        settle()
        save(renderWindows(), "phone-5-permission-card-1080x1920.png")
        compose.onNodeWithText("Grant overlay permission").performClick()
        settle()
        save(renderWindows(), "phone-3-permission-explained-1080x1920.png")
    }

    // ---------------------------------------------------------------- helpers

    private fun settle() {
        // The launcher polls permission/running state with delay(400) on Compose's clock.
        compose.mainClock.advanceTimeBy(1200)
        compose.waitForIdle()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(900))
        compose.waitForIdle()
    }

    private fun setRunning(v: Boolean) {
        val f = BubbleOverlayService::class.java.getDeclaredField("running")
        f.isAccessible = true
        f.setBoolean(null, v)
    }

    private fun renderRoot(root: View): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        root.draw(Canvas(bmp))
        return bmp
    }

    /** Draws every attached window (activity + dialogs) in z-order, with dialog dimming. */
    @Suppress("UNCHECKED_CAST")
    private fun renderWindows(): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val wmgClass = Class.forName("android.view.WindowManagerGlobal")
        val wmg = wmgClass.getMethod("getInstance").invoke(null)
        val views = wmgClass.getDeclaredField("mViews").apply { isAccessible = true }.get(wmg) as List<View>
        val params = wmgClass.getDeclaredField("mParams").apply { isAccessible = true }
            .get(wmg) as List<WindowManager.LayoutParams>
        views.forEachIndexed { i, v ->
            if (!v.isShown && v.visibility != View.VISIBLE) return@forEachIndexed
            val p = params[i]
            if (i > 0 && (p.flags and WindowManager.LayoutParams.FLAG_DIM_BEHIND) != 0) {
                c.drawColor(Color.argb((p.dimAmount * 255).toInt(), 0, 0, 0))
            }
            val x = if (v.width >= w) 0f else (w - v.width) / 2f
            val y = if (v.height >= h) 0f else (h - v.height) / 2f
            c.save(); c.translate(x, y); v.draw(c); c.restore()
        }
        return bmp
    }

    private fun pileBubbles(seed: Int): List<Bubble> {
        val rnd = java.util.Random(seed.toLong())
        val pal = BubblePalette.pairs
        // (x, y, radius) in px: a few resting at the bottom, a few mid-flight.
        val spots = listOf(
            Triple(150f, 1760f, 120f), Triple(390f, 1790f, 95f), Triple(600f, 1745f, 130f),
            Triple(860f, 1775f, 110f), Triple(270f, 1580f, 100f), Triple(720f, 1560f, 85f),
            Triple(480f, 1150f, 105f), Triple(200f, 820f, 80f), Triple(820f, 640f, 95f),
        )
        return spots.mapIndexed { i, (x, y, r) ->
            val c = pal[(i * 5 + rnd.nextInt(pal.size)) % pal.size]
            Bubble(x, y, 0f, 0f, r, c.top, c.bottom)
        }
    }

    private val noopBubbleCallbacks = object : BubbleView.Callbacks {
        override fun onBubbleDragStart(bubble: Bubble, rawX: Float, rawY: Float) {}
        override fun onBubbleDragMove(bubble: Bubble, rawX: Float, rawY: Float) {}
        override fun onBubbleDragEnd(bubble: Bubble, vxPxPerSec: Float, vyPxPerSec: Float, canceled: Boolean) {}
    }

    private fun drawBubbles(c: Canvas, act: Activity, bubbles: List<Bubble>) {
        for (b in bubbles) {
            val v = BubbleView(act, b, noopBubbleCallbacks)
            val size = (2 * b.radius + 2 * BubbleView.SLACK_PX).toInt()
            v.measure(View.MeasureSpec.makeMeasureSpec(size, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(size, View.MeasureSpec.EXACTLY))
            v.layout(0, 0, size, size)
            c.save()
            c.translate(b.x - b.radius - BubbleView.SLACK_PX, b.y - b.radius - BubbleView.SLACK_PX)
            v.draw(c)
            c.restore()
        }
    }

    private fun drawFab(c: Canvas, act: Activity, open: Boolean, cy: Float) {
        val fab = FabView(act, object : FabView.Callbacks {
            override fun onFabDragStart(rawX: Float, rawY: Float) {}
            override fun onFabDragMove(rawX: Float, rawY: Float) {}
            override fun onFabDragEnd() {}
            override fun onMenuAction(action: FabView.MenuAction) {}
        })
        fab.measure(View.MeasureSpec.makeMeasureSpec(fab.viewWidthPx, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(fab.viewHeightPx, View.MeasureSpec.EXACTLY))
        fab.layout(0, 0, fab.viewWidthPx, fab.viewHeightPx)
        if (open) {
            fab.openMenu()
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(600))
        }
        val density = act.resources.displayMetrics.density
        val cx = w - 24f * density - (FabView.FAB_OBSTACLE_RADIUS_DP - 4f) * density
        c.save()
        c.translate(cx - fab.fabOffsetX, cy - fab.fabOffsetY)
        fab.draw(c)
        c.restore()
    }

    private fun save(bmp: Bitmap, name: String) {
        check(bmp.width == w && bmp.height == h)
        FileOutputStream(File(outDir, name)).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
