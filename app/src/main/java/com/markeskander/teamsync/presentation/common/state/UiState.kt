package com.markeskander.teamsync.presentation.common.state


data class UiState<T>(
    val isLoading: Boolean = false,
    val data: T? = null,
    val error: String? = null
) {
    val hasError: Boolean get() = error != null
    val hasData: Boolean get() = data != null
    val isEmpty: Boolean get() = !hasData && !isLoading
}

