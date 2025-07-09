package com.sentuh.dsv2.presenter.ui.component.dialog

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog

/**
 * @author riezky maisyar
 */

@Composable
fun LoadingWithIndicator(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val textProgress = remember(progress) {
        (progress * 100).toInt().toString()
    }
    Dialog(onDismissRequest = {}) {
        Column {
            CircularProgressIndicator(
                progress = {
                    progress
                },
                modifier = modifier
            )
            Text(
                text = "$textProgress%",
                modifier = modifier
            )
        }
    }
}