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
import java.util.UUID

data class Cita(
    val id: String = UUID.randomUUID().toString(),
    val titulo: String,
    val fechaHora: String,
    val lugar: String,
    val notas: String = ""
)

@Composable
fun CitasScreen(
    ttsManager: TextToSpeechManager,
    listaCitas: List<Cita>,
    onAgregarCita: (Cita) -> Unit,
    onBorrarCita: (Cita) -> Unit,
    onBack: () -> Unit
) {
    var mostrarDialogo by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA)).padding(20.dp)) {
        Button(onClick = { onBack() }, modifier = Modifier.fillMaxWidth().height(60.dp).padding(bottom = 12.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF607D8B))) {
            Text(text = "⬅ VOLVER AL INICIO", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Text(text = "Próximas Citas", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1E1E1E), modifier = Modifier.padding(bottom = 16.dp))

        Button(onClick = { mostrarDialogo = true }, modifier = Modifier.fillMaxWidth().height(60.dp).padding(bottom = 16.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007A33))) {
            Text(text = "➕ AÑADIR NUEVA CITA", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        if (listaCitas.isEmpty()) {
            Text(text = "No tienes citas programadas.", fontSize = 16.sp, color = Color.Gray)
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(listaCitas, key = { it.id }) { cita ->
                    TarjetaCita(
                        cita = cita,
                        ttsManager = ttsManager,
                        onBorrar = {
                            ttsManager.hablar("Cita médica eliminada")
                            onBorrarCita(cita)
                        }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (mostrarDialogo) {
        var nuevoTitulo by remember { mutableStateOf("") }
        var nuevaFecha by remember { mutableStateOf("") }
        var nuevoLugar by remember { mutableStateOf("") }
        var nuevasNotas by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text(text = "Nueva Cita Médica", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(value = nuevoTitulo, onValueChange = { nuevoTitulo = it }, label = { Text("Médico (ej. Cardiólogo)") }, singleLine = true)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = nuevaFecha, onValueChange = { nuevaFecha = it }, label = { Text("Día y hora") }, singleLine = true)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = nuevoLugar, onValueChange = { nuevoLugar = it }, label = { Text("Lugar") }, singleLine = true)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = nuevasNotas,
                        onValueChange = { nuevasNotas = it },
                        label = { Text("Cosas que decirle al médico...") },
                        modifier = Modifier.height(100.dp),
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (nuevoTitulo.isNotBlank() && nuevaFecha.isNotBlank()) {
                        onAgregarCita(Cita(titulo = nuevoTitulo, fechaHora = nuevaFecha, lugar = nuevoLugar, notas = nuevasNotas))
                        ttsManager.hablar("Cita guardada")
                        mostrarDialogo = false
                    }
                }) { Text("GUARDAR") }
            },
            dismissButton = { TextButton(onClick = { mostrarDialogo = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
fun TarjetaCita(cita: Cita, ttsManager: TextToSpeechManager, onBorrar: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { ttsManager.hablar("Cita con ${cita.titulo}, el ${cita.fechaHora}.") },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp).fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = cita.titulo, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "📅 ${cita.fechaHora}", fontSize = 22.sp, color = Color(0xFF0055A4), fontWeight = FontWeight.Bold)
                    Text(text = "🏥 ${cita.lugar}", fontSize = 20.sp, color = Color.DarkGray)
                }
                IconButton(onClick = { onBorrar() }) { Text("❌", fontSize = 28.sp) }
            }

            // Si hay notas, mostramos el boton de notas
            if (cita.notas.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = Color(0xFF90CAF9), thickness = 1.dp)
                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "📝 Notas: ", fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
                    Text(text = cita.notas, color = Color.DarkGray, modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { ttsManager.hablar("Tus notas para el médico son: ${cita.notas}") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "🔊 LEER MIS SÍNTOMAS", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}