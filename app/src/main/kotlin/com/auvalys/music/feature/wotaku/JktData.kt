package com.auvalys.music.feature.wotaku

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/* Live, theatre and member data. It comes from WOTAKU's own server, which holds the JKT48Connect key. */

private const val SERVER = "https://wotaku-api.vercel.app/api/"

/** [stream] is what the app may play itself; [page] is the broadcast on its own platform. */
data class JktLive(
    val name: String,
    val image: String?,
    val platform: String,
    val startedAt: Instant?,
    val stream: String?,
    val page: String?,
    val isGroup: Boolean,
)

data class JktShow(
    val id: String,
    val title: String,
    val start: Instant,
    val end: Instant?,
    val banner: String?,
    val memberCount: Int,
    val members: List<String>,
)

data class JktMember(val name: String, val nicknames: List<String>, val image: String?)

/** One list from the server. It keeps the last good answer, so a failed refresh does not empty the screen. */
class Feed<T>(private val path: String, private val freshMs: Long, private val parse: (JSONObject) -> List<T>) {
    var items by mutableStateOf<List<T>?>(null)
        private set
    var failed by mutableStateOf(false)
        private set
    private var loading = false
    private var loadedAt = 0L

    suspend fun load(force: Boolean = false) {
        if (loading) return
        if (!force && items != null && System.currentTimeMillis() - loadedAt < freshMs) return
        loading = true
        failed = false
        try {
            items = withContext(Dispatchers.IO) { parse(get(path)) }
            loadedAt = System.currentTimeMillis()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            failed = true
        } finally {
            loading = false
        }
    }

    private fun get(path: String): JSONObject {
        val connection = URL(SERVER + path).openConnection() as HttpURLConnection
        connection.connectTimeout = 10_000
        connection.readTimeout = 15_000
        try {
            check(connection.responseCode == 200) { "HTTP ${connection.responseCode}" }
            return JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        } finally {
            connection.disconnect()
        }
    }
}

object JktData {
    val live = Feed("live", 60_000L) { parseLive(it.getJSONArray("data")) }
    val shows = Feed("theater", 15 * 60_000L) { parseShows(it.getJSONObject("data").getJSONArray("theater")) }
    val members = Feed("member", 60 * 60_000L) { parseMembers(it.getJSONArray("data")) }

    /** Shows that have not ended yet, the nearest first. */
    fun upcoming(all: List<JktShow>, now: Instant = Instant.now()): List<JktShow> =
        all.filter { (it.end ?: it.start.plusSeconds(3 * 3600)).isAfter(now) }.sortedBy { it.start }

    private fun JSONArray.objects(): List<JSONObject> = (0 until length()).mapNotNull { optJSONObject(it) }

    private fun JSONObject.text(key: String): String? =
        if (isNull(key)) null else optString(key).takeIf { it.isNotBlank() }

    private fun time(value: String?): Instant? = value?.let { runCatching { Instant.parse(it) }.getOrNull() }

    private fun parseLive(list: JSONArray): List<JktLive> = list.objects().mapNotNull { o ->
        val name = o.text("name") ?: return@mapNotNull null
        val stream = o.optJSONArray("streaming_url_list")?.objects()?.firstNotNullOfOrNull { it.text("url") }
        val platform = o.text("type").orEmpty().lowercase()
        val isGroup = o.optBoolean("is_group", false)
        val key = o.text("url_key")
        val slug = o.text("slug")
        val page = when {
            platform == "youtube" -> stream?.takeIf { "youtu" in it } ?: "https://www.youtube.com/@JKT48"
            platform == "showroom" && key != null -> "https://www.showroom-live.com/r/$key"
            platform == "idn" && key != null -> "https://www.idn.app/$key" + if (slug != null) "/live/$slug" else ""
            else -> null
        }
        // group broadcasts are the theatre shows, which are ticketed: those open on the platform that sells them
        val own = stream?.takeIf { platform != "youtube" }
        JktLive(name, o.text("img_alt") ?: o.text("img"), platform, time(o.text("started_at")), own, page, isGroup)
    }

    private fun parseShows(list: JSONArray): List<JktShow> = list.objects().mapNotNull { o ->
        val title = o.text("title") ?: return@mapNotNull null
        val start = time(o.text("start_date") ?: o.text("date")) ?: return@mapNotNull null
        val design = o.optJSONObject("schedule_designs")?.optJSONObject("jkt48connect")?.optJSONObject("banner")
        val members = o.optJSONArray("members")?.objects()?.mapNotNull { it.text("name") }.orEmpty()
        JktShow(
            id = o.text("id") ?: title + start,
            title = title,
            start = start,
            end = time(o.text("end_date")),
            banner = design?.takeIf { it.text("status") == "ready" }?.text("url"),
            memberCount = o.optInt("member_count", members.size),
            members = members,
        )
    }

    private fun parseMembers(list: JSONArray): List<JktMember> = list.objects()
        .mapNotNull { o ->
            val name = o.text("name") ?: return@mapNotNull null
            val nicknames = o.optJSONArray("nicknames")?.let { a -> (0 until a.length()).map { a.optString(it) } }.orEmpty()
            JktMember(name, nicknames.filter { it.isNotBlank() }, o.text("img") ?: o.text("img_alt"))
        }
        .sortedBy { it.name }
}
