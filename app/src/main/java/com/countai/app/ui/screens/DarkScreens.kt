package com.countai.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.countai.app.count.CountSession
import com.countai.app.count.CountSession.Status
import com.countai.app.data.Demo
import com.countai.app.data.Prefs
import com.countai.app.data.Templates
import com.countai.app.i18n.Lang
import com.countai.app.i18n.Str
import com.countai.app.ui.FrameCorners
import com.countai.app.ui.GlassButton
import com.countai.app.ui.GlassChip
import com.countai.app.ui.GlassIcon
import com.countai.app.ui.PhotoView
import com.countai.app.ui.PrimaryButton
import com.countai.app.ui.SecondaryButton
import com.countai.app.ui.TemplateIcon
import com.countai.app.ui.Thumb
import com.countai.app.ui.num
import com.countai.app.ui.scrim
import com.countai.app.ui.theme.CountTheme
import com.countai.app.ui.theme.Night
import com.countai.app.ui.theme.Space
import com.countai.app.ui.txt
import kotlinx.coroutines.delay
import java.io.File
import kotlin.math.hypot

@Composable
private fun DarkFrame(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(Night)) { content() }
}

/** "Qotari" in white, "AI" in amber. */
@Composable
private fun Wordmark() {
    Row {
        Text("Qotari ", style = txt(22, FontWeight.ExtraBold, Color.White))
        Text("AI", style = txt(22, FontWeight.ExtraBold, CountTheme.c.primary))
    }
}

/** A small "picture" pictogram for the gallery button. */
@Composable
private fun GalleryIcon(tint: Color) {
    Canvas(Modifier.size(24.dp)) {
        val w = size.width
        val st = 2.dp.toPx()
        drawRoundRect(tint, cornerRadius = CornerRadius(4.dp.toPx()), style = Stroke(st), topLeft = Offset(st / 2, st / 2), size = Size(w - st, w - st))
        val path = Path().apply {
            moveTo(w * 0.18f, w * 0.78f); lineTo(w * 0.42f, w * 0.48f); lineTo(w * 0.58f, w * 0.66f)
            lineTo(w * 0.68f, w * 0.54f); lineTo(w * 0.84f, w * 0.78f); close()
        }
        drawPath(path, tint)
        drawCircle(tint, w * 0.08f, Offset(w * 0.68f, w * 0.3f))
    }
}

/** Tally marks: count by hand. */
@Composable
private fun TallyIcon(tint: Color) {
    Canvas(Modifier.size(26.dp)) {
        val w = size.width
        val st = 2.2.dp.toPx()
        for (k in 0..3) {
            val x = w * (0.2f + k * 0.18f)
            drawLine(tint, Offset(x, w * 0.18f), Offset(x, w * 0.82f), st, StrokeCap.Round)
        }
        drawLine(tint, Offset(w * 0.08f, w * 0.72f), Offset(w * 0.92f, w * 0.3f), st, StrokeCap.Round)
    }
}

/** Asks for the camera permission whenever [now] turns true. */
@Composable
private fun AskCamera(now: Boolean, onResult: (Boolean) -> Unit) {
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission(), onResult)
    LaunchedEffect(now) { if (now) ask.launch(Manifest.permission.CAMERA) }
}

/** The phone's camera, live, filling the screen. Tap to focus and pinch to zoom come with [PreviewView]. */
@Composable
private fun LivePreview(controller: LifecycleCameraController, modifier: Modifier) {
    val owner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    DisposableEffect(owner) {
        controller.bindToLifecycle(owner)
        onDispose { controller.unbind() }
    }
    AndroidView(
        factory = { ctx -> PreviewView(ctx).apply { this.controller = controller; scaleType = PreviewView.ScaleType.FILL_CENTER } },
        modifier = modifier,
    )
}

/**
 * Home. Opens straight on the live camera with the job rail underneath, so a count is one tap away.
 * If the camera is refused, the shutter opens the phone's own camera app instead ([onSystemCamera]).
 * [live] is false in screenshot tests, where the last photo stands in for the camera.
 */
@Composable
fun CameraScreen(
    onPhoto: (Uri) -> Unit,
    onSystemCamera: () -> Unit,
    onGallery: () -> Unit,
    onManual: () -> Unit,
    onHistory: () -> Unit,
    onCredits: () -> Unit,
    onTemplates: () -> Unit,
    live: Boolean = true,
) {
    val c = CountTheme.c
    val s = Str.s
    val context = LocalContext.current
    val useCamera = live && !LocalInspectionMode.current
    var granted by remember {
        mutableStateOf(useCamera && ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var askNow by remember { mutableStateOf(useCamera && !granted) }
    if (useCamera) AskCamera(askNow) { granted = it; askNow = false }
    val controller = remember {
        if (useCamera) LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
            imageCaptureMode = ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
        } else null
    }
    var flash by remember { mutableStateOf(false) }
    val shoot: () -> Unit = {
        if (granted && controller != null && !flash) {
            flash = true
            val dir = File(context.cacheDir, "photos").apply { mkdirs() }
            val file = File(dir, "shot-${System.currentTimeMillis()}.jpg")
            controller.takePicture(
                ImageCapture.OutputFileOptions.Builder(file).build(),
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(output: ImageCapture.OutputFileResults) { flash = false; onPhoto(Uri.fromFile(file)) }
                    override fun onError(e: ImageCaptureException) { flash = false; onSystemCamera() }
                },
            )
        } else if (!granted) {
            onSystemCamera()
        }
    }
    val saved = Demo.lastSaved.value
    LaunchedEffect(saved) { if (saved != null) { delay(2500); Demo.lastSaved.value = null } }
    val cat = Templates.category.intValue.coerceIn(0, Templates.byCategory.lastIndex)

    DarkFrame {
        if (granted && controller != null) {
            LivePreview(controller, Modifier.fillMaxSize())
        } else if (CountSession.photo != null) {
            PhotoView(Modifier.fillMaxSize(), showMarks = false, description = s.noPhotoYet)
        }
        Box(Modifier.fillMaxSize().scrim())
        if (flash) Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.35f)))

        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = Space.l, vertical = Space.m), verticalAlignment = Alignment.CenterVertically) {
                Wordmark()
                Spacer(Modifier.weight(1f))
                GlassChip(
                    Demo.credits.intValue.toString(), onClick = onCredits,
                    modifier = Modifier.semantics { contentDescription = s.countsLeft(Demo.credits.intValue) },
                    lead = { Box(Modifier.padding(start = 6.dp).size(10.dp).clip(CircleShape).background(c.primary)) },
                )
                Spacer(Modifier.width(Space.s))
                GlassIcon(Icons.Filled.List, s.history, onHistory)
            }
            Box(Modifier.fillMaxWidth().height(44.dp), contentAlignment = Alignment.Center) {
                if (saved != null) GlassChip(s.savedN(saved), accent = true)
            }
            Spacer(Modifier.weight(0.4f))
            Box(Modifier.fillMaxWidth().padding(horizontal = 36.dp).aspectRatio(0.95f), contentAlignment = Alignment.Center) {
                FrameCorners(Modifier.fillMaxSize())
                if (useCamera && !granted) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(Space.xl)) {
                        Text(s.allowCamera, style = txt(17, FontWeight.SemiBold, Color.White), textAlign = TextAlign.Center)
                        Spacer(Modifier.height(Space.l))
                        GlassChip(s.allow, selected = true, onClick = { askNow = true })
                    }
                }
            }
            Spacer(Modifier.weight(0.6f))
            Text(
                s.frameHint, style = txt(15, FontWeight.SemiBold, Color(0xFFD5D7DB)), textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = Space.l),
            )
            Spacer(Modifier.height(Space.m))
            // Job rail: switch job, then pick what to count. The choice is remembered.
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = Space.l),
                horizontalArrangement = Arrangement.spacedBy(Space.s),
            ) {
                GlassChip(s.jobs[cat].first, onClick = onTemplates, modifier = Modifier.semantics { contentDescription = "${s.switchJob}: ${s.jobs[cat].first}" },
                    lead = { Icon(Icons.Filled.ArrowDropDown, null, tint = Color.White, modifier = Modifier.padding(start = 2.dp).size(22.dp)) })
                Templates.byCategory[cat].forEachIndexed { i, t ->
                    val thumb = Demo.history.firstOrNull { it.label == t.en }?.thumb
                    GlassChip(t.name(s.lang), selected = i == Templates.template.intValue, onClick = { Prefs.choose(cat, i) }, lead = {
                        if (thumb != null) {
                            Thumb(thumb, 28.dp, 7.dp)
                        } else {
                            Box(Modifier.size(28.dp).clip(RoundedCornerShape(7.dp)).background(Night), contentAlignment = Alignment.Center) {
                                TemplateIcon(t.shape, Color.White, c.primary, Modifier.size(20.dp))
                            }
                        }
                    })
                }
            }
            Spacer(Modifier.height(Space.xl))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 40.dp, vertical = Space.m),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                GlassButton(s.fromGallery, 56.dp, onGallery) { GalleryIcon(Color.White) }
                Box(
                    Modifier.size(84.dp).clip(CircleShape).border(5.dp, Color.White, CircleShape).padding(9.dp).clip(CircleShape)
                        .background(c.primary).clickable(role = Role.Button, onClick = shoot)
                        .semantics { contentDescription = s.takePhoto },
                )
                GlassButton(s.countByHand, 56.dp, onManual) { TallyIcon(Color.White) }
            }
            Spacer(Modifier.height(Space.m))
        }
    }
}

/** Name of what was counted, lower case inline in English. */
@Composable
private fun countedLabel(): String {
    val s = Str.s
    val t = CountSession.counted ?: Templates.selected
    if (t == Templates.auto) return s.items
    return if (s.lang == Lang.EN) t.en.lowercase() else t.am
}

/**
 * Counting, the result and fixing, on one screen. While the model runs a line scans the photo; when it is done the
 * marks appear from top to bottom as the number climbs. Then tap a mark to remove it, or an empty spot to add one.
 */
@Composable
fun ResultScreen(
    onBack: () -> Unit,
    onPickOther: () -> Unit,
    onManual: () -> Unit,
    onRetake: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit,
) {
    val c = CountTheme.c
    val s = Str.s
    val status = CountSession.status
    val label = countedLabel()
    val photo = CountSession.photo
    val running = status == Status.RUNNING || status == Status.IDLE
    val reveal = remember(photo) { Animatable(if (status == Status.DONE) 1f else 0f) }
    LaunchedEffect(status, photo) {
        if (status == Status.DONE && reveal.value < 1f) reveal.animateTo(1f, tween(1300, easing = LinearEasing))
    }
    val sweep = rememberInfiniteTransition(label = "scan")
    val scanAt by sweep.animateFloat(0.04f, 0.96f, infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Reverse), label = "scanAt")
    val done = status == Status.DONE
    val settled = done && reveal.value >= 1f
    // Undo stack: index >= 0 = toggled a model mark, -1 = added a mark.
    val undo = remember(photo) { mutableStateListOf<Int>() }
    val shown = if (settled || photo == null) CountSession.total else {
        val limit = photo.height * reveal.value
        CountSession.dets.count { it.y <= limit }
    }

    DarkFrame {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxWidth().weight(1f)) {
                PhotoView(
                    Modifier.fillMaxSize(), showMarks = done, dim = running,
                    reveal = reveal.value, scan = if (running && photo != null) scanAt else null,
                    description = if (done) "${CountSession.total} $label. ${s.tapToFix}" else s.counting,
                    onTap = if (!settled) null else { p, perPx ->
                        val dets = CountSession.dets
                        val hit = dets.indices.minByOrNull { hypot(dets[it].x - p.x, dets[it].y - p.y) }
                        val near = hit != null && hypot(dets[hit].x - p.x, dets[hit].y - p.y) < maxOf(minOf(dets[hit].w, dets[hit].h) / 2f, 16f * perPx)
                        val addedHit = CountSession.added.indexOfFirst { hypot(it.x - p.x, it.y - p.y) < 16f * perPx }
                        when {
                            addedHit >= 0 -> CountSession.added.removeAt(addedHit)
                            near && hit != null -> {
                                if (hit in CountSession.removed) CountSession.removed.remove(hit) else CountSession.removed.add(hit)
                                undo.add(hit)
                            }
                            else -> { CountSession.added.add(p); undo.add(-1) }
                        }
                    },
                )
                Row(
                    Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = Space.l, vertical = Space.m),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (running) {
                        GlassIcon(Icons.Filled.Close, s.cancel) { CountSession.cancel(); onBack() }
                    } else {
                        GlassIcon(Icons.AutoMirrored.Filled.ArrowBack, s.back, onBack)
                    }
                    Spacer(Modifier.weight(1f))
                    val t = CountSession.counted ?: Templates.selected
                    GlassChip(t.name(s.lang), onClick = if (running) null else onPickOther,
                        modifier = Modifier.semantics { contentDescription = "${s.pickOther}: ${t.name(s.lang)}" },
                        lead = { Box(Modifier.size(28.dp).clip(RoundedCornerShape(7.dp)).background(Color(0x33FFFFFF)), contentAlignment = Alignment.Center) {
                            TemplateIcon(t.shape, Color.White, c.primary, Modifier.size(20.dp))
                        } })
                    if (done) {
                        Spacer(Modifier.width(Space.s))
                        GlassIcon(Icons.Filled.Share, s.share, onShare)
                    }
                }
            }
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)).background(c.surface)
                    .navigationBarsPadding().padding(start = Space.xl, end = Space.xl, top = Space.xl, bottom = Space.l),
            ) {
                when (status) {
                    Status.RUNNING, Status.IDLE -> {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("0", style = num(104, c.divider))
                            Spacer(Modifier.width(Space.m))
                            Text(if (photo == null) s.noPhotoYet else s.counting, style = txt(20, FontWeight.Bold, c.textSecondary),
                                modifier = Modifier.padding(bottom = 14.dp).semantics { liveRegion = LiveRegionMode.Polite })
                        }
                        Spacer(Modifier.height(Space.l))
                        SecondaryButton(s.cancel, Modifier.fillMaxWidth()) { CountSession.cancel(); onBack() }
                    }
                    Status.DONE -> DoneSheet(shown, label, settled, undo, onSave)
                    Status.NO_MODEL -> Problem(s.noModelTitle(label), s.noModelBody, s.countByHand, onManual, s.pickOther, onPickOther)
                    Status.NOTHING_FOUND -> Problem(s.nothingTitle(label), s.nothingBody, s.retakeShort, onRetake, s.pickOther, onPickOther)
                    Status.ERROR -> Problem(s.cantOpen, CountSession.error ?: "", s.retakeShort, onRetake, s.countByHand, onManual)
                }
            }
        }
    }
}

@Composable
private fun DoneSheet(shown: Int, label: String, settled: Boolean, undo: MutableList<Int>, onSave: () -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    val unsure = CountSession.unsureCount
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            shown.toString(), style = num(112),
            modifier = Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite },
        )
        Spacer(Modifier.width(Space.m))
        Text(label, style = txt(20, FontWeight.Bold), modifier = Modifier.padding(bottom = 14.dp))
    }
    Spacer(Modifier.height(Space.m))
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
        if (unsure > 0) {
            SheetChip(s.toCheck(unsure), accent = true, lead = { Box(Modifier.size(14.dp).border(2.5.dp, Color.White, CircleShape)) })
        }
        if (undo.isNotEmpty()) {
            SheetChip(s.undo, onClick = {
                val last = undo.removeAt(undo.lastIndex)
                if (last >= 0) {
                    if (last in CountSession.removed) CountSession.removed.remove(last) else CountSession.removed.add(last)
                } else if (CountSession.added.isNotEmpty()) CountSession.added.removeAt(CountSession.added.lastIndex)
            })
        } else {
            SheetChip(s.tapToFix)
        }
    }
    if (CountSession.atLimit) {
        Row(
            Modifier.fillMaxWidth().padding(top = Space.m).clip(RoundedCornerShape(14.dp)).background(c.surfaceRaised).padding(Space.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Warning, null, tint = c.warning, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(Space.s))
            Text(s.atLimit, style = txt(14))
        }
    }
    Spacer(Modifier.height(Space.l))
    PrimaryButton(s.saveN(CountSession.total), onClick = { if (settled) onSave() })
}

@Composable
private fun SheetChip(text: String, accent: Boolean = false, onClick: (() -> Unit)? = null, lead: (@Composable () -> Unit)? = null) {
    val c = CountTheme.c
    Row(
        Modifier.height(44.dp).clip(RoundedCornerShape(12.dp))
            .border(1.dp, if (accent) c.primary else c.divider, RoundedCornerShape(12.dp))
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        lead?.invoke()
        Text(text, style = txt(15, FontWeight.SemiBold, if (accent) Color(0xFFFFCD6B) else c.text), maxLines = 1)
    }
}

@Composable
private fun Problem(title: String, body: String, first: String, onFirst: () -> Unit, second: String, onSecond: () -> Unit) {
    val c = CountTheme.c
    Text(title, style = txt(26, FontWeight.ExtraBold), modifier = Modifier.semantics { heading() })
    if (body.isNotEmpty()) {
        Spacer(Modifier.height(Space.s))
        Text(body, style = txt(16, color = c.textSecondary))
    }
    Spacer(Modifier.height(Space.xl))
    PrimaryButton(first, onClick = onFirst)
    Spacer(Modifier.height(Space.s))
    SecondaryButton(second, Modifier.fillMaxWidth(), onClick = onSecond)
}

@Composable
fun PoorPhotoScreen(onClose: () -> Unit, onRetake: () -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    DarkFrame {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxWidth().weight(0.8f)) {
                PhotoView(Modifier.fillMaxSize(), showMarks = false, dim = true, description = s.tooBlurry)
                Box(Modifier.statusBarsPadding().padding(Space.l)) { GlassIcon(Icons.Filled.Close, s.back, onClose) }
            }
            Column(
                Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)).background(c.surface)
                    .navigationBarsPadding().verticalScroll(rememberScrollState()).padding(Space.xl),
            ) {
                Text(s.tooBlurry, style = txt(26, FontWeight.ExtraBold), modifier = Modifier.semantics { heading() })
                Spacer(Modifier.height(Space.s))
                Text(s.tooBlurryBody, style = txt(16, color = c.textSecondary))
                Spacer(Modifier.height(Space.l))
                listOf(s.tip1, s.tip2, s.tip3).forEachIndexed { i, t ->
                    Row(Modifier.padding(top = Space.s), verticalAlignment = Alignment.CenterVertically) {
                        Text("${i + 1}", style = num(28, c.primary), modifier = Modifier.width(28.dp))
                        Text(t, style = txt(16))
                    }
                }
                Spacer(Modifier.height(Space.l))
                Text(s.noCredit, style = txt(15, FontWeight.SemiBold, c.success))
                Spacer(Modifier.height(Space.l))
                PrimaryButton(s.retake, onClick = onRetake)
            }
        }
    }
}

/** Count by tapping each item on the photo. Free, and needs no model. */
@Composable
fun ManualScreen(onBack: () -> Unit, onSave: (Int) -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    val marks = remember { mutableStateListOf<Offset>() }
    DarkFrame {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                if (CountSession.photo == null) Text(s.noPhotoYet, style = txt(16, color = c.textSecondary))
                PhotoView(
                    Modifier.fillMaxSize(), showMarks = false, manual = marks.toList(),
                    description = s.manualHint,
                ) { p, perPx ->
                    val hit = marks.indexOfFirst { hypot(it.x - p.x, it.y - p.y) < 16f * perPx }
                    if (hit >= 0) marks.removeAt(hit) else marks.add(p)
                }
                Row(
                    Modifier.align(Alignment.TopStart).fillMaxWidth().statusBarsPadding().padding(horizontal = Space.l, vertical = Space.m),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlassIcon(Icons.AutoMirrored.Filled.ArrowBack, s.back, onBack)
                    Spacer(Modifier.weight(1f))
                    GlassChip(s.manualTitle)
                }
            }
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)).background(c.surface)
                    .navigationBarsPadding().padding(start = Space.xl, end = Space.xl, top = Space.xl, bottom = Space.l),
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(marks.size.toString(), style = num(104, if (marks.isEmpty()) c.divider else c.text),
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                    Spacer(Modifier.width(Space.m))
                    Text(s.manualHint, style = txt(15, color = c.textSecondary), modifier = Modifier.padding(bottom = 14.dp))
                }
                Spacer(Modifier.height(Space.l))
                Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                    SecondaryButton(s.undo, Modifier.weight(1f)) { if (marks.isNotEmpty()) marks.removeAt(marks.lastIndex) }
                    SecondaryButton(s.clear, Modifier.weight(1f)) { marks.clear() }
                    PrimaryButton(s.saveN(marks.size), Modifier.weight(1.4f)) { if (marks.isNotEmpty()) onSave(marks.size) }
                }
            }
        }
    }
}
