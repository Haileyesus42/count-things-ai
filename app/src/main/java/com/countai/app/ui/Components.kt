package com.countai.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.countai.app.count.CountSession
import com.countai.app.i18n.Lang
import com.countai.app.i18n.Str
import com.countai.app.ui.theme.CountTheme
import com.countai.app.ui.theme.Radius
import com.countai.app.ui.theme.Space
import com.countai.app.ui.theme.TouchTarget

/** Amharic gets a taller line height and larger small text, per the design rules. */
@Composable
fun txt(size: Int, weight: FontWeight = FontWeight.Normal, color: Color = CountTheme.c.text): TextStyle {
    val am = Str.s.lang == Lang.AM
    val fs: TextUnit = if (am && size <= 12) 14.sp else size.sp
    val lh = if (am) fs * 1.6f else fs * 1.3f
    return TextStyle(fontSize = fs, lineHeight = lh, fontWeight = weight, color = color)
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = CountTheme.c
    Box(
        modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(Radius.medium))
            .background(c.primary)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = txt(17, FontWeight.SemiBold, c.onPrimary)) }
}

@Composable
fun SecondaryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = CountTheme.c
    Box(
        modifier
            .height(56.dp)
            .clip(RoundedCornerShape(Radius.medium))
            .border(BorderStroke(1.dp, c.divider), RoundedCornerShape(Radius.medium))
            .background(c.surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Space.l),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = txt(16, FontWeight.SemiBold)) }
}

@Composable
fun Chip(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = CountTheme.c
    Box(
        modifier
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, if (selected) c.text else c.divider, RoundedCornerShape(22.dp))
            .background(if (selected) c.text else c.surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Space.l),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = txt(15, FontWeight.SemiBold, if (selected) c.background else c.text)) }
}

@Composable
fun TopBar(title: String, onBack: (() -> Unit)?, actions: @Composable RowScope.() -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().height(56.dp).padding(horizontal = Space.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack, modifier = Modifier.size(TouchTarget)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = Str.s.back, tint = CountTheme.c.text)
            }
        } else {
            Box(Modifier.size(Space.m))
        }
        Text(title, style = txt(18, FontWeight.SemiBold), modifier = Modifier.weight(1f))
        actions()
    }
}

enum class Tab { COUNT, HISTORY, CREDITS }

@Composable
fun BottomTabs(current: Tab, onTab: (Tab) -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    Column {
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.divider))
        Row(
            Modifier.fillMaxWidth().background(c.surface).navigationBarsPadding().height(64.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            TabItem(Icons.Filled.Home, s.tabCount, current == Tab.COUNT) { onTab(Tab.COUNT) }
            TabItem(Icons.Filled.List, s.tabHistory, current == Tab.HISTORY) { onTab(Tab.HISTORY) }
            TabItem(Icons.Filled.Star, s.tabCredits, current == Tab.CREDITS) { onTab(Tab.CREDITS) }
        }
    }
}

@Composable
private fun RowScope.TabItem(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    val c = CountTheme.c
    Column(
        Modifier.weight(1f).fillMaxSize().clickable(role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.clip(RoundedCornerShape(16.dp))
                .background(if (selected) c.surfaceRaised else Color.Transparent)
                .padding(horizontal = 18.dp, vertical = 4.dp),
        ) { Icon(icon, null, tint = if (selected) c.text else c.textSecondary) }
        Text(label, style = txt(12, if (selected) FontWeight.SemiBold else FontWeight.Normal, if (selected) c.text else c.textSecondary))
    }
}

/** Mark styles: filled amber = sure, hollow ring = check me, cross = removed. */
fun DrawScope.drawMark(center: Offset, scale: Float, sure: Boolean, removed: Boolean, amber: Color, ring: Color) {
    val r = 9f * scale
    when {
        removed -> {
            val d = r * 0.7f
            drawLine(Color(0xFFFF8A65), center + Offset(-d, -d), center + Offset(d, d), strokeWidth = 2.5f * scale)
            drawLine(Color(0xFFFF8A65), center + Offset(d, -d), center + Offset(-d, d), strokeWidth = 2.5f * scale)
        }
        sure -> {
            drawCircle(Color(0xFF16181C), r + 1.5f * scale, center)
            drawCircle(amber, r, center)
        }
        else -> drawCircle(ring, r, center, style = Stroke(width = 2.5f * scale))
    }
}

/** Where the photo sits inside a box of [w]×[h]: fit-centre. */
private data class Fit(val scale: Float, val ox: Float, val oy: Float) {
    fun toScreen(p: Offset) = Offset(ox + p.x * scale, oy + p.y * scale)
    fun toPhoto(p: Offset) = Offset((p.x - ox) / scale, (p.y - oy) / scale)
}

private fun fit(img: ImageBitmap, w: Float, h: Float): Fit {
    val sc = minOf(w / img.width, h / img.height)
    return Fit(sc, (w - img.width * sc) / 2f, (h - img.height * sc) / 2f)
}

/**
 * The real photo being counted, fit to the box, with the model's marks on it.
 * [onTap] gets the tap in photo pixels, and how many photo pixels one screen pixel covers.
 */
@Composable
fun PhotoView(
    modifier: Modifier,
    showMarks: Boolean,
    description: String,
    manual: List<Offset> = emptyList(),
    dim: Boolean = false,
    onTap: ((photo: Offset, photoPxPerScreenPx: Float) -> Unit)? = null,
) {
    val c = CountTheme.c
    val img = CountSession.photo
    val tap = if (onTap != null && img != null) {
        Modifier.pointerInput(img) {
            detectTapGestures { pos ->
                val f = fit(img, size.width.toFloat(), size.height.toFloat())
                val p = f.toPhoto(pos)
                if (p.x in 0f..img.width.toFloat() && p.y in 0f..img.height.toFloat()) onTap(p, 1f / f.scale)
            }
        }
    } else Modifier
    Canvas(modifier.background(Color.Black).semantics { contentDescription = description }.then(tap)) {
        if (img == null) return@Canvas
        val f = fit(img, size.width, size.height)
        drawImage(
            img,
            dstOffset = IntOffset(f.ox.roundToInt(), f.oy.roundToInt()),
            dstSize = IntSize((img.width * f.scale).roundToInt(), (img.height * f.scale).roundToInt()),
            filterQuality = FilterQuality.Medium,
        )
        if (dim) drawRect(Color(0x880E0F11))
        val minR = 3.dp.toPx()
        val maxR = 11.dp.toPx()
        val handR = 9.dp.toPx()
        if (showMarks) {
            CountSession.dets.forEachIndexed { i, d ->
                val r = (minOf(d.w, d.h) * f.scale * 0.28f).coerceIn(minR, maxR)
                drawMark(f.toScreen(Offset(d.x, d.y)), r / 9f, sure = !CountSession.unsure(i), removed = i in CountSession.removed, amber = c.primary, ring = Color.White)
            }
            CountSession.added.forEach { drawMark(f.toScreen(it), handR / 9f, true, false, c.primary, Color.White) }
        }
        manual.forEach { drawMark(f.toScreen(it), handR / 9f, true, false, c.primary, Color.White) }
    }
}

@Composable
fun Pill(text: String, dot: Color? = null, bg: Color = Color(0xCC1A1C20), fg: Color = Color.White) {
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(bg).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (dot != null) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(dot))
            Box(Modifier.size(6.dp))
        }
        Text(text, style = txt(13, FontWeight.Medium, fg))
    }
}
