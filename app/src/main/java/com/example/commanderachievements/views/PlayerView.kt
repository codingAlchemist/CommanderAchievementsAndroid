@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.commanderachievements.views

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.commanderachievements.components.DragonBackgroundBox
import com.example.commanderachievements.components.InfoCard
import com.example.commanderachievements.components.InfoRow
import com.example.commanderachievements.models.Player
import com.example.commanderachievements.ui.theme.CommanderAchievementsTheme
import com.example.commanderachievements.viewmodels.PlayerViewModel

@Composable
fun PlayerView(
    viewModel: PlayerViewModel = hiltViewModel(),
    onSoloGameClick: () -> Unit = {},
    onHostGameClick: () -> Unit = {},
    onJoinGameClick: () -> Unit = {},
    onCompletedAchievementsClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    val player by viewModel.playerData.collectAsState()

    DragonBackgroundBox {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = { player?.playerName?.let { Text(it, fontWeight = FontWeight.Bold) } },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = onLogoutClick,
                    containerColor = Color.White
                ) {
                    Icon(imageVector = Icons.Default.Output, contentDescription = "Log out")
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                player?.let {
                    PlayerProfileContent(
                        player = it,
                        onSoloGameClick = onSoloGameClick,
                        onHostGameClick = onHostGameClick,
                        onJoinGameClick = onJoinGameClick,
                        onCompletedAchievementsClick = onCompletedAchievementsClick
                    )
                } ?: run {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerProfileContent(
    player: Player,
    onSoloGameClick: () -> Unit = {},
    onHostGameClick: () -> Unit = {},
    onJoinGameClick: () -> Unit = {},
    onCompletedAchievementsClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Profile Header
        Surface(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape),
            color = MaterialTheme.colorScheme.primary
        ) {
            Box(contentAlignment = Alignment.Center) {
                player.playerName?.take(1)?.uppercase()?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        player.playerName?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }
        player.email?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Stats Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(label = "Points", value = player.points.toString(), icon = Icons.Default.Star)
            StatItem(
                label = "Achievements",
                value = player.completedAchievements?.size.toString(),
                icon = Icons.Default.EmojiEvents
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Deck Info Card
        InfoCard(
            title = "Current Deck",
            icon = Icons.Default.Style
        ) {
            Column {
                InfoRow(label = "Deck Name", value = player.deckName)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 0.5.dp)
                InfoRow(label = "Commander", value = player.commander)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Social Card
        InfoCard(
            title = "Social",
            icon = Icons.Default.Person
        ) {
            InfoRow(label = "Discord", value = player.discordUsername)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Game Mode Action Buttons
        Button(
            onClick = onSoloGameClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Solo Game", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onJoinGameClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Group,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Join Game", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onHostGameClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Groups,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Host Game", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Completed Achievements Button (Darker Theme)
        Button(
            onClick = onCompletedAchievementsClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black.copy(alpha = 0.6f),
                contentColor = Color.White
            )
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = null,
                tint = Color(0xFFFFD700),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Completed Achievements", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun StatItem(label: String, value: String, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PlayerViewPreview() {
    val mockPlayer = Player(
        id = "1",
        playerName = "Commander Pro",
        email = "commander@example.com",
        discordUsername = "Commander#1234",
        deckName = "Dragon's Fury",
        commander = "The Ur-Dragon",
        points = 1500,
        createdAt = "2023-01-01",
        absent = false,
        completedAchievements = listOf("1", "2", "3"),
        deckList = emptyList(),
        requiresPasswordSetup = false,
        passwordNeedsReset = false
    )
    CommanderAchievementsTheme {
        DragonBackgroundBox {
            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    CenterAlignedTopAppBar(
                        title = { Text("Commander Profile", fontWeight = FontWeight.Bold) },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )
                }
            ) { paddingValues ->
                Box(modifier = Modifier.padding(paddingValues)) {
                    PlayerProfileContent(mockPlayer)
                }
            }
        }
    }
}
