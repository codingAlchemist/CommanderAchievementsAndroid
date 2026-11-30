package com.example.commanderachievements.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

internal enum class ManaColor(val label: String, val background: Color) {
    RED("Red", Color(0xFFFFDAD4)),
    BLUE("Blue", Color(0xFFD4E5FF)),
    GREEN("Green", Color(0xFFD5EBD1)),
    WHITE("White", Color(0xFFFFF3D5)),
    BLACK("Black", Color(0xFFE0D9E7)),
    COLORLESS("Colorless", Color(0xFFE2E2E2))
}

@Composable
internal fun ManaTracker(counts: IntArray, onCountChange: (ManaColor, Int) -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFFB3E5FC)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("Mana", fontWeight = FontWeight.Bold, color = Color.Black)
            ManaColor.entries.chunked(2).forEach { colors ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    colors.forEach { color ->
                        val count = counts[color.ordinal]
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = color.background
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${color.label} mana: $count",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onCountChange(color, count - 1) },
                                        enabled = count > 0
                                    ) {
                                        Icon(
                                            Icons.Default.Remove,
                                            contentDescription = "Remove ${color.label} mana",
                                            tint = Color.Black
                                        )
                                    }
                                    IconButton(
                                        onClick = { onCountChange(color, count + 1) },
                                        enabled = count < Int.MAX_VALUE
                                    ) {
                                        Icon(
                                            Icons.Default.Add,
                                            contentDescription = "Add ${color.label} mana",
                                            tint = Color.Black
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
