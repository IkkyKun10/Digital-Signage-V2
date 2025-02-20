package com.sentuh.dsv2.presenter.ui.component.item.content

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import com.sentuh.dsv2.domain.model.RunningTextDomain

/**
 * @author riezky maisyar
 */

@Composable
fun RunningTextComponent(
    modifier: Modifier = Modifier,
    data: RunningTextDomain
) {
    Box(
        modifier = modifier
            .background(
                color = data.backgroundColor?.toColorInt()?.let { Color(it) } ?: Color.Black
            ),
        contentAlignment = Alignment.Center
    ) {
        MarqueeText(
            text = if (data.text.orEmpty().length > 80) data.text.orEmpty() else data.text.orEmpty() + "                                                                                                            ",
            color = data.textColor?.toColorInt()?.let { Color(it) } ?: Color.White,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Justify,
            fontSize = data.fontSize?.toIntOrNull()?.sp ?: 24.sp,
            modifier = Modifier
                .fillMaxWidth()
        )
    }
}