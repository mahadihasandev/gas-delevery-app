package com.gasdelivery.app.core.common.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gasdelivery.app.core.common.result.AppError
import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.core.common.result.fold
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Base Unidirectional Data Flow (UDF) ViewModel.
 * Centralizes state management, one-off effect delivery, and safe coroutine execution
 * so feature ViewModels stay focused purely on domain logic.
 */
abstract class BaseViewModel<S : UiState, E : UiEvent, F : UiEffect>(
    initialState: S
) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState)
    val uiState: StateFlow<S> = _uiState.asStateFlow()

    private val _effects = Channel<F>(Channel.BUFFERED)
    val effects: Flow<F> = _effects.receiveAsFlow()

    protected val currentState: S
        get() = _uiState.value

    abstract fun onEvent(event: E)

    protected fun updateState(reducer: S.() -> S) {
        _uiState.update(reducer)
    }

    protected fun sendEffect(effect: F) {
        viewModelScope.launch {
            _effects.send(effect)
        }
    }

    protected fun launchSafe(
        onError: (AppError) -> Unit = {},
        block: suspend () -> Unit
    ): Job {
        val handler = CoroutineExceptionHandler { _, throwable ->
            onError(AppError.Unknown(message = throwable.message, cause = throwable))
        }
        return viewModelScope.launch(handler) {
            block()
        }
    }

    protected fun <T> executeResult(
        call: suspend () -> AppResult<T>,
        onStart: () -> Unit = {},
        onSuccess: (T) -> Unit,
        onError: (AppError) -> Unit
    ): Job = launchSafe(onError = onError) {
        onStart()
        call().fold(
            onSuccess = onSuccess,
            onError = onError
        )
    }
}
