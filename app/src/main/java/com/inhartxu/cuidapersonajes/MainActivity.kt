package com.inhartxu.cuidapersonajes

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.mutableIntStateOf
import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    private lateinit var juego: Juego

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Pantalla completa: ocultamos barras del sistema (se muestran al deslizar)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        juego = Juego(getSharedPreferences("cuida_personajes", MODE_PRIVATE))
        requestedOrientation = if (esHorizontal()) {
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        setContent {
            val oscuro = isSystemInDarkTheme()
            MaterialTheme(
                colorScheme = if (oscuro) {
                    darkColorScheme(primary = Color(0xFF4FD1C5))
                } else {
                    lightColorScheme(primary = Color(0xFF2A9D8F))
                }
            ) {
                var bienvenida by remember { mutableStateOf(true) }
                var enVecindario by remember { mutableStateOf(false) }
                when {
                    bienvenida -> Bienvenida(juego) { bienvenida = false }
                    enVecindario -> Vecindario(juego) { enVecindario = false }
                    else -> Pantalla(juego) { enVecindario = true }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        juego.guardar()
    }
}

@Composable
fun Pantalla(juego: Juego, onCasas: () -> Unit) {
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
    var verInfo by remember { mutableStateOf(true) }
    var verNevera by remember { mutableStateOf(false) }
    // Zona de pantalla donde está el personaje (para soltar comida encima)
    var areaPersonaje by remember { mutableStateOf<Rect?>(null) }
    val p = juego.actual
    val contexto = LocalContext.current
    val actividad = contexto as? Activity

    if (verAjustes) {
        AjustesDialogo(
            hayPersonaje = p != null,
            horizontal = contexto.esHorizontal(),
            onOrientacion = { actividad?.alternarOrientacion() },
            onCerrar = { verAjustes = false },
            onBuscarActualizaciones = {
                verAjustes = false
                buscarActualizaciones = true
            },
            onNuevo = {
                verAjustes = false
                if (juego.pets.size >= MAX_PERSONAJES) {
                    juego.avisar("Ya tienes $MAX_PERSONAJES personajes. Quita uno para adoptar otro.")
                } else {
                    verAdopcion = true
                }
            },
            onQuitar = {
                verAjustes = false
                verQuitar = true
            }
        )
    }
    if (buscarActualizaciones) {
        BuscarActualizacion(onCerrar = { buscarActualizaciones = false })
    }
    if (verNevera) {
        NeveraDialogo(juego) { verNevera = false }
    }


    // Pantalla completa: la habitación ocupa todo y los controles flotan encima
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        FondoHabitacion(
            habitacion = p?.habitacion ?: Habitacion.SALON,
            modifier = Modifier.fillMaxSize()
        )

        if (p != null) {
            val animo = p.animo()
            val dy = if (animo == Animo.FELIZ) -14f * vaiven else 0f
            val dx = if (animo == Animo.TRISTE || animo == Animo.ENFERMO) (vaiven - 0.5f) * 8f else 0f
            val tumbado = p.dormido && p.habitacion == Habitacion.DORMITORIO
            Criatura(
                especie = p.especie,
                etapa = p.etapa(),
                animo = animo,
                modifier = Modifier
                    .align(if (tumbado) BiasAlignment(0.6f, 0.32f) else Alignment.Center)
                    .size(if (tumbado) 130.dp else 220.dp)
                    .offset(x = dx.dp, y = dy.dp)
                    .graphicsLayer { rotationZ = if (tumbado) 90f else 0f }
                    .onGloballyPositioned { areaPersonaje = it.boundsInWindow() }
            )
            // Nevera: solo en la cocina
            if (p.habitacion == Habitacion.COCINA) {
                Column(
                    Modifier
                        .align(BiasAlignment(0.86f, 0.3f))
                        .size(width = 70.dp, height = 96.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFE3F2FD))
                        .clickable { verNevera = true },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("🧊", fontSize = 34.sp)
                    Text("Nevera", style = MaterialTheme.typography.labelMedium, color = Color(0xFF1B3A4B))
                }
            }
        } else {
            Text(
                "Adopta a tu primer personaje desde Ajustes.",
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                textAlign = TextAlign.Center
            )
        }

        // Arriba: un espacio, botones de casas y nuevo personaje, personajes y estado
        Column(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = 28.dp, start = 8.dp, end = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Button(onClick = onCasas) { Text("🏠 Casas") }
                Button(onClick = {
                    if (juego.pets.size >= MAX_PERSONAJES) {
                        juego.avisar("Ya tienes $MAX_PERSONAJES personajes. Quita uno para adoptar otro.")
                    } else {
                        verAdopcion = true
                    }
                }) { Text("+ Nuevo personaje") }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    juego.pets.forEachIndexed { i, pet ->
                        FilterChip(
                            selected = i == juego.activo,
                            onClick = { juego.activo = i },
                            label = { Text(pet.nombre + if (pet.muerto) " ☠️" else "") }
                        )
                    }
                }
                TextButton(onClick = { verAjustes = true }) { Text("⚙ Ajustes") }
            }
            if (p != null) {
                if (verInfo) {
                    Surface(
                        Modifier.clickable { verInfo = false },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                    ) {
                        Column(Modifier.padding(8.dp)) {
                            Text(
                                "${p.nombre} · ${p.especie.nombre}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            val subtitulo = if (p.eclosionado) {
                                "${ETAPAS[p.etapa()]} · ${p.edadMin.toInt()} min de vida"
                            } else {
                                val falta = p.minutosParaEclosionar().toInt()
                                "Huevo · eclosiona en ${falta / 60} h ${falta % 60} min"
                            }
                            Text(subtitulo, style = MaterialTheme.typography.bodySmall)
                            Text(juego.textoEstado(p), style = MaterialTheme.typography.bodySmall)
                            Text(
                                "🪙 ${juego.monedas} monedas · 🍎 ${juego.alimentos} alimentos",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                } else {
                    Surface(
                        Modifier.clickable { verInfo = true },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                    ) {
                        Text(
                            p.nombre,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Abajo: acción principal de la habitación y los botones circulares
        if (p != null) {
            val vivo = !p.muerto
            val principal: Pair<String, () -> Unit> = when (p.habitacion) {
                Habitacion.COCINA -> "🍎 Comer" to { juego.comer() }
                Habitacion.BANO -> "🚿 Ducha" to { juego.limpiar() }
                Habitacion.DORMITORIO -> (if (p.dormido) "☀️ Despertar" else "😴 Dormir") to { juego.dormirODespertar() }
                Habitacion.PARQUE -> "🎾 Jugar" to { juego.jugar() }
                Habitacion.SALON -> "🛋️ Mimar" to { juego.mimar() }
            }
            Column(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (p.habitacion == Habitacion.COCINA) {
                    MesaComida(juego, areaPersonaje)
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
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Habitacion.entries.forEach { h ->
                        BotonHabitacion(
                            habitacion = h,
                            valor = valorDe(p, h),
                            seleccionada = p.habitacion == h,
                            onClick = { juego.irA(h) }
                        )
                    }
                }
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

// Cada habitación enseña una necesidad: el anillo se vacía y se pone rojo cuando está baja.
private fun valorDe(p: Pet, h: Habitacion): Double = when (h) {
    Habitacion.COCINA -> p.saciedad
    Habitacion.SALON -> p.felicidad
    Habitacion.PARQUE -> p.felicidad
    Habitacion.BANO -> p.limpieza
    Habitacion.DORMITORIO -> p.energia
}

@Composable
fun BotonHabitacion(habitacion: Habitacion, valor: Double, seleccionada: Boolean, onClick: () -> Unit) {
    val color = if (valor < 30) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val marco = if (seleccionada) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, CircleShape) else Modifier
    Box(
        Modifier
            .size(62.dp)
            .then(marco)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            progress = { (valor / 100.0).toFloat().coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            color = color,
            strokeWidth = 5.dp,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Text(habitacion.emoji, fontSize = 26.sp)
    }
}

@Composable
fun AdopcionDialogo(juego: Juego, onCerrar: () -> Unit) {
    var indice by remember { mutableIntStateOf(0) }
    var nombre by remember { mutableStateOf("") }
    val lista = Especie.entries
    val elegida = lista[indice]

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Adopta un personaje") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Izquierda: retrocede en el orden de la lista
                    TextButton(onClick = { indice = (indice - 1 + lista.size) % lista.size }) {
                        Text("◀", fontSize = 28.sp)
                    }
                    AnimatedContent(
                        targetState = indice,
                        modifier = Modifier.weight(1f),
                        transitionSpec = {
                            if (targetState > initialState) {
                                (slideInHorizontally { it } + fadeIn()) togetherWith (slideOutHorizontally { -it } + fadeOut())
                            } else {
                                (slideInHorizontally { -it } + fadeIn()) togetherWith (slideOutHorizontally { it } + fadeOut())
                            }
                        },
                        label = "carrusel"
                    ) { i ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Criatura(lista[i], 1, Animo.NORMAL, Modifier.size(140.dp))
                            Text(lista[i].nombre, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    // Derecha: avanza en el orden de la lista
                    TextButton(onClick = { indice = (indice + 1) % lista.size }) {
                        Text("▶", fontSize = 28.sp)
                    }
                }
                Text("${indice + 1} / ${lista.size}", style = MaterialTheme.typography.labelMedium)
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

// Orientación: vertical por defecto; el ajuste la cambia y se recuerda.
fun Context.esHorizontal(): Boolean =
    getSharedPreferences("cuida_personajes", Context.MODE_PRIVATE).getBoolean("horizontal", false)

fun Activity.alternarOrientacion() {
    val prefs = getSharedPreferences("cuida_personajes", Context.MODE_PRIVATE)
    val horizontal = !prefs.getBoolean("horizontal", false)
    prefs.edit().putBoolean("horizontal", horizontal).apply()
    requestedOrientation = if (horizontal) {
        ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
    } else {
        ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }
}
