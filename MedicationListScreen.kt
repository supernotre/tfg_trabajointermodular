package com.example.prueba2.ui.screens

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prueba2.AlarmReceiver
import com.example.prueba2.utils.TextToSpeechManager
import java.util.Calendar
import java.util.UUID

data class Pastilla(
    val id: String = UUID.randomUUID().toString(),
    val nombre: String,
    val dosis: String,
    val dias: List<String>,
    val tomada: Boolean = false
)
@Composable
fun MedicationListScreen(
    ttsManager: TextToSpeechManager,
    listaPastillas: List<Pastilla>,
    onAgregarPastilla: (Pastilla) -> Unit,
    onBorrarPastilla: (Pastilla) -> Unit,
    onMarcarTomada: (Pastilla) -> Unit,
    onBack: () -> Unit
) {
    val contexto = LocalContext.current
    var mostrarDialogo by remember { mutableStateOf(false) }
    val diasSemana = listOf("L", "M", "X", "J", "V", "S", "D")
    val diasCompletos = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")

    val diaDeHoyCorta = remember {
        val calendar = Calendar.getInstance()
        when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "L"; Calendar.TUESDAY -> "M"; Calendar.WEDNESDAY -> "X"
            Calendar.THURSDAY -> "J"; Calendar.FRIDAY -> "V"; Calendar.SATURDAY -> "S"
            Calendar.SUNDAY -> "D"; else -> "L"
        }
    }

    var diaSeleccionado by remember { mutableStateOf(diaDeHoyCorta) }
    val pastillasDelDia = listaPastillas.filter { it.dias.contains(diaSeleccionado) }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA)).padding(20.dp)) {
        Button(onClick = { onBack() }, modifier = Modifier.fillMaxWidth().height(60.dp).padding(bottom = 12.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF607D8B))) {
            Text(text = "⬅ VOLVER AL INICIO", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Text(text = "Tu Calendario", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1E1E1E))

        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            diasSemana.forEachIndexed { index, dia ->
                val estaSeleccionado = dia == diaSeleccionado
                val esHoyReal = dia == diaDeHoyCorta
                Box(
                    modifier = Modifier.size(45.dp).background(
                        if (estaSeleccionado) Color(0xFF0055A4) else if (esHoyReal) Color(0xFFBBDEFB) else Color(0xFFE0E0E0),
                        shape = RoundedCornerShape(10.dp)
                    ).clickable {
                        diaSeleccionado = dia
                        ttsManager.hablar("Viendo ${diasCompletos[index]}")
                    },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = dia, fontSize = 20.sp, fontWeight = if (esHoyReal) FontWeight.ExtraBold else FontWeight.Bold, color = if (estaSeleccionado) Color.White else Color.Black)
                }
            }
        }

        Button(onClick = { mostrarDialogo = true }, modifier = Modifier.fillMaxWidth().height(60.dp).padding(bottom = 16.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007A33))) {
            Text(text = "➕ AÑADIR NUEVA PASTILLA", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        if (pastillasDelDia.isEmpty()) {
            Text(text = "No tienes pastillas programadas.", fontSize = 18.sp, color = Color.Gray, modifier = Modifier.padding(top = 20.dp))
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(pastillasDelDia, key = { it.id }) { pastilla ->
                    PastillaCard(
                        pastilla = pastilla,
                        alPulsar = { ttsManager.hablar("Toma ${pastilla.nombre}. ${pastilla.dosis}.") },
                        onBorrar = { ttsManager.hablar("Eliminado"); onBorrarPastilla(pastilla) },
                        onMarcarTomada = {
                            if (!pastilla.tomada) ttsManager.hablar("Muy bien, pastilla tomada")
                            onMarcarTomada(pastilla)
                        }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (mostrarDialogo) {
        var nuevoNombre by remember { mutableStateOf("") }
        var nuevaHora by remember { mutableStateOf("") }
        var diasMarcados by remember { mutableStateOf(setOf<String>()) }

        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text(text = "Programar Pastilla", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(value = nuevoNombre, onValueChange = { nuevoNombre = it }, label = { Text("Nombre (ej. Eutirox)") }, singleLine = true)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = nuevaHora, onValueChange = { nuevaHora = it }, label = { Text("Hora (ej: 14:30)") }, singleLine = true)
                    Text("Usa formato 24h con dos puntos (:)", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "¿Qué días?", fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        diasSemana.forEach { dia ->
                            val seleccionado = diasMarcados.contains(dia)
                            Box(
                                modifier = Modifier.size(35.dp).background(if (seleccionado) Color(0xFF007A33) else Color.LightGray, shape = RoundedCornerShape(17.dp)).clickable {
                                    diasMarcados = if (seleccionado) diasMarcados - dia else diasMarcados + dia
                                },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(dia, color = if (seleccionado) Color.White else Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (nuevoNombre.isNotBlank() && nuevaHora.contains(":") && diasMarcados.isNotEmpty()) {
                        val pastilla = Pastilla(nombre = nuevoNombre, dosis = "A las $nuevaHora", dias = diasMarcados.toList())
                        onAgregarPastilla(pastilla)
                        programarAlarma(contexto, nuevoNombre, nuevaHora)
                        ttsManager.hablar("Alarma guardada para las $nuevaHora")
                        mostrarDialogo = false
                    }
                }) { Text("GUARDAR") }
            },
            dismissButton = { TextButton(onClick = { mostrarDialogo = false }) { Text("Cancelar") } }
        )
    }
}

fun programarAlarma(context: Context, nombre: String, horaString: String) {
    try {
        val partes = horaString.split(":")
        val hora = partes[0].trim().toInt()
        val minuto = partes[1].trim().toInt()

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply { putExtra("NOMBRE_PASTILLA", nombre) }
        val pendingIntent = PendingIntent.getBroadcast(context, nombre.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hora)
            set(Calendar.MINUTE, minuto)
            set(Calendar.SECOND, 0)
        }

        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

@Composable
fun PastillaCard(pastilla: Pastilla, alPulsar: () -> Unit, onBorrar: () -> Unit, onMarcarTomada: () -> Unit) {
    // Si está tomada, el fondo es verde menta, si no, es amarillo suave
    val colorFondo = if (pastilla.tomada) Color(0xFFC8E6C9) else Color(0xFFFFF9C4)

    Card(modifier = Modifier.fillMaxWidth().clickable { alPulsar() }, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = colorFondo), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
        Column(modifier = Modifier.padding(20.dp).fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(56.dp).background(Color.White, shape = RoundedCornerShape(28.dp)), contentAlignment = Alignment.Center) { Text("💊", fontSize = 28.sp) }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = pastilla.nombre, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                        Text(text = pastilla.dosis, fontSize = 20.sp, color = Color.DarkGray)
                    }
                }
                IconButton(onClick = { onBorrar() }) { Text("❌", fontSize = 28.sp) }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Botón de confirmación
            Button(
                onClick = { onMarcarTomada() },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (pastilla.tomada) Color(0xFF388E3C) else Color(0xFF1976D2)
                )
            ) {
                Text(
                    text = if (pastilla.tomada) "✅ YA ME LA HE TOMADO" else "👉 MARCAR COMO TOMADA",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}