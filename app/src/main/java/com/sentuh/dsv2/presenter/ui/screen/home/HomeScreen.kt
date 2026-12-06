package com.sentuh.dsv2.presenter.ui.screen.home

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sentuh.dsv2.BuildConfig
import com.sentuh.dsv2.R
import com.sentuh.dsv2.presenter.ui.component.dialog.ChangeTemplateDialog
import com.sentuh.dsv2.presenter.ui.component.dialog.DialogSearchTemplate
import com.sentuh.dsv2.presenter.ui.component.dialog.ListFlashDiskBottomSheet
import com.sentuh.dsv2.presenter.ui.component.dialog.SimpleAlertDialog
import com.sentuh.dsv2.presenter.ui.event.HomeEvent
import com.sentuh.dsv2.presenter.ui.state.HomeState
import com.sentuh.dsv2.presenter.ui.theme.homeColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.time.Duration.Companion.seconds

/**
 * @author riezky maisyar
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    playOnClick: () -> Unit,
    settingOnClick: () -> Unit,
    onEvent: (HomeEvent) -> Unit,
    state: HomeState,
    changeTemplateOnClick: () -> Unit
) {
    val context = LocalContext.current
    var openAlertDialogUpdate by remember { mutableStateOf(false) }
    var openDialogSearchTemplate by remember { mutableStateOf(false) }
    var openDialogChangeTemplate by remember { mutableStateOf(false) }
    var openDialogChangeTemplateFlashdisk by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    val currentDateTime = remember { mutableStateOf(Calendar.getInstance()) }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            while (true) {
                currentDateTime.value = Calendar.getInstance()
                delay(1.seconds)
            }
        }
    }

    val dateFormat = remember { SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID")) }
    val timeFormat = remember { SimpleDateFormat("HH:mm:ss", Locale("id", "ID")) }
    val formattedDate by remember { derivedStateOf { dateFormat.format(currentDateTime.value.time) } }
    val formattedTime by remember { derivedStateOf { timeFormat.format(currentDateTime.value.time) } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(homeColors.surface, Color.Black),
                )
            ),
        verticalArrangement = Arrangement.SpaceBetween,
//        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header Aplikasi
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 32.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Logo Aplikasi
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Menggunakan ikon sederhana sebagai logo
                Text(text = "🚀", fontSize = 28.sp, color = Color(0xFF818CF8))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Digital Signage",
                    style = TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF60A5FA), Color(0xFF00BCD4))
                        )
                    )
                )
            }
            // Versi Aplikasi
            Text(
                text = "v${BuildConfig.VERSION_NAME}",
                fontSize = 14.sp, color = Color(0xFFFFFFFF)
            )
        }

        // Tampilan Tanggal dan Waktu
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(bottom = 48.dp)
                .fillMaxWidth()
        ) {
            Text(text = formattedTime, fontSize = 48.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text(text = formattedDate, fontSize = 18.sp, color = Color(0xFFB99A96))
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "${state.template.id}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${state.template.name} | Version ${state.template.version}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }


        AnimatedVisibility(
            visible = true,
            enter = fadeIn(animationSpec = tween(durationMillis = 1000)),
            exit = fadeOut(animationSpec = tween(durationMillis = 500)),
            modifier = Modifier
                .size(192.dp)
                .padding(bottom = 48.dp)
                .align(Alignment.CenterHorizontally),

            ) {
            Icon(
                imageVector = Icons.Default.Home,
                contentDescription = "Home",
                tint = Color(0xFF6366F1),
                modifier = Modifier
                    .size(96.dp)
                    .animateEnterExit(
                        enter = fadeIn(animationSpec = tween(durationMillis = 1000)),
                        exit = fadeOut(animationSpec = tween(durationMillis = 500))
                    ),
            )
        }

        // Tombol Navigasi
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .align(Alignment.CenterHorizontally),
        ) {
            items(
                listOf(
                    ButtonConfig("Play", Icons.Outlined.Dashboard, Color(0xFF60A5FA)),
                    ButtonConfig("Refresh Content", Icons.Outlined.Analytics, Color(0xFF4ADE80)),
                    ButtonConfig("Change Template", Icons.Outlined.Settings, Color(0xFFF87171)),
                )
            ) { config ->
                AppButton(
                    text = config.text,
                    icon = config.icon,
                    buttonColor = null,
                    onClick = {
                        when (config.text) {
                            "Refresh Content" -> {
                                onEvent(HomeEvent.RefreshContent)
                            }

                            "Play" -> {
                                playOnClick.invoke()
                            }

                            "Change Template" -> {
                                changeTemplateOnClick.invoke()
                                openDialogChangeTemplate = true
                            }

                            else -> {
                                null
                            }
                        }
                    }
                )
            }
            // Tombol Settings dengan warna gradien khusus
            item {
                AppButton(
                    text = "Setting ✨",
                    icon = Icons.Outlined.Psychology, // Mengganti ikon bintang dengan ikon psikologi/AI
                    gradientColors = listOf(Color(0xFF3B82F6), Color(0xFF9333EA)),
                    onClick = {
                        settingOnClick.invoke()
                    }
                )
            }
            // Tombol Profil yang membentang dua kolom
            item(span = { GridItemSpan(2) }) {
                AppButton(
                    text = "Update App",
                    icon = Icons.Outlined.Person,
                    buttonColor = null,
                    modifier = Modifier
                        .fillMaxWidth(), // Memastikan tombol ini membentang penuh di dua kolom
                    onClick = {
                        openAlertDialogUpdate = true
                    }
                )
            }
        }
        Spacer(Modifier.height(16.dp)) // Memberikan sedikit ruang di bagian bawah
    }

    if (openAlertDialogUpdate) {
        SimpleAlertDialog(
            onDismissRequest = {
                openAlertDialogUpdate = false
            },
            onConfirmation = {
                onEvent(HomeEvent.UpdateApplication)
                openAlertDialogUpdate = false
            },
            dialogTitle = stringResource(R.string.update_confirm_title),
            dialogText = stringResource(R.string.update_confirm_desc),
        )
    }

    if (openDialogChangeTemplate) {
        ChangeTemplateDialog(
            onDismissDialog = {
                openDialogChangeTemplate = false
            },
            onDialogSearchTemplateClick = {
                openDialogSearchTemplate = true
                openDialogChangeTemplate = false
            },
            onFromFlashDiskClick = {
                onEvent(HomeEvent.OnGetListFileFromUSB)
                openDialogChangeTemplateFlashdisk = true
                openDialogChangeTemplate = false
            }
        )
    }

    if (openDialogSearchTemplate) {
        DialogSearchTemplate(
            modifier = Modifier,
            state = state,
            onEvent = onEvent,
            sheetState = sheetState,
            onItemClick = { template ->
                onEvent(HomeEvent.OnPickTemplateResult(template.id ?: 0))
                scope.launch {
                    sheetState.hide()
                }.invokeOnCompletion {
                    if (!sheetState.isVisible) {
                        openDialogSearchTemplate = false
                    }
                }
            },
            onDismissDialog = {
                openDialogSearchTemplate = false
            }
        )
    }

    if (openDialogChangeTemplateFlashdisk) {
        ListFlashDiskBottomSheet(
            modifier = Modifier,
            state = state,
            onEvent = onEvent,
            sheetState = sheetState,
            onItemClick = {
                Toast.makeText(
                    context,
                    "Copy file $it ke Storage android",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onDismissDialog = {
                openDialogChangeTemplateFlashdisk = false
            }
        )
    }
}

// Konfigurasi untuk tombol navigasi
data class ButtonConfig(
    val text: String,
    val icon: ImageVector,
    val buttonColor: Color? = null,
    val gradientColors: List<Color>? = null
)

// Komponen Button yang dapat digunakan kembali
@Composable
fun AppButton(
    text: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    buttonColor: Color? = null,
    gradientColors: List<Color>? = null,
    onClick: () -> Unit = {}
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(120.dp) // Ukuran tombol agar konsisten
            .clip(RoundedCornerShape(16.dp))
            .shadow(8.dp, RoundedCornerShape(16.dp))
            .then(
                if (gradientColors != null) {
                    modifier.background(
                        brush = Brush.linearGradient(gradientColors)
                    )
                } else {
                    modifier.background(buttonColor ?: Color(0xFF2D3748))
                }
            ),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent, // Biarkan transparan agar gradien terlihat
            contentColor = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp), // Hapus elevation default
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = text, tint = Color.White, modifier = Modifier.size(32.dp))
            Spacer(Modifier.height(8.dp))
            Text(text = text, fontSize = 18.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Preview
@Composable
fun MyHomeScreenPreview() {
    HomeScreen(
        playOnClick = {},
        settingOnClick = {},
        onEvent = {},
        state = HomeState(),
        changeTemplateOnClick = {}
    )
}
