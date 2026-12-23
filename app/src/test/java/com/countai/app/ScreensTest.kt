package com.countai.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.countai.app.i18n.Am
import com.countai.app.i18n.En
import com.countai.app.i18n.LocalStrings
import com.countai.app.nav.Screen
import com.countai.app.ui.screens.CameraScreen
import com.countai.app.ui.screens.CountingScreen
import com.countai.app.ui.screens.CreditsScreen
import com.countai.app.ui.screens.FixScreen
import com.countai.app.ui.screens.HistoryScreen
import com.countai.app.ui.screens.ManualScreen
import com.countai.app.ui.screens.PoorPhotoScreen
import com.countai.app.ui.screens.ResultScreen
import com.countai.app.ui.screens.TemplatesScreen
import com.countai.app.ui.screens.WelcomeScreen
import com.countai.app.data.Templates
import com.countai.app.ui.theme.CountAITheme
import org.junit.Rule
import org.junit.Test

/** Renders every screen in English and Amharic: proves each exists and draws without crashing. */
class ScreensTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    private fun body(s: Screen): @Composable () -> Unit = {
        when (s) {
            Screen.WELCOME -> WelcomeScreen({}, {})
            Screen.TEMPLATES -> TemplatesScreen({}, {})
            Screen.CAMERA -> CameraScreen({}, {}, {}, {}, {}, {})
            Screen.COUNTING -> CountingScreen({}, {})
            Screen.RESULT -> ResultScreen({}, {}, {}, {})
            Screen.FIX -> FixScreen {}
            Screen.BLURRY -> PoorPhotoScreen({}, {})
            Screen.MANUAL -> ManualScreen({}, {})
            Screen.HISTORY -> HistoryScreen({}, {})
            Screen.CREDITS -> CreditsScreen {}
        }
    }

    @Test
    fun allScreensEnglish() = Screen.entries.forEach { s ->
        paparazzi.snapshot("en_${s.route}") {
            CompositionLocalProvider(LocalStrings provides En) { CountAITheme(s.dark) { body(s)() } }
        }
    }

    @Test
    fun allScreensAmharic() = Screen.entries.forEach { s ->
        paparazzi.snapshot("am_${s.route}") {
            CompositionLocalProvider(LocalStrings provides Am) { CountAITheme(s.dark) { body(s)() } }
        }
    }

    @Test
    fun templateGridForEveryCategory() = Templates.byCategory.indices.forEach { cat ->
        Templates.category.intValue = cat
        Templates.template.intValue = 0
        listOf("en" to En, "am" to Am).forEach { (code, strings) ->
            paparazzi.snapshot("templates_${code}_cat$cat") {
                CompositionLocalProvider(LocalStrings provides strings) { CountAITheme(false) { TemplatesScreen({}, {}) } }
            }
        }
    }
}
