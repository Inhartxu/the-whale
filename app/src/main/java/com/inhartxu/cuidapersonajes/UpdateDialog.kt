package com.inhartxu.cuidapersonajes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

// Comprueba al abrir la app si hay una versión nueva y, si la hay, la muestra con sus cambios.
@Composable
fun UpdateCheck() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var release by remember { mutableStateOf<ReleaseInfo?>(null) }
    var ocupado by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    // Progreso de la descarga: de 0 a 1, o -1 si aún no se sabe.
    var progreso by remember { mutableStateOf(-1f) }

    // Si no hay conexión o GitHub no responde, simplemente no mostramos nada.
    LaunchedEffect(Unit) {
        release = try {
            Updater.checkForUpdate()
        } catch (e: Exception) {
            null
        }
    }

    release?.let { info ->
        AlertDialog(
            onDismissRequest = { if (!ocupado) release = null },
            title = { Text("Nueva versión ${info.version}") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text("Qué cambia:", style = MaterialTheme.typography.titleSmall)
                    Text(info.notes, modifier = Modifier.padding(top = 4.dp))
                    error?.let { Text("Error: $it") }
                    if (ocupado) {
                        val marco = Modifier.fillMaxWidth().padding(top = 12.dp)
                        if (progreso >= 0f) {
                            LinearProgressIndicator(progress = { progreso }, modifier = marco)
                        } else {
                            LinearProgressIndicator(modifier = marco)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !ocupado,
                    onClick = {
                        ocupado = true
                        error = null
                        progreso = -1f
                        scope.launch {
                            try {
                                Updater.downloadAndInstall(context, info) { p ->
                                    scope.launch { progreso = p }
                                }
                                release = null
                            } catch (e: Exception) {
                                error = e.message ?: "Fallo desconocido"
                            } finally {
                                ocupado = false
                            }
                        }
                    }
                ) { Text("Instalar") }
            },
            dismissButton = {
                TextButton(enabled = !ocupado, onClick = { release = null }) { Text("Más tarde") }
            }
        )
    }
}
