package com.inhartxu.cuidapersonajes

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.max

// Dibujo de los personajes en un lienzo de 200 x 200 unidades, igual que el prototipo SVG.

private class Paleta(
    val claro: Color,
    val cuerpo: Color,
    val sombra: Color,
    val vientre: Color,
    val extra: Color,
    val cresta: Color
)

private val PALETAS = mapOf(
    Especie.POLLITO to Paleta(
        Color(0xFFFFF59D), Color(0xFFFFD54F), Color(0xFFF9A825),
        Color(0xFFFFF8E1), Color(0xFFFF7043), Color(0xFFE53935)
    ),
    Especie.DRAGON to Paleta(
        Color(0xFFC8E6C9), Color(0xFF66BB6A), Color(0xFF2E7D32),
        Color(0xFFE8F5E9), Color(0xFF26A69A), Color(0xFFFFB300)
    ),
    Especie.BALLENA to Paleta(
        Color(0xFFE1F5FE), Color(0xFF4FC3F7), Color(0xFF0277BD),
        Color.White, Color(0xFF0288D1), Color(0xFFB3E5FC)
    )
)

private val INK = Color(0xFF1D3B4A)
private val ROSA = Color(0xFFFF8A80)
private val ESCALAS = floatArrayOf(1f, 0.8f, 0.9f, 1f)

@Composable
fun Criatura(especie: Especie, etapa: Int, animo: Animo, modifier: Modifier = Modifier) {
    val paleta = PALETAS.getValue(especie)
    Canvas(modifier) {
        val k = size.width / 200f
        withTransform({ scale(k, k, Offset.Zero) }) {
            elipse(100f, 186f, 46f, 7f, Color.Black, 0.15f)
            if (etapa == 0) {
                huevo(paleta)
            } else {
                val s = ESCALAS[etapa]
                withTransform({
                    translate(100f, 184f)
                    scale(s, s, Offset.Zero)
                    translate(-100f, -184f)
                }) {
                    when (especie) {
                        Especie.POLLITO -> pollito(paleta, etapa, animo)
                        Especie.DRAGON -> dragon(paleta, etapa, animo)
                        Especie.BALLENA -> ballena(paleta, etapa, animo)
                    }
                }
            }
        }
    }
}

private fun DrawScope.elipse(cx: Float, cy: Float, rx: Float, ry: Float, color: Color, alpha: Float = 1f) {
    drawOval(color, Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2), alpha)
}

// Cuerpo con degradado y contorno
private fun DrawScope.cuerpo(cx: Float, cy: Float, rx: Float, ry: Float, p: Paleta) {
    val brush = Brush.radialGradient(
        listOf(0f to p.claro, 0.6f to p.cuerpo, 1f to p.sombra),
        center = Offset(cx - rx * 0.3f, cy - ry * 0.4f),
        radius = max(rx, ry) * 1.6f
    )
    drawOval(brush, Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2))
    drawOval(p.sombra, Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2), style = Stroke(3f))
}

private fun DrawScope.forma(color: Color, alpha: Float = 1f, build: Path.() -> Unit) {
    drawPath(Path().apply(build), color, alpha)
}

private fun DrawScope.linea(color: Color, ancho: Float, build: Path.() -> Unit) {
    drawPath(Path().apply(build), color, style = Stroke(ancho, cap = StrokeCap.Round))
}

private fun DrawScope.huevo(p: Paleta) {
    val camino = Path().apply {
        moveTo(100f, 34f)
        cubicTo(150f, 34f, 164f, 118f, 160f, 142f)
        cubicTo(156f, 170f, 130f, 180f, 100f, 180f)
        cubicTo(70f, 180f, 44f, 170f, 40f, 142f)
        cubicTo(36f, 118f, 50f, 34f, 100f, 34f)
        close()
    }
    val brush = Brush.radialGradient(
        listOf(0f to p.claro, 0.6f to p.cuerpo, 1f to p.sombra),
        center = Offset(80f, 90f),
        radius = 120f
    )
    drawPath(camino, brush)
    drawPath(camino, p.sombra, style = Stroke(3f))
    elipse(74f, 78f, 9f, 12f, Color.White, 0.35f)
    elipse(122f, 110f, 7f, 7f, p.sombra, 0.35f)
    elipse(78f, 140f, 6f, 6f, p.sombra, 0.35f)
    elipse(118f, 150f, 9f, 9f, p.sombra, 0.25f)
}

// Ojos según el estado de ánimo
private fun DrawScope.ojos(animo: Animo, xs: List<Float>, y: Float) {
    xs.forEachIndexed { i, x ->
        when (animo) {
            Animo.DORMIDO -> linea(INK, 3.2f) {
                moveTo(x - 8, y)
                quadraticBezierTo(x, y + 7, x + 8, y)
            }
            Animo.FELIZ -> linea(INK, 3.5f) {
                moveTo(x - 8, y + 3)
                quadraticBezierTo(x, y - 6, x + 8, y + 3)
            }
            Animo.MUERTO -> linea(INK, 3f) {
                moveTo(x - 6, y - 6)
                lineTo(x + 6, y + 6)
                moveTo(x + 6, y - 6)
                lineTo(x - 6, y + 6)
            }
            else -> {
                val r = if (animo == Animo.NORMAL) 9f else 7f
                elipse(x, y, r * 0.8f, r, INK)
                elipse(x + 2.5f, y - 3.5f, 3f, 3f, Color.White)
                if (animo == Animo.TRISTE) {
                    val dy = if (i == 0) -13f to -19f else -19f to -13f
                    linea(INK, 2.5f) {
                        moveTo(x - 9, y + dy.first)
                        lineTo(x + 9, y + dy.second)
                    }
                    elipse(x + 4, y + 15, 2.5f, 4.5f, Color(0xFF64B5F6))
                }
            }
        }
    }
}

// Boca según el estado de ánimo
private fun DrawScope.boca(animo: Animo, x: Float, y: Float) {
    when (animo) {
        Animo.FELIZ -> forma(Color(0xFFB71C1C)) {
            moveTo(x - 9, y)
            quadraticBezierTo(x, y + 11, x + 9, y)
            close()
        }
        Animo.TRISTE -> linea(INK, 3f) {
            moveTo(x - 7, y + 5)
            quadraticBezierTo(x, y - 2, x + 7, y + 5)
        }
        Animo.ENFERMO -> linea(Color(0xFF5D4037), 2.5f) {
            moveTo(x - 9, y)
            lineTo(x - 6, y - 3)
            lineTo(x - 3, y)
            lineTo(x, y - 3)
            lineTo(x + 3, y)
            lineTo(x + 6, y - 3)
            lineTo(x + 9, y)
        }
        Animo.MUERTO, Animo.DORMIDO -> linea(INK, 3f) {
            moveTo(x - 4, y)
            lineTo(x + 4, y)
        }
        else -> linea(INK, 3f) {
            moveTo(x - 7, y)
            quadraticBezierTo(x, y + 6, x + 7, y)
        }
    }
}

// Mejillas rosas en los momentos contentos
private fun DrawScope.mejillas(animo: Animo, xs: List<Float>, y: Float) {
    if (animo != Animo.FELIZ && animo != Animo.NORMAL) return
    xs.forEach { x -> elipse(x, y, 7f, 4f, ROSA, 0.5f) }
}

private fun DrawScope.pollito(p: Paleta, et: Int, animo: Animo) {
    forma(p.sombra) {
        moveTo(44f, 116f)
        quadraticBezierTo(26f, 140f, 46f, 158f)
        quadraticBezierTo(56f, 140f, 62f, 128f)
        close()
    }
    forma(p.sombra) {
        moveTo(156f, 116f)
        quadraticBezierTo(174f, 140f, 154f, 158f)
        quadraticBezierTo(144f, 140f, 138f, 128f)
        close()
    }
    linea(p.extra, 5f) {
        moveTo(88f, 170f); lineTo(88f, 182f)
        moveTo(112f, 170f); lineTo(112f, 182f)
        moveTo(80f, 182f); lineTo(96f, 182f)
        moveTo(104f, 182f); lineTo(120f, 182f)
    }
    cuerpo(100f, 122f, 58f, 50f, p)
    elipse(100f, 144f, 34f, 20f, p.vientre, 0.7f)
    if (et == 1) {
        elipse(92f, 58f, 7f, 7f, p.cresta)
        elipse(104f, 52f, 8f, 8f, p.cresta)
        elipse(115f, 60f, 6f, 6f, p.cresta)
    } else {
        forma(p.cresta) {
            moveTo(84f, 72f)
            quadraticBezierTo(86f, 36f, 100f, 46f)
            quadraticBezierTo(104f, 24f, 116f, 40f)
            quadraticBezierTo(126f, 40f, 122f, 72f)
            close()
        }
    }
    ojos(animo, listOf(80f, 120f), 108f)
    forma(p.extra) {
        moveTo(92f, 126f)
        lineTo(108f, 126f)
        lineTo(100f, 140f)
        close()
    }
    mejillas(animo, listOf(66f, 134f), 124f)
}

private fun DrawScope.dragon(p: Paleta, et: Int, animo: Animo) {
    forma(p.cuerpo) {
        moveTo(140f, 150f)
        quadraticBezierTo(186f, 162f, 184f, 112f)
        quadraticBezierTo(196f, 156f, 150f, 172f)
        close()
    }
    if (et >= 2) {
        forma(p.extra, 0.9f) {
            moveTo(64f, 112f)
            quadraticBezierTo(18f, 70f, 28f, 36f)
            quadraticBezierTo(52f, 58f, 66f, 78f)
            quadraticBezierTo(44f, 92f, 64f, 112f)
            close()
        }
        forma(p.extra, 0.9f) {
            moveTo(136f, 112f)
            quadraticBezierTo(182f, 70f, 172f, 36f)
            quadraticBezierTo(148f, 58f, 134f, 78f)
            quadraticBezierTo(156f, 92f, 136f, 112f)
            close()
        }
    }
    if (et >= 1) {
        elipse(78f, 174f, 14f, 8f, p.sombra)
        elipse(122f, 174f, 14f, 8f, p.sombra)
    }
    cuerpo(100f, 132f, 50f, 44f, p)
    elipse(100f, 142f, 28f, 26f, p.vientre, 0.85f)
    if (et >= 2) {
        forma(p.cresta) {
            moveTo(70f, 58f); lineTo(60f, 30f); lineTo(84f, 50f); close()
        }
        forma(p.cresta) {
            moveTo(130f, 58f); lineTo(140f, 30f); lineTo(116f, 50f); close()
        }
    }
    cuerpo(100f, 84f, 42f, 36f, p)
    elipse(100f, 100f, 20f, 11f, p.vientre, 0.9f)
    elipse(94f, 96f, 2f, 2f, p.sombra)
    elipse(106f, 96f, 2f, 2f, p.sombra)
    ojos(animo, listOf(80f, 120f), 80f)
    boca(animo, 100f, 110f)
    mejillas(animo, listOf(66f, 134f), 98f)
}

private fun DrawScope.ballena(p: Paleta, et: Int, animo: Animo) {
    forma(p.sombra) {
        moveTo(150f, 118f)
        quadraticBezierTo(170f, 100f, 186f, 76f)
        quadraticBezierTo(184f, 108f, 176f, 124f)
        quadraticBezierTo(186f, 140f, 194f, 162f)
        quadraticBezierTo(170f, 148f, 150f, 134f)
        close()
    }
    cuerpo(100f, 122f, 62f, 46f, p)
    elipse(100f, 150f, 40f, 14f, p.vientre, 0.95f)
    forma(p.extra) {
        moveTo(96f, 160f)
        quadraticBezierTo(100f, 184f, 124f, 184f)
        quadraticBezierTo(110f, 166f, 116f, 156f)
        close()
    }
    elipse(80f, 92f, 16f, 6f, Color.White, 0.55f)
    if (et >= 2) {
        elipse(112f, 46f, 5f, 5f, p.cresta)
        elipse(122f, 34f, 4f, 4f, p.cresta)
        elipse(104f, 32f, 3f, 3f, p.cresta)
    }
    ojos(animo, listOf(72f), 106f)
    boca(animo, 60f, 130f)
    mejillas(animo, listOf(58f), 122f)
}
