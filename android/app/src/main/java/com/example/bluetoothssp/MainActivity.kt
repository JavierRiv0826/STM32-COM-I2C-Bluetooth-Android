package com.example.bluetoothssp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Text
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bluetoothssp.presentation.connection.ConnectionScreen
import com.example.bluetoothssp.presentation.screen.ScanScreen
import com.example.bluetoothssp.presentation.viewmodel.ScanViewModel
import com.example.bluetoothssp.ui.theme.BluetoothSSPTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            BluetoothSSPTheme {

                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "scan"
                ) {

                    composable("scan") {

                        val viewModel: ScanViewModel = hiltViewModel()

                        ScanScreen(
                            viewModel = viewModel,
                            onDeviceSelected = { address ->
                                navController.navigate("connection/$address")
                            }
                        )
                    }

                    composable("connection/{address}") { backStackEntry ->
                        val address = backStackEntry.arguments?.getString("address") ?: ""

                        ConnectionScreen(
                            address = address,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = "main/{address}",
                        arguments = listOf(
                            navArgument("address") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->

                        val address = backStackEntry
                            .arguments
                            ?.getString("address") ?: ""

                        Text("Selected device: $address")
                    }
                }
            }
        }
    }
}
