package com.example.pagoflex.ui.agente

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pagoflex.data.Session
import com.example.pagoflex.data.remote.dto.ReporteDto
import com.example.pagoflex.ui.main.AppViewModel
import com.example.pagoflex.ui.main.Buscador
import com.example.pagoflex.ui.main.CajaError
import com.example.pagoflex.ui.main.EvidenciaImagen
import com.example.pagoflex.util.Busqueda
import com.example.pagoflex.ui.main.Cargando
import com.example.pagoflex.ui.main.EstadoChip
import com.example.pagoflex.ui.main.Filtros
import com.example.pagoflex.ui.main.Tarjeta
import com.example.pagoflex.ui.main.Titulo
import com.example.pagoflex.ui.main.Vacio
import com.example.pagoflex.ui.theme.Error
import com.example.pagoflex.ui.theme.Ink500
import com.example.pagoflex.ui.theme.Ink600
import com.example.pagoflex.util.Formato
import kotlinx.coroutines.launch

private val FILTROS_REPORTE = listOf(
    "TODOS" to "Todos", "ABIERTO" to "Abiertos", "EN_GESTION" to "En gestión", "RESUELTO" to "Resueltos"
)

private const val TAMANO_PAGINA = 10

@Composable
fun BandejaScreen(vm: AppViewModel) {
    val estado by vm.reportes.collectAsStateWithLifecycle()
    var filtro by remember { mutableStateOf("TODOS") }
    var visibles by remember { mutableStateOf(TAMANO_PAGINA) }
    var busqueda by remember { mutableStateOf("") }
    var seleccionado by remember { mutableStateOf<ReporteDto?>(null) }
    LaunchedEffect(Unit) { vm.cargarReportes() }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Titulo("Bandeja de reportes")
        Buscador(busqueda, "Buscar por número, motivo o folio") { busqueda = it; visibles = TAMANO_PAGINA }
        Filtros(FILTROS_REPORTE, filtro) { filtro = it; visibles = TAMANO_PAGINA }
        val lista = estado.datos
        when {
            lista != null -> {
                val filtrados = lista
                    .filter { filtro == "TODOS" || it.estado == filtro }
                    .filter { Busqueda.coincide(listOf(it.numero, it.motivo, it.folio, it.comentario), busqueda) }
                if (filtrados.isEmpty()) Vacio("No hay reportes en esta vista.")
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filtrados.take(visibles), key = { it.id }) { r ->
                        Tarjeta(onClick = { seleccionado = r }) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(r.numero, fontWeight = FontWeight.Bold)
                                EstadoChip(r.estado)
                            }
                            Text("${r.folio ?: ""} · ${Formato.fecha(r.fecha)}", color = Ink500, fontSize = 12.sp)
                            Text(r.motivo, fontSize = 14.sp)
                            if (r.atrasado == true) Text("Atrasado: más de 2 días hábiles sin atender", color = Error, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (filtrados.size > visibles) {
                        item {
                            OutlinedButton(onClick = { visibles += TAMANO_PAGINA }, modifier = Modifier.fillMaxWidth()) {
                                Text("Ver más (${filtrados.size - visibles} restantes)")
                            }
                        }
                    }
                }
            }
            estado.cargando -> Cargando()
            estado.error != null -> CajaError(estado.error ?: "", { vm.cargarReportes() })
        }
    }
    seleccionado?.let { r ->
        DetalleReporteDialogo(vm, r, onCerrar = { seleccionado = null }, onCambio = { vm.cargarReportes() })
    }
}

@Composable
private fun DetalleReporteDialogo(vm: AppViewModel, r: ReporteDto, onCerrar: () -> Unit, onCambio: () -> Unit) {
    var respuesta by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var ocupado by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val esMio = r.estado == "EN_GESTION" && r.agenteId == Session.id
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("${r.numero} · ${Formato.estado(r.estado)}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Compromiso: ${r.folio ?: "-"}", fontSize = 14.sp)
                Text("Motivo: ${r.motivo}", fontSize = 14.sp)
                r.comentario?.let { Text("Comentario: $it", fontSize = 14.sp, color = Ink600) }
                r.respuesta?.let { Text("Respuesta: $it", fontSize = 14.sp) }
                if (r.tieneEvidencia == true) EvidenciaImagen(vm, r.id)
                if (esMio) {
                    OutlinedTextField(
                        value = respuesta,
                        onValueChange = { if (it.length <= 500) respuesta = it },
                        label = { Text("Respuesta para el usuario") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                error?.let { Text(it, color = Error, fontSize = 13.sp) }
            }
        },
        confirmButton = {
            when {
                r.estado == "ABIERTO" -> TextButton(enabled = !ocupado, onClick = {
                    ocupado = true
                    scope.launch {
                        vm.tomar(r.id).onSuccess { onCambio(); onCerrar() }.onFailure { error = it.message }
                        ocupado = false
                    }
                }) { Text("Tomar reporte") }
                esMio -> TextButton(enabled = !ocupado, onClick = {
                    if (respuesta.isBlank()) {
                        error = "Escribe una respuesta para el usuario."
                        return@TextButton
                    }
                    ocupado = true
                    scope.launch {
                        vm.resolver(r.id, respuesta).onSuccess { onCambio(); onCerrar() }.onFailure { error = it.message }
                        ocupado = false
                    }
                }) { Text("Resolver") }
            }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cerrar") } }
    )
}
