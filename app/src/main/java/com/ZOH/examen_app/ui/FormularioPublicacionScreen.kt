package com.ZOH.examen_app.ui

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ZOH.examen_app.data.Publicacion
import com.ZOH.examen_app.viewmodel.PublicacionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioPublicacionScreen(
    viewModel: PublicacionViewModel,
    publicacionId: Int,
    onVolver: () -> Unit
) {
    val context = LocalContext.current
    val esEdicion = publicacionId != -1

    var titulo by remember { mutableStateOf("") }
    var contenido by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }
    var errorMensaje by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(publicacionId) {
        if (esEdicion) {
            viewModel.obtenerPorId(publicacionId)?.let {
                titulo = it.titulo
                contenido = it.contenido
                categoria = it.categoria
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (esEdicion) "Editar publicación" else "Nueva publicación") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it; errorMensaje = null },
                label = { Text("Título de la publicación *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = categoria,
                onValueChange = { categoria = it; errorMensaje = null },
                label = { Text("Etiqueta / Tema (ej. Proyecto, UPP) *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = contenido,
                onValueChange = { contenido = it; errorMensaje = null },
                label = { Text("¿Qué estás pensando? *") },
                modifier = Modifier.fillMaxWidth().height(120.dp)
            )

            errorMensaje?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    when {
                        titulo.isBlank() || categoria.isBlank() || contenido.isBlank() -> {
                            errorMensaje = "Todos los campos obligatorios deben completarse."
                        }
                        titulo.trim().length < 3 -> {
                            errorMensaje = "El título debe tener al menos 3 caracteres."
                        }
                        else -> {
                            if (esEdicion) {
                                viewModel.actualizar(Publicacion(publicacionId, titulo.trim(), contenido.trim(), categoria.trim()))
                                Toast.makeText(context, "Publicación actualizada", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.insertar(titulo.trim(), contenido.trim(), categoria.trim())
                                Toast.makeText(context, "Publicación creada", Toast.LENGTH_SHORT).show()
                            }
                            onVolver()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (esEdicion) "Guardar cambios" else "Publicar")
            }
        }
    }
}
