package com.inhartxu.cuidapersonajes

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

// Corazón que aparece al acariciar, en coordenadas de pantalla
class Corazon(val id: Int, val x: Float, val y: Float)

// Capa con los corazones que flotan hacia arriba y desaparecen
@Composable
fun CapaCorazones(corazones: SnapshotStateList<Corazon>) {
    Box(Modifier.fillMaxSize()) {
        corazones.forEach { c ->
            key(c.id) {
                FlotaCorazon(c) { corazones.remove(c) }
            }
        }
    }
}

@Composable
private fun FlotaCorazon(c: Corazon, alTerminar: () -> Unit) {
    val progreso = remember { Animatable(0f) }
    LaunchedEffect(c.id) {
        progreso.animateTo(1f, tween(900))
        alTerminar()
    }
    Text(
        "💗",
        fontSize = 26.sp,
        modifier = Modifier
            .offset {
                IntOffset(c.x.roundToInt(), (c.y - 120.dp.toPx() * progreso.value).roundToInt())
            }
            .graphicsLayer { alpha = 1f - progreso.value }
    )
}
