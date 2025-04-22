package com.sentuh.dsv2.presenter.ui.screen.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sentuh.dsv2.BuildConfig
import com.sentuh.dsv2.presenter.ui.event.HomeEvent

/**
 * @author riezky maisyar
 */

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    playOnClick: () -> Unit,
    settingOnClick: () -> Unit,
    onEvent: (HomeEvent) -> Unit,
) {
    Box(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = {
                    playOnClick.invoke()
                }
            ) {
                Text(
                    text = "Play",
                )
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    settingOnClick.invoke()
                }
            ) {
                Text(
                    text = "Setting",
                )
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    onEvent(
                        HomeEvent.UpdateApplication
                    )
                }
            ) {
                Text(
                    text = "Update Aplikasi",
                )
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    onEvent(
                        HomeEvent.RefreshContent
                    )
                }
            ) {
                Text(
                    text = "Refresh Content",
                )
            }
        }

        Text(
            text = "Version: ${BuildConfig.VERSION_NAME}",
            modifier = Modifier
                .align(Alignment.BottomCenter),
            fontWeight = FontWeight.SemiBold
        )
    }
}