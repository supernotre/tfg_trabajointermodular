package com.example.prueba2

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

import com.google.android.gms.location.LocationServices

import com.example.prueba2.ui.screens.HomeScreen
import com.example.prueba2.ui.screens.MedicationListScreen
import com.example.prueba2.ui.screens.Pastilla
import com.example.prueba2.ui.screens.CitasScreen
import com.example.prueba2.ui.screens.Cita
import com.example.prueba2.ui.screens.SaludScreen
import com.example.prueba2.ui.screens.RegistroSalud
import com.example.prueba2.utils.TextToSpeechManager

class MainActivity : ComponentActivity() {

    private val requestPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val permisosNecesarios = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permisosNecesarios.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        requestPermissionsLauncher.launch(permisosNecesarios.toTypedArray())

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val contexto = LocalContext.current
                    val ttsManager = remember { TextToSpeechManager(contexto) }
                    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(contexto) }

                    val prefs = remember { contexto.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE) }

                    var mostrarPastillas by remember { mutableStateOf(false) }
                    var mostrarCitas by remember { mutableStateOf(false) }
                    var mostrarSalud by remember { mutableStateOf(false) }

                    var numeroHijo by remember { mutableStateOf(prefs.getString("hijo", "600111222") ?: "600111222") }
                    var numeroHija by remember { mutableStateOf(prefs.getString("hija", "600333444") ?: "600333444") }
                    var numeroEmergencias by remember { mutableStateOf(prefs.getString("emergencias", "112") ?: "112") }

                    val misPastillas = remember {
                        mutableStateListOf(
                            Pastilla(nombre = "Eutirox", dosis = "A las 08:00", dias = listOf("L", "M", "X", "J", "V", "S", "D")),
                            Pastilla(nombre = "Sintrom", dosis = "A las 14:00", dias = listOf("L", "X", "V"))
                        )
                    }

                    val misCitas = remember {
                        mutableStateListOf(
                            Cita(titulo = "Cardiólogo", fechaHora = "Hoy - 17:00h", lugar = "Hospital Clínico", notas = "Preguntar por los pinchazos en el pecho.")
                        )
                    }

                    val misRegistrosSalud = remember {
                        mutableStateListOf(
                            RegistroSalud(fecha = "16/05 09:30", tension = "12/7", azucar = "98 mg/dL")
                        )
                    }

                    fun abrirTelefono(numero: String) {
                        val intent = Intent(Intent.ACTION_DIAL).apply { data = Uri.parse("tel:$numero") }
                        contexto.startActivity(intent)
                    }

                    fun mandarMensajeSOS(numero: String) {
                        if (ContextCompat.checkSelfPermission(contexto, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                                val enlaceMaps = if (location != null) {
                                    "https://maps.google.com/?q=${location.latitude},${location.longitude}"
                                } else {
                                    "(Ubicación no encontrada)"
                                }
                                val mensaje = "🚨 ¡S.O.S! Necesito ayuda urgente. Estoy aquí: $enlaceMaps"
                                val uri = Uri.parse("smsto:$numero")
                                val intent = Intent(Intent.ACTION_SENDTO, uri).apply { putExtra("sms_body", mensaje) }
                                contexto.startActivity(intent)
                            }
                        } else {
                            val mensaje = "🚨 ¡S.O.S! Necesito ayuda urgente. (No tengo el GPS activado)"
                            val uri = Uri.parse("smsto:$numero")
                            val intent = Intent(Intent.ACTION_SENDTO, uri).apply { putExtra("sms_body", mensaje) }
                            contexto.startActivity(intent)
                        }
                    }

                    if (mostrarPastillas) {
                        MedicationListScreen(
                            ttsManager = ttsManager, listaPastillas = misPastillas,
                            onAgregarPastilla = { nueva -> misPastillas.add(nueva) }, onBorrarPastilla = { borrar -> misPastillas.remove(borrar) },
                            onMarcarTomada = { pastilla ->
                                val index = misPastillas.indexOfFirst { it.id == pastilla.id }
                                if (index != -1) misPastillas[index] = misPastillas[index].copy(tomada = !misPastillas[index].tomada)
                            },
                            onBack = { mostrarPastillas = false }
                        )
                    } else if (mostrarCitas) {
                        if (mostrarCitas) {
                            CitasScreen(
                                ttsManager = ttsManager, listaCitas = misCitas,
                                onAgregarCita = { nueva -> misCitas.add(nueva) }, onBorrarCita = { borrar -> misCitas.remove(borrar) },
                                onBack = { mostrarCitas = false }
                            )
                        }
                    } else if (mostrarSalud) {
                        SaludScreen(
                            ttsManager = ttsManager, listaRegistros = misRegistrosSalud,
                            onAgregarRegistro = { nuevo -> misRegistrosSalud.add(nuevo) }, onBack = { mostrarSalud = false }
                        )
                    } else {
                        HomeScreen(
                            numeroHijo = numeroHijo, numeroHija = numeroHija, numeroEmergencias = numeroEmergencias,
                            onGuardarNumeros = { hijo, hija, emergencias ->
                                // Actualizamos las variables de la interfaz
                                numeroHijo = hijo
                                numeroHija = hija
                                numeroEmergencias = emergencias

                                prefs.edit()
                                    .putString("hijo", hijo)
                                    .putString("hija", hija)
                                    .putString("emergencias", emergencias)
                                    .apply()

                                ttsManager.hablar("Teléfonos guardados permanentemente")
                            },
                            onNavigateToPastillas = { ttsManager.hablar("Pastillero"); mostrarPastillas = true },
                            onNavigateToCitas = { ttsManager.hablar("Tus citas"); mostrarCitas = true },
                            onNavigateToSalud = { ttsManager.hablar("Control de salud"); mostrarSalud = true },
                            onCallHijo = { ttsManager.hablar("Llamando a hijo"); abrirTelefono(numeroHijo) },
                            onCallHija = { ttsManager.hablar("Llamando a hija"); abrirTelefono(numeroHija) },
                            onCallEmergencias = { ttsManager.hablar("Llamando a emergencias"); abrirTelefono(numeroEmergencias) },
                            onSendSOS = {
                                ttsManager.hablar("Buscando tu ubicación y preparando mensaje de auxilio")
                                mandarMensajeSOS(numeroHijo)
                            }
                        )
                    }
                }
            }
        }
    }
}