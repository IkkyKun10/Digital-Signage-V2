package com.sentuh.dsv2.presenter.ui.component.item

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.sentuh.dsv2.presenter.ui.event.HomeEvent
import com.sentuh.dsv2.presenter.ui.state.MainState
import com.sentuh.dsv2.presenter.utils.InputFieldType

/**
 * @author riezky maisyar
 */

@Composable
fun InputTextOutline(
    modifier: Modifier = Modifier,
    onEvent: (HomeEvent) -> Unit,
    state: MainState,
    label: String = "Search",
    inputType: InputFieldType = InputFieldType.SEARCH,
    singleLine: Boolean = true,
) {
    var isPasswordVisible by remember {
        mutableStateOf(false)
    }
    OutlinedTextField(
        value = state.searchQuery,
        onValueChange = {
            onEvent(HomeEvent.OnSearchQueryChange(it))
        },
        modifier = modifier.fillMaxWidth(),
        visualTransformation = if(isPasswordVisible) {
            PasswordVisualTransformation(mask = '*')
        } else VisualTransformation.None,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            cursorColor = MaterialTheme.colorScheme.primary,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = Color.Transparent
        ),
        placeholder = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
            )
        },
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = RoundedCornerShape(8.dp),
        trailingIcon = {
            when (inputType) {
                InputFieldType.PASSWORD -> {
                    IconButton(
                        onClick = {
                            isPasswordVisible = !isPasswordVisible
                        }
                    ) {
                        when {
                            isPasswordVisible -> {
                                Icon(
                                    imageVector = Icons.Default.VisibilityOff,
                                    contentDescription = "Hide password"
                                )
                            }
                            !isPasswordVisible -> {
                                Icon(
                                    imageVector = Icons.Default.Visibility,
                                    contentDescription = "Show password"
                                )
                            }
                        }
                    }
                }

                InputFieldType.SEARCH -> {
                    IconButton(
                        onClick = {
                            // Handle search action
                            onEvent(HomeEvent.OnSearchClicked)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search, // Replace with search icon
                            contentDescription = "Search"
                        )
                    }
                }

                InputFieldType.TEXT -> {
                    // No trailing icon for plain text input
                }
            }
        },
        singleLine = singleLine,
        keyboardOptions = if (inputType == InputFieldType.SEARCH) {
            KeyboardOptions(
                imeAction = ImeAction.Search,
                keyboardType = KeyboardType.Text
            )
        } else {
            KeyboardOptions.Default
        },
        keyboardActions = if (inputType == InputFieldType.SEARCH) {
            KeyboardActions(
                onSearch = {
                    onEvent(HomeEvent.OnSearchClicked)
                }
            )
        } else {
            KeyboardActions.Default
        }
    )
}