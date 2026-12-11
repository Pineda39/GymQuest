package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HeroProfile
import com.example.game.EnemyDefinition
import com.example.game.GameData
import com.example.game.HeroCombatStats
import com.example.ui.components.EnemyPixelSprite
import com.example.ui.theme.SolariaAsh
import com.example.ui.theme.SolariaBasalt
import com.example.ui.theme.SolariaBorder
import com.example.ui.theme.SolariaCrimson
import com.example.ui.theme.SolariaEmerald
import com.example.ui.theme.SolariaGold
import com.example.ui.theme.SolariaGoldLight
import com.example.ui.theme.SolariaObsidian
import com.example.ui.theme.SolariaOnGold
import com.example.ui.theme.SolariaParchment
import com.example.ui.theme.SolariaSlate
import com.example.ui.theme.SolariaStagger
import com.example.ui.theme.SolariaTerracotta

@Composable
fun AdventureScreen(
    profile: HeroProfile,
    stats: HeroCombatStats,
    isBusy: Boolean,
    onFightEnemy: (EnemyDefinition) -> Unit,
    onGoToTraining: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val defeatedSet = profile.defeatedEnemyIds.toSet()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SolariaObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Box(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_solaria_banner),
                    contentDescription = "Tierras de Solaria",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.15f),
                                    SolariaObsidian.copy(alpha = 0.88f),
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                ) {
                    Text(
                        text = "TIERRAS DE SOLARIA · ACTO I",
                        style = MaterialTheme.typography.labelSmall,
                        color = SolariaGoldLight,
                    )
                    Text(
                        text = "Senda de los Guardianes",
                        style = MaterialTheme.typography.headlineLarge,
                        color = SolariaParchment,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatBadge(
                            icon = Icons.Filled.Bolt,
                            text = "${profile.actionCharges}/${profile.maxCharges} Cargas",
                            tint = if (profile.actionCharges > 0L) SolariaGold else SolariaCrimson,
                        )
                        StatBadge(
                            icon = Icons.Filled.MonetizationOn,
                            text = "${profile.gold} Oro",
                            tint = SolariaGoldLight,
                        )
                        StatBadge(
                            icon = Icons.Filled.Shield,
                            text = "Nv.${profile.level} · ${stats.maxHp} HP",
                            tint = SolariaEmerald,
                        )
                    }
                }
            }
        }

        if (profile.actionCharges <= 0L) {
            item {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SolariaTerracotta.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, SolariaTerracotta.copy(alpha = 0.55f)),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sin cargas de acción",
                                style = MaterialTheme.typography.titleSmall,
                                color = SolariaParchment,
                            )
                            Text(
                                text = "Completa una sesión real en Entreno para ganar +1 carga.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SolariaAsh,
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        OutlinedButton(
                            onClick = onGoToTraining,
                            border = BorderStroke(1.dp, SolariaGold),
                            modifier = Modifier.testTag("go_training_cta"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FitnessCenter,
                                contentDescription = null,
                                tint = SolariaGold,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Entrenar", color = SolariaGold)
                        }
                    }
                }
            }
        }

        itemsIndexed(GameData.enemies, key = { _, enemy -> enemy.id.key }) { index, enemy ->
            val isDefeated = defeatedSet.contains(enemy.id.key)
            val isUnlocked = index == 0 || defeatedSet.contains(GameData.enemies[index - 1].id.key)

            EnemyEncounterCard(
                enemy = enemy,
                isUnlocked = isUnlocked,
                isDefeated = isDefeated,
                hasCharge = profile.actionCharges >= 1L,
                isBusy = isBusy,
                onFight = { onFightEnemy(enemy) },
            )
        }
    }
}

@Composable
private fun StatBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color,
) {
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = SolariaBasalt.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = SolariaParchment,
            )
        }
    }
}

@Composable
private fun EnemyEncounterCard(
    enemy: EnemyDefinition,
    isUnlocked: Boolean,
    isDefeated: Boolean,
    hasCharge: Boolean,
    isBusy: Boolean,
    onFight: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (isUnlocked) SolariaBasalt else SolariaBasalt.copy(alpha = 0.55f),
        border = BorderStroke(
            width = 1.dp,
            color = when {
                isDefeated -> SolariaEmerald.copy(alpha = 0.45f)
                isUnlocked -> SolariaGold.copy(alpha = 0.45f)
                else -> SolariaBorder.copy(alpha = 0.4f)
            },
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SolariaSlate),
                    contentAlignment = Alignment.Center,
                ) {
                    EnemyPixelSprite(
                        enemyId = enemy.id,
                        size = 56.dp,
                        animateIdle = isUnlocked,
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "NV.${enemy.level}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SolariaGold,
                        )
                        if (isDefeated) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Derrotado",
                                tint = SolariaEmerald,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "VENCIDO",
                                style = MaterialTheme.typography.labelSmall,
                                color = SolariaEmerald,
                            )
                        } else if (!isUnlocked) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Bloqueado",
                                tint = SolariaAsh,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "BLOQUEADO",
                                style = MaterialTheme.typography.labelSmall,
                                color = SolariaAsh,
                            )
                        }
                    }

                    Text(
                        text = enemy.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = SolariaParchment,
                    )
                    Text(
                        text = enemy.title,
                        style = MaterialTheme.typography.bodySmall,
                        color = SolariaAsh,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = enemy.lore,
                style = MaterialTheme.typography.bodySmall,
                color = SolariaAsh,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MiniStatChip("HP ${enemy.maxHp}", SolariaCrimson, Modifier.weight(1f))
                MiniStatChip("DEF ${enemy.defense}", SolariaAsh, Modifier.weight(1f))
                MiniStatChip("EQ ${enemy.baseBalance}", SolariaStagger, Modifier.weight(1f))
                MiniStatChip("ATK ${enemy.basicAttack}/${enemy.heavyAttack}", SolariaTerracotta, Modifier.weight(1.2f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (isDefeated) {
                        "Práctica (recompensa 1ª victoria ya cobrada)"
                    } else {
                        "1ª victoria: +${enemy.xpReward} XP · +${enemy.goldReward} oro"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isDefeated) SolariaAsh else SolariaGoldLight,
                    modifier = Modifier.weight(1f),
                )

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onFight,
                    enabled = isUnlocked && hasCharge && !isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDefeated) SolariaSlate else SolariaGold,
                        contentColor = if (isDefeated) SolariaParchment else SolariaOnGold,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("fight_${enemy.id.key}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.SportsKabaddi,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isDefeated) "Practicar" else "Luchar",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniStatChip(
    text: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = SolariaSlate,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
    ) {
        Box(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = SolariaParchment,
            )
        }
    }
}
