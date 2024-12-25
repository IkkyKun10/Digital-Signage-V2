package com.sentuh.dsv2.presenter.ui.component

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
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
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
import com.sentuh.dsv2.presenter.ui.component.dialog.SimpleAlertDialog
import com.sentuh.dsv2.presenter.ui.event.SettingFormEvent
import com.sentuh.dsv2.presenter.ui.state.ErrorMessageState
import com.sentuh.dsv2.presenter.ui.state.LoginFormState
import com.sentuh.dsv2.presenter.ui.state.RegistrationDeviceFormState
import com.sentuh.dsv2.presenter.ui.state.UrlInputForm
import com.sentuh.dsv2.presenter.ui.theme.DSV2Theme

/**
 * @author riezky maisyar
 */

@Composable
fun SettingScreen(
    modifier: Modifier = Modifier,
    actionEvent: (SettingFormEvent) -> Unit,
    loginState: LoginFormState,
    registerState: RegistrationDeviceFormState,
    errorMessageForUrlState: ErrorMessageState,
    urlWebSocket: String,
    checked: Boolean,
    delayTime: String,
    urlHostSignage: String,
    idContent: String,
    idDevice: String,
    urlDownloadUpdateApk: String,
) {

    val context = LocalContext.current
    var usernameState by remember { mutableStateOf(loginState.username) }
    var passwordState by remember { mutableStateOf("") }
    var deviceNameState by remember { mutableStateOf(registerState.deviceName) }
    var serialNumberState by remember { mutableStateOf(registerState.serialNumber) }
    var urlWebSocketState by remember { mutableStateOf(urlWebSocket) }
    var delayState by remember { mutableStateOf ( delayTime ) }
    var urlHostState by remember { mutableStateOf(urlHostSignage) }
    var idContentState by remember { mutableStateOf(idContent) }
    var idDeviceState by remember { mutableStateOf(idDevice) }
    var downloadUpdateApkState by remember { mutableStateOf(urlDownloadUpdateApk) }
    var passwordVisible by remember { mutableStateOf(false) }
    var openAlertDialog by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current

    Spacer(Modifier.height(30.dp))

    Column(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
            .imePadding()
    ) {

        Spacer(Modifier.height(16.dp))

        Text(
            text = "CMS Config",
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
                text = "CMS Screensaver",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
            )

            Switch(
                checked = checked,
                onCheckedChange = {
                    actionEvent(SettingFormEvent.OnClickSwitchBtn(it))
                },
                thumbContent = if (checked) {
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
                text = "Delay CMS",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
            )

            OutlinedTextField(
                modifier = Modifier
                    .widthIn(max = 180.dp)
                    .wrapContentHeight(),
                value = delayState,
                onValueChange = {
                    delayState = it
                },
                label = {
                    Text(text = "Dalam detik", fontSize = 12.sp)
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
                if (delayState.isDigitsOnly()) {
                    actionEvent(SettingFormEvent.OnSaveDelayContent(delayState, context))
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
                text = "Save",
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
            text = "Host URL",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.Start)
                .fillMaxWidth()
        )

        OutlinedTextField(
            value = urlHostState,
            onValueChange = {
                urlHostState = it
            },
            placeholder = {
                Text(
                    text = "https://signage.sentuhdigital.id",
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

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
        ) {

            Column(
                modifier = Modifier
                    .weight(1f)
            ) {
                Text(
                    text = "Id Content",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                )

                OutlinedTextField(
                    value = idContentState,
                    onValueChange = {
                        idContentState = it
                    },
                    placeholder = {
                        Text(
                            text = "9",
                            color = Color.Gray.copy(alpha = 0.7f)
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                )

                if (errorMessageForUrlState.idContentErrorMessage != null) {
                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = errorMessageForUrlState.idContentErrorMessage,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .align(Alignment.Start)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
            ) {
                Text(
                    text = "Id Device",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
                OutlinedTextField(
                    value = idDeviceState,
                    onValueChange = {
                        idDeviceState = it
                    },
                    placeholder = {
                        Text(
                            text = "5",
                            color = Color.Gray.copy(alpha = 0.7f)
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                )

                if (errorMessageForUrlState.idDeviceErrorMessage != null) {
                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = errorMessageForUrlState.idDeviceErrorMessage,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .align(Alignment.Start)
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Web Socket",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.Start)
                .fillMaxWidth()
        )

        OutlinedTextField(
            value = urlWebSocketState,
            onValueChange = {
                urlWebSocketState = it
            },
            placeholder = {
                Text(
                    text = "wss://signage.sentuhdigital.id:6001/app/cms",
                    color = Color.Gray.copy(alpha = 0.7f)
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth(),
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                    this.defaultKeyboardAction(ImeAction.Done)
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
                actionEvent(
                    SettingFormEvent.OnSaveUrlSignage(
                        inputForm = UrlInputForm(
                            hostUrl = urlHostState,
                            idContent = idContentState,
                            idDevice = idDeviceState,
                            urlWebSocket = urlWebSocketState
                        ),
                        context = context
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Text(
                text = "Save",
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
            text = "Username",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.Start)
                .fillMaxWidth()
        )
        OutlinedTextField(
            value = usernameState,
            onValueChange = {
                usernameState = it
            },
            placeholder = {
                Text(
                    text = "Username",
                    color = Color.Gray.copy(alpha = 0.7f)
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth(),
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                    this.defaultKeyboardAction(ImeAction.Done)
                }
            ),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Text
            )
        )

        if (loginState.usernameError != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = loginState.usernameError,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .align(Alignment.Start)
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Password",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.Start)
                .fillMaxWidth()
        )
        OutlinedTextField(
            value = passwordState,
            onValueChange = {
                passwordState = it
            },
            placeholder = {
                Text(
                    text = "Password",
                    color = Color.Gray.copy(alpha = 0.7f)
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth(),
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                    this.defaultKeyboardAction(ImeAction.Done)
                }
            ),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Password
            ),
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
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

        if (loginState.passwordError != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = loginState.passwordError,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.Start)
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Device Name",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.Start)
                .fillMaxWidth()
        )

        OutlinedTextField(
            value = deviceNameState,
            onValueChange = {
                deviceNameState = it
            },
            placeholder = {
                Text(
                    text = "Device Name",
                    color = Color.Gray.copy(alpha = 0.7f)
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth(),
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                    this.defaultKeyboardAction(ImeAction.Done)
                }
            ),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Text
            )
        )

        if (registerState.deviceNameError != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = registerState.deviceNameError,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.Start)
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Serial Number",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.Start)
                .fillMaxWidth()
        )
        OutlinedTextField(
            value = serialNumberState,
            onValueChange = {
                serialNumberState = it
            },
            placeholder = {
                Text(
                    text = "Serial Number",
                    color = Color.Gray.copy(alpha = 0.7f)
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth(),
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                    this.defaultKeyboardAction(ImeAction.Done)
                }
            ),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Text
            )
        )

        if (registerState.serialNumberError != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = registerState.serialNumberError,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.Start)
            )
        }

        Spacer(Modifier.height(14.dp))

        Button(
            onClick = {
                actionEvent(
                    SettingFormEvent.OnSaveRegisterAndLoginData(
                        deviceNameState,
                        serialNumberState,
                        usernameState,
                        passwordState,
                        context
                    )
                )
                keyboardController?.hide()
            },
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Text(
                text = "Save",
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
            text = "Update Aplikasi",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.Start)
                .fillMaxWidth()
        )

        OutlinedTextField(
            value = downloadUpdateApkState,
            onValueChange = {
                downloadUpdateApkState = it
            },
            placeholder = {
                Text(
                    text = "https://linkurlapk/update/app.apk",
                    color = Color.Gray.copy(alpha = 0.7f)
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth(),
            keyboardActions = KeyboardActions(
                onDone = {
                    if (downloadUpdateApkState.isNotEmpty() &&
                        downloadUpdateApkState.contains("https://")
                    ) {
                        actionEvent(
                            SettingFormEvent.OnUpdateUrlUpdateApk(downloadUpdateApkState)
                        )
                        keyboardController?.hide()
                        this.defaultKeyboardAction(ImeAction.Done)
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
                text = "Register",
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
                text = "Update Aplikasi",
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
                Text(text = "Update Sekarang")
            }
        }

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
}

@Preview(showBackground = true)
@Composable
fun SettingScreenPreview() {
    DSV2Theme {
        SettingScreen(
            actionEvent = {},
            loginState = LoginFormState(),
            registerState = RegistrationDeviceFormState(),
            errorMessageForUrlState = ErrorMessageState(),
            urlWebSocket = "",
            checked = false,
            delayTime = "",
            urlHostSignage = "",
            idContent = "",
            modifier = Modifier,
            idDevice = "",
            urlDownloadUpdateApk = ""
        )
    }
}