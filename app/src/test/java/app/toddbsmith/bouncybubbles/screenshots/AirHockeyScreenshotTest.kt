package app.toddbsmith.bouncybubbles.screenshots

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import app.toddbsmith.bouncybubbles.game.AirHockeyActivity
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.time.Duration

/** Store screenshot of the real full-screen air hockey game (see StoreScreenshotsTest). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h640dp-xxhdpi") // 1080x1920 px
class AirHockeyScreenshotTest {

    @Test
    fun phone4_airHockey() {
        assumeTrue(System.getenv("STORE_SCREENSHOTS") == "1")
        val ctrl = Robolectric.buildActivity(AirHockeyActivity::class.java).setup()
        val act = ctrl.get()
        val m = AirHockeyActivity::class.java.getDeclaredMethod("startGame", Boolean::class.javaPrimitiveType)
        m.isAccessible = true
        m.invoke(act, true)
        // Under Robolectric a self-reposting Choreographer callback re-runs at the same
        // virtual time forever, so stop the loop, let layout happen, then step frames by hand.
        val gv = AirHockeyActivity::class.java.getDeclaredField("gameView").apply { isAccessible = true }
            .get(act) as app.toddbsmith.bouncybubbles.game.AirHockeyView
        gv.stop()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        val runningField = gv.javaClass.getDeclaredField("running").apply { isAccessible = true }
        runningField.setBoolean(gv, true)
        var t = 1_000_000_000L
        repeat(25) { gv.doFrame(t); t += 16_666_667L }
        gv.stop()
        val bmp = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
        act.window.decorView.draw(Canvas(bmp))
        val out = File("build/store-screenshots").apply { mkdirs() }
        FileOutputStream(File(out, "phone-4-air-hockey-1080x1920.png")).use {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
