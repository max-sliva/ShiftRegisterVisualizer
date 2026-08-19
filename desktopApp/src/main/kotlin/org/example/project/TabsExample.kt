package org.example.project

import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Compose Desktop Tabs"
    ) {
        // 1. State to track the selected tab
        var selectedTabIndex by remember { mutableIntStateOf(0) }
        val tabs = listOf("Dashboard", "Settings", "Profile")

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
                            0 -> DashboardContent()
                            1 -> SettingsContent()
                            2 -> ProfileContent()
                        }
                    }
                }
            }
        }
    }
}

// --- Dummy Content Composables ---

@Composable
fun DashboardContent() {
    Text("Welcome to the Dashboard!", style = MaterialTheme.typography.h1)
}

@Composable
fun SettingsContent() {
    Text("Adjust your Settings here.", style = MaterialTheme.typography.h1)
}

@Composable
fun ProfileContent() {
    Text("View your Profile.", style = MaterialTheme.typography.h1)
}