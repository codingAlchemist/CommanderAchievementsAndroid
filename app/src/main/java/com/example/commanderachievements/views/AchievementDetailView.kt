package com.example.commanderachievements.views

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.commanderachievements.models.Achievement
import com.example.commanderachievements.viewmodels.AchievementDetailViewModel

@Composable
fun AchievementDetailView(viewModel: AchievementDetailViewModel = hiltViewModel()) {
    val achievement by viewModel.achievement.collectAsState()
    AchievementViewDetail(achievement)
}

@Composable
fun AchievementViewDetail(achievement: Achievement? = null) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        achievement?.let {
            Text(
                text = it.title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = it.description,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 16.dp)
            )
            Text(
                text = "${it.rarity} • ${it.category} • ${it.points} pts",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}

@Preview(device = "spec:width=411dp,height=891dp,dpi=420", showBackground = true)
@Composable
fun AchievementViewDetailPreview() {
    AchievementViewDetail(
        Achievement(
            id = "1",
            title = "Win your first Commander game",
            description = "and get the table talking.",
            rarity = "Common",
            category = "Game",
            points = 10
        )
    )
}