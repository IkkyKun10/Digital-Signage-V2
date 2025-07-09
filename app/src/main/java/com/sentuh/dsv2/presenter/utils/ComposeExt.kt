package com.sentuh.dsv2.presenter.utils

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import com.sentuh.dsv2.data.utils.FileUtils
import java.io.File

/**
 * @author riezky maisyar
 */

@Composable
fun pxToDp(px: Float) : Dp {
    val density = LocalDensity.current
    return with(density) { px.toDp() }
}

@Composable
fun rememberFileResource(nameFile: String) : File? {
    return if (nameFile.isNotBlank()) {
        val myFile = File("${FileUtils.dirResource}/$nameFile")
        if (myFile.exists()) {
            rememberSaveable { myFile }
        } else null
    } else null
}

@Composable
fun Long.convertToText(): String {
    val sec = this / 1000
    val minutes = sec / 60
    val seconds = sec % 60

    val minutesString = if (minutes < 10) {
        "0$minutes"
    } else {
        minutes.toString()
    }
    val secondsString = if (seconds < 10) {
        "0$seconds"
    } else {
        seconds.toString()
    }
    return "$minutesString:$secondsString"
}

@Composable
fun isKeyboardOpen(): State<Boolean> {
    return rememberUpdatedState(WindowInsets.ime.getBottom(LocalDensity.current) > 0)
}