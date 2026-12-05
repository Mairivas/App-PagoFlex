package com.example.pagoflex.ui.usuario

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.pagoflex.ui.theme.Primary
import com.example.pagoflex.ui.theme.Secondary
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import com.example.pagoflex.util.MedioPago
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.pagoflex.avisos.AvisosPrefs
import com.example.pagoflex.avisos.AvisosWorker
import com.example.pagoflex.avisos.Notificador
import com.example.pagoflex.data.Session
import com.example.pagoflex.data.remote.dto.CompromisoDto
import com.example.pagoflex.data.remote.dto.PagoDto
import com.example.pagoflex.ui.main.AppViewModel
import com.example.pagoflex.ui.main.BotonPrincipal
import com.example.pagoflex.ui.main.BotonVerMas
import com.example.pagoflex.ui.main.Buscador
import com.example.pagoflex.ui.main.EvidenciaImagen
import com.example.pagoflex.ui.main.comprimirABase64
import com.example.pagoflex.ui.main.rememberLanzadorCamara
import com.example.pagoflex.util.Busqueda
import com.example.pagoflex.ui.main.CajaError
import com.example.pagoflex.ui.main.Cargando
import com.example.pagoflex.ui.main.EstadoChip
import com.example.pagoflex.ui.main.Fila
import com.example.pagoflex.ui.main.Filtros
import com.example.pagoflex.ui.main.Tarjeta
import com.example.pagoflex.ui.main.TarjetaCompromiso
import com.example.pagoflex.ui.main.Titulo
import com.example.pagoflex.ui.main.Vacio
import com.example.pagoflex.ui.theme.Ink500
import com.example.pagoflex.ui.theme.Ink600
import com.example.pagoflex.util.Formato
import com.example.pagoflex.util.RutValidator
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun ResumenScreen(vm: AppViewModel) {
    val resumen by vm.resumen.collectAsStateWithLifecycle()
    val cumplimiento by vm.cumplimiento.collectAsStateWithLifecycle()
    val indicadores by vm.indicadores.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        vm.cargarResumen()
        vm.cargarCumplimiento()
        vm.cargarIndicadores()
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Titulo("Hola, ${Session.nombre.substringBefore(" ")}")
        val r = resumen.datos
        when {
            r != null -> Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Primary, Secondary)))
                    .padding(20.dp)
            ) {
                Text("Total por pagar este mes", color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                Text(Formato.clp(r.totalPorPagarMes), fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(12.dp))
                Text("Próximo vencimiento: " + (r.proximoVencimiento?.let { Formato.fecha(it) } ?: "sin vencimientos"), color = Color.White, fontSize = 15.sp)
                Text("Compromisos vencidos: ${r.vencidos}", color = Color.White, fontSize = 15.sp)
                if (r.vencidos > 0) {
                    Text("Cuando puedas, ponte al día. Cada pago suma.", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                }
                Spacer(Modifier.height(6.dp))
                Text("Información actualizada: ${Formato.fechaHora(r.actualizadoEn)}", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp)
            }
            resumen.cargando -> Cargando()
            resumen.error != null -> CajaError(resumen.error ?: "", { vm.cargarResumen() })
        }
        val c = cumplimiento.datos
        if (c != null) {
            Tarjeta {
                Text("Tu cumplimiento", color = Ink600, fontSize = 14.sp)
                if (c.historialSuficiente && c.porcentaje != null) {
                    Text("${c.porcentaje.toString().replace('.', ',')}%  ·  ${c.categoria}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    Text("${c.aTiempo} de ${c.considerados} pagos a tiempo en los últimos 12 meses", color = Ink500, fontSize = 13.sp)
                } else {
                    Text("Historial insuficiente", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Text(c.mensaje, fontSize = 14.sp)
            }
        } else if (cumplimiento.error != null) {
            CajaError(cumplimiento.error ?: "", { vm.cargarCumplimiento() })
        }
        Tarjeta {
            Text("Indicadores del día", color = Ink600, fontSize = 14.sp)
            val m = indicadores.datos
            if (m != null && (m.uf?.valor != null || m.dolar?.valor != null)) {
                m.uf?.valor?.let { Fila("UF", "$ " + String.format(java.util.Locale("es", "CL"), "%,.2f", it)) }
                m.dolar?.valor?.let { Fila("Dólar", "$ " + String.format(java.util.Locale("es", "CL"), "%,.2f", it)) }
            } else if (indicadores.cargando) {
                Text("Cargando…", color = Ink500, fontSize = 13.sp)
            } else {
                Text("Indicadores no disponibles por ahora.", color = Ink500, fontSize = 13.sp)
            }
        }
    }
}

private val FILTROS_COMPROMISO = listOf(
    "VIGENTES" to "Vigentes", "PENDIENTE" to "Pendientes", "VENCIDO" to "Vencidos",
    "EN_REVISION" to "En revisión", "PAGADO" to "Pagados", "ANULADO" to "Anulados", "TODOS" to "Todos"
)

fun filtrarCompromisos(lista: List<CompromisoDto>, filtro: String): List<CompromisoDto> = when (filtro) {
    "TODOS" -> lista
    "VIGENTES" -> lista.filter { it.estado in listOf("PENDIENTE", "VENCIDO", "EN_REVISION") }
    else -> lista.filter { it.estado == filtro }
}

@Composable
fun CompromisosScreen(vm: AppViewModel, nav: NavController) {
    val estado by vm.compromisos.collectAsStateWithLifecycle()
    var filtro by remember { mutableStateOf("VIGENTES") }
    var busqueda by remember { mutableStateOf("") }
    var visibles by remember { mutableStateOf(Busqueda.TAMANO_PAGINA) }
    LaunchedEffect(Unit) { vm.cargarCompromisos() }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Titulo("Mis compromisos")
        Buscador(busqueda, "Buscar por empresa, concepto o folio") { busqueda = it; visibles = Busqueda.TAMANO_PAGINA }
        Filtros(FILTROS_COMPROMISO, filtro) { filtro = it; visibles = Busqueda.TAMANO_PAGINA }
        val lista = estado.datos
        when {
            lista != null -> {
                val filtrados = filtrarCompromisos(lista, filtro)
                    .filter { Busqueda.coincide(listOf(it.empresaNombre, it.concepto, it.folio), busqueda) }
                if (filtrados.isEmpty()) Vacio("No hay compromisos en esta vista.")
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filtrados.take(visibles), key = { it.id }) { c -> TarjetaCompromiso(c) { nav.navigate("compromiso/${c.id}") } }
                    if (filtrados.size > visibles) {
                        item { BotonVerMas(filtrados.size - visibles) { visibles += Busqueda.TAMANO_PAGINA } }
                    }
                }
            }
            estado.cargando -> Cargando()
            estado.error != null -> CajaError(estado.error ?: "", { vm.cargarCompromisos() })
        }
    }
}

@Composable
fun DetalleCompromisoScreen(vm: AppViewModel, nav: NavController, id: Long) {
    var resultado by remember { mutableStateOf<Result<CompromisoDto>?>(null) }
    val reportes by vm.reportes.collectAsStateWithLifecycle()
    val pagos by vm.pagos.collectAsStateWithLifecycle()
    val indicadores by vm.indicadores.collectAsStateWithLifecycle()
    LaunchedEffect(id) {
        resultado = vm.compromiso(id)
        vm.cargarReportes()
        vm.cargarPagos()
        if (indicadores.datos == null) vm.cargarIndicadores()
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
        Titulo(c.empresaNombre)
        Tarjeta {
            EstadoChip(c.estado)
            Fila("Folio", c.folio)
            Fila("Concepto", c.concepto)
            Fila("Cuota", Formato.cuota(c.cuotaNumero, c.cuotaTotal))
            Fila("Vencimiento", Formato.fecha(c.vencimiento))
            Fila("Monto original", Formato.clp(c.monto))
            Fila("Recargo", Formato.clp(c.recargo))
            if ((c.diasAtraso ?: 0) > 0) Fila("Días de atraso", c.diasAtraso.toString())
            Fila("Total a pagar", Formato.clp(c.total), destacado = true)
            Formato.uf(c.total, indicadores.datos?.uf?.valor)?.let { Fila("Equivale a (UF de hoy)", it) }
            if (c.estado == "ANULADO" && c.motivoAnulacion != null) Fila("Motivo de anulación", c.motivoAnulacion)
        }
        val reporte = reportes.datos?.filter { it.compromisoId == c.id }?.maxByOrNull { it.fecha }
        if (reporte != null) {
            Tarjeta {
                Text("Reporte ${reporte.numero}", fontWeight = FontWeight.Bold)
                EstadoChip(reporte.estado)
                Text("Motivo: ${reporte.motivo}", fontSize = 14.sp)
                reporte.respuesta?.let { Text("Respuesta: $it", fontSize = 14.sp) }
                if (reporte.tieneEvidencia == true) {
                    Spacer(Modifier.height(8.dp))
                    EvidenciaImagen(vm, reporte.id)
                }
            }
        }
        if (c.estado == "PAGADO") {
            val pago = pagos.datos?.firstOrNull { it.compromisoId == c.id }
            Tarjeta {
                Fila("Pagado el", Formato.fechaHora(c.fechaPago))
                if (pago != null) {
                    Fila("Canal", pago.canal)
                    Fila("A tiempo", if (pago.aTiempo) "Sí" else "No")
                }
            }
            if (pago != null) BotonPrincipal("Ver comprobante") { nav.navigate("comprobante/${pago.id}") }
        }
        if (c.estado == "PENDIENTE" || c.estado == "VENCIDO") {
            BotonPrincipal("Pagar ${Formato.clp(c.total)}") { nav.navigate("pagar/${c.id}") }
            OutlinedButton(onClick = { nav.navigate("reportar/${c.id}") }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Reportar un problema")
            }
        }
        if (c.estado == "EN_REVISION") {
            Text("Este compromiso está en revisión y no se puede pagar por ahora.", color = Ink600, fontSize = 14.sp)
        }
    }
}

@Composable
fun PagarScreen(vm: AppViewModel, nav: NavController, id: Long) {
    var resultado by remember { mutableStateOf<Result<CompromisoDto>?>(null) }
    var medio by remember { mutableStateOf(MedioPago.DIRECTO) }
    var titular by remember { mutableStateOf("") }
    var numero by remember { mutableStateOf("") }
    var vencimiento by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    var banco by remember { mutableStateOf<String?>(null) }
    var tipoCuenta by remember { mutableStateOf<String?>(null) }
    var numeroCuenta by remember { mutableStateOf("") }
    var rutTitular by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var enviando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val indicadores by vm.indicadores.collectAsStateWithLifecycle()
    LaunchedEffect(id) {
        resultado = vm.compromiso(id)
        if (indicadores.datos == null) vm.cargarIndicadores()
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val c = resultado?.getOrNull()
        if (resultado == null) {
            Cargando()
            return@Column
        }
        if (c == null) {
            CajaError(resultado?.exceptionOrNull()?.message ?: "No pudimos cargar el compromiso.")
            return@Column
        }
        Titulo("Confirmar pago")
        Tarjeta {
            Fila("Empresa", c.empresaNombre)
            Fila("Concepto", c.concepto)
            Fila("Monto", Formato.clp(c.monto))
            Fila("Recargo", Formato.clp(c.recargo))
            Fila("Total a pagar", Formato.clp(c.total), destacado = true)
            Formato.uf(c.total, indicadores.datos?.uf?.valor)?.let { Fila("Equivale a (UF de hoy)", it) }
        }
        Text("Medio de pago", fontWeight = FontWeight.SemiBold)
        MedioPago.MEDIOS.forEach { opcion ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = medio == opcion, onClick = { medio = opcion; error = null })
                Text(opcion)
            }
        }
        if (medio == MedioPago.TARJETA) {
            OutlinedTextField(titular, { titular = it }, label = { Text("Nombre del titular") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                numero, { numero = it.filter(Char::isDigit).take(16) }, label = { Text("Número de tarjeta") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    vencimiento, { vencimiento = it.filter(Char::isDigit).take(4) }, label = { Text("Vence (MMAA)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    cvv, { cvv = it.filter(Char::isDigit).take(3) }, label = { Text("CVV") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), modifier = Modifier.weight(1f)
                )
            }
        }
        if (medio == MedioPago.TRANSFERENCIA) {
            Text("Banco", fontSize = 14.sp, color = Ink600)
            Filtros(MedioPago.BANCOS.map { it to it }, banco ?: "") { banco = it }
            Text("Tipo de cuenta", fontSize = 14.sp, color = Ink600)
            Filtros(MedioPago.TIPOS_CUENTA.map { it to it }, tipoCuenta ?: "") { tipoCuenta = it }
            OutlinedTextField(
                numeroCuenta, { numeroCuenta = it.filter(Char::isDigit).take(12) }, label = { Text("Número de cuenta") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(rutTitular, { rutTitular = it }, label = { Text("RUT del titular") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        if (medio != MedioPago.DIRECTO) {
            Text("Por tu seguridad no guardamos los datos de tu tarjeta ni de tu cuenta.", fontSize = 13.sp, color = Ink500)
        }
        error?.let { CajaError(it) }
        BotonPrincipal(if (enviando) "Procesando…" else "Confirmar pago", habilitado = !enviando) {
            val problema = when (medio) {
                MedioPago.TARJETA -> MedioPago.validarTarjeta(titular, numero, vencimiento, cvv)
                MedioPago.TRANSFERENCIA -> MedioPago.validarTransferencia(banco, tipoCuenta, numeroCuenta, rutTitular)
                else -> null
            }
            if (problema != null) {
                error = problema
                return@BotonPrincipal
            }
            enviando = true
            error = null
            scope.launch {
                vm.pagar(c.id, MedioPago.nombreParaGuardar(medio, banco))
                    .onSuccess { pago ->
                        vm.cargarCompromisos()
                        nav.navigate("comprobante/${pago.id}") { popUpTo("compromisos") }
                    }
                    .onFailure { error = it.message }
                enviando = false
            }
        }
        OutlinedButton(onClick = { nav.popBackStack() }, modifier = Modifier.fillMaxWidth().height(52.dp), enabled = !enviando) {
            Text("Cancelar")
        }
    }
}

@Composable
fun ComprobanteScreen(vm: AppViewModel, id: Long) {
    var resultado by remember { mutableStateOf<Result<PagoDto>?>(null) }
    LaunchedEffect(id) { resultado = vm.pago(id) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val r = resultado
        if (r == null) {
            Cargando()
            return@Column
        }
        val p = r.getOrNull()
        if (p == null) {
            CajaError(r.exceptionOrNull()?.message ?: "No pudimos cargar el comprobante.")
            return@Column
        }
        ConfirmacionAnimada()
        Titulo("Comprobante ${p.comprobante}")
        Tarjeta {
            Fila("Fecha y hora", Formato.fechaHora(p.fechaHora))
            Fila("RUT", Session.rut?.let { RutValidator.formatMasked(it) } ?: "-")
            Fila("Empresa", p.empresaNombre ?: "-")
            Fila("Folio", p.folio ?: "-")
            Fila("Concepto", p.concepto ?: "-")
            Fila("Cuota", p.cuota ?: "-")
            Fila("Monto", Formato.clp(p.monto))
            Fila("Recargo", Formato.clp(p.recargo))
            Fila("Monto pagado", Formato.clp(p.montoPagado), destacado = true)
            Fila("Medio de pago", p.medioPago)
            Fila("Canal", p.canal)
            Fila("Estado", "Pagado" + if (p.aTiempo) " a tiempo" else "")
        }
    }
}

@Composable
private fun ConfirmacionAnimada() {
    val escala = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(Unit) {
        escala.animateTo(
            1f,
            androidx.compose.animation.core.spring(
                dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
                stiffness = androidx.compose.animation.core.Spring.StiffnessLow
            )
        )
    }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            Icons.Filled.CheckCircle,
            contentDescription = "Pago confirmado",
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(72.dp).graphicsLayer(scaleX = escala.value, scaleY = escala.value)
        )
        Text("Pago confirmado", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
    }
}

private val PERIODOS = listOf("TODO" to "Todo", "30" to "Últimos 30 días", "90" to "Últimos 90 días")

@Composable
fun HistorialScreen(vm: AppViewModel, nav: NavController) {
    val estado by vm.pagos.collectAsStateWithLifecycle()
    var periodo by remember { mutableStateOf("TODO") }
    var empresa by remember { mutableStateOf("TODAS") }
    var busqueda by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf(Busqueda.TAMANO_PAGINA) }
    LaunchedEffect(Unit) { vm.cargarPagos() }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Titulo("Historial de pagos")
        Buscador(busqueda, "Buscar por empresa, concepto o comprobante") { busqueda = it; cantidad = Busqueda.TAMANO_PAGINA }
        val lista = estado.datos
        if (lista != null) {
            val empresas = listOf("TODAS" to "Todas las empresas") + lista.mapNotNull { it.empresaNombre }.distinct().sorted().map { it to it }
            Filtros(empresas, empresa) { empresa = it; cantidad = Busqueda.TAMANO_PAGINA }
            Filtros(PERIODOS, periodo) { periodo = it; cantidad = Busqueda.TAMANO_PAGINA }
            val corte = if (periodo == "TODO") null else LocalDate.now().minusDays(periodo.toLong())
            val visibles = lista
                .filter { empresa == "TODAS" || it.empresaNombre == empresa }
                .filter { corte == null || !LocalDate.parse(it.fechaHora.take(10)).isBefore(corte) }
                .filter { Busqueda.coincide(listOf(it.empresaNombre, it.concepto, it.comprobante, it.folio), busqueda) }
            if (visibles.isEmpty()) Vacio("No hay pagos con estos filtros.")
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(visibles.take(cantidad), key = { it.id }) { p ->
                    Tarjeta(onClick = { nav.navigate("comprobante/${p.id}") }) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(p.empresaNombre ?: "-", fontWeight = FontWeight.Bold)
                            Text(Formato.clp(p.montoPagado), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Text(p.concepto ?: "-", color = Ink600, fontSize = 14.sp)
                        Text("${Formato.fechaHora(p.fechaHora)} · ${p.canal} · ${p.comprobante}", color = Ink500, fontSize = 12.sp)
                    }
                }
                if (visibles.size > cantidad) {
                    item { BotonVerMas(visibles.size - cantidad) { cantidad += Busqueda.TAMANO_PAGINA } }
                }
            }
        } else if (estado.cargando) {
            Cargando()
        } else if (estado.error != null) {
            CajaError(estado.error ?: "", { vm.cargarPagos() })
        }
    }
}

private val FILTROS_MIS_REPORTES = listOf(
    "TODOS" to "Todos", "ABIERTO" to "Abiertos", "EN_GESTION" to "En gestión", "RESUELTO" to "Resueltos"
)

@Composable
fun MisReportesScreen(vm: AppViewModel) {
    val estado by vm.reportes.collectAsStateWithLifecycle()
    var filtro by remember { mutableStateOf("TODOS") }
    var busqueda by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf(Busqueda.TAMANO_PAGINA) }
    LaunchedEffect(Unit) { vm.cargarReportes() }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Titulo("Mis reportes")
        Buscador(busqueda, "Buscar por número, motivo o folio") { busqueda = it; cantidad = Busqueda.TAMANO_PAGINA }
        Filtros(FILTROS_MIS_REPORTES, filtro) { filtro = it; cantidad = Busqueda.TAMANO_PAGINA }
        val lista = estado.datos
        when {
            lista != null -> {
                val filtrados = lista
                    .filter { filtro == "TODOS" || it.estado == filtro }
                    .filter { Busqueda.coincide(listOf(it.numero, it.motivo, it.folio, it.comentario), busqueda) }
                if (filtrados.isEmpty()) Vacio(if (lista.isEmpty()) "Aún no has reportado ningún problema." else "No hay reportes en esta vista.")
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filtrados.take(cantidad), key = { it.id }) { r ->
                        Tarjeta {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(r.numero, fontWeight = FontWeight.Bold)
                                EstadoChip(r.estado)
                            }
                            Text("Compromiso ${r.folio ?: ""} · ${Formato.fecha(r.fecha)}", color = Ink500, fontSize = 12.sp)
                            Text(r.motivo, fontSize = 14.sp)
                            r.respuesta?.let { Text("Respuesta: $it", fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary) }
                            if (r.tieneEvidencia == true) {
                                Spacer(Modifier.height(8.dp))
                                EvidenciaImagen(vm, r.id)
                            }
                        }
                    }
                    if (filtrados.size > cantidad) {
                        item { BotonVerMas(filtrados.size - cantidad) { cantidad += Busqueda.TAMANO_PAGINA } }
                    }
                }
            }
            estado.cargando -> Cargando()
            estado.error != null -> CajaError(estado.error ?: "", { vm.cargarReportes() })
        }
    }
}

private val MOTIVOS_REPORTE = listOf("Ya pagué por otro medio", "No reconozco este cobro", "El monto no corresponde", "Otro")

@Composable
fun ReportarScreen(vm: AppViewModel, nav: NavController, id: Long) {
    var motivo by remember { mutableStateOf(MOTIVOS_REPORTE.first()) }
    var comentario by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var enviado by remember { mutableStateOf<String?>(null) }
    var avisoFoto by remember { mutableStateOf<String?>(null) }
    var enviando by remember { mutableStateOf(false) }
    var foto by remember { mutableStateOf<ImageBitmap?>(null) }
    var fotoBase64 by remember { mutableStateOf<String?>(null) }
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()
    val tomarFoto = rememberLanzadorCamara { bmp ->
        foto = bmp.asImageBitmap()
        fotoBase64 = comprimirABase64(bmp)
    }
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val opciones = BitmapFactory.Options().apply { inSampleSize = 2 }
            contexto.contentResolver.openInputStream(uri)?.use { flujo ->
                BitmapFactory.decodeStream(flujo, null, opciones)?.let {
                    foto = it.asImageBitmap()
                    fotoBase64 = comprimirABase64(it)
                }
            }
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Titulo("Reportar un problema")
        if (enviado != null) {
            Tarjeta {
                Text("Recibimos tu reporte ${enviado}.", fontWeight = FontWeight.Bold)
                Text("Un agente lo revisará y verás la respuesta en Mis reportes.", fontSize = 14.sp)
                avisoFoto?.let { Text(it, fontSize = 13.sp, color = MaterialTheme.colorScheme.error) }
            }
            BotonPrincipal("Volver") { nav.popBackStack("compromisos", false) }
            return@Column
        }
        MOTIVOS_REPORTE.forEach { opcion ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = motivo == opcion, onClick = { motivo = opcion })
                Text(opcion)
            }
        }
        OutlinedTextField(
            value = comentario,
            onValueChange = { if (it.length <= 500) comentario = it },
            label = { Text(if (motivo == "Otro") "Cuéntanos qué ocurrió" else "Comentario (opcional)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )
        Text("Evidencia (opcional): foto del comprobante o del problema", fontSize = 14.sp, color = Ink600)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { tomarFoto() }) {
                Icon(Icons.Filled.CameraAlt, contentDescription = null)
                Text("  Cámara")
            }
            OutlinedButton(onClick = { galeria.launch("image/*") }) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                Text("  Galería")
            }
        }
        foto?.let { Image(bitmap = it, contentDescription = "Evidencia adjunta", modifier = Modifier.fillMaxWidth().height(180.dp)) }
        error?.let { CajaError(it) }
        BotonPrincipal(if (enviando) "Enviando…" else "Enviar reporte", habilitado = !enviando) {
            if (motivo == "Otro" && comentario.isBlank()) {
                error = "Cuéntanos qué ocurrió en el comentario."
                return@BotonPrincipal
            }
            enviando = true
            error = null
            scope.launch {
                vm.reportar(id, motivo, comentario.ifBlank { null })
                    .onSuccess { reporte ->
                        val subida = fotoBase64?.let { vm.subirEvidencia(reporte.id, it) }
                        avisoFoto = subida?.exceptionOrNull()?.let { "Tu reporte se envió, pero no pudimos subir la foto: ${it.message}" }
                        enviado = reporte.numero
                        vm.cargarCompromisos()
                    }
                    .onFailure { error = it.message }
                enviando = false
            }
        }
    }
}

@Composable
fun AvisosScreen(vm: AppViewModel) {
    val contexto = LocalContext.current
    var dias by remember { mutableStateOf(AvisosPrefs.dias(contexto)) }
    val estado by vm.compromisos.collectAsStateWithLifecycle()
    var permiso by remember { mutableStateOf(Notificador.tienePermiso(contexto)) }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { permiso = it }
    LaunchedEffect(Unit) { vm.cargarCompromisos() }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Titulo("Avisos de vencimiento")
        Text("Te avisamos con anticipación para que pagues tranquilo. No enviamos avisos entre las 22:00 y las 08:00.", color = Ink600, fontSize = 14.sp)
        listOf(1 to "1 día antes", 3 to "3 días antes", 5 to "5 días antes", 0 to "Desactivar avisos").forEach { (valor, texto) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = dias == valor, onClick = {
                    dias = valor
                    AvisosPrefs.guardarDias(contexto, valor)
                    if (valor == 0) AvisosWorker.cancelar(contexto) else AvisosWorker.programar(contexto)
                })
                Text(texto)
            }
        }
        if (!permiso) {
            OutlinedButton(onClick = { pedirPermiso.launch(android.Manifest.permission.POST_NOTIFICATIONS) }) {
                Text("Permitir notificaciones")
            }
        }
        val proximos = estado.datos.orEmpty()
            .filter { it.estado == "PENDIENTE" }
            .filter { java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(it.vencimiento)) in 0..dias.toLong() }
        Text("Próximos avisos", fontWeight = FontWeight.SemiBold)
        if (dias == 0) Vacio("Los avisos están desactivados.")
        else if (proximos.isEmpty()) Vacio("No tienes vencimientos dentro de $dias días. ¡Vas muy bien!")
        proximos.forEach { c ->
            Tarjeta {
                Text(c.empresaNombre, fontWeight = FontWeight.Bold)
                Text("${c.concepto} · vence ${Formato.fecha(c.vencimiento)}", fontSize = 14.sp, color = Ink600)
            }
        }
        OutlinedButton(onClick = {
            Notificador.mostrar(contexto, 9999, "Un recordatorio amable", "Así se verán tus avisos. Un pago a tiempo suma.")
        }) { Text("Probar un aviso ahora") }
    }
}
