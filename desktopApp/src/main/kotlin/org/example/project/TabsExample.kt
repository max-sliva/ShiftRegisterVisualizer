package org.example.project

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.material3.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.TabRow
//import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import kotlin.math.log2

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Compose Desktop Tabs"
    ) {
        // 1. State to track the selected tab
        var selectedTabIndex by remember { mutableIntStateOf(0) }
        val tabs = listOf("Сдвиговый регистр", "Семисегментный индикатор", "Другое")

        MaterialTheme {
            Surface(
                modifier = Modifier.fillMaxSize(),
            //    color = MaterialTheme.colorScheme.background
            ) {
                Column(modifier = Modifier.fillMaxSize()) {

                    // 2. The Tab Row (Headers)
                    TabRow(
                        selectedTabIndex = selectedTabIndex,
                        contentColor = Color.Blue,
                        backgroundColor = Color.White
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTabIndex == index,
                                onClick = { selectedTabIndex = index },
                                text = { Text(text = title) }
                            )
                        }
                    }

                    // 3. The Content Area
                    // We use a Box with padding to display the content of the selected tab
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        when (selectedTabIndex) {
                            0 -> ShiftRegContent()
                            1 -> SevSegContent()
                            2 -> OtherContent()
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun ShiftRegContent() {
    ResizableSplitWindowForShiftReg()
}

@Composable
fun SevSegContent() {
    var lit by remember { mutableStateOf(DIGIT_ZERO) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Click any segment to toggle it",
            style = MaterialTheme.typography.titleMedium
        )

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
                gap = 0.3f                     // расстояние между сегментами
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

@Composable
fun OtherContent() {
//    Text("View your Profile.", style = MaterialTheme.typography.h1)
}