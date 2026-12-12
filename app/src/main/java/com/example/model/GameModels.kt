package com.example.model

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class GameMode {
    COUNTING,
    TABLES,
    ARCADE,
    SPELLING
}

enum class SpellingCategory {
    ALL_MIX,
    FRUITS,
    ANIMALS,
    VEGETABLES,
    BIRDS,
    DAYS,
    MONTHS
}

enum class Difficulty(
    val bubbleCount: Int,
    val riseSpeedMinDpPerSec: Float,
    val riseSpeedMaxDpPerSec: Float,
    val swayAmplitudeMinDp: Float,
    val swayAmplitudeMaxDp: Float,
    val swayFreqMinHz: Float,
    val swayFreqMaxHz: Float,
    val pointsBase: Int
) {
    EASY(
        bubbleCount = 4,
        riseSpeedMinDpPerSec = 22f,
        riseSpeedMaxDpPerSec = 30f,
        swayAmplitudeMinDp = 12f,
        swayAmplitudeMaxDp = 20f,
        swayFreqMinHz = 0.28f,
        swayFreqMaxHz = 0.42f,
        pointsBase = 10
    ),
    MEDIUM(
        bubbleCount = 4,
        riseSpeedMinDpPerSec = 38f,
        riseSpeedMaxDpPerSec = 50f,
        swayAmplitudeMinDp = 16f,
        swayAmplitudeMaxDp = 26f,
        swayFreqMinHz = 0.36f,
        swayFreqMaxHz = 0.54f,
        pointsBase = 20
    ),
    HARD(
        bubbleCount = 4,
        riseSpeedMinDpPerSec = 68f,
        riseSpeedMaxDpPerSec = 84f,
        swayAmplitudeMinDp = 20f,
        swayAmplitudeMaxDp = 32f,
        swayFreqMinHz = 0.48f,
        swayFreqMaxHz = 0.70f,
        pointsBase = 35
    )
}

enum class MathOperation(val symbol: String) {
    MIXED("±×÷"),
    ADD("+"),
    SUBTRACT("−"),
    MULTIPLY("×"),
    DIVIDE("÷")
}

enum class CountingObjectType {
    APPLE,
    STAR,
    FISH,
    ORANGE,
    BUTTERFLY
}

data class CountingPrompt(
    val objectType: CountingObjectType,
    val count: Int
)

data class SpellingPrompt(
    val word: String,
    val emoji: String,
    val hindiMeaning: String,
    val category: SpellingCategory
)

data class MathQuestion(
    val expression: String,
    val correctAnswer: Int,
    val choices: List<Int>,
    val countingPrompt: CountingPrompt? = null,
    val spellingPrompt: SpellingPrompt? = null,
    val correctLabel: String = correctAnswer.toString(),
    val choiceLabels: List<String> = choices.map { it.toString() }
)

enum class BubbleState {
    FLOATING,
    POPPING_CORRECT,
    FIZZLING_WRONG
}

data class FloatingBubble(
    val id: Long,
    val value: Int,
    val label: String = value.toString(),
    val isCorrect: Boolean,
    val xDp: Float,
    val yDp: Float,
    val baseDriftVxDpPerSec: Float,
    val riseSpeedDpPerSec: Float,
    val radiusDp: Float,
    val swayPhaseRad: Float,
    val swayFreqHz: Float,
    val swayAmplitudeDp: Float,
    val wobblePhaseRad: Float,
    val wobbleFreqHz: Float,
    val tintIndex: Int,
    val state: BubbleState = BubbleState.FLOATING,
    val effectProgress: Float = 0f
)

/**
 * SnapshotState-backed handle so 60fps physics updates only invalidate the graphicsLayer/draw phase,
 * avoiding Compose recompositions across PlayScreen on every frame.
 */
@Stable
class BubbleMotionHandle(initial: FloatingBubble) {
    val id: Long = initial.id
    val value: Int = initial.value
    val label: String = initial.label
    val isCorrect: Boolean = initial.isCorrect
    val radiusDp: Float = initial.radiusDp
    val tintIndex: Int = initial.tintIndex

    var xDp by mutableFloatStateOf(initial.xDp)
    var yDp by mutableFloatStateOf(initial.yDp)
    var wobblePhaseRad by mutableFloatStateOf(initial.wobblePhaseRad)
    var effectProgress by mutableFloatStateOf(initial.effectProgress)
    var bubbleState by mutableStateOf(initial.state)

    fun syncFrom(bubble: FloatingBubble) {
        xDp = bubble.xDp
        yDp = bubble.yDp
        wobblePhaseRad = bubble.wobblePhaseRad
        effectProgress = bubble.effectProgress
        if (bubbleState != bubble.state) {
            bubbleState = bubble.state
        }
    }
}

enum class ParticleKind {
    DROPLET,
    GREEN_STAR
}

data class PopParticle(
    val id: Long,
    val xDp: Float,
    val yDp: Float,
    val vxDpPerSec: Float,
    val vyDpPerSec: Float,
    val radiusDp: Float,
    val tintIndex: Int,
    val kind: ParticleKind = ParticleKind.DROPLET,
    val rotationDeg: Float = 0f,
    val spinDegPerSec: Float = 0f,
    val lifeProgress: Float = 0f
)

data class ScorePopup(
    val id: Long,
    val text: String,
    val xDp: Float,
    val yDp: Float,
    val isPositive: Boolean,
    val lifeProgress: Float = 0f
)

data class AmbientBubble(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val speedFractionPerSec: Float,
    val swayPhase: Float,
    val alpha: Float
)

enum class AppScreen {
    HOME,
    TABLES_LEARN,
    PLAYING,
    SUMMARY,
    SETTINGS
}

enum class FeedbackTone {
    NEUTRAL,
    POSITIVE,
    WARNING
}

enum class MascotMood {
    IDLE,
    CHEERING,
    SURPRISED
}

data class GameSettings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val difficulty: Difficulty = Difficulty.EASY,
    val operation: MathOperation = MathOperation.MIXED,
    val selectedTable: Int = 2,
    val selectedSpellingCategory: SpellingCategory = SpellingCategory.ALL_MIX,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true
)

data class GameUiState(
    val screen: AppScreen = AppScreen.HOME,
    val activeMode: GameMode = GameMode.ARCADE,
    val settings: GameSettings = GameSettings(),
    val isPaused: Boolean = false,
    val currentQuestion: MathQuestion? = null,
    val lives: Int = 3,
    val maxLives: Int = 3,
    val score: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val timeRemainingWholeSeconds: Int = 30,
    val roundDurationSeconds: Float = 30f,
    val correctCount: Int = 0,
    val attemptCount: Int = 0,
    val starRating: Int = 0,
    val totalStarsEarned: Int = 0,
    val feedbackMessage: String? = null,
    val feedbackTone: FeedbackTone = FeedbackTone.NEUTRAL,
    val mascotMood: MascotMood = MascotMood.IDLE,
    val roundWon: Boolean = false
) {
    val accuracyPercent: Int
        get() = if (attemptCount == 0) 100 else ((correctCount * 100f) / attemptCount).toInt().coerceIn(0, 100)
}
