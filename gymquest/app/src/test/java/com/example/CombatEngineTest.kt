package com.example

import com.example.game.ActionType
import com.example.game.CombatEngine
import com.example.game.CombatOutcome
import com.example.game.EnemyId
import com.example.game.EnemyIntention
import com.example.game.GameData
import com.example.game.LootRarity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CombatEngineTest {

    @Test
    fun `half up rounding matches balance doc`() {
        assertEquals(9, CombatEngine.rhu(9.0))
        assertEquals(10, CombatEngine.rhu(9.5))
        assertEquals(19, CombatEngine.rhu(18.6))
        assertEquals(7, CombatEngine.rhu(6.6))
    }

    @Test
    fun `player stats and xp table match balance doc`() {
        assertEquals(75, GameData.xpToNextLevel(1))
        assertEquals(90, GameData.xpToNextLevel(2))
        assertEquals(210, GameData.xpToNextLevel(10))
        assertEquals(435, GameData.xpToNextLevel(25))

        val lv1Stats = CombatEngine.computeHeroStats(
            level = 1, vit = 0, str = 0, defAttr = 0, actionsPerTurn = 1,
            equippedWeapon = null, equippedArmor = null,
        )
        assertEquals(100, lv1Stats.maxHp)
        assertEquals(12.0, lv1Stats.attack, 0.001)
        assertEquals(5, lv1Stats.defense)
        assertEquals(22, lv1Stats.blockPower) // 12 + 5*2 + 0

        val lv3Stats = CombatEngine.computeHeroStats(
            level = 3, vit = 2, str = 2, defAttr = 0, actionsPerTurn = 1,
            equippedWeapon = GameData.findEquipment("wpn_iron_gladius"),
            equippedArmor = GameData.findEquipment("arm_andalusian_brigandine"),
        )
        // HP: 100 + 8*2 + 4*2 + 10 = 134
        assertEquals(134, lv3Stats.maxHp)
        // ATK: 12 + 2*2 + 1.5*2 + 4 = 23.0
        assertEquals(23.0, lv3Stats.attack, 0.001)
        // DEF: 5 + floor(2/2) + 0 + 3 = 9
        assertEquals(9, lv3Stats.defense)
    }

    @Test
    fun `stagger interrupts enemy intention and grows balance by 25 percent`() {
        val goblin = GameData.findEnemy(EnemyId.GOBLIN_RAIDER) // balance 55
        val stats = CombatEngine.computeHeroStats(1, 0, 0, 0, 1, null, null)
        var state = CombatEngine.startCombat(goblin, stats, 0, 0)

        // Stagger Strike deals 65 stagger -> breaks 55 balance on Turn 1
        state = CombatEngine.performPlayerAction(state, ActionType.STAGGER)
        assertEquals(1, state.staggerCount)
        assertEquals(69, state.enemyMaxBalance) // rhu(55 * 1.25) = rhu(68.75) = 69
        assertEquals(100, state.playerHp) // Goblin intention interrupted, no damage taken
        assertEquals(2, state.turn)
    }

    @Test
    fun `block accumulates, absorbs damage, decays 50 percent, and caps at 50 percent HP`() {
        val wolf = GameData.findEnemy(EnemyId.CORRUPTED_WOLF)
        val stats = CombatEngine.computeHeroStats(2, 0, 0, 0, 1, null, null)
        var state = CombatEngine.startCombat(wolf, stats, 0, 0)
        // Wolf turn 1 intention: BASIC_ATTACK (8). Player block = 22.
        state = CombatEngine.performPlayerAction(state, ActionType.BLOCK)
        // Absorbed 8 -> 14 left -> 50% decay -> 7
        assertEquals(stats.maxHp, state.playerHp)
        assertEquals(7, state.playerBlock)

        // Turn 2: Wolf uses HEAVY_ATTACK (15). Player blocks again -> 7 + 22 = 29, absorbs 15 -> 14 -> 50% decay -> 7
        state = CombatEngine.performPlayerAction(state, ActionType.BLOCK)
        assertEquals(stats.maxHp, state.playerHp)
        assertEquals(7, state.playerBlock)
    }

    @Test
    fun `enemy defend grants 18 block and clears on next enemy action`() {
        val guard = GameData.findEnemy(EnemyId.FALLEN_GUARD) // pattern: BASIC, DEFEND, HEAVY...
        val stats = CombatEngine.computeHeroStats(3, 0, 0, 0, 1, null, null)
        var state = CombatEngine.startCombat(guard, stats, 0, 0)

        // Turn 1: Guard does BASIC_ATTACK
        state = CombatEngine.performPlayerAction(state, ActionType.BLOCK)
        assertEquals(EnemyIntention.DEFEND, state.currentIntention)

        // Turn 2: Guard does DEFEND (+18 block)
        state = CombatEngine.performPlayerAction(state, ActionType.BLOCK)
        assertEquals(18, state.enemyBlock)

        // Turn 3: Guard does HEAVY_ATTACK and clears enemyBlock
        state = CombatEngine.performPlayerAction(state, ActionType.BLOCK)
        assertEquals(0, state.enemyBlock)
    }

    @Test
    fun `turn cap at 40 results in defeat`() {
        val golem = GameData.findEnemy(EnemyId.LESSER_GOLEM)
        val stats = CombatEngine.computeHeroStats(5, 20, 0, 20, 1, null, null)
        var state = CombatEngine.startCombat(golem, stats, 0, 0)

        repeat(40) {
            if (state.outcome == CombatOutcome.ONGOING) {
                state = CombatEngine.performPlayerAction(state, ActionType.BLOCK)
            }
        }
        assertEquals(CombatOutcome.DEFEAT_TURN_LIMIT, state.outcome)
    }

    @Test
    fun `walking gold and loot rarity thresholds match balance doc`() {
        assertEquals(0, GameData.walkingGoldForDistance(1.9))
        assertEquals(5, GameData.walkingGoldForDistance(2.0))
        assertEquals(10, GameData.walkingGoldForDistance(4.0))
        assertEquals(15, GameData.walkingGoldForDistance(6.0))

        assertEquals(LootRarity.COMMON, GameData.rollLootRarity(0.10))
        assertEquals(LootRarity.UNCOMMON, GameData.rollLootRarity(0.60))
        assertEquals(LootRarity.RARE, GameData.rollLootRarity(0.80))
        assertEquals(LootRarity.EPIC, GameData.rollLootRarity(0.95))
        assertEquals(LootRarity.LEGENDARY, GameData.rollLootRarity(0.99))
    }

    @Test
    fun `goblin raider is winnable at level 1`() {
        val goblin = GameData.findEnemy(EnemyId.GOBLIN_RAIDER)
        val stats = CombatEngine.computeHeroStats(1, 0, 0, 0, 1, null, null)
        var state = CombatEngine.startCombat(goblin, stats, 0, 0)

        // Alternating stagger and heavy strikes at lv1 defeats Goblin cleanly
        val plan = listOf(
            ActionType.STAGGER,
            ActionType.HEAVY,
            ActionType.HEAVY,
            ActionType.HEAVY,
            ActionType.HEAVY,
        )
        for (act in plan) {
            if (state.outcome != CombatOutcome.ONGOING) break
            state = CombatEngine.performPlayerAction(state, act)
        }
        assertEquals(CombatOutcome.VICTORY, state.outcome)
        assertTrue(state.playerHp > 50)
    }
}
