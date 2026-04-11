package com.markeskander.teamsync.presentation.common.state

sealed class UiEvent {
    object Retry : UiEvent()
    object ClearError : UiEvent()
}