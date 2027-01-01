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
        // Márgenes del aparato: arriba pulsadores, abajo d-pad y botones
        val margenLado = 34.dp
        val margenArriba = 120.dp
        val margenAbajo = 110.dp
        val anchoAparato = sw + margenLado * 2
        val altoAparato = sh + margenArriba + margenAbajo

        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = zoom
                    scaleY = zoom
                },
            contentAlignment = Alignment.Center
        ) {
            // Cuerpo tipo Game Boy (en vertical), como en la foto
            Box(
                Modifier
                    .size(anchoAparato, altoAparato)
                    .graphicsLayer { alpha = cuerpo }
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val w = size.width
                    val a = margenArriba.toPx()
                    val s = sh.toPx()
                    val b = margenAbajo.toPx()
                    val corner = 36.dp.toPx()
                    // Carcasa morada
                    drawRoundRect(
                        color = Color(0xFFC8A2E8),
                        cornerRadius = CornerRadius(corner, corner)
                    )
                    drawRoundRect(
                        color = Color(0xFF9A7AC4),
                        cornerRadius = CornerRadius(corner, corner),
                        style = Stroke(width = 3.dp.toPx())
                    )
                    // Marco de la pantalla
                    drawRoundRect(
                        color = Color(0xFF3F4A46),
                        topLeft = Offset(margenLado.toPx() - 6.dp.toPx(), a - 6.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(sw.toPx() + 12.dp.toPx(), s + 12.dp.toPx()),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                    )
                    val blanco = Color(0xFFEDE3F8)
                    // Pulsadores superiores (S/P, MUSIC y RESET ON/OFF)
                    listOf(20.dp.toPx(), 54.dp.toPx(), w - 74.dp.toPx(), w - 44.dp.toPx()).forEach { x ->
                        drawRoundRect(
                            color = blanco,
                            topLeft = Offset(x, 16.dp.toPx()),
                            size = androidx.compose.ui.geometry.Size(26.dp.toPx(), 9.dp.toPx()),
                            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                        )
                    }
                    // Cruceta (d-pad)
                    val cxD = w * 0.27f
                    val cyD = a + s + b * 0.45f
                    drawRoundRect(
                        color = blanco,
                        topLeft = Offset(cxD - 17.dp.toPx(), cyD - 6.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(34.dp.toPx(), 12.dp.toPx()),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    drawRoundRect(
                        color = blanco,
                        topLeft = Offset(cxD - 6.dp.toPx(), cyD - 17.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(12.dp.toPx(), 34.dp.toPx()),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    // Botones A/B (2 x 2)
                    val cxB = w * 0.73f
                    listOf(-14.dp, 14.dp).forEach { dx ->
                        listOf(-12.dp, 12.dp).forEach { dy ->
                            drawCircle(
                                color = blanco,
                                radius = 9.dp.toPx(),
                                center = Offset(cxB + dx.toPx(), cyD + dy.toPx())
                            )
                        }
                    }
                }
                Text(
                    "S/P",
                    fontSize = 5.sp,
                    color = Color(0xFF7A5CA0),
                    modifier = Modifier.align(Alignment.TopStart).offset(x = 22.dp, y = 27.dp)
                )
                Text(
                    "MUSIC",
                    fontSize = 5.sp,
                    color = Color(0xFF7A5CA0),
                    modifier = Modifier.align(Alignment.TopStart).offset(x = 52.dp, y = 27.dp)
                )
                Text(
                    "RESET ON/OFF",
                    fontSize = 5.sp,
                    color = Color(0xFF7A5CA0),
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = (-30).dp, y = 27.dp)
                )
                Text(
                    "ROTATE",
                    fontSize = 5.sp,
                    color = Color(0xFF7A5CA0),
                    modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-30).dp, y = (-16).dp)
                )
                Text(
                    "MINI GAME",
                    fontSize = 8.sp,
                    color = Color(0xFF7A5CA0),
                    modifier = Modifier.align(Alignment.BottomStart).offset(x = 30.dp, y = (-10).dp)
                )
            }

            // Pantalla: muestra el juego (la mascota que se está cuidando), reducido y recortado
            Box(
                Modifier
                    .size(sw, sh)
                    .offset(y = (margenArriba - margenAbajo) / 2)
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
