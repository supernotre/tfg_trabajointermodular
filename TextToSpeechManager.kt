package com.example.prueba2.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class TextToSpeechManager(context: Context) : TextToSpeech.OnInitListener {
    // Motor de audio
    private var tts: TextToSpeech? = null
    // Boolean para saber si el motor está listo
    private var isReady = false

    // Bloque de ejecución inmediata
    init {
        tts = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("es", "ES"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTS", "Idioma no soportado")
            } else {
                isReady = true
            }
        }
    }

    //
    fun hablar(texto: String) {
        if (isReady) {
            tts?.speak(texto, TextToSpeech.QUEUE_FLUSH, null, "")
        }
    }

    fun apagar() {
        tts?.stop()
        tts?.shutdown()
    }
}