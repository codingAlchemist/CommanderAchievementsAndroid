@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.commanderachievements.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.commanderachievements.components.DragonBackgroundBox
import com.example.commanderachievements.ui.theme.CommanderAchievementsTheme

@Composable
fun GameCreationView(
    showBackButton: Boolean = true,
    onBackClick: () -> Unit = {},
    onStartGame: (List<String>) -> Unit = {}
) {
    val focusManager = LocalFocusManager.current
    var playerCount by remember { mutableIntStateOf(4) }
    var playerNameInput by remember { mutableStateOf("") }
    var players by remember { mutableStateOf(emptyList<String>()) }
    var editingPlayerIndex by remember { mutableStateOf<Int?>(null) }
    var editedPlayerName by remember { mutableStateOf("") }
    var showingEditPlayerAlert by remember { mutableStateOf(false) }

    LaunchedEffect(playerCount) {
        if (players.size > playerCount) {
            players = players.take(playerCount)
        }
    }

    val canAddPlayer = remember(playerNameInput, players, playerCount) {
        val trimmed = playerNameInput.trim()
        trimmed.isNotEmpty() && players.size < playerCount && players.none { it.equals(trimmed, ignoreCase = true) }
    }

    val canStartGame = remember(players, playerCount) {
        players.size == playerCount
    }

    val canSaveEditedPlayer = remember(editingPlayerIndex, editedPlayerName, players) {
        val index = editingPlayerIndex ?: return@remember false
        val trimmed = editedPlayerName.trim()
        if (trimmed.isEmpty()) return@remember false
        players.indices.filter { it != index }.none { players[it].equals(trimmed, ignoreCase = true) }
    }

    fun addPlayer() {
        val trimmed = playerNameInput.trim()
        if (canAddPlayer && trimmed.isNotEmpty()) {
            players = players + trimmed
            playerNameInput = ""
        }
    }

    fun beginEditingPlayer(index: Int) {
        if (index in players.indices) {
            editingPlayerIndex = index
            editedPlayerName = players[index]
            showingEditPlayerAlert = true
        }
    }

    fun resetEditingState() {
        editingPlayerIndex = null
        editedPlayerName = ""
        showingEditPlayerAlert = false
    }

    fun saveEditedPlayer() {
        val index = editingPlayerIndex
        if (canSaveEditedPlayer && index != null && index in players.indices) {
            val updated = players.toMutableList()
            updated[index] = editedPlayerName.trim()
            players = updated
            resetEditingState()
        }
    }

    fun removePlayer(index: Int) {
        if (index in players.indices) {
            val updated = players.toMutableList()
            updated.removeAt(index)
            players = updated
        }
    }

    if (showingEditPlayerAlert) {
        AlertDialog(
            onDismissRequest = { resetEditingState() },
            title = { Text("Edit Player", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Update the player's name.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = editedPlayerName,
                        onValueChange = { editedPlayerName = it },
                        label = { Text("Player Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { saveEditedPlayer() },
                    enabled = canSaveEditedPlayer
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { resetEditingState() }) {
                    Text("Cancel")
                }
            }
        )
    }

    DragonBackgroundBox {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            "Create Game",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    },
                    navigationIcon = if (showBackButton) {
                        {
                            Surface(
                                onClick = onBackClick,
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier
                                    .padding(start = 12.dp)
                                    .size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.ChevronLeft,
                                        contentDescription = "Back",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        {}
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        focusManager.clearFocus()
                    }
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Game Setup Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.65f)),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Game Setup",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        // Stepper Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Players", color = Color.White, style = MaterialTheme.typography.bodyLarge)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconButton(
                                    onClick = { if (playerCount > 2) playerCount-- },
                                    enabled = playerCount > 2
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "Decrease player count",
                                        tint = if (playerCount > 2) Color.White else Color.Gray
                                    )
                                }
                                Text(
                                    text = "$playerCount",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                IconButton(
                                    onClick = { if (playerCount < 6) playerCount++ },
                                    enabled = playerCount < 6
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Increase player count",
                                        tint = if (playerCount < 6) Color.White else Color.Gray
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.15f))

                        // Quick Select
                        Text(
                            text = "Quick Select",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (2..6).forEach { count ->
                                FilterChip(
                                    selected = playerCount == count,
                                    onClick = { playerCount = count },
                                    label = { Text("$count", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        containerColor = Color.White.copy(alpha = 0.1f),
                                        labelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }

                // Players Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.65f)),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Players (${players.size}/$playerCount)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        OutlinedTextField(
                            value = playerNameInput,
                            onValueChange = { playerNameInput = it },
                            label = { Text("Player Name") },
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.Person, contentDescription = null)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { addPlayer() }),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                                focusedLabelColor = MaterialTheme.colorScheme.primary,
                                unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
                                focusedLeadingIconColor = Color.White,
                                unfocusedLeadingIconColor = Color.White
                            )
                        )

                        Button(
                            onClick = { addPlayer() },
                            enabled = canAddPlayer,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Add Player")
                        }

                        Button(
                            onClick = { onStartGame(players) },
                            enabled = canStartGame,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 6.dp,
                                pressedElevation = 2.dp,
                                disabledElevation = 0.dp
                            ),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF2F80ED),
                                contentColor = Color.White,
                                disabledContainerColor = Color(0xFF2F80ED).copy(alpha = 0.4f),
                                disabledContentColor = Color.White.copy(alpha = 0.65f)
                            )
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Start Game",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.15f))

                        if (players.isEmpty()) {
                            Text(
                                text = "Add player names to build your game roster.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            players.forEachIndexed { index, player ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = player,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = Color.White
                                        )
                                    }

                                    Row {
                                        TextButton(onClick = { beginEditingPlayer(index) }) {
                                            Text("Edit", color = MaterialTheme.colorScheme.primary)
                                        }

                                        IconButton(onClick = { removePlayer(index) }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Remove $player",
                                                tint = Color(0xFFFF453A)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GameCreationViewPreview() {
    CommanderAchievementsTheme {
        GameCreationView()
    }
}
