package com.example.game

import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

data class HeroCombatStats(
    val maxHp: Int,
    val attack: Double,
    val defense: Int,
    val blockPower: Int,
    val actionsPerTurn: Int,
)

enum class CombatOutcome {
    ONGOING,
    VICTORY,
    DEFEAT_HP,
    DEFEAT_TURN_LIMIT,
}

data class CombatLogEntry(
    val turn: Int,
    val message: String,
    val isHighlight: Boolean = false,
)

data class CombatState(
    val enemy: EnemyDefinition,
    val stats: HeroCombatStats,
    val turn: Int = 1,
    val actionsRemaining: Int = stats.actionsPerTurn,
    val playerHp: Int = stats.maxHp,
    val playerBlock: Int = 0,
    val enemyHp: Int = enemy.maxHp,
    val enemyMaxHp: Int = enemy.maxHp,
    val enemyBlock: Int = 0,
    val enemyBalance: Int = enemy.baseBalance,
    val enemyMaxBalance: Int = enemy.baseBalance,
    val staggerCount: Int = 0,
    val enemyBuffAtk: Int = 0,
    val patternIndex: Int = 0,
    val currentIntention: EnemyIntention = enemy.pattern.first(),
    val enemyStaggeredThisTurn: Boolean = false,
    val basicPotionsLeft: Int = 0,
    val advancedPotionsLeft: Int = 0,
    val outcome: CombatOutcome = CombatOutcome.ONGOING,
    val log: List<CombatLogEntry> = listOf(
        CombatLogEntry(1, "¡Comienza el combate contra ${enemy.name}!", true)
    ),
)

object CombatEngine {

    /**
     * Half-up rounding matching simulator.py / Combat.rhu() in GDScript.
     */
    fun rhu(value: Double): Int = floor(value + 0.5).toInt()

    fun computeHeroStats(
        level: Int,
        vit: Int,
        str: Int,
        defAttr: Int,
        actionsPerTurn: Int,
        equippedWeapon: EquipmentItem?,
        equippedArmor: EquipmentItem?,
    ): HeroCombatStats {
        val weaponAtk = equippedWeapon?.atkBonus ?: 0
        val weaponDef = equippedWeapon?.defBonus ?: 0
        val weaponHp = equippedWeapon?.hpBonus ?: 0
        val armorAtk = equippedArmor?.atkBonus ?: 0
        val armorDef = equippedArmor?.defBonus ?: 0
        val armorHp = equippedArmor?.hpBonus ?: 0

        val maxHp = 100 + 8 * (level - 1) + 4 * vit + weaponHp + armorHp
        val attack = 12.0 + 2.0 * (level - 1) + 1.5 * str + weaponAtk + armorAtk
        val defense = 5 + ((level - 1) / 2) + defAttr + weaponDef + armorDef
        val blockPower = 12 + (defense * 2) + vit

        return HeroCombatStats(
            maxHp = maxHp,
            attack = attack,
            defense = defense,
            blockPower = blockPower,
            actionsPerTurn = actionsPerTurn.coerceIn(1, 3),
        )
    }

    fun startCombat(
        enemy: EnemyDefinition,
        stats: HeroCombatStats,
        basicPotions: Int,
        advancedPotions: Int,
    ): CombatState = CombatState(
        enemy = enemy,
        stats = stats,
        basicPotionsLeft = basicPotions,
        advancedPotionsLeft = advancedPotions,
    )

    fun previewActionDamage(state: CombatState, action: ActionType): Int {
        if (action.isBlock || !action.enabled) return 0
        val raw = rhu(state.stats.attack * action.damageMultiplier)
        return max(1, raw - state.enemy.defense - state.enemyBlock)
    }

    fun previewEnemyAttackDamage(state: CombatState, intention: EnemyIntention): Int {
        val base = when (intention) {
            EnemyIntention.BASIC_ATTACK -> state.enemy.basicAttack
            EnemyIntention.HEAVY_ATTACK -> state.enemy.heavyAttack
            EnemyIntention.DEFEND, EnemyIntention.BUFF -> return 0
        }
        return max(1, base + state.enemyBuffAtk)
    }

    fun usePotion(state: CombatState, isAdvanced: Boolean): CombatState {
        if (state.outcome != CombatOutcome.ONGOING) return state
        val hasPotion = if (isAdvanced) state.advancedPotionsLeft > 0 else state.basicPotionsLeft > 0
        if (!hasPotion || state.playerHp >= state.stats.maxHp) return state

        val heal = if (isAdvanced) GameData.ADVANCED_POTION_HEAL else GameData.BASIC_POTION_HEAL
        val newHp = min(state.stats.maxHp, state.playerHp + heal)
        val gained = newHp - state.playerHp
        val potionName = if (isAdvanced) "Poción Avanzada" else "Poción Básica"

        return state.copy(
            playerHp = newHp,
            basicPotionsLeft = if (!isAdvanced) state.basicPotionsLeft - 1 else state.basicPotionsLeft,
            advancedPotionsLeft = if (isAdvanced) state.advancedPotionsLeft - 1 else state.advancedPotionsLeft,
            log = state.log + CombatLogEntry(
                state.turn,
                "Bebes $potionName (+$gained HP → $newHp/${state.stats.maxHp}).",
                isHighlight = true,
            ),
        )
    }

    fun performPlayerAction(state: CombatState, action: ActionType): CombatState {
        if (state.outcome != CombatOutcome.ONGOING || !action.enabled) return state

        val logs = state.log.toMutableList()
        var playerBlock = state.playerBlock
        var enemyHp = state.enemyHp
        var enemyBalance = state.enemyBalance
        var enemyMaxBalance = state.enemyMaxBalance
        var staggerCount = state.staggerCount
        var enemyStaggered = state.enemyStaggeredThisTurn

        if (action.isBlock) {
            val maxBlockCap = rhu(state.stats.maxHp * GameData.BLOCK_MAX_HP_RATIO)
            val prevBlock = playerBlock
            playerBlock = min(maxBlockCap, playerBlock + state.stats.blockPower)
            val gained = playerBlock - prevBlock
            logs += CombatLogEntry(
                state.turn,
                "Bloqueas (+$gained → $playerBlock/${maxBlockCap} máx).",
            )
        } else {
            val dmg = previewActionDamage(state, action)
            enemyHp = max(0, enemyHp - dmg)
            // Stagger is NOT reduced by enemy block (v1.1)
            enemyBalance = max(0, enemyBalance - action.stagger)
            logs += CombatLogEntry(
                state.turn,
                "${action.label}: -$dmg HP al enemigo (Equilibrio: $enemyBalance/$enemyMaxBalance).",
            )

            if (enemyHp <= 0) {
                logs += CombatLogEntry(
                    state.turn,
                    "¡Victoria! Has derrotado a ${state.enemy.name}.",
                    isHighlight = true,
                )
                return state.copy(
                    enemyHp = 0,
                    enemyBalance = enemyBalance,
                    playerBlock = playerBlock,
                    outcome = CombatOutcome.VICTORY,
                    log = logs,
                )
            }

            if (enemyBalance <= 0 && !enemyStaggered) {
                enemyStaggered = true
                staggerCount += 1
                enemyMaxBalance = rhu(enemyMaxBalance * (1.0 + GameData.STAGGER_GROWTH_RATE))
                enemyBalance = enemyMaxBalance
                logs += CombatLogEntry(
                    state.turn,
                    "¡ATURDIDO! Interrumpes su intención (${intentionLabel(state.currentIntention)}). Nuevo equilibrio: $enemyMaxBalance.",
                    isHighlight = true,
                )
            }
        }

        val actionsLeft = state.actionsRemaining - 1
        if (actionsLeft > 0) {
            return state.copy(
                actionsRemaining = actionsLeft,
                playerBlock = playerBlock,
                enemyHp = enemyHp,
                enemyBalance = enemyBalance,
                enemyMaxBalance = enemyMaxBalance,
                staggerCount = staggerCount,
                enemyStaggeredThisTurn = enemyStaggered,
                log = logs,
            )
        }

        // End of player turn -> resolve enemy turn!
        return resolveEnemyTurn(
            state.copy(
                actionsRemaining = 0,
                playerBlock = playerBlock,
                enemyHp = enemyHp,
                enemyBalance = enemyBalance,
                enemyMaxBalance = enemyMaxBalance,
                staggerCount = staggerCount,
                enemyStaggeredThisTurn = enemyStaggered,
                log = logs,
            )
        )
    }

    private fun resolveEnemyTurn(state: CombatState): CombatState {
        val logs = state.log.toMutableList()
        var playerHp = state.playerHp
        var playerBlock = state.playerBlock
        // Enemy DEFEND block is cleared when enemy acts (v1.1)
        var enemyBlock = 0
        var enemyBuffAtk = state.enemyBuffAtk

        if (state.enemyStaggeredThisTurn) {
            logs += CombatLogEntry(
                state.turn,
                "${state.enemy.name} está aturdido y pierde su turno.",
                isHighlight = true,
            )
        } else {
            when (state.currentIntention) {
                EnemyIntention.BASIC_ATTACK, EnemyIntention.HEAVY_ATTACK -> {
                    val incoming = previewEnemyAttackDamage(state, state.currentIntention)
                    val absorbed = min(playerBlock, incoming)
                    val hpDamage = incoming - absorbed
                    playerBlock -= absorbed
                    playerHp = max(0, playerHp - hpDamage)
                    val attackName = if (state.currentIntention == EnemyIntention.HEAVY_ATTACK) {
                        "Ataque Pesado"
                    } else {
                        "Ataque Básico"
                    }
                    logs += CombatLogEntry(
                        state.turn,
                        "${state.enemy.name} usa $attackName ($incoming): -$hpDamage HP ($absorbed bloqueado).",
                        isHighlight = hpDamage > 0,
                    )
                }

                EnemyIntention.DEFEND -> {
                    enemyBlock = GameData.ENEMY_DEFEND_BLOCK
                    logs += CombatLogEntry(
                        state.turn,
                        "${state.enemy.name} se defiende (+$enemyBlock bloqueo para tu próximo turno).",
                    )
                }

                EnemyIntention.BUFF -> {
                    enemyBuffAtk += GameData.ENEMY_BUFF_ATK
                    logs += CombatLogEntry(
                        state.turn,
                        "${state.enemy.name} se potencia (+${GameData.ENEMY_BUFF_ATK} ATK → +$enemyBuffAtk total).",
                        isHighlight = true,
                    )
                }
            }
        }

        if (playerHp <= 0) {
            logs += CombatLogEntry(
                state.turn,
                "Has caído en combate. Reintenta sin penalización (carga reembolsada).",
                isHighlight = true,
            )
            return state.copy(
                playerHp = 0,
                playerBlock = 0,
                enemyBlock = enemyBlock,
                enemyBuffAtk = enemyBuffAtk,
                outcome = CombatOutcome.DEFEAT_HP,
                log = logs,
            )
        }

        val nextTurn = state.turn + 1
        if (nextTurn > GameData.MAX_COMBAT_TURNS) {
            logs += CombatLogEntry(
                state.turn,
                "Límite de ${GameData.MAX_COMBAT_TURNS} turnos alcanzado. Combate perdido.",
                isHighlight = true,
            )
            return state.copy(
                playerHp = playerHp,
                playerBlock = playerBlock,
                enemyBlock = enemyBlock,
                enemyBuffAtk = enemyBuffAtk,
                outcome = CombatOutcome.DEFEAT_TURN_LIMIT,
                log = logs,
            )
        }

        // Player block decays 50% at turn transition (v1.1)
        val decayedBlock = rhu(playerBlock * GameData.BLOCK_DECAY_RATE)
        val nextPatternIndex = (state.patternIndex + 1) % state.enemy.pattern.size
        val nextIntention = state.enemy.pattern[nextPatternIndex]

        return state.copy(
            turn = nextTurn,
            actionsRemaining = state.stats.actionsPerTurn,
            playerHp = playerHp,
            playerBlock = decayedBlock,
            enemyBlock = enemyBlock,
            enemyBuffAtk = enemyBuffAtk,
            patternIndex = nextPatternIndex,
            currentIntention = nextIntention,
            enemyStaggeredThisTurn = false,
            log = logs,
        )
    }

    fun intentionLabel(intention: EnemyIntention): String = when (intention) {
        EnemyIntention.BASIC_ATTACK -> "Ataque Básico"
        EnemyIntention.HEAVY_ATTACK -> "Ataque Pesado"
        EnemyIntention.DEFEND -> "Defender (+${GameData.ENEMY_DEFEND_BLOCK} Bloq)"
        EnemyIntention.BUFF -> "Potenciar (+${GameData.ENEMY_BUFF_ATK} ATK)"
    }
}
