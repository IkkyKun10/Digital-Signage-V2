package com.sentuh.dsv2.presenter.ui.screen.play

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sentuh.dsv2.domain.model.DownloadContentDomain
import com.sentuh.dsv2.presenter.ui.component.item.CarouselItem
import com.sentuh.dsv2.presenter.utils.carouselTransition

/**
 * @author riezky maisyar
 */

@Composable
fun ContentScreen(
    modifier: Modifier = Modifier,
    dataContent: DownloadContentDomain,
) {
    val listImage = remember {
        listOf(
            "https://w0.peakpx.com/wallpaper/471/983/HD-wallpaper-anime-anime-girls-digital-art-artwork-portrait-display-vertical-2d-arutera.jpg",
            "https://i.pinimg.com/originals/85/27/f1/8527f12e83003488efc5de0ac1d7ab09.jpg",
            "https://s1.zerochan.net/Ganyu.600.3905728.jpg",
            "https://c4.wallpaperflare.com/wallpaper/357/192/10/anime-girls-digital-art-artwork-2d-portrait-display-hd-wallpaper-preview.jpg"
        )
    }

    val pagerState = rememberPagerState {
//        listImage.size
        dataContent.listLayout?.size ?: 1
    }

    HorizontalPager(
        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 12.dp),
        modifier = modifier,
        state = pagerState,
        pageSpacing = 16.dp,
    ) { index: Int ->
//        val image = listImage[index]
        val itemLayout = remember(dataContent) {
            dataContent.listLayout?.get(index)
        }

        println("index content pager $index")
        println("pagerState currentPage ${pagerState.currentPage}")

        Card(
            modifier = modifier,
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = Color.LightGray)
        ) {
            if (pagerState.currentPage == index) {
                CarouselItem(
                    modifier = modifier
                        .carouselTransition(index, pagerState),
                    backgroundColor = itemLayout?.backgroundColor,
                    itemLayout = itemLayout
                ) { player ->
                    player.playWhenReady = true
                }
            } else {
                CarouselItem(
                    modifier = modifier
                        .carouselTransition(index, pagerState),
                    backgroundColor = itemLayout?.backgroundColor,
                    itemLayout = itemLayout
                ) { player ->
                    player.playWhenReady = false
                }
            }
        }
    }
}