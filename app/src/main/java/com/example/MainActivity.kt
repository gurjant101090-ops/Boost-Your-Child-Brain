package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppScreen
import com.example.model.GameMode
import com.example.ui.components.SkyBackground
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PlayScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SummaryScreen
import com.example.ui.screens.TablesLearnScreen
import com.example.ui.theme.BubbleMathTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BubbleMathTheme {
                BubbleMathApp()
            }
        }
    }
}

@Composable
fun BubbleMathApp(
    viewModel: GameViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Pause ambient background animation during active play so 100% of frame budget serves gameplay
    val animateSky = uiState.screen != AppScreen.PLAYING && !uiState.isPaused

    SkyBackground(animateAmbientBubbles = animateSky) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            AnimatedContent(
                targetState = uiState.screen,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "screen_transition",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) { screen ->
                when (screen) {
                    AppScreen.HOME -> {
                        HomeScreen(
                            settings = uiState.settings,
                            totalStarsEarned = uiState.totalStarsEarned,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onToggleSound = viewModel::toggleSound,
                            onSelectDifficulty = viewModel::selectDifficulty,
                            onSelectOperation = viewModel::selectOperation,
                            onSelectTable = viewModel::selectTable,
                            onSelectSpellingCategory = viewModel::selectSpellingCategory,
                            onStartCounting = { viewModel.startNewGame(GameMode.COUNTING) },
                            onOpenTablesLearn = viewModel::openTablesLearn,
                            onStartTablesQuiz = { viewModel.startNewGame(GameMode.TABLES) },
                            onStartArcade = { viewModel.startNewGame(GameMode.ARCADE) },
                            onStartSpelling = { viewModel.startNewGame(GameMode.SPELLING) },
                            onOpenSettings = viewModel::openSettings
                        )
                    }

                    AppScreen.TABLES_LEARN -> {
                        TablesLearnScreen(
                            settings = uiState.settings,
                            onSelectTable = viewModel::selectTable,
                            onRowTapped = viewModel::playTableRowChime,
                            onToggleSound = viewModel::toggleSound,
                            onStartSpeedQuiz = { viewModel.startNewGame(GameMode.TABLES) },
                            onBack = viewModel::quitToHome
                        )
                    }

                    AppScreen.PLAYING -> {
                        PlayScreen(
                            uiState = uiState,
                            bubbleHandles = viewModel.bubbleHandles,
                            particlesProvider = { viewModel.particlesState.value },
                            popupsProvider = { viewModel.scorePopupsState.value },
                            timerProgressProvider = { viewModel.timerProgressState.floatValue },
                            onPlayfieldSizeChanged = viewModel::updatePlayfieldSize,
                            onStepPhysics = viewModel::stepPhysicsFrame,
                            onBubbleTapped = viewModel::onBubbleTapped,
                            onListenWord = viewModel::speakCurrentSpellingWord,
                            onToggleSound = viewModel::toggleSound,
                            onPause = viewModel::pauseGame,
                            onResume = viewModel::resumeGame,
                            onQuit = viewModel::quitToHome
                        )
                    }

                    AppScreen.SUMMARY -> {
                        SummaryScreen(
                            uiState = uiState,
                            onPlayAgain = { viewModel.startNewGame(uiState.activeMode) },
                            onChangeMode = viewModel::quitToHome
                        )
                    }

                    AppScreen.SETTINGS -> {
                        SettingsScreen(
                            settings = uiState.settings,
                            onToggleSound = viewModel::setSoundEnabled,
                            onToggleHaptics = viewModel::setHapticsEnabled,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onBack = viewModel::closeSettings
                        )
                    }
                }
            }
        }
    }
}
