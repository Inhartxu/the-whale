package com.inhartxu.cuidapersonajes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

// Escala de cada etapa tras el huevo (bebé, joven, adulto)
private val ESCALAS = floatArrayOf(1f, 0.6f, 0.8f, 1f)

// Los personajes son las imágenes de cada especie. El huevo se dibuja con código, de su color.
@Composable
fun Criatura(especie: Especie, etapa: Int, animo: Animo, modifier: Modifier = Modifier) {
    if (etapa == 0) {
        Canvas(modifier) {
            val k = size.width / 200f
            withTransform({ scale(k, k, Offset.Zero) }) {
                dibujarHuevo(especie)
            }
        }
    } else {
        val escala = ESCALAS[etapa]
        Image(
            painter = painterResource(imagenDe(especie)),
            contentDescription = especie.nombre,
            contentScale = ContentScale.Fit,
            colorFilter = if (animo == Animo.MUERTO) {
                ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
            } else {
                null
            },
            modifier = modifier.graphicsLayer {
                scaleX = escala
                scaleY = escala
            }
        )
    }
}

private fun imagenDe(especie: Especie): Int = when (especie) {
    Especie.POLLITO -> R.drawable.gallina
    Especie.DRAGON -> R.drawable.dragon_rosa
    Especie.DRAGON_AZUL -> R.drawable.dragon_azul
    Especie.BALLENA -> R.drawable.ballena_morada
    Especie.CONEJO -> R.drawable.conejo
    Especie.RENO -> R.drawable.reno
    Especie.RATON_CHEF -> R.drawable.chef_raton
    Especie.GATO_GAMBA -> R.drawable.gato_gamba
    Especie.SUSHI_PEZ -> R.drawable.sushi_pez
    Especie.PERRO_SALCHICHA -> R.drawable.salchicha
    Especie.TORTUGA -> R.drawable.tortuga
    Especie.RAYA_CREPE -> R.drawable.raya_crepe
    Especie.SERPIENTE_DONUT -> R.drawable.dona_serpiente
    Especie.AJOLOTE_ROSA -> R.drawable.ajolote_rosa
    Especie.DRAGON_AMARILLO -> R.drawable.dragon_amarillo
    Especie.DRAGON_VERDE -> R.drawable.dragon_verde
    Especie.DRAGON_ROJO -> R.drawable.dragon_rojo
    Especie.DRAGON_MORADO -> R.drawable.dragon_morado
    Especie.VACA_VERDE -> R.drawable.vaca_verde
    Especie.MONSTRUO_AZUL -> R.drawable.monstruo_azul
    Especie.GATO_NARANJA -> R.drawable.gato_naranja
    Especie.OSO_NAVIDAD -> R.drawable.oso_navidad
    Especie.CACTUS_LAZO -> R.drawable.cactus_lazo
    Especie.POLLITO_AMARILLO -> R.drawable.pollito_amarillo
    Especie.PATO_GAFAS -> R.drawable.pato_gafas
    Especie.ERIZO -> R.drawable.erizo
    Especie.DINO_AZUL -> R.drawable.dino_azul
    Especie.TIBURON_NINO -> R.drawable.tiburon_nino
    Especie.UNICORNIO_PANDA -> R.drawable.unicornio_panda
    Especie.PANDA_TE -> R.drawable.panda_te
}

// Colores del huevo: relleno claro y contorno
private fun colorHuevo(especie: Especie): Pair<Color, Color> = when (especie) {
    Especie.POLLITO -> Color(0xFFFFF8E1) to Color(0xFF8D6E63)
    Especie.DRAGON -> Color(0xFFFFCDD2) to Color(0xFFE57373)
    Especie.DRAGON_AZUL -> Color(0xFFBBDEFB) to Color(0xFF1E88E5)
    Especie.BALLENA -> Color(0xFFE1BEE7) to Color(0xFF8E24AA)
    Especie.CONEJO -> Color(0xFFD7CCC8) to Color(0xFF8D6E63)
    Especie.RENO -> Color(0xFFD7CCC8) to Color(0xFF6D4C41)
    Especie.RATON_CHEF -> Color(0xFFECEFF1) to Color(0xFF607D8B)
    Especie.GATO_GAMBA -> Color(0xFFFFE0B2) to Color(0xFFEF6C00)
    Especie.SUSHI_PEZ -> Color(0xFFFFF3E0) to Color(0xFFE65100)
    Especie.PERRO_SALCHICHA -> Color(0xFFFFE0B2) to Color(0xFFA1887F)
    Especie.TORTUGA -> Color(0xFFDCEDC8) to Color(0xFF2E7D32)
    Especie.RAYA_CREPE -> Color(0xFFFFE0B2) to Color(0xFFB71C1C)
    Especie.SERPIENTE_DONUT -> Color(0xFFFFF8E1) to Color(0xFFBF8040)
    Especie.AJOLOTE_ROSA -> Color(0xFFFCE4EC) to Color(0xFF8E24AA)
    Especie.DRAGON_AMARILLO -> Color(0xFFFFF59D) to Color(0xFFF9A825)
    Especie.DRAGON_VERDE -> Color(0xFFC8E6C9) to Color(0xFF2E7D32)
    Especie.DRAGON_ROJO -> Color(0xFFFFCDD2) to Color(0xFFC62828)
    Especie.DRAGON_MORADO -> Color(0xFFE1BEE7) to Color(0xFF6A1B9A)
    Especie.VACA_VERDE -> Color(0xFFF1F8E9) to Color(0xFF689F38)
    Especie.MONSTRUO_AZUL -> Color(0xFFBBDEFB) to Color(0xFF1565C0)
    Especie.GATO_NARANJA -> Color(0xFFFFE0B2) to Color(0xFFEF6C00)
    Especie.OSO_NAVIDAD -> Color(0xFFF5F5F5) to Color(0xFFC62828)
    Especie.CACTUS_LAZO -> Color(0xFFC8E6C9) to Color(0xFF2E7D32)
    Especie.POLLITO_AMARILLO -> Color(0xFFFFF9C4) to Color(0xFFF9A825)
    Especie.PATO_GAFAS -> Color(0xFFFFF176) to Color(0xFFF57F17)
    Especie.ERIZO -> Color(0xFFD7CCC8) to Color(0xFF5D4037)
    Especie.DINO_AZUL -> Color(0xFFB0BEC5) to Color(0xFF37474F)
    Especie.TIBURON_NINO -> Color(0xFFBBDEFB) to Color(0xFF0D47A1)
    Especie.UNICORNIO_PANDA -> Color(0xFFE1BEE7) to Color(0xFF6A1B9A)
    Especie.PANDA_TE -> Color(0xFFF5F5F5) to Color(0xFF212121)
}

// Dibujo en un lienzo de 200 x 200 unidades
private fun DrawScope.dibujarHuevo(especie: Especie) {
    val (claro, contorno) = colorHuevo(especie)
    drawOval(Color.Black, Offset(54f, 179f), Size(92f, 14f), 0.15f)
    val camino = Path().apply {
        moveTo(100f, 34f)
        cubicTo(150f, 34f, 164f, 118f, 160f, 142f)
        cubicTo(156f, 170f, 130f, 180f, 100f, 180f)
        cubicTo(70f, 180f, 44f, 170f, 40f, 142f)
        cubicTo(36f, 118f, 50f, 34f, 100f, 34f)
        close()
    }
    val brush = Brush.radialGradient(
        colors = listOf(Color.White, claro, contorno),
        center = Offset(80f, 90f),
        radius = 120f
    )
    drawPath(camino, brush)
    drawPath(camino, contorno, style = Stroke(3f))
    drawOval(contorno, Offset(115f, 103f), Size(14f, 14f), 0.35f)
    drawOval(contorno, Offset(71f, 133f), Size(12f, 12f), 0.35f)
    drawOval(contorno, Offset(109f, 141f), Size(18f, 18f), 0.25f)
}
