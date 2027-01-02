package com.inhartxu.cuidapersonajes

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

// Huevo con grietas: cada hora aparece una más (hasta 3).
private val GRIETAS = listOf(
    listOf(Offset(0.46f, 0.30f), Offset(0.53f, 0.40f), Offset(0.45f, 0.50f), Offset(0.55f, 0.62f)),
    listOf(Offset(0.62f, 0.36f), Offset(0.56f, 0.46f), Offset(0.67f, 0.56f)),
    listOf(Offset(0.36f, 0.60f), Offset(0.43f, 0.70f), Offset(0.34f, 0.80f))
)

@Composable
fun HuevoGrietas(cuantas: Int, modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Text("🥚", fontSize = 64.sp)
        Canvas(Modifier.fillMaxSize()) {
            for (i in 0 until cuantas.coerceIn(0, GRIETAS.size)) {
                val puntos = GRIETAS[i]
                val camino = Path().apply {
                    moveTo(puntos[0].x * size.width, puntos[0].y * size.height)
                    for (k in 1 until puntos.size) {
                        lineTo(puntos[k].x * size.width, puntos[k].y * size.height)
                    }
                }
                drawPath(camino, color = Color(0xFF3E2723), style = Stroke(width = 4f))
            }
        }
    }
}

// Se rompe el cascarón: el huevo tiembla, se rompe en trozos y se pone en marcha la salida del personaje.
@Composable
fun EclosionCascaron(alTerminar: () -> Unit) {
    val progreso = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progreso.animateTo(1f, tween(1800, easing = LinearEasing))
        alTerminar()
    }
    val p = progreso.value
    Box(Modifier.fillMaxSize().background(Color(0xCCFFFFFF)), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(240.dp)) {
            val w = size.width
            val h = size.height
            if (p < 0.45f) {
                // Temblor del huevo antes de romperse
                val temblor = sin(p * 80f) * 10f * (p / 0.45f)
                drawOval(
                    Color(0xFFFFF3E0),
                    topLeft = Offset(w * 0.2f + temblor, h * 0.12f),
                    size = Size(w * 0.6f, h * 0.76f)
                )
            } else {
                // Trozos de cascarón que salen volando y luz
                val f = (p - 0.45f) / 0.55f
                drawCircle(Color(0xFFFFF176).copy(alpha = (1f - f) * 0.8f), radius = w * 0.5f * f + 10f, center = Offset(w / 2f, h / 2f))
                for (i in 0 until 8) {
                    val ang = i * 45f * (Math.PI.toFloat() / 180f)
                    val d = w * 0.55f * f
                    val cx = w / 2f + cos(ang) * d
                    val cy = h / 2f + sin(ang) * d
                    drawOval(
                        Color(0xFFFFF3E0).copy(alpha = 1f - f),
                        topLeft = Offset(cx - w * 0.08f, cy - h * 0.08f),
                        size = Size(w * 0.16f, h * 0.16f)
                    )
                }
            }
        }
    }
}
