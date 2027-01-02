package com.inhartxu.cuidapersonajes

import androidx.compose.animation.core.LinearEasing
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.pow
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text

// Animación de entrada: dos bastones de caramelo de Navidad forman un corazón,
// después el corazón se desvanece y la pantalla del juego se acerca hasta ocupar la app.
@Composable
fun Bienvenida(juego: Juego, alTerminar: () -> Unit) {
    val progreso = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progreso.animateTo(1f, tween(3200, easing = LinearEasing))
        alTerminar()
    }
    val p = progreso.value
    val k = 0.3f
    // Fase 1 (0 – 35 %): los caramelos entran y se colocan en forma de corazón
    val entrada = FastOutSlowInEasing.transform((p / 0.35f).coerceIn(0f, 1f))
    // Fase 2 (55 – 70 %): el corazón se desvanece
    val desvanece = ((p - 0.55f) / 0.15f).coerceIn(0f, 1f)
    // Fase 3 (60 – 100 %): la pantalla del juego se acerca hasta ocupar la app
    val acerca = FastOutSlowInEasing.transform(((p - 0.6f) / 0.4f).coerceIn(0f, 1f))
    val zoom = 1f + (1f / k - 1f) * acerca
    val aparecePantalla = ((p - 0.6f) / 0.1f).coerceIn(0f, 1f)

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF2B2D42)),
        contentAlignment = Alignment.Center
    ) {
        val anchoApp = maxWidth
        val altoApp = maxHeight
        val sw = anchoApp * k
        val sh = altoApp * k

        CorazonCaramelo(
            entrada = entrada,
            modifier = Modifier
                .size(200.dp)
                .graphicsLayer { alpha = 1f - desvanece }
        )

        Box(
            Modifier
                .size(sw, sh)
                .graphicsLayer {
                    scaleX = zoom
                    scaleY = zoom
                    alpha = aparecePantalla
                }
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF1B1F23))
                .clipToBounds()
        ) {
            Box(
                Modifier
                    .requiredSize(anchoApp, altoApp)
                    .graphicsLayer {
                        scaleX = k
                        scaleY = k
                        transformOrigin = TransformOrigin(0f, 0f)
                    }
            ) {
                VistaPrevia(juego)
            }
        }
    }
}

// Dos bastones de caramelo (rojo y blanco) que forman un corazón.
// Cada bastón es media curva de corazón: recto desde la punta, con el gancho arriba.
@Composable
private fun CorazonCaramelo(entrada: Float, modifier: Modifier) {
    Canvas(modifier) {
        val escala = size.minDimension / 40f
        val centro = Offset(size.width / 2f, size.height / 2f)
        val grosor = 14.dp.toPx()
        val raya = 12.dp.toPx()

        fun camino(inicio: Double, fin: Double, lado: Float): Path {
            // Al principio vienen de fuera girados; al final quedan en su sitio
            val giro = -lado * (1f - entrada) * 1.3f
            val despX = lado * (1f - entrada) * size.width * 0.6f
            val c = cos(giro.toDouble()).toFloat()
            val s = sin(giro.toDouble()).toFloat()
            val path = Path()
            for (i in 0..120) {
                val t = inicio + (fin - inicio) * i / 120.0
                val x = (16.0 * sin(t).pow(3)).toFloat()
                val y = (-(13 * cos(t) - 5 * cos(2 * t) - 2 * cos(3 * t) - cos(4 * t))).toFloat() - 2f
                val xr = x * c - y * s + despX / escala
                val yr = x * s + y * c
                val px = centro.x + xr * escala
                val py = centro.y + yr * escala
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            return path
        }

        val rayas = PathEffect.dashPathEffect(floatArrayOf(raya, raya), 0f)
        listOf(camino(PI, 0.0, 1f), camino(PI, 2 * PI, -1f)).forEach { ruta ->
            drawPath(ruta, Color.White, style = Stroke(width = grosor, cap = StrokeCap.Round))
            drawPath(ruta, Color(0xFFE53935), style = Stroke(width = grosor, cap = StrokeCap.Butt, pathEffect = rayas))
        }
    }
}

// Vista previa del juego, sin diálogos ni relojes, para que no interfiera con la pantalla real.
@Composable
private fun VistaPrevia(juego: Juego) {
    val p = juego.actual
    Box(Modifier.fillMaxSize()) {
        FondoHabitacion(
            habitacion = p?.habitacion ?: Habitacion.SALON,
            modifier = Modifier.fillMaxSize()
        )
        if (p != null) {
            Criatura(
                especie = p.especie,
                etapa = p.etapa(),
                animo = p.animo(),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(220.dp)
            )
        }
    }
}
