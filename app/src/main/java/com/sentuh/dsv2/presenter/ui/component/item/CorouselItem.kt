package com.sentuh.dsv2.presenter.ui.component.item

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import coil.compose.SubcomposeAsyncImage
import com.sentuh.dsv2.data.utils.TypeResource
import com.sentuh.dsv2.domain.model.LayoutDomain
import com.sentuh.dsv2.domain.model.RunningTextDomain
import com.sentuh.dsv2.presenter.ui.component.item.content.ImageScreenComponent
import com.sentuh.dsv2.presenter.ui.component.item.content.RunningTextComponent
import com.sentuh.dsv2.presenter.ui.component.item.content.VideoPlayer
import com.sentuh.dsv2.presenter.utils.pxToDp
import com.sentuh.dsv2.presenter.utils.rememberFileResource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

/**
 * @author riezky maisyar
 */

@Composable
fun CorouselItem(
    modifier: Modifier = Modifier,
    urlImage: String,
    itemLayout: LayoutDomain? = null,
    autoScrollDuration: Long = 3000,
    player: (Player) -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        SubcomposeAsyncImage(
            model = urlImage,
            contentDescription = null,
            loading = {
                CircularProgressIndicator(
                    modifier = Modifier
                        .wrapContentSize()
                        .align(Alignment.Center)
                        .size(50.dp),
                )
            },
            modifier = Modifier
                .fillMaxSize(),
            contentScale = ContentScale.FillHeight
        )
        itemLayout?.data?.forEachIndexed { index, dataDomain ->
            val pagerState = rememberPagerState {
                dataDomain.resources?.size ?: 1
            }

            if (pagerState.pageCount > 1) {
                HorizontalPager(
                    modifier = Modifier
                        .offset(
                            pxToDp(dataDomain.x?.toFloat() ?: 1.0f),
                            pxToDp(dataDomain.y?.toFloat() ?: 1.0f)
                        )
                        .width(pxToDp(dataDomain.width?.toFloat() ?: 0f))
                        .height(pxToDp(dataDomain.height?.toFloat() ?: 0f))
                        .background(Color.Red),
                    state = pagerState,
                ) { idx ->
                    val resource = dataDomain.resources?.get(idx)
                    val fileResource = rememberFileResource(resource?.resource.orEmpty())

                    when {
                        resource?.resource?.endsWith(TypeResource.JPG.value) == true -> {
                            val isDragged by pagerState.interactionSource.collectIsDraggedAsState()

                            if (isDragged.not()) {
                                with(pagerState) {
                                    var currentPageKey by remember { mutableIntStateOf(0) }
                                    LaunchedEffect(currentPageKey) {
                                        launch {
                                            delay(timeMillis = autoScrollDuration)
                                            val nextPage = (currentPage + 1).mod(pagerState.pageCount)
                                            animateScrollToPage(page = nextPage)
                                            currentPageKey = nextPage
                                        }
                                    }
                                }
                            }

                            ImageScreenComponent(
                                fileResource = fileResource,
                                modifier = Modifier
                                    .fillMaxSize()
                            )
                        }

                        resource?.resource?.endsWith(TypeResource.MP4.value) == true -> {
                            VideoPlayer(
                                modifier = Modifier
                                    .fillMaxSize(),
                                videoFile = fileResource,
                                playerView = player
                            )
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .offset(
                            pxToDp(dataDomain.x?.toFloat() ?: 1.0f),
                            pxToDp(dataDomain.y?.toFloat() ?: 1.0f)
                        )
                        .width(pxToDp(dataDomain.width?.toFloat() ?: 0f))
                        .height(pxToDp(dataDomain.height?.toFloat() ?: 0f))
                        .background(Color.Red),
                ) {
                    when {
                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.JPG.value) == true -> {
                            val fileResource = rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty())

                            ImageScreenComponent(
                                fileResource = fileResource
                            )
                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.PNG.value) == true -> {
                            val fileResource = rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty())
                            ImageScreenComponent(
                                fileResource = fileResource
                            )
                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.JPEG.value) == true -> {
                            val fileResource = rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty())
                            ImageScreenComponent(
                                fileResource = fileResource
                            )
                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.MP4.value) == true -> {

                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.MKV.value) == true -> {

                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.TXT.value) == true -> {
                            val fileResource = rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty())

                            val jsonOption = remember {
                                Json {
                                    encodeDefaults = true
                                    prettyPrint = true
                                }
                            }

                            val modelDomain = fileResource?.readText()
                                ?.let { jsonOption.decodeFromString<RunningTextDomain>(it) }

                            modelDomain?.let {
                                RunningTextComponent(
                                    data = it,
                                    modifier = Modifier
                                        .fillMaxSize()
                                )
                            }
                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.PDF.value) == true -> {

                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.DATE.value) == true -> {

                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.CLOCK.value) == true -> {

                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.MP3.value) == true -> {

                        }
                    }
                }
            }
        }
    }
}