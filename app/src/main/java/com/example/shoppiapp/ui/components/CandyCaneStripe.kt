package com.example.shoppiapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.shoppiapp.ui.theme.AccentRed
import com.example.shoppiapp.ui.theme.SnowWhite

@Composable
fun CandyCaneStripe(
    modifier: Modifier = Modifier,
    height: Dp = 8.dp
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        clipRect {
            drawRect(color = SnowWhite)
            val stripeWidth = size.height * 1.4f
            val step = stripeWidth * 2f
            var x = -size.height
            while (x < size.width + size.height) {
                val path = Path().apply {
                    moveTo(x, size.height)
                    lineTo(x + stripeWidth, size.height)
                    lineTo(x + stripeWidth + size.height, 0f)
                    lineTo(x + size.height, 0f)
                    close()
                }
                drawPath(path = path, color = AccentRed)
                x += step
            }
        }
    }
}
