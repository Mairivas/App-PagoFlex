package com.example.pagoflex.ui.main

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pagoflex.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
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
import com.example.pagoflex.ui.registro.RegistroScreen
import com.example.pagoflex.ui.agente.BandejaScreen
import com.example.pagoflex.ui.ejecutivo.CobranzaScreen
import com.example.pagoflex.ui.ejecutivo.EmpresaCompromisosScreen
import com.example.pagoflex.ui.ejecutivo.EmpresaDetalleScreen
import com.example.pagoflex.ui.ejecutivo.RegistrarScreen
import com.example.pagoflex.ui.perfil.PerfilScreen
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

private val DESTINOS_AGENTE = listOf(
    Destino("bandeja", "Bandeja", Icons.Filled.Inbox),
    Destino("crear_cuenta", "Crear cuenta", Icons.Filled.PersonAdd)
)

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
    ruta == "perfil" -> "Mi perfil"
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

    var confirmarSalida by remember { mutableStateOf(false) }
    if (confirmarSalida) {
        AlertDialog(
            onDismissRequest = { confirmarSalida = false },
            title = { Text("Cerrar sesión") },
            text = { Text("¿Quieres salir de PagoFlex?") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarSalida = false
                    scope.launch {
                        TokenDataStore(contexto).clearToken()
                        AvisosWorker.cancelar(contexto)
                        Session.cerrar()
                        raiz.navigate("login") { popUpTo("home") { inclusive = true } }
                    }
                }) { Text("Salir") }
            },
            dismissButton = { TextButton(onClick = { confirmarSalida = false }) { Text("Cancelar") } }
        )
    }

    LaunchedEffect(Unit) {
        if (Session.rol == "USUARIO") {
            vm.cargarPerfil()
            if (AvisosPrefs.dias(contexto) != 0) AvisosWorker.programar(contexto)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_favicon),
                            contentDescription = null,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(tituloDe(ruta, destinos), fontWeight = FontWeight.SemiBold)
                    }
                },
                navigationIcon = {
                    if (!esRaiz && ruta != null) {
                        IconButton(onClick = { nav.popBackStack() }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                },
                actions = {
                    if (ruta != "perfil") {
                        IconButton(onClick = { nav.navigate("perfil") }) {
                            Icon(Icons.Filled.Person, contentDescription = "Mi perfil")
                        }
                    }
                    IconButton(onClick = { confirmarSalida = true }) {
                        Icon(Icons.Filled.Logout, contentDescription = "Cerrar sesión")
                    }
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
        NavHost(
            nav,
            startDestination = destinos.first().ruta,
            modifier = Modifier.padding(relleno),
            enterTransition = { fadeIn(tween(280)) + slideInHorizontally(tween(280)) { it / 8 } },
            exitTransition = { fadeOut(tween(180)) },
            popEnterTransition = { fadeIn(tween(280)) },
            popExitTransition = { fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { it / 8 } }
        ) {
            composable("resumen") { ResumenScreen(vm) }
            composable("compromisos") { CompromisosScreen(vm, nav) }
            composable("historial") { HistorialScreen(vm, nav) }
            composable("reportes") { MisReportesScreen(vm) }
            composable("avisos") { AvisosScreen(vm) }
            composable("perfil") { PerfilScreen(vm) }
            composable("compromiso/{id}", idArg) { DetalleCompromisoScreen(vm, nav, it.arguments?.getLong("id") ?: 0L) }
            composable("pagar/{id}", idArg) { PagarScreen(vm, nav, it.arguments?.getLong("id") ?: 0L) }
            composable("comprobante/{id}", idArg) { ComprobanteScreen(vm, it.arguments?.getLong("id") ?: 0L) }
            composable("reportar/{id}", idArg) { ReportarScreen(vm, nav, it.arguments?.getLong("id") ?: 0L) }
            composable("bandeja") { BandejaScreen(vm) }
            composable("crear_cuenta") { RegistroScreen(nav, paraAgente = true) }
            composable("emp_compromisos") { EmpresaCompromisosScreen(vm, nav) }
            composable("emp_detalle/{id}", idArg) { EmpresaDetalleScreen(vm, nav, it.arguments?.getLong("id") ?: 0L) }
            composable("emp_registrar") { RegistrarScreen(vm) }
            composable("emp_cobranza") { CobranzaScreen(vm) }
        }
    }
}
