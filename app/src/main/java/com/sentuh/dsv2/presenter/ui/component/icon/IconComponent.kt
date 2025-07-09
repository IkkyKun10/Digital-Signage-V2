package com.sentuh.dsv2.presenter.ui.component.icon

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sentuh.dsv2.presenter.ui.theme.YellowGold

/**
 * @author riezky maisyar
 */

@Composable
fun IconComponent(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    padding: Dp,
    backgroundColor: Color
) {
    Box(
        modifier = modifier
            .padding(padding)
            .clip(CircleShape)
            .background(backgroundColor)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "Icon",
            modifier = Modifier
                .padding(8.dp),
            tint = Color.White
        )
    }
}

@Preview
@Composable
fun IconComponentPrev() {
    IconComponent(
        modifier = Modifier,
        icon = Icons.Default.SmartDisplay,
        padding = 12.dp,
        backgroundColor = YellowGold
    )
}