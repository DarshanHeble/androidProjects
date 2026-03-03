package com.example.cia

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun ConfirmationScreen(
    navController: NavController,
    viewModel: RegistrationViewModel
) {
    val context = LocalContext.current
    val data = viewModel.userData

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Confirm Your Details",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                HorizontalDivider()

                Text("Name: ${data.name}")
                Text("Mobile: ${data.mobile}")
                Text("Email: ${data.email}")
                Text("College: ${data.college}")
                Text("Group: ${data.group}")
                Text("Events: ${data.eventCount}")

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    onClick = {
                        Toast.makeText(
                            context,
                            "Thank you for registering for Revelations 2026 🎉",
                            Toast.LENGTH_LONG
                        ).show()

                        navController.popBackStack(Screen.Welcome.route, false)
                    }
                ) {
                    Text(
                        text = "Confirm & Submit",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
