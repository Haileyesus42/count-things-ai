package com.countai.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.countai.app.data.Demo
import com.countai.app.data.Prefs
import com.countai.app.data.Shape
import com.countai.app.data.Templates
import com.countai.app.i18n.Lang
import com.countai.app.i18n.Str
import com.countai.app.ui.Chip
import com.countai.app.ui.PrimaryButton
import com.countai.app.ui.TemplateIcon
import com.countai.app.ui.Thumb
import com.countai.app.ui.TopBar
import com.countai.app.ui.num
import com.countai.app.ui.theme.CountTheme
import com.countai.app.ui.theme.Night
import com.countai.app.ui.theme.Space
import com.countai.app.ui.txt

/** Amber-tinted tile holding a template pictogram. */
@Composable
private fun IconTile(shape: Shape, size: Int = 52) {
    val c = CountTheme.c
    Box(
        Modifier.size(size.dp).clip(RoundedCornerShape(14.dp)).background(if (c.isDark) Color(0xFF24272C) else Color(0xFFFFF1D2)),
        contentAlignment = Alignment.Center,
    ) { TemplateIcon(shape, c.text, c.primary, Modifier.size((size * 0.66f).dp)) }
}

/** A tappable row: tile, name, optional line under it, chevron. */
@Composable
private fun PickRow(shape: Shape, name: String, sub: String?, selected: Boolean, onClick: () -> Unit) {
    val c = CountTheme.c
    Row(
        Modifier.fillMaxWidth().heightIn(min = 76.dp).clip(RoundedCornerShape(18.dp))
            .border(if (selected) 2.dp else 0.dp, if (selected) c.primary else Color.Transparent, RoundedCornerShape(18.dp))
            .clickable(role = Role.Button, onClick = onClick).semantics { this.selected = selected }
            .padding(horizontal = Space.m, vertical = Space.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconTile(shape)
        Spacer(Modifier.width(Space.l))
        Column(Modifier.weight(1f)) {
            Text(name, style = txt(18, FontWeight.Bold))
            if (sub != null) Text(sub, style = txt(14, color = c.textSecondary))
        }
        if (selected) {
            Box(Modifier.size(28.dp).clip(CircleShape).background(c.primary), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Check, null, tint = c.onPrimary, modifier = Modifier.size(18.dp))
            }
        } else {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = c.textSecondary)
        }
    }
}

/** First launch only: language, then the job. After this the app opens on the camera. */
@Composable
fun WelcomeScreen(onLang: (Lang) -> Unit, onCategory: (Int) -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    Column(
        Modifier.fillMaxSize().background(Night).statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = Space.xl),
    ) {
        Row(Modifier.fillMaxWidth().padding(top = Space.l), verticalAlignment = Alignment.CenterVertically) {
            Text("Qotari ", style = txt(22, FontWeight.ExtraBold))
            Text("AI", style = txt(22, FontWeight.ExtraBold, c.primary))
            Spacer(Modifier.weight(1f))
            Chip("EN", s.lang == Lang.EN) { onLang(Lang.EN) }
            Spacer(Modifier.width(Space.s))
            Chip("አማ", s.lang == Lang.AM) { onLang(Lang.AM) }
        }
        Spacer(Modifier.height(40.dp))
        Text(s.welcomeTitle, style = txt(40, FontWeight.ExtraBold), modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(Space.xxl))
        Text(s.whatCount, style = txt(16, FontWeight.SemiBold, c.textSecondary))
        Spacer(Modifier.height(Space.s))
        s.jobs.forEachIndexed { i, (name, sub) ->
            val shape = Templates.byCategory[i].getOrNull(1)?.shape ?: Shape.AUTO
            PickRow(shape, name, sub, selected = false) { onCategory(i) }
        }
        Spacer(Modifier.height(Space.xl))
    }
}

/** Every job and what can be counted in it. Opened from the job chip on the camera, or "wrong thing" on a result. */
@Composable
fun TemplatesScreen(onBack: () -> Unit, onPick: (Int) -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    var cat by rememberSaveable { mutableIntStateOf(Templates.category.intValue.coerceIn(0, Templates.byCategory.lastIndex)) }
    Column(Modifier.fillMaxSize().background(c.background).statusBarsPadding().navigationBarsPadding()) {
        TopBar(s.templatesTitle, onBack = onBack)
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = Space.l),
            horizontalArrangement = Arrangement.spacedBy(Space.s),
        ) {
            s.jobs.forEachIndexed { i, (name, _) -> Chip(name, i == cat) { cat = i } }
        }
        Spacer(Modifier.height(Space.m))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = Space.s)) {
            Templates.byCategory[cat].forEachIndexed { i, t ->
                val sel = cat == Templates.category.intValue && i == Templates.template.intValue
                PickRow(t.shape, t.name(s.lang), if (t.shape == Shape.AUTO) s.autoSub else null, sel) {
                    Prefs.choose(cat, i)
                    onPick(i)
                }
            }
            Spacer(Modifier.height(Space.l))
        }
    }
}

/** Saved counts, grouped by day, each day with its total ready to send. */
@Composable
fun HistoryScreen(onBack: () -> Unit, onOpen: () -> Unit, onShareDay: (String) -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    Column(Modifier.fillMaxSize().background(c.background).statusBarsPadding().navigationBarsPadding()) {
        TopBar(s.history, onBack = onBack)
        if (Demo.history.isEmpty()) {
            Column(Modifier.weight(1f).fillMaxWidth().padding(Space.xl), verticalArrangement = Arrangement.Center) {
                Text(s.emptyHistory, style = txt(20, FontWeight.Bold))
                Spacer(Modifier.height(Space.xl))
                PrimaryButton(s.startHere, onClick = onBack)
            }
            return@Column
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = Space.l)) {
            listOf(0 to s.today, 1 to s.yesterday).forEach { (day, dayName) ->
                val items = Demo.history.filter { it.dayAgo == day }
                if (items.isEmpty()) return@forEach
                val total = items.sumOf { it.count }
                val oneKind = items.all { it.label == items[0].label }
                val what = when {
                    !oneKind -> s.items
                    s.lang == Lang.AM -> items[0].labelAm
                    else -> items[0].label.lowercase()
                }
                Column(
                    Modifier.fillMaxWidth().padding(top = Space.s).clip(RoundedCornerShape(22.dp)).background(Night).padding(Space.xl),
                ) {
                    Text(dayName, style = txt(15, FontWeight.SemiBold, Color(0xFFA6ABB3)))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Column(Modifier.weight(1f)) {
                            Text(total.toString(), style = num(72, Color.White), modifier = Modifier.semantics { heading() })
                            Text("$what · ${s.photos(items.size)}", style = txt(15, FontWeight.SemiBold, Color(0xFFA6ABB3)))
                        }
                        Box(
                            Modifier.heightIn(min = 44.dp).clip(RoundedCornerShape(14.dp)).background(c.primary)
                                .clickable(role = Role.Button) {
                                    val lines = items.joinToString("\n") { h ->
                                        "${s.time(h.hour, h.minute)} · ${if (s.lang == Lang.AM) h.labelAm else h.label} · ${h.count}"
                                    }
                                    onShareDay(s.dayText("$dayName: $total $what") + "\n" + lines)
                                }
                                .padding(horizontal = Space.l),
                            contentAlignment = Alignment.Center,
                        ) { Text(s.shareDay, style = txt(15, FontWeight.Bold, c.onPrimary), modifier = Modifier.padding(vertical = 10.dp)) }
                    }
                }
                items.forEach { h ->
                    Row(
                        Modifier.fillMaxWidth().padding(top = Space.m).clip(RoundedCornerShape(20.dp)).background(c.surface)
                            .clickable(enabled = !h.waiting, onClick = onOpen).padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Thumb(h.thumb, 88.dp, 14.dp)
                        Spacer(Modifier.width(Space.l))
                        Column(Modifier.weight(1f)) {
                            Text(if (s.lang == Lang.AM) h.labelAm else h.label, style = txt(17, FontWeight.Bold))
                            Text(
                                if (h.waiting) "${s.time(h.hour, h.minute)} · ${s.waiting}" else s.time(h.hour, h.minute),
                                style = txt(14, color = if (h.waiting) c.warning else c.textSecondary),
                            )
                        }
                        Text(if (h.waiting) "…" else h.count.toString(), style = num(46), modifier = Modifier.padding(end = Space.s))
                    }
                }
                Spacer(Modifier.height(Space.l))
            }
        }
    }
}

@Composable
fun CreditsScreen(onBack: () -> Unit) {
    val c = CountTheme.c
    val s = Str.s
    var pack by rememberSaveable { mutableIntStateOf(1) }
    var method by rememberSaveable { mutableIntStateOf(0) }
    var bought by rememberSaveable { mutableStateOf(false) }
    val amounts = listOf(20, 100, 500)
    Column(Modifier.fillMaxSize().background(c.background).statusBarsPadding().navigationBarsPadding()) {
        TopBar(s.credits, onBack = onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = Space.l)) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Night).padding(Space.xl)) {
                Text(Demo.credits.intValue.toString(), style = num(88, Color.White))
                Text(s.creditsLeft, style = txt(16, FontWeight.SemiBold, Color(0xFFA6ABB3)))
            }
            Spacer(Modifier.height(Space.xl))
            s.packs.forEachIndexed { i, label ->
                val sel = i == pack
                Row(
                    Modifier.fillMaxWidth().padding(bottom = Space.s).heightIn(min = 68.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(2.dp, if (sel) c.primary else Color.Transparent, RoundedCornerShape(18.dp))
                        .background(c.surface).clickable(role = Role.RadioButton) { pack = i; bought = false }
                        .semantics { selected = sel }
                        .padding(horizontal = Space.l),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(label, style = txt(18, FontWeight.Bold), modifier = Modifier.weight(1f))
                    if (sel) {
                        Box(Modifier.size(28.dp).clip(CircleShape).background(c.primary), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Check, null, tint = c.onPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(Space.l))
            Text(s.payWith, style = txt(15, FontWeight.SemiBold, c.textSecondary))
            Spacer(Modifier.height(Space.s))
            Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                Chip("Telebirr", method == 0) { method = 0 }
                Chip("Chapa", method == 1) { method = 1 }
            }
            Spacer(Modifier.height(Space.xl))
            PrimaryButton(if (bought) s.saved else s.buyPack(s.packs[pack])) {
                if (!bought) {
                    Demo.credits.intValue += amounts[pack]
                    bought = true
                }
            }
            Spacer(Modifier.height(Space.m))
            Text(s.creditsNote, style = txt(14, color = c.textSecondary))
            Spacer(Modifier.height(Space.l))
        }
    }
}
