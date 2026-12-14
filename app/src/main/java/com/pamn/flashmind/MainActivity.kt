package com.pamn.flashmind

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.pamn.flashmind.data.FlashMindDbHelper
import com.pamn.flashmind.data.SqliteFlashMindRepository
import com.pamn.flashmind.ui.FlashMindScreen
import com.pamn.flashmind.ui.FlashMindUiState
import com.pamn.flashmind.ui.FlashMindViewModel
import com.pamn.flashmind.ui.screens.DetalleMazoScreen
import com.pamn.flashmind.ui.screens.EstudioScreen
import com.pamn.flashmind.ui.screens.MazosScreen
import com.pamn.flashmind.ui.screens.ResultadosScreen
import com.pamn.flashmind.ui.theme.FlashMindTheme

/**
 * Actividad principal que aloja la navegación de las cuatro pantallas de FlashMind.
 */
class MainActivity : ComponentActivity() {

    private val viewModel: FlashMindViewModel by lazy {
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val dbHelper = FlashMindDbHelper(applicationContext)
                val repository = SqliteFlashMindRepository(dbHelper)
                return FlashMindViewModel(repository) as T
            }
        }
        ViewModelProvider(this, factory)[FlashMindViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FlashMindTheme {
                val uiState by viewModel.uiState.collectAsState()

                BackHandler(enabled = uiState.currentScreen != FlashMindScreen.MAZOS) {
                    viewModel.navigateBack()
                }

                FlashMindApp(
                    uiState = uiState,
                    onDeckClick = viewModel::openDeck,
                    onCreateDeck = viewModel::createDeck,
                    onDeleteDeck = viewModel::deleteDeck,
                    onAddCard = viewModel::addCard,
                    onDeleteCard = viewModel::deleteCard,
                    onStartStudy = viewModel::startStudy,
                    onRevealAnswer = viewModel::revealAnswer,
                    onAnswerCard = viewModel::answerCurrentCard,
                    onRepeatStudy = viewModel::repeatStudy,
                    onNavigateBack = viewModel::navigateBack,
                    onGoToDecks = viewModel::goToDecks,
                    onDismissError = viewModel::clearError
                )
            }
        }
    }
}

@Composable
fun FlashMindApp(
    uiState: FlashMindUiState,
    onDeckClick: (Long) -> Unit,
    onCreateDeck: (String, String) -> Boolean,
    onDeleteDeck: (Long) -> Unit,
    onAddCard: (String, String) -> Boolean,
    onDeleteCard: (Long) -> Unit,
    onStartStudy: () -> Unit,
    onRevealAnswer: () -> Unit,
    onAnswerCard: (Boolean) -> Unit,
    onRepeatStudy: () -> Unit,
    onNavigateBack: () -> Unit,
    onGoToDecks: () -> Unit,
    onDismissError: () -> Unit
) {
    val selectedDeck = uiState.selectedDeck
    val studySession = uiState.studySession

    when {
        uiState.currentScreen == FlashMindScreen.DETALLE_MAZO && selectedDeck != null -> {
            DetalleMazoScreen(
                deck = selectedDeck,
                cards = uiState.selectedDeckCards,
                errorMessage = uiState.errorMessage,
                onBackClick = onNavigateBack,
                onAddCard = onAddCard,
                onDeleteCard = onDeleteCard,
                onStartStudy = onStartStudy,
                onDismissError = onDismissError
            )
        }

        uiState.currentScreen == FlashMindScreen.ESTUDIO && studySession != null -> {
            EstudioScreen(
                session = studySession,
                onRevealAnswer = onRevealAnswer,
                onAnswerCard = onAnswerCard,
                onBackClick = onNavigateBack
            )
        }

        uiState.currentScreen == FlashMindScreen.RESULTADOS && studySession != null -> {
            ResultadosScreen(
                session = studySession,
                onRepeatClick = onRepeatStudy,
                onBackToDecksClick = onGoToDecks
            )
        }

        else -> {
            MazosScreen(
                decks = uiState.decks,
                isLoading = uiState.isLoading,
                errorMessage = uiState.errorMessage,
                onDeckClick = onDeckClick,
                onCreateDeck = onCreateDeck,
                onDeleteDeck = onDeleteDeck,
                onDismissError = onDismissError
            )
        }
    }
}
