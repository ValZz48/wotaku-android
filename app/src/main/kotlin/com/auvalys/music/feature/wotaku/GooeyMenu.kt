package com.auvalys.music.feature.wotaku

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.auvalys.music.R
import com.auvalys.music.ui.components.Ts
import com.auvalys.music.ui.icons.AuIcons
import com.auvalys.music.ui.theme.Au
import com.auvalys.music.ui.theme.CapsuleShape
import kotlin.math.roundToInt

class MenuAction(val icon: ImageVector, val label: String, val onClick: () -> Unit)

private val Size = 56.dp
private val Step = 68.dp

/**
 * The "+" button: its actions pull out of it like drops of one liquid. The circles are drawn in their own blurred and
 * thresholded layer (Android 12 and newer; older phones show plain circles), the icons and labels stay sharp above it.
 */
@Composable
fun GooeyMenu(actions: List<MenuAction>, bottom: Dp) {
    var expanded by remember { mutableStateOf(false) }
    val progress by animateFloatAsState(if (expanded) 1f else 0f, spring(dampingRatio = 0.72f, stiffness = 260f), label = "goo")
    val step = with(LocalDensity.current) { Step.toPx() }
    val blur = with(LocalDensity.current) { 9.dp.toPx() }
    val effect = remember(blur) { gooEffect(blur) }
    val accent = Au.colors.accent
    val onAccent = Au.colors.onAccent
    fun lift(i: Int) = IntOffset(0, -(step * (i + 1) * progress).roundToInt())

    BackHandler(enabled = expanded) { expanded = false }
    Box(Modifier.fillMaxSize()) {
        if (expanded) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Au.colors.scrim.copy(alpha = 0.25f))
                    .clickable(remember { MutableInteractionSource() }, indication = null, onClickLabel = stringResource(R.string.wk_menu_close)) { expanded = false },
            )
        }
        // the liquid: circles only, with room around them for the blur
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 4.dp, bottom = bottom - 16.dp)
                .width(Size + 32.dp)
                .height(Size + Step * actions.size + 32.dp)
                .graphicsLayer { renderEffect = effect },
        ) {
            val at = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp)
            actions.indices.forEach { i -> Box(at.offset { lift(i) }.size(Size - 6.dp).clip(CircleShape).background(accent)) }
            Box(at.size(Size).clip(CircleShape).background(accent))
        }
        val base = Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = bottom)
        actions.forEachIndexed { i, action ->
            if (progress > 0.05f) {
                val run = {
                    expanded = false
                    action.onClick()
                }
                Box(
                    base.offset { lift(i) }.size(Size).clip(CircleShape).clickable(enabled = expanded, role = Role.Button, onClick = run),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(action.icon, action.label, tint = onAccent, modifier = Modifier.size(22.dp).graphicsLayer { alpha = progress.coerceIn(0f, 1f) })
                }
                Text(
                    action.label,
                    style = Ts.chip,
                    color = Au.colors.text,
                    modifier =
                        Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 20.dp + Size + 12.dp, bottom = bottom + 9.dp)
                            .offset { lift(i) }
                            .graphicsLayer { alpha = progress.coerceIn(0f, 1f) }
                            .clip(CapsuleShape)
                            .background(Au.colors.surface)
                            .clickable(enabled = expanded, onClick = run)
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                )
            }
        }
        Box(
            base.size(Size).clip(CircleShape).clickable(role = Role.Button) { expanded = !expanded },
            contentAlignment = Alignment.Center,
        ) {
            Icon(AuIcons.Add, stringResource(if (expanded) R.string.wk_menu_close else R.string.wk_menu), tint = onAccent, modifier = Modifier.size(28.dp).rotate(135f * progress))
        }
    }
}

/** Blur, then a steep alpha threshold: circles that come close join with a neck between them. */
private fun gooEffect(radius: Float): RenderEffect? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    val blur = android.graphics.RenderEffect.createBlurEffect(radius, radius, android.graphics.Shader.TileMode.DECAL)
    val threshold =
        android.graphics.ColorMatrix(
            floatArrayOf(
                1f, 0f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f, 0f,
                0f, 0f, 1f, 0f, 0f,
                0f, 0f, 0f, 24f, -2800f,
            ),
        )
    return android.graphics.RenderEffect
        .createColorFilterEffect(android.graphics.ColorMatrixColorFilter(threshold), blur)
        .asComposeRenderEffect()
}
