package com.pamn.flashmind.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.pamn.flashmind.model.Deck
import com.pamn.flashmind.model.Flashcard

/**
 * Gestor de base de datos local SQLite para mazos y tarjetas de FlashMind.
 */
class FlashMindDbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_DECKS (
                $COL_DECK_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_DECK_TITLE TEXT NOT NULL,
                $COL_DECK_DESCRIPTION TEXT NOT NULL,
                $COL_DECK_CREATED_AT INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_FLASHCARDS (
                $COL_CARD_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CARD_DECK_ID INTEGER NOT NULL,
                $COL_CARD_QUESTION TEXT NOT NULL,
                $COL_CARD_ANSWER TEXT NOT NULL,
                FOREIGN KEY ($COL_CARD_DECK_ID) REFERENCES $TABLE_DECKS($COL_DECK_ID) ON DELETE CASCADE
            )
            """.trimIndent()
        )

        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FLASHCARDS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_DECKS")
        onCreate(db)
    }

    /**
     * Consulta todos los mazos junto con su contador de tarjetas.
     */
    fun getAllDecks(): List<Deck> {
        val result = mutableListOf<Deck>()
        val query = """
            SELECT d.$COL_DECK_ID, d.$COL_DECK_TITLE, d.$COL_DECK_DESCRIPTION, d.$COL_DECK_CREATED_AT,
                   COUNT(f.$COL_CARD_ID) AS card_count
            FROM $TABLE_DECKS d
            LEFT JOIN $TABLE_FLASHCARDS f ON d.$COL_DECK_ID = f.$COL_CARD_DECK_ID
            GROUP BY d.$COL_DECK_ID, d.$COL_DECK_TITLE, d.$COL_DECK_DESCRIPTION, d.$COL_DECK_CREATED_AT
            ORDER BY d.$COL_DECK_CREATED_AT DESC, d.$COL_DECK_ID DESC
        """.trimIndent()

        readableDatabase.rawQuery(query, null).use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(COL_DECK_ID)
            val titleIdx = cursor.getColumnIndexOrThrow(COL_DECK_TITLE)
            val descIdx = cursor.getColumnIndexOrThrow(COL_DECK_DESCRIPTION)
            val createdIdx = cursor.getColumnIndexOrThrow(COL_DECK_CREATED_AT)
            val countIdx = cursor.getColumnIndexOrThrow("card_count")

            while (cursor.moveToNext()) {
                result.add(
                    Deck(
                        id = cursor.getLong(idIdx),
                        title = cursor.getString(titleIdx),
                        description = cursor.getString(descIdx),
                        cardCount = cursor.getInt(countIdx),
                        createdAt = cursor.getLong(createdIdx)
                    )
                )
            }
        }
        return result
    }

    /**
     * Inserta un nuevo mazo y devuelve su identificador generado.
     */
    fun insertDeck(title: String, description: String): Long {
        val values = ContentValues().apply {
            put(COL_DECK_TITLE, title.trim())
            put(COL_DECK_DESCRIPTION, description.trim())
            put(COL_DECK_CREATED_AT, System.currentTimeMillis())
        }
        return writableDatabase.insertOrThrow(TABLE_DECKS, null, values)
    }

    /**
     * Elimina un mazo (sus tarjetas se borran en cascada por la clave foránea).
     */
    fun deleteDeck(deckId: Long) {
        writableDatabase.delete(
            TABLE_DECKS,
            "$COL_DECK_ID = ?",
            arrayOf(deckId.toString())
        )
    }

    /**
     * Obtiene las tarjetas pertenecientes a un mazo concreto.
     */
    fun getCardsByDeck(deckId: Long): List<Flashcard> {
        val result = mutableListOf<Flashcard>()
        readableDatabase.query(
            TABLE_FLASHCARDS,
            arrayOf(COL_CARD_ID, COL_CARD_DECK_ID, COL_CARD_QUESTION, COL_CARD_ANSWER),
            "$COL_CARD_DECK_ID = ?",
            arrayOf(deckId.toString()),
            null,
            null,
            "$COL_CARD_ID ASC"
        ).use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(COL_CARD_ID)
            val deckIdIdx = cursor.getColumnIndexOrThrow(COL_CARD_DECK_ID)
            val questionIdx = cursor.getColumnIndexOrThrow(COL_CARD_QUESTION)
            val answerIdx = cursor.getColumnIndexOrThrow(COL_CARD_ANSWER)

            while (cursor.moveToNext()) {
                result.add(
                    Flashcard(
                        id = cursor.getLong(idIdx),
                        deckId = cursor.getLong(deckIdIdx),
                        question = cursor.getString(questionIdx),
                        answer = cursor.getString(answerIdx)
                    )
                )
            }
        }
        return result
    }

    /**
     * Inserta una nueva tarjeta dentro de un mazo.
     */
    fun insertCard(deckId: Long, question: String, answer: String): Long {
        val values = ContentValues().apply {
            put(COL_CARD_DECK_ID, deckId)
            put(COL_CARD_QUESTION, question.trim())
            put(COL_CARD_ANSWER, answer.trim())
        }
        return writableDatabase.insertOrThrow(TABLE_FLASHCARDS, null, values)
    }

    /**
     * Elimina una tarjeta por su identificador.
     */
    fun deleteCard(cardId: Long) {
        writableDatabase.delete(
            TABLE_FLASHCARDS,
            "$COL_CARD_ID = ?",
            arrayOf(cardId.toString())
        )
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        val now = System.currentTimeMillis()
        val initialDecks = listOf(
            Triple(
                "Kotlin y Android",
                "Conceptos clave de PAMN y Jetpack Compose",
                listOf(
                    "¿Qué es Jetpack Compose?" to
                        "Un toolkit declarativo moderno para construir interfaces de usuario en Android.",
                    "¿Qué función cumple el ViewModel en MVVM?" to
                        "Mantiene el estado de la interfaz y coordina las acciones sin depender directamente de la vista.",
                    "¿Para qué se usa Dispatchers.IO en corrutinas?" to
                        "Para ejecutar operaciones de entrada y salida, como base de datos, sin bloquear el hilo principal.",
                    "¿Qué ventaja aporta StateFlow?" to
                        "Expone un flujo observable de estado que actualiza automáticamente la UI al cambiar."
                )
            ),
            Triple(
                "Vocabulario Inglés",
                "Términos frecuentes de uso diario y técnico",
                listOf(
                    "To achieve" to "Lograr / alcanzar",
                    "Reliable" to "Fiable / de confianza",
                    "Challenge" to "Reto / desafío",
                    "Feedback" to "Retroalimentación / comentarios"
                )
            ),
            Triple(
                "Capitales de Europa",
                "Repaso rápido de geografía",
                listOf(
                    "¿Cuál es la capital de Islandia?" to "Reikiavik",
                    "¿Cuál es la capital de Croacia?" to "Zagreb",
                    "¿Cuál es la capital de Polonia?" to "Varsovia",
                    "¿Cuál es la capital de Suiza?" to "Berna"
                )
            )
        )

        db.beginTransaction()
        try {
            initialDecks.forEachIndexed { index, (title, description, cards) ->
                val deckValues = ContentValues().apply {
                    put(COL_DECK_TITLE, title)
                    put(COL_DECK_DESCRIPTION, description)
                    put(COL_DECK_CREATED_AT, now - index * 1000L)
                }
                val deckId = db.insertOrThrow(TABLE_DECKS, null, deckValues)
                cards.forEach { (question, answer) ->
                    val cardValues = ContentValues().apply {
                        put(COL_CARD_DECK_ID, deckId)
                        put(COL_CARD_QUESTION, question)
                        put(COL_CARD_ANSWER, answer)
                    }
                    db.insertOrThrow(TABLE_FLASHCARDS, null, cardValues)
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    companion object {
        const val DATABASE_NAME = "flashmind.db"
        const val DATABASE_VERSION = 1

        private const val TABLE_DECKS = "decks"
        private const val COL_DECK_ID = "id"
        private const val COL_DECK_TITLE = "title"
        private const val COL_DECK_DESCRIPTION = "description"
        private const val COL_DECK_CREATED_AT = "created_at"

        private const val TABLE_FLASHCARDS = "flashcards"
        private const val COL_CARD_ID = "id"
        private const val COL_CARD_DECK_ID = "deck_id"
        private const val COL_CARD_QUESTION = "question"
        private const val COL_CARD_ANSWER = "answer"
    }
}
