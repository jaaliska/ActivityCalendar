package com.jaaliska.activitycalendar.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Text with something at the end of its line: an arrow, a button, a row of swatches.
 *
 * The two sit side by side, centred on each other, while the text keeps room for its longest
 * word. When it would not, [trailing] moves under the text, at its start, so no word is broken.
 *
 * @param gap the space between the text and [trailing], across or down
 */
@Composable
fun TextWithTrailing(
    text: @Composable () -> Unit,
    trailing: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    gap: Dp = 12.dp,
) {
    Layout(contents = listOf(text, trailing), modifier = modifier) { measurables, constraints ->
        val textMeasurable = measurables[0].single()
        val trailingMeasurable = measurables[1].singleOrNull()
        val width = constraints.maxWidth
        val gapPx = gap.roundToPx()
        val loose = constraints.copy(minWidth = 0, minHeight = 0)

        if (trailingMeasurable == null) {
            val placeable = textMeasurable.measure(loose.copy(minWidth = width))
            val height = maxOf(constraints.minHeight, placeable.height)
            return@Layout layout(width, height) {
                placeable.place(0, (height - placeable.height) / 2)
            }
        }

        val trailingWidth = trailingMeasurable.maxIntrinsicWidth(Constraints.Infinity)
        val room = width - trailingWidth - gapPx
        val sideBySide = textMeasurable.minIntrinsicWidth(Constraints.Infinity) <= room

        if (sideBySide) {
            val textPlaceable = textMeasurable.measure(Constraints.fixedWidth(room.coerceAtLeast(0)))
            val trailingPlaceable = trailingMeasurable.measure(loose)
            val height = maxOf(constraints.minHeight, textPlaceable.height, trailingPlaceable.height)
            layout(width, height) {
                textPlaceable.place(0, (height - textPlaceable.height) / 2)
                trailingPlaceable.place(
                    width - trailingPlaceable.width,
                    (height - trailingPlaceable.height) / 2,
                )
            }
        } else {
            val textPlaceable = textMeasurable.measure(Constraints.fixedWidth(width))
            val trailingPlaceable = trailingMeasurable.measure(loose)
            val content = textPlaceable.height + gapPx + trailingPlaceable.height
            val height = maxOf(constraints.minHeight, content)
            val top = (height - content) / 2
            layout(width, height) {
                textPlaceable.place(0, top)
                trailingPlaceable.place(0, top + textPlaceable.height + gapPx)
            }
        }
    }
}
