package com.castellano.data

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

/**
 * Reads Spanish aloud with the phone's text-to-speech. It asks for Argentinian Spanish first,
 * then US Spanish, then any Spanish, because not every phone has an Argentinian voice.
 * A phone voice is a stand-in: it may not do the Argentinian "sh" in yo and calle.
 */
class Speech(context: Context, private val onDone: () -> Unit = {}) {
    private var ready = false
    private var queued: String? = null
    private val tts: TextToSpeech = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
            ready = true
            pickVoice()
            queued?.let { speak(it) }
            queued = null
        } else onDone()
    }

    private fun pickVoice() {
        val wanted = listOf(Locale.forLanguageTag("es-AR"), Locale.forLanguageTag("es-US"), Locale.forLanguageTag("es"))
        val ok = wanted.firstOrNull { tts.isLanguageAvailable(it) >= TextToSpeech.LANG_AVAILABLE }
        tts.language = ok ?: wanted.last()
        // A little slower than normal, easier to catch at this level.
        tts.setSpeechRate(0.9f)
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) {}
            override fun onDone(id: String?) = onDone()
            @Deprecated("Old signature, still called on some phones")
            override fun onError(id: String?) = onDone()
        })
    }

    fun speak(text: String) {
        if (!ready) { queued = text; return }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "say")
    }

    fun close() = tts.shutdown()
}
