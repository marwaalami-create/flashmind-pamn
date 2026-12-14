package com.pamn.flashmind.model

/**
 * Reglas puras de validación para formularios y precondiciones de estudio.
 */
object FlashMindValidator {

    /**
     * Devuelve un mensaje de error si el título del mazo está vacío, o null si es válido.
     */
    fun validateDeckTitle(title: String): String? =
        if (title.isBlank()) "El nombre del mazo no puede estar vacío." else null

    /**
     * Devuelve un mensaje de error si falta la pregunta o la respuesta, o null si es válido.
     */
    fun validateCard(question: String, answer: String): String? =
        if (question.isBlank() || answer.isBlank()) {
            "La pregunta y la respuesta son obligatorias."
        } else {
            null
        }

    /**
     * Devuelve un mensaje de error si se intenta estudiar un mazo sin tarjetas, o null si es válido.
     */
    fun validateStudyStart(cards: List<Flashcard>): String? =
        if (cards.isEmpty()) {
            "Añade al menos una tarjeta antes de estudiar este mazo."
        } else {
            null
        }
}
