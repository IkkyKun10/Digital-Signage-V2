package com.sentuh.dsv2.presenter.ui.component.item

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sentuh.dsv2.R

/**
 * @author riezky maisyar
 */

@Composable
private fun HomeButtonAlter(
    modifier: Modifier = Modifier,
    resourceImage: Painter,
    title: String,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .padding(16.dp)
            .dropShadow(
                shape = RoundedCornerShape(12.dp),
                shadow = Shadow(8.dp, color = Color.Black.copy(
                    alpha = 0.5f
                ))
            )
            .widthIn(max = 200.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(color = Color.White)
            .clickable(onClick = onClick)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentWidth(Alignment.CenterHorizontally)
        ) {
            Icon(
                painter = resourceImage,
                contentDescription = title,
                modifier = Modifier
                    .size(64.dp),
                tint = Color.Unspecified
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = title,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally),
                color = Color.Black,
                maxLines = 1,
                fontFamily = FontFamily(
                    Font(
                        resId = R.font.poppins_bold,
                        weight = FontWeight.SemiBold,
                        style = FontStyle.Italic
                    )
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeButtonPrev() {
    MaterialTheme {
        HomeButtonAlter(
            resourceImage = painterResource(id = R.drawable.ic_campaign),
            title = "Campaign",
            onClick = {}
        )
    }
}