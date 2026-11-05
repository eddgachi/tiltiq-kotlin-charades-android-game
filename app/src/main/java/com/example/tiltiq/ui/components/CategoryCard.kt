package com.example.tiltiq.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.tiltiq.ui.theme.OnSecondaryContainer
import com.example.tiltiq.ui.theme.OnTertiaryContainer
import com.example.tiltiq.ui.theme.PrimaryFixed
import com.example.tiltiq.ui.theme.SecondaryFixed
import com.example.tiltiq.ui.theme.TertiaryFixed

private val categoryIcons: Map<String, ImageVector> = mapOf(
    "Swahili" to Icons.Filled.Public,
    "Sheng" to Icons.Filled.RecordVoiceOver,
    "Kenyan Foods" to Icons.Filled.Restaurant,
    "Celebrities" to Icons.Filled.Star,
    "Music" to Icons.Filled.MusicNote,
    "Places" to Icons.Filled.Place
)

private val categoryTints: Map<String, Pair<Color, Color>> = mapOf(
    "Swahili" to (PrimaryFixed to Color(0xFF3525CD)),
    "Sheng" to (SecondaryFixed to Color(0xFF9D4300)),
    "Kenyan Foods" to (TertiaryFixed to OnTertiaryContainer),
    "Celebrities" to (PrimaryFixed to Color(0xFF3525CD)),
    "Music" to (SecondaryFixed to OnSecondaryContainer),
    "Places" to (TertiaryFixed to OnTertiaryContainer)
)

fun iconForCategory(category: String): ImageVector = categoryIcons[category] ?: Icons.Filled.Category
private fun tintForCategory(category: String) = categoryTints[category] ?: (PrimaryFixed to Color(0xFF3525CD))

@Composable
fun CategoryCard(
    category: String,
    wordCount: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (bg, iconTint) = tintForCategory(category)
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = if (selected) 2.dp else 0.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(iconForCategory(category), contentDescription = null, tint = iconTint)
            }
            Text(
                text = category,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 12.dp)
            )
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "$wordCount Words",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
