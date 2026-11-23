package com.example.pagoflex.ui.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.Report
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pagoflex.avisos.AvisosPrefs
import com.example.pagoflex.avisos.AvisosWorker
import com.example.pagoflex.data.Session
import com.example.pagoflex.data.repository.TokenDataStore
import com.example.pagoflex.ui.agente.BandejaScreen
import com.example.pagoflex.ui.ejecutivo.CobranzaScreen
import com.example.pagoflex.ui.ejecutivo.EmpresaCompromisosScreen
import com.example.pagoflex.ui.ejecutivo.EmpresaDetalleScreen
import com.example.pagoflex.ui.ejecutivo.RegistrarScreen
import com.example.pagoflex.ui.usuario.AvisosScreen
import com.example.pagoflex.ui.usuario.ComprobanteScreen
import com.example.pagoflex.ui.usuario.CompromisosScreen
import com.example.pagoflex.ui.usuario.DetalleCompromisoScreen
import com.example.pagoflex.ui.usuario.HistorialScreen
import com.example.pagoflex.ui.usuario.MisReportesScreen
import com.example.pagoflex.ui.usuario.PagarScreen
import com.example.pagoflex.ui.usuario.ReportarScreen
import com.example.pagoflex.ui.usuario.ResumenScreen
import kotlinx.coroutines.launch

data class Destino(val ruta: String, val titulo: String, val icono: ImageVector)

private val DESTINOS_USUARIO = listOf(
    Destino("resumen", "Inicio", Icons.Filled.Home),
    Destino("compromisos", "Compromisos", Icons.Filled.List),
    Destino("historial", "Historial", Icons.Filled.History),
    Destino("reportes", "Reportes", Icons.Filled.Report),
    Destino("avisos", "Avisos", Icons.Filled.Notifications)
)

private val DESTINOS_AGENTE = listOf(Destino("bandeja", "Bandeja", Icons.Filled.Inbox))

private val DESTINOS_EJECUTIVO = listOf(
    Destino("emp_compromisos", "Compromisos", Icons.Filled.List),
    Destino("emp_registrar", "Registrar", Icons.Filled.PostAdd),
    Destino("emp_cobranza", "Cobranza", Icons.Filled.Assessment)
)

fun destinosPorRol(rol: String): List<Destino> = when (rol) {
    "AGENTE" -> DESTINOS_AGENTE
    "EJECUTIVO" -> DESTINOS_EJECUTIVO
    else -> DESTINOS_USUARIO
}

private fun tituloDe(ruta: String?, destinos: List<Destino>): String = when {
    ruta == null -> "PagoFlex"
    ruta.startsWith("compromiso/") || ruta.startsWith("emp_detalle/") -> "Detalle"
    ruta.startsWith("pagar/") -> "Pagar"
    ruta.startsWith("comprobante/") -> "Comprobante"
    ruta.startsWith("reportar/") -> "Reportar"
    else -> destinos.firstOrNull { it.ruta == ruta }?.titulo ?: "PagoFlex"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(raiz: NavController, vm: AppViewModel = viewModel()) {
    if (Session.token == null) {
        LaunchedEffect(Unit) { raiz.navigate("login") { popUpTo("home") { inclusive = true } } }
        return
    }
    val nav = rememberNavController()
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()
    val destinos = destinosPorRol(Session.rol)
    val entrada by nav.currentBackStackEntryAsState()
    val ruta = entrada?.destination?.route
    val esRaiz = destinos.any { it.ruta == ruta }

    LaunchedEffect(Unit) {
        if (Session.rol == "USUARIO") {
            vm.cargarPerfil()
            if (AvisosPrefs.dias(contexto) != 0) AvisosWorker.programar(contexto)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tituloDe(ruta, destinos)) },
                navigationIcon = {
                    if (!esRaiz && ruta != null) {
                        IconButton(onClick = { nav.popBackStack() }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = {
                        scope.launch {
                            TokenDataStore(contexto).clearToken()
                            AvisosWorker.cancelar(contexto)
                            Session.cerrar()
                            raiz.navigate("login") { popUpTo("home") { inclusive = true } }
                        }
                    }) { Icon(Icons.Filled.Logout, contentDescription = "Cerrar sesión") }
                }
            )
        },
        bottomBar = {
            if (destinos.size > 1 && esRaiz) {
                NavigationBar {
                    destinos.forEach { d ->
                        NavigationBarItem(
                            selected = ruta == d.ruta,
                            onClick = {
                                nav.navigate(d.ruta) {
                                    popUpTo(destinos.first().ruta)
                                    launchSingleTop = true
                                }
                            },
                            icon = { Icon(d.icono, contentDescription = d.titulo) },
                            label = { Text(d.titulo) }
                        )
                    }
                }
            }
        }
    ) { relleno ->
        val idArg = listOf(navArgument("id") { type = NavType.LongType })
        NavHost(nav, startDestination = destinos.first().ruta, modifier = Modifier.padding(relleno)) {
            composable("resumen") { ResumenScreen(vm) }
            composable("compromisos") { CompromisosScreen(vm, nav) }
            composable("historial") { HistorialScreen(vm, nav) }
            composable("reportes") { MisReportesScreen(vm) }
            composable("avisos") { AvisosScreen(vm) }
            composable("compromiso/{id}", idArg) { DetalleCompromisoScreen(vm, nav, it.arguments?.getLong("id") ?: 0L) }
            composable("pagar/{id}", idArg) { PagarScreen(vm, nav, it.arguments?.getLong("id") ?: 0L) }
            composable("comprobante/{id}", idArg) { ComprobanteScreen(vm, it.arguments?.getLong("id") ?: 0L) }
            composable("reportar/{id}", idArg) { ReportarScreen(vm, nav, it.arguments?.getLong("id") ?: 0L) }
            composable("bandeja") { BandejaScreen(vm) }
            composable("emp_compromisos") { EmpresaCompromisosScreen(vm, nav) }
            composable("emp_detalle/{id}", idArg) { EmpresaDetalleScreen(vm, nav, it.arguments?.getLong("id") ?: 0L) }
            composable("emp_registrar") { RegistrarScreen(vm) }
            composable("emp_cobranza") { CobranzaScreen(vm) }
        }
    }
}
