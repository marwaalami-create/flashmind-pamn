package com.pamn.flashmind.model

/**
 * Estado inmutable de una sesión de estudio activa o finalizada.
 */
data class StudySessionState(
    val deckId: Long,
    val deckTitle: String,
    val cards: List<Flashcard>,
    val currentIndex: Int = 0,
    val isAnswerVisible: Boolean = false,
    val knownCount: Int = 0,
    val unknownCount: Int = 0
) {
    val totalCards: Int
        get() = cards.size

    val currentCard: Flashcard?
        get() = cards.getOrNull(currentIndex)

    val isFinished: Boolean
        get() = cards.isNotEmpty() && currentIndex >= cards.size

    val accuracyPercent: Int
        get() = if (cards.isEmpty()) 0 else (knownCount * 100) / cards.size

    /**
     * Devuelve una copia con la respuesta visible.
     */
    fun revealAnswer(): StudySessionState = copy(isAnswerVisible = true)

    /**
     * Registra la autoevaluación de la tarjeta actual y avanza a la siguiente.
     */
    fun answerCurrentCard(known: Boolean): StudySessionState {
        if (isFinished || currentCard == null) return this
        return copy(
            currentIndex = currentIndex + 1,
            isAnswerVisible = false,
            knownCount = if (known) knownCount + 1 else knownCount,
            unknownCount = if (known) unknownCount else unknownCount + 1
        )
    }

    /**
     * Reinicia el progreso de la sesión manteniendo el mismo mazo y sus tarjetas.
     */
    fun restart(): StudySessionState = copy(
        currentIndex = 0,
        isAnswerVisible = false,
        knownCount = 0,
        unknownCount = 0
    )
}
