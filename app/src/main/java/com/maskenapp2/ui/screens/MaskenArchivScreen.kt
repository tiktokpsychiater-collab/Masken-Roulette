package com.maskenapp2.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maskenapp2.data.repository.MaskenRepository
import com.maskenapp2.ml.MaskenMLManager

@Composable
fun MaskenArchivScreen() {
    val feed by MaskenRepository.feed.collectAsStateWithLifecycle()
    val stats by MaskenRepository.stats.collectAsStateWithLifecycle()

    val top10 = feed.sortedByDescending { it.kabelDurchgeschnittenScore }.take(10)
    val trending = MaskenMLManager.predictTrendingHashtags24h(
        candidates = feed.flatMap { it.hashtags } + listOf("#maskenschau", "#fake", "#kabel"),
        captionContext = feed.joinToString(" ") { it.caption }
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionCard(title = "Statistik + Masken-Archiv") {
                Text("ML-Modell geladen - Maske wird entlarvt!", color = MaterialTheme.colorScheme.secondary)
                Text("Top 10 Maskentraeger der Woche + Heatmap-Logik", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Global Views: ${stats.totalViews}", color = MaterialTheme.colorScheme.onSurface)
                Text("ForYou Reach: ${stats.forYouReach}", color = MaterialTheme.colorScheme.onSurface)
                Text("City Heat: ${stats.cityFocus}", color = MaterialTheme.colorScheme.onSurface)
            }
        }

        item {
            SectionCard(title = "Top 10 Kabel-durchgeschnitten") {
                top10.forEachIndexed { index, item ->
                    Text(
                        text = "#${index + 1} ${item.author.nickname} -> ${(item.kabelDurchgeschnittenScore * 100).toInt()}%",
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        item {
            SectionCard(title = "Hashtag-Trending 24h") {
                trending.forEach { entry ->
                    Text("${entry.tag} ${(entry.score24h * 100).toInt()}%", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        items(feed, key = { it.id }) { item ->
            SectionCard(title = item.author.nickname, modifier = Modifier.fillMaxWidth()) {
                Text(item.caption, color = MaterialTheme.colorScheme.onSurface)
                Text("FakeProbability ${(item.fakeProbability * 100).toInt()}%", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Widerspruch ${(item.widerspruchScore * 100).toInt()}%", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Maske-runter Votes ${item.maskenCount}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
