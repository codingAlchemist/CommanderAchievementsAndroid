package com.example.commanderachievements.views

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.commanderachievements.models.Achievement
import com.example.commanderachievements.ui.theme.CommanderAchievementsTheme
import com.example.commanderachievements.viewmodels.AchievementDetailViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementDetailView(
    onBackClick: () -> Unit = {},
    onCompleteClick: () -> Unit = {},
    onAchievementCompleted: (String, Int, String?, String) -> Unit = { _, _, _, _ -> },
    viewModel: AchievementDetailViewModel? = if (LocalInspectionMode.current) null else hiltViewModel()
) {
    val achievement by viewModel?.achievement?.collectAsState() ?: remember { mutableStateOf<Achievement?>(null) }
    val isAchievementCompleted by viewModel?.isAchievementCompleted?.collectAsState() ?: remember { mutableStateOf(false) }
    val scoringPlayerName = viewModel?.scoringPlayerName ?: "Unknown Player"
    val completedByPlayerName = viewModel?.completedByPlayerName
    val haptics = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var didCopyScoringName by remember { mutableStateOf(false) }
    var cardFlipDegrees by remember { mutableFloatStateOf(0f) }
    var isCompletingAchievement by remember { mutableStateOf(false) }

    val animatedCardFlipDegrees by animateFloatAsState(
        targetValue = cardFlipDegrees,
        animationSpec = tween(if (cardFlipDegrees >= 180f) 900 else 450),
        label = "cardFlip"
    )

    val normalizedFlipDegrees = ((animatedCardFlipDegrees % 360f) + 360f) % 360f
    val showsFrontFace = normalizedFlipDegrees < 90f || normalizedFlipDegrees > 270f
    val navScoringSubtitle = if (didCopyScoringName) "Copied" else "Scoring: $scoringPlayerName"
    val rewardDisplayText = achievement?.reward ?: "No reward listed for this achievement."

    fun copyScoringPlayerName() {
        clipboard.setText(AnnotatedString(scoringPlayerName))
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        didCopyScoringName = true
        scope.launch {
            delay(1_000)
            didCopyScoringName = false
        }
    }

    fun completeAchievement() {
        if (isAchievementCompleted || isCompletingAchievement) return
        scope.launch {
            isCompletingAchievement = true
            if (cardFlipDegrees >= 180f) {
                cardFlipDegrees = 0f
            }
            cardFlipDegrees = 180f
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)

            val result = viewModel?.completeAchievement() ?: Result.success(Unit)
            if (result.isSuccess) {
                onAchievementCompleted(
                    achievement?.id.orEmpty(),
                    achievement?.points ?: 0,
                    viewModel?.scoringPlayerID,
                    scoringPlayerName
                )
                isCompletingAchievement = false
            } else {
                isCompletingAchievement = false
                cardFlipDegrees = 0f
            }
        }
    }

    fun refreshAchievements() {
        scope.launch {
            viewModel?.refreshAchievementsFromApi()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Achievement", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        TextButton(onClick = ::copyScoringPlayerName) {
                            Text(
                                text = navScoringSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Box {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            rotationY = animatedCardFlipDegrees
                            cameraDistance = 12f * density
                        }
                        .alpha(if (showsFrontFace) 1f else 0f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = achievement?.title ?: "Achievement",
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = achievement?.rarity ?: "",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = achievement?.description.orEmpty(),
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("${achievement?.points ?: 0} Points")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Tag, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(achievement?.category.orEmpty())
                            }
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            rotationY = animatedCardFlipDegrees + 180f
                            cameraDistance = 12f * density
                        }
                        .alpha(if (showsFrontFace) 0f else 1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Reward Unlocked", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            rewardDisplayText,
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Person, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Scoring Player: $scoringPlayerName",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = ::completeAchievement,
                enabled = !isAchievementCompleted && !isCompletingAchievement,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors()
            ) {
                Text(
                    when {
                        isAchievementCompleted -> "Achievement Completed"
                        isCompletingAchievement -> "Completing..."
                        else -> "Complete Achievement"
                    }
                )
            }

            if (isAchievementCompleted) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Completed by ${completedByPlayerName ?: scoringPlayerName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AchievementDetailViewPreview() {
    CommanderAchievementsTheme {
        AchievementDetailView(onBackClick = {}, onCompleteClick = {})
    }
}
