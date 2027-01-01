package com.inhartxu.cuidapersonajes

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

// Fondo de cada habitación: la habitación entera, y detrás la misma imagen llenando la pantalla, oscurecida.
@Composable
fun FondoHabitacion(habitacion: Habitacion, modifier: Modifier = Modifier) {
    val imagen = painterResource(imagenFondo(habitacion))
    Box(modifier) {
        Image(
            painter = imagen,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
        Image(
            painter = imagen,
            contentDescription = habitacion.nombre,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

private fun imagenFondo(habitacion: Habitacion): Int = when (habitacion) {
    Habitacion.SALON -> R.drawable.fondo_salon
    Habitacion.PARQUE -> R.drawable.fondo_parque
    Habitacion.COCINA -> R.drawable.fondo_cocina
    Habitacion.BANO -> R.drawable.fondo_bano
    Habitacion.DORMITORIO -> R.drawable.fondo_dormitorio
}
