package com.countai.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.countai.app.data.Demo
import com.countai.app.data.Shape
import com.countai.app.data.Templates
import com.countai.app.ui.TemplateIcon
import com.countai.app.i18n.Lang
import com.countai.app.i18n.Str
import com.countai.app.ui.BottomTabs
import com.countai.app.ui.Chip
import com.countai.app.ui.PrimaryButton
import com.countai.app.ui.Tab
import com.countai.app.ui.TopBar
import com.countai.app.ui.theme.CountTheme
import com.countai.app.ui.theme.Radius
import com.countai.app.ui.theme.Space
import com.countai.app.ui.txt

@Composable
fun WelcomeScreen(onLang: (Lang) -> Unit, onCategory: (Int) -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    val job = Templates.category.intValue
    Column(
        Modifier.fillMaxSize().background(c.background).statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = Space.xl),
    ) {
        Spacer(Modifier.height(Space.xxl))
        Text(s.welcomeTitle, style = txt(32, FontWeight.Bold), modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(Space.m))
        Text(s.welcomeBody, style = txt(16, color = c.textSecondary))
        Spacer(Modifier.height(Space.xl))
        Text(s.language, style = txt(12, FontWeight.SemiBold, c.textSecondary))
        Spacer(Modifier.height(Space.s))
        Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
            Chip("English", s.lang == Lang.EN) { onLang(Lang.EN) }
            Chip("አማርኛ", s.lang == Lang.AM) { onLang(Lang.AM) }
        }
        Spacer(Modifier.height(Space.xl))
        Text(s.whatCount, style = txt(12, FontWeight.SemiBold, c.textSecondary))
        Spacer(Modifier.height(Space.s))
        s.jobs.chunked(2).forEachIndexed { r, pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(Space.s), modifier = Modifier.padding(bottom = Space.s)) {
                pair.forEachIndexed { k, (name, sub) ->
                    val i = r * 2 + k
                    val sel = i == job
                    Column(
                        Modifier.weight(1f).heightIn(min = 76.dp).clip(RoundedCornerShape(Radius.medium))
                            .border(if (sel) 2.dp else 1.dp, if (sel) c.text else c.divider, RoundedCornerShape(Radius.medium))
                            .background(if (sel) c.surfaceRaised else c.surface)
                            .clickable(role = Role.Button) { onCategory(i) }
                            .semantics { selected = sel }
                            .padding(Space.m),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(name, style = txt(15, FontWeight.SemiBold), modifier = Modifier.weight(1f))
                            Text("›", style = txt(20, FontWeight.SemiBold, c.textSecondary))
                        }
                        Text(sub, style = txt(13, color = c.textSecondary))
                    }
                }
            }
        }
        Spacer(Modifier.height(Space.s))
        Text(s.changeAnytime, style = txt(13, color = c.textSecondary))
        Spacer(Modifier.height(Space.xl))
    }
}

@Composable
fun HistoryScreen(onTab: (Tab) -> Unit, onOpen: () -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    Column(Modifier.fillMaxSize().background(c.background).statusBarsPadding()) {
        TopBar(s.history, onBack = null)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = Space.l)) {
            if (Demo.history.isEmpty()) {
                Text(s.emptyHistory, style = txt(15, color = c.textSecondary), modifier = Modifier.padding(Space.xl))
            }
            listOf(0 to s.today, 1 to s.yesterday).forEach { (day, label) ->
                val items = Demo.history.filter { it.dayAgo == day }
                if (items.isNotEmpty()) {
                    Text(label, style = txt(12, FontWeight.SemiBold, c.textSecondary), modifier = Modifier.padding(top = Space.l, bottom = Space.s))
                    Column(Modifier.clip(RoundedCornerShape(Radius.medium)).background(c.surface)) {
                        items.forEachIndexed { i, h ->
                            if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(c.divider))
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 72.dp).clickable(enabled = !h.waiting, onClick = onOpen).padding(Space.m),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Thumb(h.thumb)
                                Spacer(Modifier.width(Space.m))
                                Column(Modifier.weight(1f)) {
                                    Text(if (s.lang == Lang.AM) h.labelAm else h.label, style = txt(15, FontWeight.SemiBold))
                                    Text(
                                        if (h.waiting) "${s.time(h.hour, h.minute)} · ${s.waiting}" else s.time(h.hour, h.minute),
                                        style = txt(13, color = if (h.waiting) c.warning else c.textSecondary),
                                    )
                                }
                                Text(if (h.waiting) "…" else h.count.toString(), style = txt(22, FontWeight.Bold))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(Space.l))
        }
        BottomTabs(Tab.HISTORY, onTab)
    }
}

@Composable
private fun Thumb(img: androidx.compose.ui.graphics.ImageBitmap?) {
    Box(Modifier.size(48.dp).clip(RoundedCornerShape(Radius.small)).background(Color(0xFF24272C))) {
        if (img != null) {
            androidx.compose.foundation.Image(
                img, contentDescription = null, modifier = Modifier.fillMaxSize(),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            )
        }
    }
}

@Composable
fun CreditsScreen(onTab: (Tab) -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    var pack by rememberSaveable { mutableIntStateOf(1) }
    var method by rememberSaveable { mutableIntStateOf(0) }
    var bought by rememberSaveable { mutableStateOf(false) }
    val amounts = listOf(20, 100, 500)
    Column(Modifier.fillMaxSize().background(c.background).statusBarsPadding()) {
        TopBar(s.credits, onBack = null)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = Space.l)) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.large)).background(c.surfaceRaised).padding(Space.xl),
            ) {
                Text(Demo.credits.intValue.toString(), style = txt(48, FontWeight.Bold))
                Text(s.creditsLeft, style = txt(15, color = c.textSecondary))
            }
            Spacer(Modifier.height(Space.xl))
            s.packs.forEachIndexed { i, label ->
                val sel = i == pack
                Row(
                    Modifier.fillMaxWidth().padding(bottom = Space.s).heightIn(min = 64.dp)
                        .clip(RoundedCornerShape(Radius.medium))
                        .border(if (sel) 2.dp else 1.dp, if (sel) c.text else c.divider, RoundedCornerShape(Radius.medium))
                        .background(c.surface).clickable(role = Role.RadioButton) { pack = i; bought = false }
                        .semantics { selected = sel; contentDescription = label }
                        .padding(horizontal = Space.l),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(label, style = txt(16, FontWeight.SemiBold), modifier = Modifier.weight(1f))
                    Text(if (s.lang == Lang.AM) "[ዋጋ] ብር" else "[PRICE] ETB", style = txt(15, color = c.textSecondary))
                }
            }
            Spacer(Modifier.height(Space.l))
            Text(s.payWith, style = txt(12, FontWeight.SemiBold, c.textSecondary))
            Spacer(Modifier.height(Space.s))
            Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                Chip("Telebirr", method == 0) { method = 0 }
                Chip("Chapa", method == 1) { method = 1 }
            }
            Spacer(Modifier.height(Space.xl))
            PrimaryButton(if (bought) "✓ ${s.saved}" else "${s.buy} · ${s.packs[pack]}") {
                if (!bought) {
                    Demo.credits.intValue += amounts[pack]
                    bought = true
                }
            }
            Spacer(Modifier.height(Space.m))
            Text(s.creditsNote, style = txt(13, color = c.textSecondary))
            Text("Debug build: Buy adds credits locally. No payment is made.", style = txt(12, color = c.warning), modifier = Modifier.padding(top = Space.s))
            Spacer(Modifier.height(Space.l))
        }
        BottomTabs(Tab.CREDITS, onTab)
    }
}

@Composable
fun TemplatesScreen(onBack: () -> Unit, onPick: (Int) -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    val cat = Templates.category.intValue.coerceIn(0, Templates.byCategory.lastIndex)
    val list = Templates.byCategory[cat]
    Column(Modifier.fillMaxSize().background(c.background).statusBarsPadding().navigationBarsPadding()) {
        TopBar(s.jobs[cat].first, onBack = onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = Space.l)) {
            Text(s.templatesTitle, style = txt(24, FontWeight.Bold), modifier = Modifier.semantics { heading() })
            Spacer(Modifier.height(Space.xs))
            Text(s.templatesHint, style = txt(15, color = c.textSecondary))
            Spacer(Modifier.height(Space.l))
            list.withIndex().chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(Space.s), modifier = Modifier.padding(bottom = Space.s)) {
                    pair.forEach { (i, t) ->
                        val isAuto = t.shape == Shape.AUTO
                        val sel = i == Templates.template.intValue
                        Column(
                            Modifier.weight(1f).heightIn(min = 120.dp).clip(RoundedCornerShape(Radius.medium))
                                .border(if (sel) 2.dp else 1.dp, if (sel) c.text else c.divider, RoundedCornerShape(Radius.medium))
                                .background(if (isAuto) c.surfaceRaised else c.surface)
                                .clickable(role = Role.Button) { onPick(i) }
                                .semantics { selected = sel }
                                .padding(Space.m),
                        ) {
                            TemplateIcon(t.shape, c.text, c.primary, Modifier.size(48.dp))
                            Spacer(Modifier.height(Space.s))
                            Text(t.name(s.lang), style = txt(15, FontWeight.SemiBold))
                            if (isAuto) Text(s.autoSub, style = txt(13, color = c.textSecondary))
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(Space.s))
            Text(s.templatesNote, style = txt(13, color = c.textSecondary))
            Spacer(Modifier.height(Space.l))
        }
    }
}
