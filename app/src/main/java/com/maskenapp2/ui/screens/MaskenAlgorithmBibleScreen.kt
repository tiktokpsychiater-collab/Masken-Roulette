package com.maskenapp2.ui.screens

// =============================================
// Masken-App ML-Integration - Semis XLR-Kabel Edition 🖤💀🧠
// =============================================

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maskenapp2.ml.MaskenMLManager
import kotlinx.coroutines.delay

data class BibleFormulaMapping(
    val legacyFormula: String,
    val replacement: String
)

@Composable
fun MaskenAlgorithmBibleScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val runtimeState by MaskenMLManager.runtimeState.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var trainingAccuracy by remember { mutableFloatStateOf(0.84f) }
    var progressValue by remember { mutableFloatStateOf(0.87f) }
    var mlBoostPercent by remember { mutableIntStateOf(42) }
    var trainRunning by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        MaskenMLManager.initialize(context)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000))
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Masken-ML Bible",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFFFF00FF),
                    fontWeight = FontWeight.Black
                )
                TextButton(onClick = onBack) {
                    Text("Zurueck", color = Color(0xFF00FF9F))
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF00FF9F), RoundedCornerShape(16.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("XLR-Debug-Mode", color = Color(0xFFFF00FF), fontWeight = FontWeight.Bold)
                    Text(
                        text = "ML-Confidence: ${(runtimeState.lastConfidence * 100f).toInt()}%",
                        color = Color(0xFF00FF9F)
                    )
                }
                Switch(
                    checked = runtimeState.xlrDebugMode,
                    onCheckedChange = { MaskenMLManager.setXlrDebugMode(it) }
                )
            }

            PrimaryTabRow(selectedTabIndex = selectedTab, containerColor = Color(0xFF050505)) {
                listOf("Formula", "ML-Edition").forEachIndexed { index, tab ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                tab,
                                color = if (selectedTab == index) Color(0xFF00FF9F) else Color(0xFFFF00FF)
                            )
                        }
                    )
                }
            }

            if (selectedTab == 0) {
                FormulaToMlPanel()
            } else {
                MlEditionPanel(
                    runtimeReady = runtimeState.ready,
                    progressValue = progressValue,
                    mlBoostPercent = mlBoostPercent,
                    trainingAccuracy = trainingAccuracy,
                    trainRunning = trainRunning,
                    onTrainClick = {
                        trainRunning = true
                    }
                )
            }
        }

        Text(
            text = "Maske auf - ML-Modell aktiviert!",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
                .background(Color(0x2200FF9F), RoundedCornerShape(16.dp))
                .border(BorderStroke(1.dp, Color(0xFF00FF9F)), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            color = Color(0xFF00FF9F),
            fontWeight = FontWeight.Bold
        )
    }

    if (trainRunning) {
        LaunchedEffect(trainRunning) {
            repeat(6) {
                delay(280)
                progressValue = (progressValue + 0.01f).coerceAtMost(0.99f)
                mlBoostPercent = (mlBoostPercent + 1).coerceAtMost(63)
            }
            trainingAccuracy = MaskenMLManager.simulateLocalTraining(160)
            trainRunning = false
        }
    }
}

@Composable
private fun FormulaToMlPanel() {
    val formulas = listOf(
        BibleFormulaMapping(
            legacyFormula = "ForYouScore = 0.45 * WatchTime + 0.30 * Likes + 0.25 * TagMatch",
            replacement = "Neural Collaborative Filtering TFLite -> predictedScore"
        ),
        BibleFormulaMapping(
            legacyFormula = "Hype = viewers + gifts + chatSpeed",
            replacement = "LSTM-Light TFLite -> predictedHypeScore + viralClass"
        ),
        BibleFormulaMapping(
            legacyFormula = "Affinity = manual user overlap",
            replacement = "User Embedding + Cosine Similarity"
        ),
        BibleFormulaMapping(
            legacyFormula = "Trend = growth(lastHour)",
            replacement = "Regression TFLite fuer 24h Trending-Score"
        )
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(formulas) { formula ->
            SectionCard(title = "LaTeX Formula") {
                Text("$${formula.legacyFormula}$$", color = Color(0xFFFF00FF))
                Text("-> Ersetzt durch ML-Modell", color = Color(0xFF00FF9F), fontWeight = FontWeight.Bold)
                Text(formula.replacement, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun MlEditionPanel(
    runtimeReady: Boolean,
    progressValue: Float,
    mlBoostPercent: Int,
    trainingAccuracy: Float,
    trainRunning: Boolean,
    onTrainClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionCard(title = "ML-Edition") {
                Text(
                    text = "Masken-ML laeuft lokal - deine Daten bleiben unter der Maske",
                    color = Color(0xFF00FF9F),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (runtimeReady) "Status: On-Device Modell aktiv" else "Status: Fallback aktiv (Algorithm-Bible Regeln)",
                    color = if (runtimeReady) Color(0xFF00FF9F) else Color(0xFFFF00FF)
                )
            }
        }

        item {
            SectionCard(title = "Live Preview") {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Aktueller Post-Score: 0.87", color = MaterialTheme.colorScheme.onSurface)
                    MlBoostBadge(boostPercent = mlBoostPercent, isActive = runtimeReady)
                }
                LinearProgressIndicator(
                    progress = { progressValue },
                    modifier = Modifier
                        .fillMaxWidth()
                        .size(width = 1.dp, height = 12.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFFF00FF), Color(0xFF00FF9F))
                            ),
                            RoundedCornerShape(20.dp)
                        )
                        .border(1.dp, Color(0xFFFF00FF), RoundedCornerShape(20.dp))
                )
            }
        }

        item {
            SectionCard(title = "Train Local Model") {
                Text("Maske auf, ML-Modell geladen!", color = Color(0xFFFF00FF), fontWeight = FontWeight.Bold)
                Text("Training Accuracy: ${(trainingAccuracy * 100f).toInt()}%", color = Color(0xFF00FF9F))
                Button(onClick = onTrainClick, enabled = !trainRunning) {
                    Text(if (trainRunning) "Training..." else "Train Local Model")
                }
            }
        }
    }
}
