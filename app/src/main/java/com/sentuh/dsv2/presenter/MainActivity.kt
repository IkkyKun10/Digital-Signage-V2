package com.sentuh.dsv2.presenter

import android.Manifest
import android.Manifest.permission.READ_EXTERNAL_STORAGE
import android.Manifest.permission.READ_MEDIA_IMAGES
import android.Manifest.permission.READ_MEDIA_VIDEO
import android.Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.accompanist.systemuicontroller.SystemUiController
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.sentuh.dsv2.data.utils.FileUtils
import com.sentuh.dsv2.presenter.route.Route
import com.sentuh.dsv2.presenter.ui.component.dialog.LoadingDialog
import com.sentuh.dsv2.presenter.ui.component.dialog.LoadingWithIndicator
import com.sentuh.dsv2.presenter.ui.event.AuthValidationEvent
import com.sentuh.dsv2.presenter.ui.screen.home.HomeScreen
import com.sentuh.dsv2.presenter.MainViewModel
import com.sentuh.dsv2.presenter.ui.screen.play.ContentScreen
import com.sentuh.dsv2.presenter.ui.screen.setting.AuthViewModel
import com.sentuh.dsv2.presenter.ui.screen.setting.SettingScreen
import com.sentuh.dsv2.presenter.ui.screen.splash.SplashPreviewScreen
import com.sentuh.dsv2.presenter.ui.state.UpdateAppEvent
import com.sentuh.dsv2.presenter.ui.theme.DSV2Theme
import com.sentuh.dsv2.presenter.utils.AppUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import java.io.File
import kotlin.time.Duration.Companion.seconds

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val ACTION_USB_PERMISSION = "com.sentuh.dsv2.USB_PERMISSION"
    private lateinit var usbManager: UsbManager

    private val usbReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == ACTION_USB_PERMISSION) {
                synchronized(this) {
                    val device = intent.getParcelableExtra<UsbDevice>(
                        UsbManager.EXTRA_DEVICE
                    )

                    if (intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)) {
                        device?.apply {
                            // call method to set up device communication
                            Log.d("MainActivity", "USB permission granted for device ${device.deviceName}")
                        }
                    } else {
                        Log.d("MainActivity", "USB permission denied for device ${device?.deviceName}")
                    }
                }
            }
        }
    }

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

    private val installUnknownSourceLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                if (packageManager.canRequestPackageInstalls()) {
                    Log.d("MainActivity", "Unknown Source Permission Granted")
                } else {
                    Log.d("MainActivity", "Unknown Source Permission Denied")
                }
            }
        }

    private val captureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            AppUtils.takeScreenshotWithRoot()
        } else {
            Log.e("MainActivity", "Capture permission denied")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        usbManager = getSystemService(Context.USB_SERVICE) as UsbManager
        val permissionIntent = PendingIntent.getBroadcast(
            this,
            0,
            Intent(ACTION_USB_PERMISSION),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val filterIntent = IntentFilter(ACTION_USB_PERMISSION)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(
                usbReceiver,
                filterIntent,
                Context.RECEIVER_NOT_EXPORTED
            )
        } else {
            @SuppressLint("UnspecifiedRegisterReceiverFlag")
            registerReceiver(
                usbReceiver,
                filterIntent,
            )
        }

        // Membuat konten aplikasi tampil di bawah status bar
        WindowCompat.setDecorFitsSystemWindows(window, false)
        // Menyembunyikan status bar
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.statusBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        val file = File(FileUtils.dirResource)
        println(
            "MainActivity: onCreate: ${file.listFiles()?.map { it.name }}"
        )

        // Permission request logic
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            requestMultiplePermissionsLauncher.launch(
                arrayOf(
                    READ_MEDIA_IMAGES,
                    READ_MEDIA_VIDEO,
                    READ_MEDIA_VISUAL_USER_SELECTED
                )
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestMultiplePermissionsLauncher.launch(arrayOf(READ_MEDIA_IMAGES, READ_MEDIA_VIDEO))
        } else {
            requestMultiplePermissionsLauncher.launch(arrayOf(READ_EXTERNAL_STORAGE))
        }

        checkAndRequestUnknownSourcePermission()

        val projectionManager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

        setContent {
            DSV2Theme {
                val snackbarHostState = remember { SnackbarHostState() }
                Log.d("MainActivity", "cacheDir: ${cacheDir?.listFiles()?.toList()} ")

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
                ) { innerPadding ->
                    val mainViewModel = hiltViewModel<MainViewModel>()

                    val mainState by mainViewModel.state.collectAsStateWithLifecycle()

                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = Route.Splash,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable<Route.Splash> {
                            SplashPreviewScreen(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                                onNavigateToHomeScreen = {
                                    navController.navigate(Route.Home) {
                                        popUpTo(Route.Splash) {
                                            inclusive = true
                                        }
                                    }
                                },
                                onNavigateToContentScreen = {
                                    navController.navigate(Route.Content) {
                                        popUpTo(Route.Splash) {
                                            inclusive = true
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                        composable<Route.Home> {
                            var isLoadingUpdate by remember { mutableStateOf(false) }
                            var progressUpdate by remember { mutableFloatStateOf(0f) }
                            val homeState by mainViewModel.homeState.collectAsStateWithLifecycle()

                            LaunchedEffect(key1 = Unit) {
                                mainViewModel.eventsUpdateAppState.collect {
                                    when (it) {
                                        is UpdateAppEvent.UpdateProgressAppState -> {
                                            isLoadingUpdate = true
                                            progressUpdate = it.progress
                                        }
                                        is UpdateAppEvent.FinishedUpdate -> {
                                            isLoadingUpdate = false
                                        }
                                        is UpdateAppEvent.FailedUpdate -> {
                                            isLoadingUpdate = false
                                            Toast.makeText(this@MainActivity, it.message, Toast.LENGTH_SHORT).show()
                                        }
                                        UpdateAppEvent.FinishedDownloadContent -> {
                                            delay(1.seconds)
                                            navController.navigate(Route.Content) {
                                                popUpTo(Route.Home) {
                                                    inclusive = true
                                                }
                                                launchSingleTop = true
                                            }
                                        }
                                    }
                                }
                            }

                            HomeScreen(
                                modifier = Modifier
                                    .fillMaxSize(),
                                playOnClick = {
                                    navController.navigate(Route.Content) {
                                        popUpTo(Route.Home) {
                                            inclusive = true
                                        }
                                        launchSingleTop = true
                                    }
                                },
                                settingOnClick = {
                                    navController.navigate(Route.Setting)
                                },
                                onEvent = mainViewModel::onEvent,
                                state = homeState,
                                changeTemplateOnClick = {
                                    requestPermissionUSBDevice(permissionIntent)
                                }
                            )

                            if (isLoadingUpdate) {
                                LoadingWithIndicator(
                                    progress = progressUpdate
                                )
                            }
                        }
                        composable<Route.Setting> {
                            val authViewModel = hiltViewModel<AuthViewModel>()

                            val settingState by authViewModel.settingState.collectAsStateWithLifecycle()
                            val errorMessageForUrlState by authViewModel.errorMessageState.collectAsStateWithLifecycle()
                            val context = LocalContext.current
                            val serialNumber by authViewModel.serialNumber.collectAsStateWithLifecycle()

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
                                                popUpTo(Route.Setting) {
                                                    inclusive = true
                                                }
                                            }
//                                            mainViewModel.onEvent(HomeEvent.RefreshTemplate)
                                        }

                                        is AuthValidationEvent.MigrateBackupDataSuccess -> {
                                            snackbarHostState.showSnackbar(
                                                event.message
                                            )
                                            delay(2.seconds)
                                            navController.navigate(Route.Home) {
                                                popUpTo(Route.Setting) {
                                                    inclusive = true
                                                }
                                            }
//                                            mainViewModel.onEvent(HomeEvent.RefreshTemplate)
                                        }
                                    }
                                }
                            }

                            SettingScreen(
                                modifier = Modifier
                                    .fillMaxSize(),
                                actionEvent = authViewModel::onAction,
                                state = settingState,
                                serialNumber = serialNumber,
                                errorMessageForUrlState = errorMessageForUrlState
                            )

                        }
                        composable<Route.Content> {
                            val systemUiController: SystemUiController = rememberSystemUiController()
                            systemUiController.isStatusBarVisible = false

                            BackHandler(enabled = true) {
                                // Disable back button in ContentScreen
                                Log.i("MainActivity", "Back button disabled in ContentScreen")
                            }

                            Log.i("MainActivity","contentMediaData: $mainState")

                            ContentScreen(
                                modifier = Modifier,
                                dataContent = mainState.contentState,
                                isCampaignActive = mainState.isActiveCampaign,
                                onEvent = mainViewModel::onEvent,
                            )

                            Box(
                                contentAlignment = Alignment.BottomEnd,
                                modifier = Modifier
                                    .fillMaxSize()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .combinedClickable(
                                            onLongClick = {
                                                navController.navigate(Route.Home) {
                                                    popUpTo(Route.Content) {
                                                        inclusive = true
                                                    }
                                                    launchSingleTop = true
                                                }
                                            },
                                            onClick = {}
                                        )
                                        .padding(12.dp)
                                        .background(Color.Transparent)
                                        .size(50.dp)
                                )
                            }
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
                    data = "package:$packageName".toUri()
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

    private fun checkAndRequestUnknownSourcePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (!packageManager.canRequestPackageInstalls()) {
                // Jika belum, arahkan pengguna ke pengaturan untuk memberikan izin
                val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                    data = "package:${applicationContext.packageName}".toUri()
                }
                installUnknownSourceLauncher.launch(intent)
            } else {
                // Izin sudah diberikan, lanjutkan proses instalasi
                Log.d("MainActivity", "checkAndRequestUnknownSourcePermission: Diizinkan")
            }
        }
    }

    private fun requestPermissionUSBDevice(permissionIntent: PendingIntent) {
        val device = intent.getParcelableExtra<UsbDevice>(
            UsbManager.EXTRA_DEVICE
        )

        if (device != null) {
            if (!usbManager.hasPermission(device)) {
                usbManager.requestPermission(device, permissionIntent)
            } else {
                Log.d("MainActivity", "requestPermissionUSBDevice: Permission already granted for device ${device.deviceName}")
            }
        } else {
            Log.d("MainActivity", "requestPermissionUSBDevice: No USB device found in intent")
        }
    }

    override fun onStart() {
        super.onStart()
        requestStoragePermission()
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(usbReceiver)
    }
}