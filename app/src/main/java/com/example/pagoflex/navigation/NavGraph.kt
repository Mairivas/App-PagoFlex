package com.example.pagoflex.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.pagoflex.ui.login.LoginScreen
import com.example.pagoflex.ui.registro.RegistroScreen
import com.example.pagoflex.ui.inicio.InicioUsuarioFinalScreen
import com.example.pagoflex.ui.inicio.InicioAgenteScreen
import com.example.pagoflex.ui.inicio.InicioEjecutivoScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    NavHost(navController, startDestination = "login") {
        composable("login") {
            LoginScreen(navController)
        }
        composable("registro") {
            RegistroScreen(navController)
        }
        composable("inicio_usuario_final") {
            InicioUsuarioFinalScreen(navController)
        }
        composable("inicio_agente") {
            InicioAgenteScreen(navController)
        }
        composable("inicio_ejecutivo") {
            InicioEjecutivoScreen(navController)
        }
    }
}