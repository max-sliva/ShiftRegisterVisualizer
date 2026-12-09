package org.example.project

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.singleWindowApplication
import kotlin.math.ln
import kotlin.math.log2
import kotlin.math.min

private const val SEG_A = 1 shl 0
private const val SEG_B = 1 shl 1
private const val SEG_C = 1 shl 2
private const val SEG_D = 1 shl 3
private const val SEG_E = 1 shl 4
private const val SEG_F = 1 shl 5
private const val SEG_G = 1 shl 6

private const val DIGIT_ZERO  = SEG_A or SEG_B or SEG_C or SEG_D or SEG_E or SEG_F
private const val DIGIT_EIGHT = DIGIT_ZERO or SEG_G

private class Segment(val flag: Int, val vertices: List<Offset>) {
    val path: Path = Path().apply {
        vertices.forEachIndexed { i, v ->
            if (i == 0) moveTo(v.x, v.y) else lineTo(v.x, v.y)
        }
        close()
    }

    fun contains(point: Offset): Boolean {
        var inside = false
        var j = vertices.lastIndex
        for (i in vertices.indices) {
            val vi = vertices[i]; val vj = vertices[j]
            if ((vi.y > point.y) != (vj.y > point.y) &&
                point.x < (vj.x - vi.x) * (point.y - vi.y) / (vj.y - vi.y) + vi.x
            ) inside = !inside
            j = i
        }
        return inside
    }
}

private fun buildSegments(
    w: Float,
    h: Float,
    thickness: Float,
    gap: Float             // ← NEW: 0f = touching, 1f = original spacing
): List<Segment> {
    val t = min(w, h) * thickness
    val inset = t * gap                       // ← the only thing that changes

    val leftX = t / 2f; val rightX = w - t / 2f
    val topY = t / 2f;  val midY = h / 2f;  val botY = h - t / 2f

    fun hVerts(x1: Float, x2: Float, y: Float) = listOf(
        Offset(x1, y), Offset(x1 + t / 2f, y - t / 2f),
        Offset(x2 - t / 2f, y - t / 2f), Offset(x2, y),
        Offset(x2 - t / 2f, y + t / 2f), Offset(x1 + t / 2f, y + t / 2f),
    )
    fun vVerts(x: Float, y1: Float, y2: Float) = listOf(
        Offset(x, y1), Offset(x + t / 2f, y1 + t / 2f),
        Offset(x + t / 2f, y2 - t / 2f), Offset(x, y2),
        Offset(x - t / 2f, y2 - t / 2f), Offset(x - t / 2f, y1 + t / 2f),
    )

    return listOf(
        Segment(SEG_A, hVerts(leftX + inset, rightX - inset, topY)),
        Segment(SEG_G, hVerts(leftX + inset, rightX - inset, midY)),
        Segment(SEG_D, hVerts(leftX + inset, rightX - inset, botY)),
        Segment(SEG_F, vVerts(leftX,  topY + inset, midY - inset)),
        Segment(SEG_B, vVerts(rightX, topY + inset, midY - inset)),
        Segment(SEG_E, vVerts(leftX,  midY + inset, botY - inset)),
        Segment(SEG_C, vVerts(rightX, midY + inset, botY - inset)),
    )
}

@Composable
fun InteractiveSevenSegmentDigit(
    litSegments: Int,
    onSegmentToggle: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onColor:      Color = Color(0xFFFF3B3B),
    offColor:     Color = Color(0xFF4A1515),
    outlineColor: Color = Color(0xFF8A3030),
    hoverColor:   Color = Color(0xFF7A2020),
    litOutline:   Color = Color(0xFFFF9A9A),
    thickness: Float = 0.14f,
    gap: Float = 0.5f                           // ← NEW parameter
) {
    var hoveredFlag by remember { mutableStateOf<Int?>(null) }

    Canvas(
        modifier = modifier
            .pointerInput(thickness, gap) {
                detectTapGestures { offset ->
                    buildSegments(size.width.toFloat(), size.height.toFloat(), thickness, gap)
                        .firstOrNull { it.contains(offset) }
                        ?.flag
                        ?.let(onSegmentToggle)
                }
            }
            .pointerInput(thickness, gap) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val pos = event.changes.firstOrNull()?.position
                        hoveredFlag = pos?.let { p ->
                            buildSegments(size.width.toFloat(), size.height.toFloat(), thickness, gap)
                                .firstOrNull { it.contains(p) }?.flag
                        }
                    }
                }
            }
    ) {
        val segments = buildSegments(size.width, size.height, thickness, gap)
        segments.forEach { seg ->
            val isLit     = litSegments and seg.flag != 0
            val isHovered = hoveredFlag == seg.flag && !isLit

            drawPath(
                seg.path,
                when {
                    isLit     -> onColor
                    isHovered -> hoverColor
                    else      -> offColor
                }
            )
            drawPath(
                seg.path,
                color = if (isLit) litOutline else outlineColor,
                style = Stroke(width = 2f)
            )
        }
    }
}

fun main() = singleWindowApplication(title = "Clickable Seven-Segment Digit") {
    MaterialTheme {
        var lit by remember { mutableStateOf(DIGIT_ZERO) }

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Click any segment to toggle it",
                style = MaterialTheme.typography.titleMedium)

            Box(
                modifier = Modifier
                    .background(Color(0xFF111111), RoundedCornerShape(16.dp))
                    .padding(24.dp)
            ) {
                InteractiveSevenSegmentDigit(
                    litSegments = lit,
                    onSegmentToggle = {
                        lit = lit xor it
                        println("Segment clicked: ${log2(it.toDouble()).toInt()}")
                    },
                    modifier = Modifier.width(120.dp).height(200.dp),
                    gap = 0.3f                     // ← tune here
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { lit = 0 })                  { Text("Clear") }
                Button(onClick = { lit = DIGIT_ZERO })         { Text("0") }
                Button(onClick = { lit = DIGIT_EIGHT })        { Text("8") }
                Button(onClick = { lit = lit.inv() and 0x7F }) { Text("Invert") }
            }
        }
    }
}