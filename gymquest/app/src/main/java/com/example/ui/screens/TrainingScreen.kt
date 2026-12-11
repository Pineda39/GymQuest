package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.HeroProfile
import com.example.data.WorkoutSession
import com.example.game.ActivityType
import com.example.game.GameData
import com.example.ui.UiState
import com.example.ui.WorkoutTimerState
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
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.max

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrainingScreen(
    profile: HeroProfile,
    workoutsState: UiState<List<WorkoutSession>>,
    timerState: WorkoutTimerState,
    isBusy: Boolean,
    onSelectActivity: (ActivityType) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onLogWorkout: (ActivityType, Int, Double, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var durationInput by remember { mutableStateOf("30") }
    var distanceInput by remember { mutableStateOf("0") }
    var notesInput by remember { mutableStateOf("") }

    val parsedDuration = durationInput.toIntOrNull()?.coerceIn(1, 600) ?: 30
    val parsedDistance = distanceInput.replace(",", ".").toDoubleOrNull()?.coerceIn(0.0, 500.0) ?: 0.0
    val walkingGoldPreview = GameData.walkingGoldForDistance(parsedDistance)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SolariaObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Surface(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SolariaBasalt,
                border = BorderStroke(1.dp, SolariaGold.copy(alpha = 0.45f)),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "CUARTEL DE ENTRENO",
                                style = MaterialTheme.typography.labelSmall,
                                color = SolariaGoldLight,
                            )
                            Text(
                                text = "Forja tus Cargas",
                                style = MaterialTheme.typography.headlineLarge,
                                color = SolariaParchment,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SolariaSlate,
                            border = BorderStroke(1.dp, SolariaGold),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Filled.Bolt, null, tint = SolariaGold, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "${profile.actionCharges} / ${profile.maxCharges}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SolariaParchment,
                                )
                            }
                        }
                    }

                    Text(
                        text = "Cada sesión real genera +1 Carga de Acción. Caminar o correr otorga oro extra: 2 km (+5), 4 km (+10), 6+ km (+15).",
                        style = MaterialTheme.typography.bodySmall,
                        color = SolariaAsh,
                    )
                }
            }
        }

        // Live Chronometer Card
        item {
            val mins = timerState.elapsedSeconds / 60
            val secs = timerState.elapsedSeconds % 60
            val formattedTime = String.format(Locale.getDefault(), "%02d:%02d", mins, secs)

            Surface(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SolariaBasalt,
                border = BorderStroke(1.dp, SolariaBorder),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.Timer, null, tint = SolariaGold)
                            Text(
                                text = "Cronómetro en vivo",
                                style = MaterialTheme.typography.titleSmall,
                                color = SolariaParchment,
                            )
                        }
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (timerState.isRunning) SolariaEmerald else SolariaGoldLight,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onToggleTimer,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (timerState.isRunning) SolariaCrimson else SolariaEmerald,
                                contentColor = SolariaObsidian,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("timer_toggle_button"),
                        ) {
                            Icon(
                                imageVector = if (timerState.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (timerState.isRunning) "Pausar" else "Iniciar", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onResetTimer,
                            border = BorderStroke(1.dp, SolariaBorder),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Icon(Icons.Filled.Replay, contentDescription = "Reiniciar", tint = SolariaAsh)
                        }
                        if (timerState.elapsedSeconds > 0) {
                            OutlinedButton(
                                onClick = {
                                    val computedMins = max(1, (timerState.elapsedSeconds + 59) / 60)
                                    durationInput = computedMins.toString()
                                    onLogWorkout(
                                        timerState.selectedActivity,
                                        computedMins,
                                        parsedDistance,
                                        notesInput,
                                    )
                                },
                                enabled = !isBusy,
                                border = BorderStroke(1.dp, SolariaGold),
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text("Guardar", color = SolariaGold)
                            }
                        }
                    }
                }
            }
        }

        // Activity Selector + Manual Log Card
        item {
            Surface(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SolariaBasalt,
                border = BorderStroke(1.dp, SolariaBorder),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Registrar Sesión de Entrenamiento",
                        style = MaterialTheme.typography.titleMedium,
                        color = SolariaParchment,
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ActivityType.entries.forEach { activity ->
                            val selected = timerState.selectedActivity == activity
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectActivity(activity) },
                                label = { Text(activity.label, style = MaterialTheme.typography.bodySmall) },
                                leadingIcon = if (selected) {
                                    { Icon(Icons.Filled.Check, null, modifier = Modifier.size(15.dp)) }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SolariaGold.copy(alpha = 0.22f),
                                    selectedLabelColor = SolariaGoldLight,
                                    selectedLeadingIconColor = SolariaGold,
                                    containerColor = SolariaSlate,
                                    labelColor = SolariaAsh,
                                ),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = durationInput,
                            onValueChange = { durationInput = it.filter { ch -> ch.isDigit() }.take(3) },
                            label = { Text("Minutos") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = solariaTextFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("workout_duration_input"),
                        )
                        OutlinedTextField(
                            value = distanceInput,
                            onValueChange = { raw ->
                                distanceInput = raw.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }.take(6)
                            },
                            label = { Text("Distancia (km)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            colors = solariaTextFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("workout_distance_input"),
                        )
                    }

                    if (walkingGoldPreview > 0) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SolariaGold.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, SolariaGold.copy(alpha = 0.4f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.AutoMirrored.Filled.DirectionsWalk, null, tint = SolariaGold, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Bonus de caminata/distancia: +$walkingGoldPreview oro",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SolariaGoldLight,
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it.take(160) },
                        label = { Text("Notas (opcional)") },
                        placeholder = { Text("Ej: 5x5 sentadillas o ruta por el parque") },
                        singleLine = true,
                        colors = solariaTextFieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Button(
                        onClick = {
                            onLogWorkout(
                                timerState.selectedActivity,
                                parsedDuration,
                                parsedDistance,
                                notesInput,
                            )
                            notesInput = ""
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SolariaGold,
                            contentColor = SolariaOnGold,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("log_workout_button"),
                    ) {
                        Icon(Icons.Filled.FitnessCenter, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (profile.actionCharges < profile.maxCharges) {
                                "Registrar Sesión (+1 Carga)"
                            } else {
                                "Registrar Sesión (Cargas llenas)"
                            },
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        // History Header
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Historial de Sesiones (${profile.totalWorkouts})",
                    style = MaterialTheme.typography.titleMedium,
                    color = SolariaParchment,
                )
                Text(
                    text = String.format(Locale.getDefault(), "%.1f km totales", profile.totalDistanceKm),
                    style = MaterialTheme.typography.labelSmall,
                    color = SolariaGoldLight,
                )
            }
        }

        when (workoutsState) {
            is UiState.Loading -> {
                item {
                    Text(
                        text = "Cargando historial...",
                        style = MaterialTheme.typography.bodySmall,
                        color = SolariaAsh,
                    )
                }
            }

            is UiState.Error -> {
                item {
                    Text(
                        text = workoutsState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = SolariaCrimson,
                    )
                }
            }

            is UiState.Success -> {
                val list = workoutsState.data
                if (list.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .widthIn(max = 640.dp)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = SolariaBasalt,
                            border = BorderStroke(1.dp, SolariaBorder),
                        ) {
                            Box(
                                modifier = Modifier.padding(24.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Aún no has registrado entrenamientos. ¡Completa tu primera sesión para ganar cargas y oro!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SolariaAsh,
                                )
                            }
                        }
                    }
                } else {
                    items(list, key = { it.id }) { session ->
                        WorkoutHistoryCard(session = session)
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkoutHistoryCard(session: WorkoutSession) {
    val activityLabel = ActivityType.entries.firstOrNull { it.key == session.activityType }?.label
        ?: session.activityType
    val dateStr = session.createdAt?.toDate()?.let {
        SimpleDateFormat("dd MMM · HH:mm", Locale.getDefault()).format(it)
    } ?: "Ahora"

    Surface(
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = SolariaBasalt,
        border = BorderStroke(1.dp, SolariaBorder),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = activityLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = SolariaParchment,
                )
                Text(
                    text = "$dateStr · ${session.durationMinutes} min" +
                        if (session.distanceKm > 0.0) " · ${String.format(Locale.getDefault(), "%.1f", session.distanceKm)} km" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = SolariaAsh,
                )
                if (session.notes.isNotBlank()) {
                    Text(
                        text = session.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = SolariaGoldLight.copy(alpha = 0.85f),
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                if (session.chargesEarned > 0L) {
                    Text(
                        text = "+${session.chargesEarned} Carga",
                        style = MaterialTheme.typography.labelSmall,
                        color = SolariaEmerald,
                    )
                }
                if (session.goldEarned > 0L) {
                    Text(
                        text = "+${session.goldEarned} Oro",
                        style = MaterialTheme.typography.labelSmall,
                        color = SolariaGold,
                    )
                }
            }
        }
    }
}

@Composable
private fun solariaTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = SolariaGold,
    unfocusedBorderColor = SolariaBorder,
    focusedLabelColor = SolariaGold,
    unfocusedLabelColor = SolariaAsh,
    focusedTextColor = SolariaParchment,
    unfocusedTextColor = SolariaParchment,
    cursorColor = SolariaGold,
)
