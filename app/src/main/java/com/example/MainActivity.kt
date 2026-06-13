package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.AppDatabase
import com.example.data.ProfileRepository
import com.example.ui.NexusViewModel
import com.example.ui.NexusViewModelFactory
import com.example.ui.screens.NexusScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ScriptingScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val db = AppDatabase.getDatabase(this)
        val repo = ProfileRepository(db.profileDao())
        
        setContent {
            val viewModel: NexusViewModel = viewModel(factory = NexusViewModelFactory(repo))
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()
            
            MyApplicationTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(navController = navController, startDestination = "nexus") {
                        composable("nexus") {
                            NexusScreen(
                                viewModel = viewModel,
                                onNavigateToProfiles = { navController.navigate("profiles") },
                                onNavigateToScripting = { navController.navigate("scripting") }
                            )
                        }
                        composable("profiles") {
                            ProfileScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("scripting") {
                            ScriptingScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}

