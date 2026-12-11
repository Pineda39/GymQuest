package com.example.data

import android.content.Context
import com.example.R
import com.example.game.ActivityType
import com.example.game.AttributeType
import com.example.game.EnemyDefinition
import com.example.game.EquipmentItem
import com.example.game.EquipmentSlot
import com.example.game.GameData
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.min

enum class UpgradeType {
    CHARGE_CAPACITY,
    ACTIONS_PER_TURN,
}

data class BattleRewardResult(
    val isFirstVictory: Boolean,
    val xpGained: Int,
    val goldGained: Int,
    val levelsGained: Int,
    val newLevel: Int,
)

class GymQuestRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Debes iniciar sesión con Google para continuar.")
        if (expectedUserId != null) {
            check(uid == expectedUserId) { "La sesión activa cambió; operación cancelada." }
        }
        return uid
    }

    fun observeHeroProfile(userId: String): Flow<HeroProfile?> = flow {
        val uid = requireUserId(userId)
        val docRef = db.collection("users").document(uid)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(HeroProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    fun observeWorkouts(userId: String): Flow<List<WorkoutSession>> = flow {
        val uid = requireUserId(userId)
        val colRef = db.collection("users").document(uid).collection("workouts")
        emitAll(
            colRef.orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WorkoutSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, colRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureHeroProfile(userId: String, rawDisplayName: String?): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val safeName = rawDisplayName?.trim()?.take(60)?.ifBlank { "Aventurero" } ?: "Aventurero"
                val initialData = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "level" to 1L,
                    "xp" to 0L,
                    "gold" to 0L,
                    "vit" to 0L,
                    "str" to 0L,
                    "defAttr" to 0L,
                    "unspentPoints" to 0L,
                    "actionCharges" to 1L,
                    "maxCharges" to 1L,
                    "actionsPerTurn" to 1L,
                    "basicPotions" to 0L,
                    "advancedPotions" to 0L,
                    "equippedWeaponId" to "",
                    "equippedArmorId" to "",
                    "ownedItemIds" to emptyList<String>(),
                    "defeatedEnemyIds" to emptyList<String>(),
                    "totalWorkouts" to 0L,
                    "totalDistanceKm" to 0.0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(initialData).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun spendChargeForBattle(userId: String, profile: HeroProfile): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            require(profile.actionCharges >= 1L) { "Necesitas al menos 1 carga de acción para combatir." }
            db.collection("users").document(uid).update(
                mapOf(
                    "actionCharges" to (profile.actionCharges - 1L).coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun refundChargeOnDefeat(
        userId: String,
        profile: HeroProfile,
        remainingBasicPotions: Int,
        remainingAdvancedPotions: Int,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val refundedCharges = min(profile.maxCharges, profile.actionCharges + 1L)
            db.collection("users").document(uid).update(
                mapOf(
                    "actionCharges" to refundedCharges,
                    "basicPotions" to remainingBasicPotions.toLong().coerceIn(0L, 99L),
                    "advancedPotions" to remainingAdvancedPotions.toLong().coerceIn(0L, 99L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordBattleVictory(
        userId: String,
        profile: HeroProfile,
        enemy: EnemyDefinition,
        remainingBasicPotions: Int,
        remainingAdvancedPotions: Int,
    ): Result<BattleRewardResult> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val isFirstVictory = !profile.defeatedEnemyIds.contains(enemy.id.key)
            val xpGained = if (isFirstVictory) enemy.xpReward else 0
            val goldGained = if (isFirstVictory) enemy.goldReward else 0

            var currentLevel = profile.level.toInt().coerceIn(1, GameData.MAX_LEVEL)
            var currentXp = profile.xp.toInt() + xpGained
            var levelsGained = 0

            while (currentLevel < GameData.MAX_LEVEL) {
                val threshold = GameData.xpToNextLevel(currentLevel)
                if (currentXp >= threshold) {
                    currentXp -= threshold
                    currentLevel += 1
                    levelsGained += 1
                } else {
                    break
                }
            }
            if (currentLevel >= GameData.MAX_LEVEL) {
                currentXp = 0
            }

            val updatedDefeated = if (isFirstVictory) {
                (profile.defeatedEnemyIds + enemy.id.key).distinct().take(20)
            } else {
                profile.defeatedEnemyIds
            }

            val newUnspent = (profile.unspentPoints + levelsGained * GameData.ATTRIBUTE_POINTS_PER_LEVEL).coerceAtMost(200L)
            val newGold = (profile.gold + goldGained).coerceAtMost(1_000_000L)

            db.collection("users").document(uid).update(
                mapOf(
                    "xp" to currentXp.toLong(),
                    "level" to currentLevel.toLong(),
                    "gold" to newGold,
                    "unspentPoints" to newUnspent,
                    "defeatedEnemyIds" to updatedDefeated,
                    "basicPotions" to remainingBasicPotions.toLong().coerceIn(0L, 99L),
                    "advancedPotions" to remainingAdvancedPotions.toLong().coerceIn(0L, 99L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            Result.success(
                BattleRewardResult(
                    isFirstVictory = isFirstVictory,
                    xpGained = xpGained,
                    goldGained = goldGained,
                    levelsGained = levelsGained,
                    newLevel = currentLevel,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun allocateAttribute(
        userId: String,
        profile: HeroProfile,
        attribute: AttributeType,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            require(profile.unspentPoints > 0L) { "No tienes puntos de atributo disponibles." }
            val newVit = if (attribute == AttributeType.VIT) profile.vit + 1L else profile.vit
            val newStr = if (attribute == AttributeType.STR) profile.str + 1L else profile.str
            val newDef = if (attribute == AttributeType.DEF) profile.defAttr + 1L else profile.defAttr
            require(newVit <= 200L && newStr <= 200L && newDef <= 200L) { "Límite máximo de atributo alcanzado." }

            db.collection("users").document(uid).update(
                mapOf(
                    "vit" to newVit,
                    "str" to newStr,
                    "defAttr" to newDef,
                    "unspentPoints" to (profile.unspentPoints - 1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun purchaseUpgrade(
        userId: String,
        profile: HeroProfile,
        upgradeType: UpgradeType,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            when (upgradeType) {
                UpgradeType.CHARGE_CAPACITY -> {
                    val cost = when (profile.maxCharges.toInt()) {
                        1 -> GameData.CHARGE_CAP_1_TO_2_COST
                        2 -> GameData.CHARGE_CAP_2_TO_3_COST
                        else -> error("Capacidad de cargas ya está al máximo (3).")
                    }
                    require(profile.gold >= cost) { "Necesitas $cost de oro." }
                    updates["gold"] = profile.gold - cost
                    updates["maxCharges"] = profile.maxCharges + 1L
                }

                UpgradeType.ACTIONS_PER_TURN -> {
                    val cost = when (profile.actionsPerTurn.toInt()) {
                        1 -> GameData.APT_1_TO_2_COST
                        2 -> GameData.APT_2_TO_3_COST
                        else -> error("Acciones por turno ya están al máximo (3).")
                    }
                    require(profile.gold >= cost) { "Necesitas $cost de oro." }
                    updates["gold"] = profile.gold - cost
                    updates["actionsPerTurn"] = profile.actionsPerTurn + 1L
                }
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun purchasePotion(
        userId: String,
        profile: HeroProfile,
        isAdvanced: Boolean,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val cost = if (isAdvanced) GameData.ADVANCED_POTION_PRICE else GameData.BASIC_POTION_PRICE
            require(profile.gold >= cost) { "Necesitas $cost de oro." }
            val currentCount = if (isAdvanced) profile.advancedPotions else profile.basicPotions
            require(currentCount < 99L) { "Inventario de pociones lleno." }

            val updates = mutableMapOf<String, Any>(
                "gold" to (profile.gold - cost),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (isAdvanced) {
                updates["advancedPotions"] = currentCount + 1L
            } else {
                updates["basicPotions"] = currentCount + 1L
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun purchaseOrEquipEquipment(
        userId: String,
        profile: HeroProfile,
        item: EquipmentItem,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val alreadyOwned = profile.ownedItemIds.contains(item.id)
            var updatedGold = profile.gold
            var updatedOwned = profile.ownedItemIds

            if (!alreadyOwned) {
                require(item.shopAvailable && item.priceGold > 0) { "Este objeto solo se obtiene en cofres de botín." }
                require(profile.gold >= item.priceGold) { "Necesitas ${item.priceGold} de oro." }
                require(profile.ownedItemIds.size < 50) { "Armería llena." }
                updatedGold -= item.priceGold
                updatedOwned = (profile.ownedItemIds + item.id).distinct()
            }

            val updates = mutableMapOf<String, Any>(
                "gold" to updatedGold,
                "ownedItemIds" to updatedOwned,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            when (item.slot) {
                EquipmentSlot.WEAPON -> updates["equippedWeaponId"] = item.id
                EquipmentSlot.ARMOR -> updates["equippedArmorId"] = item.id
            }

            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun openMysteryLootChest(
        userId: String,
        profile: HeroProfile,
        rolledItem: EquipmentItem,
    ): Result<Boolean> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            require(profile.gold >= GameData.MYSTERY_CHEST_COST) {
                "Necesitas ${GameData.MYSTERY_CHEST_COST} de oro."
            }
            val alreadyOwned = profile.ownedItemIds.contains(rolledItem.id)
            val updatedOwned = if (alreadyOwned || profile.ownedItemIds.size >= 50) {
                profile.ownedItemIds
            } else {
                profile.ownedItemIds + rolledItem.id
            }
            // Duplicate items convert into a 25 gold salvage refund
            val finalGold = if (alreadyOwned) {
                profile.gold - GameData.MYSTERY_CHEST_COST + 25L
            } else {
                profile.gold - GameData.MYSTERY_CHEST_COST
            }

            val updates = mutableMapOf<String, Any>(
                "gold" to finalGold.coerceAtLeast(0L),
                "ownedItemIds" to updatedOwned,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (!alreadyOwned) {
                when (rolledItem.slot) {
                    EquipmentSlot.WEAPON -> if (profile.equippedWeaponId.isBlank()) updates["equippedWeaponId"] = rolledItem.id
                    EquipmentSlot.ARMOR -> if (profile.equippedArmorId.isBlank()) updates["equippedArmorId"] = rolledItem.id
                }
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success(alreadyOwned)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun logWorkoutSession(
        userId: String,
        profile: HeroProfile,
        activity: ActivityType,
        durationMinutes: Int,
        distanceKm: Double,
        notes: String,
    ): Result<Pair<Int, Int>> {
        val userDocPath = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val clampedMinutes = durationMinutes.coerceIn(1, 600)
            val clampedDistance = distanceKm.coerceIn(0.0, 500.0)
            val cleanNotes = notes.trim().take(160)

            val prevCharges = profile.actionCharges.toInt()
            val maxCharges = profile.maxCharges.toInt()
            val newCharges = min(maxCharges, prevCharges + 1)
            val chargesEarned = (newCharges - prevCharges).coerceAtLeast(0)
            val goldEarned = GameData.walkingGoldForDistance(clampedDistance)

            val heroRef = db.collection("users").document(uid)
            val workoutRef = heroRef.collection("workouts").document()

            val batch = db.batch()
            batch.set(
                workoutRef,
                mapOf(
                    "userId" to uid,
                    "activityType" to activity.key,
                    "durationMinutes" to clampedMinutes.toLong(),
                    "distanceKm" to clampedDistance,
                    "chargesEarned" to chargesEarned.toLong(),
                    "goldEarned" to goldEarned.toLong(),
                    "notes" to cleanNotes,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                heroRef,
                mapOf(
                    "actionCharges" to newCharges.toLong(),
                    "gold" to (profile.gold + goldEarned).coerceAtMost(1_000_000L),
                    "totalWorkouts" to (profile.totalWorkouts + 1L),
                    "totalDistanceKm" to (profile.totalDistanceKm + clampedDistance),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(chargesEarned to goldEarned)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userDocPath)
            Result.failure(e)
        }
    }
}
