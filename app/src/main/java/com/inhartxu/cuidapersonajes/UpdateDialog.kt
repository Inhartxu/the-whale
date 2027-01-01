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
    var release by remember { mutableStateOf<ReleaseInfo?>(null) }

    // Si no hay conexión o GitHub no responde, simplemente no mostramos nada.
    LaunchedEffect(Unit) {
        release = try {
            Updater.checkForUpdate()
        } catch (e: Exception) {
            null
        }
    }

    release?.let { info ->
        DialogoInstalar(info, onCerrar = { release = null })
    }
}

// Se abre desde Ajustes: busca de nuevo y dice si hay versión nueva o si ya está al día.
@Composable
fun BuscarActualizacion(onCerrar: () -> Unit) {
    var buscando by remember { mutableStateOf(true) }
    var release by remember { mutableStateOf<ReleaseInfo?>(null) }
    var mensaje by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            val r = Updater.checkForUpdate()
            if (r != null) {
                release = r
            } else {
                mensaje = "Ya tienes la última versión (${BuildConfig.VERSION_NAME})."
            }
        } catch (e: Exception) {
            mensaje = "No se pudo comprobar. Revisa la conexión a internet."
        }
        buscando = false
    }

    if (buscando) {
        AlertDialog(
            onDismissRequest = onCerrar,
            title = { Text("Buscando actualizaciones") },
            text = { LinearProgressIndicator(Modifier.fillMaxWidth()) },
            confirmButton = {},
            dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
        )
    }

    release?.let { info -> DialogoInstalar(info, onCerrar = onCerrar) }

    mensaje?.let { texto ->
        AlertDialog(
            onDismissRequest = onCerrar,
            title = { Text("Actualizaciones") },
            text = { Text(texto) },
            confirmButton = { TextButton(onClick = onCerrar) { Text("Aceptar") } }
        )
    }
}

// Menú de ajustes: personajes y comprobador de actualizaciones.
@Composable
fun AjustesDialogo(
    hayPersonaje: Boolean,
    horizontal: Boolean,
    onOrientacion: () -> Unit,
    onCerrar: () -> Unit,
    onBuscarActualizaciones: () -> Unit,
    onNuevo: () -> Unit,
    onQuitar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Ajustes") },
        text = {
            Column(Modifier.fillMaxWidth()) {
                TextButton(onClick = onNuevo, modifier = Modifier.fillMaxWidth()) {
                    Text("+ Nuevo personaje")
                }
                TextButton(
                    onClick = onQuitar,
                    enabled = hayPersonaje,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Quitar este personaje")
                }
                TextButton(onClick = onBuscarActualizaciones, modifier = Modifier.fillMaxWidth()) {
                    Text("Buscar actualizaciones")
                }
                TextButton(onClick = onOrientacion, modifier = Modifier.fillMaxWidth()) {
                    Text(if (horizontal) "Cambiar a vertical" else "Cambiar a horizontal")
                }
                Text(
                    "Versión instalada: ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        },
        confirmButton = { TextButton(onClick = onCerrar) { Text("Cerrar") } }
    )
}

@Composable
private fun DialogoInstalar(info: ReleaseInfo, onCerrar: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var ocupado by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    // Progreso de la descarga: de 0 a 1, o -1 si aún no se sabe.
    var progreso by remember { mutableStateOf(-1f) }

    AlertDialog(
        onDismissRequest = { if (!ocupado) onCerrar() },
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
                            onCerrar()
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
            TextButton(enabled = !ocupado, onClick = onCerrar) { Text("Más tarde") }
        }
    )
}
