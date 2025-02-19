package com.sentuh.dsv2.presenter.ui.component.dialog

import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
                .size(50.dp),
        )
    }
}