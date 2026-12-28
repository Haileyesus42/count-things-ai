package com.countai.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.countai.app.count.CountSession
import com.countai.app.i18n.Lang
import com.countai.app.i18n.Str
import com.countai.app.ui.theme.CountTheme
import com.countai.app.ui.theme.Glass
import com.countai.app.ui.theme.GlassLine
import com.countai.app.ui.theme.Night
import com.countai.app.ui.theme.NumFont
import com.countai.app.ui.theme.Space
import com.countai.app.ui.theme.TouchTarget
import kotlin.math.roundToInt

/** Amharic gets a taller line height and larger small text, per the design rules. */
@Composable
fun txt(size: Int, weight: FontWeight = FontWeight.Normal, color: Color = CountTheme.c.text): TextStyle {
    val am = Str.s.lang == Lang.AM
    val fs: TextUnit = if (am && size <= 12) 14.sp else size.sp
    val lh = if (am) fs * 1.6f else fs * 1.3f
    return TextStyle(fontSize = fs, lineHeight = lh, fontWeight = weight, color = color)
}

/** Big condensed numbers: counts, totals, credits. Digits only, so no Amharic rules apply. */
@Composable
fun num(size: Int, color: Color = CountTheme.c.text): TextStyle =
    TextStyle(fontFamily = NumFont, fontWeight = FontWeight.ExtraBold, fontSize = size.sp, lineHeight = (size * 0.92f).sp, color = color, letterSpacing = (-0.5).sp)

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = CountTheme.c
    Box(
        modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(c.primary)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = txt(18, FontWeight.Bold, c.onPrimary)) }
}

@Composable
fun SecondaryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = CountTheme.c
    Box(
        modifier
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(BorderStroke(1.dp, c.divider), RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Space.l),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = txt(16, FontWeight.SemiBold)) }
}

/** A choice chip on a light or dark ground. Selected = solid text colour. */
@Composable
fun Chip(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = CountTheme.c
    Box(
        modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, if (selected) c.text else c.divider, RoundedCornerShape(12.dp))
            .background(if (selected) c.text else Color.Transparent)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Space.l),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = txt(15, FontWeight.SemiBold, if (selected) c.background else c.text)) }
}

/** Light-screen header: back arrow and a bold title. */
@Composable
fun TopBar(title: String, onBack: (() -> Unit)?, actions: @Composable RowScope.() -> Unit = {}) {
    val c = CountTheme.c
    val backLabel = Str.s.back
    Row(
        Modifier.fillMaxWidth().padding(start = Space.s, end = Space.l, top = Space.s, bottom = Space.s).heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            Box(
                Modifier.size(TouchTarget).clip(CircleShape).clickable(role = Role.Button, onClick = onBack)
                    .semantics { contentDescription = backLabel },
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = c.text) }
            Spacer(Modifier.width(Space.xs))
        } else {
            Spacer(Modifier.width(Space.m))
        }
        Text(title, style = txt(28, FontWeight.ExtraBold), modifier = Modifier.weight(1f))
        actions()
    }
}

/** Icon button laid over a photo or the camera: dark glass, rounded square. */
@Composable
fun GlassButton(label: String, size: Dp = 44.dp, onClick: () -> Unit, icon: @Composable () -> Unit) {
    Box(
        Modifier.size(maxOf(size, 44.dp)).clip(RoundedCornerShape(14.dp)).background(Glass)
            .border(1.dp, GlassLine, RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick).semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { icon() }
}

@Composable
fun GlassIcon(icon: ImageVector, label: String, onClick: () -> Unit) =
    GlassButton(label, onClick = onClick) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(22.dp)) }

/** Chip laid over a photo. [lead] is an optional thumbnail or icon. */
@Composable
fun GlassChip(
    text: String,
    selected: Boolean = false,
    accent: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    lead: (@Composable () -> Unit)? = null,
) {
    val c = CountTheme.c
    val bg = if (selected) c.primary else Glass
    val line = if (selected || accent) c.primary else GlassLine
    val fg = when {
        selected -> c.onPrimary
        accent -> Color(0xFFFFCD6B)
        else -> Color.White
    }
    Row(
        modifier.height(44.dp).clip(RoundedCornerShape(12.dp)).background(bg).border(1.dp, line, RoundedCornerShape(12.dp))
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(start = if (lead != null) 8.dp else 14.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        lead?.invoke()
        Text(text, style = txt(15, FontWeight.SemiBold, fg), maxLines = 1)
    }
}

/** Rounded photo thumbnail, or a dark tile when there is none. */
@Composable
fun Thumb(img: ImageBitmap?, size: Dp, radius: Dp = 10.dp, empty: @Composable () -> Unit = {}) {
    Box(Modifier.size(size).clip(RoundedCornerShape(radius)).background(Color(0xFF24272C)), contentAlignment = Alignment.Center) {
        if (img != null) {
            Image(img, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop, filterQuality = FilterQuality.Medium)
        } else {
            empty()
        }
    }
}

/** Viewfinder corners: where to put what you count. */
@Composable
fun FrameCorners(modifier: Modifier) {
    Canvas(modifier) {
        val l = 34.dp.toPx()
        val w = 4.dp.toPx()
        val col = Color.White.copy(alpha = 0.92f)
        listOf(Offset(0f, 0f) to Offset(1f, 1f), Offset(size.width, 0f) to Offset(-1f, 1f),
            Offset(0f, size.height) to Offset(1f, -1f), Offset(size.width, size.height) to Offset(-1f, -1f)).forEach { (p, d) ->
            drawLine(col, p, p + Offset(l * d.x, 0f), strokeWidth = w, cap = StrokeCap.Round)
            drawLine(col, p, p + Offset(0f, l * d.y), strokeWidth = w, cap = StrokeCap.Round)
        }
    }
}

/** Dark fade at the top and bottom so buttons over a photo stay readable. */
fun Modifier.scrim(): Modifier = this.background(
    Brush.verticalGradient(0f to Night.copy(alpha = 0.85f), 0.16f to Color.Transparent, 0.62f to Color.Transparent, 0.86f to Night),
)

/** Mark styles: filled amber = sure, hollow ring = check me, cross = removed. */
fun DrawScope.drawMark(center: Offset, scale: Float, sure: Boolean, removed: Boolean, amber: Color, ring: Color) {
    val r = 9f * scale
    when {
        removed -> {
            val d = r * 0.8f
            drawLine(Color(0xFFFF8A65), center + Offset(-d, -d), center + Offset(d, d), strokeWidth = 3f * scale, cap = StrokeCap.Round)
            drawLine(Color(0xFFFF8A65), center + Offset(d, -d), center + Offset(-d, d), strokeWidth = 3f * scale, cap = StrokeCap.Round)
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
 * [reveal] shows only marks above that fraction of the photo's height, with a scan line there while it is below 1.
 * [scan] draws just the scan line, for while the model is still running.
 * [onTap] gets the tap in photo pixels, and how many photo pixels one screen pixel covers.
 */
@Composable
fun PhotoView(
    modifier: Modifier,
    showMarks: Boolean,
    description: String,
    manual: List<Offset> = emptyList(),
    dim: Boolean = false,
    reveal: Float = 1f,
    scan: Float? = null,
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
    Canvas(modifier.background(Night).semantics { contentDescription = description }.then(tap)) {
        if (img == null) return@Canvas
        val f = fit(img, size.width, size.height)
        drawImage(
            img,
            dstOffset = IntOffset(f.ox.roundToInt(), f.oy.roundToInt()),
            dstSize = IntSize((img.width * f.scale).roundToInt(), (img.height * f.scale).roundToInt()),
            filterQuality = FilterQuality.Medium,
        )
        if (dim) drawRect(Color(0x660C0D0F))
        val minR = 3.dp.toPx()
        val maxR = 11.dp.toPx()
        val handR = 9.dp.toPx()
        val limitY = img.height * reveal
        if (showMarks) {
            CountSession.dets.forEachIndexed { i, d ->
                if (d.y > limitY) return@forEachIndexed
                val r = (minOf(d.w, d.h) * f.scale * 0.28f).coerceIn(minR, maxR)
                drawMark(f.toScreen(Offset(d.x, d.y)), r / 9f, sure = !CountSession.unsure(i), removed = i in CountSession.removed, amber = c.primary, ring = Color.White)
            }
            CountSession.added.forEach { drawMark(f.toScreen(it), handR / 9f, true, false, c.primary, Color.White) }
        }
        manual.forEach { drawMark(f.toScreen(it), handR / 9f, true, false, c.primary, Color.White) }
        val line = scan ?: if (showMarks && reveal < 1f) reveal else null
        if (line != null) {
            val y = f.oy + img.height * f.scale * line
            val x0 = f.ox
            val x1 = f.ox + img.width * f.scale
            drawRect(
                Brush.verticalGradient(listOf(Color.Transparent, c.primary.copy(alpha = 0.28f)), startY = y - 60.dp.toPx(), endY = y),
                topLeft = Offset(x0, y - 60.dp.toPx()), size = androidx.compose.ui.geometry.Size(x1 - x0, 60.dp.toPx()),
            )
            drawLine(c.primary, Offset(x0, y), Offset(x1, y), strokeWidth = 3.dp.toPx())
        }
    }
}

@Composable
fun Pill(text: String, dot: Color? = null, bg: Color = Glass, fg: Color = Color.White) {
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
