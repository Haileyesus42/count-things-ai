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
import com.countai.app.ui.BundleView
import com.countai.app.ui.Pill
import com.countai.app.ui.PrimaryButton
import com.countai.app.ui.SecondaryButton
import com.countai.app.ui.theme.CountTheme
import com.countai.app.ui.theme.Radius
import com.countai.app.ui.theme.Space
import com.countai.app.ui.theme.TouchTarget
import com.countai.app.ui.txt
import kotlinx.coroutines.delay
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CameraScreen(onShoot: () -> Unit, onBlurry: () -> Unit, onManual: () -> Unit, onHistory: () -> Unit, onCredits: () -> Unit, onTemplates: () -> Unit) {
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
            Box(Modifier.weight(1f).fillMaxWidth()) {
                BundleView(Modifier.fillMaxSize(), showMarks = false, description = "Camera preview (simulated rebar bundle)")
                Column(Modifier.align(Alignment.BottomStart).padding(Space.m), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Pill("✓ ${s.sharp}", bg = Color(0xCC1E7A4C))
                    Pill("✓ ${s.closeEnough}", bg = Color(0xCC1E7A4C))
                    Pill("! ${s.shootStraight}", bg = Color(0xCC8A5A00))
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
                    Box(Modifier.size(52.dp).clip(RoundedCornerShape(Radius.small)).background(c.surfaceRaised).semantics { contentDescription = "Upload from gallery" })
                    Box(
                        Modifier.size(76.dp).clip(CircleShape).border(4.dp, Color.White, CircleShape).padding(6.dp).clip(CircleShape)
                            .background(c.primary)
                            .combinedClickable(onClick = onShoot, onLongClick = onBlurry, role = Role.Button)
                            .semantics { contentDescription = "Take photo and count" },
                    )
                    Box(Modifier.size(52.dp).clip(CircleShape).background(c.surfaceRaised), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Add, contentDescription = "Add more photos to this count", tint = c.text)
                    }
                }
                Spacer(Modifier.height(Space.m))
                Text(s.tapOnce, style = txt(13, color = c.textSecondary))
                Text("Debug: long-press the shutter to simulate a blurry photo", style = txt(11, color = c.warning))
            }
        }
    }
}

@Composable
fun CountingScreen(onDone: () -> Unit, onCancel: () -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    var step by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        Demo.resetCorrections()
        repeat(4) { delay(700); step = it + 1 }
        delay(400)
        onDone()
    }
    DarkFrame {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                BundleView(Modifier.fillMaxSize(), showMarks = step >= 3, description = "Photo being counted")
                Box(Modifier.fillMaxSize().background(Color(0x880E0F11)))
            }
            Column(Modifier.fillMaxWidth().background(c.surface).padding(Space.xl)) {
                Text(s.counting, style = txt(22, FontWeight.Bold), modifier = Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite })
                Spacer(Modifier.height(Space.m))
                LinearProgressIndicator(progress = { step / 4f }, modifier = Modifier.fillMaxWidth(), color = c.primary, trackColor = c.divider)
                Spacer(Modifier.height(Space.l))
                listOf(s.stepCheck, s.stepWhat(Templates.countedInline(s.lang)), s.stepCount, s.stepMerge).forEachIndexed { i, label ->
                    Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(20.dp).clip(CircleShape).background(if (i < step) c.success else c.divider),
                            contentAlignment = Alignment.Center,
                        ) { if (i < step) Icon(Icons.Filled.Check, null, tint = c.background, modifier = Modifier.size(14.dp)) }
                        Spacer(Modifier.width(Space.m))
                        Text(label, style = txt(15, color = if (i < step) c.text else c.textSecondary))
                    }
                }
                Spacer(Modifier.height(Space.m))
                Text(s.countingNote, style = txt(13, color = c.textSecondary))
                Spacer(Modifier.height(Space.l))
                SecondaryButton(s.cancel, Modifier.fillMaxWidth(), onClick = onCancel)
            }
        }
    }
}

@Composable
fun ResultScreen(onBack: () -> Unit, onFix: () -> Unit, onRecount: () -> Unit, onSave: () -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    DarkFrame {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(Space.m), verticalAlignment = Alignment.CenterVertically) {
                RoundIcon(Icons.AutoMirrored.Filled.ArrowBack, s.back, onBack)
                Spacer(Modifier.width(Space.s))
                Pill(s.aiFound(Templates.countedInline(s.lang)), dot = c.primary)
                Spacer(Modifier.weight(1f))
                RoundIcon(Icons.Filled.Share, "Share result") {}
            }
            BundleView(
                Modifier.fillMaxWidth().weight(1f), showMarks = true,
                removed = Demo.removed.toSet(), extra = Demo.added.toList(),
                description = "${Demo.total} ${Templates.countedInline(s.lang)} marked on the photo",
            )
            Column(
                Modifier.fillMaxWidth().background(c.surface).verticalScroll(rememberScrollState()).padding(Space.l),
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(Demo.total.toString(), style = txt(56, FontWeight.Bold), modifier = Modifier.semantics { heading() })
                    Spacer(Modifier.width(Space.s))
                    Column(Modifier.padding(bottom = 10.dp)) {
                        Text(Templates.countedInline(s.lang), style = txt(16, color = c.textSecondary))
                        Text("● ${s.highConfidence}", style = txt(13, FontWeight.SemiBold, c.success))
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(top = Space.s).clip(RoundedCornerShape(Radius.small)).background(c.surfaceRaised)
                        .clickable(role = Role.Button, onClick = onFix).heightIn(min = TouchTarget).padding(horizontal = Space.m),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(14.dp).border(2.dp, Color.White, CircleShape))
                    Spacer(Modifier.width(Space.s))
                    Text(s.marksToCheck(Demo.unsure.size), style = txt(14), modifier = Modifier.weight(1f))
                    Text(s.check, style = txt(14, FontWeight.Bold, c.primary))
                }
                Row(
                    Modifier.padding(top = Space.s).clip(RoundedCornerShape(50)).border(1.dp, c.divider, RoundedCornerShape(50))
                        .clickable(role = Role.Button, onClick = onRecount).heightIn(min = TouchTarget).padding(horizontal = Space.m),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Refresh, null, tint = c.textSecondary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.wrongThing, style = txt(14, color = c.textSecondary))
                }
                Row(Modifier.padding(top = Space.s), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                    Pill("${Templates.countedName(s.lang)} · ${Demo.total}", bg = c.surfaceRaised, fg = c.text)
                    Pill(s.bundles, bg = c.surfaceRaised, fg = c.textSecondary)
                }
                Spacer(Modifier.height(Space.l))
                Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                    SecondaryButton(s.fixMarks, Modifier.weight(1f), onClick = onFix)
                    PrimaryButton(s.saveCount, Modifier.weight(1.4f), onClick = onSave)
                }
                Spacer(Modifier.height(Space.s))
                Text(s.countedIn, style = txt(12, color = c.textSecondary))
            }
        }
    }
}

@Composable
fun FixScreen(onDone: () -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    // Undo stack: positive = removed index, negative = added (by order).
    val undo = remember { mutableStateListOf<Int>() }
    DarkFrame {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(Space.m), verticalAlignment = Alignment.CenterVertically) {
                RoundIcon(Icons.Filled.Close, s.back, onDone)
                Spacer(Modifier.width(Space.m))
                Column(Modifier.weight(1f)) {
                    Text(s.fixTitle, style = txt(17, FontWeight.SemiBold))
                    Text("${Demo.total} · ${s.removed(Demo.removed.size)}", style = txt(13, color = c.textSecondary),
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
            }
            BundleView(
                Modifier.fillMaxWidth().weight(1f).pointerInput(Unit) {
                    detectTapGestures { pos ->
                        val sc = size.width / 390f
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val local = Offset((pos.x - cx) / sc, (pos.y - cy) / sc)
                        val hit = Demo.bundle.indices.minByOrNull { hypot(Demo.bundle[it].x - local.x, Demo.bundle[it].y - local.y) }
                        val near = hit != null && hypot(Demo.bundle[hit].x - local.x, Demo.bundle[hit].y - local.y) < 14f
                        if (near && hit != null) {
                            if (hit in Demo.removed) Demo.removed.remove(hit) else { Demo.removed.add(hit); undo.add(hit) }
                        } else {
                            Demo.added.add(local); undo.add(-Demo.added.size)
                        }
                    }
                },
                showMarks = true, removed = Demo.removed.toSet(), extra = Demo.added.toList(),
                description = "Photo with marks. Tap a mark to remove it, tap empty space to add one.",
            )
            Column(Modifier.fillMaxWidth().background(c.surface).padding(Space.l)) {
                Text(s.fixHint, style = txt(14, color = c.textSecondary))
                Spacer(Modifier.height(Space.m))
                Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                    SecondaryButton(s.undo, Modifier.weight(1f)) {
                        val last = undo.removeLastOrNull() ?: return@SecondaryButton
                        if (last >= 0) Demo.removed.remove(last) else if (Demo.added.isNotEmpty()) Demo.added.removeAt(Demo.added.lastIndex)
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
                BundleView(Modifier.fillMaxSize(), showMarks = false, blur = true, description = "Blurry photo")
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

@Composable
fun ManualScreen(onBack: () -> Unit, onSave: () -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    val marks = remember { mutableStateListOf<Offset>() }
    var saved by remember { mutableStateOf(false) }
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
            BundleView(
                Modifier.fillMaxWidth().weight(1f).pointerInput(Unit) {
                    detectTapGestures { pos ->
                        val sc = size.width / 390f
                        marks.add(Offset((pos.x - size.width / 2f) / sc, (pos.y - size.height / 2f) / sc))
                        saved = false
                    }
                },
                showMarks = false, extra = marks.toList(),
                description = "Photo. Tap each item to count it.",
            )
            // Manual marks are drawn as "extra" marks, so they show even with AI marks hidden.
            Row(Modifier.fillMaxWidth().background(c.surface).padding(Space.l), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                SecondaryButton(s.undo, Modifier.weight(1f)) { if (marks.isNotEmpty()) marks.removeAt(marks.lastIndex) }
                SecondaryButton(s.clear, Modifier.weight(1f)) { marks.clear() }
                PrimaryButton(if (saved) "✓" else s.save, Modifier.weight(1.2f)) {
                    if (marks.isNotEmpty()) {
                        Demo.history.add(0, Demo.Saved("Manual count", "በእጅ ቆጠራ", marks.size, 10, 2, 0))
                        saved = true
                        onSave()
                    }
                }
            }
        }
    }
}
