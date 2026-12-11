package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.BattleRewardResult
import com.example.data.GymQuestRepository
import com.example.data.HeroProfile
import com.example.data.UpgradeType
import com.example.data.WorkoutSession
import com.example.game.ActionType
import com.example.game.ActivityType
import com.example.game.AttributeType
import com.example.game.CombatEngine
import com.example.game.CombatOutcome
import com.example.game.CombatState
import com.example.game.EnemyDefinition
import com.example.game.EquipmentItem
import com.example.game.GameData
import com.example.game.HeroCombatStats
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class LootChestReveal(
    val item: EquipmentItem,
    val isDuplicate: Boolean,
)

data class WorkoutTimerState(
    val isRunning: Boolean = false,
    val elapsedSeconds: Int = 0,
    val selectedActivity: ActivityType = ActivityType.WEIGHT_TRAINING,
)

class GymQuestViewModel(
    private val repository: GymQuestRepository,
    private val currentUserId: String,
    private val initialDisplayName: String?,
) : ViewModel() {

    val heroState: StateFlow<UiState<HeroProfile>> = repository.observeHeroProfile(currentUserId)
        .map<HeroProfile?, UiState<HeroProfile>> { profile ->
            if (profile == null) UiState.Loading else UiState.Success(profile)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing hero profile", rootError)
            emit(UiState.Error(rootError.message ?: "No se pudo cargar el perfil del héroe."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    val workoutsState: StateFlow<UiState<List<WorkoutSession>>> = repository.observeWorkouts(currentUserId)
        .map<List<WorkoutSession>, UiState<List<WorkoutSession>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing workouts", rootError)
            emit(UiState.Error(rootError.message ?: "No se pudieron cargar los entrenamientos."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    private val _combatState = MutableStateFlow<CombatState?>(null)
    val combatState: StateFlow<CombatState?> = _combatState.asStateFlow()

    private val _battleReward = MutableStateFlow<BattleRewardResult?>(null)
    val battleReward: StateFlow<BattleRewardResult?> = _battleReward.asStateFlow()

    private val _lootReveal = MutableStateFlow<LootChestReveal?>(null)
    val lootReveal: StateFlow<LootChestReveal?> = _lootReveal.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _timerState = MutableStateFlow(WorkoutTimerState())
    val timerState: StateFlow<WorkoutTimerState> = _timerState.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureHeroProfile(currentUserId, initialDisplayName)
                .onFailure { err ->
                    _feedbackMessage.value = err.localizedMessage ?: "Error al inicializar tu héroe."
                }
        }
    }

    fun computeHeroStats(profile: HeroProfile): HeroCombatStats {
        val weapon = GameData.findEquipment(profile.equippedWeaponId)
        val armor = GameData.findEquipment(profile.equippedArmorId)
        return CombatEngine.computeHeroStats(
            level = profile.level.toInt(),
            vit = profile.vit.toInt(),
            str = profile.str.toInt(),
            defAttr = profile.defAttr.toInt(),
            actionsPerTurn = profile.actionsPerTurn.toInt(),
            equippedWeapon = weapon,
            equippedArmor = armor,
        )
    }

    fun startEncounter(enemy: EnemyDefinition) {
        val profile = (heroState.value as? UiState.Success)?.data ?: return
        if (profile.actionCharges < 1L) {
            _feedbackMessage.value = "Sin cargas de acción. Registra un entrenamiento en la pestaña Entreno."
            return
        }
        if (_isBusy.value) return

        viewModelScope.launch {
            _isBusy.value = true
            repository.spendChargeForBattle(currentUserId, profile)
                .onSuccess {
                    _battleReward.value = null
                    val stats = computeHeroStats(profile)
                    _combatState.value = CombatEngine.startCombat(
                        enemy = enemy,
                        stats = stats,
                        basicPotions = profile.basicPotions.toInt(),
                        advancedPotions = profile.advancedPotions.toInt(),
                    )
                }
                .onFailure { err ->
                    _feedbackMessage.value = err.localizedMessage ?: "No se pudo iniciar el combate."
                }
            _isBusy.value = false
        }
    }

    fun performCombatAction(action: ActionType) {
        val current = _combatState.value ?: return
        if (current.outcome != CombatOutcome.ONGOING) return
        val next = CombatEngine.performPlayerAction(current, action)
        _combatState.value = next

        if (next.outcome != CombatOutcome.ONGOING) {
            finalizeCombat(next)
        }
    }

    fun drinkCombatPotion(isAdvanced: Boolean) {
        val current = _combatState.value ?: return
        val updated = CombatEngine.usePotion(current, isAdvanced)
        _combatState.value = updated
    }

    private fun finalizeCombat(finalState: CombatState) {
        val profile = (heroState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            if (finalState.outcome == CombatOutcome.VICTORY) {
                repository.recordBattleVictory(
                    userId = currentUserId,
                    profile = profile,
                    enemy = finalState.enemy,
                    remainingBasicPotions = finalState.basicPotionsLeft,
                    remainingAdvancedPotions = finalState.advancedPotionsLeft,
                ).onSuccess { reward ->
                    _battleReward.value = reward
                }.onFailure { err ->
                    _feedbackMessage.value = err.localizedMessage ?: "Error al guardar la victoria."
                }
            } else {
                repository.refundChargeOnDefeat(
                    userId = currentUserId,
                    profile = profile,
                    remainingBasicPotions = finalState.basicPotionsLeft,
                    remainingAdvancedPotions = finalState.advancedPotionsLeft,
                ).onFailure { err ->
                    _feedbackMessage.value = err.localizedMessage ?: "Error al reembolsar la carga."
                }
            }
        }
    }

    fun retryCurrentEncounter() {
        val enemy = _combatState.value?.enemy ?: return
        _combatState.value = null
        _battleReward.value = null
        startEncounter(enemy)
    }

    fun exitCombat() {
        _combatState.value = null
        _battleReward.value = null
    }

    fun allocateAttribute(attribute: AttributeType) {
        val profile = (heroState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.allocateAttribute(currentUserId, profile, attribute)
                .onFailure { err ->
                    _feedbackMessage.value = err.localizedMessage ?: "Error al asignar punto."
                }
        }
    }

    fun buyUpgrade(upgradeType: UpgradeType) {
        val profile = (heroState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.purchaseUpgrade(currentUserId, profile, upgradeType)
                .onSuccess {
                    _feedbackMessage.value = "¡Mejora desbloqueada!"
                }
                .onFailure { err ->
                    _feedbackMessage.value = err.localizedMessage ?: "No se pudo comprar la mejora."
                }
        }
    }

    fun buyPotion(isAdvanced: Boolean) {
        val profile = (heroState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.purchasePotion(currentUserId, profile, isAdvanced)
                .onSuccess {
                    _feedbackMessage.value = if (isAdvanced) "Poción Avanzada añadida." else "Poción Básica añadida."
                }
                .onFailure { err ->
                    _feedbackMessage.value = err.localizedMessage ?: "Error al comprar poción."
                }
        }
    }

    fun buyOrEquipItem(item: EquipmentItem) {
        val profile = (heroState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.purchaseOrEquipEquipment(currentUserId, profile, item)
                .onSuccess {
                    _feedbackMessage.value = "${item.name} equipado."
                }
                .onFailure { err ->
                    _feedbackMessage.value = err.localizedMessage ?: "Error al equipar objeto."
                }
        }
    }

    fun openMysteryChest() {
        val profile = (heroState.value as? UiState.Success)?.data ?: return
        if (profile.gold < GameData.MYSTERY_CHEST_COST) {
            _feedbackMessage.value = "Necesitas ${GameData.MYSTERY_CHEST_COST} de oro para abrir el cofre."
            return
        }
        val rarity = GameData.rollLootRarity(Random.nextDouble())
        val rolledItem = GameData.rollEquipmentForRarity(rarity, Random.nextInt(100))
        viewModelScope.launch {
            repository.openMysteryLootChest(currentUserId, profile, rolledItem)
                .onSuccess { isDuplicate ->
                    _lootReveal.value = LootChestReveal(rolledItem, isDuplicate)
                }
                .onFailure { err ->
                    _feedbackMessage.value = err.localizedMessage ?: "Error al abrir cofre."
                }
        }
    }

    fun dismissLootReveal() {
        _lootReveal.value = null
    }

    fun selectTimerActivity(activity: ActivityType) {
        _timerState.value = _timerState.value.copy(selectedActivity = activity)
    }

    fun toggleWorkoutTimer() {
        val current = _timerState.value
        if (current.isRunning) {
            timerJob?.cancel()
            timerJob = null
            _timerState.value = current.copy(isRunning = false)
        } else {
            _timerState.value = current.copy(isRunning = true)
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    _timerState.value = _timerState.value.copy(
                        elapsedSeconds = _timerState.value.elapsedSeconds + 1
                    )
                }
            }
        }
    }

    fun resetWorkoutTimer() {
        timerJob?.cancel()
        timerJob = null
        _timerState.value = _timerState.value.copy(isRunning = false, elapsedSeconds = 0)
    }

    fun logWorkout(
        activity: ActivityType,
        durationMinutes: Int,
        distanceKm: Double,
        notes: String,
    ) {
        val profile = (heroState.value as? UiState.Success)?.data ?: return
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            repository.logWorkoutSession(
                userId = currentUserId,
                profile = profile,
                activity = activity,
                durationMinutes = durationMinutes,
                distanceKm = distanceKm,
                notes = notes,
            ).onSuccess { (chargesEarned, goldEarned) ->
                resetWorkoutTimer()
                val msg = buildString {
                    append("¡Entreno registrado!")
                    if (chargesEarned > 0) append(" +$chargesEarned carga")
                    else append(" (cargas al máximo)")
                    if (goldEarned > 0) append(" · +$goldEarned oro por distancia")
                }
                _feedbackMessage.value = msg
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Error al guardar el entrenamiento."
            }
            _isBusy.value = false
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    companion object {
        private const val TAG = "GymQuestVM"
        private const val STOP_TIMEOUT_MILLIS = 5000L

        fun provideFactory(userId: String, displayName: String?) = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GymQuestViewModel(GymQuestRepository(db), userId, displayName)
            }
        }
    }
}
