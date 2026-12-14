package com.pamn.flashmind.model

/**
 * Representa una tarjeta individual (pregunta y respuesta) asociada a un mazo.
 */
data class Flashcard(
    val id: Long = 0L,
    val deckId: Long,
    val question: String,
    val answer: String
)
