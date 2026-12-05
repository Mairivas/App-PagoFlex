package com.example.pagoflex.ui.ejecutivo

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.pagoflex.data.remote.dto.CompromisoDto
import com.example.pagoflex.data.remote.dto.CrearCompromisoRequest
import com.example.pagoflex.data.remote.dto.ReporteDto
import com.example.pagoflex.ui.main.AppViewModel
import com.example.pagoflex.ui.main.BotonPrincipal
import com.example.pagoflex.ui.main.BotonVerMas
import com.example.pagoflex.ui.main.Buscador
import com.example.pagoflex.util.Busqueda
import com.example.pagoflex.ui.main.CajaError
import com.example.pagoflex.ui.main.Cargando
import com.example.pagoflex.ui.main.EstadoChip
import com.example.pagoflex.ui.main.EvidenciaImagen
import com.example.pagoflex.ui.main.Fila
import com.example.pagoflex.ui.main.Filtros
import com.example.pagoflex.ui.main.Tarjeta
import com.example.pagoflex.ui.main.TarjetaCompromiso
import com.example.pagoflex.ui.main.Titulo
import com.example.pagoflex.ui.main.Vacio
import com.example.pagoflex.ui.theme.Error
import com.example.pagoflex.ui.theme.Ink500
import com.example.pagoflex.ui.theme.Ink600
import com.example.pagoflex.ui.theme.Success
import com.example.pagoflex.util.Formato
import com.example.pagoflex.util.RutValidator
import kotlinx.coroutines.launch
import java.time.LocalDate

private val FILTROS_EMPRESA = listOf(
    "TODOS" to "Todos", "PENDIENTE" to "Pendientes", "VENCIDO" to "Vencidos",
    "EN_REVISION" to "En revisión", "PAGADO" to "Pagados", "ANULADO" to "Anulados"
)

@Composable
fun EmpresaCompromisosScreen(vm: AppViewModel, nav: NavController) {
    val estado by vm.compromisos.collectAsStateWithLifecycle()
    var filtro by remember { mutableStateOf("TODOS") }
    var mes by remember { mutableStateOf("TODOS") }
    var busqueda by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf(Busqueda.TAMANO_PAGINA) }
    LaunchedEffect(Unit) { vm.cargarCompromisos() }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Titulo("Compromisos de mi empresa")
        Buscador(busqueda, "Buscar por concepto, folio o estado") { busqueda = it; cantidad = Busqueda.TAMANO_PAGINA }
        Filtros(FILTROS_EMPRESA, filtro) { filtro = it; cantidad = Busqueda.TAMANO_PAGINA }
        val lista = estado.datos
        when {
            lista != null -> {
                val meses = listOf("TODOS" to "Todos los meses") +
                    lista.map { it.vencimiento.take(7) }.distinct().sortedDescending().map { it to Formato.fecha(it + "-01").drop(3) }
                Filtros(meses, mes) { mes = it; cantidad = Busqueda.TAMANO_PAGINA }
                val visibles = lista
                    .filter { filtro == "TODOS" || it.estado == filtro }
                    .filter { mes == "TODOS" || it.vencimiento.startsWith(mes) }
                    .filter { Busqueda.coincide(listOf(it.concepto, it.folio, Formato.estado(it.estado)), busqueda) }
                if (visibles.isEmpty()) Vacio("No hay compromisos en esta vista.")
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(visibles.take(cantidad), key = { it.id }) { c -> TarjetaCompromiso(c) { nav.navigate("emp_detalle/${c.id}") } }
                    if (visibles.size > cantidad) {
                        item { BotonVerMas(visibles.size - cantidad) { cantidad += Busqueda.TAMANO_PAGINA } }
                    }
                }
            }
            estado.cargando -> Cargando()
            estado.error != null -> CajaError(estado.error ?: "", { vm.cargarCompromisos() })
        }
    }
}

private val MOTIVOS_ANULACION = listOf("Repactación", "Error de registro", "Pagado directamente a la empresa", "Otro")

@Composable
fun EmpresaDetalleScreen(vm: AppViewModel, nav: NavController, id: Long) {
    var resultado by remember { mutableStateOf<Result<CompromisoDto>?>(null) }
    var anulando by remember { mutableStateOf(false) }
    var reporte by remember { mutableStateOf<ReporteDto?>(null) }
    LaunchedEffect(id) {
        resultado = vm.compromiso(id)
        reporte = null
        if (resultado?.getOrNull()?.estado == "EN_REVISION") {
            reporte = vm.reporteDeCompromiso(id).getOrNull()
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val r = resultado
        if (r == null) {
            Cargando()
            return@Column
        }
        val c = r.getOrNull()
        if (c == null) {
            CajaError(r.exceptionOrNull()?.message ?: "No pudimos cargar el compromiso.")
            return@Column
        }
        Titulo("Detalle del compromiso")
        Tarjeta {
            EstadoChip(c.estado)
            Fila("Folio", c.folio)
            Fila("Concepto", c.concepto)
            Fila("Cuota", Formato.cuota(c.cuotaNumero, c.cuotaTotal))
            Fila("Vencimiento", Formato.fecha(c.vencimiento))
            Fila("Monto", Formato.clp(c.monto))
            Fila("Recargo", Formato.clp(c.recargo))
            Fila("Total", Formato.clp(c.total), destacado = true)
            if (c.fechaPago != null) Fila("Pagado el", Formato.fechaHora(c.fechaPago))
            if (c.motivoAnulacion != null) Fila("Motivo de anulación", c.motivoAnulacion)
        }
        if (c.estado == "EN_REVISION") {
            Text("Este compromiso está en revisión por un reporte del usuario (solo lectura).", color = Ink600, fontSize = 14.sp)
            reporte?.let { r ->
                Titulo("Reporte del usuario")
                Tarjeta {
                    EstadoChip(r.estado)
                    Fila("Número", r.numero)
                    Fila("Fecha", Formato.fechaHora(r.fecha))
                    Fila("Motivo", r.motivo)
                    if (!r.comentario.isNullOrBlank()) Fila("Comentario", r.comentario)
                    if (!r.respuesta.isNullOrBlank()) Fila("Respuesta", r.respuesta)
                    if (r.tieneEvidencia == true) EvidenciaImagen(vm, r.id)
                }
            }
        }
        if (c.estado == "PENDIENTE" || c.estado == "VENCIDO" || c.estado == "EN_REVISION") {
            OutlinedButton(onClick = { anulando = true }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Anular compromiso", color = Error)
            }
        }
        if (anulando) {
            AnularDialogo(vm, c.id, onCerrar = { anulando = false }, onAnulado = {
                vm.cargarCompromisos()
                nav.popBackStack()
            })
        }
    }
}

@Composable
private fun AnularDialogo(vm: AppViewModel, id: Long, onCerrar: () -> Unit, onAnulado: () -> Unit) {
    var motivo by remember { mutableStateOf(MOTIVOS_ANULACION.first()) }
    var comentario by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var ocupado by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Anular compromiso") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                MOTIVOS_ANULACION.forEach { opcion ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = motivo == opcion, onClick = { motivo = opcion })
                        Text(opcion, fontSize = 14.sp)
                    }
                }
                OutlinedTextField(
                    value = comentario,
                    onValueChange = { comentario = it },
                    label = { Text(if (motivo == "Otro") "Comentario (obligatorio)" else "Comentario (opcional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let { Text(it, color = Error, fontSize = 13.sp) }
            }
        },
        confirmButton = {
            TextButton(enabled = !ocupado, onClick = {
                if (motivo == "Otro" && comentario.isBlank()) {
                    error = "Cuéntanos el motivo en el comentario."
                    return@TextButton
                }
                ocupado = true
                scope.launch {
                    vm.anular(id, motivo, comentario.ifBlank { null })
                        .onSuccess { onAnulado() }
                        .onFailure { error = it.message }
                    ocupado = false
                }
            }) { Text("Anular") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}

@Composable
fun RegistrarScreen(vm: AppViewModel) {
    var rut by remember { mutableStateOf("") }
    var concepto by remember { mutableStateOf("") }
    var monto by remember { mutableStateOf("") }
    var vencimiento by remember { mutableStateOf<LocalDate?>(null) }
    var cuota by remember { mutableStateOf("") }
    var cuotas by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var exito by remember { mutableStateOf<String?>(null) }
    var ocupado by remember { mutableStateOf(false) }
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Titulo("Registrar compromiso")
        OutlinedTextField(rut, { rut = it }, label = { Text("RUT de la persona") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(concepto, { concepto = it }, label = { Text("Concepto") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            monto, { monto = it.filter(Char::isDigit) }, label = { Text("Monto en pesos") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()
        )
        OutlinedButton(onClick = {
            val hoy = LocalDate.now()
            DatePickerDialog(contexto, { _, a, m, d -> vencimiento = LocalDate.of(a, m + 1, d) }, hoy.year, hoy.monthValue - 1, hoy.dayOfMonth).show()
        }, modifier = Modifier.fillMaxWidth()) {
            Text(vencimiento?.let { "Vencimiento: " + Formato.fecha(it.toString()) } ?: "Elegir fecha de vencimiento")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                cuota, { cuota = it.filter(Char::isDigit) }, label = { Text("Cuota N°") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                cuotas, { cuotas = it.filter(Char::isDigit) }, label = { Text("Total cuotas") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f)
            )
        }
        error?.let { CajaError(it) }
        exito?.let { Text(it, color = Success, fontWeight = FontWeight.SemiBold) }
        Spacer(Modifier.height(4.dp))
        BotonPrincipal(if (ocupado) "Registrando…" else "Registrar", habilitado = !ocupado) {
            exito = null
            val problema = validarRegistro(rut, concepto, monto, vencimiento, cuota, cuotas)
            if (problema != null) {
                error = problema
                return@BotonPrincipal
            }
            error = null
            ocupado = true
            scope.launch {
                val pedido = CrearCompromisoRequest(
                    RutValidator.format(rut), concepto.trim(), monto.toInt(), vencimiento.toString(),
                    cuota.toIntOrNull(), cuotas.toIntOrNull()
                )
                vm.registrar(pedido)
                    .onSuccess {
                        exito = "Compromiso ${it.folio} registrado."
                        rut = ""; concepto = ""; monto = ""; vencimiento = null; cuota = ""; cuotas = ""
                    }
                    .onFailure { error = it.message }
                ocupado = false
            }
        }
    }
}

fun validarRegistro(rut: String, concepto: String, monto: String, vencimiento: LocalDate?, cuota: String, cuotas: String): String? {
    if (rut.isBlank() || !RutValidator.isValid(rut)) return "Revisa el RUT: el dígito verificador no corresponde."
    if (concepto.isBlank()) return "Escribe el concepto del compromiso."
    val valor = monto.toIntOrNull()
    if (valor == null || valor <= 0) return "El monto debe ser un número mayor a cero."
    if (vencimiento == null) return "Elige la fecha de vencimiento."
    if (vencimiento.isBefore(LocalDate.now())) return "El vencimiento no puede ser anterior a hoy."
    if (cuota.isNotBlank() || cuotas.isNotBlank()) {
        val n = cuota.toIntOrNull()
        val t = cuotas.toIntOrNull()
        if (n == null || t == null || n < 1 || n > t) return "La cuota debe ser un número entre 1 y el total de cuotas."
    }
    return null
}

@Composable
fun CobranzaScreen(vm: AppViewModel) {
    val estado by vm.cobranza.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.cargarCobranza() }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Titulo("Cobranza del mes")
        val c = estado.datos
        when {
            c != null -> Tarjeta {
                Text("Mes ${c.mes}", color = Ink600, fontSize = 14.sp)
                Text(c.tasa?.let { it.toString().replace('.', ',') + "%" } ?: "-", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Success)
                Text("Tasa de cobranza", color = Ink500, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Fila("Compromisos del mes", c.compromisos.toString())
                Fila("Pagados", c.pagados.toString())
                Fila("Pendientes", c.pendientes.toString())
                Fila("Vencidos", c.vencidos.toString())
                Fila("Anulados", c.anulados.toString())
                Fila("Monto recaudado", Formato.clp(c.montoRecaudado), destacado = true)
            }
            estado.cargando -> Cargando()
            estado.error != null -> CajaError(estado.error ?: "", { vm.cargarCobranza() })
        }
    }
}
