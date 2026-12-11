package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.RarityCommon
import com.example.ui.theme.RarityEpic
import com.example.ui.theme.RarityLegendary
import com.example.ui.theme.RarityRare
import com.example.ui.theme.RarityUncommon

enum class ActionType(
    val id: String,
    val label: String,
    val damageMultiplier: Double,
    val stagger: Int,
    val isBlock: Boolean = false,
    val enabled: Boolean = true,
    val summary: String,
) {
    QUICK(
        id = "quick",
        label = "Golpe Rápido",
        damageMultiplier = 0.75,
        stagger = 42,
        summary = "0.75× daño · 42 equilibrio",
    ),
    HEAVY(
        id = "heavy",
        label = "Golpe Pesado",
        damageMultiplier = 1.55,
        stagger = 10,
        summary = "1.55× daño · 10 equilibrio",
    ),
    STAGGER(
        id = "stagger",
        label = "Aturdidor",
        damageMultiplier = 0.55,
        stagger = 65,
        summary = "0.55× daño · 65 equilibrio",
    ),
    BLOCK(
        id = "block",
        label = "Bloquear",
        damageMultiplier = 0.0,
        stagger = 0,
        isBlock = true,
        summary = "12 + 2×DEF + VIT bloqueo",
    ),
    BALANCED(
        id = "balanced",
        label = "Ataque Equilibrado",
        damageMultiplier = 1.00,
        stagger = 18,
        enabled = false,
        summary = "Deshabilitado (balance v1.1)",
    ),
}

enum class EnemyIntention {
    BASIC_ATTACK,
    HEAVY_ATTACK,
    DEFEND,
    BUFF,
}

enum class EnemyId(val key: String) {
    GOBLIN_RAIDER("goblin_raider"),
    CORRUPTED_WOLF("corrupted_wolf"),
    FALLEN_GUARD("fallen_guard"),
    CURSED_MUSHROOM("cursed_mushroom"),
    LESSER_GOLEM("lesser_golem"),
}

data class EnemyDefinition(
    val id: EnemyId,
    val name: String,
    val title: String,
    val level: Int,
    val maxHp: Int,
    val defense: Int,
    val basicAttack: Int,
    val heavyAttack: Int,
    val baseBalance: Int,
    val xpReward: Int,
    val goldReward: Int,
    val pattern: List<EnemyIntention>,
    val lore: String,
)

enum class ActivityType(
    val key: String,
    val label: String,
    val supportsDistance: Boolean,
) {
    WEIGHT_TRAINING("WEIGHT_TRAINING", "Pesas y Gimnasio", false),
    CALISTHENICS("CALISTHENICS", "Calistenia", false),
    RUNNING("RUNNING", "Carrera", true),
    CYCLING("CYCLING", "Ciclismo", true),
    SWIMMING("SWIMMING", "Natación", true),
    CARDIO("CARDIO", "Cardio", false),
    SPORTS("SPORTS", "Deportes", false),
    FUNCTIONAL("FUNCTIONAL", "Entreno Funcional", false),
    YOGA("YOGA", "Yoga", false),
    PILATES("PILATES", "Pilates", false),
    MOBILITY("MOBILITY", "Movilidad", false),
    HIKING_WALKING("HIKING_WALKING", "Senderismo / Caminata", true),
}

enum class LootRarity(
    val label: String,
    val probabilityPercent: Int,
    val color: Color,
) {
    COMMON("Común", 50, RarityCommon),
    UNCOMMON("Poco común", 25, RarityUncommon),
    RARE("Raro", 15, RarityRare),
    EPIC("Épico", 8, RarityEpic),
    LEGENDARY("Legendario", 2, RarityLegendary),
}

enum class EquipmentSlot {
    WEAPON,
    ARMOR,
}

data class EquipmentItem(
    val id: String,
    val name: String,
    val slot: EquipmentSlot,
    val rarity: LootRarity,
    val priceGold: Int,
    val atkBonus: Int = 0,
    val defBonus: Int = 0,
    val hpBonus: Int = 0,
    val description: String,
    val shopAvailable: Boolean = true,
)

enum class AttributeType(val label: String, val effectSummary: String) {
    VIT("Vitalidad (VIT)", "+4 HP máx · +1 Bloqueo"),
    STR("Fuerza (STR)", "+1.5 ATK"),
    DEF("Defensa (DEF)", "+1 DEF · +2 Bloqueo"),
}

object GameData {
    const val MAX_LEVEL = 30
    const val ATTRIBUTE_POINTS_PER_LEVEL = 2
    const val MAX_COMBAT_TURNS = 40

    const val ENEMY_DEFEND_BLOCK = 18
    const val ENEMY_BUFF_ATK = 4
    const val STAGGER_GROWTH_RATE = 0.25
    const val BLOCK_DECAY_RATE = 0.50
    const val BLOCK_MAX_HP_RATIO = 0.50

    const val BASIC_POTION_PRICE = 30
    const val BASIC_POTION_HEAL = 35
    const val ADVANCED_POTION_PRICE = 60
    const val ADVANCED_POTION_HEAL = 75

    const val CHARGE_CAP_1_TO_2_COST = 75
    const val CHARGE_CAP_2_TO_3_COST = 150
    const val APT_1_TO_2_COST = 150
    const val APT_2_TO_3_COST = 300
    const val MYSTERY_CHEST_COST = 80

    fun xpToNextLevel(currentLevel: Int): Int {
        if (currentLevel >= MAX_LEVEL) return Int.MAX_VALUE
        return 75 + 15 * (currentLevel - 1)
    }

    fun walkingGoldForDistance(distanceKm: Double): Int = when {
        distanceKm >= 6.0 -> 15
        distanceKm >= 4.0 -> 10
        distanceKm >= 2.0 -> 5
        else -> 0
    }

    val enemies: List<EnemyDefinition> = listOf(
        EnemyDefinition(
            id = EnemyId.GOBLIN_RAIDER,
            name = "Goblin Raider",
            title = "Explorador de las Colinas",
            level = 1,
            maxHp = 30,
            defense = 2,
            basicAttack = 6,
            heavyAttack = 11,
            baseBalance = 55,
            xpReward = 45,
            goldReward = 8,
            pattern = listOf(
                EnemyIntention.BASIC_ATTACK,
                EnemyIntention.BASIC_ATTACK,
                EnemyIntention.HEAVY_ATTACK,
                EnemyIntention.BASIC_ATTACK,
            ),
            lore = "Saqueador ágil de los olivares fronterizos. Su equilibrio cede rápido ante golpes rápidos o aturdidores.",
        ),
        EnemyDefinition(
            id = EnemyId.CORRUPTED_WOLF,
            name = "Corrupted Wolf",
            title = "Bestia de la Sierra",
            level = 2,
            maxHp = 43,
            defense = 3,
            basicAttack = 8,
            heavyAttack = 15,
            baseBalance = 70,
            xpReward = 70,
            goldReward = 12,
            pattern = listOf(
                EnemyIntention.BASIC_ATTACK,
                EnemyIntention.HEAVY_ATTACK,
                EnemyIntention.BASIC_ATTACK,
                EnemyIntention.BUFF,
                EnemyIntention.HEAVY_ATTACK,
            ),
            lore = "Acecha los senderos de piedra. Aúlla para potenciar sus zarpazos (+4 ATK) si no lo interrumpes.",
        ),
        EnemyDefinition(
            id = EnemyId.FALLEN_GUARD,
            name = "Fallen Guard",
            title = "Centinela de la Alcazaba",
            level = 3,
            maxHp = 58,
            defense = 4,
            basicAttack = 9,
            heavyAttack = 18,
            baseBalance = 85,
            xpReward = 95,
            goldReward = 18,
            pattern = listOf(
                EnemyIntention.BASIC_ATTACK,
                EnemyIntention.DEFEND,
                EnemyIntention.HEAVY_ATTACK,
                EnemyIntention.BASIC_ATTACK,
                EnemyIntention.DEFEND,
            ),
            lore = "Antiguo defensor de Solaria. Alterna golpes pesados con postura de escudo (+18 bloqueo).",
        ),
        EnemyDefinition(
            id = EnemyId.CURSED_MUSHROOM,
            name = "Cursed Mushroom",
            title = "Espora del Barranco",
            level = 4,
            maxHp = 68,
            defense = 4,
            basicAttack = 8,
            heavyAttack = 16,
            baseBalance = 75,
            xpReward = 125,
            goldReward = 24,
            pattern = listOf(
                EnemyIntention.BUFF,
                EnemyIntention.BASIC_ATTACK,
                EnemyIntention.DEFEND,
                EnemyIntention.HEAVY_ATTACK,
                EnemyIntention.BASIC_ATTACK,
            ),
            lore = "Hongo corrompido de gran vitalidad que acumula esporas tóxicas (+4 ATK) en combates largos.",
        ),
        EnemyDefinition(
            id = EnemyId.LESSER_GOLEM,
            name = "Lesser Golem",
            title = "Guardián de Piedra Caliza",
            level = 5,
            maxHp = 88,
            defense = 7,
            basicAttack = 11,
            heavyAttack = 23,
            baseBalance = 125,
            xpReward = 165,
            goldReward = 32,
            pattern = listOf(
                EnemyIntention.DEFEND,
                EnemyIntention.BASIC_ATTACK,
                EnemyIntention.HEAVY_ATTACK,
                EnemyIntention.BUFF,
                EnemyIntention.HEAVY_ATTACK,
            ),
            lore = "Coloso de los arcos antiguos. Su alta defensa y 125 de equilibrio exigen gestión precisa de bloqueo y aturdimiento.",
        ),
    )

    val equipmentCatalog: List<EquipmentItem> = listOf(
        EquipmentItem(
            id = "wpn_iron_gladius",
            name = "Gladius de Hierro",
            slot = EquipmentSlot.WEAPON,
            rarity = LootRarity.COMMON,
            priceGold = 100,
            atkBonus = 4,
            description = "+4 ATK · Hoja equilibrada de los herreros de Solaria.",
        ),
        EquipmentItem(
            id = "arm_andalusian_brigandine",
            name = "Brigantina Andaluza",
            slot = EquipmentSlot.ARMOR,
            rarity = LootRarity.UNCOMMON,
            priceGold = 150,
            defBonus = 3,
            hpBonus = 10,
            description = "+3 DEF · +10 HP · Cuero remachado con placas de bronce.",
        ),
        EquipmentItem(
            id = "wpn_sierra_falcata",
            name = "Falcata de la Sierra",
            slot = EquipmentSlot.WEAPON,
            rarity = LootRarity.RARE,
            priceGold = 210,
            atkBonus = 7,
            description = "+7 ATK · Curva ancestral forjada al calor de las brasas.",
        ),
        EquipmentItem(
            id = "arm_alcazaba_cuirass",
            name = "Coraza de la Alcazaba",
            slot = EquipmentSlot.ARMOR,
            rarity = LootRarity.RARE,
            priceGold = 240,
            defBonus = 5,
            hpBonus = 20,
            description = "+5 DEF · +20 HP · Armadura ceremonial de los capitanes.",
        ),
        EquipmentItem(
            id = "wpn_solaria_sunblade",
            name = "Hoja del Sol Invicto",
            slot = EquipmentSlot.WEAPON,
            rarity = LootRarity.EPIC,
            priceGold = 0,
            atkBonus = 10,
            description = "+10 ATK · Reliquia épica hallada en cofres de botín.",
            shopAvailable = false,
        ),
        EquipmentItem(
            id = "arm_solar_bastion",
            name = "Égida Solar Dorada",
            slot = EquipmentSlot.ARMOR,
            rarity = LootRarity.LEGENDARY,
            priceGold = 0,
            defBonus = 8,
            hpBonus = 35,
            description = "+8 DEF · +35 HP · Armadura legendaria de los campeones.",
            shopAvailable = false,
        ),
    )

    fun findEnemy(id: EnemyId): EnemyDefinition =
        enemies.first { it.id == id }

    fun findEquipment(id: String): EquipmentItem? =
        equipmentCatalog.firstOrNull { it.id == id }

    fun rollLootRarity(randomRoll: Double): LootRarity {
        // 50% Common, 25% Uncommon, 15% Rare, 8% Epic, 2% Legendary
        val pct = randomRoll * 100.0
        return when {
            pct < 50.0 -> LootRarity.COMMON
            pct < 75.0 -> LootRarity.UNCOMMON
            pct < 90.0 -> LootRarity.RARE
            pct < 98.0 -> LootRarity.EPIC
            else -> LootRarity.LEGENDARY
        }
    }

    fun rollEquipmentForRarity(rarity: LootRarity, indexPick: Int = 0): EquipmentItem {
        val candidates = equipmentCatalog.filter { it.rarity == rarity }
        if (candidates.isNotEmpty()) {
            return candidates[indexPick.mod(candidates.size)]
        }
        return equipmentCatalog.first()
    }
}
