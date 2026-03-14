package com.interview.baseapp.domain.model

/**
 * Domain model — this is what the UI layer works with.
 * Completely independent from API/DB shape.
 * TODO: Rename and update fields for your task.
 */
data class Item(
    val id: Int,
    val title: String,
    val description: String,
    val imageUrl: String? = null
)
