package com.auvalys.music.feature.wotaku

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch
import com.auvalys.music.ui.screens.common.openIfExists
import com.auvalys.music.ui.screens.common.YtScreens
import com.auvalys.music.ui.nav.Route
import com.auvalys.music.ui.components.BarAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.auvalys.music.R
import com.auvalys.music.core.feature.ScreenScope
import com.auvalys.music.ui.components.Ts
import com.auvalys.music.ui.icons.AuIcons
import com.auvalys.music.ui.nav.Navigator
import com.auvalys.music.ui.nav.OnTabReselected
import com.auvalys.music.ui.nav.TabIcons
import com.auvalys.music.ui.theme.Au
import com.auvalys.music.ui.theme.CapsuleShape

/*
 * The JKT48 tabs. What they show comes from JktData; a page with nothing to show says so, and nothing is made up.
 */

/** Which part of the Live tab is open; kept here so Beranda can open a chosen part. */
private object LiveSection {
    var index by mutableIntStateOf(0)
}

private val CardShape = RoundedCornerShape(20.dp)

@Composable
fun BerandaPage(scope: ScreenScope, nav: Navigator) {
    fun openLive(section: Int) {
        LiveSection.index = section
        nav.select(Navigator.TAB_LIVE)
    }
    val shows = JktData.shows.items
    val next = shows?.let { JktData.upcoming(it).firstOrNull() }
    LaunchedEffect(Unit) { JktData.shows.load() }
    Box(Modifier.fillMaxSize()) {
        Page(scope, Navigator.TAB_HOME, extraBottom = 72.dp) {
            item(key = "brand") {
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.wotaku_mark), null, Modifier.size(36.dp))
                    Text("WOTAKU", style = Ts.pageTitle, color = Au.colors.text, modifier = Modifier.padding(start = 8.dp).weight(1f))
                    BarAction(AuIcons.Settings, stringResource(R.string.settings), tint = Au.colors.text) { scope.open(Route.Settings()) }
                }
            }
            item(key = "search") { SearchField { nav.open(Route.Search) } }
            item(key = "ticket") { NextShowTicket(next, loaded = shows != null, failed = JktData.shows.failed) { openLive(1) } }
            item(key = "quick") {
                Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickTile(TabIcons.of(Navigator.TAB_LIVE, false), stringResource(R.string.tab_live), Modifier.weight(1f)) { openLive(0) }
                    QuickTile(TabIcons.calendar, stringResource(R.string.wk_schedule), Modifier.weight(1f)) { openLive(1) }
                    QuickTile(TabIcons.clock, stringResource(R.string.wk_replay), Modifier.weight(1f)) { openLive(2) }
                    QuickTile(TabIcons.of(Navigator.TAB_SONGS, false), stringResource(R.string.tab_songs), Modifier.weight(1f)) { nav.select(Navigator.TAB_SONGS) }
                    QuickTile(TabIcons.of(Navigator.TAB_MEMBER, false), stringResource(R.string.tab_member), Modifier.weight(1f)) { nav.select(Navigator.TAB_MEMBER) }
                }
            }
            item(key = "news_title") { SectionTitle(stringResource(R.string.wk_news)) }
            item(key = "news") { Empty(stringResource(R.string.wk_news_empty)) }
        }
        // only actions that work today; the poster and member search join when they exist
        GooeyMenu(
            listOf(
                MenuAction(AuIcons.Search, stringResource(R.string.wk_search_songs)) { nav.open(Route.Search) },
                MenuAction(AuIcons.Mic, stringResource(R.string.wk_menu_recognize)) { scope.openIfExists(YtScreens.RECOGNITION) },
                MenuAction(AuIcons.Settings, stringResource(R.string.settings)) { scope.open(Route.Settings()) },
            ),
            bottom = scope.bottomPadding.calculateBottomPadding() + 16.dp,
        )
    }
}

/** Looks like a field; opens the song search. */
@Composable
private fun SearchField(onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 12.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Au.colors.surfaceHigh)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(AuIcons.Search, null, tint = Au.colors.muted, modifier = Modifier.size(20.dp))
        Text(stringResource(R.string.wk_search_songs), style = Ts.secondary, color = Au.colors.muted, modifier = Modifier.padding(start = 10.dp))
    }
}

@Composable
fun LivePage(scope: ScreenScope) {
    val context = LocalContext.current
    val run = rememberCoroutineScope()
    val section = LiveSection.index
    val lives = JktData.live.items
    val shows = JktData.shows.items
    LaunchedEffect(section) {
        if (section < 2) JktData.live.load()
        if (section == 1) JktData.shows.load()
    }
    Page(scope, Navigator.TAB_LIVE) {
        item(key = "title") { PageTitle(stringResource(R.string.tab_live)) }
        item(key = "sections") {
            Segments(
                listOf(stringResource(R.string.tab_member), stringResource(R.string.wk_theatre), stringResource(R.string.wk_replay)),
                section,
            ) { LiveSection.index = it }
        }
        when (section) {
            0 -> when {
                lives == null -> item(key = "wait") { Waiting(JktData.live.failed) { run.launch { JktData.live.load(true) } } }
                lives.isEmpty() -> item(key = "none") { Empty(stringResource(R.string.wk_live_none)) }
                else -> items(lives.size) { i -> LiveCard(lives[i]) { watch(context, lives[i]) } }
            }
            1 -> {
                val onAir = lives.orEmpty().filter { it.isGroup }
                items(onAir.size) { i -> LiveCard(onAir[i]) { watch(context, onAir[i]) } }
                val coming = shows?.let { JktData.upcoming(it) }
                when {
                    coming == null -> item(key = "wait") { Waiting(JktData.shows.failed) { run.launch { JktData.shows.load(true) } } }
                    coming.isEmpty() -> item(key = "none") { Empty(stringResource(R.string.wk_theatre_none)) }
                    else -> items(coming.size) { i -> ShowCard(coming[i]) }
                }
            }
            else -> item(key = "empty") { Empty(stringResource(R.string.wk_replay_empty)) }
        }
        if (section < 2 && (if (section == 0) lives else shows) != null) {
            item(key = "refresh") {
                Retry { run.launch { if (section == 0) JktData.live.load(true) else JktData.shows.load(true) } }
            }
        }
    }
}

@Composable
fun MemberPage(scope: ScreenScope) {
    val run = rememberCoroutineScope()
    val members = JktData.members.items
    var query by rememberSaveable { mutableStateOf("") }
    var opened by remember { mutableStateOf<JktMember?>(null) }
    LaunchedEffect(Unit) { JktData.members.load() }
    val found = members?.filter { m ->
        m.name.contains(query.trim(), ignoreCase = true) || m.nicknames.any { it.contains(query.trim(), ignoreCase = true) }
    }
    Page(scope, Navigator.TAB_MEMBER) {
        item(key = "title") { PageTitle(stringResource(R.string.tab_member)) }
        when {
            found == null -> item(key = "wait") { Waiting(JktData.members.failed) { run.launch { JktData.members.load(true) } } }
            else -> {
                item(key = "search") {
                    BasicTextField(
                        query,
                        { query = it },
                        singleLine = true,
                        textStyle = Ts.secondary.copy(color = Au.colors.text),
                        cursorBrush = SolidColor(Au.colors.accent),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        decorationBox = { field ->
                            Box(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Au.colors.surfaceHigh).padding(14.dp),
                            ) {
                                if (query.isEmpty()) Text(stringResource(R.string.wk_search_member), style = Ts.secondary, color = Au.colors.muted)
                                field()
                            }
                        },
                    )
                }
                if (found.isEmpty()) item(key = "none") { Empty(stringResource(R.string.wk_member_none)) }
                val rows = found.chunked(3)
                items(rows.size) { r ->
                    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows[r].forEach { m -> MemberCard(m, Modifier.weight(1f)) { opened = m } }
                        repeat(3 - rows[r].size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
    opened?.let { m ->
        AlertDialog(
            onDismissRequest = { opened = null },
            confirmButton = { TextButton({ opened = null }) { Text(stringResource(R.string.wk_close)) } },
            title = { Text(m.name) },
            text = {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    AsyncImage(m.image, m.name, Modifier.size(180.dp).clip(CardShape).background(Au.colors.surfaceHigh), contentScale = ContentScale.Crop)
                    if (m.nicknames.isNotEmpty()) {
                        Text(m.nicknames.joinToString(", "), style = Ts.secondary, color = Au.colors.muted, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp))
                    }
                }
            },
        )
    }
}

/** Plays the stream here when the app may; otherwise opens the broadcast on its platform. */
private fun watch(context: Context, live: JktLive) {
    val stream = live.stream
    if (stream != null) {
        LiveActivity.open(context, stream, live.name)
        return
    }
    val page = live.page ?: return
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(page)))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, R.string.wk_live_error, Toast.LENGTH_LONG).show()
    }
}

private val Wib = ZoneId.of("Asia/Jakarta")
private val DayTime = DateTimeFormatter.ofPattern("EEEE, d MMM, HH.mm 'WIB'", Locale("id", "ID")).withZone(Wib)
private val Clock = DateTimeFormatter.ofPattern("HH.mm", Locale("id", "ID")).withZone(Wib)

@Composable
private fun LiveCard(live: JktLive, onOpen: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(top = 10.dp).clip(CardShape).background(Au.colors.surface).clickable(role = Role.Button, onClick = onOpen).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(live.image, null, Modifier.size(64.dp).clip(RoundedCornerShape(16.dp)).background(Au.colors.surfaceHigh), contentScale = ContentScale.Crop)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(live.name, style = Ts.section, color = Au.colors.text, maxLines = 1)
            val platform = when (live.platform) {
                "idn" -> "IDN Live"
                "youtube" -> "YouTube"
                else -> "SHOWROOM"
            }
            val since = live.startedAt?.let { " \u00b7 " + stringResource(R.string.wk_started, Clock.format(it)) }.orEmpty()
            Text(platform + since, style = Ts.secondary, color = Au.colors.muted)
        }
        Icon(AuIcons.ChevronRight, null, tint = Au.colors.muted, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun ShowCard(show: JktShow) {
    var open by rememberSaveable(show.id) { mutableStateOf(false) }
    Column(
        Modifier.fillMaxWidth().padding(top = 12.dp).clip(CardShape).background(Au.colors.surface).clickable(role = Role.Button) { open = !open },
    ) {
        show.banner?.let {
            AsyncImage(it, null, Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Au.colors.surfaceHigh), contentScale = ContentScale.Crop)
        }
        Column(Modifier.padding(16.dp)) {
            Text(show.title, style = Ts.section, color = Au.colors.text)
            Text(DayTime.format(show.start), style = Ts.secondary, color = Au.colors.muted)
            Text(countdown(show), style = Ts.chip, color = Au.colors.accent, modifier = Modifier.padding(top = 6.dp))
            if (show.memberCount > 0) {
                Text(stringResource(R.string.wk_lineup, show.memberCount), style = Ts.secondary, color = Au.colors.text, modifier = Modifier.padding(top = 6.dp))
            }
            if (open && show.members.isNotEmpty()) {
                Text(show.members.joinToString(", "), style = Ts.secondary, color = Au.colors.muted, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
private fun countdown(show: JktShow): String {
    val left = Duration.between(Instant.now(), show.start)
    return when {
        left.isNegative || left.isZero -> stringResource(R.string.wk_on_air)
        left.toDays() > 0 -> stringResource(R.string.wk_days_left, left.toDays().toInt())
        left.toHours() > 0 -> stringResource(R.string.wk_hours_left, left.toHours().toInt())
        else -> stringResource(R.string.wk_soon)
    }
}

@Composable
private fun MemberCard(member: JktMember, modifier: Modifier, onOpen: () -> Unit) {
    Column(modifier.clip(CardShape).background(Au.colors.surface).clickable(role = Role.Button, onClick = onOpen).padding(8.dp)) {
        AsyncImage(member.image, null, Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(14.dp)).background(Au.colors.surfaceHigh), contentScale = ContentScale.Crop)
        Text(member.name, style = Ts.navLabel, color = Au.colors.text, maxLines = 2, minLines = 2, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
    }
}

@Composable
private fun Waiting(failed: Boolean, onRetry: () -> Unit) {
    Empty(stringResource(if (failed) R.string.wk_failed else R.string.wk_loading))
    if (failed) Retry(onRetry)
}

@Composable
private fun Retry(onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) {
        TextButton(onClick) { Text(stringResource(R.string.wk_retry), color = Au.colors.accent) }
    }
}

/** Search, library, recognition and random play, at the top of the Lagu tab. */
@Composable
fun SongsShortcuts(onSearch: () -> Unit, onLibrary: () -> Unit, onRecognize: () -> Unit, onShuffle: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        QuickTile(AuIcons.tab(1, false), stringResource(R.string.look_tab_search), Modifier.weight(1f), onSearch)
        QuickTile(AuIcons.tab(2, false), stringResource(R.string.look_tab_library), Modifier.weight(1f), onLibrary)
        QuickTile(AuIcons.Mic, stringResource(R.string.wk_recognize), Modifier.weight(1f), onRecognize)
        QuickTile(AuIcons.Shuffle, stringResource(R.string.wk_shuffle), Modifier.weight(1f), onShuffle)
    }
}

@Composable
private fun Page(scope: ScreenScope, tab: Int, extraBottom: Dp = 0.dp, content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    val list = rememberLazyListState()
    OnTabReselected(tab) { list.animateScrollToItem(0) }
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    LazyColumn(
        state = list,
        modifier = Modifier.fillMaxSize(),
        contentPadding =
            PaddingValues(start = 20.dp, end = 20.dp, top = top + 8.dp, bottom = scope.bottomPadding.calculateBottomPadding() + 16.dp + extraBottom),
        content = content,
    )
}

@Composable
private fun PageTitle(text: String) {
    Text(text, style = Ts.largeTitle, color = Au.colors.text, modifier = Modifier.padding(top = 8.dp, bottom = 12.dp))
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = Ts.section, color = Au.colors.text, modifier = Modifier.padding(top = 24.dp, bottom = 10.dp))
}

/** The ticket card of the next theatre show, with a notch on each side of the dashed tear line. */
@Composable
private fun NextShowTicket(show: JktShow?, loaded: Boolean, failed: Boolean, onOpen: () -> Unit) {
    val page = Au.colors.background
    Box(Modifier.fillMaxWidth().clip(CardShape)) {
    show?.banner?.let {
        AsyncImage(it, null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
    }
    Column(
        Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    // a picture shows through a dark veil, so the words stay readable
                    if (show?.banner != null) listOf(Color(0xF01C0B3D), Color(0xB34A1C7A), Color(0x808A2A8E))
                    else listOf(Color(0xFF1C0B3D), Color(0xFF4A1C7A), Color(0xFF8A2A8E)),
                ),
            )
            .drawBehind {
                // two soft stage lights, until the show brings its own picture
                drawRect(Brush.radialGradient(listOf(Color(0x66FF8FC4), Color.Transparent), center = Offset(size.width * 0.82f, 0f), radius = size.width * 0.55f))
                drawRect(Brush.radialGradient(listOf(Color(0x558C6CFF), Color.Transparent), center = Offset(size.width * 0.45f, 0f), radius = size.width * 0.45f))
            }
            .clickable(role = Role.Button, onClick = onOpen)
            .padding(vertical = 16.dp),
    ) {
        Text(
            stringResource(R.string.wk_badge_theatre),
            style = Ts.navLabel,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 18.dp).clip(CapsuleShape).background(Color(0xFFD50B62)).padding(horizontal = 12.dp, vertical = 5.dp),
        )
        Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 30.dp)) {
            Text(if (show == null) stringResource(R.string.wk_next_show) else DayTime.format(show.start), style = Ts.secondary, color = Color.White.copy(alpha = 0.86f))
            val headline = show?.title ?: stringResource(
                if (loaded) R.string.wk_theatre_none else if (failed) R.string.wk_failed else R.string.wk_loading,
            )
            Text(headline, style = Ts.pageTitle, color = Color.White, modifier = Modifier.padding(top = 2.dp))
            if (show != null) Text(countdown(show), style = Ts.chip, color = Color.White, modifier = Modifier.padding(top = 4.dp))
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(width = 10.dp, height = 20.dp).clip(RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp)).background(page))
            Box(
                Modifier.weight(1f).padding(horizontal = 8.dp).height(1.dp).drawBehind {
                    drawLine(
                        Color.White.copy(alpha = 0.45f),
                        Offset(0f, size.height / 2),
                        Offset(size.width, size.height / 2),
                        strokeWidth = size.height,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())),
                    )
                },
            )
            Box(Modifier.size(width = 10.dp, height = 20.dp).clip(RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp)).background(page))
        }
        Row(Modifier.padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.wk_see_theatre), style = Ts.chip, color = Color(0xFFFF9CC6))
            Icon(AuIcons.ChevronRight, null, tint = Color(0xFFFF9CC6), modifier = Modifier.size(18.dp))
        }
    }
    }
}


@Composable
private fun QuickTile(icon: ImageVector, label: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .height(86.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Au.colors.surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, null, tint = Au.colors.accent, modifier = Modifier.size(24.dp))
        Text(label, style = Ts.navLabel, color = Au.colors.text, textAlign = TextAlign.Center, maxLines = 2, modifier = Modifier.padding(top = 6.dp))
    }
}

@Composable
private fun Segments(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        labels.forEachIndexed { i, label ->
            val on = i == selected
            Box(
                Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(CapsuleShape)
                    .background(if (on) Au.colors.accent else Au.colors.surface)
                    .clickable(role = Role.Tab) { onSelect(i) },
                contentAlignment = Alignment.Center,
            ) {
                Text(label, style = Ts.chip, color = if (on) Au.colors.onAccent else Au.colors.text, maxLines = 1)
            }
        }
    }
}

@Composable
private fun Empty(text: String) {
    Column(
        Modifier.fillMaxWidth().padding(top = 16.dp).clip(CardShape).background(Au.colors.surface).padding(horizontal = 24.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text, style = Ts.secondary, color = Au.colors.muted, textAlign = TextAlign.Center)
        Spacer(Modifier.height(2.dp))
    }
}
