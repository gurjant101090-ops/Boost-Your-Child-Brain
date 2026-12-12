package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AppStringsProvider
import com.example.model.GameUiState
import com.example.model.MascotMood
import com.example.ui.components.Candy3DButton
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.GlassGameCard
import com.example.ui.components.MascotCompanion
import com.example.ui.theme.AmberDeep
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.OceanPrimary

@Composable
fun SummaryScreen(
    uiState: GameUiState,
    onPlayAgain: () -> Unit,
    onChangeMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onChangeMode() }

    val strings = AppStringsProvider.forLanguage(uiState.settings.language)
    val badgeColor = if (uiState.roundWon) AmberDeep else CoralSecondary
    val badgeIcon = if (uiState.roundWon) Icons.Filled.EmojiEvents else Icons.Filled.FavoriteBorder
    val title = if (uiState.roundWon) strings.scorecardWinTitle else strings.scorecardLoseTitle
    val subtitle = if (uiState.roundWon) strings.scorecardSubtitleWin else strings.scorecardSubtitleLose

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Confetti celebration on winning
        ConfettiOverlay(active = uiState.roundWon)

        GlassGameCard(
            shape = MaterialTheme.shapes.extraLarge,
            accentBorderColor = if (uiState.roundWon) AmberTertiary else CoralSecondary,
            elevation = 10.dp,
            modifier = Modifier
                .padding(20.dp)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Celebratory Trophy + Cheering Mascot Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(82.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        badgeColor.copy(alpha = 0.28f),
                                        badgeColor.copy(alpha = 0.08f)
                                    )
                                )
                            )
                    ) {
                        Surface(
                            color = badgeColor.copy(alpha = 0.20f),
                            shape = CircleShape,
                            border = BorderStroke(2.dp, badgeColor.copy(alpha = 0.65f)),
                            modifier = Modifier.size(66.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = badgeIcon,
                                    contentDescription = null,
                                    tint = badgeColor,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }
                    }

                    MascotCompanion(
                        mood = if (uiState.roundWon) MascotMood.CHEERING else MascotMood.IDLE,
                        size = 76.dp,
                        animateIdle = true
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                // Star Rewards Row (1-3 Glowing Stars)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (starIdx in 1..3) {
                        val earned = starIdx <= uiState.starRating
                        Surface(
                            color = if (earned) AmberTertiary.copy(alpha = 0.20f) else Color.Transparent,
                            shape = CircleShape,
                            border = if (earned) BorderStroke(1.5.dp, AmberTertiary.copy(alpha = 0.7f)) else null
                        ) {
                            Icon(
                                imageVector = if (earned) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = null,
                                tint = if (earned) AmberDeep else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(if (starIdx == 2) 44.dp else 36.dp)
                            )
                        }
                    }
                }

                if (uiState.starRating > 0) {
                    Surface(
                        color = AmberTertiary.copy(alpha = 0.20f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, AmberTertiary.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = strings.starsEarnedFormat.format(uiState.starRating),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF92400E),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                // Scorecard Metrics Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        label = strings.finalScore,
                        value = uiState.score.toString(),
                        accent = OceanPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = strings.correctAnswers,
                        value = uiState.correctCount.toString(),
                        accent = MintSuccess,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        label = strings.bestStreak,
                        value = "${uiState.bestStreak}×",
                        accent = AmberDeep,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = strings.accuracyLabel,
                        value = "${uiState.accuracyPercent}%",
                        accent = CoralSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Candy3DButton(
                    onClick = onPlayAgain,
                    color = OceanPrimary,
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("play_again_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Replay,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.playAgain,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                OutlinedButton(
                    onClick = onChangeMode,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.5.dp, OceanPrimary.copy(alpha = 0.55f)),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("change_mode_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Home,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.backHome,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = accent.copy(alpha = 0.12f),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.30f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
