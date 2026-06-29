package com.example.instisilent

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.instisilent.ui.theme.InstiSilentTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101
            )
        }

        enableEdgeToEdge()
        setContent {
            InstiSilentTheme {
                // The NavController keeps track of which page we are on
                val navController = rememberNavController()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = { Text("InstiSilent", fontWeight = FontWeight.Black) },
                            actions = {
                                // The "i" icon button to go to the About page
                                IconButton(onClick = { navController.navigate("about") }) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = "About"
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                ) { padding ->
                    // NavHost acts as a container for your different screens
                    NavHost(
                        navController = navController,
                        startDestination = "dashboard",
                        modifier = Modifier.padding(padding)
                    ) {
                        composable("dashboard") {
                            SravansInstiApp(navController)
                        }
                        composable("about") {
                            AboutPage(navController)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SravansInstiApp(navController: NavController, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scheduler = remember { ClassScheduler(context) }

    // State for toggling between Freshie and Senior timings
    var isSenior by remember { mutableStateOf(true) }

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "InstiSilent", fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Text(text = "IIT Madras Edition", color = Color.Gray)

        Spacer(modifier = Modifier.height(40.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Freshie")
            Switch(checked = isSenior, onCheckedChange = { isSenior = it })
            Text("Senior")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Fixed Slots Protected:", fontWeight = FontWeight.Bold)
                Text("A, B, C, D, E, F, G", color = Color(0xFF2E7D32))
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = {
                val allSlots = listOf("A", "B", "C", "D", "E", "F", "G")
                scheduler.scheduleAlarmsForSlots(allSlots)
                Toast.makeText(context, "All Insti Alarms Synced!", Toast.LENGTH_LONG).show()
            },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A73E8))
        ) {
            Text("SYNC FULL SCHEDULE", fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text("Sets silent alarms for the whole week.", fontSize = 11.sp, color = Color.Gray)
    }
}

@Composable
fun AboutPage(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // App Icon Placeholder
        Surface(
            modifier = Modifier.size(80.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("IS", fontSize = 32.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("InstiSilent", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("v1.0.0", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            "Created by Sravan\nIIT Madras\n\nAutomating classroom silence so you don't have to.",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Button to go back to the dashboard
        OutlinedButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back to Dashboard")
        }
    }
}