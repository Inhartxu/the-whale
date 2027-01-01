package com.inhartxu.cuidapersonajes

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val CASAS_POR_PAGINA = 3

// Vecindario: tres casas por página, apoyadas en la hierba. Las flechas deslizan a la página siguiente.
@Composable
fun Vecindario(juego: Juego, onVolver: () -> Unit) {
    var pagina by remember { mutableIntStateOf(0) }
    var adoptando by remember { mutableIntStateOf(-1) }
    val paginas = (MAX_PERSONAJES + CASAS_POR_PAGINA - 1) / CASAS_POR_PAGINA

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFBDE7FF), Color(0xFFEFFAFF))))
    ) {
        // Hierba: aquí se apoyan las casas
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.5f)
                .background(Color(0xFF8BD17C)),
            contentAlignment = Alignment.BottomCenter
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 36.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { pagina = (pagina - 1).coerceAtLeast(0) },
                    enabled = pagina > 0,
                    modifier = Modifier.width(44.dp)
                ) { Text("◀", fontSize = 26.sp, color = Color(0xFF1B3A4B)) }

                AnimatedContent(
                    targetState = pagina,
                    modifier = Modifier
                        .weight(1f)
                        .clipToBounds(),
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally { it } + fadeIn()) togetherWith
                                (slideOutHorizontally { -it } + fadeOut())
                        } else {
                            (slideInHorizontally { -it } + fadeIn()) togetherWith
                                (slideOutHorizontally { it } + fadeOut())
                        }
                    },
                    label = "paginas"
                ) { pag ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        repeat(CASAS_POR_PAGINA) { j ->
                            val i = pag * CASAS_POR_PAGINA + j
                            val pet = juego.pets.getOrNull(i)
                            Casa(
                                pet = pet,
                                indice = i,
                                onClick = {
                                    if (pet != null) {
                                        juego.activo = i
                                        onVolver()
                                    } else {
                                        adoptando = i
                                    }
                                }
                            )
                        }
                    }
                }

                TextButton(
                    onClick = { pagina = (pagina + 1).coerceAtMost(paginas - 1) },
                    enabled = pagina < paginas - 1,
                    modifier = Modifier.width(44.dp)
                ) { Text("▶", fontSize = 26.sp, color = Color(0xFF1B3A4B)) }
            }
        }

        // Cabecera
        Column(
            Modifier
                .fillMaxWidth()
                .padding(top = 28.dp, start = 12.dp, end = 12.dp)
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
            Spacer(Modifier.height(8.dp))
        }
    }

    if (adoptando >= 0) {
        AdopcionDialogo(juego, onCerrar = { adoptando = -1 })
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
            .width(88.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Tejado
        Canvas(Modifier.width(88.dp).height(44.dp)) {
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
                .width(88.dp)
                .height(100.dp)
                .background(
                    Color(0xFFFFF3E0),
                    RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp)
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                Modifier
                    .size(width = 40.dp, height = 60.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .background(if (pet != null) Color(0xFF6D4C41) else Color(0xFF3E2723)),
                contentAlignment = Alignment.Center
            ) {
                if (pet != null) {
                    Criatura(
                        especie = pet.especie,
                        etapa = pet.etapa(),
                        animo = pet.animo(),
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }
        Text(
            pet?.nombre ?: "Vacío",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF1B3A4B),
            textAlign = TextAlign.Center
        )
    }
}
