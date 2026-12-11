package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Hardware
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsKabaddi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.GymQuestViewModel
import com.example.ui.UiState
import com.example.ui.components.AuthScreen
import com.example.ui.components.signOut
import com.example.ui.screens.AdventureScreen
import com.example.ui.screens.CombatArenaScreen
import com.example.ui.screens.ForgeScreen
import com.example.ui.screens.HeroScreen
import com.example.ui.screens.TrainingScreen
import com.example.ui.theme.GymQuestTheme
import com.example.ui.theme.SolariaAsh
import com.example.ui.theme.SolariaBasalt
import com.example.ui.theme.SolariaCrimson
import com.example.ui.theme.SolariaGold
import com.example.ui.theme.SolariaObsidian
import com.example.ui.theme.SolariaParchment
import com.example.ui.theme.SolariaSlate
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private enum class GymQuestDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    ADVENTURE("adventure", "Aventura", Icons.Filled.SportsKabaddi, Icons.Outlined.SportsKabaddi, "nav_adventure"),
    TRAINING("training", "Entreno", Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter, "nav_training"),
    HERO("hero", "Héroe", Icons.Filled.Person, Icons.Outlined.Person, "nav_hero"),
    FORGE("forge", "Forja", Icons.Filled.Hardware, Icons.Outlined.Hardware, "nav_forge"),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GymQuestTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            GymQuestAuthenticatedShell(
                currentUserId = user.uid,
                displayName = user.displayName,
            )
        }
    }
}

@Composable
private fun GymQuestAuthenticatedShell(
    currentUserId: String,
    displayName: String?,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: GymQuestViewModel = viewModel(
        key = currentUserId,
        factory = GymQuestViewModel.provideFactory(currentUserId, displayName),
    )

    val heroState by viewModel.heroState.collectAsStateWithLifecycle()
    val workoutsState by viewModel.workoutsState.collectAsStateWithLifecycle()
    val combatState by viewModel.combatState.collectAsStateWithLifecycle()
    val battleReward by viewModel.battleReward.collectAsStateWithLifecycle()
    val lootReveal by viewModel.lootReveal.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearFeedback()
    }

    val activeCombat = combatState
    if (activeCombat != null) {
        CombatArenaScreen(
            combatState = activeCombat,
            rewardResult = battleReward,
            onAction = viewModel::performCombatAction,
            onDrinkPotion = viewModel::drinkCombatPotion,
            onRetry = viewModel::retryCurrentEncounter,
            onExitCombat = viewModel::exitCombat,
        )
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = SolariaObsidian,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = SolariaBasalt,
                contentColor = SolariaParchment,
            ) {
                GymQuestDestination.entries.forEach { dest ->
                    val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(dest.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = dest.label,
                            )
                        },
                        label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SolariaGold,
                            selectedTextColor = SolariaGold,
                            indicatorColor = SolariaSlate,
                            unselectedIconColor = SolariaAsh,
                            unselectedTextColor = SolariaAsh,
                        ),
                        modifier = Modifier.testTag(dest.testTag),
                    )
                }
            }
        },
    ) { innerPadding ->
        when (val state = heroState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(SolariaObsidian),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(color = SolariaGold)
                        Text("Invocando a tu héroe en Solaria...", color = SolariaAsh)
                    }
                }
            }

            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = state.message,
                        color = SolariaCrimson,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }

            is UiState.Success -> {
                val profile = state.data
                val stats = viewModel.computeHeroStats(profile)

                NavHost(
                    navController = navController,
                    startDestination = GymQuestDestination.ADVENTURE.route,
                    modifier = Modifier.padding(innerPadding),
                ) {
                    composable(GymQuestDestination.ADVENTURE.route) {
                        AdventureScreen(
                            profile = profile,
                            stats = stats,
                            isBusy = isBusy,
                            onFightEnemy = viewModel::startEncounter,
                            onGoToTraining = {
                                navController.navigate(GymQuestDestination.TRAINING.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                        )
                    }

                    composable(GymQuestDestination.TRAINING.route) {
                        TrainingScreen(
                            profile = profile,
                            workoutsState = workoutsState,
                            timerState = timerState,
                            isBusy = isBusy,
                            onSelectActivity = viewModel::selectTimerActivity,
                            onToggleTimer = viewModel::toggleWorkoutTimer,
                            onResetTimer = viewModel::resetWorkoutTimer,
                            onLogWorkout = viewModel::logWorkout,
                        )
                    }

                    composable(GymQuestDestination.HERO.route) {
                        HeroScreen(
                            profile = profile,
                            stats = stats,
                            onAllocateAttribute = viewModel::allocateAttribute,
                            onEquipItem = viewModel::buyOrEquipItem,
                            onSignOut = {
                                signOut(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                )
                            },
                        )
                    }

                    composable(GymQuestDestination.FORGE.route) {
                        ForgeScreen(
                            profile = profile,
                            lootReveal = lootReveal,
                            onBuyUpgrade = viewModel::buyUpgrade,
                            onBuyPotion = viewModel::buyPotion,
                            onBuyOrEquipItem = viewModel::buyOrEquipItem,
                            onOpenMysteryChest = viewModel::openMysteryChest,
                            onDismissLootReveal = viewModel::dismissLootReveal,
                        )
                    }
                }
            }
        }
    }
}
