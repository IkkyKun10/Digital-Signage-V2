package com.sentuh.dsv2.presenter.ui.component.item

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage

/**
 * @author riezky maisyar
 */

@Composable
fun CorouselItem(
    modifier: Modifier = Modifier,
    urlImage: String
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        SubcomposeAsyncImage(
            model = urlImage,
            contentDescription = null,
            loading = {
                CircularProgressIndicator(
                    modifier = Modifier
                        .wrapContentSize()
                        .align(Alignment.Center)
                        .size(16.dp),
                )
            },
            modifier = Modifier
                .fillMaxSize(),
            contentScale = ContentScale.FillHeight
        )
    }
}