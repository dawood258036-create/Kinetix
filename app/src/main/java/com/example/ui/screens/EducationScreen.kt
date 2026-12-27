package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.EducationGuide
import com.example.ui.components.BannerImage
import com.example.ui.components.MetricBadgePill
import com.example.ui.components.SafetyDisclaimerCard

@Composable
fun EducationScreen(
    guides: List<EducationGuide>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedGuide by remember { mutableStateOf<EducationGuide?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("education_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("Fitness & Wellness Education", style = MaterialTheme.typography.titleLarge)
            }
        }
        item {
            BannerImage(drawableRes = R.drawable.img_recovery_wellness, contentDescription = "Wellness guides", height = 148.dp) {
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    MetricBadgePill("OFFLINE-READY GUIDES", MaterialTheme.colorScheme.primary, Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text("Sleep, Hydration, Safety & Habits", style = MaterialTheme.typography.titleLarge, color = Color.White)
                }
            }
        }
        items(guides, key = { it.id }) { guide ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { selectedGuide = guide },
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MetricBadgePill(guide.category)
                        MetricBadgePill("${guide.readMinutes} min read", MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.onSurface)
                        if (guide.isCustomAdminItem) {
                            MetricBadgePill("NEW", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                    }
                    Text(guide.title, style = MaterialTheme.typography.titleMedium)
                    Text(guide.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item { SafetyDisclaimerCard() }
        item { Spacer(Modifier.height(12.dp)) }
    }

    selectedGuide?.let { g ->
        AlertDialog(
            onDismissRequest = { selectedGuide = null },
            title = { Text(g.title) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { Text(g.summary, style = MaterialTheme.typography.bodyMedium) }
                    item { Text("Key Evidence-Based Takeaways", style = MaterialTheme.typography.labelLarge) }
                    items(g.keyPoints) { pt ->
                        Text("• $pt", style = MaterialTheme.typography.bodySmall)
                    }
                    item {
                        Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = MaterialTheme.shapes.small) {
                            Text(g.safetyNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.padding(10.dp))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { selectedGuide = null }) { Text("Done") } }
        )
    }
}
