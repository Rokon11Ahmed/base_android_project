package com.interview.baseapp.presentation.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe navigation destinations using Kotlin Serialization.
 * TODO: Add/modify routes for your interview task.
 */
sealed interface Route {

    @Serializable
    data object Home : Route

    @Serializable
    data class Details(val itemId: Int) : Route
}
