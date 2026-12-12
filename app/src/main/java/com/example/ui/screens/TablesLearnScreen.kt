package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppStringsProvider
import com.example.model.GameSettings
import com.example.ui.components.Candy3DButton
import com.example.ui.components.GlassGameCard
import com.example.ui.theme.BubbleCyanTint
import com.example.ui.theme.BubbleGoldTint
import com.example.ui.theme.BubbleLavenderTint
import com.example.ui.theme.BubbleMintTint
import com.example.ui.theme.BubbleRoseTint
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.OceanPrimary

@Composable
fun TablesLearnScreen(
    settings: GameSettings,
    onSelectTable: (Int) -> Unit,
    onRowTapped: (Int) -> Unit,
    onToggleSound: () -> Unit,
    onStartSpeedQuiz: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val strings = AppStringsProvider.forLanguage(settings.language)
    val table = if (settings.selectedTable in 2..20) settings.selectedTable else 2
    var highlightedRow by remember(table) { mutableIntStateOf(1) }

    val cardPalette = listOf(
        BubbleCyanTint,
        BubbleLavenderTint,
        BubbleRoseTint,
        BubbleMintTint,
        BubbleGoldTint
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = onBack,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = Color(0xE6FFFFFF)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("learn_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.cdBack,
                            tint = Color(0xFF0D253F)
                        )
                    }
                    Text(
                        text = strings.tableTitleFormat.format(table),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            shadow = Shadow(
                                color = Color(0x440369A1),
                                offset = Offset(0f, 2f),
                                blurRadius = 4f
                            )
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                FilledTonalIconButton(
                    onClick = onToggleSound,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = Color(0xE6FFFFFF)
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("sound_toggle_learn")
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
            }

            // Table 2..20 horizontal selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (n in 2..20) {
                    FilterChip(
                        selected = table == n,
                        onClick = { onSelectTable(n) },
                        label = { Text(n.toString(), fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color(0xCCFFFFFF),
                            labelColor = Color(0xFF0D253F),
                            selectedContainerColor = BubbleLavenderTint,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("learn_table_$n")
                    )
                }
            }

            // Featured Equation Spotlight Card
            GlassGameCard(
                accentBorderColor = BubbleLavenderTint,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$table × $highlightedRow = ${table * highlightedRow}",
                        style = MaterialTheme.typography.displayMedium,
                        color = BubbleLavenderTint
                    )
                }
            }

            // Interactive 1..10 Table Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items((1..10).toList()) { multiplier ->
                    val isSelected = highlightedRow == multiplier
                    val accent = cardPalette[(multiplier - 1) % cardPalette.size]
                    Card(
                        onClick = {
                            highlightedRow = multiplier
                            onRowTapped(multiplier)
                        },
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color.White else Color(0xDBFFFFFF)
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.5.dp else 1.2.dp,
                            color = if (isSelected) accent else Color.White.copy(alpha = 0.85f)
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = if (isSelected) 6.dp else 2.dp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("learn_row_$multiplier")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$table × $multiplier",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF0D253F)
                            )
                            Text(
                                text = "= ${table * multiplier}",
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge,
                                color = accent
                            )
                        }
                    }
                }
            }

            // Jump into 30s Speed Quiz for this table
            Candy3DButton(
                onClick = onStartSpeedQuiz,
                color = BubbleLavenderTint,
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(vertical = 13.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("start_tables_quiz_from_learn")
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.practiceThisTable,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
