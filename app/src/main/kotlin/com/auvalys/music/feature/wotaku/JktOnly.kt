package com.auvalys.music.feature.wotaku

import com.auvalys.engine.model.Album
import com.auvalys.engine.model.Artist
import com.auvalys.engine.model.HomePage
import com.auvalys.engine.model.MusicItem
import com.auvalys.engine.model.Playlist
import com.auvalys.engine.model.SearchFilter
import com.auvalys.engine.model.Shelf
import com.auvalys.engine.model.Track

/** WOTAKU plays JKT48 only: what the catalogue shows and what radio or autoplay may add. */
object JktOnly {
    private const val NAME = "JKT48"

    private fun has(text: String?) = text?.contains(NAME, ignoreCase = true) == true

    fun keep(item: MusicItem): Boolean = when (item) {
        is Track -> !item.isEpisode && item.artists.any { has(it.name) }
        is Album -> item.artists.any { has(it.name) }
        is Artist -> has(item.title)
        is Playlist -> !item.isPodcast && has(item.author?.name)
    }

    /** The words sent to search, so the answers are about JKT48 in the first place. */
    fun query(q: String): String = if (has(q)) q else "$NAME $q"

    /** The Songs tab: JKT48 songs, albums and videos instead of YouTube's home feed. */
    suspend fun home(search: suspend (String, SearchFilter) -> List<MusicItem>): HomePage {
        val parts = listOf(
            "Lagu JKT48" to SearchFilter.SONGS,
            "Album JKT48" to SearchFilter.ALBUMS,
            "Video JKT48" to SearchFilter.VIDEOS,
        )
        var failure: Throwable? = null
        val shelves = parts.mapNotNull { (title, filter) ->
            val items = try {
                search(NAME, filter).filter(::keep)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                failure = e
                emptyList()
            }
            if (items.isEmpty()) null else Shelf(title, items)
        }
        failure?.let { if (shelves.isEmpty()) throw it }
        return HomePage(shelves, emptyList(), null)
    }
}
