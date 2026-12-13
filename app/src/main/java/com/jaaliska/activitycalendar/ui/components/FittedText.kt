package com.jaaliska.activitycalendar.ui.components

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * A single line of text that gets smaller until it fits the width it is given, instead of
 * wrapping or being cut off. It is never larger than [style].
 */
@Composable
fun FittedText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    minFontSize: TextUnit = MIN_FONT_SIZE,
) {
    Text(
        text = text,
        modifier = modifier,
        style = style,
        color = color,
        textAlign = textAlign,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        autoSize = TextAutoSize.StepBased(
            minFontSize = minFontSize,
            maxFontSize = style.fontSize,
            stepSize = STEP,
        ),
    )
}

/**
 * [style] made just small enough for the widest of [words] to fit [maxWidth] pixels, so text
 * that wraps between words never has to break one of them. Unchanged when every word fits.
 */
@Composable
fun wholeWordsStyle(words: List<String>, style: TextStyle, maxWidth: Int): TextStyle {
    val measurer = rememberTextMeasurer()
    return remember(words, style, maxWidth, measurer) {
        fun widest(candidate: TextStyle): Int =
            words.maxOfOrNull { measurer.measure(it, candidate).size.width } ?: 0

        var fitted = style
        while (widest(fitted) > maxWidth && fitted.fontSize > MIN_FONT_SIZE) {
            fitted = fitted.copy(
                fontSize = fitted.fontSize * SHRINK_STEP,
                lineHeight = if (fitted.lineHeight.isSp) {
                    fitted.lineHeight * SHRINK_STEP
                } else {
                    fitted.lineHeight
                },
            )
        }
        fitted
    }
}

private val MIN_FONT_SIZE = 10.sp
private val STEP = 0.5.sp
private const val SHRINK_STEP = 0.95f
