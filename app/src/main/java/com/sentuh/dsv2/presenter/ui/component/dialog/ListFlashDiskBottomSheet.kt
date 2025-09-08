package com.sentuh.dsv2.presenter.ui.component.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sentuh.dsv2.R
import com.sentuh.dsv2.presenter.ui.event.HomeEvent
import com.sentuh.dsv2.presenter.ui.state.HomeState
import com.sentuh.dsv2.presenter.ui.theme.DSV2Theme
import me.jahnen.libaums.core.fs.UsbFile

/**
 * @author riezky maisyar
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListFlashDiskBottomSheet(
    modifier: Modifier = Modifier,
    state: HomeState,
    sheetState: SheetState,
    onEvent: (HomeEvent) -> Unit,
    onItemClick: (String) -> Unit,
    onDismissDialog: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismissDialog,
        sheetState = sheetState,
        modifier = modifier
            .fillMaxWidth(),
    ) {
        LazyColumn(
            modifier = modifier
                .background(Color.White)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.daftar_file_flash_disk),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    textAlign = TextAlign.Center,
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp)) // Add some space after the input field
            }

            item {
                when {
                    state.isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentSize(Alignment.Center)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Loading...",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                                .align(Alignment.CenterHorizontally),
                            textAlign = TextAlign.Center,
                        )
                    }

                    state.sthxFiles.isEmpty() -> {
                        Text(
                            text = "Tidak ada file ditemukan",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                                .align(Alignment.CenterHorizontally),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            items(
                state.sthxFiles,
                key = { it.name }
            ) { file ->
                // Display each template item
                ItemFlashDiskData(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    file = file,
                    onClick = { file ->
                        onEvent(HomeEvent.OnActionCopyFileToExternalStorage(file))
                        onItemClick(file.name)
                    }
                )
            }
        }
    }
}

@Composable
fun ItemFlashDiskData(
    modifier: Modifier = Modifier,
    file: UsbFile,
    onClick: (UsbFile) -> Unit = { /* Default no-op click handler */ }
) {
    Column(
        modifier = modifier
            .clickable {
                onClick(file)
            }
    ) {
        Text(
            text = file.name,
            style = MaterialTheme.typography.bodyMedium,
            modifier = modifier
                .fillMaxWidth()
                .padding(8.dp)
        )
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.38f),
            thickness = 1.dp,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun ListFlashDiskBottomSheetPrev() {
    DSV2Theme {

    }
}