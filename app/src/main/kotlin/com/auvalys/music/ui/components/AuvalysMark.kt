package com.auvalys.music.ui.components

import android.content.res.Resources
import android.graphics.BitmapFactory
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.auvalys.music.R
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.cos
import kotlin.math.roundToInt

/**
 * The WOTAKU mark: the owner's own logo picture (res/drawable-nodpi/wotaku_mark.png), drawn as it is. The type keeps the
 * upstream name so that its callers stay unchanged.
 */
object AuvalysMark {
    /** The mark's box on a 512 grid, in the picture's proportions (632 x 414). */
    const val BOX_W = 420f
    const val BOX_H = BOX_W * 414f / 632f

    /**
     * How to draw the mark: [full] keeps the picture's own colours, otherwise it is a silhouette in [color].
     * [bars] is kept for callers of the upstream app and is not used.
     */
    class Look(val color: Color, val bars: Color = color, val full: Boolean = false)

    /** The mark for a page: the logo in its own colours, on light and dark alike. */
    fun forPage(dark: Boolean): Look = Look(if (dark) Color.White else Color(0xFF231A52), full = true)

    /**
     * Three values for a loader at [phase] 0..1, each between [low] and 1 on a sine a third of a period apart. The
     * mark breathes with the first one.
     */
    fun levels(phase: Float, low: Float, out: FloatArray = FloatArray(3)): FloatArray {
        for (i in 0..2) {
            val t = phase - i / 3f
            val w = 0.5f - 0.5f * cos(2f * Math.PI.toFloat() * t)
            out[i] = low + (1f - low) * w
        }
        return out
    }
}

/** The logo pictures, decoded once. [init] is called from the Application; before that nothing is drawn. */
object BrandArt {
    @Volatile private var resources: Resources? = null

    private val cache = ConcurrentHashMap<Int, ImageBitmap>()

    fun init(res: Resources) {
        resources = res
    }

    fun get(id: Int): ImageBitmap? {
        cache[id]?.let { return it }
        val res = resources ?: return null
        // the picture's own pixels, not scaled for the screen's density
        val options = BitmapFactory.Options().apply { inScaled = false }
        val bitmap = runCatching { BitmapFactory.decodeResource(res, id, options) }.getOrNull() ?: return null
        return bitmap.asImageBitmap().also { cache[id] = it }
    }
}

/**
 * Draws the mark with its middle at [centre], [scale] px per grid unit. [arc] 0..1 is how far it has appeared (it fades
 * and grows in); [bars] makes it breathe (only the first value is used); [alpha] the whole mark.
 */
fun DrawScope.drawAuvalysMark(
    look: AuvalysMark.Look,
    scale: Float = size.minDimension / 512f,
    centre: Offset = center,
    arc: Float = 1f,
    bars: FloatArray? = null,
    alpha: Float = 1f,
) {
    val a = arc.coerceIn(0f, 1f)
    val alphaNow = (alpha * a).coerceIn(0f, 1f)
    if (alphaNow <= 0f) return
    val image = BrandArt.get(R.drawable.wotaku_mark) ?: return
    val breath = 0.75f + 0.25f * (bars?.getOrNull(0) ?: 1f).coerceIn(0f, 1.1f)
    val width = AuvalysMark.BOX_W * scale * breath * (0.82f + 0.18f * a)
    val height = width * image.height / image.width
    drawImage(
        image,
        dstOffset = IntOffset((centre.x - width / 2f).roundToInt(), (centre.y - height / 2f).roundToInt()),
        dstSize = IntSize(width.roundToInt(), height.roundToInt()),
        alpha = alphaNow,
        colorFilter = if (look.full) null else ColorFilter.tint(look.color),
        filterQuality = FilterQuality.High,
    )
}

/**
 * The app tile (the launcher icon as one picture) in the smaller square of the scope, centred. [clip] false fills the
 * whole square (for places that cut their own shape).
 */
fun DrawScope.drawAuvalysTile(clip: Boolean = true) {
    val side = size.minDimension.roundToInt()
    val offset = IntOffset(((size.width - side) / 2f).roundToInt(), ((size.height - side) / 2f).roundToInt())
    if (clip) {
        val tile = BrandArt.get(R.drawable.brand_tile) ?: return
        drawImage(tile, dstOffset = offset, dstSize = IntSize(side, side), filterQuality = FilterQuality.High)
    } else {
        // the launcher's background layer: the square tile is its middle two thirds
        val layer = BrandArt.get(R.drawable.ic_launcher_background) ?: return
        val inner = layer.width * 2 / 3
        val pad = (layer.width - inner) / 2
        drawImage(layer, srcOffset = IntOffset(pad, pad), srcSize = IntSize(inner, inner), dstOffset = offset, dstSize = IntSize(side, side), filterQuality = FilterQuality.High)
    }
}
