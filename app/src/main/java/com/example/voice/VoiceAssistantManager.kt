package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.catalog.AppLanguage
import com.example.data.catalog.ZooCatalog
import com.example.data.catalog.localizedTitle
import java.util.Locale

sealed interface VoiceIntent {
    data class Search(val query: String) : VoiceIntent
    data class BookCategory(val categoryId: String) : VoiceIntent
    data object ConfirmBooking : VoiceIntent
    data class SwitchZoneMusic(val zoneId: String) : VoiceIntent
    data class SetMusicPlaying(val playing: Boolean) : VoiceIntent
    data class NavigateTab(val tabIndex: Int) : VoiceIntent
}

object VoiceCommandParser {

    private val bookTriggers = listOf(
        "book", "buy", "reserve", "add", "purchase", "ticket", "pass",
        "reservar", "comprar", "réserver", "acheter", "बुक", "खरीद",
        "予約", "購入", "预订", "购买", "احجز", "شراء", "buchen", "kaufen", "prenota"
    )
    private val confirmTriggers = listOf(
        "confirm", "checkout", "complete booking", "finish booking", "issue ticket",
        "confirmar", "confirmer", "पक्की", "確定", "确认", "تأكيد", "bestätigen", "conferma"
    )
    private val searchTriggers = listOf(
        "find", "search", "show", "where", "locate", "look for",
        "buscar", "trouver", "खोज", "探して", "找", "ابحث", "suche", "cerca"
    )
    private val pauseMusicTriggers = listOf("mute", "stop music", "pause music", "quiet", "silence", "silencez")
    private val playMusicTriggers = listOf("play music", "resume music", "unmute", "start music", "theme music")

    fun parse(rawTranscript: String, lang: AppLanguage): VoiceIntent {
        val text = rawTranscript.trim().lowercase(Locale.ROOT)
        if (text.isBlank()) return VoiceIntent.Search("")

        if (pauseMusicTriggers.any { text.contains(it) }) {
            return VoiceIntent.SetMusicPlaying(false)
        }
        if (playMusicTriggers.any { text.contains(it) }) {
            return VoiceIntent.SetMusicPlaying(true)
        }
        if (confirmTriggers.any { text.contains(it) }) {
            return VoiceIntent.ConfirmBooking
        }

        // Direct navigation commands
        if (text.contains("open map") || text.contains("park map") || text.contains("mapa") || text.contains("carte") || text.contains("नक्शा") || text.contains("マップ") || text.contains("地图") || text.contains("الخريطة") || text.contains("mappa")) {
            return VoiceIntent.NavigateTab(1)
        }
        if (text.contains("my pass") || text.contains("show pass") || text.contains("tickets") || text.contains("boletos") || text.contains("pass") && !bookTriggers.any { text.contains(it) } || text.contains("तस्वीर") || text.contains("तज़ा") || text.contains("تذاكري")) {
            if (!bookTriggers.any { text.contains(it) } && text.contains("my")) {
                return VoiceIntent.NavigateTab(2)
            }
        }
        if (text.contains("settings") || text.contains("language") || text.contains("ajustes") || text.contains("réglages") || text.contains("सेटिंग्स") || text.contains("設定") || text.contains("设置") || text.contains("الإعدادات")) {
            return VoiceIntent.NavigateTab(3)
        }

        // Check booking command matched against any species category or animal keyword
        val isBooking = bookTriggers.any { text.contains(it) }
        if (isBooking) {
            val matchedCategory = ZooCatalog.categories.firstOrNull { cat ->
                text.contains(cat.defaultTitle.lowercase(Locale.ROOT)) ||
                    text.contains(cat.localizedTitle(lang).lowercase(Locale.ROOT)) ||
                    cat.keywords.any { text.contains(it.lowercase(Locale.ROOT)) }
            } ?: ZooCatalog.animals.firstOrNull { animal ->
                text.contains(animal.defaultName.lowercase(Locale.ROOT)) ||
                    animal.keywords.any { text.contains(it.lowercase(Locale.ROOT)) }
            }?.let { ZooCatalog.categoryById(it.categoryId) }

            if (matchedCategory != null) {
                return VoiceIntent.BookCategory(matchedCategory.id)
            }
        }

        // Music theme request
        if (text.contains("music") || text.contains("theme") || text.contains("soundtrack")) {
            val matchedZone = ZooCatalog.zones.firstOrNull { z ->
                text.contains(z.id.replace("_", " ")) ||
                    (z.id == "dino_valley" && (text.contains("dino") || text.contains("jurassic"))) ||
                    (z.id == "savanna_plains" && text.contains("savanna")) ||
                    (z.id == "rainforest" && (text.contains("jungle") || text.contains("rainforest"))) ||
                    (z.id == "deep_ocean" && text.contains("ocean")) ||
                    (z.id == "arctic_tundra" && text.contains("arctic")) ||
                    (z.id == "reptile_house" && text.contains("reptile"))
            }
            if (matchedZone != null) {
                return VoiceIntent.SwitchZoneMusic(matchedZone.id)
            }
        }

        // Otherwise strip leading search trigger words and search
        var query = rawTranscript.trim()
        searchTriggers.forEach { trigger ->
            if (query.lowercase(Locale.ROOT).startsWith("$trigger ")) {
                query = query.substring(trigger.length).trim()
            }
        }
        return VoiceIntent.Search(query)
    }
}

class VoiceAssistantManager(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var speechRecognizer: SpeechRecognizer? = null
    private var activeLanguage: AppLanguage = AppLanguage.ENGLISH

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ttsReady = true
                    tts?.language = activeLanguage.locale
                    tts?.setSpeechRate(0.95f)
                }
            }
        } catch (_: Exception) {
            ttsReady = false
        }
    }

    fun setLanguage(language: AppLanguage) {
        activeLanguage = language
        if (ttsReady) {
            try {
                tts?.language = language.locale
            } catch (_: Exception) {
            }
        }
    }

    fun speak(text: String, onDone: () -> Unit = {}) {
        val engine = tts
        if (!ttsReady || engine == null || text.isBlank()) {
            onDone()
            return
        }
        try {
            engine.language = activeLanguage.locale
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) { onDone() }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) { onDone() }
            })
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "wildpass_${System.currentTimeMillis()}")
        } catch (_: Exception) {
            onDone()
        }
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    fun isSpeechRecognitionAvailable(): Boolean = try {
        SpeechRecognizer.isRecognitionAvailable(appContext)
    } catch (_: Exception) {
        false
    }

    fun startListening(
        onPartial: (String) -> Unit,
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        stopListening()
        if (!isSpeechRecognitionAvailable()) {
            onError("Speech recognition service unavailable on this device. Tap a quick command below.")
            return
        }
        try {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
            speechRecognizer = recognizer
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onError(error: Int) {
                    val msg = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH -> "No speech detected. Try again or tap a quick command."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
                        SpeechRecognizer.ERROR_NETWORK -> "Speech service needs connectivity. Try a quick command below."
                        else -> "Could not hear command clearly. Please try again."
                    }
                    onError(msg)
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val best = matches?.firstOrNull().orEmpty()
                    if (best.isBlank()) {
                        onError("Could not recognize speech. Try a quick command below.")
                    } else {
                        onResult(best)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                    if (!partial.isNullOrBlank()) onPartial(partial)
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, activeLanguage.locale.toLanguageTag())
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            }
            recognizer.startListening(intent)
        } catch (_: Exception) {
            onError("Unable to start microphone listener right now. Try a quick command below.")
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        } finally {
            speechRecognizer = null
        }
    }

    fun release() {
        stopListening()
        stopSpeaking()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        } finally {
            tts = null
        }
    }
}
