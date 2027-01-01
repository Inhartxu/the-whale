package com.inhartxu.cuidapersonajes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Nevera de la cocina: abre directamente la tienda. Cada fila tiene su botón Comprar.
@Composable
fun NeveraDialogo(juego: Juego, onCerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("🛒 Tienda") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🪙 Monedas: ${juego.monedas}")
                Comida.entries.forEach { c ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${c.emoji} ${c.nombre} (${juego.inventario[c] ?: 0}) · 🪙 ${c.precio}")
                        Button(
                            onClick = { juego.comprar(c, 1) },
                            enabled = juego.monedas >= c.precio
                        ) { Text("Comprar") }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onCerrar) { Text("Cerrar") } }
    )
}
