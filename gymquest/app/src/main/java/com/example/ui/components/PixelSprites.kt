package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.EnemyId

/**
 * Renders crisp 16x16 2D pixel art sprites using Compose Canvas so every Solaria monster
 * shares a cohesive retro RPG aesthetic with idle breathing and stagger shake animation.
 */
@Composable
fun EnemyPixelSprite(
    enemyId: EnemyId,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    animateIdle: Boolean = true,
    isStaggered: Boolean = false,
) {
    val transition = rememberInfiniteTransition(label = "enemy_idle")
    val bobOffset by transition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isStaggered) 180 else 950),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bob",
    )

    val grid = when (enemyId) {
        EnemyId.GOBLIN_RAIDER -> GOBLIN_GRID
        EnemyId.CORRUPTED_WOLF -> WOLF_GRID
        EnemyId.FALLEN_GUARD -> GUARD_GRID
        EnemyId.CURSED_MUSHROOM -> MUSHROOM_GRID
        EnemyId.LESSER_GOLEM -> GOLEM_GRID
    }

    val palette = when (enemyId) {
        EnemyId.GOBLIN_RAIDER -> GOBLIN_PALETTE
        EnemyId.CORRUPTED_WOLF -> WOLF_PALETTE
        EnemyId.FALLEN_GUARD -> GUARD_PALETTE
        EnemyId.CURSED_MUSHROOM -> MUSHROOM_PALETTE
        EnemyId.LESSER_GOLEM -> GOLEM_PALETTE
    }

    val xShift = if (isStaggered) bobOffset else 0f
    val yShift = if (animateIdle && !isStaggered) bobOffset else 0f

    Canvas(
        modifier = modifier
            .size(size)
            .offset(x = xShift.dp, y = yShift.dp)
    ) {
        val rows = grid.size
        val cols = grid.first().length
        val cellW = this.size.width / cols
        val cellH = this.size.height / rows

        for (r in 0 until rows) {
            val rowStr = grid[r]
            for (c in 0 until cols) {
                val ch = rowStr[c]
                if (ch == '.') continue
                val color = palette[ch] ?: continue
                drawRect(
                    color = color,
                    topLeft = Offset(c * cellW, r * cellH),
                    size = Size(cellW + 0.5f, cellH + 0.5f),
                )
            }
        }
    }
}

private val GOBLIN_PALETTE = mapOf(
    'K' to Color(0xFF1A1412),
    'G' to Color(0xFF4F9D4A),
    'g' to Color(0xFF2F6B2D),
    'E' to Color(0xFFFFD147),
    'L' to Color(0xFF8C5A32),
    'l' to Color(0xFF5C381D),
    'S' to Color(0xFFB8C4CE),
    's' to Color(0xFF6B7785),
    'R' to Color(0xFFD94343),
)

private val GOBLIN_GRID = listOf(
    "......KKKK......",
    "....KKLLLLKK....",
    "...KLLGGGGLLK...",
    "..KLGGGGGGGGLK..",
    ".KGGGEKGGKEGGGK.",
    "..KGGGGGGGGGGK..",
    "...KGGKKKKGGK...",
    "....KKLLLLKK..KK",
    "...KLLLLLLLLK.KS",
    "..KLLLlRRlLLKKSK",
    "..KGGKLLLLKGGSK.",
    "...KK.KLLK.KKK..",
    ".....KLLKLLK....",
    ".....KllKKllK...",
    "....KLLK..KLLK..",
    "....KKK....KKK..",
)

private val WOLF_PALETTE = mapOf(
    'K' to Color(0xFF1A1412),
    'P' to Color(0xFF5B4B6B),
    'p' to Color(0xFF392D45),
    'D' to Color(0xFF2B2233),
    'R' to Color(0xFFFF4D4D),
    'W' to Color(0xFFE8E2DC),
    'C' to Color(0xFFA855F7),
)

private val WOLF_GRID = listOf(
    "..KK......KK....",
    "..KPK....KPK....",
    "..KPPKKKKPPK....",
    "..KPPPPPPPPK....",
    ".KPRPKPPKPRPK...",
    ".KPPPPPPPPPPK...",
    ".KPPWWWWWWPPK...",
    "..KKPPPPPPKK....",
    "...KPPCCPPPKKK..",
    "..KPPCCCCCCPPPK.",
    "..KPPPPPPPPPPPK.",
    "..KppKPPPPPKppK.",
    "..KPK.KPPPK.KPK.",
    "..KPK..KKK..KPK.",
    "..KWK.......KWK.",
    "..KKK.......KKK.",
)

private val GUARD_PALETTE = mapOf(
    'K' to Color(0xFF1A1412),
    'A' to Color(0xFF94A3B8),
    'a' to Color(0xFF475569),
    'G' to Color(0xFFE6A832),
    'R' to Color(0xFFB91C1C),
    'C' to Color(0xFF38BDF8),
    'D' to Color(0xFF1E293B),
)

private val GUARD_GRID = listOf(
    ".....KKKKKK.....",
    "....KAAAGGGK....",
    "...KAAAAAAAAK...",
    "...KAADDDDAAK...",
    "...KADCKKCDAAK..",
    "....KAAAAAAK....",
    "..KKKRRRRRRKKK..",
    ".KAAARRRRRRAAAK.",
    ".KAaAKGGGGKAaAK.",
    ".KAAKAAAAAAKAAK.",
    ".KGK.KAAAAK.KSK.",
    ".KGK.KaaaaK.KSK.",
    "..K..KAAKAAK.K..",
    ".....KaaKaaK....",
    "....KAAK.KAAK...",
    "....KKK...KKK...",
)

private val MUSHROOM_PALETTE = mapOf(
    'K' to Color(0xFF1A1412),
    'M' to Color(0xFF8B2FC9),
    'm' to Color(0xFF581C87),
    'S' to Color(0xFFFDE047),
    'B' to Color(0xFFE7DFD5),
    'b' to Color(0xFFC4B6A6),
    'E' to Color(0xFFEF4444),
    'G' to Color(0xFF4ADE80),
)

private val MUSHROOM_GRID = listOf(
    "....KKKKKKKK....",
    "..KKMMMMMMMMKK..",
    ".KMMSSMMMMSSMMK.",
    "KMMMMMMSSMMMMMMK",
    "KMSSMMMMMMMMSSMK",
    "KmmmMMMMMMMMmmmK",
    ".KKKKKKKKKKKKKK.",
    "...KBBBBBBBBK...",
    "...KBEBBBBBEK...",
    "...KBBBBBBBBK...",
    "..KGGbBBBBbGGK..",
    "..KGGGbbbbGGGK..",
    "...KKBBBBBBKK...",
    "....KBBKKBBK....",
    "....KbbKKbbK....",
    "....KKK..KKK....",
)

private val GOLEM_PALETTE = mapOf(
    'K' to Color(0xFF1A1412),
    'T' to Color(0xFF9C8977),
    't' to Color(0xFF6E5E4F),
    'D' to Color(0xFF473B31),
    'O' to Color(0xFFF59E0B),
    'Y' to Color(0xFFFDE68A),
)

private val GOLEM_GRID = listOf(
    "...KKKKKKKKKK...",
    "..KTTTTTTTTTTK..",
    ".KTtTTTTTTTTtTK.",
    ".KTTDDTTTTDDTTK.",
    ".KTTDOKTTKODTTK.",
    "..KTTTTYYTTTTK..",
    "KKKTTTTTTTTTTKKK",
    "KTTTTTOOOOTTTTTK",
    "KTtTTtOYYOtTTtTK",
    "KTTTTTOOOOTTTTTK",
    "KTTKTTTTTTTTKTTK",
    "KDK.KTTTTTTK.KDK",
    ".K..KTTTTTTK..K.",
    "....KttKKttK....",
    "...KTTK..KTTK...",
    "...KKKK..KKKK...",
)
