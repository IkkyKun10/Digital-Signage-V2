package com.sentuh.dsv2.presenter.ui.component.item.content

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import java.io.File

/**
 * @author riezky maisyar
 */

@RequiresApi(Build.VERSION_CODES.P)
@Composable
fun GiftScreenComponent(
    modifier: Modifier = Modifier,
    giftFile: File
) {
    val context = LocalContext.current

    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(giftFile)
            .decoderFactory(ImageDecoderDecoder.Factory())
            .build(),
        contentDescription = null,
        modifier = modifier
    )
}