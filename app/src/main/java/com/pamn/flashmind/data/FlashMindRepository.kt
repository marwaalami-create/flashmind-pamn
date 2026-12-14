package com.pamn.flashmind.data

import com.pamn.flashmind.model.Deck
import com.pamn.flashmind.model.Flashcard
import kotlinx.coroutines.flow.StateFlow

/**
 * Contrato de acceso a datos para los mazos y tarjetas de FlashMind.
 */
interface FlashMindRepository {
    val decks: StateFlow<List<Deck>>

    suspend fun loadDecks()

    suspend fun createDeck(title: String, description: String): Long

    suspend fun deleteDeck(deckId: Long)

    suspend fun getCardsByDeck(deckId: Long): List<Flashcard>

    suspend fun addCard(deckId: Long, question: String, answer: String): Long

    suspend fun deleteCard(cardId: Long)
}
