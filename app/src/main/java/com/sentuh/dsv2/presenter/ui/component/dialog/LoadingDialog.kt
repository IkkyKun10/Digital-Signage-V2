package com.sentuh.dsv2.presenter.ui.component.dialog

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog

/**
 * @author riezky maisyar
 */

@Composable
fun LoadingDialog(
    modifier: Modifier = Modifier
) {
    Dialog(onDismissRequest = {}) {
        CircularProgressIndicator(
            modifier = modifier
        )
    }
}