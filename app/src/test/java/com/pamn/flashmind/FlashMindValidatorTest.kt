package com.pamn.flashmind

import com.pamn.flashmind.model.FlashMindValidator
import com.pamn.flashmind.model.Flashcard
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FlashMindValidatorTest {

    @Test
    fun validateDeckTitle_blankOrSpaces_returnsError() {
        assertNotNull(FlashMindValidator.validateDeckTitle(""))
        assertNotNull(FlashMindValidator.validateDeckTitle("   "))
    }

    @Test
    fun validateDeckTitle_validTitle_returnsNull() {
        assertNull(FlashMindValidator.validateDeckTitle("Kotlin y Android"))
    }

    @Test
    fun validateCard_emptyQuestionOrAnswer_returnsError() {
        assertNotNull(FlashMindValidator.validateCard("", "Respuesta"))
        assertNotNull(FlashMindValidator.validateCard("Pregunta", "   "))
        assertNotNull(FlashMindValidator.validateCard("", ""))
    }

    @Test
    fun validateCard_validFields_returnsNull() {
        assertNull(FlashMindValidator.validateCard("¿Qué es MVVM?", "Patrón de arquitectura"))
    }

    @Test
    fun validateStudyStart_emptyList_returnsError() {
        assertNotNull(FlashMindValidator.validateStudyStart(emptyList()))
    }

    @Test
    fun validateStudyStart_nonEmptyList_returnsNull() {
        val cards = listOf(Flashcard(id = 1L, deckId = 1L, question = "Q", answer = "A"))
        assertNull(FlashMindValidator.validateStudyStart(cards))
    }
}
