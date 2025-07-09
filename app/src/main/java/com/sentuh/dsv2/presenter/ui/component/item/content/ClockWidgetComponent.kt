package com.sentuh.dsv2.presenter.ui.component.item.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import com.sentuh.dsv2.data.remote.model.ClockDateWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.io.File
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.time.Duration.Companion.seconds

/**
 * @author riezky maisyar
 */

@Composable
fun ClockWidgetComponent(
    modifier: Modifier = Modifier,
    dataClock: File? = null
) {
    var clockState by remember { mutableStateOf("12:00:00") }
    var dataClockState by remember { mutableStateOf<ClockDateWidget?>(null) }

    LaunchedEffect(Unit) {
        launch(Dispatchers.IO) {
            while (true) {
                val formattedTime = DateTimeFormatter.ofPattern("HH:mm:ss")
                clockState = formattedTime.format(LocalTime.now())
                delay(1.seconds)
            }
        }

        launch {
            dataClockState = Json.decodeFromString<ClockDateWidget>(dataClock?.readText() ?: "")
        }
    }


    Text(
        modifier = modifier
            .widthIn(32.dp)
            .background(
                Color(dataClockState?.backgroundColor?.toColorInt() ?: Color(0x00000000).toArgb())
            ),
        text = clockState,
        color = Color(dataClockState?.textColor?.toColorInt() ?: Color(0xFF000000).toArgb()),
        fontSize = dataClockState?.fontSize?.toFloat()?.sp ?: 12.sp,
        lineHeight = 18.sp
    )
}

@Preview(showBackground = true)
@Composable
private fun ClockWidgetComponentPreview() {
    MaterialTheme {
        ClockWidgetComponent()
    }
}