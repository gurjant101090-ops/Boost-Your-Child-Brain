package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import com.example.model.AppLanguage
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

enum class GameAnnouncement {
    START,
    WIN,
    FAIL
}

data class VoiceFeedbackSpec(
    val phrase: String,
    val locale: Locale,
    val pitch: Float,
    val speechRate: Float,
    val enableStadiumEcho: Boolean = true,
    val echoDelayMs: Long = BubbleVoicePlayer.STADIUM_ECHO_DELAY_MS,
    val echoVolume: Float = BubbleVoicePlayer.STADIUM_ECHO_VOLUME
)

data class VoiceCandidate(
    val name: String,
    val language: String,
    val country: String,
    val isNetwork: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class BubbleVoicePlayer(context: Context) {

    private val appContext = context.applicationContext
    private val exceptionHandler = CoroutineExceptionHandler { _, _ -> }
    private val speechScope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO.limitedParallelism(1) + exceptionHandler
    )
    private val primaryReady = AtomicBoolean(false)
    private val echoReady = AtomicBoolean(false)
    private val isReleased = AtomicBoolean(false)
    private val soundEnabled = AtomicBoolean(true)
    private val speechGeneration = AtomicLong(0L)

    @Volatile
    private var primaryTts: TextToSpeech? = null

    @Volatile
    private var echoTts: TextToSpeech? = null

    @Volatile
    private var resolvedEnglishLocale: Locale = Locale.UK

    @Volatile
    private var resolvedHindiLocale: Locale = Locale("hi", "IN")

    @Volatile
    private var resolvedEnglishVoice: Voice? = null

    @Volatile
    private var resolvedHindiVoice: Voice? = null

    @Volatile
    private var hindiSupported: Boolean = false

    @Volatile
    private var pendingBeforeReady: PendingAnnouncement? = null

    private var pendingSpeakJob: Job? = null

    private data class PendingAnnouncement(
        val spec: VoiceFeedbackSpec,
        val language: AppLanguage,
        val createdAtMs: Long
    )

    private val primaryInitStarted = AtomicBoolean(false)

    private val primaryInitListener = TextToSpeech.OnInitListener { status ->
        if (isReleased.get() || status != TextToSpeech.SUCCESS) return@OnInitListener
        speechScope.launch {
            val engine = primaryTts ?: return@launch
            try {
                configureLocalesAndVoices(engine)
                primaryReady.set(true)
                initEchoEngineIfNeeded()
                val queued = pendingBeforeReady
                pendingBeforeReady = null
                if (queued != null &&
                    !isReleased.get() &&
                    soundEnabled.get() &&
                    (System.currentTimeMillis() - queued.createdAtMs) <= 2500L
                ) {
                    launchAnnouncementLocked(queued.spec, queued.language)
                }
            } catch (_: Throwable) {
                primaryReady.set(false)
            }
        }
    }

    private val echoInitListener = TextToSpeech.OnInitListener { status ->
        if (isReleased.get() || status != TextToSpeech.SUCCESS) return@OnInitListener
        speechScope.launch {
            runCatching {
                echoTts?.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
            }
            echoReady.set(true)
        }
    }

    private fun ensurePrimaryTtsInitialized() {
        if (isReleased.get() || !primaryInitStarted.compareAndSet(false, true)) return
        speechScope.launch(Dispatchers.Main) {
            if (isReleased.get()) return@launch
            try {
                val createdPrimary = TextToSpeech(appContext, primaryInitListener)
                if (isReleased.get()) {
                    runCatching { createdPrimary.shutdown() }
                } else {
                    primaryTts = createdPrimary
                }
            } catch (_: Throwable) {
                primaryTts = null
                primaryReady.set(false)
            }
        }
    }

    private fun initEchoEngineIfNeeded() {
        if (isReleased.get() || echoTts != null) return
        speechScope.launch(Dispatchers.Main) {
            if (isReleased.get() || echoTts != null) return@launch
            try {
                val createdEcho = TextToSpeech(appContext, echoInitListener)
                if (isReleased.get()) {
                    runCatching { createdEcho.shutdown() }
                } else {
                    echoTts = createdEcho
                }
            } catch (_: Throwable) {
                echoTts = null
                echoReady.set(false)
            }
        }
    }

    private fun configureLocalesAndVoices(engine: TextToSpeech) {
        runCatching {
            engine.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
        }
        val rawVoices = runCatching {
            engine.voices?.filterNotNull().orEmpty()
        }.getOrDefault(emptyList())
        val candidates = rawVoices.map { voice ->
            VoiceCandidate(
                name = voice.name.orEmpty(),
                language = voice.locale?.language.orEmpty(),
                country = voice.locale?.country.orEmpty(),
                isNetwork = voice.isNetworkConnectionRequired
            )
        }

        val preferredEnName = selectPreferredEnglishMaleVoiceName(candidates)
        resolvedEnglishVoice = preferredEnName?.let { targetName ->
            rawVoices.firstOrNull { it.name == targetName }
        }

        resolvedEnglishLocale = resolvedEnglishVoice?.locale ?: when {
            engine.isLanguageAvailable(Locale.UK) >= TextToSpeech.LANG_AVAILABLE -> Locale.UK
            engine.isLanguageAvailable(Locale.US) >= TextToSpeech.LANG_AVAILABLE -> Locale.US
            engine.isLanguageAvailable(Locale("en", "IN")) >= TextToSpeech.LANG_AVAILABLE -> Locale("en", "IN")
            else -> Locale.ENGLISH
        }

        val hiLocale = Locale("hi", "IN")
        hindiSupported = runCatching {
            engine.isLanguageAvailable(hiLocale) >= TextToSpeech.LANG_AVAILABLE
        }.getOrDefault(false)

        if (hindiSupported) {
            val preferredHiName = selectPreferredHindiMaleVoiceName(candidates)
            resolvedHindiVoice = preferredHiName?.let { targetName ->
                rawVoices.firstOrNull { it.name == targetName }
            }
            resolvedHindiLocale = resolvedHindiVoice?.locale ?: hiLocale
        } else {
            resolvedHindiVoice = resolvedEnglishVoice
            resolvedHindiLocale = resolvedEnglishLocale
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        soundEnabled.set(enabled)
        if (!enabled) {
            cancelOngoingSpeech()
        }
    }

    fun isSoundEnabled(): Boolean = soundEnabled.get()

    fun cancelOngoingSpeech() {
        speechGeneration.incrementAndGet()
        pendingBeforeReady = null
        pendingSpeakJob?.cancel()
        pendingSpeakJob = null
        if (isReleased.get()) return
        speechScope.launch {
            stopEnginesSafely()
        }
    }

    fun speakFeedback(
        isCorrect: Boolean,
        language: AppLanguage,
        streak: Int = 0
    ) {
        val spec = voiceSpecFor(
            isCorrect = isCorrect,
            language = language,
            streak = streak
        )
        enqueueAnnouncement(spec, language)
    }

    fun speakAnnouncement(
        event: GameAnnouncement,
        language: AppLanguage
    ) {
        val spec = announcementSpecFor(event = event, language = language)
        enqueueAnnouncement(spec, language)
    }

    /**
     * Pronounces the target English spelling word clearly (natural pitch & clear pace)
     * for the "Listen Word" speaker button in Spelling Bubble Pop.
     */
    fun speakSpellingWord(word: String) {
        val cleaned = word.trim()
        if (cleaned.isEmpty()) return
        val spokenText = cleaned.lowercase(Locale.US)
        val spec = VoiceFeedbackSpec(
            phrase = spokenText,
            locale = Locale.US,
            pitch = CLEAR_WORD_PITCH,
            speechRate = CLEAR_WORD_RATE,
            enableStadiumEcho = false
        )
        enqueueAnnouncement(spec, AppLanguage.ENGLISH)
    }

    private fun enqueueAnnouncement(spec: VoiceFeedbackSpec, language: AppLanguage) {
        if (isReleased.get() || !soundEnabled.get()) return
        ensurePrimaryTtsInitialized()

        val gen = speechGeneration.incrementAndGet()
        pendingSpeakJob?.cancel()

        if (!primaryReady.get()) {
            pendingBeforeReady = PendingAnnouncement(
                spec = spec,
                language = language,
                createdAtMs = System.currentTimeMillis()
            )
            return
        }

        pendingBeforeReady = null
        pendingSpeakJob = speechScope.launch {
            if (isReleased.get() || !soundEnabled.get() || speechGeneration.get() != gen) {
                return@launch
            }
            launchAnnouncementLocked(spec, language, expectedGen = gen)
        }
    }

    private suspend fun launchAnnouncementLocked(
        spec: VoiceFeedbackSpec,
        language: AppLanguage,
        expectedGen: Long = speechGeneration.get()
    ) {
        val engine = primaryTts ?: return
        val targetLocale = if (language == AppLanguage.ENGLISH) {
            resolvedEnglishLocale
        } else {
            resolvedHindiLocale
        }
        val targetVoice = if (language == AppLanguage.ENGLISH) {
            resolvedEnglishVoice
        } else {
            resolvedHindiVoice
        }

        stopEnginesSafely()
        if (isReleased.get() || !soundEnabled.get() || speechGeneration.get() != expectedGen) return

        try {
            engine.language = targetLocale
            if (targetVoice != null) {
                runCatching { engine.voice = targetVoice }
            }
            engine.setPitch(spec.pitch)
            engine.setSpeechRate(spec.speechRate)
            val mainParams = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
            }
            engine.speak(
                spec.phrase,
                TextToSpeech.QUEUE_FLUSH,
                mainParams,
                "candy_voice_main_${System.nanoTime()}"
            )
        } catch (_: Throwable) {
            // Gracefully ignore TTS failures on unsupported devices/emulators
            return
        }

        // Subtle stadium echo layer: 30% volume after 90ms on auxiliary TTS engine
        if (spec.enableStadiumEcho) {
            initEchoEngineIfNeeded()
        }
        if (spec.enableStadiumEcho && echoReady.get()) {
            val secondary = echoTts ?: return
            delay(spec.echoDelayMs)
            if (isReleased.get() || !soundEnabled.get() || speechGeneration.get() != expectedGen) {
                return
            }
            try {
                secondary.language = targetLocale
                if (targetVoice != null) {
                    runCatching { secondary.voice = targetVoice }
                }
                secondary.setPitch(spec.pitch)
                secondary.setSpeechRate(spec.speechRate)
                val echoParams = Bundle().apply {
                    putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, spec.echoVolume)
                }
                secondary.speak(
                    spec.phrase,
                    TextToSpeech.QUEUE_FLUSH,
                    echoParams,
                    "candy_voice_echo_${System.nanoTime()}"
                )
            } catch (_: Throwable) {
                // Ignore if auxiliary echo engine isn't supported
            }
        }
    }

    private fun stopEnginesSafely() {
        runCatching { primaryTts?.stop() }
        runCatching { echoTts?.stop() }
    }

    fun release() {
        isReleased.set(true)
        primaryReady.set(false)
        echoReady.set(false)
        speechGeneration.incrementAndGet()
        pendingBeforeReady = null
        pendingSpeakJob?.cancel()
        pendingSpeakJob = null
        val engine = primaryTts
        val secondary = echoTts
        primaryTts = null
        echoTts = null
        runCatching {
            engine?.stop()
            engine?.shutdown()
        }
        runCatching {
            secondary?.stop()
            secondary?.shutdown()
        }
        runCatching {
            speechScope.cancel()
        }
    }

    companion object {
        const val ANNOUNCER_PITCH = 0.65f
        const val ANNOUNCER_RATE = 0.78f
        const val CALM_WRONG_PITCH = 0.75f
        const val CALM_WRONG_RATE = 0.86f
        const val CLEAR_WORD_PITCH = 1.0f
        const val CLEAR_WORD_RATE = 0.88f
        const val STADIUM_ECHO_DELAY_MS = 90L
        const val STADIUM_ECHO_VOLUME = 0.30f

        private val englishKnownMaleTokens = listOf(
            "male", "rjs", "gbd", "iol", "iom", "tpd", "man", "guy",
            "daniel", "arthur", "oliver", "george", "brian", "david", "matthew", "-m-", "_m_"
        )
        private val hindiKnownMaleTokens = listOf(
            "male", "hie", "hid", "man", "-m-", "_m_"
        )
        private val knownFemaleTokens = listOf(
            "female", "woman", "sfg", "iob", "tpc", "gba", "gbb", "gbc",
            "samantha", "karen", "kate", "serena", "victoria", "amy", "emma", "joanna",
            "hia", "hib", "hic", "-f-", "_f_"
        )

        fun selectPreferredEnglishMaleVoiceName(candidates: List<VoiceCandidate>): String? {
            val enCandidates = candidates.filter { it.language.equals("en", ignoreCase = true) }
            if (enCandidates.isEmpty()) return null

            fun score(c: VoiceCandidate): Int {
                val lower = c.name.lowercase(Locale.ROOT)
                var s = 0
                if (c.country.equals("GB", ignoreCase = true)) s += 50
                else if (c.country.equals("US", ignoreCase = true)) s += 40
                else if (c.country.equals("IN", ignoreCase = true)) s += 10

                if (englishKnownMaleTokens.any { lower.contains(it) }) s += 100
                if (knownFemaleTokens.any { lower.contains(it) }) s -= 120
                if (!c.isNetwork) s += 15
                return s
            }

            return enCandidates.maxByOrNull { score(it) }?.name
        }

        fun selectPreferredHindiMaleVoiceName(candidates: List<VoiceCandidate>): String? {
            val hiCandidates = candidates.filter { it.language.equals("hi", ignoreCase = true) }
            if (hiCandidates.isEmpty()) return null

            fun score(c: VoiceCandidate): Int {
                val lower = c.name.lowercase(Locale.ROOT)
                var s = 0
                if (c.country.equals("IN", ignoreCase = true)) s += 40
                if (hindiKnownMaleTokens.any { lower.contains(it) }) s += 100
                if (knownFemaleTokens.any { lower.contains(it) }) s -= 120
                if (!c.isNetwork) s += 15
                return s
            }

            return hiCandidates.maxByOrNull { score(it) }?.name
        }

        fun voiceSpecFor(
            isCorrect: Boolean,
            language: AppLanguage,
            streak: Int = 0
        ): VoiceFeedbackSpec {
            val locale = if (language == AppLanguage.ENGLISH) Locale.UK else Locale("hi", "IN")
            return if (isCorrect) {
                val phrase = when (language) {
                    AppLanguage.ENGLISH -> when {
                        streak >= 7 -> "Diiiiivine!"
                        streak >= 5 -> "Deeeeelicious!"
                        streak >= 3 -> "Teeeesty!"
                        else -> "Sweeeet!"
                    }
                    AppLanguage.HINDI -> when {
                        streak >= 7 -> "अद्भुत, लाजवाब!"
                        streak >= 5 -> "कमाल कर दिया!"
                        streak >= 3 -> "शानदार!"
                        else -> "वाह, बहुत बढ़िया!"
                    }
                }
                VoiceFeedbackSpec(
                    phrase = phrase,
                    locale = locale,
                    pitch = ANNOUNCER_PITCH,
                    speechRate = ANNOUNCER_RATE,
                    enableStadiumEcho = true,
                    echoDelayMs = STADIUM_ECHO_DELAY_MS,
                    echoVolume = STADIUM_ECHO_VOLUME
                )
            } else {
                val phrase = when (language) {
                    AppLanguage.ENGLISH -> "Oops!"
                    AppLanguage.HINDI -> "ओह, फिर कोशिश करें!"
                }
                VoiceFeedbackSpec(
                    phrase = phrase,
                    locale = locale,
                    pitch = CALM_WRONG_PITCH,
                    speechRate = CALM_WRONG_RATE,
                    enableStadiumEcho = false,
                    echoDelayMs = STADIUM_ECHO_DELAY_MS,
                    echoVolume = STADIUM_ECHO_VOLUME
                )
            }
        }

        fun announcementSpecFor(
            event: GameAnnouncement,
            language: AppLanguage
        ): VoiceFeedbackSpec {
            val locale = if (language == AppLanguage.ENGLISH) Locale.UK else Locale("hi", "IN")
            val phrase = when (event) {
                GameAnnouncement.START -> when (language) {
                    AppLanguage.ENGLISH -> "Let's Go!"
                    AppLanguage.HINDI -> "चलो शुरू करें!"
                }
                GameAnnouncement.WIN -> when (language) {
                    AppLanguage.ENGLISH -> "Level Complete!"
                    AppLanguage.HINDI -> "लेवल पूरा हुआ!"
                }
                GameAnnouncement.FAIL -> when (language) {
                    AppLanguage.ENGLISH -> "Level Failed!"
                    AppLanguage.HINDI -> "समय समाप्त, फिर खेलें!"
                }
            }
            return VoiceFeedbackSpec(
                phrase = phrase,
                locale = locale,
                pitch = ANNOUNCER_PITCH,
                speechRate = ANNOUNCER_RATE,
                enableStadiumEcho = true,
                echoDelayMs = STADIUM_ECHO_DELAY_MS,
                echoVolume = STADIUM_ECHO_VOLUME
            )
        }
    }
}
