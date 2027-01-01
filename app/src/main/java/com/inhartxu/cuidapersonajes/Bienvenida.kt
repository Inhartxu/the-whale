package com.inhartxu.cuidapersonajes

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

// Animación de entrada: un Tamagotchi se acerca hasta que su pantalla ocupa toda la app
// y entonces aparece la pantalla de juego.
@Composable
fun Bienvenida(juego: Juego, alTerminar: () -> Unit) {
    val progreso = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progreso.animateTo(1f, tween(2400, easing = FastOutSlowInEasing))
        alTerminar()
    }

    // La pantalla del Tamagotchi es el 30% del tamaño de la app; al acercarse vuelve al 100%
    val k = 0.3f
    val p = progreso.value
    val zoom = 1f + (1f / k - 1f) * p
    // El aparato se va desvaneciendo al final del acercamiento
    val cuerpo = (1f - (p - 0.6f) / 0.4f).coerceIn(0f, 1f)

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
        // Márgenes del aparato: arriba para el llavero, abajo para los botones
        val margenLado = 30.dp
        val margenArriba = 40.dp
        val margenAbajo = 90.dp

        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = zoom
                    scaleY = zoom
                },
            contentAlignment = Alignment.Center
        ) {
            // Cuerpo con forma de Tamagotchi: ovalado, llavero arriba y tres botones abajo
            Canvas(
                Modifier
                    .size(sw + margenLado * 2, sh + margenArriba + margenAbajo)
                    .graphicsLayer { alpha = cuerpo }
            ) {
                val w = size.width
                val h = size.height
                // Llavero
                drawCircle(
                    color = Color(0xFFB0BEC5),
                    radius = 12.dp.toPx(),
                    center = Offset(w / 2f, 6.dp.toPx()),
                    style = Stroke(width = 5.dp.toPx())
                )
                // Carcasa
                drawRoundRect(
                    color = Color(0xFFE85D75),
                    cornerRadius = CornerRadius(w * 0.5f, h * 0.42f)
                )
                drawRoundRect(
                    color = Color(0xFF9E2A4B),
                    cornerRadius = CornerRadius(w * 0.5f, h * 0.42f),
                    style = Stroke(width = 6.dp.toPx())
                )
                // Botones
                val yBotones = h - 34.dp.toPx()
                listOf(-26.dp, 0.dp, 26.dp).forEach { dx ->
                    drawCircle(
                        color = Color(0xFFFFE08A),
                        radius = 9.dp.toPx(),
                        center = Offset(w / 2f + dx.toPx(), yBotones)
                    )
                }
            }

            // Pantalla: muestra el juego reducido y recortado
            Box(
                Modifier
                    .size(sw, sh)
                    .offset(y = -(margenAbajo - margenArriba) / 2)
                    .clip(RoundedCornerShape(14.dp))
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
