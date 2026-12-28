@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.commanderachievements.views

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults.TrailingIcon
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices.PIXEL_7_PRO
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.commanderachievements.models.Achievement
import com.example.commanderachievements.models.Player
import com.example.commanderachievements.ui.theme.CommanderAchievementsTheme
import com.example.commanderachievements.viewmodels.GameViewModel

@Composable
fun GameView(
    gameViewModel: GameViewModel = hiltViewModel(),
    initialPlayerNames: List<String> = emptyList(),
    initialPlayerScores: Map<String, Int> = emptyMap(),
    completedAchievementsById: Map<String, String> = emptyMap(),
    onAchievementClick: (Achievement, String?, String) -> Unit = { _, _, _ -> },
    onRefreshTapped: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    val achievements by gameViewModel.randomAchievements.collectAsState()
    val loadError by gameViewModel.loadError.collectAsState()

    val displayedPlayers = remember(initialPlayerNames, initialPlayerScores) {
        initialPlayerNames.take(6).mapIndexed { index, name ->
            val playerID = "player-${index + 1}"
            Player(
                id = playerID,
                playerName = name,
                points = initialPlayerScores[playerID] ?: 0
            )
        }
    }

    var hasLoadedAchievements by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(hasLoadedAchievements) {
        if (!hasLoadedAchievements) {
            hasLoadedAchievements = true
            gameViewModel.refreshRandomAchievements()
        }
    }

    GameContent(
        achievements = achievements,
        displayedPlayers = displayedPlayers,
        completedAchievementsById = completedAchievementsById,
        loadError = loadError,
        onRefreshClick = {
            gameViewModel.refreshRandomAchievements()
            onRefreshTapped()
        },
        onAchievementClick = onAchievementClick,
        onHomeClick = onLogoutClick
    )
}

@Composable
private fun GameContent(
    achievements: List<Achievement>,
    displayedPlayers: List<Player>,
    completedAchievementsById: Map<String, String>,
    loadError: String?,
    onRefreshClick: () -> Unit,
    onAchievementClick: (Achievement, String?, String) -> Unit,
    onHomeClick: () -> Unit
) {
    var showingSettingsSheet by rememberSaveable { mutableStateOf(false) }
    var showingExitConfirmation by rememberSaveable { mutableStateOf(false) }
    var activeScoringPlayerID by rememberSaveable { mutableStateOf<String?>(displayedPlayers.firstOrNull()?.id) }

    val leftPlayers = remember(displayedPlayers) { displayedPlayers.take(3) }
    val rightPlayers = remember(displayedPlayers) { displayedPlayers.drop(3).take(3) }
    val scrollState = rememberScrollState()
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val activeScoringPlayerName = remember(displayedPlayers, activeScoringPlayerID) {
        val selected = displayedPlayers.firstOrNull { it.id == activeScoringPlayerID }
        selected?.playerName?.trim().takeUnless { it.isNullOrEmpty() } ?: "No Active Player"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Game", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { showingExitConfirmation = true }) {
                        Icon(Icons.Default.Home, contentDescription = "Home")
                    }
                },
                actions = {
                    IconButton(onClick = onRefreshClick) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh Achievements")
                    }
                    IconButton(onClick = { showingSettingsSheet = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scrollState)
        ) {
            if (isLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    PlayersColumn(
                        title = "Players 1 - 3",
                        players = leftPlayers,
                        maxRows = 3,
                        modifier = Modifier.weight(1f)
                    )

                    AchievementsColumn(
                        achievements = achievements,
                        displayedPlayers = displayedPlayers,
                        completedAchievementsById = completedAchievementsById,
                        activeScoringPlayerName = activeScoringPlayerName,
                        activeScoringPlayerID = activeScoringPlayerID,
                        onScoringPlayerSelected = { activeScoringPlayerID = it },
                        onAchievementClick = onAchievementClick,
                        loadError = loadError,
                        modifier = Modifier.weight(1f)
                    )

                    PlayersColumn(
                        title = "Players 4 - 6",
                        players = rightPlayers,
                        maxRows = 3,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    AchievementsColumn(
                        achievements = achievements,
                        displayedPlayers = displayedPlayers,
                        completedAchievementsById = completedAchievementsById,
                        activeScoringPlayerName = activeScoringPlayerName,
                        activeScoringPlayerID = activeScoringPlayerID,
                        onScoringPlayerSelected = { activeScoringPlayerID = it },
                        onAchievementClick = onAchievementClick,
                        loadError = loadError,
                        modifier = Modifier.fillMaxWidth()
                    )

                    PlayersColumn(
                        title = "Players",
                        players = displayedPlayers,
                        maxRows = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (showingExitConfirmation) {
        AlertDialog(
            onDismissRequest = { showingExitConfirmation = false },
            title = { Text("Leave Game?") },
            text = { Text("Are you sure you want to go back to game creation?") },
            confirmButton = {
                TextButton(onClick = {
                    showingExitConfirmation = false
                    onHomeClick()
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showingExitConfirmation = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showingSettingsSheet) {
        ModalBottomSheet(onDismissRequest = { showingSettingsSheet = false }) {
            Text(
                text = "No configurable game settings yet.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            )
        }
    }
}

@Composable
private fun AchievementsColumn(
    achievements: List<Achievement>,
    displayedPlayers: List<Player>,
    completedAchievementsById: Map<String, String>,
    activeScoringPlayerName: String,
    activeScoringPlayerID: String?,
    onScoringPlayerSelected: (String) -> Unit,
    onAchievementClick: (Achievement, String?, String) -> Unit,
    loadError: String?,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Achievements", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

            if (displayedPlayers.isNotEmpty()) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = "Scoring: $activeScoringPlayerName",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        displayedPlayers.forEach { player ->
                            val playerID = player.id.orEmpty()
                            val playerName = player.playerName?.trim().takeUnless { it.isNullOrEmpty() } ?: "Unnamed Player"
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (playerID == activeScoringPlayerID) {
                                            "✓ $playerName"
                                        } else {
                                            playerName
                                        }
                                    )
                                },
                                onClick = {
                                    onScoringPlayerSelected(playerID)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            if (achievements.isEmpty()) {
                Text(
                    text = loadError ?: "No active achievements loaded yet.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    achievements.forEach { achievement ->
                        ElevatedCard(
                            onClick = {
                                onAchievementClick(
                                    achievement,
                                    activeScoringPlayerID,
                                    activeScoringPlayerName
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val completedByPlayerName = completedAchievementsById[achievement.id]
                                Text(achievement.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = achievement.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (completedByPlayerName != null) {
                                    Text(
                                        text = "Achievement Completed • $completedByPlayerName",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    text = buildString {
                                        if (achievement.category.isNotBlank()) append(achievement.category)
                                        if (achievement.rarity.isNotBlank()) {
                                            if (isNotEmpty()) append(" • ")
                                            append(achievement.rarity)
                                        }
                                        if (isNotEmpty()) append(" • ")
                                        append("${achievement.points} pts")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayersColumn(
    title: String,
    players: List<Player>,
    maxRows: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            repeat(maxRows) { index ->
                if (index < players.size) {
                    val player = players[index]
                    val id = player.id.orEmpty()
                    val name = player.playerName?.trim().takeUnless { it.isNullOrEmpty() } ?: "Unnamed Player"
                    val score = player.points ?: 0
                    PlayerRow(name = name, score = score, accent = colorForPlayer(id))
                }
            }
        }
    }
}

@Composable
private fun PlayerRow(name: String, score: Int?, accent: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("▌", color = accent)
                Text(name, style = MaterialTheme.typography.titleSmall)
            }
            if (score != null) {
                Text(
                    text = "Score: $score",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun colorForPlayer(id: String): Color {
    val safeID = if (id.isBlank()) "unknown" else id
    val hue = ((safeID.hashCode().toLong() and 0xFFFFFFFFL) % 360L).toFloat()
    return Color.hsv(hue = hue, saturation = 0.62f, value = 0.95f)
}

@Preview(showBackground = true, device = PIXEL_7_PRO, showSystemUi = true)
@Composable
private fun GameViewPreview() {
    CommanderAchievementsTheme {
        GameContent(
            achievements = listOf(
                Achievement(
                    id = "1",
                    title = "First Blood",
                    description = "Deal combat damage first.",
                    rarity = "Common",
                    category = "Combat",
                    points = 2,
                    reward = "First Blood Reward"
                ),
                Achievement(
                    id = "2",
                    title = "Big Mana",
                    description = "Produce 10 mana in one turn.",
                    rarity = "Rare",
                    category = "Ramp",
                    points = 4,
                    reward = "Mana Boost"
                ),
                Achievement(
                    id = "3",
                    title = "Token Swarm",
                    description = "Create 12 or more creature tokens.",
                    rarity = "Mythic",
                    category = "Tokens",
                    points = 6,
                    reward = "Token Mastery"
                )
            ),
            displayedPlayers = listOf(
                Player(id = "p1", playerName = "Alyssa"),
                Player(id = "p2", playerName = "Derek"),
                Player(id = "p3", playerName = "Nadia"),
                Player(id = "p4", playerName = "Marcus")
            ),
            completedAchievementsById = mapOf("2" to "Derek"),
            loadError = null,
            onRefreshClick = {},
            onAchievementClick = { _, _, _ -> },
            onHomeClick = {}
        )
    }
}