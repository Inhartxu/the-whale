package com.inhartxu.cuidapersonajes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Nevera de la cocina: arriba eliges Tienda o Comida.
@Composable
fun NeveraDialogo(juego: Juego, onCerrar: () -> Unit) {
    var tienda by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                TextButton(onClick = { tienda = true }) {
                    Text(
                        "🛒 Tienda",
                        color = if (tienda) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
                TextButton(onClick = { tienda = false }) {
                    Text(
                        "🍎 Comida",
                        color = if (!tienda) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("🪙 Monedas: ${juego.monedas}")
                if (tienda) {
                    Text("Cada comida cuesta 1 moneda.")
                    Comida.entries.forEach { c ->
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            Text("${c.emoji} ${c.nombre} (${juego.inventario[c] ?: 0})")
                            Button(
                                onClick = { juego.comprar(c, 1) },
                                enabled = juego.monedas >= 1
                            ) { Text("+1") }
                        }
                    }
                } else {
                    Text("Tienes ${juego.alimentos} comidas.")
                    Comida.entries.forEach { c ->
                        Text("${c.emoji} ${c.nombre}: ${juego.inventario[c] ?: 0}")
                    }
                    Button(
                        onClick = {
                            juego.comer()
                            onCerrar()
                        },
                        enabled = juego.alimentos > 0 && juego.actual?.let { !it.dormido && !it.muerto } == true,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Dar de comer") }
                }
            }
        },
        confirmButton = { TextButton(onClick = onCerrar) { Text("Cerrar") } }
    )
}
