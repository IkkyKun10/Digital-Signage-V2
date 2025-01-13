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
import com.sentuh.dsv2.data.utils.FileUtils
import com.sentuh.dsv2.presenter.route.Route
import com.sentuh.dsv2.presenter.ui.screen.play.ContentScreen
import com.sentuh.dsv2.presenter.ui.screen.setting.SettingScreen
import com.sentuh.dsv2.presenter.ui.event.AuthValidationEvent
import com.sentuh.dsv2.presenter.ui.screen.home.MainViewModel
import com.sentuh.dsv2.presenter.ui.screen.setting.AuthViewModel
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
                println("rootDir: ${FileUtils.rootDir}")
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val mainViewModel = hiltViewModel<MainViewModel>()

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
                            val authViewModel = hiltViewModel<AuthViewModel>()

                            val state by authViewModel.state.collectAsStateWithLifecycle()
                            val errorMessageForUrlState by authViewModel.errorMessageState.collectAsStateWithLifecycle()
                            val context = LocalContext.current

                            LaunchedEffect(key1 = Unit) {
                                authViewModel.validationEvents.collect { event ->
                                    when (event) {
                                        AuthValidationEvent.SaveDelayContentSuccess -> {
                                            Toast.makeText(
                                                context,
                                                "Content delay saved!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }

                                        AuthValidationEvent.SaveLoginRegisterSuccess -> {
                                            Toast.makeText(
                                                context,
                                                "Saved!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }

                                        AuthValidationEvent.SaveUrlInputSuccess -> {
                                            Toast.makeText(context, "Url Saved!", Toast.LENGTH_SHORT).show()
                                        }

                                        AuthValidationEvent.SaveUrlUpdateApkSuccess -> {
                                            Toast.makeText(
                                                context,
                                                "Url update saved!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }

                                        is AuthValidationEvent.SwitchScreenSaverOnClick -> {
                                            Toast.makeText(
                                                context,
                                                "Screen saver is ${event.isChecked}",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }

                                        is AuthValidationEvent.LoginFailed -> {
                                            Toast.makeText(
                                                context,
                                                event.msg,
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }

                                        is AuthValidationEvent.RegisterFailed -> {
                                            Toast.makeText(
                                                context,
                                                event.msg,
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }

                                        is AuthValidationEvent.RegisterSuccess -> {
                                            Toast.makeText(
                                                context,
                                                event.msg,
                                                Toast.LENGTH_SHORT
                                            ).show()

                                            delay(1.seconds)
                                            navController.navigate(Route.Home) {
                                                popUpTo(Route.Home) {
                                                    inclusive = true
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            SettingScreen(
                                modifier = Modifier
                                    .fillMaxSize(),
                                actionEvent = authViewModel::onAction,
                                state = state,
                                errorMessageForUrlState = errorMessageForUrlState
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