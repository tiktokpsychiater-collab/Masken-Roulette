package com.maskenapp2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maskenapp2.auth.SessionUser
import com.maskenapp2.data.repository.MaskenRepository
import com.maskenapp2.ui.theme.NeonPink
import com.maskenapp2.ui.theme.ToxicGreen
import kotlinx.coroutines.delay

@Composable
fun LiveVerhoerScreen(
    user: SessionUser,
    onLoginRequired: () -> Unit
) {
    var showLoginOverlay by remember { mutableStateOf(false) }
    var remainingSeconds by remember { mutableIntStateOf(5 * 60) }
    var questionDraft by remember { mutableStateOf("") }
    var voteMaskeGerissen by remember { mutableIntStateOf(42) }
    var voteMaskeGehalten by remember { mutableIntStateOf(19) }
    var coinPot by remember { mutableIntStateOf(1500) }
    var roastWinner by remember { mutableStateOf<String?>(null) }
    var finalVerdict by remember { mutableStateOf<String?>(null) }

    val communityQuestions = remember {
        mutableStateListOf(
            "Warum warst du gestern arm im Stream und heute Luxus-Modus?",
            "Wer bezahlt deine Show-Off-Rechnungen, Maskentraeger?",
            "Wie viele Storys waren kompletter Film?"
        )
    }

    val roastBoard = remember {
        mutableStateListOf(
            "Semis XLR-Kabel: Sag die Wahrheit, Bruder, die Community sieht alles.",
            "Neon-Cutter: Das ist nicht Lifestyle, das ist Kulisse."
        )
    }

    LaunchedEffect(Unit) {
        while (remainingSeconds > 0 && finalVerdict == null) {
            delay(1000)
            remainingSeconds -= 1
        }
        if (remainingSeconds == 0 && finalVerdict == null) {
            finalVerdict = if (voteMaskeGerissen >= voteMaskeGehalten) {
                "Maske gerissen"
            } else {
                "Maske gehalten"
            }
            if (!user.isGuest) {
                val won = MaskenRepository.registerVerhoerWin(user)
                if (won) {
                    coinPot += 250
                    roastWinner = user.username
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                SectionCard(title = "Live-Verhoer-Raum | Semis XLR-Kabel") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = NeonPink)
                        Text("Timer: ${formatTimer(remainingSeconds)}", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                    Text("Push: Semis XLR-Kabel will dich live ans Kabel nehmen - 5 Minuten Verhoer", color = ToxicGreen)
                    Text("Community votet live, Coins laufen, Maske faellt oder haelt.", color = Color(0xFFE6E6E6))
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LivePanel(title = "Anklaeger")
                    LivePanel(title = "Vorgeladen")
                }
            }

            item {
                SectionCard(title = "Kontrolle") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            if (user.isGuest) showLoginOverlay = true
                            else roastBoard.add(0, "${user.username}: Maske runter, keine Ausreden mehr.")
                        }) {
                            Icon(Icons.Default.Mic, contentDescription = null)
                            Text("Roast senden")
                        }
                        Button(onClick = {
                            voteMaskeGerissen += 1
                            if (!user.isGuest) coinPot += 15 else showLoginOverlay = true
                        }) {
                            Icon(Icons.Default.HowToVote, contentDescription = null)
                            Text("Maske gerissen")
                        }
                        Button(onClick = {
                            voteMaskeGehalten += 1
                            if (user.isGuest) showLoginOverlay = true
                        }) {
                            Text("Maske gehalten")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            if (user.isGuest) showLoginOverlay = true
                            else coinPot += 80
                        }) {
                            Icon(Icons.Default.Cameraswitch, contentDescription = null)
                            Text("Kamera-Duell")
                        }
                        Button(onClick = {
                            if (user.isGuest) showLoginOverlay = true
                            else {
                                finalVerdict = "Anonymer Kabel-Alarm aktiv - Sonder-Verhoer"
                                coinPot += 120
                            }
                        }) {
                            Text("Anonymer Kabel-Alarm")
                        }
                    }
                }
            }

            item {
                SectionCard(title = "Community-Fragen in Echtzeit") {
                    OutlinedTextField(
                        value = questionDraft,
                        onValueChange = { questionDraft = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Frage in den Ring") }
                    )
                    Button(onClick = {
                        if (questionDraft.isNotBlank()) {
                            if (user.isGuest) {
                                showLoginOverlay = true
                            } else {
                                communityQuestions.add(0, questionDraft.trim())
                                questionDraft = ""
                            }
                        }
                    }) {
                        Text("Frage feuern")
                    }
                    communityQuestions.forEach { question ->
                        Text("- $question", color = Color(0xFFE2E2E2))
                    }
                }
            }

            item {
                SectionCard(title = "Votes + Coins") {
                    Text("Maske gerissen: $voteMaskeGerissen", color = ToxicGreen, fontWeight = FontWeight.Bold)
                    Text("Maske gehalten: $voteMaskeGehalten", color = NeonPink, fontWeight = FontWeight.Bold)
                    Text("Coin-Pot fuer Top-Roasts: $coinPot", color = Color.White)
                    if (finalVerdict != null) {
                        Text("Finale Abstimmung: $finalVerdict", color = Color(0xFFFFE082), fontWeight = FontWeight.ExtraBold)
                    }
                    if (roastWinner != null) {
                        Text("Gewinner: @$roastWinner | Bonus-Masken-Score +500 | Coins +250", color = ToxicGreen)
                    }
                }
            }

            item {
                SectionCard(title = "Roast-Board") {
                    roastBoard.forEach { roast ->
                        Text(roast, color = Color.White)
                    }
                }
            }
        }

        LoginRequiredOverlay(
            visible = showLoginOverlay,
            message = "Live-Verhoer ist im Guest-Modus nur zuschauen. Fuer Fragen, Votes, Roasts und Coins: Login.",
            onLoginClick = {
                showLoginOverlay = false
                onLoginRequired()
            }
        )
    }
}

@Composable
private fun RowScope.LivePanel(title: String) {
    Surface(
        modifier = Modifier
            .weight(1f)
            .height(170.dp),
        color = Color.Transparent,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, NeonPink.copy(alpha = 0.6f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(listOf(Color(0xFF0C0C0C), Color(0xFF1B0D1A), Color(0xFF072017)))
                )
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.AccountCircle, contentDescription = null, tint = ToxicGreen, modifier = Modifier.size(42.dp))
                Text(title, color = Color.White, fontWeight = FontWeight.Bold)
                Text("Kamera live", color = NeonPink, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

private fun formatTimer(seconds: Int): String {
    val minute = seconds / 60
    val rest = seconds % 60
    return "%02d:%02d".format(minute, rest)
}
