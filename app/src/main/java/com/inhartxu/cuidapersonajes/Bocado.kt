package com.inhartxu.cuidapersonajes

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

// Un bocado: la comida sale de la mano del personaje, sube a la boca, se encoge y dice "am"
@Composable
fun BocadoAnimado(comida: Comida, area: Rect) {
    val progreso = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progreso.animateTo(1f, tween(1300, easing = LinearEasing))
    }
    val p = progreso.value

    // Mano (lado izquierdo del personaje) y boca (centro, un poco arriba)
    val mano = Offset(area.left + area.width * 0.18f, area.top + area.height * 0.55f)
    val boca = Offset(area.center.x, area.top + area.height * 0.42f)

    // 0–30 %: la comida está en la mano
    // 30–70 %: sube a la boca y se encoge
    // 70–100 %: desaparece dentro y sale el "am"
    val subida = FastOutSlowInEasing.transform(((p - 0.3f) / 0.4f).coerceIn(0f, 1f))
    val x = mano.x + (boca.x - mano.x) * subida
    val y = mano.y + (boca.y - mano.y) * subida
    val encogido = if (p < 0.3f) 1f else 1f - 0.75f * ((p - 0.3f) / 0.7f).coerceIn(0f, 1f)
    val desaparece = ((p - 0.7f) / 0.3f).coerceIn(0f, 1f)
    val escala = encogido * (1f - 0.5f * desaparece)
    val alfa = 1f - desaparece
    val am = ((p - 0.5f) / 0.15f).coerceIn(0f, 1f) * (1f - ((p - 0.8f) / 0.2f).coerceIn(0f, 1f))

    // Boca: se abre y cierra tres veces (tres mordiscos)
    val abierta = if (p in 0.3f..0.75f) abs(sin(PI * 3 * ((p - 0.3f) / 0.45f))).toFloat() else 0f

    Box(Modifier.fillMaxSize()) {
        Canvas(
            Modifier
                .offset { IntOffset((boca.x - 22.dp.toPx()).roundToInt(), (boca.y - 12.dp.toPx()).roundToInt()) }
                .size(44.dp, 26.dp)
        ) {
            val h = size.height * abierta
            drawOval(
                color = Color(0xFF3E2723),
                topLeft = Offset(0f, (size.height - h) / 2f),
                size = Size(size.width, h)
            )
        }
        Text(
            comida.emoji,
            fontSize = 40.sp,
            modifier = Modifier
                .offset { IntOffset((x - 20.dp.toPx()).roundToInt(), (y - 22.dp.toPx()).roundToInt()) }
                .graphicsLayer {
                    scaleX = escala
                    scaleY = escala
                    alpha = alfa
                }
        )
        Text(
            "am",
            fontSize = 22.sp,
            color = Color(0xFF3E2723),
            modifier = Modifier
                .offset { IntOffset((boca.x + 16.dp.toPx()).roundToInt(), (boca.y - 34.dp.toPx()).roundToInt()) }
                .graphicsLayer {
                    alpha = am
                    scaleX = 0.8f + 0.4f * am
                    scaleY = 0.8f + 0.4f * am
                }
        )
    }
}
