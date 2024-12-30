package com.sentuh.dsv2.data.utils

import androidx.compose.runtime.Composable

/**
 * @author riezky maisyar
 */

@Composable
fun <T, U> Resource<T, U>.OnSuccess(block: @Composable (T?) -> Unit) {
    when (val state = this) {
        is Resource.Success -> block.invoke(state.data)
        else -> Unit
    }
}

@Composable
fun <T, U> Resource<T, U>.OnError(block: @Composable (ErrorType, String?) -> Unit) {
    when (val state = this) {
        is Resource.Error -> block.invoke(state.statusCode, state.message)
        else -> Unit
    }
}

@Composable
fun <T, U> Resource<T, U>.OnLoading(block: @Composable () -> Unit) {
    when (this) {
        is Resource.Loading -> block.invoke()
        else -> Unit
    }
}