package com.maskenapp2.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maskenapp2.auth.SessionUser
import com.maskenapp2.data.model.LiveGift
import com.maskenapp2.data.repository.MaskenRepository
import com.maskenapp2.ml.MaskenMLManager

@Composable
fun VerhoerLiveScreen(
    user: SessionUser,
    onLoginRequired: () -> Unit
) {
    val gifts by MaskenRepository.gifts.collectAsStateWithLifecycle()
    var viewerCount by remember { mutableStateOf(1280) }
    var coinFlow by remember { mutableStateOf(320) }
    var chatSpeed by remember { mutableStateOf(140) }
    var roastText by remember { mutableStateOf("") }
    val roastBoard = remember { mutableStateListOf("Semis_XLR: Die Maske hat mehr Layer als der Plot.") }
    var showLoginOverlay by remember { mutableStateOf(false) }

    val hype = MaskenMLManager.predictLiveHype(
        viewerCount = viewerCount,
        giftValue = coinFlow,
        chatSpeedPerMinute = chatSpeed,
        coHosts = 2,
        maskenThemeFlag = true,
        messageSeriesPerMinute = listOf(40f, 55f, 71f, 83f, 120f, 132f)
    )

    val topRoastBonus = (roastBoard.firstOrNull()?.length ?: 0) / 2

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionCard(title = "Live-Verhoer Room") {
                Text("ML-Modell geladen - Maske wird entlarvt!", color = MaterialTheme.colorScheme.secondary)
                Text("Hype-Score: ${(hype.predictedHypeScore * 100).toInt()}%", color = MaterialTheme.colorScheme.onSurface)
                Text("Entlarvt heute? ${if (hype.willGoViral) "Ja" else "Noch unklar"}", color = MaterialTheme.colorScheme.onSurface)
                Text("Confidence ${(hype.confidence * 100).toInt()}% | Top-Roast-Bonus +$topRoastBonus Coins", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        item {
            SectionCard(title = "Live-Kontrollen") {
                OutlinedTextField(
                    value = viewerCount.toString(),
                    onValueChange = { viewerCount = it.toIntOrNull() ?: viewerCount },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Viewer-Rush") }
                )
                OutlinedTextField(
                    value = coinFlow.toString(),
                    onValueChange = { coinFlow = it.toIntOrNull() ?: coinFlow },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Coin-Flow") }
                )
                OutlinedTextField(
                    value = chatSpeed.toString(),
                    onValueChange = { chatSpeed = it.toIntOrNull() ?: chatSpeed },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Roast-Speed / Minute") }
                )
            }
        }

        item {
            SectionCard(title = "Roast-Board") {
                OutlinedTextField(
                    value = roastText,
                    onValueChange = { roastText = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Roast reinschreiben") }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = {
                        if (roastText.isNotBlank()) {
                            roastBoard.add(0, "${user.username}: ${roastText.trim()}")
                            roastText = ""
                        }
                    }, modifier = Modifier.weight(1f)) {
                        Text("Roast pushen")
                    }
                    Button(onClick = {
                        if (user.isGuest) showLoginOverlay = true
                        else roastBoard.add(0, "${user.username}: Kabel durchgeschnitten, Maske gefallen.")
                    }, modifier = Modifier.weight(1f)) {
                        Text("Entlarven")
                    }
                }
            }
        }

        item {
            SectionCard(title = "Gifts") {
                GiftButtons(gifts = gifts, user = user, onLoginRequired = {
                    showLoginOverlay = true
                })
            }
        }

        items(roastBoard) { line ->
            Text(line, color = MaterialTheme.colorScheme.onSurface)
        }
    }

    LoginRequiredOverlay(
        visible = showLoginOverlay,
        message = "Interaktion im Live-Verhoer braucht Login. Guest-Modus darf zuschauen.",
        onLoginClick = {
            showLoginOverlay = false
            onLoginRequired()
        }
    )
}

@Composable
private fun GiftButtons(
    gifts: List<LiveGift>,
    user: SessionUser,
    onLoginRequired: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        gifts.forEach { gift ->
            Button(onClick = {
                if (!MaskenRepository.sendGift(user, gift)) onLoginRequired()
            }, modifier = Modifier.fillMaxWidth()) {
                Text("${gift.name} • ${gift.coinCost} Coins")
            }
        }
    }
}
