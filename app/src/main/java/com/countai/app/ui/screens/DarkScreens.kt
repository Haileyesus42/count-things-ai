package com.countai.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.countai.app.data.Demo
import com.countai.app.data.Templates
import com.countai.app.i18n.Str
import com.countai.app.ui.PhotoView
import com.countai.app.count.CountSession
import com.countai.app.count.CountSession.Status
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.style.TextAlign
import com.countai.app.ui.Pill
import com.countai.app.ui.PrimaryButton
import com.countai.app.ui.SecondaryButton
import com.countai.app.ui.theme.CountTheme
import com.countai.app.ui.theme.Radius
import com.countai.app.ui.theme.Space
import com.countai.app.ui.theme.TouchTarget
import com.countai.app.ui.txt
import kotlin.math.hypot

@Composable
private fun DarkFrame(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(CountTheme.c.background).statusBarsPadding().navigationBarsPadding()) { content() }
}

@Composable
private fun RoundIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(TouchTarget).clip(CircleShape).background(Color(0xCC1A1C20))) {
        Icon(icon, contentDescription = label, tint = Color.White)
    }
}


/** A small "picture" pictogram for the gallery button. */
@Composable
private fun GalleryIcon(tint: Color) {
    Canvas(Modifier.size(26.dp)) {
        val w = size.width
        val st = 2.dp.toPx()
        drawRoundRect(tint, cornerRadius = CornerRadius(4.dp.toPx()), style = Stroke(st), topLeft = Offset(st / 2, st / 2), size = Size(w - st, w - st))
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.18f, w * 0.78f); lineTo(w * 0.42f, w * 0.48f); lineTo(w * 0.58f, w * 0.66f)
            lineTo(w * 0.68f, w * 0.54f); lineTo(w * 0.84f, w * 0.78f); close()
        }
        drawPath(path, tint)
        drawCircle(tint, w * 0.08f, Offset(w * 0.68f, w * 0.3f))
    }
}

/**
 * Start of a count. The shutter opens the phone's camera; the gallery button picks a saved photo.
 * Either way the photo is counted on this phone.
 */
@Composable
fun CameraScreen(onShoot: () -> Unit, onGallery: () -> Unit, onManual: () -> Unit, onHistory: () -> Unit, onCredits: () -> Unit, onTemplates: () -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    DarkFrame {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(Space.m), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.clickable(role = Role.Button, onClick = onCredits)) {
                    Pill(s.countsLeft(Demo.credits.intValue), dot = c.primary)
                }
                Spacer(Modifier.width(Space.s))
                Box(Modifier.clickable(role = Role.Button, onClick = onTemplates)) {
                    Pill("${Templates.selected.name(s.lang)} ▾")
                }
                Spacer(Modifier.weight(1f))
                RoundIcon(Icons.Filled.List, s.history, onHistory)
            }
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (CountSession.photo != null) {
                    PhotoView(Modifier.fillMaxSize(), showMarks = false, dim = true, description = "Last photo")
                }
                Column(Modifier.padding(Space.xl), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(s.tapOnce, style = txt(20, FontWeight.Bold), textAlign = TextAlign.Center)
                    Spacer(Modifier.height(Space.s))
                    Text(s.cameraHint, style = txt(15, color = c.textSecondary), textAlign = TextAlign.Center)
                }
            }
            Column(Modifier.fillMaxWidth().background(c.surface).padding(Space.l), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    Modifier.clip(RoundedCornerShape(50)).background(c.surfaceRaised).padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(Modifier.clip(RoundedCornerShape(50)).background(c.primary).padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Text(s.aiAuto, style = txt(12, FontWeight.Bold, c.onPrimary))
                    }
                    Box(Modifier.clip(RoundedCornerShape(50)).clickable(role = Role.Button, onClick = onManual).padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Text(s.manualFree, style = txt(12, FontWeight.Bold, c.textSecondary))
                    }
                }
                Spacer(Modifier.height(Space.l))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                    Box(
                        Modifier.size(TouchTarget + 8.dp).clip(RoundedCornerShape(Radius.small)).background(c.surfaceRaised)
                            .clickable(role = Role.Button, onClick = onGallery).semantics { contentDescription = s.fromGallery },
                        contentAlignment = Alignment.Center,
                    ) { GalleryIcon(c.text) }
                    Box(
                        Modifier.size(76.dp).clip(CircleShape).border(4.dp, Color.White, CircleShape).padding(6.dp).clip(CircleShape)
                            .background(c.primary).clickable(role = Role.Button, onClick = onShoot)
                            .semantics { contentDescription = s.takePhoto },
                    )
                    Spacer(Modifier.size(TouchTarget + 8.dp))
                }
            }
        }
    }
}

@Composable
fun CountingScreen(onDone: () -> Unit, onCancel: () -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    val status = CountSession.status
    LaunchedEffect(status) { if (status != Status.RUNNING && status != Status.IDLE) onDone() }
    val step = CountSession.step
    DarkFrame {
        Column(Modifier.fillMaxSize()) {
            PhotoView(Modifier.weight(1f).fillMaxWidth(), showMarks = false, dim = true, description = "Photo being counted")
            Column(Modifier.fillMaxWidth().background(c.surface).padding(Space.xl)) {
                Text(if (status == Status.IDLE) s.noPhotoYet else s.counting, style = txt(22, FontWeight.Bold), modifier = Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite })
                Spacer(Modifier.height(Space.m))
                LinearProgressIndicator(progress = { (step + 1) / 4f }, modifier = Modifier.fillMaxWidth(), color = c.primary, trackColor = c.divider)
                Spacer(Modifier.height(Space.l))
                listOf(s.stepLoad, s.stepWhat(if (CountSession.counted == null) "…" else countedLabel()), s.stepCount).forEachIndexed { i, label ->
                    val done = i < step || status != Status.RUNNING && status != Status.IDLE
                    Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(20.dp).clip(CircleShape).background(if (done) c.success else c.divider),
                            contentAlignment = Alignment.Center,
                        ) { if (done) Icon(Icons.Filled.Check, null, tint = c.background, modifier = Modifier.size(14.dp)) }
                        Spacer(Modifier.width(Space.m))
                        Text(label, style = txt(15, color = if (done) c.text else c.textSecondary))
                    }
                }
                Spacer(Modifier.height(Space.m))
                Text(s.countingNote, style = txt(13, color = c.textSecondary))
                Spacer(Modifier.height(Space.l))
                SecondaryButton(s.cancel, Modifier.fillMaxWidth()) { CountSession.cancel(); onCancel() }
            }
        }
    }
}

/** Name of what was counted, lower case inline in English. */
@Composable
private fun countedLabel(): String {
    val s = Str.s
    val t = CountSession.counted ?: Templates.selected
    if (t == Templates.auto) return s.items
    return if (s.lang == com.countai.app.i18n.Lang.EN) t.en.lowercase() else t.am
}

@Composable
fun ResultScreen(onBack: () -> Unit, onFix: () -> Unit, onPickOther: () -> Unit, onManual: () -> Unit, onRetake: () -> Unit, onSave: () -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    val status = CountSession.status
    val label = countedLabel()
    DarkFrame {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(Space.m), verticalAlignment = Alignment.CenterVertically) {
                RoundIcon(Icons.AutoMirrored.Filled.ArrowBack, s.back, onBack)
                Spacer(Modifier.width(Space.s))
                if (status == Status.DONE) Pill(s.aiFound(label), dot = c.primary)
            }
            PhotoView(
                Modifier.fillMaxWidth().weight(1f), showMarks = status == Status.DONE,
                description = if (status == Status.DONE) "${CountSession.total} $label marked on the photo" else "Your photo",
            )
            Column(Modifier.fillMaxWidth().background(c.surface).verticalScroll(rememberScrollState()).padding(Space.l)) {
                when (status) {
                    Status.DONE -> DoneBody(label, onFix, onPickOther, onSave)
                    Status.NO_MODEL -> Problem(s.noModelTitle(label), s.noModelBody, s.countByHand, onManual, s.pickOther, onPickOther)
                    Status.NOTHING_FOUND -> Problem(s.nothingTitle(label), s.nothingBody, s.retakeShort, onRetake, s.pickOther, onPickOther)
                    Status.ERROR -> Problem(s.cantOpen, CountSession.error ?: "", s.retakeShort, onRetake, s.countByHand, onManual)
                    else -> Problem(s.noPhotoYet, "", s.retakeShort, onRetake, s.pickOther, onPickOther)
                }
            }
        }
    }
}

@Composable
private fun DoneBody(label: String, onFix: () -> Unit, onPickOther: () -> Unit, onSave: () -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    val unsure = CountSession.unsureCount
    Row(verticalAlignment = Alignment.Bottom) {
        Text(CountSession.total.toString(), style = txt(56, FontWeight.Bold), modifier = Modifier.semantics { heading() })
        Spacer(Modifier.width(Space.s))
        Column(Modifier.padding(bottom = 10.dp)) {
            Text(label, style = txt(16, color = c.textSecondary))
            if (unsure == 0) Text("● ${s.allSure}", style = txt(13, FontWeight.SemiBold, c.success))
        }
    }
    if (CountSession.atLimit) {
        Row(
            Modifier.fillMaxWidth().padding(top = Space.s).clip(RoundedCornerShape(Radius.small)).background(c.surfaceRaised).padding(Space.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Warning, null, tint = c.warning, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(Space.s))
            Text(s.atLimit, style = txt(14))
        }
    }
    if (unsure > 0) {
        Row(
            Modifier.fillMaxWidth().padding(top = Space.s).clip(RoundedCornerShape(Radius.small)).background(c.surfaceRaised)
                .clickable(role = Role.Button, onClick = onFix).heightIn(min = TouchTarget).padding(horizontal = Space.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(14.dp).border(2.dp, Color.White, CircleShape))
            Spacer(Modifier.width(Space.s))
            Text(s.marksToCheck(unsure), style = txt(14), modifier = Modifier.weight(1f))
            Text(s.check, style = txt(14, FontWeight.Bold, c.primary))
        }
    }
    Row(
        Modifier.padding(top = Space.s).clip(RoundedCornerShape(50)).border(1.dp, c.divider, RoundedCornerShape(50))
            .clickable(role = Role.Button, onClick = onPickOther).heightIn(min = TouchTarget).padding(horizontal = Space.m),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Refresh, null, tint = c.textSecondary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(s.wrongThing, style = txt(14, color = c.textSecondary))
    }
    Spacer(Modifier.height(Space.l))
    Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
        SecondaryButton(s.fixMarks, Modifier.weight(1f), onClick = onFix)
        PrimaryButton(s.saveCount, Modifier.weight(1.4f), onClick = onSave)
    }
    Spacer(Modifier.height(Space.s))
    Text(s.countedOnPhone(CountSession.millis), style = txt(12, color = c.textSecondary))
}

@Composable
private fun Problem(title: String, body: String, first: String, onFirst: () -> Unit, second: String, onSecond: () -> Unit) {
    val c = CountTheme.c
    Icon(Icons.Filled.Warning, null, tint = c.warning, modifier = Modifier.size(28.dp))
    Spacer(Modifier.height(Space.s))
    Text(title, style = txt(22, FontWeight.Bold), modifier = Modifier.semantics { heading() })
    if (body.isNotEmpty()) {
        Spacer(Modifier.height(Space.s))
        Text(body, style = txt(15, color = c.textSecondary))
    }
    Spacer(Modifier.height(Space.l))
    Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
        SecondaryButton(second, Modifier.weight(1f), onClick = onSecond)
        PrimaryButton(first, Modifier.weight(1.2f), onClick = onFirst)
    }
}

@Composable
fun FixScreen(onDone: () -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    // Undo stack: index >= 0 = toggled a model mark, -1 = added a mark.
    val undo = remember { mutableStateListOf<Int>() }
    DarkFrame {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(Space.m), verticalAlignment = Alignment.CenterVertically) {
                RoundIcon(Icons.Filled.Close, s.back, onDone)
                Spacer(Modifier.width(Space.m))
                Column(Modifier.weight(1f)) {
                    Text(s.fixTitle, style = txt(17, FontWeight.SemiBold))
                    Text("${CountSession.total} · ${s.removed(CountSession.removed.size)}", style = txt(13, color = c.textSecondary),
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
            }
            PhotoView(
                Modifier.fillMaxWidth().weight(1f), showMarks = true,
                description = "Photo with marks. Tap a mark to remove it, tap empty space to add one.",
            ) { p, perPx ->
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
            }
            Column(Modifier.fillMaxWidth().background(c.surface).padding(Space.l)) {
                Text(s.fixHint, style = txt(14, color = c.textSecondary))
                Spacer(Modifier.height(Space.m))
                Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                    SecondaryButton(s.undo, Modifier.weight(1f)) {
                        val last = undo.removeLastOrNull() ?: return@SecondaryButton
                        if (last >= 0) {
                            if (last in CountSession.removed) CountSession.removed.remove(last) else CountSession.removed.add(last)
                        } else if (CountSession.added.isNotEmpty()) CountSession.added.removeAt(CountSession.added.lastIndex)
                    }
                    PrimaryButton(s.done, Modifier.weight(1.4f), onClick = onDone)
                }
            }
        }
    }
}

@Composable
fun PoorPhotoScreen(onClose: () -> Unit, onRetake: () -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    DarkFrame {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxWidth().weight(0.8f)) {
                PhotoView(Modifier.fillMaxSize(), showMarks = false, dim = true, description = "Your photo")
                Box(Modifier.padding(Space.m)) { RoundIcon(Icons.Filled.Close, s.back, onClose) }
            }
            Column(Modifier.fillMaxWidth().weight(1f).background(c.surface).verticalScroll(rememberScrollState()).padding(Space.xl)) {
                Icon(Icons.Filled.Warning, null, tint = c.warning, modifier = Modifier.size(32.dp))
                Spacer(Modifier.height(Space.s))
                Text(s.tooBlurry, style = txt(22, FontWeight.Bold), modifier = Modifier.semantics { heading() })
                Spacer(Modifier.height(Space.s))
                Text(s.tooBlurryBody, style = txt(15, color = c.textSecondary))
                Spacer(Modifier.height(Space.l))
                Text(s.forSharp, style = txt(12, FontWeight.SemiBold, c.textSecondary))
                listOf(s.tip1, s.tip2, s.tip3).forEachIndexed { i, t ->
                    Row(Modifier.padding(top = Space.s), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(24.dp).clip(CircleShape).background(c.surfaceRaised), contentAlignment = Alignment.Center) {
                            Text("${i + 1}", style = txt(12, FontWeight.Bold))
                        }
                        Spacer(Modifier.width(Space.m))
                        Text(t, style = txt(15))
                    }
                }
                Spacer(Modifier.height(Space.l))
                Text("✓ ${s.noCredit}", style = txt(14, FontWeight.SemiBold, c.success))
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
            Row(Modifier.fillMaxWidth().padding(Space.m), verticalAlignment = Alignment.CenterVertically) {
                RoundIcon(Icons.AutoMirrored.Filled.ArrowBack, s.back, onBack)
                Spacer(Modifier.width(Space.m))
                Column(Modifier.weight(1f)) {
                    Text(s.manualTitle, style = txt(17, FontWeight.SemiBold))
                    Text(s.manualHint, style = txt(13, color = c.textSecondary))
                }
                Text(marks.size.toString(), style = txt(34, FontWeight.Bold), modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            }
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                if (CountSession.photo == null) Text(s.noPhotoYet, style = txt(15, color = c.textSecondary))
                PhotoView(
                    Modifier.fillMaxSize(), showMarks = false, manual = marks.toList(),
                    description = "Photo. Tap each item to count it.",
                ) { p, perPx ->
                    val hit = marks.indexOfFirst { hypot(it.x - p.x, it.y - p.y) < 16f * perPx }
                    if (hit >= 0) marks.removeAt(hit) else marks.add(p)
                }
            }
            Row(Modifier.fillMaxWidth().background(c.surface).padding(Space.l), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                SecondaryButton(s.undo, Modifier.weight(1f)) { if (marks.isNotEmpty()) marks.removeAt(marks.lastIndex) }
                SecondaryButton(s.clear, Modifier.weight(1f)) { marks.clear() }
                PrimaryButton(s.save, Modifier.weight(1.2f)) { if (marks.isNotEmpty()) onSave(marks.size) }
            }
        }
    }
}
