package com.example.activitylifecycle

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.concurrent.thread

private const val TAG = "MainActivity"

class MainActivity : ComponentActivity() {

    private val logList = mutableStateListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Log the creation immediately
        logEntry("onCreate called")

        // 2. Start capturing the system Logcat stream in a background thread
        thread(start = true) {
            readLogcat()
        }

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    LogScreen(logList)
                }
            }
        }
    }

    private fun logEntry(hook: String) {
        Log.d(TAG, "=> $hook")
    }

    // --- OVERRIDING EVERY ACTIVITY LIFECYCLE HOOK ---
    override fun onStart() { super.onStart(); logEntry("onStart called") }
    override fun onResume() { super.onResume(); logEntry("onResume called") }
    override fun onPause() { super.onPause(); logEntry("onPause called") }
    override fun onStop() { super.onStop(); logEntry("onStop called") }
    override fun onRestart() { super.onRestart(); logEntry("onRestart called") }
    override fun onDestroy() {
        super.onDestroy()
        // This will print to Android Studio's Logcat even if the UI is gone
        logEntry("onDestroy called")
    }

    private fun readLogcat() {
        try {
            val process = Runtime.getRuntime().exec("logcat -v threadtime $TAG:V *:S")
            val reader = BufferedReader(InputStreamReader(process.inputStream))

            reader.forEachLine { line ->
                if (line.contains(TAG)) {
                    // Update the state list on the UI thread
                    runOnUiThread { logList.add(line) }
                }
            }
        } catch (e: Exception) {
            runOnUiThread { logList.add("Error reading Logcat: ${e.message}") }
        }
    }
}

@Composable
fun LogScreen(logs: List<String>) {
    val verticalState = rememberLazyListState()
    val horizontalState = rememberScrollState()

    // Automatic vertical scroll to the newest log entry
    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) {
            verticalState.animateScrollToItem(logs.size - 1)
        }
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)
        .statusBarsPadding()) {
        Row {
            Image(
                painter = painterResource(id = R.drawable.img), // Change 'my_photo' to your file name
                contentDescription = "User Photo",
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape) // Makes the photo circular
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(25.dp))

            Column (modifier = Modifier.padding(10.dp)){
                Text(
                    text = "Darshan Heble",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 20.sp
                )
                Text(
                    text = "2547119",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 20.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(20.dp))
        Text(
            text = "Activity Lifecycle Tracker",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF0A0A0A), // Terminal Black
            shape = MaterialTheme.shapes.extraSmall,
            tonalElevation = 4.dp
        ) {
            // Bidirectional Scrolling Container
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(horizontalState)
                    .padding(8.dp)
            ) {
                LazyColumn(
                    state = verticalState,
                    modifier = Modifier.width(2000.dp) // Large width to prevent line wrapping
                ) {
                    items(logs) { log ->
                        Text(
                            text = log,
                            // Neon Green for lifecycle hooks, White for metadata
                            color = if (log.contains("=>")) Color(0xFF00FF41) else Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            ),
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}