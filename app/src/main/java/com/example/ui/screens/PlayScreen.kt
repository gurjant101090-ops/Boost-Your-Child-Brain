package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.AppStringsProvider
import com.example.model.BubbleMotionHandle
import com.example.model.CountingObjectType
import com.example.model.Difficulty
import com.example.model.FeedbackTone
import com.example.model.GameUiState
import com.example.model.MascotMood
import com.example.model.PopParticle
import com.example.model.ScorePopup
import com.example.ui.components.BubbleEffectsCanvas
import com.example.ui.components.Candy3DButton
import com.example.ui.components.CountingObjectsTray
import com.example.ui.components.FloatingBubbleNode
import com.example.ui.components.GlassGameCard
import com.example.ui.components.MascotCompanion
import com.example.ui.components.ScorePopupOverlay
import com.example.ui.theme.AmberDeep
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.BubbleCyanTint
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.OceanPrimary

@Composable
fun PlayScreen(
    uiState: GameUiState,
    bubbleHandles: List<BubbleMotionHandle>,
    particlesProvider: () -> List<PopParticle>,
    popupsProvider: () -> List<ScorePopup>,
    timerProgressProvider: () -> Float,
    onPlayfieldSizeChanged: (Float, Float) -> Unit,
    onStepPhysics: (Float) -> Unit,
    onBubbleTapped: (Long) -> Unit,
    onListenWord: () -> Unit = {},
    onToggleSound: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onQuit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val strings = AppStringsProvider.forLanguage(uiState.settings.language)

    BackHandler {
        if (uiState.isPaused) {
            onQuit()
        } else {
            onPause()
        }
    }

    LaunchedEffect(uiState.isPaused) {
        if (uiState.isPaused) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nowNanos ->
                if (lastNanos != 0L) {
                    val dt = (nowNanos - lastNanos) / 1_000_000_000f
                    onStepPhysics(dt)
                }
                lastNanos = nowNanos
            }
        }
    }

    val secondsLeft = uiState.timeRemainingWholeSeconds
    val isLowTime = secondsLeft <= 6
    val timerColor = if (isLowTime) CoralSecondary else OceanPrimary

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top HUD + Glowing Progress Bar + Glassmorphism Question Card with Reacting Mascot
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FilledTonalIconButton(
                    onClick = onPause,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = Color(0xE6FFFFFF)
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("pause_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Pause,
                        contentDescription = strings.cdPause,
                        tint = Color(0xFF0D253F)
                    )
                }

                // 30-second Countdown Timer Pill (updates only once per second)
                Surface(
                    color = Color(0xEEFFFFFF),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.5.dp, timerColor.copy(alpha = 0.55f)),
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 11.dp, vertical = 6.dp)
                            .testTag("timer_text"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = null,
                            tint = timerColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.timeLeftSeconds.format(secondsLeft),
                            style = MaterialTheme.typography.labelLarge,
                            color = timerColor
                        )
                    }
                }

                // 3 Glossy Lives (Hearts)
                Surface(
                    color = Color(0xE6FFFFFF),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.2.dp, Color.White),
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 0 until uiState.maxLives) {
                            val isFull = i < uiState.lives
                            Icon(
                                imageVector = if (isFull) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = stringResource(
                                    if (isFull) R.string.cd_heart_full else R.string.cd_heart_empty
                                ),
                                tint = if (isFull) CoralSecondary else Color(0xFF94A3B8),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Score + Streak + Sound Toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        color = Color(0xEEFFFFFF),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.2.dp, Color.White),
                        shadowElevation = 3.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = uiState.score.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = OceanPrimary
                            )
                            if (uiState.streak > 0) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = AmberDeep,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "${uiState.streak}×",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AmberDeep
                                    )
                                }
                            }
                        }
                    }

                    FilledTonalIconButton(
                        onClick = onToggleSound,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = Color(0xE6FFFFFF)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("sound_toggle_play")
                    ) {
                        Icon(
                            imageVector = if (uiState.settings.soundEnabled) {
                                Icons.AutoMirrored.Filled.VolumeUp
                            } else {
                                Icons.AutoMirrored.Filled.VolumeOff
                            },
                            contentDescription = if (uiState.settings.soundEnabled) strings.cdSoundOn else strings.cdSoundOff,
                            tint = if (uiState.settings.soundEnabled) OceanPrimary else Color(0xFF64748B)
                        )
                    }
                }
            }

            // Glowing Candy Progress Bar (deferred lambda read -> draw-only update at 60fps)
            GlowingTimerBar(
                progressProvider = timerProgressProvider,
                isLowTime = isLowTime,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
            )

            // Glossy Glassmorphism Question Card with Reacting Pip the Owl Mascot
            GlassGameCard(
                accentBorderColor = BubbleCyanTint,
                elevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val diffColor = when (uiState.settings.difficulty) {
                        Difficulty.EASY -> MintSuccess
                        Difficulty.MEDIUM -> AmberDeep
                        Difficulty.HARD -> CoralSecondary
                    }
                    val diffLabel = when (uiState.settings.difficulty) {
                        Difficulty.EASY -> strings.difficultyEasy
                        Difficulty.MEDIUM -> strings.difficultyMedium
                        Difficulty.HARD -> strings.difficultyHard
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = diffColor.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = diffLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = diffColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }

                        Text(
                            text = "${strings.correctAnswers}: ${uiState.correctCount}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Cute animated mascot reacting to answers with speech bubble
                        Box(contentAlignment = Alignment.TopCenter) {
                            MascotCompanion(
                                mood = uiState.mascotMood,
                                size = 74.dp,
                                animateIdle = !uiState.isPaused,
                                modifier = Modifier.padding(top = 18.dp)
                            )
                            androidx.compose.animation.AnimatedVisibility(
                                visible = uiState.mascotMood != MascotMood.IDLE,
                                enter = fadeIn() + scaleIn(initialScale = 0.7f),
                                exit = fadeOut() + scaleOut(targetScale = 0.7f)
                            ) {
                                val isCheer = uiState.mascotMood == MascotMood.CHEERING
                                val badgeText = when {
                                    isCheer && uiState.settings.language == AppLanguage.HINDI -> when {
                                        uiState.streak >= 7 -> "लाजवाब!"
                                        uiState.streak >= 5 -> "कमाल!"
                                        uiState.streak >= 3 -> "शानदार!"
                                        else -> "वाह!"
                                    }
                                    isCheer -> when {
                                        uiState.streak >= 7 -> "Divine!"
                                        uiState.streak >= 5 -> "Delicious!"
                                        uiState.streak >= 3 -> "Tasty!"
                                        else -> "Sweet!"
                                    }
                                    uiState.settings.language == AppLanguage.HINDI -> "ओह!"
                                    else -> "Oops!"
                                }
                                Surface(
                                    color = if (isCheer) MintSuccess else AmberDeep,
                                    shape = RoundedCornerShape(50),
                                    shadowElevation = 3.dp
                                ) {
                                    Text(
                                        text = badgeText,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val counting = uiState.currentQuestion?.countingPrompt
                            val spelling = uiState.currentQuestion?.spellingPrompt
                            if (spelling != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                                ) {
                                    Surface(
                                        color = Color(0xF5FFFFFF),
                                        shape = CircleShape,
                                        border = BorderStroke(2.dp, AmberTertiary),
                                        shadowElevation = 4.dp,
                                        modifier = Modifier
                                            .size(62.dp)
                                            .testTag("spelling_emoji_clue")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = spelling.emoji,
                                                fontSize = 34.sp
                                            )
                                        }
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.Start,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = strings.spellingPromptTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.testTag("equation_text")
                                        )

                                        Candy3DButton(
                                            onClick = onListenWord,
                                            color = OceanPrimary,
                                            cornerRadius = 16.dp,
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("listen_word_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = strings.listenWord,
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                    }
                                }

                                if (uiState.settings.language == AppLanguage.HINDI &&
                                    uiState.settings.difficulty == Difficulty.EASY
                                ) {
                                    Surface(
                                        color = AmberTertiary.copy(alpha = 0.24f),
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.2.dp, AmberDeep.copy(alpha = 0.45f)),
                                        modifier = Modifier.testTag("spelling_hindi_clue")
                                    ) {
                                        Text(
                                            text = strings.spellingHindiHintFormat.format(spelling.hindiMeaning),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color(0xFF92400E),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            } else if (counting != null) {
                                val objectName = when (counting.objectType) {
                                    CountingObjectType.APPLE -> strings.objectApple
                                    CountingObjectType.STAR -> strings.objectStar
                                    CountingObjectType.FISH -> strings.objectFish
                                    CountingObjectType.ORANGE -> strings.objectOrange
                                    CountingObjectType.BUTTERFLY -> strings.objectButterfly
                                }
                                Text(
                                    text = strings.countPromptFormat.format(objectName),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.testTag("equation_text")
                                )
                                CountingObjectsTray(
                                    objectType = counting.objectType,
                                    count = counting.count
                                )
                            } else {
                                Text(
                                    text = uiState.currentQuestion?.expression ?: "",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.testTag("equation_text")
                                )
                            }

                            AnimatedVisibility(
                                visible = uiState.feedbackMessage != null,
                                enter = fadeIn() + scaleIn(initialScale = 0.9f),
                                exit = fadeOut() + scaleOut(targetScale = 0.9f)
                            ) {
                                val pillColor = when (uiState.feedbackTone) {
                                    FeedbackTone.POSITIVE -> MintSuccess
                                    FeedbackTone.WARNING -> CoralSecondary
                                    FeedbackTone.NEUTRAL -> OceanPrimary
                                }
                                Surface(
                                    color = pillColor.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = uiState.feedbackMessage.orEmpty(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = pillColor,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Spacious rising-bubble playfield (zero recompositions during 60fps floating!)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clipToBounds()
                .onSizeChanged { intSize ->
                    val widthDp = intSize.width / density.density
                    val heightDp = intSize.height / density.density
                    onPlayfieldSizeChanged(widthDp, heightDp)
                }
                .testTag("bubble_playfield")
        ) {
            BubbleEffectsCanvas(particlesProvider = particlesProvider)

            for (handle in bubbleHandles) {
                key(handle.id) {
                    FloatingBubbleNode(
                        handle = handle,
                        onTap = {
                            if (uiState.settings.hapticsEnabled) {
                                runCatching {
                                    haptic.performHapticFeedback(
                                        if (handle.isCorrect) {
                                            HapticFeedbackType.TextHandleMove
                                        } else {
                                            HapticFeedbackType.LongPress
                                        }
                                    )
                                }
                            }
                            onBubbleTapped(handle.id)
                        }
                    )
                }
            }

            ScorePopupOverlay(popupsProvider = popupsProvider)
        }
    }

    if (uiState.isPaused) {
        AlertDialog(
            onDismissRequest = onResume,
            title = {
                Text(
                    text = strings.pauseTitle,
                    style = MaterialTheme.typography.headlineMedium
                )
            },
            text = {
                Text(
                    text = "${strings.scoreLabel}: ${uiState.score}",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                Button(
                    onClick = onResume,
                    modifier = Modifier.testTag("resume_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.resumeGame)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = onQuit,
                    modifier = Modifier.testTag("quit_button")
                ) {
                    Text(strings.quitToHome)
                }
            }
        )
    }
}

@Composable
private fun GlowingTimerBar(
    progressProvider: () -> Float,
    isLowTime: Boolean,
    modifier: Modifier = Modifier
) {
    val activeBrush = remember(isLowTime) {
        if (isLowTime) {
            Brush.horizontalGradient(listOf(Color(0xFFFF4D6D), Color(0xFFFFB703)))
        } else {
            Brush.horizontalGradient(
                listOf(Color(0xFF22D3EE), Color(0xFF34D399), AmberTertiary)
            )
        }
    }
    val glowColor = if (isLowTime) Color(0x66FF4D6D) else Color(0x6634D399)

    Box(modifier = modifier.testTag("glowing_progress_bar")) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val progress = progressProvider().coerceIn(0f, 1f)
            val radius = size.height / 2f
            val barTop = 2.dp.toPx()
            val barHeight = (size.height - 4.dp.toPx()).coerceAtLeast(6.dp.toPx())
            val corner = CornerRadius(radius, radius)

            // Track background
            drawRoundRect(
                color = Color.White.copy(alpha = 0.34f),
                topLeft = Offset(0f, barTop),
                size = Size(size.width, barHeight),
                cornerRadius = corner
            )

            val fillWidth = (size.width * progress).coerceAtLeast(if (progress > 0f) barHeight else 0f)
            if (fillWidth > 0f) {
                // Outer radiant glow halo
                drawRoundRect(
                    color = glowColor,
                    topLeft = Offset(0f, 0f),
                    size = Size(fillWidth, size.height),
                    cornerRadius = corner
                )
                // Candy gradient fill
                drawRoundRect(
                    brush = activeBrush,
                    topLeft = Offset(0f, barTop),
                    size = Size(fillWidth, barHeight),
                    cornerRadius = corner
                )
                // Glossy top specular sheen
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.45f),
                    topLeft = Offset(barHeight * 0.25f, barTop + 1.dp.toPx()),
                    size = Size((fillWidth - barHeight * 0.5f).coerceAtLeast(0f), barHeight * 0.34f),
                    cornerRadius = corner
                )
                // Glowing tip orb
                drawCircle(
                    color = Color.White.copy(alpha = 0.92f),
                    radius = barHeight * 0.36f,
                    center = Offset((fillWidth - barHeight * 0.45f).coerceAtLeast(barHeight * 0.45f), size.height / 2f)
                )
            }

            // Crisp glass border
            drawRoundRect(
                color = Color.White.copy(alpha = 0.82f),
                topLeft = Offset(0f, barTop),
                size = Size(size.width, barHeight),
                cornerRadius = corner,
                style = Stroke(width = 1.3.dp.toPx())
            )
        }
    }
}
