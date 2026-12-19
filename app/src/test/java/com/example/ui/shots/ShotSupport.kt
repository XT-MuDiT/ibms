package com.example.ui.shots

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import com.example.ui.theme.IbmsTheme
import com.example.ui.theme.auroraMeshBackground
import java.io.File
import java.io.FileOutputStream
import org.robolectric.shadows.ShadowLooper

typealias ShotRule = AndroidComposeTestRule<*, ComponentActivity>

private fun stack(t: Throwable): String =
    java.io.StringWriter().also { t.printStackTrace(java.io.PrintWriter(it)) }.toString().take(4000)

/**
 * Renders [content] inside the app theme and background and writes build/nova-shots/<name>.png.
 * A <name>.log is always written. Never throws, so one broken screen cannot hide the others.
 * Animations are advanced by hand (clock paused) so the picture shows the settled state.
 */
fun ShotRule.shoot(
    name: String,
    dark: Boolean,
    settleMillis: Int = 4000,
    actions: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val dir = File("build/nova-shots").apply { mkdirs() }
    val log = StringBuilder()
    try {
        mainClock.autoAdvance = false
        setContent {
            IbmsTheme(darkTheme = dark) {
                Box(Modifier.fillMaxSize().auroraMeshBackground(dark)) { content() }
            }
        }
        repeat(settleMillis / 250) {
            mainClock.advanceTimeBy(250)
            ShadowLooper.idleMainLooper()
        }
        if (actions != null) {
            actions()
            repeat(2000 / 250) {
                mainClock.advanceTimeBy(250)
                ShadowLooper.idleMainLooper()
            }
        }
        val v = activity.window.decorView
        require(v.width > 0 && v.height > 0) { "decor view is ${v.width}x${v.height}" }
        val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(bmp))
        FileOutputStream(File(dir, "$name.png")).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        log.appendLine("OK ${bmp.width}x${bmp.height}")
    } catch (t: Throwable) {
        log.appendLine("FAILED\n${stack(t)}")
    }
    File(dir, "$name.log").writeText(log.toString())
}
