package com.sentuh.dsv2.presenter.ui.component.item

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sentuh.dsv2.R

/**
 * @author riezky maisyar
 */

@Composable
fun Footer(
    modifier: Modifier = Modifier,
    version: String,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_sentuh_logo_dark),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier
                .size(64.dp)
        )
        Column {
            Text(
                text = "Powered by: Sentuh",
                fontFamily = FontFamily(
                    Font(
                        resId = R.font.poppins_semibold,
                        style = FontStyle.Italic,
                        weight = FontWeight.SemiBold,
                    )
                )
            )
            Text(
                text = "Sofware version: $version",
                fontFamily = FontFamily(
                    Font(
                        resId = R.font.poppins_medium,
                        style = FontStyle.Italic,
                        weight = FontWeight.SemiBold,
                    )
                )
            )
        }
    }
}