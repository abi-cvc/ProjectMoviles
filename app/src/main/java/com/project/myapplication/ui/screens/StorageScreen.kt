package com.project.myapplication.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.project.myapplication.viewmodel.Compartment
import com.project.myapplication.viewmodel.StorageResult
import com.project.myapplication.viewmodel.StorageViewModel

private data class SecretExample(val label: String, val key: String, val value: String)

private val SECRET_EXAMPLES = listOf(
    SecretExample("Token JWT",  "token_jwt",  "eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyIjoiY2Fyb2wifQ.s3cr3t"),
    SecretExample("Email",      "email",      "carol.velasquez@gmail.com"),
    SecretExample("Contraseña", "password",   "M0vil3s#2026"),
    SecretExample("API Key",    "api_key",    "sk-android-proj-xK9mN2pL8qR"),
    SecretExample("PIN",        "pin_usuario","4782")
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StorageScreen(
    modifier: Modifier = Modifier,
    viewModel: StorageViewModel = viewModel()
) {
    val saveResult by viewModel.saveResult.collectAsStateWithLifecycle()
    val retrieveResult by viewModel.retrieveResult.collectAsStateWithLifecycle()

    var saveKey by rememberSaveable { mutableStateOf("") }
    var saveValue by rememberSaveable { mutableStateOf("") }
    var saveCompartment by remember { mutableStateOf(Compartment.SHARED_PREF) }

    var retrieveKey by rememberSaveable { mutableStateOf("") }
    var retrieveCompartment by remember { mutableStateOf(Compartment.SHARED_PREF) }

    val isSaving = saveResult is StorageResult.Loading
    val isRetrieving = retrieveResult is StorageResult.Loading

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Almacenamiento Seguro", style = MaterialTheme.typography.titleLarge)
        Text(
            "Guarda y recupera secretos en tres compartimentos con distinto nivel de seguridad",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.outline
        )

        // ── Ejemplos rápidos ───────────────────────────────────────────────────
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Ejemplos de secretos reales", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Toca uno para rellenar los campos de Guardar automáticamente",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SECRET_EXAMPLES.forEach { ex ->
                        OutlinedButton(
                            onClick = {
                                saveKey = ex.key
                                saveValue = ex.value
                            }
                        ) { Text(ex.label, style = MaterialTheme.typography.labelSmall) }
                    }
                }
            }
        }

        // ── GUARDAR ────────────────────────────────────────────────────────────
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Guardar secreto", style = MaterialTheme.typography.titleMedium)

                OutlinedTextField(
                    value = saveKey,
                    onValueChange = { saveKey = it },
                    label = { Text("Llave") },
                    placeholder = { Text("Ej: token_jwt, email, api_key") },
                    enabled = !isSaving,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = saveValue,
                    onValueChange = { saveValue = it },
                    label = { Text("Valor") },
                    placeholder = { Text("Ej: carol@gmail.com, M0vil3s#2026") },
                    enabled = !isSaving,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("¿Dónde guardar?", style = MaterialTheme.typography.labelMedium)

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    Compartment.entries.forEachIndexed { index, comp ->
                        SegmentedButton(
                            selected = saveCompartment == comp,
                            onClick = { saveCompartment = comp },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = Compartment.entries.size
                            ),
                            label = { Text(comp.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                CompartmentDetail(saveCompartment)

                Button(
                    onClick = { viewModel.save(saveKey, saveValue, saveCompartment) },
                    enabled = !isSaving && saveKey.isNotBlank() && saveValue.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Guardar") }

                when (val result = saveResult) {
                    is StorageResult.Loading -> Box(
                        Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) { CircularProgressIndicator() }

                    is StorageResult.SaveOk -> Text(
                        "Guardado correctamente en ${result.compartment.label}",
                        color = MaterialTheme.colorScheme.primary
                    )

                    is StorageResult.Error -> Text(
                        "Error: ${result.message}",
                        color = MaterialTheme.colorScheme.error
                    )

                    else -> {}
                }
            }
        }

        HorizontalDivider()

        // ── RECUPERAR ──────────────────────────────────────────────────────────
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Recuperar secreto", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Usa la misma llave y compartimento con los que guardaste",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )

                OutlinedTextField(
                    value = retrieveKey,
                    onValueChange = { retrieveKey = it },
                    label = { Text("Llave") },
                    placeholder = { Text("Ej: token_jwt, email, api_key") },
                    enabled = !isRetrieving,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Atajo: copiar la llave desde el campo de guardar
                if (saveKey.isNotBlank() && retrieveKey != saveKey) {
                    OutlinedButton(
                        onClick = { retrieveKey = saveKey },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Usar llave anterior: \"$saveKey\"") }
                }

                Text("¿Dónde buscar?", style = MaterialTheme.typography.labelMedium)

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    Compartment.entries.forEachIndexed { index, comp ->
                        SegmentedButton(
                            selected = retrieveCompartment == comp,
                            onClick = { retrieveCompartment = comp },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = Compartment.entries.size
                            ),
                            label = { Text(comp.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                CompartmentDetail(retrieveCompartment)

                Button(
                    onClick = { viewModel.retrieve(retrieveKey, retrieveCompartment) },
                    enabled = !isRetrieving && retrieveKey.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Recuperar") }

                when (val result = retrieveResult) {
                    is StorageResult.Loading -> Box(
                        Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) { CircularProgressIndicator() }

                    is StorageResult.Found -> {
                        Text(
                            "Encontrado en ${result.compartment.label}:",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            "\"${result.value}\"",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    is StorageResult.NotFound -> Text(
                        "La llave \"${result.key}\" no existe en este compartimento.\n" +
                                "Prueba guardando primero o cambia de compartimento.",
                        color = MaterialTheme.colorScheme.error
                    )

                    is StorageResult.Error -> Text(
                        "Error: ${result.message}",
                        color = MaterialTheme.colorScheme.error
                    )

                    else -> {}
                }
            }
        }

        // ── Comparativa ────────────────────────────────────────────────────────
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("¿Cuándo usar cada uno?", style = MaterialTheme.typography.titleSmall)
                Text(
                    "SharedPref  →  Preferencias simples: tema oscuro, idioma, último ID visto",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
                Text(
                    "DataStore   →  Configuración reactiva: ajustes que la UI observa en tiempo real",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
                Text(
                    "Cifrado     →  Datos sensibles: token JWT, contraseña, número de tarjeta",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun CompartmentDetail(compartment: Compartment) {
    val (icon, text) = when (compartment) {
        Compartment.SHARED_PREF -> "⚠️" to "Sin cifrado. El archivo XML puede leerse con acceso root."
        Compartment.DATASTORE  -> "📦" to "Formato binario + Flow reactivo. Sin cifrado, pero más moderno."
        Compartment.ENCRYPTED  -> "🔒" to "Cifrado AES-256. La clave vive en el chip de seguridad del dispositivo."
    }
    Text(
        "$icon  $text",
        style = MaterialTheme.typography.bodySmall,
        color = if (compartment == Compartment.ENCRYPTED)
            MaterialTheme.colorScheme.primary
        else
            MaterialTheme.colorScheme.outline
    )
}
