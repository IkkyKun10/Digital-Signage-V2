package com.sentuh.dsv2.presenter.ui.component.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.sentuh.dsv2.R

/**
 * @author riezky maisyar
 */

@Composable
fun ChangeTemplateDialog(
    modifier: Modifier = Modifier,
    onDismissDialog: () -> Unit,
    onDialogSearchTemplateClick: () -> Unit,
    onFromFlashDiskClick: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismissDialog
    ) {
        Box(
            modifier = modifier
                .clip(MaterialTheme.shapes.medium)
                .fillMaxWidth()
                .fillMaxHeight(0.5f)
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = onDialogSearchTemplateClick,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .widthIn(240.dp)
                ) {
                    Text(
                        text = stringResource(R.string.change_template_from_server),
                        fontSize = 12.sp
                    )
                }
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onFromFlashDiskClick,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .widthIn(240.dp)
                ) {
                    Text(
                        text = stringResource(R.string.change_template_from_flash_disk),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun ChangeTemplateDialogPrev() {
    MaterialTheme {
        ChangeTemplateDialog(
            onDismissDialog = {},
            onDialogSearchTemplateClick = {},
            onFromFlashDiskClick = {},
        )
    }
}