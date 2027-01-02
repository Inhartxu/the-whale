package com.inhartxu.cuidapersonajes

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Dos casas por página, más grandes. Las flechas dan la vuelta (bucle): de la última vuelve a la primera.
private const val CASAS_POR_PAGINA = 2
private val TAM_CASA = 150.dp

@Composable
fun Vecindario(juego: Juego, onVolver: () -> Unit) {
    var pagina by remember { mutableIntStateOf(0) }
    var adoptando by remember { mutableIntStateOf(-1) }
    val paginas = (MAX_PERSONAJES + CASAS_POR_PAGINA - 1) / CASAS_POR_PAGINA

    Box(Modifier.fillMaxSize()) {
        // Cielo de fondo
        Image(
            painter = painterResource(R.drawable.cielo),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        BoxWithConstraints(Modifier.fillMaxSize()) {
            // Suelo y pasto: cuadrado abajo. La línea de tierra está al 56 % de su altura
            val lado = minOf(maxWidth, maxHeight)
            Image(
                painter = painterResource(R.drawable.suelo_pasto),
                contentDescription = null,
                modifier = Modifier.align(Alignment.BottomCenter).size(lado),
                contentScale = ContentScale.FillBounds
            )
            AnimatedContent(
                targetState = pagina,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = lado * 0.56f - 32.dp)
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

            // Flechas con bucle, sobre la hierba
            Row(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { pagina = (pagina - 1 + paginas) % paginas },
                    modifier = Modifier.width(44.dp)
                ) { Text("◀", fontSize = 26.sp, color = Color(0xFF1B3A4B)) }
                Spacer(Modifier.weight(1f))
                Text("${pagina + 1} / $paginas", color = Color(0xFF1B3A4B))
                Spacer(Modifier.weight(1f))
                TextButton(
                    onClick = { pagina = (pagina + 1) % paginas },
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
    val casas = listOf(
        R.drawable.casa_1, R.drawable.casa_2, R.drawable.casa_3, R.drawable.casa_4,
        R.drawable.casa_5, R.drawable.casa_6, R.drawable.casa_7, R.drawable.casa_8
    )

    Column(
        Modifier
            .width(TAM_CASA)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(TAM_CASA), contentAlignment = Alignment.BottomCenter) {
            Image(
                painter = painterResource(casas[indice % casas.size]),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (pet != null) 1f else 0.55f),
                contentScale = ContentScale.Fit
            )
            if (pet != null) {
                // Una mascota por casa: se asoma delante de la puerta
                Criatura(
                    especie = pet.especie,
                    etapa = pet.etapa(),
                    animo = pet.animo(),
                    modifier = Modifier.padding(bottom = 4.dp).size(46.dp)
                )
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
