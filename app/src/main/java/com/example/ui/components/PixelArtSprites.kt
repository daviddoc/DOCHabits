package com.example.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.UniverseCharacter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.ceil

private object SpriteBitmapCache {
    private val cache = LruCache<String, ImageBitmap>(120)

    fun get(path: String): ImageBitmap? = cache.get(path)

    suspend fun load(context: Context, path: String): ImageBitmap? {
        cache.get(path)?.let { return it }
        return withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open(path).use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            }.getOrNull()?.also { bmp ->
                cache.put(path, bmp)
            }
        }
    }
}

/**
 * Renders the crisp 16-bit transparent pixel-art sprite for the selected character at its
 * level-appropriate evolution stage (0..3). During celebration, temporarily showcases the
 * character's Stage 3 (Special) pose with an energetic retro hop.
 */
@Composable
fun PixelCharacterSprite(
    character: UniverseCharacter,
    stage: Int,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    celebrating: Boolean = false,
    animateBounce: Boolean = true,
    locked: Boolean = false
) {
    val context = LocalContext.current
    val effectiveStage = if (celebrating) 3 else stage.coerceIn(0, 3)
    val assetPath = character.spriteAssetPath(effectiveStage)

    var bitmap by remember(assetPath) { mutableStateOf(SpriteBitmapCache.get(assetPath)) }
    LaunchedEffect(assetPath) {
        if (bitmap == null) {
            bitmap = SpriteBitmapCache.load(context, assetPath)
        }
    }

    val bobOffsetDp = if (animateBounce && !locked) {
        val transition = rememberInfiniteTransition(label = "sprite_bob_${character.id}")
        val offsetY by transition.animateFloat(
            initialValue = 0f,
            targetValue = if (celebrating) -7f else -2.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (celebrating) 260 else 750,
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sprite_offset_y"
        )
        offsetY.dp
    } else {
        0.dp
    }

    val lockedFilter = remember(locked) {
        if (locked) {
            ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
        } else {
            null
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .semantics {
                contentDescription = "${character.displayName} (${character.universe.displayName})"
            },
        contentAlignment = Alignment.Center
    ) {
        val img = bitmap
        if (img != null) {
            Image(
                bitmap = img,
                contentDescription = "${character.displayName} fase ${effectiveStage + 1}",
                contentScale = ContentScale.Fit,
                filterQuality = FilterQuality.None,
                colorFilter = lockedFilter,
                modifier = Modifier
                    .size(size)
                    .offset(y = bobOffsetDp)
                    .alpha(if (locked) 0.42f else 1f)
            )
        }
    }
}

/** Crisp 8x8 pixel-art achievement icons for the Hero achievements showcase. */
@Composable
fun PixelAchievementIcon(
    iconKey: String,
    tint: Color,
    unlocked: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    val activeColor = if (unlocked) tint else Color(0xFF475569)
    val accentColor = if (unlocked) Color(0xFFFFFFFF) else Color(0xFF64748B)
    val grid = when (iconKey) {
        "spark" -> listOf(
            "...XX...",
            "...XX...",
            ".X.WW.X.",
            "XXWWWWXX",
            "XXWWWWXX",
            ".X.WW.X.",
            "...XX...",
            "...XX..."
        )
        "compass" -> listOf(
            "..XXXX..",
            ".X....X.",
            "X..WW..X",
            "X.WXXW.X",
            "X.WXXW.X",
            "X..WW..X",
            ".X....X.",
            "..XXXX.."
        )
        "scroll" -> listOf(
            ".XXXXXX.",
            "XWWWWWWX",
            "XWXXXXWX",
            "XWWWWWWX",
            "XWXXXXWX",
            "XWWWWWWX",
            ".XXXXXX.",
            "..XXXX.."
        )
        "flame" -> listOf(
            "...XX...",
            "..XXXX..",
            ".XXWWXX.",
            "XXWWWWXX",
            "XXWWWWXX",
            "XXXWWXXX",
            ".XXXXXX.",
            "..XXXX.."
        )
        "crown" -> listOf(
            "........",
            "X..XX..X",
            "XX.XX.XX",
            "XXXXXXXX",
            "XWXXXXWX",
            "XXXXXXXX",
            ".XXXXXX.",
            "........"
        )
        "trophy" -> listOf(
            ".XXXXXX.",
            "XWWWWWWX",
            "XXXXXXXX",
            ".XXXXXX.",
            "..XXXX..",
            "...XX...",
            "..XXXX..",
            ".XXXXXX."
        )
        "bolt" -> listOf(
            "....XX..",
            "...XX...",
            "..XXX...",
            ".XXXXXX.",
            "..WWXX..",
            "...XX...",
            "..XX....",
            ".XX....."
        )
        else -> listOf(
            "...XX...",
            "...XX...",
            "XXXXXXXX",
            ".XXWWXX.",
            "..XXXX..",
            ".XX..XX.",
            "XX....XX",
            "........"
        )
    }

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = if (unlocked) "Logro desbloqueado" else "Logro bloqueado" }
    ) {
        val rows = grid.size
        val cols = 8
        val pw = this.size.width / cols
        val ph = this.size.height / rows
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val color = when (grid[r][c]) {
                    'X' -> activeColor
                    'W' -> accentColor
                    else -> continue
                }
                drawRect(
                    color = color,
                    topLeft = Offset(c * pw, r * ph),
                    size = Size(ceil(pw) + 0.5f, ceil(ph) + 0.5f)
                )
            }
        }
    }
}
