package com.inhartxu.cuidapersonajes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

// Vecindario: una fila de casas. Cada casa tiene en la puerta a su personaje, o está vacía.
@Composable
fun Vecindario(juego: Juego, onVolver: () -> Unit) {
    val scope = rememberCoroutineScope()
    val scroll = rememberScrollState()
    var adoptando by remember { mutableStateOf(false) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFBDE7FF), Color(0xFFEFFAFF))))
    ) {
        // Césped
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.4f)
                .background(Color(0xFF8BD17C))
        )

        Column(
            Modifier
                .fillMaxSize()
                .padding(top = 28.dp, start = 12.dp, end = 12.dp, bottom = 12.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = onVolver) { Text("← Volver") }
                Text(
                    "Vecindario",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF1B3A4B)
                )
            }

            Spacer(Modifier.height(24.dp))

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = {
                    scope.launch { scroll.animateScrollTo((scroll.value - 300).coerceAtLeast(0)) }
                }) { Text("◀", fontSize = 28.sp, color = Color(0xFF1B3A4B)) }

                Row(
                    Modifier
                        .weight(1f)
                        .horizontalScroll(scroll),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    repeat(MAX_PERSONAJES) { i ->
                        val pet = juego.pets.getOrNull(i)
                        Casa(
                            pet = pet,
                            indice = i,
                            onClick = {
                                if (pet != null) {
                                    juego.activo = i
                                    onVolver()
                                } else {
                                    adoptando = true
                                }
                            }
                        )
                    }
                }

                TextButton(onClick = {
                    scope.launch { scroll.animateScrollTo(scroll.value + 300) }
                }) { Text("▶", fontSize = 28.sp, color = Color(0xFF1B3A4B)) }
            }
        }
    }

    if (adoptando) {
        AdopcionDialogo(juego, onCerrar = { adoptando = false })
    }
}

@Composable
private fun Casa(pet: Pet?, indice: Int, onClick: () -> Unit) {
    val tejado = listOf(
        Color(0xFFE57373), Color(0xFF64B5F6), Color(0xFFFFB74D),
        Color(0xFF81C784), Color(0xFFBA68C8), Color(0xFF4DB6AC)
    )[indice % 6]

    Column(
        Modifier
            .width(130.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Tejado
        Canvas(Modifier.width(130.dp).height(60.dp)) {
            val techo = Path().apply {
                moveTo(0f, size.height)
                lineTo(size.width / 2f, 0f)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(path = techo, color = tejado)
        }
        // Fachada con la puerta
        Box(
            Modifier
                .width(130.dp)
                .height(130.dp)
                .background(
                    Color(0xFFFFF3E0),
                    RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp)
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                Modifier
                    .size(width = 56.dp, height = 78.dp)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(if (pet != null) Color(0xFF6D4C41) else Color(0xFF3E2723)),
                contentAlignment = Alignment.Center
            ) {
                if (pet != null) {
                    Criatura(
                        especie = pet.especie,
                        etapa = pet.etapa(),
                        animo = pet.animo(),
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        }
        Text(
            pet?.nombre ?: "Vacío",
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFF1B3A4B),
            textAlign = TextAlign.Center
        )
    }
}
