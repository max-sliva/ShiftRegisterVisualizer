package org.example.project

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Interactive Seven Segment"
    ) {
        InteractiveSegmentDemo()
    }
}

@Composable
fun InteractiveSegmentDemo() {
    MaterialTheme {
        // State to track which segments are currently "on"
        var activeSegments by remember { mutableStateOf(emptySet<Char>()) }

        // Determine what character this combination represents (if any)
        val currentChar = segmentsToCharacter(activeSegments)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF121212))
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Click the segments to toggle them",
                color = Color.White,
                style = MaterialTheme.typography.h6
            )

            Spacer(Modifier.height(24.dp))

            // The Interactive Display
            InteractiveSegmentDisplay(
                activeSegments = activeSegments,
                onSegmentToggle = { segment ->
                    activeSegments = if (segment in activeSegments) {
                        activeSegments - segment
                    } else {
                        activeSegments + segment
                    }
                },
                modifier = Modifier.size(200.dp, 360.dp)
            )

            Spacer(Modifier.height(32.dp))

            // Readout
            Text(
                text = "Current Value: $currentChar",
                color = Color(0xFFE60000),
                style = MaterialTheme.typography.h4
            )

            Spacer(Modifier.height(16.dp))

            // Controls
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(onClick = { activeSegments = emptySet() }) {
                    Text("Clear")
                }
                Button(onClick = { activeSegments = setOf('a', 'b', 'c', 'd', 'e', 'f') }) {
                    Text("Set '0'")
                }
                Button(onClick = { activeSegments = setOf('b', 'c') }) {
                    Text("Set '1'")
                }
            }
        }
    }
}

/**
 * A single interactive seven-segment display.
 */
@Composable
fun InteractiveSegmentDisplay(
    activeSegments: Set<Char>,
    onSegmentToggle: (Char) -> Unit,
    modifier: Modifier = Modifier,
    onColor: Color = Color(0xFFE60000),
    offColor: Color = Color(0xFF2A0011),
    backgroundColor: Color = Color(0xFF0A0A0A)
) {
    // We need to know the canvas size to scale the polygons for hit-testing
    var canvasSize by remember { mutableStateOf(Size.Zero) }

    // Define the 7 segments in a normalized 100x200 coordinate space
    val normalizedPolygons = mapOf(
        'a' to listOf(20f to 0f, 80f to 0f, 90f to 10f, 80f to 20f, 20f to 20f, 10f to 10f),
        'b' to listOf(85f to 20f, 95f to 25f, 95f to 95f, 85f to 100f, 75f to 95f, 75f to 25f),
        'c' to listOf(85f to 110f, 95f to 115f, 95f to 185f, 85f to 190f, 75f to 185f, 75f to 115f),
        'd' to listOf(20f to 180f, 80f to 180f, 90f to 190f, 80f to 200f, 20f to 200f, 10f to 190f),
        'e' to listOf(15f to 110f, 25f to 115f, 25f to 185f, 15f to 190f, 5f to 185f, 5f to 115f),
        'f' to listOf(15f to 20f, 25f to 25f, 25f to 95f, 15f to 100f, 5f to 95f, 5f to 25f),
        'g' to listOf(20f to 90f, 80f to 90f, 90f to 100f, 80f to 110f, 20f to 110f, 10f to 100f)
    )

    Canvas(
        modifier = modifier
            .background(backgroundColor)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    // Scale the normalized polygons to the actual canvas size
                    for ((segment, points) in normalizedPolygons) {
                        val scaledPoints = points.map {
                            Offset(it.first * canvasSize.width / 100f, it.second * canvasSize.height / 200f)
                        }

                        // Check if the click landed inside this segment's polygon
                        if (isPointInPolygon(offset, scaledPoints)) {
                            onSegmentToggle(segment)
                            break // Stop checking once we find the clicked segment
                        }
                    }
                }
            }
    ) {
        // Update canvas size for the hit-testing logic
        canvasSize = size

        // Draw each segment
        for ((segment, points) in normalizedPolygons) {
            val isActive = segment in activeSegments

            val path = Path().apply {
                val first = points.first()
                moveTo(first.first * size.width / 100f, first.second * size.height / 200f)
                for (i in 1 until points.size) {
                    val p = points[i]
                    lineTo(p.first * size.width / 100f, p.second * size.height / 200f)
                }
                close()
            }

            // Draw glow if active
            if (isActive) {
                drawPath(path, onColor.copy(alpha = 0.3f))
            }

            // Draw the solid segment
            drawPath(path, if (isActive) onColor else offColor)
        }
    }
}

/**
 * Standard Ray-Casting algorithm to determine if a point is inside a polygon.
 */
fun isPointInPolygon(point: Offset, polygon: List<Offset>): Boolean {
    var inside = false
    var j = polygon.size - 1

    for (i in polygon.indices) {
        val pi = polygon[i]
        val pj = polygon[j]

        if ((pi.y > point.y) != (pj.y > point.y) &&
            point.x < (pj.x - pi.x) * (point.y - pi.y) / (pj.y - pi.y) + pi.x) {
            inside = !inside
        }
        j = i
    }
    return inside
}

/**
 * Attempts to map the current active segments back to a character.
 */
fun segmentsToCharacter(segments: Set<Char>): String {
    if (segments.isEmpty()) return "Blank"

    // Check against known characters
    val charMap = mapOf(
        '0' to setOf('a', 'b', 'c', 'd', 'e', 'f'),
        '1' to setOf('b', 'c'),
        '2' to setOf('a', 'b', 'd', 'e', 'g'),
        '3' to setOf('a', 'b', 'c', 'd', 'g'),
        '4' to setOf('b', 'c', 'f', 'g'),
        '5' to setOf('a', 'c', 'd', 'f', 'g'),
        '6' to setOf('a', 'c', 'd', 'e', 'f', 'g'),
        '7' to setOf('a', 'b', 'c'),
        '8' to setOf('a', 'b', 'c', 'd', 'e', 'f', 'g'),
        '9' to setOf('a', 'b', 'c', 'd', 'f', 'g'),
        'A' to setOf('a', 'b', 'c', 'e', 'f', 'g'),
        'C' to setOf('a', 'd', 'e', 'f'),
        'E' to setOf('a', 'd', 'e', 'f', 'g'),
        'F' to setOf('a', 'e', 'f', 'g'),
        'H' to setOf('b', 'c', 'e', 'f', 'g'),
        'L' to setOf('d', 'e', 'f'),
        'P' to setOf('a', 'b', 'e', 'f', 'g'),
        'U' to setOf('b', 'c', 'd', 'e', 'f')
    )

    return charMap.entries.find { it.value == segments }?.key?.toString() ?: "Custom Pattern"
}