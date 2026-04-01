package com.maskenapp2.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.maskenapp2.ui.theme.Asphalt
import com.maskenapp2.ui.theme.CoalBlack
import com.maskenapp2.ui.theme.NeonPink
import com.maskenapp2.ui.theme.ToxicGreen

@Composable
fun NeonAppBackground(content: @Composable BoxScope.() -> Unit) {
    val backgroundBrush = remember {
        Brush.radialGradient(
            colors = listOf(NeonPink.copy(alpha = 0.16f), ToxicGreen.copy(alpha = 0.12f), CoalBlack),
            radius = 1400f
        )
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .background(backgroundBrush),
        content = content
    )
}

@Composable
fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        color = Asphalt.copy(alpha = 0.88f),
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, NeonPink.copy(alpha = 0.24f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                content()
            }
        )
    }
}

@Composable
fun LoginRequiredOverlay(
    visible: Boolean,
    message: String,
    onLoginClick: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.62f)),
            contentAlignment = Alignment.Center
        ) {
            SectionCard(title = "Login erforderlich", modifier = Modifier.padding(24.dp)) {
                Text(message, color = MaterialTheme.colorScheme.onSurface)
                Button(onClick = onLoginClick) {
                    Text("Zu Login und Registrierung")
                }
            }
        }
    }
}

@Composable
fun XlrTag(label: String, icon: ImageVector? = null, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f))
            .border(1.dp, ToxicGreen.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = NeonPink, modifier = Modifier.size(16.dp))
        }
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun LiveRingAvatar(label: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(84.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(NeonPink, ToxicGreen)
                )
            )
            .padding(3.dp)
            .background(CoalBlack, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label.take(2).uppercase(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun MlBoostBadge(boostPercent: Int, isActive: Boolean, modifier: Modifier = Modifier) {
    val accent = if (isActive) ToxicGreen else NeonPink
    val background = if (isActive) Color(0x2200FF9F) else Color(0x22FF00FF)
    Text(
        text = if (isActive) "ML-Boost +$boostPercent%" else "ML Fallback aktiv",
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .border(1.dp, accent, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        color = accent,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold
    )
}