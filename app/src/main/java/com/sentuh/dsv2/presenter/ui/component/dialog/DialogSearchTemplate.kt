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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sentuh.dsv2.domain.model.DataSearchTemplateDomain
import com.sentuh.dsv2.presenter.ui.component.item.InputTextOutline
import com.sentuh.dsv2.presenter.ui.event.HomeEvent
import com.sentuh.dsv2.presenter.ui.state.MainState
import com.sentuh.dsv2.presenter.ui.theme.DSV2Theme
import com.sentuh.dsv2.presenter.utils.InputFieldType

/**
 * @author riezky maisyar
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogSearchTemplate(
    modifier: Modifier = Modifier,
    state: MainState,
    sheetState: SheetState,
    onEvent: (HomeEvent) -> Unit,
    onItemClick: (DataSearchTemplateDomain) -> Unit,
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
                    text = "Search Template",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    textAlign = TextAlign.Center,
                )
            }
            item {
                // Add search input field here
                InputTextOutline(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    onEvent = onEvent,
                    state = state,
                    label = "Search Template",
                    inputType = InputFieldType.SEARCH
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp)) // Add some space after the input field
            }

            items(
                state.listTemplate,
                key = { it.id ?: 0 } // Assuming DataSearchTemplateDomain has an 'id' property
            ) { template ->
                // Display each template item
                ItemSearch(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    template = template,
                    onClick = onItemClick
                )
            }
        }
    }
}

@Composable
fun ItemSearch(
    modifier: Modifier = Modifier,
    template: DataSearchTemplateDomain,
    onClick: (DataSearchTemplateDomain) -> Unit = { /* Default no-op click handler */ }
) {
    Column(
        modifier = modifier
            .clickable {
                onClick(template)
            }
    ) {
        Text(
            text = template.name ?: "Unknown Template",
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
fun DialogSearchTemplatePrev() {
    DSV2Theme {
        DialogSearchTemplate(
            state = MainState(
                listTemplate = listOf(
                    DataSearchTemplateDomain(id = 1, name = "Template 1"),
                    DataSearchTemplateDomain(id = 2, name = "Template 2"),
                    DataSearchTemplateDomain(id = 3, name = "Template 3")
                )
            ),
            onEvent = {},
            sheetState = rememberModalBottomSheetState(),
            onDismissDialog = {},
            onItemClick = {}
        )
    }
}