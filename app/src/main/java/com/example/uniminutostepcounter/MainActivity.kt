package com.example.uniminutostepcounter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.uniminutostepcounter.ui.screens.HistoryScreen
import com.example.uniminutostepcounter.ui.screens.HomeScreen
import com.example.uniminutostepcounter.ui.theme.UniminutoStepCounterTheme
import com.example.uniminutostepcounter.viewmodel.StepCounterViewModel

/**
 * Activity principal de la aplicación Contador de Pasos.
 * Gestiona la navegación entre pantallas y el ciclo de vida del sensor.
 */
class MainActivity : ComponentActivity() {

    private lateinit var viewModel: StepCounterViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        viewModel = ViewModelProvider(this)[StepCounterViewModel::class.java]

        setContent {
            UniminutoStepCounterTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    StepCounterApp(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Reanudar el sensor si estaba activo
        if (::viewModel.isInitialized && viewModel.isTracking.value) {
            viewModel.accelerometerManager.startListening()
        }
    }

    override fun onPause() {
        super.onPause()
        // Pausar el sensor para ahorrar batería
        if (::viewModel.isInitialized) {
            viewModel.accelerometerManager.stopListening()
            viewModel.saveTodaySteps()
        }
    }
}

/**
 * Composable raíz con navegación entre Home e Historial.
 */
@Composable
fun StepCounterApp(
    viewModel: StepCounterViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier
    ) {
        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToHistory = {
                    navController.navigate("history")
                }
            )
        }

        composable("history") {
            HistoryScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}