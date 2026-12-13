package com.example.shoppiapp.ui.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isUnspecified
import androidx.compose.ui.unit.sp

@Composable
fun ResponsiveButtonText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    fontWeight: FontWeight? = FontWeight.Bold,
    maxLines: Int = 1,
    minFontSize: TextUnit = 10.sp,
    textAlign: TextAlign = TextAlign.Center
) {
    val fontScale = LocalDensity.current.fontScale
    val initialFontSize = if (style.fontSize.isUnspecified) 14.sp else style.fontSize

    var currentFontSize by remember(text, initialFontSize, fontScale) {
        mutableStateOf(initialFontSize)
    }
    var readyToDraw by remember(text, initialFontSize, fontScale) {
        mutableStateOf(false)
    }

    Text(
        text = text,
        color = color,
        style = style.copy(
            fontSize = currentFontSize,
            lineHeight = currentFontSize * 1.2f
        ),
        fontWeight = fontWeight,
        maxLines = maxLines,
        softWrap = maxLines > 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = textAlign,
        onTextLayout = { result ->
            if ((result.didOverflowWidth || result.didOverflowHeight) && currentFontSize > minFontSize) {
                val nextSize = (currentFontSize.value * 0.9f).coerceAtLeast(minFontSize.value).sp
                if (nextSize != currentFontSize) {
                    currentFontSize = nextSize
                } else {
                    readyToDraw = true
                }
            } else {
                readyToDraw = true
            }
        },
        modifier = modifier.drawWithContent {
            if (readyToDraw) {
                drawContent()
            }
        }
    )
}
