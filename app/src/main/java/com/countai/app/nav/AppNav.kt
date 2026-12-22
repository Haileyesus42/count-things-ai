package com.countai.app.nav

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import com.countai.app.data.Demo
import com.countai.app.i18n.Am
import com.countai.app.i18n.En
import com.countai.app.i18n.Lang
import com.countai.app.i18n.LocalStrings
import com.countai.app.ui.Chip
import com.countai.app.ui.Tab
import com.countai.app.ui.screens.CameraScreen
import com.countai.app.ui.screens.CountingScreen
import com.countai.app.ui.screens.CreditsScreen
import com.countai.app.ui.screens.FixScreen
import com.countai.app.ui.screens.HistoryScreen
import com.countai.app.ui.screens.ManualScreen
import com.countai.app.ui.screens.PoorPhotoScreen
import com.countai.app.ui.screens.ResultScreen
import com.countai.app.ui.screens.WelcomeScreen
import com.countai.app.ui.theme.CountAITheme
import com.countai.app.ui.theme.CountTheme
import com.countai.app.ui.theme.Radius
import com.countai.app.ui.theme.Space
import com.countai.app.ui.txt

/** The nine product screens from the design canvas, plus the debug index. */
enum class Screen(val route: String, val title: String, val dark: Boolean) {
    WELCOME("welcome", "1 · Welcome and job profile", false),
    CAMERA("camera", "2 · Camera", true),
    COUNTING("counting", "3 · Counting", true),
    RESULT("result", "4 · Result", true),
    FIX("fix", "5 · Fix marks", true),
    BLURRY("blurry", "6 · Too blurry", true),
    MANUAL("manual", "7 · Manual counter", true),
    HISTORY("history", "8 · History", false),
    CREDITS("credits", "9 · Credits", false),
}

const val DEBUG_ROUTE = "debug"

@Composable
fun AppNav(lang: Lang, onLang: (Lang) -> Unit) {
    val nav = rememberNavController()
    CompositionLocalProvider(LocalStrings provides if (lang == Lang.AM) Am else En) {
        NavHost(navController = nav, startDestination = DEBUG_ROUTE) {
            composable(DEBUG_ROUTE) {
                CountAITheme(dark = false) { DebugIndex(nav, lang, onLang) }
            }
            Screen.entries.forEach { screen ->
                composable(
                    screen.route,
                    deepLinks = listOf(navDeepLink { uriPattern = "countai://screen/${screen.route}" }),
                ) {
                    CountAITheme(dark = screen.dark) { Route(screen, nav, onLang) }
                }
            }
        }
    }
}

private fun NavHostController.tab(t: Tab) {
    val route = when (t) {
        Tab.COUNT -> Screen.CAMERA.route
        Tab.HISTORY -> Screen.HISTORY.route
        Tab.CREDITS -> Screen.CREDITS.route
    }
    navigate(route) { launchSingleTop = true }
}

@Composable
private fun Route(screen: Screen, nav: NavHostController, onLang: (Lang) -> Unit) {
    val back: () -> Unit = { if (!nav.popBackStack()) nav.navigate(Screen.CAMERA.route) }
    when (screen) {
        Screen.WELCOME -> WelcomeScreen(onLang = onLang, onStart = { nav.navigate(Screen.CAMERA.route) })
        Screen.CAMERA -> CameraScreen(
            onShoot = { nav.navigate(Screen.COUNTING.route) },
            onBlurry = { nav.navigate(Screen.BLURRY.route) },
            onManual = { nav.navigate(Screen.MANUAL.route) },
            onHistory = { nav.tab(Tab.HISTORY) },
            onCredits = { nav.tab(Tab.CREDITS) },
        )
        Screen.COUNTING -> CountingScreen(
            onDone = { nav.navigate(Screen.RESULT.route) { popUpTo(Screen.COUNTING.route) { inclusive = true } } },
            onCancel = back,
        )
        Screen.RESULT -> ResultScreen(
            onBack = back,
            onFix = { nav.navigate(Screen.FIX.route) },
            onRecount = { nav.navigate(Screen.COUNTING.route) { popUpTo(Screen.RESULT.route) { inclusive = true } } },
            onSave = {
                Demo.history.add(0, Demo.Saved("Rebar ends", "የፌሮ ጫፎች", Demo.total, 9, 20, 0))
                if (Demo.credits.intValue > 0) Demo.credits.intValue -= 1
                nav.tab(Tab.HISTORY)
            },
        )
        Screen.FIX -> FixScreen(onDone = back)
        Screen.BLURRY -> PoorPhotoScreen(onClose = back, onRetake = back)
        Screen.MANUAL -> ManualScreen(onBack = back, onSave = { nav.tab(Tab.HISTORY) })
        Screen.HISTORY -> HistoryScreen(onTab = { nav.tab(it) }, onOpen = { nav.navigate(Screen.RESULT.route) })
        Screen.CREDITS -> CreditsScreen(onTab = { nav.tab(it) })
    }
}

@Composable
private fun DebugIndex(nav: NavHostController, lang: Lang, onLang: (Lang) -> Unit) {
    val c = CountTheme.c
    Column(
        Modifier.fillMaxSize().background(c.background).statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(Space.l),
    ) {
        Text("CountAI debug", style = txt(24, FontWeight.Bold))
        Text("${Screen.entries.size} of 9 screens registered · demo data, no camera or network", style = txt(13, color = c.textSecondary))
        Spacer(Modifier.height(Space.l))
        Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
            Chip("English", lang == Lang.EN) { onLang(Lang.EN) }
            Chip("አማርኛ", lang == Lang.AM) { onLang(Lang.AM) }
        }
        Spacer(Modifier.height(Space.l))
        Screen.entries.forEach { screen ->
            Row(
                Modifier.fillMaxWidth().padding(bottom = Space.s).heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(Radius.medium)).border(1.dp, c.divider, RoundedCornerShape(Radius.medium))
                    .background(c.surface).clickable(role = Role.Button) { nav.navigate(screen.route) }
                    .padding(horizontal = Space.l),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(screen.title, style = txt(16, FontWeight.SemiBold), modifier = Modifier.weight(1f))
                Text(screen.route, style = txt(13, color = c.textSecondary))
            }
        }
        Spacer(Modifier.height(Space.m))
        Text("Open from adb: adb shell am start -a android.intent.action.VIEW -d countai://screen/result", style = txt(12, color = c.textSecondary))
    }
}
