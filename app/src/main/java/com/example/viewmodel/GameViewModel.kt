package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.BubbleSoundPlayer
import com.example.audio.BubbleVoicePlayer
import com.example.audio.GameAnnouncement
import com.example.data.PreferencesRepository
import com.example.model.AppLanguage
import com.example.model.AppScreen
import com.example.model.AppStringsProvider
import com.example.model.BubbleMotionHandle
import com.example.model.BubbleState
import com.example.model.Difficulty
import com.example.model.FeedbackTone
import com.example.model.FloatingBubble
import com.example.model.GameMode
import com.example.model.GameUiState
import com.example.model.MascotMood
import com.example.model.MathOperation
import com.example.model.PopParticle
import com.example.model.ScorePopup
import com.example.model.SpellingCategory
import com.example.physics.BubblePhysicsEngine
import com.example.physics.QuestionGenerator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.ceil

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = PreferencesRepository(application.applicationContext)
    private val questionGenerator = QuestionGenerator()
    private val physicsEngine = BubblePhysicsEngine()
    private val soundPlayer = BubbleSoundPlayer()
    private val voicePlayer = BubbleVoicePlayer(application.applicationContext)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    // High-frequency 60fps render state kept outside StateFlow so PlayScreen never recomposes per frame
    val bubbleHandles = mutableStateListOf<BubbleMotionHandle>()
    val particlesState = mutableStateOf<List<PopParticle>>(emptyList())
    val scorePopupsState = mutableStateOf<List<ScorePopup>>(emptyList())
    val timerProgressState = mutableFloatStateOf(1f)

    private var physicsBubbles: List<FloatingBubble> = emptyList()
    private var timeRemainingExact: Float = 30f
    private var playfieldWidthDp: Float = 0f
    private var playfieldHeightDp: Float = 0f
    private var feedbackClearJob: Job? = null
    private var mascotResetJob: Job? = null
    private var roundEndDelayJob: Job? = null
    private var pendingAdvanceAfterCorrect = false

    init {
        viewModelScope.launch {
            preferencesRepository.settingsFlow.collect { savedSettings ->
                soundPlayer.setSoundEnabled(savedSettings.soundEnabled)
                voicePlayer.setSoundEnabled(savedSettings.soundEnabled)
                _uiState.update { it.copy(settings = savedSettings) }
            }
        }
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.settings.language == AppLanguage.ENGLISH) {
            AppLanguage.HINDI
        } else {
            AppLanguage.ENGLISH
        }
        _uiState.update { it.copy(settings = it.settings.copy(language = next)) }
        viewModelScope.launch {
            preferencesRepository.setLanguage(next)
        }
    }

    fun selectDifficulty(difficulty: Difficulty) {
        _uiState.update { it.copy(settings = it.settings.copy(difficulty = difficulty)) }
        viewModelScope.launch {
            preferencesRepository.setDifficulty(difficulty)
        }
    }

    fun selectOperation(operation: MathOperation) {
        _uiState.update { it.copy(settings = it.settings.copy(operation = operation)) }
        viewModelScope.launch {
            preferencesRepository.setOperation(operation)
        }
    }

    fun selectTable(table: Int) {
        val normalized = if (table == 0 || table in 2..20) table else 2
        _uiState.update { it.copy(settings = it.settings.copy(selectedTable = normalized)) }
        viewModelScope.launch {
            preferencesRepository.setSelectedTable(normalized)
        }
    }

    fun selectSpellingCategory(category: SpellingCategory) {
        _uiState.update { it.copy(settings = it.settings.copy(selectedSpellingCategory = category)) }
        viewModelScope.launch {
            preferencesRepository.setSpellingCategory(category)
        }
    }

    fun speakCurrentSpellingWord() {
        val word = _uiState.value.currentQuestion?.spellingPrompt?.word ?: return
        if (_uiState.value.settings.soundEnabled) {
            voicePlayer.speakSpellingWord(word)
        }
    }

    fun toggleSound() {
        setSoundEnabled(!_uiState.value.settings.soundEnabled)
    }

    fun setSoundEnabled(enabled: Boolean) {
        soundPlayer.setSoundEnabled(enabled)
        voicePlayer.setSoundEnabled(enabled)
        if (enabled) {
            soundPlayer.playUnmuteConfirm()
        }
        _uiState.update { it.copy(settings = it.settings.copy(soundEnabled = enabled)) }
        viewModelScope.launch {
            preferencesRepository.setSoundEnabled(enabled)
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(settings = it.settings.copy(hapticsEnabled = enabled)) }
        viewModelScope.launch {
            preferencesRepository.setHapticsEnabled(enabled)
        }
    }

    fun openTablesLearn() {
        cancelPendingJobsAndEffects()
        _uiState.update {
            val table = if (it.settings.selectedTable in 2..20) it.settings.selectedTable else 2
            it.copy(
                screen = AppScreen.TABLES_LEARN,
                activeMode = GameMode.TABLES,
                settings = it.settings.copy(selectedTable = table)
            )
        }
    }

    fun playTableRowChime(rowIndex: Int) {
        if (_uiState.value.settings.soundEnabled) {
            soundPlayer.playTableTap(rowIndex)
        }
    }

    fun openSettings() {
        cancelPendingJobsAndEffects()
        _uiState.update { it.copy(screen = AppScreen.SETTINGS) }
    }

    fun closeSettings() {
        _uiState.update { it.copy(screen = AppScreen.HOME) }
    }

    fun startNewGame(mode: GameMode = _uiState.value.activeMode) {
        cancelPendingJobsAndEffects()
        pendingAdvanceAfterCorrect = false
        timeRemainingExact = 30f
        timerProgressState.floatValue = 1f

        val settings = _uiState.value.settings
        val firstQuestion = questionGenerator.generate(
            mode = mode,
            difficulty = settings.difficulty,
            operation = settings.operation,
            selectedTable = settings.selectedTable,
            spellingCategory = settings.selectedSpellingCategory
        )
        val spawned = if (playfieldWidthDp > 0f && playfieldHeightDp > 0f) {
            physicsEngine.spawnBubblesForQuestion(
                question = firstQuestion,
                difficulty = settings.difficulty,
                playfieldWidthDp = playfieldWidthDp,
                playfieldHeightDp = playfieldHeightDp
            )
        } else {
            emptyList()
        }
        replaceAllBubbles(spawned)

        _uiState.update { current ->
            GameUiState(
                screen = AppScreen.PLAYING,
                activeMode = mode,
                settings = settings,
                isPaused = false,
                currentQuestion = firstQuestion,
                lives = 3,
                maxLives = 3,
                score = 0,
                streak = 0,
                bestStreak = 0,
                timeRemainingWholeSeconds = 30,
                roundDurationSeconds = 30f,
                correctCount = 0,
                attemptCount = 0,
                starRating = 0,
                totalStarsEarned = current.totalStarsEarned,
                feedbackMessage = null,
                feedbackTone = FeedbackTone.NEUTRAL,
                roundWon = false
            )
        }

        if (settings.soundEnabled) {
            soundPlayer.playStartFanfare()
            voicePlayer.speakAnnouncement(
                event = GameAnnouncement.START,
                language = settings.language
            )
        }
    }

    fun updatePlayfieldSize(widthDp: Float, heightDp: Float) {
        if (widthDp <= 0f || heightDp <= 0f) return
        val wasUninitialized = playfieldWidthDp <= 0f || playfieldHeightDp <= 0f
        playfieldWidthDp = widthDp
        playfieldHeightDp = heightDp

        val state = _uiState.value
        if (state.screen == AppScreen.PLAYING &&
            state.currentQuestion != null &&
            physicsBubbles.isEmpty() &&
            !pendingAdvanceAfterCorrect &&
            wasUninitialized
        ) {
            val spawned = physicsEngine.spawnBubblesForQuestion(
                question = state.currentQuestion,
                difficulty = state.settings.difficulty,
                playfieldWidthDp = widthDp,
                playfieldHeightDp = heightDp
            )
            replaceAllBubbles(spawned)
        }
    }

    fun stepPhysicsFrame(dtSeconds: Float) {
        val state = _uiState.value
        if (state.screen != AppScreen.PLAYING || state.isPaused) return
        if (playfieldWidthDp <= 0f || playfieldHeightDp <= 0f) return

        val clampedDt = dtSeconds.coerceIn(0f, 0.05f)
        timeRemainingExact = (timeRemainingExact - clampedDt).coerceAtLeast(0f)
        timerProgressState.floatValue = (timeRemainingExact / state.roundDurationSeconds).coerceIn(0f, 1f)

        val wholeSec = ceil(timeRemainingExact).toInt().coerceIn(0, 30)
        if (wholeSec != state.timeRemainingWholeSeconds) {
            _uiState.update { it.copy(timeRemainingWholeSeconds = wholeSec) }
        }

        if (timeRemainingExact <= 0f) {
            val won = state.correctCount > 0 && state.lives > 0
            finishRound(won = won)
            return
        }

        val result = physicsEngine.step(
            bubbles = physicsBubbles,
            particles = particlesState.value,
            scorePopups = scorePopupsState.value,
            dtSeconds = clampedDt,
            playfieldWidthDp = playfieldWidthDp,
            playfieldHeightDp = playfieldHeightDp
        )

        syncHandlesInPlace(result.bubbles)
        if (particlesState.value.isNotEmpty() || result.particles.isNotEmpty()) {
            particlesState.value = result.particles
        }
        if (scorePopupsState.value.isNotEmpty() || result.scorePopups.isNotEmpty()) {
            scorePopupsState.value = result.scorePopups
        }

        if (result.correctPopFinished && pendingAdvanceAfterCorrect) {
            pendingAdvanceAfterCorrect = false
            advanceToNextQuestion()
        } else if (result.correctFloatedAway && !pendingAdvanceAfterCorrect) {
            handleCorrectBubbleFloatedAway()
        }
    }

    fun onBubbleTapped(bubbleId: Long) {
        val state = _uiState.value
        if (state.screen != AppScreen.PLAYING || state.isPaused || pendingAdvanceAfterCorrect) return

        val tapped = physicsBubbles.firstOrNull { it.id == bubbleId } ?: return
        if (tapped.state != BubbleState.FLOATING) return

        val strings = AppStringsProvider.forLanguage(state.settings.language)

        if (tapped.isCorrect) {
            pendingAdvanceAfterCorrect = true
            val newStreak = state.streak + 1
            val streakBonus = (newStreak - 1) * 5
            val earnedPoints = state.settings.difficulty.pointsBase + streakBonus

            if (state.settings.soundEnabled) {
                soundPlayer.playCorrectPop(newStreak)
                voicePlayer.speakFeedback(
                    isCorrect = true,
                    language = state.settings.language,
                    streak = newStreak
                )
            }

            val updatedBubbles = physicsBubbles.map { bubble ->
                if (bubble.id == bubbleId) {
                    bubble.copy(state = BubbleState.POPPING_CORRECT, effectProgress = 0f)
                } else {
                    bubble
                }
            }
            syncHandlesInPlace(updatedBubbles)

            val newBurst = physicsEngine.createCorrectPopBurst(
                xDp = tapped.xDp,
                yDp = tapped.yDp,
                tintIndex = tapped.tintIndex
            )
            particlesState.value = (particlesState.value + newBurst)
                .takeLast(BubblePhysicsEngine.MAX_ACTIVE_PARTICLES)

            val popupLabel = if (newStreak >= 2) {
                "+$earnedPoints • ${newStreak}×"
            } else {
                "+$earnedPoints"
            }
            scorePopupsState.value = (scorePopupsState.value + physicsEngine.createScorePopup(
                text = popupLabel,
                xDp = tapped.xDp,
                yDp = tapped.yDp,
                isPositive = true
            )).takeLast(BubblePhysicsEngine.MAX_ACTIVE_POPUPS)

            _uiState.update { current ->
                current.copy(
                    score = current.score + earnedPoints,
                    streak = newStreak,
                    bestStreak = maxOf(current.bestStreak, newStreak),
                    correctCount = current.correctCount + 1,
                    attemptCount = current.attemptCount + 1
                )
            }
            triggerMascotReaction(MascotMood.CHEERING)
            if (newStreak >= 2) {
                showTransientFeedback(
                    strings.streakBonusFormat.format(newStreak),
                    FeedbackTone.POSITIVE
                )
            }
        } else {
            val remainingLives = (state.lives - 1).coerceAtLeast(0)
            if (state.settings.soundEnabled) {
                soundPlayer.playWrongGentleTone()
                if (remainingLives > 0) {
                    voicePlayer.speakFeedback(isCorrect = false, language = state.settings.language)
                }
            }

            val updatedBubbles = physicsBubbles.map { bubble ->
                if (bubble.id == bubbleId) {
                    bubble.copy(state = BubbleState.FIZZLING_WRONG, effectProgress = 0f)
                } else {
                    bubble
                }
            }
            syncHandlesInPlace(updatedBubbles)

            scorePopupsState.value = (scorePopupsState.value + physicsEngine.createScorePopup(
                text = "−1 ♥",
                xDp = tapped.xDp,
                yDp = tapped.yDp,
                isPositive = false
            )).takeLast(BubblePhysicsEngine.MAX_ACTIVE_POPUPS)

            _uiState.update { current ->
                current.copy(
                    streak = 0,
                    lives = remainingLives,
                    attemptCount = current.attemptCount + 1
                )
            }
            triggerMascotReaction(MascotMood.SURPRISED)

            if (remainingLives <= 0) {
                roundEndDelayJob?.cancel()
                roundEndDelayJob = viewModelScope.launch {
                    delay(380L)
                    if (_uiState.value.screen == AppScreen.PLAYING) {
                        finishRound(won = false)
                    }
                }
            }
        }
    }

    private fun handleCorrectBubbleFloatedAway() {
        val state = _uiState.value
        val strings = AppStringsProvider.forLanguage(state.settings.language)
        if (state.settings.soundEnabled) {
            soundPlayer.playFloatedAway()
        }

        val remainingLives = (state.lives - 1).coerceAtLeast(0)
        _uiState.update { current ->
            current.copy(
                streak = 0,
                lives = remainingLives,
                attemptCount = current.attemptCount + 1
            )
        }

        if (remainingLives <= 0) {
            finishRound(won = false)
        } else {
            triggerMascotReaction(MascotMood.SURPRISED)
            showTransientFeedback(strings.floatedAwayMsg, FeedbackTone.WARNING)
            advanceToNextQuestion()
        }
    }

    private fun advanceToNextQuestion() {
        val state = _uiState.value
        val nextQuestion = questionGenerator.generate(
            mode = state.activeMode,
            difficulty = state.settings.difficulty,
            operation = state.settings.operation,
            selectedTable = state.settings.selectedTable,
            spellingCategory = state.settings.selectedSpellingCategory
        )
        val spawned = if (playfieldWidthDp > 0f && playfieldHeightDp > 0f) {
            physicsEngine.spawnBubblesForQuestion(
                question = nextQuestion,
                difficulty = state.settings.difficulty,
                playfieldWidthDp = playfieldWidthDp,
                playfieldHeightDp = playfieldHeightDp
            )
        } else {
            emptyList()
        }
        replaceAllBubbles(spawned)
        _uiState.update { it.copy(currentQuestion = nextQuestion) }
    }

    private fun finishRound(won: Boolean) {
        cancelPendingJobsAndEffects()
        pendingAdvanceAfterCorrect = false
        val state = _uiState.value
        val stars = when {
            !won && state.correctCount < 2 -> 0
            state.correctCount >= 8 && state.accuracyPercent >= 80 -> 3
            state.correctCount >= 4 -> 2
            state.correctCount >= 1 -> 1
            else -> 0
        }
        if (state.settings.soundEnabled) {
            if (won) {
                soundPlayer.playRoundWin()
                voicePlayer.speakAnnouncement(
                    event = GameAnnouncement.WIN,
                    language = state.settings.language
                )
            } else {
                soundPlayer.playRoundFail()
                voicePlayer.speakAnnouncement(
                    event = GameAnnouncement.FAIL,
                    language = state.settings.language
                )
            }
        }
        _uiState.update { current ->
            current.copy(
                screen = AppScreen.SUMMARY,
                isPaused = false,
                roundWon = won,
                starRating = stars,
                totalStarsEarned = current.totalStarsEarned + stars,
                feedbackMessage = null,
                mascotMood = if (won) MascotMood.CHEERING else MascotMood.IDLE
            )
        }
    }

    private fun triggerMascotReaction(mood: MascotMood) {
        mascotResetJob?.cancel()
        _uiState.update { it.copy(mascotMood = mood) }
        mascotResetJob = viewModelScope.launch {
            delay(1500L)
            _uiState.update { current ->
                if (current.screen == AppScreen.PLAYING) {
                    current.copy(mascotMood = MascotMood.IDLE)
                } else {
                    current
                }
            }
        }
    }

    private fun showTransientFeedback(message: String, tone: FeedbackTone) {
        feedbackClearJob?.cancel()
        _uiState.update { it.copy(feedbackMessage = message, feedbackTone = tone) }
        feedbackClearJob = viewModelScope.launch {
            delay(1000L)
            _uiState.update { it.copy(feedbackMessage = null, feedbackTone = FeedbackTone.NEUTRAL) }
        }
    }

    fun pauseGame() {
        if (_uiState.value.screen == AppScreen.PLAYING) {
            voicePlayer.cancelOngoingSpeech()
            _uiState.update { it.copy(isPaused = true) }
        }
    }

    fun resumeGame() {
        _uiState.update { it.copy(isPaused = false) }
    }

    fun quitToHome() {
        cancelPendingJobsAndEffects()
        pendingAdvanceAfterCorrect = false
        _uiState.update { current ->
            current.copy(
                screen = AppScreen.HOME,
                isPaused = false,
                feedbackMessage = null
            )
        }
    }

    private fun replaceAllBubbles(next: List<FloatingBubble>) {
        physicsBubbles = next
        bubbleHandles.clear()
        for (b in next) {
            bubbleHandles.add(BubbleMotionHandle(b))
        }
    }

    private fun syncHandlesInPlace(next: List<FloatingBubble>) {
        physicsBubbles = next
        // Fast path: if IDs match (98% of frames), just update coordinates in place without touching SnapshotStateList
        if (next.size == bubbleHandles.size) {
            var sameOrder = true
            for (i in next.indices) {
                if (next[i].id != bubbleHandles[i].id) {
                    sameOrder = false
                    break
                }
            }
            if (sameOrder) {
                for (i in next.indices) {
                    bubbleHandles[i].syncFrom(next[i])
                }
                return
            }
        }

        // Fallback: bubble popped/exited, prune removed handles cleanly
        val nextById = next.associateBy { it.id }
        var idx = bubbleHandles.size - 1
        while (idx >= 0) {
            val handle = bubbleHandles[idx]
            val updated = nextById[handle.id]
            if (updated == null) {
                bubbleHandles.removeAt(idx)
            } else {
                handle.syncFrom(updated)
            }
            idx--
        }
        val existingIds = bubbleHandles.map { it.id }.toSet()
        for (b in next) {
            if (b.id !in existingIds) {
                bubbleHandles.add(BubbleMotionHandle(b))
            }
        }
    }

    private fun cancelPendingJobsAndEffects() {
        feedbackClearJob?.cancel()
        feedbackClearJob = null
        mascotResetJob?.cancel()
        mascotResetJob = null
        roundEndDelayJob?.cancel()
        roundEndDelayJob = null
        voicePlayer.cancelOngoingSpeech()
        physicsBubbles = emptyList()
        bubbleHandles.clear()
        particlesState.value = emptyList()
        scorePopupsState.value = emptyList()
    }

    override fun onCleared() {
        super.onCleared()
        cancelPendingJobsAndEffects()
        soundPlayer.release()
        voicePlayer.release()
    }
}
