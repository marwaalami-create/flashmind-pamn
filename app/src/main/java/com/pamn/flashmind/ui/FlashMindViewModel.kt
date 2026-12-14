package com.pamn.flashmind.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pamn.flashmind.data.FlashMindRepository
import com.pamn.flashmind.model.FlashMindValidator
import com.pamn.flashmind.model.StudySessionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel principal que gestiona la navegación, mazos, tarjetas y sesiones de estudio.
 */
class FlashMindViewModel(
    private val repository: FlashMindRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FlashMindUiState())
    val uiState: StateFlow<FlashMindUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.decks.collect { deckList ->
                _uiState.update { it.copy(decks = deckList) }
            }
        }
        loadInitialDecks()
    }

    private fun loadInitialDecks() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                repository.loadDecks()
                _uiState.update { it.copy(isLoading = false) }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "No se pudieron cargar los mazos locales."
                    )
                }
            }
        }
    }

    /**
     * Valida y crea un nuevo mazo en SQLite.
     */
    fun createDeck(title: String, description: String): Boolean {
        val error = FlashMindValidator.validateDeckTitle(title)
        if (error != null) {
            _uiState.update { it.copy(errorMessage = error) }
            return false
        }

        viewModelScope.launch {
            try {
                repository.createDeck(title.trim(), description.trim())
                _uiState.update { it.copy(errorMessage = null) }
            } catch (_: Exception) {
                _uiState.update { it.copy(errorMessage = "Error al guardar el mazo.") }
            }
        }
        return true
    }

    /**
     * Elimina un mazo y sus tarjetas asociadas.
     */
    fun deleteDeck(deckId: Long) {
        viewModelScope.launch {
            try {
                repository.deleteDeck(deckId)
                _uiState.update { state ->
                    if (state.selectedDeckId == deckId) {
                        state.copy(
                            currentScreen = FlashMindScreen.MAZOS,
                            selectedDeckId = null,
                            selectedDeckCards = emptyList(),
                            studySession = null
                        )
                    } else {
                        state
                    }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(errorMessage = "Error al eliminar el mazo.") }
            }
        }
    }

    /**
     * Abre la vista de detalle de un mazo cargando sus tarjetas.
     */
    fun openDeck(deckId: Long) {
        _uiState.update {
            it.copy(
                currentScreen = FlashMindScreen.DETALLE_MAZO,
                selectedDeckId = deckId,
                selectedDeckCards = emptyList(),
                errorMessage = null
            )
        }
        viewModelScope.launch {
            try {
                val cards = repository.getCardsByDeck(deckId)
                _uiState.update { it.copy(selectedDeckCards = cards) }
            } catch (_: Exception) {
                _uiState.update { it.copy(errorMessage = "No se pudieron cargar las tarjetas.") }
            }
        }
    }

    /**
     * Valida y añade una nueva tarjeta al mazo seleccionado.
     */
    fun addCard(question: String, answer: String): Boolean {
        val deckId = _uiState.value.selectedDeckId ?: return false
        val error = FlashMindValidator.validateCard(question, answer)
        if (error != null) {
            _uiState.update { it.copy(errorMessage = error) }
            return false
        }

        viewModelScope.launch {
            try {
                repository.addCard(deckId, question.trim(), answer.trim())
                val updatedCards = repository.getCardsByDeck(deckId)
                _uiState.update {
                    it.copy(selectedDeckCards = updatedCards, errorMessage = null)
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(errorMessage = "Error al guardar la tarjeta.") }
            }
        }
        return true
    }

    /**
     * Elimina una tarjeta del mazo actual.
     */
    fun deleteCard(cardId: Long) {
        val deckId = _uiState.value.selectedDeckId ?: return
        viewModelScope.launch {
            try {
                repository.deleteCard(cardId)
                val updatedCards = repository.getCardsByDeck(deckId)
                _uiState.update { it.copy(selectedDeckCards = updatedCards) }
            } catch (_: Exception) {
                _uiState.update { it.copy(errorMessage = "Error al eliminar la tarjeta.") }
            }
        }
    }

    /**
     * Inicia la sesión de estudio si el mazo contiene al menos una tarjeta.
     */
    fun startStudy() {
        val state = _uiState.value
        val deck = state.selectedDeck ?: return
        val cards = state.selectedDeckCards
        val error = FlashMindValidator.validateStudyStart(cards)
        if (error != null) {
            _uiState.update { it.copy(errorMessage = error) }
            return
        }

        _uiState.update {
            it.copy(
                currentScreen = FlashMindScreen.ESTUDIO,
                studySession = StudySessionState(
                    deckId = deck.id,
                    deckTitle = deck.title,
                    cards = cards
                ),
                errorMessage = null
            )
        }
    }

    /**
     * Revela la respuesta de la tarjeta actual durante la sesión de estudio.
     */
    fun revealAnswer() {
        _uiState.update { state ->
            val session = state.studySession ?: return@update state
            state.copy(studySession = session.revealAnswer())
        }
    }

    /**
     * Registra la autoevaluación del usuario y avanza o finaliza la sesión.
     */
    fun answerCurrentCard(known: Boolean) {
        _uiState.update { state ->
            val session = state.studySession ?: return@update state
            val updated = session.answerCurrentCard(known)
            val nextScreen = if (updated.isFinished) {
                FlashMindScreen.RESULTADOS
            } else {
                FlashMindScreen.ESTUDIO
            }
            state.copy(
                currentScreen = nextScreen,
                studySession = updated
            )
        }
    }

    /**
     * Reinicia el estudio del mismo mazo desde la primera tarjeta.
     */
    fun repeatStudy() {
        _uiState.update { state ->
            val session = state.studySession ?: return@update state
            state.copy(
                currentScreen = FlashMindScreen.ESTUDIO,
                studySession = session.restart()
            )
        }
    }

    /**
     * Retrocede de forma coherente según la pantalla activa.
     */
    fun navigateBack() {
        _uiState.update { state ->
            when (state.currentScreen) {
                FlashMindScreen.MAZOS -> state
                FlashMindScreen.DETALLE_MAZO -> state.copy(
                    currentScreen = FlashMindScreen.MAZOS,
                    selectedDeckId = null,
                    selectedDeckCards = emptyList(),
                    errorMessage = null
                )
                FlashMindScreen.ESTUDIO -> state.copy(
                    currentScreen = FlashMindScreen.DETALLE_MAZO,
                    studySession = null,
                    errorMessage = null
                )
                FlashMindScreen.RESULTADOS -> state.copy(
                    currentScreen = FlashMindScreen.MAZOS,
                    selectedDeckId = null,
                    selectedDeckCards = emptyList(),
                    studySession = null,
                    errorMessage = null
                )
            }
        }
    }

    /**
     * Vuelve directamente a la lista de mazos.
     */
    fun goToDecks() {
        _uiState.update {
            it.copy(
                currentScreen = FlashMindScreen.MAZOS,
                selectedDeckId = null,
                selectedDeckCards = emptyList(),
                studySession = null,
                errorMessage = null
            )
        }
    }

    /**
     * Limpia el mensaje de error tras mostrarse al usuario.
     */
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    companion object {
        fun factory(repository: FlashMindRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(FlashMindViewModel::class.java)) {
                        return FlashMindViewModel(repository) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
                }
            }
    }
}
