package com.inhartxu.cuidapersonajes

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

// Fondos de cada habitación, dibujados con formas sencillas y en proporción al tamaño de la pantalla.
@Composable
fun FondoHabitacion(habitacion: Habitacion, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        when (habitacion) {
            Habitacion.SALON -> dibujarSalon()
            Habitacion.COCINA -> dibujarCocina()
            Habitacion.BANO -> dibujarBano()
            Habitacion.DORMITORIO -> dibujarDormitorio()
        }
    }
}

private fun DrawScope.dibujarSalon() {
    val w = size.width
    val h = size.height
    drawRect(Color(0xFFFFF3E0))
    drawRect(Color(0xFFD7CCC8), Offset(0f, h * 0.72f), Size(w, h * 0.28f))
    // Televisión
    drawRect(Color(0xFF37474F), Offset(w * 0.62f, h * 0.18f), Size(w * 0.28f, h * 0.22f))
    drawRect(Color(0xFF81D4FA), Offset(w * 0.645f, h * 0.2f), Size(w * 0.23f, h * 0.18f))
    // Sofá
    drawRoundRect(Color(0xFF5C6BC0), Offset(w * 0.04f, h * 0.5f), Size(w * 0.44f, h * 0.24f), CornerRadius(12f))
    // Alfombra
    drawOval(Color(0xFFFFCCBC), Offset(w * 0.3f, h * 0.8f), Size(w * 0.5f, h * 0.1f))
}

private fun DrawScope.dibujarCocina() {
    val w = size.width
    val h = size.height
    drawRect(Color(0xFFE3F2FD))
    drawRect(Color(0xFFBCAAA4), Offset(0f, h * 0.72f), Size(w, h * 0.28f))
    // Armarios superiores
    drawRect(Color(0xFFD7CCC8), Offset(0f, h * 0.1f), Size(w * 0.75f, h * 0.2f))
    // Encimera y mueble de abajo
    drawRect(Color(0xFF8D6E63), Offset(0f, h * 0.5f), Size(w * 0.75f, h * 0.04f))
    drawRect(Color(0xFFA1887F), Offset(0f, h * 0.54f), Size(w * 0.75f, h * 0.18f))
    // Fogones
    drawCircle(Color(0xFF424242), radius = w * 0.04f, center = Offset(w * 0.2f, h * 0.47f))
    drawCircle(Color(0xFF424242), radius = w * 0.04f, center = Offset(w * 0.35f, h * 0.47f))
    // Nevera
    drawRoundRect(Color(0xFFECEFF1), Offset(w * 0.78f, h * 0.1f), Size(w * 0.2f, h * 0.62f), CornerRadius(8f))
    drawLine(Color(0xFF90A4AE), Offset(w * 0.8f, h * 0.35f), Offset(w * 0.8f, h * 0.5f), 4f)
}

private fun DrawScope.dibujarBano() {
    val w = size.width
    val h = size.height
    drawRect(Color(0xFFE0F7FA))
    // Azulejos
    var x = 0f
    while (x < w) {
        drawLine(Color(0xFFB2EBF2), Offset(x, 0f), Offset(x, h * 0.7f), 2f)
        x += w / 6f
    }
    var y = 0f
    while (y < h * 0.7f) {
        drawLine(Color(0xFFB2EBF2), Offset(0f, y), Offset(w, y), 2f)
        y += h / 8f
    }
    // Suelo
    drawRect(Color(0xFFB0BEC5), Offset(0f, h * 0.7f), Size(w, h * 0.3f))
    // Ducha
    drawLine(Color(0xFF607D8B), Offset(w * 0.8f, h * 0.05f), Offset(w * 0.8f, h * 0.25f), 6f)
    // Bañera
    drawRoundRect(Color.White, Offset(w * 0.62f, h * 0.35f), Size(w * 0.34f, h * 0.35f), CornerRadius(20f))
    drawRoundRect(Color(0xFFB2EBF2), Offset(w * 0.66f, h * 0.4f), Size(w * 0.26f, h * 0.25f), CornerRadius(16f))
    // Inodoro
    drawRoundRect(Color.White, Offset(w * 0.08f, h * 0.45f), Size(w * 0.14f, h * 0.25f), CornerRadius(10f))
    drawRoundRect(Color.White, Offset(w * 0.05f, h * 0.38f), Size(w * 0.2f, h * 0.1f), CornerRadius(10f))
}

private fun DrawScope.dibujarDormitorio() {
    val w = size.width
    val h = size.height
    drawRect(Color(0xFFF3E5F5))
    drawRect(Color(0xFFD7CCC8), Offset(0f, h * 0.72f), Size(w, h * 0.28f))
    // Ventana
    drawRect(Color(0xFFBBDEFB), Offset(w * 0.08f, h * 0.1f), Size(w * 0.25f, h * 0.25f))
    drawLine(Color.White, Offset(w * 0.205f, h * 0.1f), Offset(w * 0.205f, h * 0.35f), 3f)
    // Lámpara
    drawCircle(Color(0xFFFFF176), radius = w * 0.05f, center = Offset(w * 0.85f, h * 0.18f))
    // Cama: cabecero, colchón y almohada
    drawRoundRect(Color(0xFF5E35B1), Offset(w * 0.35f, h * 0.28f), Size(w * 0.07f, h * 0.42f), CornerRadius(8f))
    drawRoundRect(Color(0xFF7E57C2), Offset(w * 0.35f, h * 0.4f), Size(w * 0.6f, h * 0.28f), CornerRadius(10f))
    drawRoundRect(Color.White, Offset(w * 0.45f, h * 0.42f), Size(w * 0.14f, h * 0.08f), CornerRadius(8f))
}
