package com.auvalys.music.ui.nav

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import com.auvalys.music.ui.icons.AuIcons

/** The icons of the five tabs: house, notes and person from the app's set; broadcast and group drawn here. */
internal object TabIcons {
    fun of(tab: Int, selected: Boolean): ImageVector =
        when (tab) {
            Navigator.TAB_LIVE -> if (selected) liveSelected else live
            Navigator.TAB_SONGS -> AuIcons.tab(2, selected)
            Navigator.TAB_MEMBER -> if (selected) membersSelected else members
            Navigator.TAB_PROFILE -> AuIcons.tab(3, selected)
            else -> AuIcons.tab(0, selected)
        }

    private const val DOT = "M12 9.6a2.4 2.4 0 1 0 0 4.8a2.4 2.4 0 1 0 0-4.8Z"
    private const val WAVES =
        "M8.1 8.1a5.5 5.5 0 0 0 0 7.8M15.9 8.1a5.5 5.5 0 0 1 0 7.8M5.3 5.3a9.5 9.5 0 0 0 0 13.4M18.7 5.3a9.5 9.5 0 0 1 0 13.4"
    private const val FRONT_HEAD = "M9.2 4.9a3.4 3.4 0 1 0 0 6.8a3.4 3.4 0 1 0 0-6.8Z"
    private const val FRONT_BODY = "M2.9 19.6c0-3.4 2.8-5.5 6.3-5.5s6.3 2.1 6.3 5.5Z"
    private const val BACK = "M15.8 5.2a3 3 0 0 1 0 5.8M18.1 14.5c1.9 0.8 3.1 2.6 3.1 5.1"

    private val live by lazy { icon("Live", stroked = listOf(WAVES), filled = listOf(DOT), width = 1.6f) }
    private val liveSelected by lazy { icon("LiveSelected", stroked = listOf(WAVES), filled = listOf(DOT), width = 2.2f) }
    private val members by lazy { icon("Members", stroked = listOf(FRONT_HEAD, FRONT_BODY, BACK), filled = emptyList(), width = 1.6f) }
    private val membersSelected by lazy { icon("MembersSelected", stroked = listOf(BACK), filled = listOf(FRONT_HEAD, FRONT_BODY), width = 2.1f) }

    /** Beranda's shortcuts to the theatre schedule and the replays. */
    val calendar by lazy {
        icon("Calendar", stroked = listOf("M7 5h10a3.5 3.5 0 0 1 3.5 3.5V17a3.5 3.5 0 0 1-3.5 3.5H7A3.5 3.5 0 0 1 3.5 17V8.5A3.5 3.5 0 0 1 7 5Z", "M3.5 10h17M8 3v4M16 3v4"), filled = emptyList(), width = 1.6f)
    }
    val clock by lazy {
        icon("Clock", stroked = listOf("M12 3.5a8.5 8.5 0 1 0 0 17a8.5 8.5 0 1 0 0-17Z", "M12 7.5V12l3 2"), filled = emptyList(), width = 1.6f)
    }

    private fun icon(name: String, stroked: List<String>, filled: List<String>, width: Float): ImageVector {
        val builder = ImageVector.Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        for (data in filled) builder.addPath(PathParser().parsePathString(data).toNodes(), fill = SolidColor(Color.Black))
        for (data in stroked) {
            builder.addPath(
                PathParser().parsePathString(data).toNodes(),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = width,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
        return builder.build()
    }
}
