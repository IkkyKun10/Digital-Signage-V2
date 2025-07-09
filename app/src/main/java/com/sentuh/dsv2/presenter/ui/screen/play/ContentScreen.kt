package com.sentuh.dsv2.presenter.ui.screen.play

import android.util.Log
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import com.sentuh.dsv2.domain.model.DownloadContentDomain
import com.sentuh.dsv2.presenter.ui.component.CarouselItem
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
    dataContent: DownloadContentDomain,
) {
    val pagerState = rememberPagerState {
        dataContent.listLayout?.size ?: 1
    }

    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
    var sourceForGetTimeDelay by remember { mutableStateOf("") }

    HorizontalPager(
//        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 12.dp),
        modifier = modifier,
        state = pagerState,
//        pageSpacing = 16.dp,
    ) { index: Int ->
        val itemLayout = remember(dataContent) {
            dataContent.listLayout?.get(index)
        }
        val currentItem = remember(dataContent) {
            dataContent.listLayout?.get(pagerState.currentPage)
        }

        currentItem?.let {
            it.time?.let { time ->
                sourceForGetTimeDelay = time
            }
        }

        println("index content pager $index")
        println("pagerState currentPage ${pagerState.currentPage}")

        Card(
            modifier = modifier,
            shape = RectangleShape,
            colors = CardDefaults.cardColors(containerColor = Color.LightGray)
        ) {
            if (pagerState.currentPage == index) {
                val backgroundResource = rememberFileResource(itemLayout?.backgroundImage.orEmpty())
                Log.d("ContentScreen", "Background Image Resource: ${backgroundResource?.absolutePath}")
                CarouselItem(
                    modifier = modifier
                        /*.carouselVisualPosition(index, pagerState)*/,
                    backgroundColor = itemLayout?.backgroundColor,
                    itemLayout = itemLayout,
                    backgroundLayoutImage = backgroundResource
                ) { player ->
                    player.playWhenReady = true
                }
            } else {
                val backgroundResource = rememberFileResource(itemLayout?.backgroundImage.orEmpty())

                CarouselItem(
                    modifier = modifier
                        /*.carouselVisualPosition(index, pagerState)*/,
                    backgroundColor = itemLayout?.backgroundColor,
                    itemLayout = itemLayout,
                    backgroundLayoutImage = backgroundResource
                ) { player ->
                    player.playWhenReady = false
                }
            }
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        snapshotFlow { isDragged }.collect { isDragged ->
            if (isDragged.not()) {
                launch {
                    with(pagerState) {
                        val timeDelay = sourceForGetTimeDelay.convertFromTimeToMinute()
                        delay(timeDelay.minutes)
                        val target = if (currentPage < pageCount - 1) currentPage + 1 else 0

                        runCatching {
//                            animateScrollToPage(
//                                page = target,
//                                animationSpec = tween(
//                                    durationMillis = 0,
//                                    easing = LinearOutSlowInEasing,
//                                ),
//                                pageOffsetFraction = 0.0f
//                            )
                            scrollToPage(
                                page = target,
                            )
                        }
                    }
                }
            }
        }
    }
}