package com.maskenapp2.ui.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun QuantumProtectionBanner(
	label: String = "QUANTUM-PROTECTED MASKEN-ROULETTE"
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.background(
				brush = Brush.horizontalGradient(listOf(Color(0x66FF00AA), Color(0x6600FF9F))),
				shape = RoundedCornerShape(16.dp)
			)
			.border(1.dp, Color(0xFF00FF9F), RoundedCornerShape(16.dp))
			.padding(horizontal = 12.dp, vertical = 8.dp),
		horizontalArrangement = Arrangement.Center
	) {
		Text(
			text = label,
			color = Color(0xFFFF00AA),
			fontWeight = FontWeight.ExtraBold
		)
	}
}
