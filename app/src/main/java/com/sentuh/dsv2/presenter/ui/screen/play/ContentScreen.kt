package com.sentuh.dsv2.presenter.ui.screen.play

import android.util.Log
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import com.sentuh.dsv2.domain.model.FaceDetection
import com.sentuh.dsv2.presenter.ui.component.CarouselItem
import com.sentuh.dsv2.presenter.ui.event.HomeEvent
import com.sentuh.dsv2.presenter.ui.state.MainState
import com.sentuh.dsv2.presenter.utils.convertFromTimeToMinute
import com.sentuh.dsv2.presenter.utils.rememberFileResource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.minutes

/**
 * @author riezky maisyar
 */

@Composable
fun ContentScreen(
    modifier: Modifier = Modifier,
    state: MainState,
    onEvent: (HomeEvent) -> Unit
) {
    val pageCount = state.contentState.listLayout?.size ?: 1

    val pagerState = remember(state.contentState.listLayout) {
        PagerState(pageCount = { pageCount })
    }

    // Pastikan currentPage valid
    LaunchedEffect(pageCount) {
        if (pagerState.currentPage >= pageCount) {
            pagerState.scrollToPage(0)
        }
    }

    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
    var sourceForGetTimeDelay by remember { mutableStateOf("") }

    val currentItem = remember(
        pagerState.currentPage,
        state.contentState,
        state.isActiveCampaign
    ) {
        state.contentState.listLayout?.get(pagerState.currentPage)
    }

    HorizontalPager( //        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 12.dp),
        modifier = modifier,
        state = pagerState, //        pageSpacing = 16.dp,
    ) { index: Int ->
        val itemLayout = remember(state.contentState, index) {
            state.contentState.listLayout?.get(index)
        }

        println("index content pager $index")
        println("pagerState currentPage ${pagerState.currentPage}")

        val backgroundResource = rememberFileResource(
            nameFile = itemLayout?.backgroundImage.orEmpty(),
            isCampaignActive = state.isActiveCampaign
        )

        Card(
            modifier = modifier,
            shape = RectangleShape,
            colors = CardDefaults.cardColors(containerColor = Color.LightGray)
        ) {
            Log.d("ComposeExt", "rememberFileResource: ${itemLayout?.backgroundImage.orEmpty()}, isCampaignActive: ${state.isActiveCampaign}")
            Log.d("ContentScreen", "Background Image Resource: ${backgroundResource?.absolutePath}")

            if (pagerState.currentPage == index) {
                CarouselItem(
                    modifier = modifier
                        /*.carouselVisualPosition(index, pagerState)*/,
                    backgroundColor = itemLayout?.backgroundColor,
                    itemLayout = itemLayout,
                    backgroundLayoutImage = backgroundResource,
                    isCampaignActive = state.isActiveCampaign,
                    rssFeed = state.rssFeedTemplate,
                    onEvent = onEvent
                ) { player ->
                    player.playWhenReady = true
                }
            } else {
                CarouselItem(
                    modifier = modifier
                        /*.carouselVisualPosition(index, pagerState)*/,
                    backgroundColor = itemLayout?.backgroundColor,
                    itemLayout = itemLayout,
                    backgroundLayoutImage = backgroundResource,
                    isCampaignActive = state.isActiveCampaign,
                    rssFeed = state.rssFeedTemplate,
                    onEvent = onEvent
                ) { player ->
                    player.playWhenReady = false
                }
            }
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        launch {
            snapshotFlow { isDragged }.collect { isDragged ->
                if (isDragged.not()) {
                    launch {
                        with(pagerState) {
                            val timeDelay = currentItem?.time?.convertFromTimeToMinute()
                            delay(timeDelay?.minutes ?: 5.minutes)
                            val target = if (currentPage < pageCount - 1) currentPage + 1 else 0

                            runCatching {
                                /*animateScrollToPage(
                                    page = target,
                                    animationSpec = tween(
                                        durationMillis = 0,
                                        easing = LinearOutSlowInEasing,
                                    ),
                                    pageOffsetFraction = 0.0f
                                )*/
                                scrollToPage(
                                    page = target,
                                )
                            }
                        }
                    }
                }
            }
        }

        launch {
            val resourcesId = currentItem?.data?.flatMap {
                it.resources?.map { res -> res.id.toString() } ?: emptyList()
            }

            val currentContent = FaceDetection(
                templateId = state.contentState.contentTemplateId.toString(),
                deviceId = state.contentState.deviceId.toString(),
                resourcesId = resourcesId ?: emptyList()
            )

            onEvent(
                HomeEvent.OnSaveCurrentContentToInternalStorage(
                    currentContent
                )
            )
        }
    }
}