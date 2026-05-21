package com.example.prueba2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prueba2.utils.TextToSpeechManager
import java.text.SimpleDateFormat
import java.util.*

// MOLDE DE DATOS PARA LOS REGISTROS MÉDICOS
data class RegistroSalud(
    val id: String = UUID.randomUUID().toString(),
    val fecha: String,
    val tension: String,
    val azucar: String
)

@Composable
fun SaludScreen(
    ttsManager: TextToSpeechManager,
    listaRegistros: List<RegistroSalud>,
    onAgregarRegistro: (RegistroSalud) -> Unit,
    onBack: () -> Unit
) {
    var mostrarDialogo by remember { mutableStateOf(false) }

    // Obtenemos el último registro para mostrarlo arriba en grande
    val ultimoRegistro = listaRegistros.lastOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
            .padding(20.dp)
    ) {
        // Botón de volver
        Button(
            onClick = { onBack() },
            modifier = Modifier.fillMaxWidth().height(60.dp).padding(bottom = 12.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF607D8B))
        ) {
            Text(text = "⬅ VOLVER AL INICIO", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Text(text = "Mi Salud", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1E1E1E))
        Spacer(modifier = Modifier.height(12.dp))

        // Panerl de últimos valores
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFCE4EC)) // Rosa muy suave
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "📊 Última medición:", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC2185B))
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(text = "Tensión", fontSize = 16.sp, color = Color.Gray)
                        Text(text = ultimoRegistro?.tension ?: "---", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
                    }
                    Column {
                        Text(text = "Azúcar", fontSize = 16.sp, color = Color.Gray)
                        Text(text = ultimoRegistro?.azucar ?: "---", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
                    }
                }
                if (ultimoRegistro != null) {
                    Text(text = "Medido el ${ultimoRegistro.fecha}", fontSize = 14.sp, color = Color.DarkGray, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }

        // Botón para apuntar nuevos datos
        Button(
            onClick = { mostrarDialogo = true },
            modifier = Modifier.fillMaxWidth().height(60.dp).padding(bottom = 16.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD81B60))
        ) {
            Text(text = "➕ ANOTAR TENSIÓN Y AZÚCAR", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Text(text = "Historial Clínico", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray, modifier = Modifier.padding(bottom = 12.dp))

        // Lista de historial
        if (listaRegistros.isEmpty()) {
            Text(text = "Aún no tienes mediciones guardadas.", fontSize = 16.sp, color = Color.Gray)
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                // Mostramos las últimas mediciones arriba (orden invertido)
                items(listaRegistros.reversed(), key = { it.id }) { registro ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).clickable {
                            ttsManager.hablar("Registro del ${registro.fecha}. Tensión: ${registro.tension}. Azúcar: ${registro.azucar}.")
                        },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(text = registro.fecha, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0055A4))
                                Spacer(modifier = Modifier.height(4.dp))
                                Row {
                                    Text(text = "🩸 Tensión: ${registro.tension}   ", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                                    Text(text = "🍬 Azúcar: ${registro.azucar}", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                            Text(text = "🔊", fontSize = 22.sp)
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogo) {
        var tempTension by remember { mutableStateOf("") }
        var tempAzucar by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text(text = "Nueva Anotación de Salud", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(value = tempTension, onValueChange = { tempTension = it }, label = { Text("Tensión Arterial (ej. 12/8)") }, singleLine = true)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = tempAzucar, onValueChange = { tempAzucar = it }, label = { Text("Azúcar en sangre (ej. 105 mg/dL)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (tempTension.isNotBlank() || tempAzucar.isNotBlank()) {
                            val fechaActual = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date())
                            val tensionFinal = if (tempTension.isBlank()) "No tomada" else tempTension
                            val azucarFinal = if (tempAzucar.isBlank()) "No medido" else tempAzucar

                            onAgregarRegistro(RegistroSalud(fecha = fechaActual, tension = tensionFinal, azucar = azucarFinal))
                            ttsManager.hablar("Datos de salud anotados correctamente")
                            mostrarDialogo = false
                        }
                    }
                ) { Text("GUARDAR") }
            },
            dismissButton = { TextButton(onClick = { mostrarDialogo = false }) { Text("Cancelar") } }
        )
    }
}