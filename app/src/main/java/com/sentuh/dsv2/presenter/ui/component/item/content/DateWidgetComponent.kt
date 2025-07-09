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
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Duration.Companion.hours

/**
 * @author riezky maisyar
 */

@Composable
fun DateWidgetComponent(
    modifier: Modifier = Modifier,
    dataDate: File? = null
) {
    var clockState by remember { mutableStateOf("") }
    var dataDateState by remember { mutableStateOf<ClockDateWidget?>(null) }

    LaunchedEffect(Unit) {
        launch(Dispatchers.IO) {
            while (true) {
                val formattedTime = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale("in", "ID"))
                clockState = formattedTime.format(LocalDate.now())
                delay(1.hours)
            }
        }

        launch {
            dataDateState = Json.decodeFromString<ClockDateWidget>(dataDate?.readText() ?: "")
        }
    }


    Text(
        modifier = modifier
            .widthIn(32.dp)
            .background(
                Color(dataDateState?.backgroundColor?.toColorInt() ?: Color(0x00000000).toArgb())
            ),
        text = clockState,
        color = Color(dataDateState?.textColor?.toColorInt() ?: Color(0xFF000000).toArgb()),
        fontSize = dataDateState?.fontSize?.toFloat()?.sp ?: 12.sp,
        lineHeight = 18.sp
    )
}

@Preview(showBackground = true)
@Composable
private fun ClockWidgetComponentPreview() {
    MaterialTheme {
        DateWidgetComponent()
    }
}