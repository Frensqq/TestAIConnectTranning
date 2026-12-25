package com.example.testaiconnecttranning.presentation.state

data class State (
    val isLoading: Boolean = false,
    val message: String = "",
    val text: String = "",
)