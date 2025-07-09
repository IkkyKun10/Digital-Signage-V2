package com.sentuh.dsv2.presenter.ui.screen.setting

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.SettingsBackupRestore
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.isDigitsOnly
import com.sentuh.dsv2.BuildConfig
import com.sentuh.dsv2.R
import com.sentuh.dsv2.presenter.ui.component.dialog.LoadingDialog
import com.sentuh.dsv2.presenter.ui.component.dialog.SimpleAlertDialog
import com.sentuh.dsv2.presenter.ui.event.SettingFormEvent
import com.sentuh.dsv2.presenter.ui.state.DataSettingState
import com.sentuh.dsv2.presenter.ui.state.ErrorMessageState
import com.sentuh.dsv2.presenter.ui.theme.DSV2Theme
import com.sentuh.feature_iot.MainIOTActivity

/**
 * @author riezky maisyar
 */

@Composable
fun SettingScreen(
    modifier: Modifier = Modifier,
    actionEvent: (SettingFormEvent) -> Unit,
    state: DataSettingState,
    serialNumber: String,
    errorMessageForUrlState: ErrorMessageState,
) {

    val context = LocalContext.current
    var passwordVisible by remember { mutableStateOf(false) }
    var openAlertDialog by remember { mutableStateOf(false) }
    var openRestoreBackupDialog by remember { mutableStateOf(false) }
    var openIotSettingDialog by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val scrollState = rememberScrollState()

    LaunchedEffect(scrollState.isScrollInProgress) {
        if (scrollState.isScrollInProgress) {
            keyboardController?.hide()
        }
    }

    Spacer(Modifier.height(30.dp))

    Column(
        modifier = modifier
            .padding(horizontal = 32.dp)
            .verticalScroll(scrollState)
            .imePadding()
    ) {

        Spacer(Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.cms_config),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            textAlign = TextAlign.Center
        )

        Row(
            modifier = Modifier
                .padding(bottom = 16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.cms_auto_start),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
            )

            Switch(
                checked = state.screenSaverIsActiveOrNot,
                onCheckedChange = {
                    actionEvent(SettingFormEvent.OnClickSwitchBtn(it))
                },
                thumbContent = if (state.screenSaverIsActiveOrNot) {
                    {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(SwitchDefaults.IconSize),
                        )
                    }
                } else {
                    null
                },
                modifier = Modifier
            )
        }

        Row(
            modifier = Modifier
                .padding(bottom = 16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.delay_cms),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
            )

            OutlinedTextField(
                modifier = Modifier
                    .widthIn(max = 180.dp)
                    .wrapContentHeight(),
                value = state.delayContent,
                onValueChange = {
                    actionEvent(SettingFormEvent.OnDelayContentChange(it))
                },
                label = {
                    Text(text = stringResource(R.string.must_seconds), fontSize = 12.sp)
                },
                placeholder = {
                    Text(
                        text = "30",
                        color = Color.Gray.copy(alpha = 0.7f),
                        fontSize = 14.sp
                    )
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                singleLine = true,
                keyboardActions = KeyboardActions(
                    onDone = {
                        this.defaultKeyboardAction(ImeAction.Done)
                    }
                )
            )
        }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                if (state.delayContent.isDigitsOnly()) {
                    actionEvent(SettingFormEvent.OnSaveDelayContent)
                } else {
                    Toast.makeText(
                        context,
                        "Delay harus berupa angka",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.save),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
            )
        }

        Spacer(Modifier.height(8.dp))

        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )

        Text(
            text = stringResource(R.string.host_url),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.Start)
                .fillMaxWidth()
        )

        OutlinedTextField(
            value = state.hostUrl,
            onValueChange = {
                actionEvent(SettingFormEvent.OnHostUrlChange(it))
            },
            placeholder = {
                Text(
                    text = stringResource(R.string.placeholder_hosturl),
                    color = Color.Gray.copy(alpha = 0.7f)
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
        )

        if (errorMessageForUrlState.hostUrlErrorMessage != null) {
            Spacer(Modifier.height(8.dp))

            Text(
                text = errorMessageForUrlState.hostUrlErrorMessage,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .align(Alignment.Start)
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.web_socket),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.Start)
                .fillMaxWidth()
        )

        OutlinedTextField(
            value = state.hostWebSocketUrl,
            onValueChange = {
                actionEvent(SettingFormEvent.OnUrlWebSocketChange(it))
            },
            placeholder = {
                Text(
                    text = stringResource(R.string.placeholder_websocketurl),
                    color = Color.Gray.copy(alpha = 0.7f)
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth(),
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                }
            ),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Text
            )
        )

        if (errorMessageForUrlState.urlWebSocketErrorMessage != null) {
            Spacer(Modifier.height(8.dp))

            Text(
                text = errorMessageForUrlState.urlWebSocketErrorMessage,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .align(Alignment.Start)
            )
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                keyboardController?.hide()
                actionEvent(SettingFormEvent.OnSaveUrlSignage)
            },
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.save),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
            )
        }

        Spacer(Modifier.height(16.dp))

        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )

        Text(
            text = stringResource(R.string.username),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.Start)
                .fillMaxWidth()
        )
        OutlinedTextField(
            value = state.username,
            onValueChange = {
                actionEvent(SettingFormEvent.OnUsernameChange(it))
            },
            placeholder = {
                Text(
                    text = stringResource(R.string.username),
                    color = Color.Gray.copy(alpha = 0.7f)
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth(),
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                }
            ),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Text
            )
        )

        if (state.usernameError != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = state.usernameError,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .align(Alignment.Start)
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.password),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.Start)
                .fillMaxWidth()
        )
        OutlinedTextField(
            value = state.password,
            onValueChange = {
                actionEvent(SettingFormEvent.OnPasswordChange(it))
            },
            placeholder = {
                Text(
                    text = stringResource(R.string.password),
                    color = Color.Gray.copy(alpha = 0.7f)
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth(),
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                }
            ),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Password
            ),
            visualTransformation = if (passwordVisible)
                VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val image = if (passwordVisible)
                    Icons.Filled.Visibility
                else Icons.Filled.VisibilityOff

                // Please provide localized description for accessibility services
                val description = if (passwordVisible) "Hide password" else "Show password"

                IconButton(
                    onClick = {
                        passwordVisible = !passwordVisible
                    }
                ) {
                    Icon(imageVector = image, description)
                }
            }
        )

        if (state.passwordError != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = state.passwordError,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.Start)
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.device_name),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.Start)
                .fillMaxWidth()
        )

        OutlinedTextField(
            value = state.deviceName,
            onValueChange = {
                actionEvent(SettingFormEvent.OnDeviceNameChange(it))
            },
            placeholder = {
                Text(
                    text = stringResource(R.string.device_name),
                    color = Color.Gray.copy(alpha = 0.7f)
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth(),
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                }
            ),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Text
            )
        )

        if (state.deviceNameError != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = state.deviceNameError,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.Start)
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.serial_number),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.Start)
                .fillMaxWidth()
        )
        OutlinedTextField(
            value = state.serialNumber,
            onValueChange = {
                actionEvent(SettingFormEvent.OnSerialNumberChange(it))
            },
            placeholder = {
                Text(
                    text = stringResource(R.string.serial_number),
                    color = Color.Gray.copy(alpha = 0.7f)
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth(),
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                }
            ),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Text
            ),
            readOnly = serialNumber.isNotEmpty()
        )

        if (state.serialNumberError != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = state.serialNumberError,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.Start)
            )
        }

        Spacer(Modifier.height(14.dp))

        Button(
            onClick = {
                keyboardController?.hide()
                actionEvent(SettingFormEvent.OnSaveRegisterAndLoginData)
            },
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.save),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
            )
        }

        Spacer(Modifier.height(16.dp))

        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth(),
            thickness = 1.dp
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.update_aplikasi),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.Start)
                .fillMaxWidth()
        )

        OutlinedTextField(
            value = state.urlDownloadUpdateApk,
            onValueChange = {
                actionEvent(SettingFormEvent.OnUpdateUrlUpdateApkNameChange(it))
            },
            placeholder = {
                Text(
                    text = stringResource(R.string.placeholder_linkurl),
                    color = Color.Gray.copy(alpha = 0.7f)
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth(),
            keyboardActions = KeyboardActions(
                onDone = {
                    if (state.urlDownloadUpdateApk.isNotEmpty() &&
                        state.urlDownloadUpdateApk.contains("https://")
                    ) {
                        actionEvent(
                            SettingFormEvent.OnUpdateUrlUpdateApk
                        )
                        keyboardController?.hide()
                    } else {
                        Toast.makeText(
                            context,
                            "Url tidak valid",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            ),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Text
            )
        )

        Spacer(Modifier.height(16.dp))

        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth(),
            thickness = 1.dp
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                actionEvent(SettingFormEvent.OnClickBtnRegister)
            },
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.register),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
            )
        }

        Spacer(Modifier.height(16.dp))

        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth(),
            thickness = 1.dp
        )

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .padding(bottom = 16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.update_aplikasi),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
            )

            Button(
                onClick = {
                    openAlertDialog = true
                },
                modifier = Modifier
                    .wrapContentSize(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = stringResource(R.string.update_now))
            }
        }

        Spacer(Modifier.height(16.dp))

        TextButton(
            onClick = {
//                Intent(context, MainIOTActivity::class.java).also {
//                    context.startActivity(it)
//                }
                openIotSettingDialog = true
            }
        ) {
            Text(
                text = stringResource(R.string.iot_setting),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                openRestoreBackupDialog = true
            },
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.SettingsBackupRestore,
                contentDescription = "Migrate Backup Data",
                modifier = Modifier
                    .size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.restore),
            )
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = "Version ${BuildConfig.VERSION_NAME}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(16.dp))
    }

    if (openAlertDialog) {
        SimpleAlertDialog(
            onDismissRequest = {
                openAlertDialog = false
            },
            onConfirmation = {
                Toast.makeText(
                    context,
                    "Sedang Mengunduh Aplikasi, Harap tunggu",
                    Toast.LENGTH_LONG
                ).show()
                openAlertDialog = false
            },
            dialogTitle = stringResource(R.string.update_confirm_title),
            dialogText = stringResource(R.string.update_confirm_desc),
        )
    }

    if (openRestoreBackupDialog) {
        SimpleAlertDialog(
            onDismissRequest = {
                openRestoreBackupDialog = false
            },
            onConfirmation = {
                actionEvent(SettingFormEvent.MigrateBackupData)
                openRestoreBackupDialog = false
            },
            dialogTitle = stringResource(R.string.restore_data_title),
            dialogText = stringResource(R.string.dialog_text_restore_data),
        )
    }

    if (openIotSettingDialog) {
        AlertDialog(
            onDismissRequest = {
                openIotSettingDialog = false
            },
            title = {
                Text(text = stringResource(R.string.title_iot_dialog))
            },
            text = {
                Text(text = stringResource(R.string.desc_iot_dialog))
            },
            confirmButton = {
                TextButton(onClick = { openIotSettingDialog = false }) {
                    Text(text = stringResource(R.string.ok))
                }
            }
        )
    }

    if (state.isLoading) {
        LoadingDialog()
    }
}

@Preview(showBackground = true)
@Composable
fun SettingScreenPreview() {
    DSV2Theme {
        SettingScreen(
            actionEvent = {},
            state = DataSettingState(),
            serialNumber = "",
            errorMessageForUrlState = ErrorMessageState()
        )
    }
}