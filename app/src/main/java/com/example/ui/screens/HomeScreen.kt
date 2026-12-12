package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Abc
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.AppStringsProvider
import com.example.model.Difficulty
import com.example.model.GameSettings
import com.example.model.MascotMood
import com.example.model.MathOperation
import com.example.model.SpellingCategory
import com.example.ui.components.Candy3DButton
import com.example.ui.components.GlassGameCard
import com.example.ui.components.MascotCompanion
import com.example.ui.theme.AmberDeep
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.BubbleCyanTint
import com.example.ui.theme.BubbleLavenderTint
import com.example.ui.theme.BubbleMintTint
import com.example.ui.theme.BubbleRoseTint
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.OceanPrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    settings: GameSettings,
    totalStarsEarned: Int,
    onToggleLanguage: () -> Unit,
    onToggleSound: () -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    onSelectOperation: (MathOperation) -> Unit,
    onSelectTable: (Int) -> Unit,
    onSelectSpellingCategory: (SpellingCategory) -> Unit = {},
    onStartCounting: () -> Unit,
    onOpenTablesLearn: () -> Unit,
    onStartTablesQuiz: () -> Unit,
    onStartArcade: () -> Unit,
    onStartSpelling: () -> Unit = {},
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = AppStringsProvider.forLanguage(settings.language)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .testTag("home_scroll_list")
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top bar with glossy glass pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFBAE6FD))
                                )
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BubbleChart,
                            contentDescription = null,
                            tint = OceanPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column {
                        Text(
                            text = strings.appName,
                            style = MaterialTheme.typography.titleLarge.copy(
                                shadow = Shadow(
                                    color = Color(0x440369A1),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 4f
                                )
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = strings.tagline,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (totalStarsEarned > 0) {
                        Surface(
                            color = Color(0xE6FFFBEB),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.5.dp, AmberTertiary)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = AmberDeep,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = totalStarsEarned.toString(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF92400E)
                                )
                            }
                        }
                    }

                    // Bilingual English / Hindi toggle pill
                    Surface(
                        onClick = onToggleLanguage,
                        color = Color(0xE6FFFFFF),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.5.dp, Color.White),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("language_toggle")
                    ) {
                        Text(
                            text = if (settings.language == AppLanguage.ENGLISH) "EN / हिं" else "हिं / EN",
                            style = MaterialTheme.typography.labelLarge,
                            color = OceanPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }

                    FilledTonalIconButton(
                        onClick = onToggleSound,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = Color(0xD9FFFFFF)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("sound_toggle_home")
                    ) {
                        Icon(
                            imageVector = if (settings.soundEnabled) {
                                Icons.AutoMirrored.Filled.VolumeUp
                            } else {
                                Icons.AutoMirrored.Filled.VolumeOff
                            },
                            contentDescription = if (settings.soundEnabled) strings.cdSoundOn else strings.cdSoundOff,
                            tint = if (settings.soundEnabled) OceanPrimary else Color(0xFF64748B)
                        )
                    }

                    FilledTonalIconButton(
                        onClick = onOpenSettings,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = Color(0xD9FFFFFF)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = strings.cdSettings,
                            tint = Color(0xFF0F2942)
                        )
                    }
                }
            }

            // Hero sky illustration banner with smiling mascot companion
            Card(
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(2.dp, Color.White.copy(alpha = 0.85f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(124.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_bubble_hero_1797042132594),
                        contentDescription = stringResource(R.string.cd_hero_art),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(MaterialTheme.shapes.large)
                    )
                    // Subtle scrim for crisp readability
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0x88082F49))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            color = Color(0xE6FFFFFF),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.5.dp, Color(0xFF7DD3FC)),
                            shadowElevation = 4.dp
                        ) {
                            Text(
                                text = strings.solvePrompt,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF06324E),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }

                        MascotCompanion(
                            mood = MascotMood.IDLE,
                            size = 76.dp,
                            animateIdle = true
                        )
                    }
                }
            }

            // Difficulty & Bubble Speed Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.difficultyLabel,
                    style = MaterialTheme.typography.titleMedium.copy(
                        shadow = Shadow(
                            color = Color(0x440369A1),
                            offset = Offset(0f, 1.5f),
                            blurRadius = 3f
                        )
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Difficulty.entries.forEach { diff ->
                        val isSelected = settings.difficulty == diff
                        val accentColor = when (diff) {
                            Difficulty.EASY -> MintSuccess
                            Difficulty.MEDIUM -> AmberDeep
                            Difficulty.HARD -> CoralSecondary
                        }
                        val icon = when (diff) {
                            Difficulty.EASY -> Icons.Filled.Spa
                            Difficulty.MEDIUM -> Icons.Filled.Speed
                            Difficulty.HARD -> Icons.Filled.Bolt
                        }
                        val label = when (diff) {
                            Difficulty.EASY -> strings.difficultyEasy
                            Difficulty.MEDIUM -> strings.difficultyMedium
                            Difficulty.HARD -> strings.difficultyHard
                        }

                        Card(
                            onClick = { onSelectDifficulty(diff) },
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) Color.White else Color(0xCCFFFFFF)
                            ),
                            border = BorderStroke(
                                width = if (isSelected) 2.5.dp else 1.2.dp,
                                color = if (isSelected) accentColor else Color.White.copy(alpha = 0.85f)
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = if (isSelected) 6.dp else 2.dp
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("difficulty_${diff.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(accentColor.copy(alpha = if (isSelected) 0.18f else 0.10f))
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) accentColor else Color(0xFF0D253F),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // 3 Interactive Game Modes
            Text(
                text = strings.chooseMode,
                style = MaterialTheme.typography.titleMedium.copy(
                    shadow = Shadow(
                        color = Color(0x440369A1),
                        offset = Offset(0f, 1.5f),
                        blurRadius = 3f
                    )
                ),
                color = MaterialTheme.colorScheme.onBackground
            )

            // Mode 1: Counting Adventure (Lush Mint-Emerald tinted card)
            GlassGameCard(
                accentBorderColor = BubbleMintTint,
                containerTint = BubbleMintTint,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mode_counting")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ModeBadgeIcon(
                        icon = Icons.Filled.Pets,
                        gradientColors = listOf(Color(0xFF34D399), Color(0xFF059669))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.modeCountingTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.modeCountingDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Candy3DButton(
                        onClick = onStartCounting,
                        color = Color(0xFF10B981),
                        cornerRadius = 18.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("play_counting_button")
                    ) {
                        Text(
                            text = strings.startPlaying,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // Mode 2: Multiplication Tables Challenge (2 to 20) (Royal Grape tinted card)
            GlassGameCard(
                accentBorderColor = BubbleLavenderTint,
                containerTint = BubbleLavenderTint,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mode_tables")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ModeBadgeIcon(
                            icon = Icons.Filled.Calculate,
                            gradientColors = listOf(BubbleLavenderTint, BubbleRoseTint)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.modeTablesTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = strings.modeTablesDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Table 2..20 horizontal quick selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.tablesPickerLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = settings.selectedTable == 0,
                                onClick = { onSelectTable(0) },
                                label = { Text(strings.allTablesLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BubbleLavenderTint,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("table_chip_all")
                            )
                            for (n in 2..20) {
                                FilterChip(
                                    selected = settings.selectedTable == n,
                                    onClick = { onSelectTable(n) },
                                    label = { Text(n.toString(), fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BubbleLavenderTint,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("table_chip_$n")
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onOpenTablesLearn,
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("tables_learn_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.learnMode,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1
                            )
                        }

                        Candy3DButton(
                            onClick = onStartTablesQuiz,
                            color = BubbleLavenderTint,
                            cornerRadius = 18.dp,
                            contentPadding = PaddingValues(vertical = 11.dp, horizontal = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("tables_quiz_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.speedQuizMode,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Mode 3: Math Arcade Quiz (+, -, x, /) (Vibrant Ocean Sky tinted card)
            GlassGameCard(
                accentBorderColor = BubbleCyanTint,
                containerTint = BubbleCyanTint,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mode_arcade")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ModeBadgeIcon(
                            icon = Icons.Filled.RocketLaunch,
                            gradientColors = listOf(BubbleCyanTint, OceanPrimary)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.modeArcadeTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = strings.modeArcadeDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        MathOperation.entries.forEach { op ->
                            val selected = settings.operation == op
                            val opLabel = when (op) {
                                MathOperation.MIXED -> strings.opMixed
                                MathOperation.ADD -> strings.opAdd
                                MathOperation.SUBTRACT -> strings.opSubtract
                                MathOperation.MULTIPLY -> strings.opMultiply
                                MathOperation.DIVIDE -> strings.opDivide
                            }
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectOperation(op) },
                                label = {
                                    Text(
                                        text = opLabel,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = OceanPrimary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("operation_${op.name.lowercase()}")
                            )
                        }
                    }

                    Candy3DButton(
                        onClick = onStartArcade,
                        color = OceanPrimary,
                        cornerRadius = 20.dp,
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("play_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.startPlaying,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }

            // Mode 4: Spelling Bubble Pop (Candy Coral-Rose card with 7 categories)
            GlassGameCard(
                accentBorderColor = BubbleRoseTint,
                containerTint = BubbleRoseTint,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mode_spelling")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ModeBadgeIcon(
                            icon = Icons.Filled.Abc,
                            gradientColors = listOf(BubbleRoseTint, CoralSecondary)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.modeSpellingTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = strings.modeSpellingDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.spellingCategoryLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SpellingCategory.entries.forEach { category ->
                                val selected = settings.selectedSpellingCategory == category
                                val catLabel = when (category) {
                                    SpellingCategory.ALL_MIX -> "✨ ${strings.categoryAllMix}"
                                    SpellingCategory.FRUITS -> "🍎 ${strings.categoryFruits}"
                                    SpellingCategory.ANIMALS -> "🐘 ${strings.categoryAnimals}"
                                    SpellingCategory.VEGETABLES -> "🥕 ${strings.categoryVegetables}"
                                    SpellingCategory.BIRDS -> "🦚 ${strings.categoryBirds}"
                                    SpellingCategory.DAYS -> "📅 ${strings.categoryDays}"
                                    SpellingCategory.MONTHS -> "🗓️ ${strings.categoryMonths}"
                                }
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectSpellingCategory(category) },
                                    label = {
                                        Text(
                                            text = catLabel,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CoralSecondary,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("spelling_category_${category.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Candy3DButton(
                        onClick = onStartSpelling,
                        color = CoralSecondary,
                        cornerRadius = 20.dp,
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("play_spelling_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.startPlaying,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun ModeBadgeIcon(
    icon: ImageVector,
    gradientColors: List<Color>,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(52.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(Brush.linearGradient(colors = gradientColors))
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(28.dp)
        )
    }
}
