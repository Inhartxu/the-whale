package com.inhartxu.cuidapersonajes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    private lateinit var juego: Juego

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        juego = Juego(getSharedPreferences("cuida_personajes", MODE_PRIVATE))
        setContent {
            val oscuro = isSystemInDarkTheme()
            MaterialTheme(
                colorScheme = if (oscuro) {
                    darkColorScheme(primary = Color(0xFF4FD1C5))
                } else {
                    lightColorScheme(primary = Color(0xFF2A9D8F))
                }
            ) {
                Pantalla(juego)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        juego.guardar()
    }
}

@Composable
fun Pantalla(juego: Juego) {
    // Busca actualizaciones en GitHub y muestra el aviso si hay una nueva versión
    UpdateCheck()

    // Reloj: avanza la simulación cada segundo
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            juego.tick(System.currentTimeMillis())
        }
    }

    val transicion = rememberInfiniteTransition(label = "movimiento")
    val vaiven by transicion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "vaiven"
    )

    var verAdopcion by remember { mutableStateOf(juego.pets.isEmpty()) }
    var verQuitar by remember { mutableStateOf(false) }
    var verAjustes by remember { mutableStateOf(false) }
    var buscarActualizaciones by remember { mutableStateOf(false) }
    val p = juego.actual

    if (verAjustes) {
        AjustesDialogo(
            onCerrar = { verAjustes = false },
            onBuscarActualizaciones = {
                verAjustes = false
                buscarActualizaciones = true
            }
        )
    }
    if (buscarActualizaciones) {
        BuscarActualizacion(onCerrar = { buscarActualizaciones = false })
    }

    Scaffold { relleno ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(relleno)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { verAjustes = true }) { Text("⚙ Ajustes") }
            }
            Text("Cuida a tu personaje", style = MaterialTheme.typography.headlineSmall)

            // Pestañas con los personajes
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                juego.pets.forEachIndexed { i, pet ->
                    FilterChip(
                        selected = i == juego.activo,
                        onClick = { juego.activo = i },
                        label = { Text(pet.nombre + if (pet.muerto) " ☠️" else "") }
                    )
                }
            }

            // Habitaciones: el personaje va a donde elijas
            if (p != null) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Habitacion.entries.forEach { h ->
                        FilterChip(
                            selected = p.habitacion == h,
                            onClick = { juego.irA(h) },
                            label = { Text("${h.emoji} ${h.nombre}") }
                        )
                    }
                }
            }

            // Escena: fondo de la habitación y el personaje encima
            Card(Modifier.fillMaxWidth()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(240.dp),
                    contentAlignment = Alignment.Center
                ) {
                    FondoHabitacion(
                        habitacion = p?.habitacion ?: Habitacion.SALON,
                        modifier = Modifier.matchParentSize()
                    )
                    if (p != null) {
                        val animo = p.animo()
                        val dy = if (animo == Animo.FELIZ) -14f * vaiven else 0f
                        val dx = if (animo == Animo.TRISTE || animo == Animo.ENFERMO) (vaiven - 0.5f) * 8f else 0f
                        Criatura(
                            especie = p.especie,
                            etapa = p.etapa(),
                            animo = animo,
                            modifier = Modifier
                                .size(190.dp)
                                .offset(x = dx.dp, y = dy.dp)
                        )
                        Text(
                            text = when (animo) {
                                Animo.MUERTO -> "☠️"
                                Animo.DORMIDO -> "💤"
                                Animo.ENFERMO -> "🤒"
                                else -> ""
                            },
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                            fontSize = 22.sp
                        )
                    } else {
                        Text("🪹", fontSize = 64.sp)
                    }
                }
            }

            if (p != null) {
                Text(
                    "${p.nombre} · ${p.especie.nombre}",
                    style = MaterialTheme.typography.titleMedium
                )
                val subtitulo = if (p.eclosionado) {
                    "${ETAPAS[p.etapa()]} · ${p.edadMin.toInt()} min de vida"
                } else {
                    val falta = p.minutosParaEclosionar().toInt()
                    "Huevo · eclosiona en ${falta / 60} h ${falta % 60} min"
                }
                Text(subtitulo, style = MaterialTheme.typography.bodyMedium)

                listOf(
                    "Saciedad" to p.saciedad,
                    "Felicidad" to p.felicidad,
                    "Energía" to p.energia,
                    "Limpieza" to p.limpieza,
                    "Salud" to p.salud
                ).forEach { (nombre, valor) ->
                    Column(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(nombre)
                            Text("${valor.roundToInt()}%")
                        }
                        LinearProgressIndicator(
                            progress = { (valor / 100.0).toFloat() },
                            modifier = Modifier.fillMaxWidth(),
                            color = if (valor < 30) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                }

                Text(
                    juego.textoEstado(p),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )

                // Cuidado: el botón principal depende de la habitación en la que esté
                val vivo = !p.muerto
                val principal: Pair<String, () -> Unit> = when (p.habitacion) {
                    Habitacion.COCINA -> "🍎 Comer" to { juego.comer() }
                    Habitacion.BANO -> "🚿 Ducha" to { juego.limpiar() }
                    Habitacion.DORMITORIO -> (if (p.dormido) "☀️ Despertar" else "😴 Dormir") to { juego.dormirODespertar() }
                    Habitacion.SALON -> "🎾 Jugar" to { juego.jugar() }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = principal.second, enabled = vivo, modifier = Modifier.weight(1f)) {
                        Text(principal.first)
                    }
                    Button(onClick = { juego.medicina() }, enabled = vivo, modifier = Modifier.weight(1f)) {
                        Text("💊 Medicina")
                    }
                    Button(onClick = { juego.mimar() }, enabled = vivo, modifier = Modifier.weight(1f)) {
                        Text("💗 Mimar")
                    }
                }
            } else {
                Text("Adopta a tu primer personaje con + Nuevo personaje.", textAlign = TextAlign.Center)
            }

            // Gestión de personajes
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    if (juego.pets.size >= MAX_PERSONAJES) {
                        juego.avisar("Ya tienes $MAX_PERSONAJES personajes. Quita uno para adoptar otro.")
                    } else {
                        verAdopcion = true
                    }
                }) { Text("+ Nuevo personaje") }
                OutlinedButton(onClick = { verQuitar = true }, enabled = p != null) { Text("Quitar este") }
            }
        }
    }

    if (verAdopcion) {
        AdopcionDialogo(juego, onCerrar = { verAdopcion = false })
    }

    if (verQuitar && p != null) {
        AlertDialog(
            onDismissRequest = { verQuitar = false },
            title = { Text("¿Quitar a ${p.nombre}?") },
            text = { Text("Se borrará para siempre.") },
            confirmButton = {
                TextButton(onClick = {
                    juego.quitar()
                    verQuitar = false
                }) { Text("Quitar") }
            },
            dismissButton = {
                TextButton(onClick = { verQuitar = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun AdopcionDialogo(juego: Juego, onCerrar: () -> Unit) {
    var elegida by remember { mutableStateOf(Especie.POLLITO) }
    var nombre by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Adopta un personaje") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Especie.entries.chunked(3).forEach { fila ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            fila.forEach { especie ->
                                val marco = if (especie == elegida) MaterialTheme.colorScheme.primary else Color.Transparent
                                Column(
                                    Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(2.dp, marco, RoundedCornerShape(12.dp))
                                        .clickable { elegida = especie }
                                        .padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Criatura(especie, 1, Animo.NORMAL, Modifier.size(80.dp))
                                    Text(especie.nombre, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { if (it.length <= 12) nombre = it },
                    label = { Text("Nombre") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                juego.adoptar(elegida, nombre)
                onCerrar()
            }) { Text("Adoptar") }
        },
        dismissButton = {
            TextButton(onClick = onCerrar) { Text("Cancelar") }
        }
    )
}
