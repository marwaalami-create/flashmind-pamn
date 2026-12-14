package com.pamn.flashmind.ui

import com.pamn.flashmind.model.Deck
import com.pamn.flashmind.model.Flashcard
import com.pamn.flashmind.model.StudySessionState

/**
 * Pantallas principales de la aplicación FlashMind.
 */
enum class FlashMindScreen {
    MAZOS,
    DETALLE_MAZO,
    ESTUDIO,
    RESULTADOS
}

/**
 * Estado único observable de la interfaz (patrón UDF / MVVM).
 */
data class FlashMindUiState(
    val currentScreen: FlashMindScreen = FlashMindScreen.MAZOS,
    val decks: List<Deck> = emptyList(),
    val selectedDeckId: Long? = null,
    val selectedDeckCards: List<Flashcard> = emptyList(),
    val studySession: StudySessionState? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    val selectedDeck: Deck?
        get() = decks.firstOrNull { it.id == selectedDeckId }
}
