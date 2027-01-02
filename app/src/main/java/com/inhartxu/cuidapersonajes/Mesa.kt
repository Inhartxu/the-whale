package com.inhartxu.cuidapersonajes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

// Mesa de la cocina: desliza para ver todas las comidas y arrastra una al personaje para darle de comer.
@Composable
fun MesaComida(juego: Juego, areaPersonaje: Rect?, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF8D6E63).copy(alpha = 0.85f)
    ) {
        Column(Modifier.padding(vertical = 8.dp)) {
            Text(
                "🍽️ Mesa · desliza y arrastra una comida al personaje",
                color = Color.White,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Comida.entries.forEach { c ->
                    TarjetaComida(
                        comida = c,
                        cantidad = juego.inventario[c] ?: 0,
                        areaPersonaje = areaPersonaje,
                        onSoltar = { juego.alimentar(c) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaComida(
    comida: Comida,
    cantidad: Int,
    areaPersonaje: Rect?,
    onSoltar: () -> Unit
) {
    var base by remember { mutableStateOf<Rect?>(null) }
    var arrastre by remember { mutableStateOf(Offset.Zero) }
    var arrastrando by remember { mutableStateOf(false) }
    val areaActual by rememberUpdatedState(areaPersonaje)
    val alSoltar by rememberUpdatedState(onSoltar)
    val hayComida = cantidad > 0

    Surface(
        modifier = Modifier
            .size(width = 76.dp, height = 90.dp)
            .onGloballyPositioned { base = it.boundsInWindow() }
            .zIndex(if (arrastrando) 1f else 0f)
            .offset { IntOffset(arrastre.x.roundToInt(), arrastre.y.roundToInt()) }
            .clickable(enabled = hayComida) { alSoltar() }
            .pointerInput(comida, hayComida) {
                if (!hayComida) return@pointerInput
                detectDragGesturesAfterLongPress(
                    onDragStart = { arrastrando = true },
                    onDrag = { change, amount ->
                        change.consume()
                        arrastre += amount
                    },
                    onDragEnd = {
                        val b = base
                        val area = areaActual
                        val soltadoEnPersonaje = b != null && area != null &&
                            area.contains(b.center + arrastre)
                        arrastrando = false
                        arrastre = Offset.Zero
                        if (soltadoEnPersonaje) alSoltar()
                    },
                    onDragCancel = {
                        arrastrando = false
                        arrastre = Offset.Zero
                    }
                )
            },
        shape = RoundedCornerShape(12.dp),
        color = if (hayComida) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.4f),
        tonalElevation = if (arrastrando) 8.dp else 2.dp
    ) {
        Column(
            Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(comida.emoji, fontSize = 28.sp)
            Text(comida.nombre, fontSize = 11.sp, textAlign = TextAlign.Center)
            Text("x$cantidad", fontSize = 11.sp)
        }
    }
}
