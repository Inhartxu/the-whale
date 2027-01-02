package com.inhartxu.cuidapersonajes

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.awaitPointerEvent
import androidx.compose.ui.input.pointer.awaitPointerEventScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Apertura de la caja: se agita, sale una luz y el personaje aparece girando, cae y se queda.
@Composable
fun AperturaCaja(especie: Especie, alTerminar: () -> Unit) {
    val agitar = remember { Animatable(0f) }
    val luz = remember { Animatable(0f) }
    val giro = remember { Animatable(0f) }
    val caida = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // 1. La caja se agita
        repeat(10) { i -> agitar.animateTo(if (i % 2 == 0) 1f else -1f, tween(70)) }
        agitar.animateTo(0f, tween(70))
        // 2. Sale la luz
        luz.animateTo(1f, tween(600))
        // 3. El personaje gira en el aire y cae
        launch { giro.animateTo(1080f, tween(1300, easing = LinearEasing)) }
        caida.animateTo(1f, tween(1000, easing = FastOutLinearInEasing))
        delay(400)
        alTerminar()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xDD000000))
            // Consume los toques: nada de debajo responde durante la apertura
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent().changes.forEach { it.consume() }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Luz que sale de la caja
        Box(
            Modifier
                .size(280.dp)
                .graphicsLayer {
                    alpha = luz.value
                    scaleX = 0.6f + 0.6f * luz.value
                    scaleY = 0.6f + 0.6f * luz.value
                }
                .background(Brush.radialGradient(listOf(Color.White, Color.Transparent)))
        )
        // La caja, agitándose hasta que se abre
        if (luz.value < 1f) {
            Text(
                "🎁",
                fontSize = 96.sp,
                modifier = Modifier.graphicsLayer {
                    rotationZ = agitar.value * 12f
                    alpha = 1f - luz.value
                }
            )
        }
        // El personaje: aparece con la luz, gira y cae desde arriba
        Criatura(
            especie = especie,
            etapa = 1,
            animo = Animo.NORMAL,
            modifier = Modifier
                .size(160.dp)
                .graphicsLayer {
                    alpha = ((luz.value - 0.5f) / 0.5f).coerceIn(0f, 1f)
                    rotationY = giro.value
                    translationY = -200.dp.toPx() * (1f - caida.value)
                }
        )
    }
}
