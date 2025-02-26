package com.sentuh.dsv2.presenter

import android.Manifest
import android.Manifest.permission.READ_EXTERNAL_STORAGE
import android.Manifest.permission.READ_MEDIA_IMAGES
import android.Manifest.permission.READ_MEDIA_VIDEO
import android.Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import com.sentuh.dsv2.presenter.ui.component.dialog.LoadingDialog
import com.sentuh.dsv2.presenter.ui.event.AuthValidationEvent
import com.sentuh.dsv2.presenter.ui.screen.home.MainViewModel
import com.sentuh.dsv2.presenter.ui.screen.play.ContentScreen
import com.sentuh.dsv2.presenter.ui.screen.setting.AuthViewModel
import com.sentuh.dsv2.presenter.ui.screen.setting.SettingScreen
import com.sentuh.dsv2.presenter.ui.theme.DSV2Theme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import java.io.File
import kotlin.time.Duration.Companion.seconds

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Register launcher for multiple permissions
    private val requestMultiplePermissionsLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            val grantedPermissions = permissions.filterValues { it }
            val deniedPermissions = permissions.filterValues { !it }

            if (grantedPermissions.isNotEmpty()) {
                Toast.makeText(this, "Granted: $grantedPermissions", Toast.LENGTH_SHORT).show()
            }

            if (deniedPermissions.isNotEmpty()) {
                Toast.makeText(this, "Denied: $deniedPermissions", Toast.LENGTH_SHORT).show()
            }
        }

    // Register launcher for Manage External Storage
    private val manageExternalStorageLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && isManageExternalStorageGranted()) {
                Toast.makeText(this, "Manage External Storage Permission Granted", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Manage External Storage Permission Denied", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val file = File(FileUtils.dirResource)
        println(
            "MainActivity: onCreate: ${file.listFiles()?.map { it.name }}"
        )

        // Permission request logic
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            requestMultiplePermissionsLauncher.launch(arrayOf(READ_MEDIA_IMAGES, READ_MEDIA_VIDEO, READ_MEDIA_VISUAL_USER_SELECTED))
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestMultiplePermissionsLauncher.launch(arrayOf(READ_MEDIA_IMAGES, READ_MEDIA_VIDEO))
        } else {
            requestMultiplePermissionsLauncher.launch(arrayOf(READ_EXTERNAL_STORAGE))
        }

        setContent {
            DSV2Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val mainViewModel = hiltViewModel<MainViewModel>()

                    val contentMediaData by mainViewModel.contentMediaData.collectAsStateWithLifecycle()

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
                            println("contentMediaData: " + contentMediaData)
                            ContentScreen(dataContent = contentMediaData)
                        }
                    }

                    if (mainViewModel.isLoadingApp) {
                        LoadingDialog()
                    }
                }
            }
        }
    }

    // Check and request permissions
    private fun requestStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // For Android 11 and higher
            if (!isManageExternalStorageGranted()) {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                    data = Uri.parse("package:$packageName")
                }
                manageExternalStorageLauncher.launch(intent)
            } else {
                Toast.makeText(this, "Manage External Storage Permission Already Granted", Toast.LENGTH_SHORT).show()
            }
        } else {
            // For Android 10 and lower
            if (shouldShowRequestPermissionRationale(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                Toast.makeText(this, "We need permission to save files.", Toast.LENGTH_SHORT).show()
            }
            requestMultiplePermissionsLauncher.launch(
                arrayOf(
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
            )
        }
    }

    // Helper function to check Manage External Storage Permission
    private fun isManageExternalStorageGranted(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            true
        }
    }

    override fun onStart() {
        super.onStart()
        requestStoragePermission()
    }
}