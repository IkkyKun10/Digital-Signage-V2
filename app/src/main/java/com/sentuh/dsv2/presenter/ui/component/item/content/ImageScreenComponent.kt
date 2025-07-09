package com.sentuh.dsv2.presenter.ui.component.item.content

import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import java.io.File

/**
 * @author riezky maisyar
 */

@Composable
fun ImageScreenComponent(
    modifier: Modifier = Modifier,
    fileResource: File?
) {
    val context = LocalContext.current

    fileResource?.let {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(it)
                .crossfade(true)
                .build(),
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.FillBounds
        )
    }
}