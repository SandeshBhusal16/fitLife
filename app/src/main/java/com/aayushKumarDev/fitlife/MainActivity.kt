package com.aayushKumarDev.fitlife

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.aayushKumarDev.fitlife.ui.navigation.FitLifeNavGraph
import com.aayushKumarDev.fitlife.ui.theme.FitLifeTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main activity for the FitLife application.
 *
 * This activity serves as the entry point and hosts all navigation.
 * It is annotated with @AndroidEntryPoint to enable Hilt dependency injection.
 *
 * The activity uses Jetpack Compose for UI rendering and follows
 * a single-activity architecture pattern.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FitLifeTheme {
                FitLifeApp()
            }
        }
    }
}

/**
 * Main composable for the FitLife application.
 *
 * This composable sets up the navigation controller and the main app structure.
 * The Scaffold provides a consistent app layout with support for top bars,
 * bottom bars, and floating action buttons as needed.
 */
@Composable
fun FitLifeApp() {
    val navController = rememberNavController()

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        FitLifeNavGraph(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
