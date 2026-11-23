package com.example.pagoflex.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.pagoflex.ui.login.LoginScreen
import com.example.pagoflex.ui.main.HomeScreen
import com.example.pagoflex.ui.main.SplashScreen
import com.example.pagoflex.ui.registro.RegistroScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    NavHost(navController, startDestination = "splash") {
        composable("splash") { SplashScreen(navController) }
        composable("login") { LoginScreen(navController) }
        composable("registro") { RegistroScreen(navController) }
        composable("home") { HomeScreen(navController) }
    }
}
