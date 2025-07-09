package com.sentuh.dsv2.presenter.ui.screen.splash

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.sentuh.dsv2.presenter.utils.AppUtils
import com.sentuh.dsv2.presenter.utils.rememberFileResource
import kotlinx.coroutines.delay

/**
 * @author riezky maisyar
 */

@Composable
fun SplashPreviewScreen(
    modifier: Modifier = Modifier,
    onNavigateToHomeScreen: () -> Unit,
    onNavigateToContentScreen: () -> Unit
) {
    var timerCountDown by remember { mutableIntStateOf(7) }
    val resources = AppUtils.isResourceEmptyOrElse()
    val context = LocalContext.current

    LaunchedEffect(key1 = timerCountDown) {
        while (timerCountDown > 0) {
            delay(1000)
            timerCountDown--
        }

        if (timerCountDown == 0) {
            if (resources) {
                onNavigateToHomeScreen.invoke()
                Toast.makeText(context, "Resource is empty", Toast.LENGTH_SHORT).show()
            } else {
                onNavigateToContentScreen.invoke()
            }
        }
    }
    Box(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Timer: $timerCountDown")
            Button(
                onClick = {
                  onNavigateToHomeScreen.invoke()
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Go to Home Screen"
                )
            }
        }
    }
}