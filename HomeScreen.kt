package com.example.prueba2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    numeroHijo: String,
    numeroHija: String,
    numeroEmergencias: String,
    onGuardarNumeros: (String, String, String) -> Unit,
    onNavigateToPastillas: () -> Unit,
    onNavigateToCitas: () -> Unit,
    onNavigateToSalud: () -> Unit,
    onCallHijo: () -> Unit,
    onCallHija: () -> Unit,
    onCallEmergencias: () -> Unit,
    onSendSOS: () -> Unit
) {
    var mostrarDialogoNumeros by remember { mutableStateOf(false) }

    val fechaReal = remember {
        val sdf = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es", "ES"))
        sdf.format(Date()).replaceFirstChar { it.uppercase() }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "¡Hola de nuevo!", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1E1E1E))
        Text(text = fechaReal, fontSize = 18.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 16.dp))

        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "🔔 Resumen de hoy:", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Toca tus botones de abajo para ver\ntus pastillas o llamar a tu familia.", fontSize = 18.sp, lineHeight = 26.sp, textAlign = TextAlign.Center)
            }
        }

        Button(onClick = { onNavigateToPastillas() }, modifier = Modifier.fillMaxWidth().height(85.dp).padding(bottom = 12.dp), shape = RoundedCornerShape(20.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0055A4))) {
            Text(text = "💊 MIS PASTILLAS", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }

        Button(onClick = { onNavigateToCitas() }, modifier = Modifier.fillMaxWidth().height(85.dp).padding(bottom = 12.dp), shape = RoundedCornerShape(20.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007A33))) {
            Text(text = "📅 MIS CITAS", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }

        Button(onClick = { onNavigateToSalud() }, modifier = Modifier.fillMaxWidth().height(85.dp).padding(bottom = 20.dp), shape = RoundedCornerShape(20.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD81B60))) {
            Text(text = "❤️ MI SALUD", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }

        Text(text = "¿NECESITAS AYUDA?", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.padding(bottom = 12.dp))

        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { onCallHijo() }, modifier = Modifier.weight(1f).height(70.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))) {
                Text(text = "📞 HIJO", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Button(onClick = { onCallHija() }, modifier = Modifier.weight(1f).height(70.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9C27B0))) {
                Text(text = "📞 HIJA", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }

        Button(
            onClick = { onSendSOS() },
            modifier = Modifier.fillMaxWidth().height(70.dp).padding(bottom = 12.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)) // Naranja de advertencia
        ) {
            Text(text = "💬 AVISAR POR MENSAJE", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
        }

        Button(onClick = { onCallEmergencias() }, modifier = Modifier.fillMaxWidth().height(80.dp).padding(bottom = 16.dp), shape = RoundedCornerShape(20.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))) {
            Text(text = "🚨 LLAMAR AL 112", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        }

        TextButton(onClick = { mostrarDialogoNumeros = true }) {
            Text("⚙️ Editar números de teléfono", color = Color.Gray, fontSize = 16.sp)
        }
    }

    if (mostrarDialogoNumeros) {
        var editHijo by remember { mutableStateOf(numeroHijo) }
        var editHija by remember { mutableStateOf(numeroHija) }
        var editEmergencias by remember { mutableStateOf(numeroEmergencias) }

        // Crea una pestaña flotante
        AlertDialog(
            onDismissRequest = { mostrarDialogoNumeros = false },
            title = { Text("Configurar Teléfonos", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(value = editHijo, onValueChange = { editHijo = it }, label = { Text("Teléfono Hijo") }, singleLine = true)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = editHija, onValueChange = { editHija = it }, label = { Text("Teléfono Hija") }, singleLine = true)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = editEmergencias, onValueChange = { editEmergencias = it }, label = { Text("Teléfono Emergencias") }, singleLine = true)
                }
            },
            // Confirma que has clickeado el boton y guarda los numeros nuevos
            confirmButton = {
                Button(onClick = {
                    onGuardarNumeros(editHijo, editHija, editEmergencias)
                    mostrarDialogoNumeros = false
                }) { Text("GUARDAR") }
            },
            dismissButton = { TextButton(onClick = { mostrarDialogoNumeros = false }) { Text("Cancelar") } }
        )
    }
}