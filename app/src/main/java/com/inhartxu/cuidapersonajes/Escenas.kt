package com.inhartxu.cuidapersonajes

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

// Fondo de cada habitación: una ilustración a pantalla completa, recortada para llenar el recuadro.
@Composable
fun FondoHabitacion(habitacion: Habitacion, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(imagenFondo(habitacion)),
        contentDescription = habitacion.nombre,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

private fun imagenFondo(habitacion: Habitacion): Int = when (habitacion) {
    Habitacion.SALON -> R.drawable.fondo_salon
    Habitacion.PARQUE -> R.drawable.fondo_parque
    Habitacion.COCINA -> R.drawable.fondo_cocina
    Habitacion.BANO -> R.drawable.fondo_bano
    Habitacion.DORMITORIO -> R.drawable.fondo_dormitorio
}
