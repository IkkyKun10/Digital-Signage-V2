package com.sentuh.dsv2.presenter

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sentuh.dsv2.presenter.route.Route
import com.sentuh.dsv2.presenter.ui.component.ContentScreen
import com.sentuh.dsv2.presenter.ui.component.SettingScreen
import com.sentuh.dsv2.presenter.ui.theme.DSV2Theme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DSV2Theme {
                val authViewModel = hiltViewModel<AuthViewModel>()

                val loginValidateFormState by authViewModel.loginValidateState.collectAsStateWithLifecycle()
                val registerValidateFormState by authViewModel.registrationValidateState.collectAsStateWithLifecycle()
                val errorMessageForUrlState by authViewModel.errorMessageState.collectAsStateWithLifecycle()
                val dataSettingState by authViewModel.dataSettingState.collectAsStateWithLifecycle()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = Route.Home,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable<Route.Home> {
                            Box(
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Button(
                                        onClick = {
                                            navController.navigate(Route.Content)
                                        }
                                    ) {
                                        Text(
                                            text = "Play",
                                        )
                                    }

                                    Spacer(Modifier.height(16.dp))

                                    Button(
                                        onClick = {
                                            navController.navigate(Route.Setting)
                                        }
                                    ) {
                                        Text(
                                            text = "Setting",
                                        )
                                    }
                                }
                            }
                        }
                        composable<Route.Setting> {

                            val context = LocalContext.current

                            LaunchedEffect(key1 = context) {
                                authViewModel.validationEvents.collect { event ->
                                    when (event) {
                                        ValidationEvent.RegisterSuccess -> {
                                            Toast.makeText(
                                                this@MainActivity,
                                                "Register Berhasil",
                                                Toast.LENGTH_SHORT
                                            ).show()

                                            delay(1.seconds)
                                            navController.navigate(Route.Home) {
                                                popUpTo(Route.Home) {
                                                    inclusive = true
                                                }
                                            }
                                        }

                                        ValidationEvent.SaveDelayContentSuccess -> {
                                            Toast.makeText(
                                                this@MainActivity,
                                                "Content delay saved!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }

                                        ValidationEvent.SaveLoginRegisterSuccess -> {
                                            Toast.makeText(
                                                this@MainActivity,
                                                "Saved!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }

                                        ValidationEvent.SaveUrlInputSuccess -> {
                                            Toast.makeText(this@MainActivity, "Url Saved!", Toast.LENGTH_SHORT).show()
                                        }

                                        ValidationEvent.SaveUrlUpdateApkSuccess -> {
                                            Toast.makeText(
                                                this@MainActivity,
                                                "Url update saved!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }

                                        is ValidationEvent.SwitchScreenSaverOnClick -> {
                                            Toast.makeText(
                                                this@MainActivity,
                                                "Screen saver is ${event.isChecked}",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            }

                            SettingScreen(
                                modifier = Modifier
                                    .fillMaxSize(),
                                actionEvent = authViewModel::onAction,
                                loginState = loginValidateFormState,
                                registerState = registerValidateFormState,
                                errorMessageForUrlState = errorMessageForUrlState,
                                urlWebSocket = dataSettingState.hostWebSocketUrl,
                                checked = dataSettingState.screenSaverIsActiveOrNot,
                                delayTime = dataSettingState.delayContent,
                                urlHostSignage = dataSettingState.hostUrl,
                                idContent = dataSettingState.idContent,
                                idDevice = dataSettingState.idDevice,
                                urlDownloadUpdateApk = dataSettingState.urlDownloadUpdateApk
                            )

                        }
                        composable<Route.Content> {
                            ContentScreen()
                        }
                    }
                }
            }
        }
    }
}