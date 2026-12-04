package org.example.project

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Seven Segment Display"
    ) {
        SevenSegmentDemo()
    }
}

@Composable
fun SevenSegmentDemo() {
    MaterialTheme {
        var counter by remember { mutableStateOf(0) }
        var inputText by remember { mutableStateOf("HELLO") }

        // Auto-incrementing counter
        LaunchedEffect(Unit) {
            while (true) {
                kotlinx.coroutines.delay(1000)
                counter = (counter + 1) % 10000
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1A1A1A))
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 1. Single large digit
            SevenSegmentDisplay(
                digit = (counter % 10).digitToChar(),
                modifier = Modifier.size(120.dp, 220.dp)
            )

            Spacer(Modifier.height(32.dp))

            // 2. 4-digit counter (like a clock/odometer)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                counter.toString().padStart(4, '0').forEach { digit ->
                    SevenSegmentDisplay(
                        digit = digit,
                        modifier = Modifier.size(70.dp, 128.dp)
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            // 3. Interactive text input
            Text("Type to display (hex + letters):", color = Color.White)
            Spacer(Modifier.height(8.dp))
            TextField(
                value = inputText,
                onValueChange = { inputText = it.take(8).uppercase() },
                modifier = Modifier.width(320.dp)
            )

            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                inputText.forEach { char ->
                    SevenSegmentDisplay(
                        digit = char,
                        modifier = Modifier.size(44.dp, 80.dp)
                    )
                }
            }
        }
    }
}

/**
 * A single seven-segment display module.
 * Segments are drawn as hexagonal polygons in a normalized 100×200 coordinate space.
 */
@Composable
fun SevenSegmentDisplay(
    digit: Char,
    modifier: Modifier = Modifier,
    onColor: Color = Color(0xFFE60000),
    offColor: Color = Color(0xFF2A0000),
    backgroundColor: Color = Color(0xFF0A0A0A),
    showGlow: Boolean = true
) {
    val activeSegments = digitToSegments(digit)

    Canvas(modifier = modifier.background(backgroundColor)) {
        val w = size.width
        val h = size.height

        fun drawSegment(points: List<Pair<Float, Float>>, active: Boolean) {
            val path = Path().apply {
                val first = points.first()
                moveTo(first.first * w / 100f, first.second * h / 200f)
                for (i in 1 until points.size) {
                    val p = points[i]
                    lineTo(p.first * w / 100f, p.second * h / 200f)
                }
                close()
            }

            if (active && showGlow) {
                // Soft glow halo
                drawPath(path, onColor.copy(alpha = 0.25f))
            }
            drawPath(path, if (active) onColor else offColor)
        }

        // Segment polygons (100 wide × 200 tall coordinate space)
        //      aaa
        //     f   b
        //     f   b
        //      ggg
        //     e   c
        //     e   c
        //      ddd
        val segA = listOf(20f to 0f, 80f to 0f, 90f to 10f, 80f to 20f, 20f to 20f, 10f to 10f)
        val segB = listOf(85f to 20f, 95f to 25f, 95f to 95f, 85f to 100f, 75f to 95f, 75f to 25f)
        val segC = listOf(85f to 110f, 95f to 115f, 95f to 185f, 85f to 190f, 75f to 185f, 75f to 115f)
        val segD = listOf(20f to 180f, 80f to 180f, 90f to 190f, 80f to 200f, 20f to 200f, 10f to 190f)
        val segE = listOf(15f to 110f, 25f to 115f, 25f to 185f, 15f to 190f, 5f to 185f, 5f to 115f)
        val segF = listOf(15f to 20f, 25f to 25f, 25f to 95f, 15f to 100f, 5f to 95f, 5f to 25f)
        val segG = listOf(20f to 90f, 80f to 90f, 90f to 100f, 80f to 110f, 20f to 110f, 10f to 100f)

        drawSegment(segA, 'a' in activeSegments)
        drawSegment(segB, 'b' in activeSegments)
        drawSegment(segC, 'c' in activeSegments)
        drawSegment(segD, 'd' in activeSegments)
        drawSegment(segE, 'e' in activeSegments)
        drawSegment(segF, 'f' in activeSegments)
        drawSegment(segG, 'g' in activeSegments)
    }
}

/**
 * Maps a character to the set of active segments (a–g).
 * Supports 0–9, hex A–F, and a handful of common letters.
 */
fun digitToSegments(digit: Char): Set<Char> = when (digit.uppercaseChar()) {
    '0' -> setOf('a', 'b', 'c', 'd', 'e', 'f')
    '1' -> setOf('b', 'c')
    '2' -> setOf('a', 'b', 'd', 'e', 'g')
    '3' -> setOf('a', 'b', 'c', 'd', 'g')
    '4' -> setOf('b', 'c', 'f', 'g')
    '5' -> setOf('a', 'c', 'd', 'f', 'g')
    '6' -> setOf('a', 'c', 'd', 'e', 'f', 'g')
    '7' -> setOf('a', 'b', 'c')
    '8' -> setOf('a', 'b', 'c', 'd', 'e', 'f', 'g')
    '9' -> setOf('a', 'b', 'c', 'd', 'f', 'g')
    'A' -> setOf('a', 'b', 'c', 'e', 'f', 'g')
    'B' -> setOf('c', 'd', 'e', 'f', 'g')
    'C' -> setOf('a', 'd', 'e', 'f')
    'D' -> setOf('b', 'c', 'd', 'e', 'g')
    'E' -> setOf('a', 'd', 'e', 'f', 'g')
    'F' -> setOf('a', 'e', 'f', 'g')
    'G' -> setOf('a', 'c', 'd', 'e', 'f')
    'H' -> setOf('b', 'c', 'e', 'f', 'g')
    'I' -> setOf('b', 'c')
    'J' -> setOf('b', 'c', 'd', 'e')
    'L' -> setOf('d', 'e', 'f')
    'O' -> setOf('a', 'b', 'c', 'd', 'e', 'f')
    'P' -> setOf('a', 'b', 'e', 'f', 'g')
    'S' -> setOf('a', 'c', 'd', 'f', 'g')
    'U' -> setOf('b', 'c', 'd', 'e', 'f')
    'Y' -> setOf('b', 'c', 'd', 'f', 'g')
    '-' -> setOf('g')
    '_' -> setOf('d')
    else -> emptySet()
}