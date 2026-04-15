package com.example.ecologiactividad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ecologiactividad.ui.screen.LogScreen
import com.example.ecologiactividad.ui.screen.RecordEntryScreen
import com.example.ecologiactividad.ui.theme.EcologiActividadTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EcologiActividadTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "log") {
        composable("log") {
            LogScreen(onAddClick = { navController.navigate("record") })
        }
        composable("record") {
            RecordEntryScreen(onBack = { navController.popBackStack() })
        }
    }
}
