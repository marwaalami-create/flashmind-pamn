package com.pamn.flashmind.data

import com.pamn.flashmind.model.Deck
import com.pamn.flashmind.model.Flashcard
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Implementación del repositorio respaldada por SQLite y corrutinas en Dispatchers.IO.
 */
class SqliteFlashMindRepository(
    private val dbHelper: FlashMindDbHelper,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : FlashMindRepository {

    private val mutex = Mutex()
    private val _decks = MutableStateFlow<List<Deck>>(emptyList())
    override val decks: StateFlow<List<Deck>> = _decks.asStateFlow()

    override suspend fun loadDecks() {
        withContext(ioDispatcher) {
            mutex.withLock {
                _decks.value = dbHelper.getAllDecks()
            }
        }
    }

    override suspend fun createDeck(title: String, description: String): Long =
        withContext(ioDispatcher) {
            mutex.withLock {
                val deckId = dbHelper.insertDeck(title, description)
                _decks.value = dbHelper.getAllDecks()
                deckId
            }
        }

    override suspend fun deleteDeck(deckId: Long) {
        withContext(ioDispatcher) {
            mutex.withLock {
                dbHelper.deleteDeck(deckId)
                _decks.value = dbHelper.getAllDecks()
            }
        }
    }

    override suspend fun getCardsByDeck(deckId: Long): List<Flashcard> =
        withContext(ioDispatcher) {
            mutex.withLock {
                dbHelper.getCardsByDeck(deckId)
            }
        }

    override suspend fun addCard(deckId: Long, question: String, answer: String): Long =
        withContext(ioDispatcher) {
            mutex.withLock {
                val cardId = dbHelper.insertCard(deckId, question, answer)
                _decks.value = dbHelper.getAllDecks()
                cardId
            }
        }

    override suspend fun deleteCard(cardId: Long) {
        withContext(ioDispatcher) {
            mutex.withLock {
                dbHelper.deleteCard(cardId)
                _decks.value = dbHelper.getAllDecks()
            }
        }
    }
}
