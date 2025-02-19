package com.sentuh.dsv2.presenter.utils

import androidx.compose.runtime.Composable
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