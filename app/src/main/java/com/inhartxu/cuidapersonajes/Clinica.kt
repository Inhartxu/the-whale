package com.inhartxu.cuidapersonajes

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// Clínica: la médica atiende al personaje (o al huevo) activo.
// Curar muestra el termómetro en la boca y la compresa de hielo en la cabeza.
@Composable
fun Clinica(juego: Juego, onCerrar: () -> Unit) {
    val p = juego.actual
    var curando by remember { mutableStateOf(false) }
    LaunchedEffect(curando) {
        if (curando) {
            delay(2500)
            juego.curar()
            curando = false
        }
    }
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Image(
            painter = painterResource(R.drawable.clinica_fondo),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 28.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = onCerrar) { Text("← Volver") }
            Text("🪙 ${juego.monedas}", style = MaterialTheme.typography.titleMedium, color = Color(0xFF1B3A4B))
        }
        if (p != null) {
            Criatura(
                especie = p.especie,
                etapa = p.etapa(),
                animo = p.animo(),
                modifier = Modifier.align(Alignment.Center).offset(x = (-50).dp).size(200.dp)
            )
            if (curando) {
                Text("🌡️", fontSize = 42.sp, modifier = Modifier.align(Alignment.Center).offset(x = (-50).dp, y = 40.dp))
                Text("🧊", fontSize = 42.sp, modifier = Modifier.align(Alignment.Center).offset(x = (-50).dp, y = (-80).dp))
            }
            Image(
                painter = painterResource(R.drawable.medica_gato),
                contentDescription = "Médica",
                contentScale = ContentScale.Fit,
                modifier = Modifier.align(Alignment.Center).offset(x = 110.dp, y = 60.dp).size(150.dp)
            )
            Row(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(onClick = { juego.comprarPocion() }) { Text("🧪 Poción · 🪙 500") }
                Button(onClick = { curando = true }, enabled = !curando && p.salud < 100.0) { Text("🩹 Curar") }
            }
        } else {
            Text("Adopta un personaje primero.", modifier = Modifier.align(Alignment.Center))
        }
    }
}
