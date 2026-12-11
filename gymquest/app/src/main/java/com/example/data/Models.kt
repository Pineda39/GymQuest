package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class HeroProfile(
    val userId: String = "",
    val displayName: String = "Aventurero",
    val level: Long = 1L,
    val xp: Long = 0L,
    val gold: Long = 0L,
    val vit: Long = 0L,
    val str: Long = 0L,
    val defAttr: Long = 0L,
    val unspentPoints: Long = 0L,
    val actionCharges: Long = 1L,
    val maxCharges: Long = 1L,
    val actionsPerTurn: Long = 1L,
    val basicPotions: Long = 0L,
    val advancedPotions: Long = 0L,
    val equippedWeaponId: String = "",
    val equippedArmorId: String = "",
    val ownedItemIds: List<String> = emptyList(),
    val defeatedEnemyIds: List<String> = emptyList(),
    val totalWorkouts: Long = 0L,
    val totalDistanceKm: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WorkoutSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val activityType: String = "WEIGHT_TRAINING",
    val durationMinutes: Long = 30L,
    val distanceKm: Double = 0.0,
    val chargesEarned: Long = 1L,
    val goldEarned: Long = 0L,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
