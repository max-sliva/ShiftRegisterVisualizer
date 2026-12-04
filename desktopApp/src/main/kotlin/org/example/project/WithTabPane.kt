package org.example.project

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextField

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.singleWindowApplication

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TabbedPane(
    tabs: List<TabItem>,
    modifier: Modifier = Modifier,
    initialIndex: Int = 0
) {
    var selectedIndex by remember { mutableStateOf(initialIndex) }

    Column(modifier = modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = selectedIndex) {
            tabs.forEachIndexed { index, tab ->
                Tab(
                    selected = selectedIndex == index,
                    onClick = { selectedIndex = index },
                    text = { Text(tab.title) }
                )
            }
        }

        // This is the "pane" area
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            tabs[selectedIndex].content()
        }
    }
}

data class TabItem(
    val title: String,
    val content: @Composable () -> Unit
)

fun main() = singleWindowApplication {
    MaterialTheme {
        TabbedPane(
            tabs = listOf(
                TabItem("Сдвиговый регистр") {
//                    Text("This is the Text tab pane.")
                    ResizableSplitWindow()
                },
                TabItem("Семисегментный модуль") {
                    var text by remember { mutableStateOf("") }
                    TextField(
                        value = text,
                        onValueChange = { text = it },
                        label = { Text("Type here") }
                    )
                },
//                TabItem("Actions") {
//                    Button(onClick = { /* do something */ }) {
//                        Text("Click me")
//                    }
//                }
            )
        )
    }
}