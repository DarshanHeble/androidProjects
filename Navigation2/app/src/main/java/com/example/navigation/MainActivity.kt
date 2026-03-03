package com.example.navigation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.navigation.ui.theme.NavigationTheme

class MainActivity : ComponentActivity() {
    companion object {
        val items: List<Item> = listOf(
            Item(
                title = "item 1",
                image = R.drawable.img
            ),
            Item(
                title = "item 2",
                image = R.drawable.img
            ),
            Item(
                title = "item 3",
                image = R.drawable.img
            ),
            Item(
                title = "item 1",
                image = R.drawable.img
            ),
            Item(
                title = "item 2",
                image = R.drawable.img
            ),
            Item(
                title = "item 3",
                image = R.drawable.img
            ),
            Item(
                title = "item 1",
                image = R.drawable.img
            ),
            Item(
                title = "item 2",
                image = R.drawable.img
            ),
            Item(
                title = "item 3",
                image = R.drawable.img
            )
        )
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NavigationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val navHostController= rememberNavController()
                    NavHost(
                        navController = navHostController,
                        startDestination = "home_screen",
                        modifier = Modifier.padding(innerPadding)

                    ) {
                        composable("home_screen") {
                            HomeScreen(navHostController)
                        }
                        composable("lazy_row_screen") {
                            LazyRowScreen()
                        }
                        composable("lazy_column_screen") {
                            LazyColumnScreen()
                        }
                        composable("lazy_grid_screen") {
                            LazyGridScreen()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    navHostController: NavHostController
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(onClick = {navHostController.navigate("lazy_row_screen")})
        {
            Text(text = "Lazy Row")
        }
        Spacer(modifier = Modifier.height(30.dp))

        Button(onClick = {navHostController.navigate("lazy_column_screen")})
        {
            Text(text = "Lazy Column")
        }
        Spacer(modifier = Modifier.height(30.dp))

        Button(onClick = {navHostController.navigate("lazy_grid_screen")})
        {
            Text(text = "Lazy Grid")
        }
        Spacer(modifier = Modifier.height(30.dp))
    }

}