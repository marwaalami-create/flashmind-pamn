package com.pamn.flashmind

import com.pamn.flashmind.model.Flashcard
import com.pamn.flashmind.model.StudySessionState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudySessionStateTest {

    private val sampleCards = listOf(
        Flashcard(id = 1L, deckId = 10L, question = "P1", answer = "R1"),
        Flashcard(id = 2L, deckId = 10L, question = "P2", answer = "R2"),
        Flashcard(id = 3L, deckId = 10L, question = "P3", answer = "R3"),
        Flashcard(id = 4L, deckId = 10L, question = "P4", answer = "R4")
    )

    @Test
    fun initialState_showsFirstCardAndHidesAnswer() {
        val state = StudySessionState(
            deckId = 10L,
            deckTitle = "Kotlin",
            cards = sampleCards
        )

        assertEquals(0, state.currentIndex)
        assertEquals("P1", state.currentCard?.question)
        assertFalse(state.isAnswerVisible)
        assertFalse(state.isFinished)
        assertEquals(4, state.totalCards)
    }

    @Test
    fun revealAnswer_makesAnswerVisibleWithoutAdvancing() {
        val state = StudySessionState(
            deckId = 10L,
            deckTitle = "Kotlin",
            cards = sampleCards
        ).revealAnswer()

        assertTrue(state.isAnswerVisible)
        assertEquals(0, state.currentIndex)
        assertEquals("P1", state.currentCard?.question)
    }

    @Test
    fun answerCurrentCard_updatesCountsAndResetsVisibility() {
        val afterFirst = StudySessionState(
            deckId = 10L,
            deckTitle = "Kotlin",
            cards = sampleCards
        )
            .revealAnswer()
            .answerCurrentCard(known = true)

        assertEquals(1, afterFirst.currentIndex)
        assertEquals(1, afterFirst.knownCount)
        assertEquals(0, afterFirst.unknownCount)
        assertFalse(afterFirst.isAnswerVisible)
        assertEquals("P2", afterFirst.currentCard?.question)

        val afterSecond = afterFirst.revealAnswer().answerCurrentCard(known = false)
        assertEquals(2, afterSecond.currentIndex)
        assertEquals(1, afterSecond.knownCount)
        assertEquals(1, afterSecond.unknownCount)
        assertFalse(afterSecond.isAnswerVisible)
    }

    @Test
    fun completingAllCards_marksFinishedAndCalculatesAccuracy() {
        val finished = StudySessionState(
            deckId = 10L,
            deckTitle = "Kotlin",
            cards = sampleCards
        )
            .answerCurrentCard(known = true)
            .answerCurrentCard(known = true)
            .answerCurrentCard(known = false)
            .answerCurrentCard(known = true)

        assertTrue(finished.isFinished)
        assertNull(finished.currentCard)
        assertEquals(3, finished.knownCount)
        assertEquals(1, finished.unknownCount)
        assertEquals(75, finished.accuracyPercent)
    }

    @Test
    fun answerCurrentCard_whenAlreadyFinished_ignoresExtraCalls() {
        val finished = StudySessionState(
            deckId = 10L,
            deckTitle = "Kotlin",
            cards = listOf(sampleCards.first())
        ).answerCurrentCard(known = true)

        val afterExtra = finished.answerCurrentCard(known = false)

        assertEquals(finished, afterExtra)
        assertEquals(1, afterExtra.knownCount)
        assertEquals(0, afterExtra.unknownCount)
    }

    @Test
    fun restart_resetsProgressAndPreservesDeckAndCards() {
        val restarted = StudySessionState(
            deckId = 10L,
            deckTitle = "Kotlin",
            cards = sampleCards
        )
            .answerCurrentCard(known = true)
            .answerCurrentCard(known = false)
            .restart()

        assertEquals(0, restarted.currentIndex)
        assertEquals(0, restarted.knownCount)
        assertEquals(0, restarted.unknownCount)
        assertFalse(restarted.isAnswerVisible)
        assertFalse(restarted.isFinished)
        assertEquals(10L, restarted.deckId)
        assertEquals("Kotlin", restarted.deckTitle)
        assertEquals(4, restarted.totalCards)
    }

    @Test
    fun accuracyPercent_withEmptyCards_returnsZero() {
        val emptyState = StudySessionState(
            deckId = 10L,
            deckTitle = "Vacío",
            cards = emptyList()
        )

        assertEquals(0, emptyState.accuracyPercent)
        assertFalse(emptyState.isFinished)
        assertNull(emptyState.currentCard)
    }
}
