package com.inhartxu.cuidapersonajes

import android.media.MediaPlayer
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlin.random.Random

// Pantalla de ducha: la foto ocupa toda la pantalla, cae agua encima, suena "jus, jus, jus"
// y una barra se llena en 25 segundos mientras el personaje tararea. Al terminar, llama a onTerminar.
@Composable
fun DuchaPantalla(onTerminar: () -> Unit) {
    val progreso = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        // Dura 25 segundos
        progreso.animateTo(1f, tween(25000, easing = LinearEasing))
        onTerminar()
    }

    // Sonido en bucle durante toda la ducha
    val contexto = LocalContext.current
    DisposableEffect(Unit) {
        val reproductor = MediaPlayer.create(contexto, R.raw.jus)
        reproductor?.isLooping = true
        reproductor?.start()
        onDispose { reproductor?.release() }
    }

    // Tarareo en bucle durante la ducha
    DisposableEffect(Unit) {
        val tarareo = MediaPlayer.create(contexto, R.raw.tarareo)
        tarareo?.isLooping = true
        tarareo?.start()
        onDispose { tarareo?.release() }
    }

    // Notas musicales que suben desde la cabeza del personaje
    val nota by rememberInfiniteTransition(label = "tarareo-notas").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing)),
        label = "nota"
    )

    // Gotas de agua que caen en bucle
    val caida by rememberInfiniteTransition(label = "agua").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700, easing = LinearEasing)),
        label = "caida"
    )
    val gotas = remember {
        val azar = Random(7)
        List(34) { Triple(azar.nextFloat(), azar.nextFloat(), 0.7f + azar.nextFloat() * 0.6f) }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.White)
            .clipToBounds()
            // Consume los toques: nada de debajo responde durante la ducha
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent().changes.forEach { it.consume() }
                    }
                }
            }
    ) {
        Image(
            painter = painterResource(R.drawable.ducha_fondo),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        // Agua cayendo
        Canvas(Modifier.fillMaxSize()) {
            gotas.forEach { (x, y0, velocidad) ->
                val fase = (caida * velocidad + y0) % 1f
                val yTop = fase * size.height
                val px = x * size.width
                drawLine(
                    color = Color(0xFF7FD3F5).copy(alpha = 0.75f),
                    start = Offset(px, yTop),
                    end = Offset(px - 4.dp.toPx(), yTop + 46.dp.toPx()),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        // Las notas del tarareo
        listOf(0f, 1f / 3f, 2f / 3f).forEach { desfase ->
            val fase = (nota + desfase) % 1f
            Text(
                "🎵",
                fontSize = 30.sp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(
                        x = (kotlin.math.sin(fase * 2 * Math.PI) * 26).dp,
                        y = (-fase * 150 - 40).dp
                    )
                    .graphicsLayer { alpha = 1f - fase }
            )
        }
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🚿 Duchando...", style = MaterialTheme.typography.titleMedium)
            LinearProgressIndicator(
                progress = { progreso.value },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .padding(top = 8.dp)
            )
        }
    }
}
