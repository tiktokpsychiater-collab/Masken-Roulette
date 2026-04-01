package com.maskenapp2.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewModelScope
import com.maskenapp2.data.model.StatsSnapshot
import com.maskenapp2.data.repository.MaskenRepository
import com.maskenapp2.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StatsViewModel : ViewModel() {
    private val _state = MutableStateFlow<UiState<StatsSnapshot>>(UiState.Loading)
    val state: StateFlow<UiState<StatsSnapshot>> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            MaskenRepository.stats.collect { snapshot ->
                _state.value = UiState.Success(snapshot)
            }
        }
    }
}

@Composable
fun StatsScreen(viewModel: StatsViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snapshot = (state as? UiState.Success)?.data

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionCard(title = "Algorithmus-Statistik") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Views", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(snapshot?.totalViews?.toString() ?: "0", style = MaterialTheme.typography.headlineMedium)
                    }
                    Column {
                        Text("For You", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(snapshot?.forYouReach?.toString() ?: "0", style = MaterialTheme.typography.headlineMedium)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Freunde-Views", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(snapshot?.friendViews?.toString() ?: "0", style = MaterialTheme.typography.titleLarge)
                    }
                    Column {
                        Text("Wohnort-Fokus", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(snapshot?.cityFocus ?: "-", style = MaterialTheme.typography.titleLarge)
                    }
                }
                Text("Alter-Fokus: ${snapshot?.ageFocus ?: "-"}")
            }
        }

        item {
            SectionCard(title = "Who Watched") {
                snapshot?.whoWatched?.forEach { viewer ->
                    Text("${viewer.viewerName}: ${viewer.watchMinutes} Min, ${viewer.city}, FYP ${viewer.forYouBoost}%")
                }
            }
        }

        item {
            SectionCard(title = "Top-Viewer Board") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    snapshot?.whoWatched?.sortedByDescending { it.watchMinutes }?.forEachIndexed { index, viewer ->
                        Text("#${index + 1} ${viewer.viewerName} • Freunde ${viewer.friendViews}")
                    }
                }
            }
        }
    }
}