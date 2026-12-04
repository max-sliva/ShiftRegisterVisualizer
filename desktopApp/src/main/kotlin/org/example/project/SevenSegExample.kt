package org.example.project

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.singleWindowApplication
import kotlin.math.min

// ─── Segment bit flags ───────────────────────────────────────────
private const val SEG_A = 1 shl 0 // top
private const val SEG_B = 1 shl 1 // top right
private const val SEG_C = 1 shl 2 // bottom right
private const val SEG_D = 1 shl 3 // bottom
private const val SEG_E = 1 shl 4 // bottom left
private const val SEG_F = 1 shl 5 // top left
private const val SEG_G = 1 shl 6 // middle

private fun segmentsForChar(c: Char): Int = when (c) {
    '0' -> SEG_A or SEG_B or SEG_C or SEG_D or SEG_E or SEG_F
    '1' -> SEG_B or SEG_C
    '2' -> SEG_A or SEG_B or SEG_G or SEG_E or SEG_D
    '3' -> SEG_A or SEG_B or SEG_G or SEG_C or SEG_D
    '4' -> SEG_F or SEG_G or SEG_B or SEG_C
    '5' -> SEG_A or SEG_F or SEG_G or SEG_C or SEG_D
    '6' -> SEG_A or SEG_F or SEG_G or SEG_E or SEG_C or SEG_D
    '7' -> SEG_A or SEG_B or SEG_C
    '8' -> SEG_A or SEG_B or SEG_C or SEG_D or SEG_E or SEG_F or SEG_G
    '9' -> SEG_A or SEG_B or SEG_C or SEG_D or SEG_F or SEG_G
    'A', 'a' -> SEG_A or SEG_B or SEG_C or SEG_E or SEG_F or SEG_G
    'b', 'B' -> SEG_C or SEG_D or SEG_E or SEG_F or SEG_G
    'C', 'c' -> SEG_A or SEG_D or SEG_E or SEG_F
    'd', 'D' -> SEG_B or SEG_C or SEG_D or SEG_E or SEG_G
    'E', 'e' -> SEG_A or SEG_D or SEG_E or SEG_F or SEG_G
    'F', 'f' -> SEG_A or SEG_E or SEG_F or SEG_G
    '-' -> SEG_G
    '_' -> SEG_D
    else -> 0
}

// ─── Single digit renderer ───────────────────────────────────────
@Composable
fun SevenSegmentDigit(
    char: Char,
    modifier: Modifier = Modifier,
    onColor: Color = Color(0xFFFF2D2D),
    offColor: Color = Color(0xFF260404),
    thickness: Float = 0.14f
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val t = min(w, h) * thickness          // segment thickness
        val lit = segmentsForChar(char)

        val leftX  = t / 2f
        val rightX = w - t / 2f
        val topY   = t / 2f
        val midY   = h / 2f
        val botY   = h - t / 2f
        val inset  = t                          // gap between horizontal & vertical

        // Hexagonal horizontal segment
        fun hPath(x1: Float, x2: Float, y: Float): Path = Path().apply {
            moveTo(x1, y)
            lineTo(x1 + t / 2f, y - t / 2f)
            lineTo(x2 - t / 2f, y - t / 2f)
            lineTo(x2, y)
            lineTo(x2 - t / 2f, y + t / 2f)
            lineTo(x1 + t / 2f, y + t / 2f)
            close()
        }

        // Hexagonal vertical segment
        fun vPath(x: Float, y1: Float, y2: Float): Path = Path().apply {
            moveTo(x, y1)
            lineTo(x + t / 2f, y1 + t / 2f)
            lineTo(x + t / 2f, y2 - t / 2f)
            lineTo(x, y2)
            lineTo(x - t / 2f, y2 - t / 2f)
            lineTo(x - t / 2f, y1 + t / 2f)
            close()
        }

        drawPath(hPath(leftX + inset, rightX - inset, topY),
            color = if (lit and SEG_A != 0) onColor else offColor)   // a
        drawPath(hPath(leftX + inset, rightX - inset, midY),
            color = if (lit and SEG_G != 0) onColor else offColor)   // g
        drawPath(hPath(leftX + inset, rightX - inset, botY),
            color = if (lit and SEG_D != 0) onColor else offColor)   // d
        drawPath(vPath(leftX, topY + inset, midY - inset),
            color = if (lit and SEG_F != 0) onColor else offColor)   // f
        drawPath(vPath(rightX, topY + inset, midY - inset),
            color = if (lit and SEG_B != 0) onColor else offColor)   // b
        drawPath(vPath(leftX, midY + inset, botY - inset),
            color = if (lit and SEG_E != 0) onColor else offColor)   // e
        drawPath(vPath(rightX, midY + inset, botY - inset),
            color = if (lit and SEG_C != 0) onColor else offColor)   // c
    }
}

// ─── Multi-digit display ─────────────────────────────────────────
@Composable
fun SevenSegmentDisplay(
    text: String,
    modifier: Modifier = Modifier,
    digitWidth: Dp = 40.dp,
    digitHeight: Dp = 70.dp,
    spacing: Dp = 6.dp,
    onColor: Color = Color(0xFFFF2D2D),
    offColor: Color = Color(0xFF260404)
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(spacing)) {
        text.forEach { c ->
            SevenSegmentDigit(
                char = c,
                modifier = Modifier.width(digitWidth).height(digitHeight),
                onColor = onColor,
                offColor = offColor
            )
        }
    }
}

// ─── Demo ────────────────────────────────────────────────────────
fun main() = singleWindowApplication(title = "Seven-Segment Display") {
    MaterialTheme {
        var value by remember { mutableStateOf(0) }
        var autoInc by remember { mutableStateOf(false) }

        LaunchedEffect(autoInc) {
            while (autoInc) {
                kotlinx.coroutines.delay(1000)
                value = (value + 1) % 1000
            }
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("Seven-Segment Display", style = MaterialTheme.typography.headlineSmall)

            Box(
                modifier = Modifier
                    .background(Color(0xFF111111), RoundedCornerShape(16.dp))
                    .padding(24.dp)
            ) {
                SevenSegmentDisplay(
                    text = value.toString().padStart(3, '0'),
                    digitWidth = 60.dp,
                    digitHeight = 100.dp,
                    spacing = 12.dp
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { value = (value + 1) % 1000 }) { Text("+1") }
                Button(onClick = { value = (value - 1 + 1000) % 1000 }) { Text("-1") }
                OutlinedButton(onClick = { value = 0 }) { Text("Reset") }
                Button(onClick = { autoInc = !autoInc }) {
                    Text(if (autoInc) "Stop" else "Auto")
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Supported characters", style = MaterialTheme.typography.titleMedium)
            SevenSegmentDisplay(
                text = "0123456789AbCdEF-_",
                digitWidth = 20.dp,
                digitHeight = 34.dp,
                spacing = 3.dp,
                onColor = Color(0xFF00E676),
                offColor = Color(0xFF00220F)
            )
        }
    }
}