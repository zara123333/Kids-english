package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * Offline Text-To-Speech helper tuned for kids (slightly slower, cheerful pitch).
 * Requires zero permissions and degrades silently if no voice data is installed.
 */
class OfflineSpeaker(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isReady = false

    private val _speakingWordId = MutableStateFlow<String?>(null)
    val speakingWordId: StateFlow<String?> = _speakingWordId.asStateFlow()

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext, this)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isReady = true
            tts?.setSpeechRate(0.88f)
            tts?.setPitch(1.06f)
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = Unit
                override fun onDone(utteranceId: String?) {
                    _speakingWordId.value = null
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _speakingWordId.value = null
                }
                override fun onError(utteranceId: String?, errorCode: Int) {
                    _speakingWordId.value = null
                }
            })
        }
    }

    fun speak(wordId: String, text: String, localeTag: String = "en-US") {
        val engine = tts
        if (!isReady || engine == null) return
        runCatching {
            val requested = Locale.forLanguageTag(localeTag)
            val availability = engine.isLanguageAvailable(requested)
            val targetLocale = if (availability >= TextToSpeech.LANG_AVAILABLE) {
                requested
            } else {
                Locale.US
            }
            engine.language = targetLocale
            // Strictly prefer an installed offline voice so speech never uses or stalls on network.
            val offlineVoice = runCatching {
                engine.voices?.firstOrNull { voice ->
                    !voice.isNetworkConnectionRequired &&
                        voice.locale.language.equals(targetLocale.language, ignoreCase = true)
                } ?: engine.voices?.firstOrNull { voice ->
                    !voice.isNetworkConnectionRequired &&
                        voice.locale.language.equals(Locale.US.language, ignoreCase = true)
                }
            }.getOrNull()
            if (offlineVoice != null) {
                engine.voice = offlineVoice
            }
            _speakingWordId.value = wordId
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, wordId)
        }.onFailure {
            _speakingWordId.value = null
        }
    }

    fun release() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        isReady = false
        _speakingWordId.value = null
    }
}
