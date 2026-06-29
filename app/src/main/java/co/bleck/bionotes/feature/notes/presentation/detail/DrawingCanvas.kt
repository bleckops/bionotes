package co.bleck.bionotes.feature.notes.presentation.detail

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import java.io.ByteArrayOutputStream
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import co.bleck.bionotes.R
import kotlin.math.max

@Composable
fun DrawingCanvas(
    modifier: Modifier = Modifier,
    onDrawingBytesChanged: (ByteArray?) -> Unit
) {
    val strokes = remember { mutableStateListOf<SnapshotStateList<Offset>>() }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    fun notifyDrawingChanged() {
        onDrawingBytesChanged(createDrawingBytes(strokes, canvasSize))
    }

    Box(
        modifier = modifier
            .height(240.dp)
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest, RoundedCornerShape(12.dp))
            .padding(8.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            strokes.add(mutableStateListOf(offset))
                        },
                        onDragEnd = { notifyDrawingChanged() },
                        onDragCancel = { notifyDrawingChanged() }
                    ) { change, _ ->
                        strokes.lastOrNull()?.add(change.position)
                        change.consume()
                    }
                }
        ) {
            strokes.forEach { points ->
                if (points.size < 2) return@forEach
                for (i in 0 until points.lastIndex) {
                    drawLine(
                        color = Color.Black,
                        start = points[i],
                        end = points[i + 1],
                        strokeWidth = 6f
                    )
                }
            }
        }

        IconButton(
            onClick = {
                strokes.clear()
                onDrawingBytesChanged(null)
            },
            modifier = Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-4).dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Delete,
                contentDescription = stringResource(R.string.clear_drawing)
            )
        }
    }
}

private fun createDrawingBytes(strokes: List<List<Offset>>, canvasSize: IntSize): ByteArray? {
    if (strokes.isEmpty() || canvasSize.width <= 0 || canvasSize.height <= 0) return null
    val bitmap = Bitmap.createBitmap(
        max(canvasSize.width, 1),
        max(canvasSize.height, 1),
        Bitmap.Config.ARGB_8888
    )
    val canvas = AndroidCanvas(bitmap)
    canvas.drawColor(android.graphics.Color.WHITE)
    val paint = Paint().apply {
        color = android.graphics.Color.BLACK
        style = Paint.Style.STROKE
        strokeWidth = 6f
        isAntiAlias = true
        strokeCap = Paint.Cap.ROUND
    }
    strokes.forEach { points ->
        if (points.size < 2) return@forEach
        for (i in 0 until points.lastIndex) {
            val start = points[i]
            val end = points[i + 1]
            canvas.drawLine(start.x, start.y, end.x, end.y, paint)
        }
    }
    val stream = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
    return stream.toByteArray()
}
