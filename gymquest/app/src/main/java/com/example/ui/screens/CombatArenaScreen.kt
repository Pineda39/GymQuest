package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BattleRewardResult
import com.example.game.ActionType
import com.example.game.CombatEngine
import com.example.game.CombatOutcome
import com.example.game.CombatState
import com.example.game.EnemyIntention
import com.example.game.GameData
import com.example.ui.components.EnemyPixelSprite
import com.example.ui.theme.SolariaAsh
import com.example.ui.theme.SolariaBasalt
import com.example.ui.theme.SolariaBorder
import com.example.ui.theme.SolariaCobalt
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
fun CombatArenaScreen(
    combatState: CombatState,
    rewardResult: BattleRewardResult?,
    onAction: (ActionType) -> Unit,
    onDrinkPotion: (Boolean) -> Unit,
    onRetry: () -> Unit,
    onExitCombat: () -> Unit,
) {
    var showRetreatConfirm by remember { mutableStateOf(false) }

    BackHandler {
        if (combatState.outcome == CombatOutcome.ONGOING) {
            showRetreatConfirm = true
        } else {
            onExitCombat()
        }
    }

    if (showRetreatConfirm) {
        AlertDialog(
            onDismissRequest = { showRetreatConfirm = false },
            containerColor = SolariaBasalt,
            title = { Text("¿Retirarse del combate?", color = SolariaParchment) },
            text = {
                Text(
                    "Si abandonas ahora la carga gastada no se reembolsa (el reembolso aplica al caer en combate).",
                    color = SolariaAsh,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRetreatConfirm = false
                        onExitCombat()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SolariaCrimson),
                ) {
                    Text("Retirarse")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRetreatConfirm = false }) {
                    Text("Seguir luchando", color = SolariaGold)
                }
            },
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SolariaObsidian)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Top Combat HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = {
                        if (combatState.outcome == CombatOutcome.ONGOING) showRetreatConfirm = true
                        else onExitCombat()
                    },
                    modifier = Modifier.testTag("combat_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Salir del combate",
                        tint = SolariaParchment,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = SolariaBasalt,
                    border = BorderStroke(1.dp, SolariaBorder),
                ) {
                    Text(
                        text = "TURNO ${combatState.turn} / ${GameData.MAX_COMBAT_TURNS}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (combatState.turn >= 35) SolariaCrimson else SolariaGoldLight,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = SolariaBasalt,
                    border = BorderStroke(1.dp, SolariaGold.copy(alpha = 0.5f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = SolariaGold,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "APT ${combatState.actionsRemaining}/${combatState.stats.actionsPerTurn}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SolariaParchment,
                        )
                    }
                }
            }

            // Arena Stage with Courtyard Backdrop
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(SolariaBasalt)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_arena_courtyard),
                    contentDescription = "Patio de combate de Solaria",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.45f),
                                    SolariaObsidian.copy(alpha = 0.88f),
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    // Enemy Intention Telegraph
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "${combatState.enemy.name} · Nv.${combatState.enemy.level}",
                                style = MaterialTheme.typography.titleMedium,
                                color = SolariaParchment,
                            )
                            Text(
                                text = "DEF ${combatState.enemy.defense}" +
                                    (if (combatState.enemyBlock > 0) " · Bloq +${combatState.enemyBlock}" else "") +
                                    (if (combatState.enemyBuffAtk > 0) " · Buff +${combatState.enemyBuffAtk} ATK" else ""),
                                style = MaterialTheme.typography.labelSmall,
                                color = SolariaAsh,
                            )
                        }

                        IntentionTelegraphBadge(combatState = combatState)
                    }

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        EnemyPixelSprite(
                            enemyId = combatState.enemy.id,
                            size = 86.dp,
                            animateIdle = combatState.outcome == CombatOutcome.ONGOING,
                            isStaggered = combatState.enemyStaggeredThisTurn,
                        )
                    }

                    // Enemy HP & Equilibrio (Stagger) Bars
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LabeledProgressBar(
                            label = "HP Enemigo",
                            valueText = "${combatState.enemyHp} / ${combatState.enemyMaxHp}",
                            progress = combatState.enemyHp.toFloat() / combatState.enemyMaxHp.toFloat().coerceAtLeast(1f),
                            barColor = SolariaCrimson,
                        )
                        LabeledProgressBar(
                            label = "Equilibrio (Aturdir)",
                            valueText = "${combatState.enemyBalance} / ${combatState.enemyMaxBalance}",
                            progress = combatState.enemyBalance.toFloat() / combatState.enemyMaxBalance.toFloat().coerceAtLeast(1f),
                            barColor = SolariaStagger,
                        )
                    }
                }
            }

            // Hero Status Strip
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = SolariaBasalt,
                border = BorderStroke(1.dp, SolariaBorder),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_adventurer),
                        contentDescription = "Retrato del héroe",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        LabeledProgressBar(
                            label = "Tu HP",
                            valueText = "${combatState.playerHp} / ${combatState.stats.maxHp}",
                            progress = combatState.playerHp.toFloat() / combatState.stats.maxHp.toFloat().coerceAtLeast(1f),
                            barColor = SolariaEmerald,
                        )
                        val maxBlock = CombatEngine.rhu(combatState.stats.maxHp * GameData.BLOCK_MAX_HP_RATIO)
                        LabeledProgressBar(
                            label = "Bloqueo (decae 50%/turno)",
                            valueText = "${combatState.playerBlock} / $maxBlock",
                            progress = combatState.playerBlock.toFloat() / maxBlock.toFloat().coerceAtLeast(1f),
                            barColor = SolariaCobalt,
                        )
                    }
                }
            }

            if (combatState.outcome == CombatOutcome.ONGOING) {
                // 4 Tactical Combat Actions
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CombatActionButton(
                            action = ActionType.QUICK,
                            previewText = "${CombatEngine.previewActionDamage(combatState, ActionType.QUICK)} daño · 42 eq",
                            accentColor = SolariaGold,
                            onClick = { onAction(ActionType.QUICK) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("action_quick"),
                        )
                        CombatActionButton(
                            action = ActionType.HEAVY,
                            previewText = "${CombatEngine.previewActionDamage(combatState, ActionType.HEAVY)} daño · 10 eq",
                            accentColor = SolariaTerracotta,
                            onClick = { onAction(ActionType.HEAVY) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("action_heavy"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CombatActionButton(
                            action = ActionType.STAGGER,
                            previewText = "${CombatEngine.previewActionDamage(combatState, ActionType.STAGGER)} daño · 65 eq",
                            accentColor = SolariaStagger,
                            onClick = { onAction(ActionType.STAGGER) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("action_stagger"),
                        )
                        CombatActionButton(
                            action = ActionType.BLOCK,
                            previewText = "+${combatState.stats.blockPower} bloqueo",
                            accentColor = SolariaCobalt,
                            onClick = { onAction(ActionType.BLOCK) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("action_block"),
                        )
                    }
                }

                // Potions Strip
                if (combatState.basicPotionsLeft > 0 || combatState.advancedPotionsLeft > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (combatState.basicPotionsLeft > 0) {
                            OutlinedButton(
                                onClick = { onDrinkPotion(false) },
                                enabled = combatState.playerHp < combatState.stats.maxHp,
                                border = BorderStroke(1.dp, SolariaEmerald.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("use_basic_potion"),
                            ) {
                                Icon(Icons.Filled.LocalDrink, null, tint = SolariaEmerald, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Básica (${combatState.basicPotionsLeft}) +35", color = SolariaParchment, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        if (combatState.advancedPotionsLeft > 0) {
                            OutlinedButton(
                                onClick = { onDrinkPotion(true) },
                                enabled = combatState.playerHp < combatState.stats.maxHp,
                                border = BorderStroke(1.dp, SolariaGold.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("use_advanced_potion"),
                            ) {
                                Icon(Icons.Filled.LocalDrink, null, tint = SolariaGold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Avanz. (${combatState.advancedPotionsLeft}) +75", color = SolariaParchment, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            } else {
                // Outcome Summary Card
                CombatOutcomeBanner(
                    combatState = combatState,
                    rewardResult = rewardResult,
                    onRetry = onRetry,
                    onExitCombat = onExitCombat,
                )
            }

            // Combat Log
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(14.dp),
                color = SolariaBasalt,
                border = BorderStroke(1.dp, SolariaBorder),
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(combatState.log.asReversed()) { entry ->
                        Text(
                            text = "[T${entry.turn}] ${entry.message}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (entry.isHighlight) SolariaGoldLight else SolariaAsh,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IntentionTelegraphBadge(combatState: CombatState) {
    val intention = combatState.currentIntention
    val (label, color, icon) = when {
        combatState.enemyStaggeredThisTurn -> Triple("ATURDIDO", SolariaStagger, Icons.Filled.AutoAwesome)
        intention == EnemyIntention.BASIC_ATTACK -> Triple(
            "ATQ ${CombatEngine.previewEnemyAttackDamage(combatState, intention)}",
            SolariaTerracotta,
            Icons.Filled.FlashOn,
        )
        intention == EnemyIntention.HEAVY_ATTACK -> Triple(
            "PESADO ${CombatEngine.previewEnemyAttackDamage(combatState, intention)}",
            SolariaCrimson,
            Icons.Filled.Warning,
        )
        intention == EnemyIntention.DEFEND -> Triple(
            "DEF +${GameData.ENEMY_DEFEND_BLOCK}",
            SolariaCobalt,
            Icons.Filled.Shield,
        )
        else -> Triple(
            "BUFF +${GameData.ENEMY_BUFF_ATK}",
            SolariaGold,
            Icons.Filled.AutoAwesome,
        )
    }

    Surface(
        shape = RoundedCornerShape(99.dp),
        color = color.copy(alpha = 0.2f),
        border = BorderStroke(1.dp, color),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = SolariaParchment)
        }
    }
}

@Composable
private fun LabeledProgressBar(
    label: String,
    valueText: String,
    progress: Float,
    barColor: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = SolariaAsh)
            Text(text = valueText, style = MaterialTheme.typography.labelSmall, color = SolariaParchment)
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            color = barColor,
            trackColor = SolariaSlate,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(99.dp)),
        )
    }
}

@Composable
private fun CombatActionButton(
    action: ActionType,
    previewText: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(62.dp),
        shape = RoundedCornerShape(14.dp),
        color = SolariaSlate,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start,
        ) {
            Text(
                text = action.label,
                style = MaterialTheme.typography.titleSmall,
                color = accentColor,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = previewText,
                style = MaterialTheme.typography.labelSmall,
                color = SolariaParchment,
            )
        }
    }
}

@Composable
private fun CombatOutcomeBanner(
    combatState: CombatState,
    rewardResult: BattleRewardResult?,
    onRetry: () -> Unit,
    onExitCombat: () -> Unit,
) {
    val isVictory = combatState.outcome == CombatOutcome.VICTORY
    val borderColor = if (isVictory) SolariaEmerald else SolariaCrimson

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = borderColor.copy(alpha = 0.14f),
        border = BorderStroke(1.5.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = if (isVictory) "¡VICTORIA EN SOLARIA!" else "DERROTA EN COMBATE",
                style = MaterialTheme.typography.headlineMedium,
                color = if (isVictory) SolariaGoldLight else SolariaCrimson,
                textAlign = TextAlign.Center,
            )

            if (isVictory) {
                val rewardLine = when {
                    rewardResult == null -> "Guardando recompensa en la nube..."
                    rewardResult.isFirstVictory -> "+${rewardResult.xpGained} XP · +${rewardResult.goldGained} oro"
                    else -> "Práctica completada (1ª victoria ya obtenida)"
                }
                Text(
                    text = rewardLine,
                    style = MaterialTheme.typography.titleSmall,
                    color = SolariaParchment,
                    textAlign = TextAlign.Center,
                )
                if (rewardResult != null && rewardResult.levelsGained > 0) {
                    Text(
                        text = "¡Subiste al Nivel ${rewardResult.newLevel}! +${rewardResult.levelsGained * 2} puntos de atributo disponibles en Héroe.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SolariaGold,
                        textAlign = TextAlign.Center,
                    )
                }
                Button(
                    onClick = onExitCombat,
                    colors = ButtonDefaults.buttonColors(containerColor = SolariaGold, contentColor = SolariaOnGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("combat_victory_continue"),
                ) {
                    Text("Continuar", fontWeight = FontWeight.Bold)
                }
            } else {
                Text(
                    text = if (combatState.outcome == CombatOutcome.DEFEAT_TURN_LIMIT) {
                        "Se alcanzó el límite de 40 turnos. Tu carga de acción ha sido reembolsada."
                    } else {
                        "Caíste sin penalización. Tu carga de acción ha sido reembolsada."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = SolariaParchment,
                    textAlign = TextAlign.Center,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onExitCombat,
                        border = BorderStroke(1.dp, SolariaBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Text("Salir", color = SolariaParchment)
                    }
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(containerColor = SolariaGold, contentColor = SolariaOnGold),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("combat_retry_button"),
                    ) {
                        Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reintentar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
