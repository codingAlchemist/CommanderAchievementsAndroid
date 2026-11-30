package com.example.commanderachievements.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Output
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices.PIXEL_7_PRO
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.commanderachievements.models.Achievement
import com.example.commanderachievements.ui.theme.CommanderAchievementsTheme
import com.example.commanderachievements.viewmodels.GameViewModel

private val TopBarButtonColor = Color(0xFFB3E5FC)
private val TopBarButtonBorder = Color(0xFF64B5F6)

@Composable
fun GameView(
    gameViewModel: GameViewModel = hiltViewModel(),
    onAchievementClick: (Achievement) -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    val achievements by gameViewModel.randomAchievements.collectAsState()
    val loadError by gameViewModel.loadError.collectAsState()

    GameScreen(
        achievements = achievements,
        loadError = loadError,
        onRefreshClick = gameViewModel::refreshRandomAchievements,
        onAchievementClick = onAchievementClick,
        onLogoutClick = onLogoutClick
    )
}

@Composable
private fun GameTopBar(
    onNewGameClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onNewGameClick,
            shape = CircleShape,
            color = TopBarButtonColor,
            border = BorderStroke(1.dp, TopBarButtonBorder)
        ) {
            TextButton(onClick = onNewGameClick) {
                Text(
                    text = "New Game",
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 4.dp),
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }

        }

        Surface(
            shape = CircleShape,
            color = TopBarButtonColor,
            border = BorderStroke(1.dp, TopBarButtonBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onRefreshClick) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = Color.Black
                    )
                }
                IconButton(onClick = onSettingsClick) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = Color.Black
                    )
                }
            }
        }
    }
}

@Composable
internal fun GameScreen(
    achievements: List<Achievement>,
    loadError: String?,
    onRefreshClick: () -> Unit = {},
    onNewGameClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onAchievementClick: (Achievement) -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showPoisonCounters by rememberSaveable { mutableStateOf(false) }
    var showExperienceCounters by rememberSaveable { mutableStateOf(false) }
    var showManaTracker by rememberSaveable { mutableStateOf(true) }
    var poisonCount by rememberSaveable { mutableStateOf(0) }
    var experienceCount by rememberSaveable { mutableStateOf(0) }
    var showLifeCounter by rememberSaveable { mutableStateOf(false) }
    var lifeTotal by rememberSaveable { mutableStateOf(40) }
    var manaCounts by rememberSaveable { mutableStateOf(IntArray(ManaColor.entries.size)) }
    if (showSettings) {
        SettingsDialog(
            showPoisonCounters = showPoisonCounters,
            onShowPoisonCountersChange = { showPoisonCounters = it },
            showExperienceCounters = showExperienceCounters,
            onShowExperienceCountersChange = { showExperienceCounters = it },
            showManaTracker = showManaTracker,
            onShowManaTrackerChange = { showManaTracker = it },
            showLifeCounter = showLifeCounter,
            onShowLifeCounter = { showLifeCounter = it },
            onDismiss = { showSettings = false }
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            GameTopBar(
                onNewGameClick = {
                    poisonCount = 0
                    experienceCount = 0
                    manaCounts = IntArray(ManaColor.entries.size)
                    onNewGameClick()
                },
                onRefreshClick = onRefreshClick,
                onSettingsClick = {
                    onSettingsClick()
                    showSettings = true
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onLogoutClick,
                containerColor = Color.Black
            ) {
                Icon(imageVector = Icons.Default.Output, contentDescription = "Log out")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            if (showPoisonCounters) {
                GameCounter(
                    label = "Poison counters",
                    count = poisonCount,
                    onCountChange = { poisonCount = it }
                )
            }
            if (showExperienceCounters) {
                GameCounter(
                    label = "Experience counters",
                    count = experienceCount,
                    onCountChange = { experienceCount = it }
                )
            }
            if (showManaTracker) {
                ManaTracker(
                    counts = manaCounts,
                    onCountChange = { color, count ->
                        manaCounts = manaCounts.copyOf().also { it[color.ordinal] = count }
                    }
                )
            }
            if (showLifeCounter) {
                GameCounter(
                    label = "Life total",
                    count = lifeTotal,
                    onCountChange = { lifeTotal = it }
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFFB3E5FC),
                    shadowElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = "Achievements",
                            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 24.sp),
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            if (achievements.isEmpty()) {
                                Text(
                                    text = loadError ?: "No achievements available.",
                                    modifier = Modifier.fillMaxWidth(),
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = 18.sp,
                                        lineHeight = 24.sp,
                                        shadow = Shadow(
                                            color = Color.Black.copy(alpha = 0.25f),
                                            offset = Offset(1f, 2f),
                                            blurRadius = 4f
                                        )
                                    ),
                                    color = Color.Black,
                                    textAlign = TextAlign.Center
                                )
                            } else {
                                achievements.forEach { achievement ->
                                    Text(
                                        text = "Achievement ${achievement.title} ${achievement.description}",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onAchievementClick(achievement) },
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontSize = 18.sp,
                                            lineHeight = 24.sp,
                                            shadow = Shadow(
                                                color = Color.Black.copy(alpha = 0.25f),
                                                offset = Offset(1f, 2f),
                                                blurRadius = 4f
                                            )
                                        ),
                                        color = Color.Black,
                                        textAlign = TextAlign.Center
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

@Composable
private fun GameCounter(label: String, count: Int, onCountChange: (Int) -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        shape = RoundedCornerShape(24.dp),
        color = TopBarButtonColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$label: $count",
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            IconButton(onClick = { onCountChange(count - 1) }, enabled = count > 0) {
                Icon(Icons.Default.Remove, contentDescription = "Remove $label", tint = Color.Black)
            }
            IconButton(onClick = { onCountChange(count + 1) }, enabled = count < Int.MAX_VALUE) {
                Icon(Icons.Default.Add, contentDescription = "Add $label", tint = Color.Black)
            }
        }
    }
}

@Preview(showBackground = true, device = PIXEL_7_PRO, showSystemUi = true)
@Composable
fun GameViewPreview() {
    CommanderAchievementsTheme {
        GameScreen(
            achievements = listOf(
                Achievement(
                    id = "1",
                    title = "Win your first Commander game",
                    description = "and get the table talking.",
                    rarity = "Common",
                    category = "Game",
                    points = 10
                ),
                Achievement(
                    id = "2",
                    title = "Finish a pod with a decisive win",
                    description = "and leave the rest of the table stunned.",
                    rarity = "Uncommon",
                    category = "Game",
                    points = 20
                ),
                Achievement(
                    id = "3",
                    title = "Win a match after surviving",
                    description = "a full game of board wipes and political chaos.",
                    rarity = "Rare",
                    category = "Game",
                    points = 30
                )
            ),
            loadError = null
        )
    }
}