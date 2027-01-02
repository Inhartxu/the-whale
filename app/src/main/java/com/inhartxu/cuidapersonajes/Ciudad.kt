package com.inhartxu.cuidapersonajes

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

// Ciudad: el supermercado y la clínica, en la calle con cielo y pasto.
@Composable
fun Ciudad(onVolver: () -> Unit, onSupermercado: () -> Unit, onClinica: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.cielo),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val lado = minOf(maxWidth, maxHeight)
            Image(
                painter = painterResource(R.drawable.suelo_pasto),
                contentDescription = null,
                modifier = Modifier.align(Alignment.BottomCenter).size(lado),
                contentScale = ContentScale.FillBounds
            )
            // Los edificios se apoyan en la línea de la hierba
            Row(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = lado * 0.56f - 32.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                Edificio(R.drawable.edificio_super, "🛒 Supermercado", onSupermercado)
                Edificio(R.drawable.edificio_hospital, "🏥 Clínica", onClinica)
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 28.dp, start = 12.dp, end = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = onVolver) { Text("← Volver") }
            Text("Ciudad", style = MaterialTheme.typography.titleMedium, color = Color(0xFF1B3A4B))
        }
    }
}

@Composable
private fun Edificio(imagen: Int, nombre: String, alPulsar: () -> Unit) {
    Column(
        Modifier
            .width(165.dp)
            .clickable(onClick = alPulsar),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(imagen),
            contentDescription = nombre,
            modifier = Modifier.width(165.dp),
            contentScale = ContentScale.Fit
        )
        Text(
            nombre,
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFF1B3A4B),
            textAlign = TextAlign.Center
        )
    }
}
