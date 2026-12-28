package com.countai.app

import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asImageBitmap
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.countai.app.count.CountSession
import com.countai.app.data.Demo
import com.countai.app.data.Templates
import com.countai.app.i18n.Am
import com.countai.app.i18n.En
import com.countai.app.i18n.LocalStrings
import com.countai.app.i18n.S
import com.countai.app.ui.screens.CameraScreen
import com.countai.app.ui.screens.CreditsScreen
import com.countai.app.ui.screens.HistoryScreen
import com.countai.app.ui.screens.ManualScreen
import com.countai.app.ui.screens.ResultScreen
import com.countai.app.ui.screens.TemplatesScreen
import com.countai.app.ui.screens.WelcomeScreen
import com.countai.app.ui.theme.CountAITheme
import org.junit.Rule
import org.junit.Test
import java.io.File

/**
 * Renders every screen in English and Amharic. Screens that show a count use a real photo,
 * counted by the real model through the app's own code; nothing is drawn or made up.
 */
class ScreensTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    private val strings = listOf("en" to En, "am" to Am)

    /** Picks category and template by their English names, as a user would tap them. */
    private fun choose(category: Int, template: String) {
        Templates.category.intValue = category
        Templates.template.intValue = Templates.byCategory[category].indexOfFirst { it.en == template }.also { require(it >= 0) }
    }

    /** Loads a real test photo and counts it with the shipped model, exactly as the app does. */
    private fun countPhoto(name: String) {
        val bmp = javaClass.getResourceAsStream("/photos/$name")!!.use { BitmapFactory.decodeStream(it) }
        val px = IntArray(bmp.width * bmp.height).also { bmp.getPixels(it, 0, bmp.width, 0, 0, bmp.width, bmp.height) }
        val result = CountSession.count(px, bmp.width, bmp.height) { File("src/main/assets/$it").readBytes() }
        CountSession.showForTest(bmp.asImageBitmap(), result)
        println("$name with ${Templates.selected.en}: ${CountSession.status}, ${CountSession.dets.size} found (${CountSession.counted?.en})")
    }

    private fun shot(name: String, dark: Boolean, body: @Composable () -> Unit) = strings.forEach { (code, s: S) ->
        paparazzi.snapshot("${code}_$name") {
            CompositionLocalProvider(LocalStrings provides s) { CountAITheme(dark) { body() } }
        }
    }

    @Test
    fun startScreens() {
        shot("welcome", true) { WelcomeScreen({}, {}) }
        choose(0, "Auto")
        shot("templates", false) { TemplatesScreen({}, {}) }
        CountSession.cancel()
        CountSession.photo = null
        shot("camera_empty", true) { CameraScreen({}, {}, {}, {}, {}, {}, {}, live = false) }
        shot("credits", false) { CreditsScreen {} }
    }

    @Test
    fun rebarCountedOnRealPhotos() {
        choose(0, "Rebar ends")
        listOf("rebar-low.png" to "low", "rebar-mid.png" to "mid", "rebar-high.png" to "high").forEach { (photo, tag) ->
            countPhoto(photo)
            check(CountSession.status == CountSession.Status.DONE)
            shot("result_rebar_$tag", true) { ResultScreen({}, {}, {}, {}, {}, {}) }
        }
        countPhoto("rebar-mid.png")
        // A fix as a user makes it: remove the first mark the model is unsure of.
        val unsure = CountSession.dets.indices.first { CountSession.unsure(it) }
        CountSession.removed.add(unsure)
        shot("fix_rebar_mid", true) { ResultScreen({}, {}, {}, {}, {}, {}) }
        // The camera with the job rail, the last photo standing in for the live camera.
        shot("camera", true) { CameraScreen({}, {}, {}, {}, {}, {}, {}, live = false) }
        CountSession.status = CountSession.Status.RUNNING
        CountSession.step = 2
        shot("counting_rebar_mid", true) { ResultScreen({}, {}, {}, {}, {}, {}) }
        countPhoto("rebar-low.png")
        shot("manual_rebar_low", true) { ManualScreen({}, {}) }
    }

    @Test
    fun autoInConstructionUsesTheRebarModel() {
        choose(0, "Auto")
        countPhoto("rebar-mid.png")
        check(CountSession.counted?.en == "Rebar ends")
        shot("result_auto_rebar", true) { ResultScreen({}, {}, {}, {}, {}, {}) }
    }

    @Test
    fun pipesHaveNoModelYet() {
        choose(0, "Pipes")
        countPhoto("rebar-low.png")
        check(CountSession.status == CountSession.Status.NO_MODEL)
        shot("result_pipes_no_model", true) { ResultScreen({}, {}, {}, {}, {}, {}) }
    }

    @Test
    fun historyAfterSavingRealCounts() {
        Demo.history.clear()
        shot("history_empty", false) { HistoryScreen({}, {}, {}) }
        choose(0, "Rebar ends")
        listOf("rebar-low.png" to (8 to 15), "rebar-mid.png" to (9 to 2)).forEach { (photo, t) ->
            countPhoto(photo)
            val thumb = com.countai.app.ui.Marked.render(CountSession.photo!!, 240, square = true).asImageBitmap()
            Demo.history.add(0, Demo.Saved("Rebar ends", "የፌሮ ጫፎች", CountSession.total, t.first, t.second, 0, thumb = thumb))
        }
        shot("history_saved", false) { HistoryScreen({}, {}, {}) }
    }

    @Test
    fun templateGridForEveryCategory() = Templates.byCategory.indices.forEach { cat ->
        Templates.category.intValue = cat
        Templates.template.intValue = 0
        strings.forEach { (code, s) ->
            paparazzi.snapshot("templates_${code}_cat$cat") {
                CompositionLocalProvider(LocalStrings provides s) { CountAITheme(false) { TemplatesScreen({}, {}) } }
            }
        }
    }
}
