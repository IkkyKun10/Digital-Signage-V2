package com.sentuh.dsv2.presenter.ui.component.item

import android.os.Build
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.sentuh.dsv2.domain.model.RunningTextDomain
import com.sentuh.dsv2.presenter.ui.component.item.content.GiftScreenComponent
import com.sentuh.dsv2.presenter.ui.component.item.content.ImageScreenComponent
import com.sentuh.dsv2.presenter.ui.component.item.content.MediaMp3PlayerComponent
import com.sentuh.dsv2.presenter.ui.component.item.content.OfficeDocumentViewerComponent
import com.sentuh.dsv2.presenter.ui.component.item.content.PdfViewer
import com.sentuh.dsv2.presenter.ui.component.item.content.RunningTextComponent
import com.sentuh.dsv2.presenter.ui.component.item.content.VideoPlayer
import com.sentuh.dsv2.presenter.ui.component.item.content.WebviewScreen
import com.sentuh.dsv2.presenter.utils.pxToDp
import com.sentuh.dsv2.presenter.utils.rememberFileResource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.io.File

/**
 * @author riezky maisyar
 */

@Composable
fun CarouselItem(
    modifier: Modifier = Modifier,
    backgroundColor: String?,
    backgroundLayoutImage: File? = null,
    itemLayout: LayoutDomain? = null,
    autoScrollDuration: Long = 3000,
    player: (Player) -> Unit
) {
    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(
                    if (backgroundColor?.isNotBlank() == true) {
                        Color(backgroundColor.toColorInt())
                    } else {
                        Color.LightGray
                    }
                )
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
                    val resource = remember(dataDomain.resources) {
                        dataDomain.resources?.get(idx)
                    }
                    val fileResource = rememberFileResource(resource?.resource.orEmpty())

                    when {
                        resource?.resource?.endsWith(TypeResource.JPG.value) == true -> {
                            // fitur auto scrolling ini seharusnya di taruh di scope yang sama dengan fileResource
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

                        resource?.resource?.endsWith(TypeResource.MKV.value) == true -> {
                            VideoPlayer(
                                modifier = Modifier
                                    .fillMaxSize(),
                                videoFile = fileResource,
                                playerView = player
                            )
                        }

                        resource?.resource?.endsWith(TypeResource.PNG.value) == true -> {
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

                        resource?.resource?.endsWith(TypeResource.JPEG.value) == true -> {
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
                                        .padding(paddingValues = PaddingValues(horizontal = 32.dp))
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
                                OfficeDocumentViewerComponent(
                                    officeFile = it,
                                    modifier = Modifier
                                        .fillMaxSize()
                                )
                            }
                        }

                        resource?.resource?.endsWith(TypeResource.PPT.value) == true -> {
                            fileResource?.let {
                                OfficeDocumentViewerComponent(
                                    officeFile = it,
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

                            val fileResource =
                                rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty())

                            fileResource?.let {
                                MediaMp3PlayerComponent(
                                    mp3File = it,
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .fillMaxWidth()
                                        .padding(paddingValues = PaddingValues(horizontal = 32.dp))
                                )
                            }
                        }

                        dataDomain
                            .resources
                            ?.firstOrNull()
                            ?.resource
                            ?.endsWith(TypeResource.HTML.value) == true -> {
                            val fileResource =
                                rememberFileResource(dataDomain.resources.firstOrNull()?.resource.orEmpty() + ".html")
                            println("memanggil webview ${fileResource?.absolutePath}")

                            fileResource?.let {
                                WebviewScreen(
                                    modifier = Modifier
                                        .fillMaxSize(),
                                    file = fileResource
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
                            ?.endsWith(TypeResource.PPT.value) == true -> {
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