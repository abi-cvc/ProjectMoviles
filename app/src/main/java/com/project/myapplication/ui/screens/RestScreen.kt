package com.project.myapplication.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.project.myapplication.viewmodel.GetState
import com.project.myapplication.viewmodel.PutState
import com.project.myapplication.viewmodel.RestViewModel

private data class PostExample(val id: String, val label: String, val title: String, val body: String)

private val EXAMPLES = listOf(
    PostExample(
        id = "1",
        label = "Receta",
        title = "Cómo preparar arroz con leche",
        body = "Hierve 2 tazas de arroz con 4 tazas de leche entera. Agrega azúcar al gusto, canela en rama y ralladura de limón. Cocina a fuego medio por 25 minutos removiendo constantemente hasta obtener una consistencia cremosa."
    ),
    PostExample(
        id = "2",
        label = "Noticia",
        title = "Android 16 trae mejoras en seguridad biométrica",
        body = "Google anunció que Android 16 incluirá autenticación biométrica de clase 3 por defecto en todos los dispositivos certificados. La nueva API unifica huella dactilar, reconocimiento facial y PIN en un solo flujo seguro respaldado por el Trusted Execution Environment."
    ),
    PostExample(
        id = "3",
        label = "Tarea",
        title = "Entregar proyecto final de Aplicaciones Móviles",
        body = "Subir el código fuente al repositorio de GitHub antes del viernes 13 de junio. Incluir README con instrucciones de instalación, capturas de pantalla de las dos pantallas principales y el enlace al APK de demostración."
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RestScreen(
    modifier: Modifier = Modifier,
    viewModel: RestViewModel = viewModel()
) {
    val getState by viewModel.getState.collectAsStateWithLifecycle()
    val putState by viewModel.putState.collectAsStateWithLifecycle()

    var idInput by remember { mutableStateOf("1") }
    var titleInput by remember { mutableStateOf("") }
    var bodyInput by remember { mutableStateOf("") }
    var selectedExample by remember { mutableStateOf<PostExample?>(null) }

    LaunchedEffect(getState) {
        if (getState is GetState.Success) {
            val post = (getState as GetState.Success).post
            titleInput = post.title
            bodyInput = post.body
            selectedExample = null
        }
    }

    val isGetLoading = getState is GetState.Loading
    val isPutLoading = putState is PutState.Loading
    val isLoading = isGetLoading || isPutLoading
    val hasPost = getState is GetState.Success || selectedExample != null

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Conectividad REST", style = MaterialTheme.typography.titleLarge)
        Text(
            "API: jsonplaceholder.typicode.com",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.outline
        )

        // ── GET ────────────────────────────────────────────────────────────────
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("GET  /posts/{id}", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Ingresa un número del 1 al 100",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )

                OutlinedTextField(
                    value = idInput,
                    onValueChange = { idInput = it.filter(Char::isDigit) },
                    label = { Text("ID del post") },
                    placeholder = { Text("Ej: 1, 5, 42...") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    enabled = !isLoading,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val id = idInput.toIntOrNull() ?: return@Button
                            selectedExample = null
                            viewModel.getPost(id)
                        },
                        enabled = !isLoading && idInput.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    ) { Text("Obtener") }

                    OutlinedButton(
                        onClick = {
                            val ex = EXAMPLES.random()
                            selectedExample = ex
                            idInput = ex.id
                            titleInput = ex.title
                            bodyInput = ex.body
                        },
                        enabled = !isLoading,
                        modifier = Modifier.weight(1f)
                    ) { Text("Ejemplo") }
                }

                when (val state = getState) {
                    is GetState.Loading -> Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) { CircularProgressIndicator() }

                    is GetState.Error -> Text(
                        "Error: ${state.message}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )

                    is GetState.Success -> Text(
                        "Post #${state.post.id} cargado correctamente",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodySmall
                    )

                    else -> {}
                }

                if (selectedExample != null) {
                    Text(
                        "Ejemplo precargado — puedes editarlo y enviar el PUT",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // ── Ejemplos rápidos ───────────────────────────────────────────────────
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Ejemplos rápidos", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EXAMPLES.forEach { ex ->
                        FilterChip(
                            selected = selectedExample == ex,
                            onClick = {
                                selectedExample = ex
                                idInput = ex.id
                                titleInput = ex.title
                                bodyInput = ex.body
                            },
                            label = { Text(ex.label) }
                        )
                    }
                }
            }
        }

        // ── Campos editables ───────────────────────────────────────────────────
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (hasPost) MaterialTheme.colorScheme.surfaceVariant
                else MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Contenido del post", style = MaterialTheme.typography.titleMedium)

                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text("Título") },
                    placeholder = { Text("Ej: Cómo preparar arroz con leche") },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = bodyInput,
                    onValueChange = { bodyInput = it },
                    label = { Text("Cuerpo") },
                    placeholder = { Text("Ej: Hierve 2 tazas de arroz con leche entera...") },
                    enabled = !isLoading,
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // ── PUT ────────────────────────────────────────────────────────────────
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("PUT  /posts/{id}", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Envía el contenido modificado de vuelta a la API",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )

                Button(
                    onClick = {
                        val id = idInput.toIntOrNull() ?: return@Button
                        viewModel.putPost(id, titleInput, bodyInput)
                    },
                    enabled = !isLoading && titleInput.isNotBlank() && idInput.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Actualizar") }

                when (val state = putState) {
                    is PutState.Loading -> Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) { CircularProgressIndicator() }

                    is PutState.Success -> {
                        Text(
                            "HTTP ${state.httpCode} OK  ·  Actualizado correctamente",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            "Título confirmado por la API: \"${state.post.title}\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }

                    is PutState.Error -> Text(
                        "Error: ${state.message}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )

                    else -> {}
                }
            }
        }
    }
}
