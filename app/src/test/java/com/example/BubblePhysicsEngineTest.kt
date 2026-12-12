package com.example

import com.example.model.Difficulty
import com.example.model.GameMode
import com.example.model.MathOperation
import com.example.model.ParticleKind
import com.example.physics.BubblePhysicsEngine
import com.example.physics.QuestionGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot
import kotlin.random.Random

class BubblePhysicsEngineTest {

    @Test
    fun bubblesRiseUpwardAndSwaySmoothlyOverTime() {
        val engine = BubblePhysicsEngine(Random(123))
        val question = QuestionGenerator(Random(123)).generate(
            mode = GameMode.ARCADE,
            difficulty = Difficulty.EASY,
            operation = MathOperation.ADD,
            selectedTable = 2
        )
        var bubbles = engine.spawnBubblesForQuestion(
            question = question,
            difficulty = Difficulty.EASY,
            playfieldWidthDp = 380f,
            playfieldHeightDp = 560f
        )

        val initialYs = bubbles.associate { it.id to it.yDp }
        val initialXs = bubbles.associate { it.id to it.xDp }

        repeat(120) {
            val result = engine.step(
                bubbles = bubbles,
                particles = emptyList(),
                scorePopups = emptyList(),
                dtSeconds = 1f / 60f,
                playfieldWidthDp = 380f,
                playfieldHeightDp = 560f
            )
            bubbles = result.bubbles
            assertFalse(result.correctFloatedAway)
        }

        bubbles.forEach { b ->
            assertTrue("Bubble ${b.id} should rise upward", b.yDp < initialYs.getValue(b.id) - 20f)
            assertTrue("Bubble ${b.id} should stay inside left bound", b.xDp >= b.radiusDp + 9f)
            assertTrue("Bubble ${b.id} should stay inside right bound", b.xDp <= 380f - b.radiusDp - 9f)
            assertTrue("Bubble ${b.id} should sway horizontally", b.xDp != initialXs.getValue(b.id))
        }
    }

    @Test
    fun hardDifficultyBubblesRiseFasterThanEasyAndMedium() {
        val easyAvg = (Difficulty.EASY.riseSpeedMinDpPerSec + Difficulty.EASY.riseSpeedMaxDpPerSec) / 2f
        val mediumAvg = (Difficulty.MEDIUM.riseSpeedMinDpPerSec + Difficulty.MEDIUM.riseSpeedMaxDpPerSec) / 2f
        val hardAvg = (Difficulty.HARD.riseSpeedMinDpPerSec + Difficulty.HARD.riseSpeedMaxDpPerSec) / 2f

        assertTrue(mediumAvg > easyAvg)
        assertTrue(hardAvg > mediumAvg * 1.4f)
        assertEquals(4, Difficulty.EASY.bubbleCount)
        assertEquals(4, Difficulty.HARD.bubbleCount)
    }

    @Test
    fun countingAndTablesGeneratorsProduceValidFourChoiceQuestions() {
        val generator = QuestionGenerator(Random(55))
        val countingQ = generator.generate(
            mode = GameMode.COUNTING,
            difficulty = Difficulty.EASY,
            operation = MathOperation.MIXED,
            selectedTable = 2
        )
        assertNotNull(countingQ.countingPrompt)
        assertEquals(4, countingQ.choices.size)
        assertEquals(4, countingQ.choices.distinct().size)
        assertTrue(countingQ.choices.contains(countingQ.correctAnswer))

        val tablesQ = generator.generate(
            mode = GameMode.TABLES,
            difficulty = Difficulty.MEDIUM,
            operation = MathOperation.MULTIPLY,
            selectedTable = 14
        )
        assertTrue(tablesQ.expression.startsWith("14 ×"))
        assertEquals(4, tablesQ.choices.size)
        assertEquals(4, tablesQ.choices.distinct().size)
        assertTrue(tablesQ.choices.contains(tablesQ.correctAnswer))
    }

    @Test
    fun correctPopBurstEmitsCappedWaterDropletsAndGreenStarSparkles() {
        val engine = BubblePhysicsEngine(Random(11))
        val burst = engine.createCorrectPopBurst(xDp = 180f, yDp = 240f, tintIndex = 0)
        assertTrue(burst.any { it.kind == ParticleKind.DROPLET })
        assertTrue(burst.any { it.kind == ParticleKind.GREEN_STAR })
        assertTrue("Burst should have 10-12 particles (got ${burst.size})", burst.size in 10..12)

        val oversized = burst + burst + burst
        val stepped = engine.step(
            bubbles = emptyList(),
            particles = oversized,
            scorePopups = emptyList(),
            dtSeconds = 1f / 60f,
            playfieldWidthDp = 360f,
            playfieldHeightDp = 540f
        )
        assertTrue(stepped.particles.size <= BubblePhysicsEngine.MAX_ACTIVE_PARTICLES)
    }

    @Test
    fun bubblesMaintainComfortableSeparationWithoutOverlap() {
        val engine = BubblePhysicsEngine(Random(99))
        val question = QuestionGenerator(Random(99)).generate(
            mode = GameMode.ARCADE,
            difficulty = Difficulty.HARD,
            operation = MathOperation.MIXED,
            selectedTable = 2
        )
        var bubbles = engine.spawnBubblesForQuestion(
            question = question,
            difficulty = Difficulty.HARD,
            playfieldWidthDp = 360f,
            playfieldHeightDp = 540f
        )

        repeat(90) {
            bubbles = engine.step(
                bubbles = bubbles,
                particles = emptyList(),
                scorePopups = emptyList(),
                dtSeconds = 1f / 60f,
                playfieldWidthDp = 360f,
                playfieldHeightDp = 540f
            ).bubbles
        }

        for (i in bubbles.indices) {
            for (j in i + 1 until bubbles.size) {
                val a = bubbles[i]
                val b = bubbles[j]
                val dist = hypot(b.xDp - a.xDp, b.yDp - a.yDp)
                assertTrue(
                    "Bubbles $i and $j should not overlap excessively (dist=$dist)",
                    dist >= (a.radiusDp + b.radiusDp) * 0.85f
                )
            }
        }
    }

    @Test
    fun correctBubbleFloatingPastTopSignalsFloatedAway() {
        val engine = BubblePhysicsEngine(Random(7))
        val question = QuestionGenerator(Random(7)).generate(
            mode = GameMode.ARCADE,
            difficulty = Difficulty.HARD,
            operation = MathOperation.ADD,
            selectedTable = 2
        )
        var bubbles = engine.spawnBubblesForQuestion(
            question = question,
            difficulty = Difficulty.HARD,
            playfieldWidthDp = 360f,
            playfieldHeightDp = 420f
        )

        var floatedAway = false
        repeat(720) {
            if (!floatedAway) {
                val step = engine.step(
                    bubbles = bubbles,
                    particles = emptyList(),
                    scorePopups = emptyList(),
                    dtSeconds = 1f / 60f,
                    playfieldWidthDp = 360f,
                    playfieldHeightDp = 420f
                )
                bubbles = step.bubbles
                floatedAway = step.correctFloatedAway
            }
        }

        assertTrue("Correct bubble should eventually float away off top", floatedAway)
    }
}
