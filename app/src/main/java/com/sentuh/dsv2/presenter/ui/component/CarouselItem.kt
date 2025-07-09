package com.sentuh.dsv2.presenter.ui.component

import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.media3.common.Player
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.sentuh.dsv2.data.utils.TypeResource
import com.sentuh.dsv2.domain.model.LayoutDomain
import com.sentuh.dsv2.domain.model.ResourceDomain
import com.sentuh.dsv2.domain.model.RunningTextDomain
import com.sentuh.dsv2.presenter.ui.component.item.content.ClockWidgetComponent
import com.sentuh.dsv2.presenter.ui.component.item.content.DateWidgetComponent
import com.sentuh.dsv2.presenter.ui.component.item.content.GiftScreenComponent
import com.sentuh.dsv2.presenter.ui.component.item.content.ImageScreenComponent
import com.sentuh.dsv2.presenter.ui.component.item.content.MediaMp3PlayerComponent
import com.sentuh.dsv2.presenter.ui.component.item.content.OfficeDocumentViewerComponent
import com.sentuh.dsv2.presenter.ui.component.item.content.PdfViewer
import com.sentuh.dsv2.presenter.ui.component.item.content.PptxToImageComponent
import com.sentuh.dsv2.presenter.ui.component.item.content.RunningTextComponent
import com.sentuh.dsv2.presenter.ui.component.item.content.VideoPlayer
import com.sentuh.dsv2.presenter.ui.component.item.content.WebviewScreen
import com.sentuh.dsv2.presenter.utils.pxToDp
import com.sentuh.dsv2.presenter.utils.rememberFileResource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.seconds

/**
 * @author riezky maisyar
 */

@Composable
fun CarouselItem(
    modifier: Modifier = Modifier,
    backgroundColor: String?,
    backgroundLayoutImage: File?,
    itemLayout: LayoutDomain? = null,
    autoScrollDuration: Long = 8000,
    player: (Player) -> Unit
) {
    val context = LocalContext.current
    val backgroundResource = backgroundLayoutImage
        ?: if (backgroundColor?.isNotBlank() == true) {
            Color(backgroundColor.toColorInt())
        } else {
            Color.LightGray
        }

    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(backgroundResource)
                .crossfade(true)
                .build(),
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
            contentScale = ContentScale.FillBounds
        )

        itemLayout?.data?.forEachIndexed { index, dataDomain ->
            val pagerState = rememberPagerState {
                dataDomain.resources?.size ?: 1
            }

            if (pagerState.pageCount > 1) {
                val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
                var dataResourceForCheckStatusDragged by remember { mutableStateOf<ResourceDomain?>(null) }
                var durationVideo by remember { mutableLongStateOf(0L) }

                HorizontalPager(
                    modifier = Modifier
                        .offset(
                            pxToDp(dataDomain.x?.toFloat() ?: 1.0f),
                            pxToDp(dataDomain.y?.toFloat() ?: 1.0f)
                        )
                        .width(pxToDp(dataDomain.width?.toFloat() ?: 0f))
                        .height(pxToDp(dataDomain.height?.toFloat() ?: 0f))
                        .background(Color.Transparent),
                    state = pagerState,
                ) { idx ->
                    val resource = remember(dataDomain.resources) {
                        dataDomain.resources?.get(idx)
                    }

                    dataResourceForCheckStatusDragged = dataDomain.resources?.get(pagerState.currentPage)

                    val fileResource = rememberFileResource(resource?.resource.orEmpty())

                    when {
                        resource?.resource?.endsWith(TypeResource.JPG.value) == true -> {
                            // fitur auto scrolling ini seharusnya di taruh di scope yang sama dengan fileResource

                            ImageScreenComponent(
                                fileResource = fileResource,
                                modifier = Modifier
                                    .fillMaxSize()
                            )
                        }

                        resource?.resource?.endsWith(TypeResource.MP4.value) == true -> {
                            if (pagerState.currentPage == idx) {
                                VideoPlayer(
                                    modifier = Modifier
                                        .fillMaxSize(),
                                    videoFile = fileResource,
                                    playerView = player,
                                    duration = {
                                        durationVideo = it
                                        val minutes = TimeUnit.MILLISECONDS.toMinutes(it)
                                        val seconds = TimeUnit.MILLISECONDS.toSeconds(it) % 60
                                        Log.d("Carousel Item", "Duration Video .mp4 $minutes:$seconds")
                                    }
                                )
                            } else {
                                VideoPlayer(
                                    modifier = Modifier
                                        .fillMaxSize(),
                                    videoFile = fileResource,
                                    playerView = {
                                        it.playWhenReady = false
                                    },
                                    duration = {
                                        val minutes = TimeUnit.MILLISECONDS.toMinutes(it)
                                        val seconds = TimeUnit.MILLISECONDS.toSeconds(it) % 60
                                        Log.d("Carousel Item", "Duration Video .mp4 $minutes:$seconds")
                                    }
                                )
                            }
                        }

                        resource?.resource?.endsWith(TypeResource.MKV.value) == true -> {
                            if (pagerState.currentPage == idx) {
                                VideoPlayer(
                                    modifier = Modifier
                                        .fillMaxSize(),
                                    videoFile = fileResource,
                                    playerView = player,
                                    duration = {
                                        durationVideo = it
                                        val minutes = TimeUnit.MILLISECONDS.toMinutes(it)
                                        val seconds = TimeUnit.MILLISECONDS.toSeconds(it) % 60
                                        Log.d("Carousel Item", "Duration Video .mkv $minutes:$seconds")
                                    }
                                )
                            } else {
                                VideoPlayer(
                                    modifier = Modifier
                                        .fillMaxSize(),
                                    videoFile = fileResource,
                                    playerView = {
                                        it.playWhenReady = false
                                    },
                                    duration = {
                                        val minutes = TimeUnit.MILLISECONDS.toMinutes(it)
                                        val seconds = TimeUnit.MILLISECONDS.toSeconds(it) % 60
                                        Log.d("Carousel Item", "Duration Video .mkv $minutes:$seconds")
                                    }
                                )
                            }

                        }

                        resource?.resource?.endsWith(TypeResource.PNG.value) == true -> {
                            ImageScreenComponent(
                                fileResource = fileResource,
                                modifier = Modifier
                                    .fillMaxSize()
                            )
                        }

                        resource?.resource?.endsWith(TypeResource.JPEG.value) == true -> {
                            ImageScreenComponent(
                                fileResource = fileResource,
                                modifier = Modifier
                                    .fillMaxSize()
                            )
                        }

                        resource?.resource?.endsWith(TypeResource.PDF.value) == true -> {
                            fileResource?.let {
                                PdfViewer(
                                    pdfFile = it,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Gray)
                                )
                            }
                        }

                        resource?.resource?.endsWith(TypeResource.MP3.value) == true -> {
                            fileResource?.let {
                                MediaMp3PlayerComponent(
                                    mp3File = it,
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .fillMaxWidth()
                                        .padding(paddingValues = PaddingValues(horizontal = 32.dp)),
                                    duration = {
                                        val minutes = TimeUnit.MILLISECONDS.toMinutes(it)
                                        val seconds = TimeUnit.MILLISECONDS.toSeconds(it) % 60
                                        Log.d("Carousel Item", "Duration Music .mp3 $minutes:$seconds")
                                    }
                                )
                            }
                        }

                        resource?.resource?.endsWith(TypeResource.GIF.value) == true -> {
                            fileResource?.let {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                    GiftScreenComponent(
                                        giftFile = it,
                                        modifier = Modifier
                                            .fillMaxSize()
                                    )
                                } else Toast.makeText(
                                    context,
                                    "Version not support for use Gift format",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }

                        resource?.resource?.endsWith(TypeResource.EXCEL.value) == true -> {
                            fileResource?.let {
                                OfficeDocumentViewerComponent(
                                    officeFile = it,
                                    modifier = Modifier
                                        .fillMaxSize()
                                )
                            }
                        }

                        resource?.resource?.endsWith(TypeResource.PPTX.value) == true -> {
                            fileResource?.let {
                                PptxToImageComponent(
                                    filePath = it.absolutePath,
                                    modifier = Modifier
                                        .fillMaxSize()
                                )
                            }
                        }

                        resource?.resource?.endsWith(TypeResource.PPT.value) == true -> {
                            fileResource?.let {
                                PptxToImageComponent(
                                    filePath = it.absolutePath,
                                    modifier = Modifier
                                        .fillMaxSize()
                                )
                            }
                        }

                        resource?.resource?.endsWith(TypeResource.DOC.value) == true -> {
                            fileResource?.let {
                                OfficeDocumentViewerComponent(
                                    officeFile = it,
                                    modifier = Modifier
                                        .fillMaxSize()
                                )
                            }
                        }

                        resource?.resource?.endsWith(TypeResource.DOCX.value) == true -> {
                            fileResource?.let {
                                OfficeDocumentViewerComponent(
                                    officeFile = it,
                                    modifier = Modifier
                                        .fillMaxSize()
                                )
                            }
                        }

                        resource?.resource?.endsWith(TypeResource.HTML.value) == true -> {}

                        resource?.resource?.endsWith(TypeResource.CLOCK.value) == true -> {
                            ClockWidgetComponent(
                                modifier = Modifier
                                    .fillMaxSize(),
                                dataClock = fileResource
                            )
                        }

                        resource?.resource?.endsWith(TypeResource.DATE.value) == true -> {
                            DateWidgetComponent(
                                modifier = Modifier
                                    .fillMaxSize(),
                                dataDate = fileResource
                            )
                        }
                    }
                }

                LaunchedEffect(pagerState.currentPage) {
                    snapshotFlow { isDragged }.collect { isDragged ->
                        if (isDragged.not()) {
                            launch {
                                delay(2.seconds)
                                with(pagerState) {
                                    when {
                                        dataResourceForCheckStatusDragged?.resource?.endsWith(TypeResource.MP4.value) == true -> {
                                            val timeVideo = TimeUnit.MILLISECONDS.toSeconds(durationVideo)
                                            delay(timeVideo.seconds)
                                        }
                                        dataResourceForCheckStatusDragged?.resource?.endsWith(TypeResource.MKV.value) == true -> {
                                            val timeVideo = TimeUnit.MILLISECONDS.toSeconds(durationVideo)
                                            delay(timeVideo.seconds)
                                        }
                                        else -> {
                                            dataResourceForCheckStatusDragged?.waktu?.let {
                                                if (it <= 30) {
                                                    delay(30.seconds)
                                                } else {
                                                    delay(it.seconds)
                                                }
                                            } ?: delay(30.seconds)
                                        }
                                    }
                                    val target = if (currentPage < pageCount - 1) currentPage + 1 else 0

                                    runCatching {
//                                        animateScrollToPage(
//                                            page = target,
//                                            animationSpec = tween(
//                                                durationMillis = 0,
//                                                easing = LinearOutSlowInEasing,
//                                            ),
//                                            pageOffsetFraction = 0.0f
//                                        )
                                        scrollToPage(
                                            page = target
                                        )
                                    }
                                }
                            }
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
                        .background(Color.Transparent),
                ) {
                    when {
                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.JPG.value) == true -> {
                            val fileResource =
                                rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty())

                            ImageScreenComponent(
                                fileResource = fileResource
                            )
                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.PNG.value) == true -> {
                            val fileResource =
                                rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty())
                            ImageScreenComponent(
                                fileResource = fileResource
                            )
                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.JPEG.value) == true -> {
                            val fileResource =
                                rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty())
                            ImageScreenComponent(
                                fileResource = fileResource
                            )
                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.MP4.value) == true -> {

                            val fileResource =
                                rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty())

                            VideoPlayer(
                                modifier = Modifier
                                    .fillMaxSize(),
                                videoFile = fileResource,
                                playerView = player,
                                duration = {
                                    val minutes = TimeUnit.MILLISECONDS.toMinutes(it)
                                    val seconds = TimeUnit.MILLISECONDS.toSeconds(it) % 60
                                    Log.d("Carousel Item", "Duration Video .mp4 $minutes:$seconds")
                                }
                            )
                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.MKV.value) == true -> {

                            val fileResource =
                                rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty())

                            VideoPlayer(
                                modifier = Modifier
                                    .fillMaxSize(),
                                videoFile = fileResource,
                                playerView = player,
                                duration = {
                                    val minutes = TimeUnit.MILLISECONDS.toMinutes(it)
                                    val seconds = TimeUnit.MILLISECONDS.toSeconds(it) % 60
                                    Log.d("Carousel Item", "Duration Video .mp4 $minutes:$seconds")
                                }
                            )
                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.TXT.value) == true -> {
                            val fileResource =
                                rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty())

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
                            val fileResource =
                                rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty())

                            fileResource?.let {
                                PdfViewer(
                                    pdfFile = it,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Gray)
                                )
                            }
                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.DATE.value) == true -> {
                            val fileResource =
                                rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty())

                            DateWidgetComponent(
                                modifier = Modifier
                                    .fillMaxSize(),
                                dataDate = fileResource
                            )
                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.CLOCK.value) == true -> {
                            val fileResource =
                                rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty())

                            ClockWidgetComponent(
                                modifier = Modifier
                                    .fillMaxSize(),
                                dataClock = fileResource
                            )
                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.MP3.value) == true -> {

                            val fileResource =
                                rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty())

                            fileResource?.let {
                                MediaMp3PlayerComponent(
                                    mp3File = it,
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .fillMaxWidth()
                                        .padding(paddingValues = PaddingValues(horizontal = 32.dp)),
                                    duration = {
                                        val minutes = TimeUnit.MILLISECONDS.toMinutes(it)
                                        val seconds = TimeUnit.MILLISECONDS.toSeconds(it) % 60
                                        Log.d("Carousel Item", "Duration Music .mp3 $minutes:$seconds")
                                    }
                                )
                            }
                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.HTML.value) == true -> {
                            var isLoading by remember { mutableStateOf(false) }
                            val fileResource =
                                rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty() + ".html")
                            println("memanggil webview ${fileResource?.absolutePath}")

                            fileResource?.let {
                                WebviewScreen(
                                    modifier = Modifier
                                        .fillMaxSize(),
                                    file = fileResource,
                                    isLoadingPage = {
                                        isLoading = it
                                    }
                                )
                            }

                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.GIF.value) == true -> {
                            val fileResource =
                                rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty())

                            fileResource?.let {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                    GiftScreenComponent(
                                        giftFile = it,
                                        modifier = Modifier
                                            .fillMaxSize()
                                    )
                                } else Toast.makeText(
                                    context,
                                    "Version not support for use Gift format",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.PPTX.value) == true -> {
                            val fileResource =
                                rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty())

                            fileResource?.let {
                                PptxToImageComponent(
                                    filePath = it.absolutePath,
                                    modifier = Modifier
                                        .fillMaxSize()
                                )
                            }
                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.PPT.value) == true -> {
                            val fileResource =
                                rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty())

                            fileResource?.let {
                                PptxToImageComponent(
                                    filePath = it.absolutePath,
                                    modifier = Modifier
                                        .fillMaxSize()
                                )
                            }
                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.EXCEL.value) == true -> {
                            val fileResource =
                                rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty())

                            fileResource?.let {
                                OfficeDocumentViewerComponent(
                                    officeFile = it,
                                    modifier = Modifier
                                        .fillMaxSize()
                                )
                            }
                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.DOCX.value) == true -> {
                            val fileResource =
                                rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty())

                            fileResource?.let {
                                OfficeDocumentViewerComponent(
                                    officeFile = it,
                                    modifier = Modifier
                                        .fillMaxSize()
                                )
                            }
                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.DOC.value) == true -> {
                            val fileResource =
                                rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty())

                            fileResource?.let {
                                OfficeDocumentViewerComponent(
                                    officeFile = it,
                                    modifier = Modifier
                                        .fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}