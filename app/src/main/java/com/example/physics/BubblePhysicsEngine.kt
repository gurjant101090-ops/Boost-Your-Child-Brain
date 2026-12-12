package com.example.physics

import com.example.model.BubbleState
import com.example.model.Difficulty
import com.example.model.FloatingBubble
import com.example.model.MathQuestion
import com.example.model.ParticleKind
import com.example.model.PopParticle
import com.example.model.ScorePopup
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

data class PhysicsStepResult(
    val bubbles: List<FloatingBubble>,
    val particles: List<PopParticle>,
    val scorePopups: List<ScorePopup>,
    val correctFloatedAway: Boolean,
    val correctPopFinished: Boolean
)

class BubblePhysicsEngine(private val random: Random = Random.Default) {

    private var nextId = 1L

    fun spawnBubblesForQuestion(
        question: MathQuestion,
        difficulty: Difficulty,
        playfieldWidthDp: Float,
        playfieldHeightDp: Float
    ): List<FloatingBubble> {
        val safeWidth = playfieldWidthDp.coerceAtLeast(280f)
        val safeHeight = playfieldHeightDp.coerceAtLeast(320f)
        val isSpelling = question.spellingPrompt != null
        val labels = if (question.choiceLabels.isNotEmpty()) {
            question.choiceLabels.take(MAX_ACTIVE_BUBBLES)
        } else {
            question.choices.take(MAX_ACTIVE_BUBBLES).map { it.toString() }
        }
        val count = labels.size.coerceAtLeast(1)
        val radiusDp = when {
            isSpelling && safeWidth < 360f -> 46f
            isSpelling -> 52f
            safeWidth < 360f -> 40f
            difficulty == Difficulty.HARD -> 43f
            else -> 46f
        }
        val marginX = radiusDp + 10f
        val usableWidth = (safeWidth - 2f * marginX).coerceAtLeast(60f)
        val columnStep = if (count > 1) usableWidth / (count - 1) else 0f

        val laneIndices = (0 until count).shuffled(random)

        return labels.mapIndexed { idx, label ->
            val lane = laneIndices[idx]
            val jitterX = (random.nextFloat() - 0.5f) * (columnStep * 0.28f)
            val xDp = (marginX + lane * columnStep + jitterX)
                .coerceIn(marginX, safeWidth - marginX)

            val baseYRatio = if (isSpelling) {
                0.58f + (idx % 4) * 0.10f + random.nextFloat() * 0.02f
            } else {
                0.72f + (idx % 3) * 0.08f + random.nextFloat() * 0.04f
            }
            val yDp = (safeHeight * baseYRatio).coerceIn(safeHeight * 0.55f, safeHeight - radiusDp - 8f)

            val riseSpeed = lerp(
                difficulty.riseSpeedMinDpPerSec,
                difficulty.riseSpeedMaxDpPerSec,
                random.nextFloat()
            )
            val swayAmp = lerp(
                difficulty.swayAmplitudeMinDp,
                difficulty.swayAmplitudeMaxDp,
                random.nextFloat()
            )
            val swayFreq = lerp(
                difficulty.swayFreqMinHz,
                difficulty.swayFreqMaxHz,
                random.nextFloat()
            )
            val baseDrift = (random.nextFloat() - 0.5f) * when (difficulty) {
                Difficulty.EASY -> 14f
                Difficulty.MEDIUM -> 22f
                Difficulty.HARD -> 30f
            }

            val numericValue = question.choices.getOrElse(idx) { idx }
            FloatingBubble(
                id = nextId++,
                value = numericValue,
                label = label,
                isCorrect = label == question.correctLabel,
                xDp = xDp,
                yDp = yDp,
                baseDriftVxDpPerSec = baseDrift,
                riseSpeedDpPerSec = riseSpeed,
                radiusDp = radiusDp,
                swayPhaseRad = random.nextFloat() * TWO_PI,
                swayFreqHz = swayFreq,
                swayAmplitudeDp = swayAmp,
                wobblePhaseRad = random.nextFloat() * TWO_PI,
                wobbleFreqHz = lerp(1.2f, 1.9f, random.nextFloat()),
                tintIndex = idx % 5
            )
        }
    }

    /**
     * Emits a capped burst of 11 particles (6 water droplets + 5 green star sparkles) per pop.
     */
    fun createCorrectPopBurst(
        xDp: Float,
        yDp: Float,
        tintIndex: Int,
        dropletCount: Int = 6,
        starCount: Int = 5
    ): List<PopParticle> {
        val total = (dropletCount + starCount).coerceAtMost(MAX_BURST_PARTICLES)
        val actualStars = starCount.coerceAtMost(total)
        val actualDroplets = (total - actualStars).coerceAtLeast(0)

        val droplets = List(actualDroplets) { i ->
            val angle = (2.0 * PI * i / actualDroplets.coerceAtLeast(1)) + (random.nextDouble() - 0.5) * 0.35
            val speed = lerp(75f, 165f, random.nextFloat())
            PopParticle(
                id = nextId++,
                xDp = xDp,
                yDp = yDp,
                vxDpPerSec = (cos(angle) * speed).toFloat(),
                vyDpPerSec = (sin(angle) * speed).toFloat() - 25f,
                radiusDp = lerp(3.5f, 6.8f, random.nextFloat()),
                tintIndex = (tintIndex + (i % 3)) % 5,
                kind = ParticleKind.DROPLET
            )
        }
        val greenStars = List(actualStars) { i ->
            val angle = (2.0 * PI * i / actualStars.coerceAtLeast(1)) + PI / actualStars.coerceAtLeast(1) + (random.nextDouble() - 0.5) * 0.25
            val speed = lerp(95f, 195f, random.nextFloat())
            PopParticle(
                id = nextId++,
                xDp = xDp,
                yDp = yDp,
                vxDpPerSec = (cos(angle) * speed).toFloat(),
                vyDpPerSec = (sin(angle) * speed).toFloat() - 35f,
                radiusDp = lerp(7f, 11.5f, random.nextFloat()),
                tintIndex = 3,
                kind = ParticleKind.GREEN_STAR,
                rotationDeg = random.nextFloat() * 360f,
                spinDegPerSec = lerp(-240f, 240f, random.nextFloat())
            )
        }
        return droplets + greenStars
    }

    fun createScorePopup(
        text: String,
        xDp: Float,
        yDp: Float,
        isPositive: Boolean
    ): ScorePopup {
        return ScorePopup(
            id = nextId++,
            text = text,
            xDp = xDp,
            yDp = yDp,
            isPositive = isPositive
        )
    }

    fun step(
        bubbles: List<FloatingBubble>,
        particles: List<PopParticle>,
        scorePopups: List<ScorePopup>,
        dtSeconds: Float,
        playfieldWidthDp: Float,
        playfieldHeightDp: Float
    ): PhysicsStepResult {
        val dt = dtSeconds.coerceIn(0f, 0.05f)
        val safeWidth = playfieldWidthDp.coerceAtLeast(280f)

        var correctFloatedAway = false
        var correctPopFinished = false

        val integrated = ArrayList<FloatingBubble>(bubbles.size)
        for (bubble in bubbles) {
            when (bubble.state) {
                BubbleState.FLOATING -> {
                    val nextSwayPhase = wrapAngle(bubble.swayPhaseRad + TWO_PI * bubble.swayFreqHz * dt)
                    val nextWobblePhase = wrapAngle(bubble.wobblePhaseRad + TWO_PI * bubble.wobbleFreqHz * dt)

                    val swayVx = cos(nextSwayPhase) * bubble.swayAmplitudeDp * TWO_PI * bubble.swayFreqHz * 0.42f
                    var nextX = bubble.xDp + (bubble.baseDriftVxDpPerSec + swayVx) * dt
                    var nextDriftVx = bubble.baseDriftVxDpPerSec

                    val verticalBreathing = 1f + 0.10f * sin(nextWobblePhase * 0.65f)
                    val nextY = bubble.yDp - bubble.riseSpeedDpPerSec * verticalBreathing * dt

                    val minX = bubble.radiusDp + 10f
                    val maxX = (safeWidth - bubble.radiusDp - 10f).coerceAtLeast(minX)
                    if (nextX < minX) {
                        nextX = minX
                        nextDriftVx = kotlin.math.abs(nextDriftVx).coerceAtLeast(6f) * 0.85f
                    } else if (nextX > maxX) {
                        nextX = maxX
                        nextDriftVx = -kotlin.math.abs(nextDriftVx).coerceAtLeast(6f) * 0.85f
                    }

                    if (bubble.isCorrect && nextY < -bubble.radiusDp * 0.65f) {
                        correctFloatedAway = true
                    } else if (!bubble.isCorrect && nextY < -bubble.radiusDp * 1.3f) {
                        continue
                    }

                    integrated.add(
                        bubble.copy(
                            xDp = nextX,
                            yDp = nextY,
                            baseDriftVxDpPerSec = nextDriftVx,
                            swayPhaseRad = nextSwayPhase,
                            wobblePhaseRad = nextWobblePhase
                        )
                    )
                }

                BubbleState.POPPING_CORRECT -> {
                    val nextProgress = bubble.effectProgress + dt / 0.25f
                    if (nextProgress >= 1f) {
                        correctPopFinished = true
                    } else {
                        integrated.add(bubble.copy(effectProgress = nextProgress))
                    }
                }

                BubbleState.FIZZLING_WRONG -> {
                    val nextProgress = bubble.effectProgress + dt / 0.34f
                    if (nextProgress < 1f) {
                        integrated.add(bubble.copy(effectProgress = nextProgress))
                    }
                }
            }
        }

        val floatingIndices = integrated.indices.filter { integrated[it].state == BubbleState.FLOATING }
        for (aIdxPos in floatingIndices.indices) {
            for (bIdxPos in (aIdxPos + 1) until floatingIndices.size) {
                val i = floatingIndices[aIdxPos]
                val j = floatingIndices[bIdxPos]
                val a = integrated[i]
                val b = integrated[j]

                val dx = b.xDp - a.xDp
                val dy = b.yDp - a.yDp
                val dist = hypot(dx, dy)
                val minDist = a.radiusDp + b.radiusDp + 14f

                if (dist < minDist) {
                    val nx: Float
                    val ny: Float
                    if (dist > 0.001f) {
                        nx = dx / dist
                        ny = dy / dist
                    } else {
                        nx = 1f
                        ny = 0f
                    }
                    val overlap = minDist - dist
                    val push = overlap * 0.32f
                    val minAx = a.radiusDp + 10f
                    val maxAx = (safeWidth - a.radiusDp - 10f).coerceAtLeast(minAx)
                    val minBx = b.radiusDp + 10f
                    val maxBx = (safeWidth - b.radiusDp - 10f).coerceAtLeast(minBx)

                    integrated[i] = a.copy(
                        xDp = (a.xDp - nx * push).coerceIn(minAx, maxAx),
                        yDp = (a.yDp - ny * push).coerceAtMost(playfieldHeightDp - a.radiusDp),
                        baseDriftVxDpPerSec = (a.baseDriftVxDpPerSec - nx * 18f * dt).coerceIn(-45f, 45f)
                    )
                    integrated[j] = b.copy(
                        xDp = (b.xDp + nx * push).coerceIn(minBx, maxBx),
                        yDp = (b.yDp + ny * push).coerceAtMost(playfieldHeightDp - b.radiusDp),
                        baseDriftVxDpPerSec = (b.baseDriftVxDpPerSec + nx * 18f * dt).coerceIn(-45f, 45f)
                    )
                }
            }
        }

        val nextParticles = particles.mapNotNull { p ->
            val duration = if (p.kind == ParticleKind.GREEN_STAR) 0.58f else 0.48f
            val progress = p.lifeProgress + dt / duration
            if (progress >= 1f) null
            else p.copy(
                xDp = p.xDp + p.vxDpPerSec * dt,
                yDp = p.yDp + p.vyDpPerSec * dt,
                vyDpPerSec = p.vyDpPerSec + 95f * dt,
                rotationDeg = p.rotationDeg + p.spinDegPerSec * dt,
                lifeProgress = progress
            )
        }.takeLast(MAX_ACTIVE_PARTICLES)

        val nextPopups = scorePopups.mapNotNull { pop ->
            val progress = pop.lifeProgress + dt / 0.80f
            if (progress >= 1f) null
            else pop.copy(
                yDp = pop.yDp - 36f * dt,
                lifeProgress = progress
            )
        }.takeLast(MAX_ACTIVE_POPUPS)

        return PhysicsStepResult(
            bubbles = integrated,
            particles = nextParticles,
            scorePopups = nextPopups,
            correctFloatedAway = correctFloatedAway,
            correctPopFinished = correctPopFinished
        )
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

    private fun wrapAngle(rad: Float): Float {
        var r = rad % TWO_PI
        if (r < 0f) r += TWO_PI
        return r
    }

    companion object {
        private const val TWO_PI = (2.0 * PI).toFloat()
        const val MAX_ACTIVE_BUBBLES = 6
        const val MAX_BURST_PARTICLES = 12
        const val MAX_ACTIVE_PARTICLES = 24
        const val MAX_ACTIVE_POPUPS = 6
    }
}
