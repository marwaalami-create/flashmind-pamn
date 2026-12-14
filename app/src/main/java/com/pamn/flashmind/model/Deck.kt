package com.pamn.flashmind.model

/**
 * Representa un mazo temático de tarjetas de estudio.
 */
data class Deck(
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val cardCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
