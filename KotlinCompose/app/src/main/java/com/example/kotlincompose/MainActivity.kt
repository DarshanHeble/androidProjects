package com.example.kotlincompose

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kotlincompose.ui.theme.KotlinComposeTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KotlinComposeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainContent(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainContent(modifier: Modifier = Modifier) {
    // 1. Get the current context to show a Toast
    val context = LocalContext.current

    // 2. Use a Column to arrange elements vertically and center them
    Column(
        modifier = modifier.fillMaxSize(), // Make the column fill the whole screen
        verticalArrangement = Arrangement.Center, // Center items vertically
        horizontalAlignment = Alignment.CenterHorizontally // Center items horizontally
    ) {
        Text(
            text = "Hello Android!",
        )

        // 3. Add a Button below the text
        Button(
            onClick = {
                // 4. Show a Toast message when the button is clicked
                Toast.makeText(context, "Welcome to Compose!", Toast.LENGTH_SHORT).show()
            },
            // Add some space between the Text and the Button
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text(text = "Click Me")
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

//@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    KotlinComposeTheme {
        Greeting("Android")
    }
}