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
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.compose.runtime.remember
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import com.countai.app.count.CountSession
import java.io.File
import java.time.LocalTime
import com.countai.app.data.Templates
import com.countai.app.ui.screens.TemplatesScreen
import com.countai.app.data.Demo
import com.countai.app.i18n.Am
import com.countai.app.i18n.En
import com.countai.app.i18n.Lang
import com.countai.app.i18n.LocalStrings
import com.countai.app.ui.Chip
import com.countai.app.ui.Marked
import com.countai.app.data.Prefs
import com.countai.app.ui.screens.CameraScreen
import com.countai.app.ui.screens.CreditsScreen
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

/** The product screens, plus the debug index. */
enum class Screen(val route: String, val title: String, val dark: Boolean) {
    WELCOME("welcome", "1 · Welcome (first launch)", true),
    CAMERA("camera", "2 · Camera home", true),
    TEMPLATES("templates", "3 · Pick what to count", false),
    COUNTING("counting", "4 · Counting", true),
    RESULT("result", "5 · Result and fix", true),
    FIX("fix", "6 · Fix marks (same as result)", true),
    BLURRY("blurry", "7 · Too blurry", true),
    MANUAL("manual", "8 · Manual counter", true),
    HISTORY("history", "9 · History", false),
    CREDITS("credits", "10 · Credits", false),
}

const val DEBUG_ROUTE = "debug"

@Composable
fun AppNav(lang: Lang, onLang: (Lang) -> Unit) {
    val nav = rememberNavController()
    val start = remember { if (Prefs.onboarded) Screen.CAMERA.route else Screen.WELCOME.route }
    CompositionLocalProvider(LocalStrings provides if (lang == Lang.AM) Am else En) {
        NavHost(navController = nav, startDestination = start) {
            composable(DEBUG_ROUTE, deepLinks = listOf(navDeepLink { uriPattern = "countai://screen/$DEBUG_ROUTE" })) {
                CountAITheme(dark = false) { DebugIndex(nav, lang, onLang) }
            }
            Screen.entries.forEach { screen ->
                // Templates takes an optional category: countai://screen/templates?cat=2
                val pattern = if (screen == Screen.TEMPLATES) "${screen.route}?cat={cat}" else screen.route
                composable(
                    pattern,
                    arguments = if (screen == Screen.TEMPLATES) {
                        listOf(navArgument("cat") { type = NavType.IntType; defaultValue = -1 })
                    } else {
                        emptyList()
                    },
                    deepLinks = listOf(navDeepLink { uriPattern = "countai://screen/$pattern" }),
                ) { entry ->
                    val cat = entry.arguments?.getInt("cat") ?: -1
                    remember(cat) {
                        if (cat in Templates.byCategory.indices && cat != Templates.category.intValue) Prefs.choose(cat, 0)
                        cat
                    }
                    CountAITheme(dark = screen.dark) { Route(screen, nav) { onLang(it) } }
                }
            }
        }
    }
}

private fun NavHostController.home() = navigate(Screen.CAMERA.route) {
    popUpTo(Screen.CAMERA.route) { inclusive = false }
    launchSingleTop = true
}

/** Saves the current count to History, with a small copy of the photo and its marks. */
private fun saveToHistory(count: Int, en: String, am: String, marked: Boolean) {
    val now = LocalTime.now()
    val thumb = CountSession.photo?.let { img ->
        if (marked) Marked.render(img, 240, square = true).asImageBitmap() else {
            val b = img.asAndroidBitmap()
            val side = minOf(b.width, b.height)
            android.graphics.Bitmap.createScaledBitmap(
                android.graphics.Bitmap.createBitmap(b, (b.width - side) / 2, (b.height - side) / 2, side, side), 240, 240, true,
            ).asImageBitmap()
        }
    }
    Demo.history.add(0, Demo.Saved(en, am, count, now.hour, now.minute, 0, thumb = thumb))
    Demo.lastSaved.value = count
}

@Composable
private fun Route(screen: Screen, nav: NavHostController, onLang: (Lang) -> Unit) {
    val back: () -> Unit = { if (!nav.popBackStack()) nav.navigate(Screen.CAMERA.route) }
    val context = LocalContext.current
    val s = com.countai.app.i18n.Str.s
    val shot = remember { mutableStateOf<android.net.Uri?>(null) }
    val count: (android.net.Uri) -> Unit = { uri ->
        CountSession.start(context, uri)
        nav.navigate(Screen.RESULT.route) { launchSingleTop = true }
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val uri = shot.value
        if (ok && uri != null) count(uri)
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> if (uri != null) count(uri) }
    val systemCamera: () -> Unit = {
        val dir = File(context.cacheDir, "photos").apply { mkdirs() }
        val file = File(dir, "shot-${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.photos", file)
        shot.value = uri
        camera.launch(uri)
    }
    val pickPhoto: () -> Unit = { gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
    when (screen) {
        Screen.WELCOME -> WelcomeScreen(onLang = onLang, onCategory = { i ->
            Prefs.choose(i, 0)
            Prefs.setOnboarded()
            nav.navigate(Screen.CAMERA.route) { popUpTo(Screen.WELCOME.route) { inclusive = true } }
        })
        Screen.TEMPLATES -> TemplatesScreen(onBack = back, onPick = { nav.home() })
        Screen.CAMERA -> CameraScreen(
            onPhoto = count,
            onSystemCamera = systemCamera,
            onGallery = pickPhoto,
            onManual = { nav.navigate(Screen.MANUAL.route) },
            onHistory = { nav.navigate(Screen.HISTORY.route) { launchSingleTop = true } },
            onCredits = { nav.navigate(Screen.CREDITS.route) { launchSingleTop = true } },
            onTemplates = { nav.navigate(Screen.TEMPLATES.route) },
        )
        Screen.COUNTING, Screen.RESULT, Screen.FIX -> {
            val t = CountSession.counted ?: Templates.selected
            ResultScreen(
                onBack = back,
                onPickOther = { nav.navigate(Screen.TEMPLATES.route) },
                onManual = { nav.navigate(Screen.MANUAL.route) },
                onRetake = { nav.home() },
                onSave = {
                    saveToHistory(CountSession.total, t.en, t.am, marked = true)
                    if (Demo.credits.intValue > 0) Demo.credits.intValue -= 1
                    nav.home()
                },
                onShare = { Marked.shareCount(context, s.shareText(CountSession.total, if (s.lang == Lang.AM) t.am else t.en.lowercase())) },
            )
        }
        Screen.BLURRY -> PoorPhotoScreen(onClose = back, onRetake = { nav.home() })
        Screen.MANUAL -> ManualScreen(onBack = back, onSave = { n ->
            saveToHistory(n, "Manual count", "በእጅ ቆጠራ", marked = false)
            nav.home()
        })
        Screen.HISTORY -> HistoryScreen(onBack = back, onOpen = { }, onShareDay = { Marked.shareText(context, it) })
        Screen.CREDITS -> CreditsScreen(onBack = back)
    }
}

@Composable
private fun DebugIndex(nav: NavHostController, lang: Lang, onLang: (Lang) -> Unit) {
    val c = CountTheme.c
    Column(
        Modifier.fillMaxSize().background(c.background).statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(Space.l),
    ) {
        Text("Qotari AI debug", style = txt(24, FontWeight.Bold))
        Text("${Screen.entries.size} screens registered · counting runs on this phone", style = txt(13, color = c.textSecondary))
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
