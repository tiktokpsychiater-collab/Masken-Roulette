package com.maskenapp2.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewModelScope
import com.maskenapp2.data.model.MockFeedItem
import com.maskenapp2.data.repository.MaskenRepository
import com.maskenapp2.ml.MaskenMLManager
import com.maskenapp2.ml.WiderspruchDetection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WiderspruchRow(
    val item: MockFeedItem,
    val detection: WiderspruchDetection
)

class HeuteSoMorgenSoViewModel : ViewModel() {
    private val _rows = MutableStateFlow<List<WiderspruchRow>>(emptyList())
    val rows: StateFlow<List<WiderspruchRow>> = _rows.asStateFlow()

    init {
        viewModelScope.launch {
            MaskenRepository.feed.collect { feed ->
                _rows.value = feed.map { item ->
                    val previousSeries = listOf(0.18f, 0.22f, 0.29f, 0.21f)
                    val currentSeries = listOf(item.fakeProbability, item.widerspruchScore, item.predictedMaskenScore, item.kabelDurchgeschnittenScore)
                    WiderspruchRow(
                        item = item,
                        detection = MaskenMLManager.detectWiderspruch(previousSeries, currentSeries)
                    )
                }.sortedByDescending { it.detection.widerspruchScore }
            }
        }
    }

    fun applyCorrectionVote(itemId: String, vote: Float) {
        val updated = _rows.value.map { row ->
            if (row.item.id != itemId) row
            else {
                val previousSeries = listOf(0.18f, 0.22f, 0.29f, 0.21f)
                val currentSeries = listOf(row.item.fakeProbability, row.item.widerspruchScore, row.item.predictedMaskenScore, row.item.kabelDurchgeschnittenScore)
                row.copy(detection = MaskenMLManager.detectWiderspruch(previousSeries, currentSeries, vote))
            }
        }
        _rows.value = updated
    }
}

@Composable
fun HeuteSoMorgenSoScreen(viewModel: HeuteSoMorgenSoViewModel = viewModel()) {
    val rows by viewModel.rows.collectAsStateWithLifecycle()
    val localVotes = remember { mutableStateMapOf<String, Float>() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionCard(title = "Heute-so-morgen-so") {
                Text("ML-Modell geladen - Maske wird entlarvt!", color = MaterialTheme.colorScheme.secondary)
                Text("LSTM-Widerspruchs-Engine scannt alte gegen neue Clips.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        items(rows, key = { it.item.id }) { row ->
            val vote = localVotes[row.item.id] ?: 0f
            SectionCard(title = row.item.author.nickname) {
                Text(row.item.caption, color = MaterialTheme.colorScheme.onSurface)
                Text("Label: ${row.detection.label}", color = MaterialTheme.colorScheme.secondary)
                Text("WiderspruchScore: ${(row.detection.widerspruchScore * 100).toInt()}%", color = MaterialTheme.colorScheme.onSurface)
                Text("Confidence: ${(row.detection.confidence * 100).toInt()}%", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Korrektur-Vote lokal: ${(vote * 100).toInt()}%", color = MaterialTheme.colorScheme.onSurfaceVariant)

                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        localVotes[row.item.id] = 1f
                        viewModel.applyCorrectionVote(row.item.id, 1f)
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("Korrektur: Volltreffer")
                    }
                    Button(onClick = {
                        localVotes[row.item.id] = 0f
                        viewModel.applyCorrectionVote(row.item.id, 0f)
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("Korrektur: Quatsch")
                    }
                }
            }
        }
    }
}
