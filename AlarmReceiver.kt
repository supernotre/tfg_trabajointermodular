package com.example.prueba2

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

class AlarmReceiver : BroadcastReceiver() {
    // Activación automática cuando el reloj alcanza la hora programada
    override fun onReceive(context: Context, intent: Intent) {
        val nombrePastilla = intent.getStringExtra("NOMBRE_PASTILLA") ?: "tu medicina"

        // Solicitar al sistema el servicio encargado de gestionar las notis
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "pastillas_canal"

        // Version sistema y creación de canal de notificaciones
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Recordatorios", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        // Alerta visual y orden de mostrar en pantalla la alarma
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("⏰ ¡Hora de tu pastilla!")
            .setContentText("Te toca tomar: $nombrePastilla")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(nombrePastilla.hashCode(), notification)
    }
}