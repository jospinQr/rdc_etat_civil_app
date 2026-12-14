
@file:Suppress("FunctionName")
package org.megamind.rdc_etat_civil_app.ui.component

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max

/**
 * Reusable dynamic table with header and rows.
 * Supports both horizontal & vertical scrolling and dynamic column width.
 */
@Composable
fun <T> DataTable(
    modifier: Modifier = Modifier,
    items: List<T>,
    columnCount: Int,
    headers: List<String>,
    onRowClick: ((T) -> Unit)? = null,

    headerStyle: TextStyle = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
    headerBackgroundColor: Color = MaterialTheme.colorScheme.primaryContainer,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    rowBackgroundColor: Color = MaterialTheme.colorScheme.surface,
    alternateRowBackgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f),
    verticalLazyListState: LazyListState = rememberLazyListState(),
    horizontalScrollState: ScrollState = rememberScrollState(),
    cellContent: @Composable (columnIndex: Int, rowIndex: Int, item: T) -> Unit,
) {
    val columnWidths = remember { mutableStateMapOf<Int, Int>() }

    Surface(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, borderColor)
    ) {
      Box(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(horizontalScrollState)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(Modifier.background(headerBackgroundColor)) {
                    headers.forEachIndexed { columnIndex, header ->
                        TableCellDynamicWidth(
                            text = header,
                            columnIndex = columnIndex,
                            columnWidths = columnWidths,
                            style = headerStyle,
                            backgroundColor = headerBackgroundColor,
                            borderColor = borderColor,
                            textColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f, fill = true),
                    state = verticalLazyListState
                ) {
                    itemsIndexed(items) { rowIndex, item ->
                        val rowModifier = if (onRowClick != null) {
                            Modifier.clickable { onRowClick(item) }
                        } else {
                            Modifier
                        }
                        val rowColor =
                            if (rowIndex % 2 == 0) rowBackgroundColor else alternateRowBackgroundColor

                        Row(modifier = rowModifier) {
                            (0 until columnCount).forEach { columnIndex ->
                                TableCellDynamicWidth(
                                    columnIndex = columnIndex,
                                    columnWidths = columnWidths,
                                    borderColor = borderColor,
                                    backgroundColor = rowColor,
                                    textColor = MaterialTheme.colorScheme.onSurface
                                ) { _ ->
                                    cellContent(columnIndex, rowIndex, item)
                                }
                            }
                        }
                    }
                }
            }
        }
        // Barres hors du défilement horizontal : elles restent sur les bords visibles
        BarreDefilementVerticale(
            etat = verticalLazyListState,
            modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
        )
        BarreDefilementHorizontale(
            etat = horizontalScrollState,
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
        )
      }
    }
}

/**
 * Table cell that automatically adjusts its width
 */
@Composable
private fun TableCellDynamicWidth(
    text: String? = null,
    columnIndex: Int,
    columnWidths: MutableMap<Int, Int>,
    style: TextStyle = MaterialTheme.typography.bodySmall,
    backgroundColor: Color = MaterialTheme.colorScheme.background,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: (() -> Unit)? = null,
    innerPadding: Dp = 4.dp,
    content: (@Composable (Modifier) -> Unit)? = null
) {
    Box(
        modifier = Modifier

            .border(0.5.dp, borderColor)
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                val existingWidth = columnWidths[columnIndex] ?: 0
                val maxWidth = max(existingWidth, placeable.width)
                if (maxWidth > existingWidth) {
                    columnWidths[columnIndex] = maxWidth
                }
                layout(width = maxWidth, height = placeable.height) {
                    placeable.placeRelative(0, 0)
                }
            }
            .background(backgroundColor)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = innerPadding)
    ) {
        if (content != null) {
            content(Modifier.padding(8.dp))
        } else if (text != null) {
            Text(

                text = text,
                style = style,
                modifier = Modifier.padding(8.dp),
                maxLines = 1,
                color = textColor
            )
        }
    }
}
