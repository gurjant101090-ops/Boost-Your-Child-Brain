package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Single persistent streaming AudioTrack mixer (reused across all taps, zero per-tap AudioTrack allocation).
 */
class BubbleSoundPlayer {

    private class ActiveVoice(
        val samples: ShortArray,
        var cursor: Int = 0
    )

    private val soundEnabled = AtomicBoolean(true)
    private val released = AtomicBoolean(false)
    private val lock = Object()
    private val activeVoices = ArrayList<ActiveVoice>(8)

    @Volatile
    private var audioThreadStarted = false

    @Volatile
    private var persistentTrack: AudioTrack? = null

    // Pre-synthesized PCM buffers populated lazily on a background thread so app launch has 0ms DSP blocking
    @Volatile private var cachedCorrectPops: List<ShortArray>? = null
    @Volatile private var cachedWrongTone: ShortArray? = null
    @Volatile private var cachedStartFanfare: ShortArray? = null
    @Volatile private var cachedRoundWin: ShortArray? = null
    @Volatile private var cachedRoundFail: ShortArray? = null
    @Volatile private var cachedFloatedAway: ShortArray? = null
    @Volatile private var cachedUnmuteConfirm: ShortArray? = null
    @Volatile private var cachedTableTaps: List<ShortArray>? = null

    init {
        thread(isDaemon = true, name = "BubblePcmPrewarm") {
            runCatching { ensureBuffersBuilt() }
        }
    }

    private fun ensureBuffersBuilt() {
        if (cachedCorrectPops != null && cachedTableTaps != null) return
        synchronized(lock) {
            if (cachedCorrectPops == null) {
                cachedCorrectPops = listOf(1, 3, 5, 7).map { buildCorrectPopPcm(streak = it) }
            }
            if (cachedWrongTone == null) {
                cachedWrongTone = buildWrongTonePcm()
            }
            if (cachedStartFanfare == null) {
                cachedStartFanfare = buildStartFanfarePcm()
            }
            if (cachedRoundWin == null) {
                cachedRoundWin = buildRoundWinFireworksPcm()
            }
            if (cachedRoundFail == null) {
                cachedRoundFail = buildRoundFailPcm()
            }
            if (cachedFloatedAway == null) {
                cachedFloatedAway = buildArpeggioChimePcm(
                    frequenciesHz = listOf(392.00, 329.63),
                    noteDurationMs = 85,
                    stepOffsetMs = 60,
                    amplitude = 0.13,
                    withSparkleReverb = false
                )
            }
            if (cachedUnmuteConfirm == null) {
                cachedUnmuteConfirm = buildArpeggioChimePcm(
                    frequenciesHz = listOf(523.25, 659.25),
                    noteDurationMs = 70,
                    stepOffsetMs = 45,
                    amplitude = 0.16,
                    withSparkleReverb = true
                )
            }
            if (cachedTableTaps == null) {
                cachedTableTaps = (1..12).map { idx ->
                    val freq = 440.0 + (idx * 32.0)
                    buildArpeggioChimePcm(
                        frequenciesHz = listOf(freq),
                        noteDurationMs = 85,
                        stepOffsetMs = 0,
                        amplitude = 0.15,
                        withSparkleReverb = true
                    )
                }
            }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        soundEnabled.set(enabled)
        if (!enabled) {
            synchronized(lock) {
                activeVoices.clear()
                lock.notifyAll()
            }
        }
    }

    fun isSoundEnabled(): Boolean = soundEnabled.get()

    fun playUnmuteConfirm() {
        enqueueLazy {
            ensureBuffersBuilt()
            cachedUnmuteConfirm ?: ShortArray(0)
        }
    }

    fun playStartFanfare() {
        enqueueLazy {
            ensureBuffersBuilt()
            cachedStartFanfare ?: ShortArray(0)
        }
    }

    fun playCorrectPop(streak: Int) {
        val tierIdx = when {
            streak >= 7 -> 3
            streak >= 5 -> 2
            streak >= 3 -> 1
            else -> 0
        }
        enqueueLazy {
            ensureBuffersBuilt()
            cachedCorrectPops?.getOrNull(tierIdx) ?: ShortArray(0)
        }
    }

    fun playWrongGentleTone() {
        enqueueLazy {
            ensureBuffersBuilt()
            cachedWrongTone ?: ShortArray(0)
        }
    }

    fun playFloatedAway() {
        enqueueLazy {
            ensureBuffersBuilt()
            cachedFloatedAway ?: ShortArray(0)
        }
    }

    fun playTableTap(index: Int) {
        val idx = (index - 1).coerceIn(0, 11)
        enqueueLazy {
            ensureBuffersBuilt()
            cachedTableTaps?.getOrNull(idx) ?: ShortArray(0)
        }
    }

    fun playRoundWin() {
        enqueueLazy {
            ensureBuffersBuilt()
            cachedRoundWin ?: ShortArray(0)
        }
    }

    fun playRoundFail() {
        enqueueLazy {
            ensureBuffersBuilt()
            cachedRoundFail ?: ShortArray(0)
        }
    }

    private fun enqueueLazy(provider: () -> ShortArray) {
        if (released.get() || !soundEnabled.get()) return
        val readyNow = cachedCorrectPops != null && cachedTableTaps != null
        if (readyNow) {
            enqueuePcm(provider())
        } else {
            thread(isDaemon = true, name = "BubbleSoundDispatch") {
                runCatching {
                    val pcm = provider()
                    enqueuePcm(pcm)
                }
            }
        }
    }

    private fun enqueuePcm(samples: ShortArray) {
        if (released.get() || !soundEnabled.get() || samples.isEmpty()) return
        ensureAudioThreadStarted()
        synchronized(lock) {
            if (activeVoices.size >= 4) {
                activeVoices.removeAt(0)
            }
            activeVoices.add(ActiveVoice(samples))
            lock.notifyAll()
        }
    }

    private fun ensureAudioThreadStarted() {
        if (audioThreadStarted || released.get()) return
        synchronized(lock) {
            if (audioThreadStarted || released.get()) return
            audioThreadStarted = true
            thread(isDaemon = true, name = "BubbleAudioMixer") {
                runAudioMixerLoop()
            }
        }
    }

    private fun runAudioMixerLoop() {
        val chunkFrames = 512
        var track: AudioTrack? = null
        try {
            val minBufBytes = runCatching {
                AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
            }.getOrDefault(chunkFrames * 4).coerceAtLeast(chunkFrames * 4)

            val builtTrack = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .setBufferSizeInBytes(minBufBytes)
                    .build()
            }.getOrNull() ?: return

            track = builtTrack
            persistentTrack = builtTrack
            val mixBuffer = ShortArray(chunkFrames)

            while (!released.get()) {
                var hasAudio = false
                synchronized(lock) {
                    while (!released.get() && (activeVoices.isEmpty() || !soundEnabled.get())) {
                        activeVoices.clear()
                        lock.wait(250L)
                    }
                    if (!released.get() && activeVoices.isNotEmpty() && soundEnabled.get()) {
                        hasAudio = true
                        for (i in 0 until chunkFrames) {
                            var sum = 0
                            var vIdx = activeVoices.size - 1
                            while (vIdx >= 0) {
                                val voice = activeVoices[vIdx]
                                if (voice.cursor < voice.samples.size) {
                                    sum += voice.samples[voice.cursor++]
                                } else {
                                    activeVoices.removeAt(vIdx)
                                }
                                vIdx--
                            }
                            mixBuffer[i] = sum.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                        }
                    }
                }
                if (hasAudio && !released.get()) {
                    if (builtTrack.playState != AudioTrack.PLAYSTATE_PLAYING) {
                        builtTrack.play()
                    }
                    val written = builtTrack.write(mixBuffer, 0, chunkFrames)
                    if (written < 0) {
                        break
                    }
                }
            }
        } catch (_: Throwable) {
            // Safely ignore in headless test environments or unsupported audio hardware
        } finally {
            audioThreadStarted = false
            runCatching {
                track?.pause()
                track?.flush()
                track?.stop()
                track?.release()
            }
            persistentTrack = null
        }
    }

    fun release() {
        released.set(true)
        synchronized(lock) {
            activeVoices.clear()
            lock.notifyAll()
        }
        runCatching {
            persistentTrack?.pause()
            persistentTrack?.flush()
            persistentTrack?.stop()
            persistentTrack?.release()
        }
        persistentTrack = null
    }

    companion object {
        const val SAMPLE_RATE = 22050

        /**
         * Correct pop + rich bass synth boom + sparkling harp chime with stadium reverb tail.
         */
        internal fun buildCorrectPopPcm(streak: Int): ShortArray {
            val popSamples = (SAMPLE_RATE * 44) / 1000
            val gapSamples = (SAMPLE_RATE * 10) / 1000
            val semitoneShift = when {
                streak >= 7 -> 5
                streak >= 5 -> 4
                streak >= 3 -> 2
                else -> 0
            }
            val pitchMult = 2.0.pow(semitoneShift / 12.0)

            val harpNotes = listOf(
                523.25 * pitchMult, // C5
                659.25 * pitchMult, // E5
                783.99 * pitchMult, // G5
                987.77 * pitchMult, // B5
                1046.50 * pitchMult // C6
            )
            val noteDurationSamples = (SAMPLE_RATE * 230) / 1000
            val stepSamples = (SAMPLE_RATE * 32) / 1000
            val bassBoomSamples = (SAMPLE_RATE * 260) / 1000
            val reverbTailSamples = (SAMPLE_RATE * 170) / 1000

            val arpeggioStart = popSamples + gapSamples
            val harpEnd = arpeggioStart + (harpNotes.size - 1) * stepSamples + noteDurationSamples
            val totalSamples = maxOf(harpEnd, arpeggioStart + bassBoomSamples) + reverbTailSamples
            val mix = DoubleArray(totalSamples)

            // Crisp water-drop pop
            var popPhase = 0.0
            for (i in 0 until popSamples) {
                val t = i.toDouble() / popSamples
                val freq = 340.0 + 910.0 * (t * t)
                popPhase += 2.0 * PI * freq / SAMPLE_RATE
                val attack = (i / (SAMPLE_RATE * 0.0025)).coerceAtMost(1.0)
                val decay = exp(-4.5 * t)
                mix[i] += sin(popPhase) * 0.25 * attack * decay
            }

            // Rich bass synth boom (warm 104Hz -> 48Hz drop + gentle 2nd harmonic)
            addBassSynthBoom(
                buffer = mix,
                startSample = arpeggioStart,
                durationSamples = bassBoomSamples,
                amplitude = 0.22
            )

            // Sparkling harp chime glissando
            harpNotes.forEachIndexed { idx, freq ->
                val startIdx = arpeggioStart + idx * stepSamples
                var phase = 0.0
                for (i in 0 until noteDurationSamples) {
                    val t = i.toDouble() / noteDurationSamples
                    phase += 2.0 * PI * freq / SAMPLE_RATE
                    val attack = (i / (SAMPLE_RATE * 0.0035)).coerceAtMost(1.0)
                    val decay = exp(-4.6 * t)
                    val harp = sin(phase) * 0.66 +
                        sin(phase * 2.0) * 0.24 * exp(-2.2 * t) +
                        sin(phase * 3.0) * 0.10 * exp(-4.0 * t)
                    mix[startIdx + i] += harp * 0.14 * attack * decay
                }
            }

            applySoftReverb(mix)
            return mixToPcm16(mix)
        }

        /**
         * Game Start ("Let's Go!"): warm stadium bass boom + bright harp lift.
         */
        internal fun buildStartFanfarePcm(): ShortArray {
            val bassSamples = (SAMPLE_RATE * 280) / 1000
            val harpNotes = listOf(523.25, 659.25, 783.99, 1046.50)
            val noteSamples = (SAMPLE_RATE * 220) / 1000
            val stepSamples = (SAMPLE_RATE * 44) / 1000
            val tailSamples = (SAMPLE_RATE * 170) / 1000
            val totalSamples = maxOf(
                bassSamples,
                (harpNotes.size - 1) * stepSamples + noteSamples
            ) + tailSamples
            val mix = DoubleArray(totalSamples)

            addBassSynthBoom(
                buffer = mix,
                startSample = 0,
                durationSamples = bassSamples,
                amplitude = 0.23
            )

            harpNotes.forEachIndexed { idx, freq ->
                val startIdx = idx * stepSamples
                var phase = 0.0
                for (i in 0 until noteSamples) {
                    val t = i.toDouble() / noteSamples
                    phase += 2.0 * PI * freq / SAMPLE_RATE
                    val attack = (i / (SAMPLE_RATE * 0.004)).coerceAtMost(1.0)
                    val decay = exp(-4.1 * t)
                    val harp = sin(phase) * 0.70 +
                        sin(phase * 2.0) * 0.22 * exp(-2.0 * t) +
                        sin(phase * 3.0) * 0.08 * exp(-3.5 * t)
                    mix[startIdx + i] += harp * 0.14 * attack * decay
                }
            }

            applySoftReverb(mix)
            return mixToPcm16(mix)
        }

        /**
         * Level Complete / Win ("Level Complete!"): bass boom + grand harp fanfare + fireworks & confetti pops.
         */
        internal fun buildRoundWinFireworksPcm(): ShortArray {
            val totalSamples = (SAMPLE_RATE * 1150) / 1000
            val mix = DoubleArray(totalSamples)

            // Opening deep bass boom + second celebratory boom at 360ms
            addBassSynthBoom(
                buffer = mix,
                startSample = 0,
                durationSamples = (SAMPLE_RATE * 280) / 1000,
                amplitude = 0.22
            )
            addBassSynthBoom(
                buffer = mix,
                startSample = (SAMPLE_RATE * 360) / 1000,
                durationSamples = (SAMPLE_RATE * 260) / 1000,
                amplitude = 0.18
            )

            // Grand harp cascade
            val winNotes = listOf(523.25, 659.25, 783.99, 1046.50, 1318.51, 1567.98)
            val noteSamples = (SAMPLE_RATE * 240) / 1000
            val stepSamples = (SAMPLE_RATE * 58) / 1000
            winNotes.forEachIndexed { idx, freq ->
                val startIdx = idx * stepSamples
                var phase = 0.0
                for (i in 0 until noteSamples) {
                    if (startIdx + i >= totalSamples) break
                    val t = i.toDouble() / noteSamples
                    phase += 2.0 * PI * freq / SAMPLE_RATE
                    val attack = (i / (SAMPLE_RATE * 0.004)).coerceAtMost(1.0)
                    val decay = exp(-3.8 * t)
                    val harp = sin(phase) * 0.70 + sin(phase * 2.0) * 0.22 + sin(phase * 3.0) * 0.08
                    mix[startIdx + i] += harp * 0.13 * attack * decay
                }
            }

            // Fireworks & confetti sparkle bursts (gentle deterministic pops + high shimmer)
            val rng = Random(777)
            val burstStartTimesMs = listOf(180, 380, 560, 740)
            for (burstMs in burstStartTimesMs) {
                val startSample = (SAMPLE_RATE * burstMs) / 1000
                val burstLen = (SAMPLE_RATE * 150) / 1000
                var lastNoise = 0.0
                for (i in 0 until burstLen) {
                    val idx = startSample + i
                    if (idx >= totalSamples) break
                    val t = i.toDouble() / burstLen
                    // High-passed crackle noise + confetti pop chirp
                    val white = rng.nextDouble() * 2.0 - 1.0
                    val hpNoise = white - 0.72 * lastNoise
                    lastNoise = white
                    val popEnvelope = exp(-11.0 * t)
                    val crackleGate = if (i % 73 < 22) 1.0 else 0.35
                    val sparkleTone = sin(2.0 * PI * (1850.0 + (burstMs % 300)) * i / SAMPLE_RATE) * exp(-7.5 * t)
                    mix[idx] += (hpNoise * crackleGate * 0.09 + sparkleTone * 0.06) * popEnvelope
                }
            }

            applySoftReverb(mix)
            return mixToPcm16(mix)
        }

        /**
         * Game Over ("Level Failed!"): gentle descending chime + soft sub drop.
         */
        internal fun buildRoundFailPcm(): ShortArray {
            val notes = listOf(392.00, 329.63, 261.63) // G4 -> E4 -> C4
            val noteSamples = (SAMPLE_RATE * 190) / 1000
            val stepSamples = (SAMPLE_RATE * 115) / 1000
            val tailSamples = (SAMPLE_RATE * 160) / 1000
            val totalSamples = (notes.size - 1) * stepSamples + noteSamples + tailSamples
            val mix = DoubleArray(totalSamples)

            addBassSynthBoom(
                buffer = mix,
                startSample = 0,
                durationSamples = (SAMPLE_RATE * 260) / 1000,
                amplitude = 0.16
            )

            notes.forEachIndexed { idx, freq ->
                val startIdx = idx * stepSamples
                var phase = 0.0
                for (i in 0 until noteSamples) {
                    val t = i.toDouble() / noteSamples
                    phase += 2.0 * PI * freq / SAMPLE_RATE
                    val attack = (i / (SAMPLE_RATE * 0.006)).coerceAtMost(1.0)
                    val decay = exp(-3.4 * t)
                    val bell = sin(phase) * 0.80 + sin(phase * 2.0) * 0.14
                    mix[startIdx + i] += bell * 0.14 * attack * decay
                }
            }

            applySoftReverb(mix)
            return mixToPcm16(mix)
        }

        /**
         * Soft cartoon jelly-bounce sound for wrong bubble taps.
         */
        internal fun buildWrongTonePcm(): ShortArray {
            val totalSamples = (SAMPLE_RATE * 225) / 1000
            val mix = DoubleArray(totalSamples)
            var phase = 0.0
            for (i in 0 until totalSamples) {
                val t = i.toDouble() / totalSamples
                val freq = 148.0 + 52.0 * exp(-9.5 * t) + 22.0 * sin(2.0 * PI * 3.8 * t) * (1.0 - t)
                phase += 2.0 * PI * freq / SAMPLE_RATE
                val attack = (i / (SAMPLE_RATE * 0.008)).coerceAtMost(1.0)
                val decay = exp(-3.0 * t)
                val thud = sin(2.0 * PI * 84.0 * (i.toDouble() / SAMPLE_RATE)) * exp(-14.0 * t) * 0.12
                val jelly = (sin(phase) * 0.88 + sin(phase * 2.0) * 0.12) * 0.24 * attack * decay
                mix[i] = jelly + thud
            }
            return mixToPcm16(mix)
        }

        internal fun buildArpeggioChimePcm(
            frequenciesHz: List<Double>,
            noteDurationMs: Int,
            stepOffsetMs: Int,
            amplitude: Double,
            withSparkleReverb: Boolean
        ): ShortArray {
            if (frequenciesHz.isEmpty()) return ShortArray(0)
            val noteSamples = (SAMPLE_RATE * noteDurationMs) / 1000
            val stepSamples = (SAMPLE_RATE * stepOffsetMs) / 1000
            val tailSamples = if (withSparkleReverb) (SAMPLE_RATE * 140) / 1000 else 0
            val totalSamples = (frequenciesHz.size - 1) * stepSamples + noteSamples + tailSamples
            val mix = DoubleArray(totalSamples)

            frequenciesHz.forEachIndexed { idx, freq ->
                val startIdx = idx * stepSamples
                var phase = 0.0
                for (i in 0 until noteSamples) {
                    val t = i.toDouble() / noteSamples.coerceAtLeast(1)
                    phase += 2.0 * PI * freq / SAMPLE_RATE
                    val attack = (i / (SAMPLE_RATE * 0.004)).coerceAtMost(1.0)
                    val decay = exp(-3.8 * t)
                    val bell = sin(phase) * 0.76 + sin(phase * 2.0) * 0.18 + sin(phase * 3.0) * 0.06
                    mix[startIdx + i] += bell * amplitude * attack * decay
                }
            }

            if (withSparkleReverb) {
                applySoftReverb(mix)
            }
            return mixToPcm16(mix)
        }

        private fun addBassSynthBoom(
            buffer: DoubleArray,
            startSample: Int,
            durationSamples: Int,
            amplitude: Double
        ) {
            var phase = 0.0
            for (i in 0 until durationSamples) {
                val idx = startSample + i
                if (idx >= buffer.size) break
                val t = i.toDouble() / durationSamples.coerceAtLeast(1)
                val freq = 48.0 + 62.0 * exp(-7.5 * t)
                phase += 2.0 * PI * freq / SAMPLE_RATE
                val attack = (i / (SAMPLE_RATE * 0.008)).coerceAtMost(1.0)
                val decay = exp(-3.4 * t)
                val warmBass = sin(phase) * 0.82 + sin(phase * 2.0) * 0.18 * exp(-2.5 * t)
                buffer[idx] += warmBass * amplitude * attack * decay
            }
        }

        private fun applySoftReverb(buffer: DoubleArray) {
            val tap1 = (SAMPLE_RATE * 62) / 1000
            val tap2 = (SAMPLE_RATE * 124) / 1000
            for (i in buffer.indices) {
                val echo1 = if (i >= tap1) buffer[i - tap1] * 0.28 else 0.0
                val echo2 = if (i >= tap2) buffer[i - tap2] * 0.14 else 0.0
                buffer[i] = buffer[i] + echo1 + echo2
            }
        }

        private fun mixToPcm16(mix: DoubleArray): ShortArray {
            return ShortArray(mix.size) { i ->
                val limited = tanh(mix[i] * 1.02)
                (limited * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
            }
        }

        internal fun peakAmplitude(samples: ShortArray): Int {
            var max = 0
            for (s in samples) {
                val a = abs(s.toInt())
                if (a > max) max = a
            }
            return max
        }
    }
}
