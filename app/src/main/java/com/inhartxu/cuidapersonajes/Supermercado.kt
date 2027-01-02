package com.inhartxu.cuidapersonajes

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Supermercado: estantes con comida. Tocas una comida y va al carrito (abajo).
// "Caja" (arriba a la derecha) te lleva al mostrador; "Comprar" paga y te saca de la tienda.
@Composable
fun Supermercado(juego: Juego, onCerrar: () -> Unit) {
    val carrito = remember { mutableStateMapOf<Comida, Int>() }
    var enCaja by remember { mutableStateOf(false) }
    val total = carrito.entries.sumOf { it.key.precio * it.value }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Image(
            painter = painterResource(if (enCaja) R.drawable.super_caja else R.drawable.super_pasillo),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(Modifier.fillMaxSize().padding(start = 12.dp, end = 12.dp, top = 28.dp, bottom = 12.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (enCaja) {
                    Button(onClick = { enCaja = false }) { Text("← Estantes") }
                    Button(
                        onClick = {
                            if (juego.pagar(carrito)) {
                                carrito.clear()
                                onCerrar()
                            }
                        },
                        enabled = total > 0
                    ) { Text("Comprar · 🪙 $total") }
                } else {
                    Button(onClick = onCerrar) { Text("← Salir") }
                    Button(onClick = { enCaja = true }) { Text("Caja") }
                }
            }

            if (!enCaja) {
                Spacer(Modifier.height(10.dp))
                // Estantes: cada fila es una balda con comidas
                Column(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Comida.entries.chunked(4).forEach { fila ->
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                fila.forEach { c ->
                                    Column(
                                        Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xEEFFFFFF))
                                            .clickable { carrito[c] = (carrito[c] ?: 0) + 1 }
                                            .padding(vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(c.emoji, fontSize = 28.sp)
                                        Text(c.nombre, style = MaterialTheme.typography.labelSmall)
                                        Text("🪙 ${c.precio}", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                repeat(4 - fila.size) { Spacer(Modifier.weight(1f)) }
                            }
                            // Balda
                            Spacer(Modifier.fillMaxWidth().height(6.dp).background(Color(0xFFB0BEC5)))
                        }
                    }
                }
                // Carrito abajo
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xDD1B1F23))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🛒", fontSize = 24.sp)
                    Text(
                        if (carrito.isEmpty()) "Carrito vacío"
                        else carrito.entries.joinToString("  ") { "${it.key.emoji}×${it.value}" },
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                        color = Color.White
                    )
                    Text("🪙 $total", color = Color.White)
                }
            } else {
                // Mostrador: resumen de la compra
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xDD1B1F23))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Tu compra", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    if (carrito.isEmpty()) Text("Todavía no has elegido nada.", color = Color.White)
                    carrito.forEach { (c, n) ->
                        Text("${c.emoji} ${c.nombre} ×$n  ·  🪙 ${c.precio * n}", color = Color.White)
                    }
                    Text("Total: 🪙 $total   (tienes 🪙 ${juego.monedas})", color = Color.White)
                    if (total > juego.monedas) {
                        Text("No tienes monedas suficientes.", color = Color(0xFFFFAB91))
                    }
                }
            }
        }
    }
}
