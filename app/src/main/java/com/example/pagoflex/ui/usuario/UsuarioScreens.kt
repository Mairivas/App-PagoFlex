package com.example.pagoflex.ui.usuario

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
            r != null -> Tarjeta {
                Text("Total por pagar este mes", color = Ink600, fontSize = 14.sp)
                Text(Formato.clp(r.totalPorPagarMes), fontSize = 30.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                Fila("Próximo vencimiento", r.proximoVencimiento?.let { Formato.fecha(it) } ?: "Sin vencimientos")
                Fila("Compromisos vencidos", r.vencidos.toString())
                if (r.vencidos > 0) {
                    Text("Cuando puedas, ponte al día. Cada pago suma.", color = Ink600, fontSize = 13.sp)
                }
                Text("Información actualizada: ${Formato.fechaHora(r.actualizadoEn)}", color = Ink500, fontSize = 12.sp)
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
    LaunchedEffect(Unit) { vm.cargarCompromisos() }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Titulo("Mis compromisos")
        Filtros(FILTROS_COMPROMISO, filtro) { filtro = it }
        val lista = estado.datos
        when {
            lista != null -> {
                val visibles = filtrarCompromisos(lista, filtro)
                if (visibles.isEmpty()) Vacio("No hay compromisos en esta vista.")
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(visibles, key = { it.id }) { c -> TarjetaCompromiso(c) { nav.navigate("compromiso/${c.id}") } }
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
    LaunchedEffect(id) {
        resultado = vm.compromiso(id)
        vm.cargarReportes()
        vm.cargarPagos()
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
            if (c.estado == "ANULADO" && c.motivoAnulacion != null) Fila("Motivo de anulación", c.motivoAnulacion)
        }
        val reporte = reportes.datos?.filter { it.compromisoId == c.id }?.maxByOrNull { it.fecha }
        if (reporte != null) {
            Tarjeta {
                Text("Reporte ${reporte.numero}", fontWeight = FontWeight.Bold)
                EstadoChip(reporte.estado)
                Text("Motivo: ${reporte.motivo}", fontSize = 14.sp)
                reporte.respuesta?.let { Text("Respuesta: $it", fontSize = 14.sp) }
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
    var medio by remember { mutableStateOf(MEDIOS.first()) }
    var error by remember { mutableStateOf<String?>(null) }
    var enviando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(id) { resultado = vm.compromiso(id) }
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
        }
        Text("Medio de pago (simulado, opcional)", fontWeight = FontWeight.SemiBold)
        MEDIOS.forEach { opcion ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = medio == opcion, onClick = { medio = opcion })
                Text(opcion)
            }
        }
        error?.let { CajaError(it) }
        BotonPrincipal(if (enviando) "Procesando…" else "Confirmar pago", habilitado = !enviando) {
            enviando = true
            error = null
            scope.launch {
                vm.pagar(c.id, if (medio == MEDIOS.first()) null else medio)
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

private val MEDIOS = listOf("Pago simulado", "Tarjeta de débito (simulada)", "Transferencia (simulada)")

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

private val PERIODOS = listOf("TODO" to "Todo", "30" to "Últimos 30 días", "90" to "Últimos 90 días")

@Composable
fun HistorialScreen(vm: AppViewModel, nav: NavController) {
    val estado by vm.pagos.collectAsStateWithLifecycle()
    var periodo by remember { mutableStateOf("TODO") }
    var empresa by remember { mutableStateOf("TODAS") }
    LaunchedEffect(Unit) { vm.cargarPagos() }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Titulo("Historial de pagos")
        val lista = estado.datos
        if (lista != null) {
            val empresas = listOf("TODAS" to "Todas las empresas") + lista.mapNotNull { it.empresaNombre }.distinct().sorted().map { it to it }
            Filtros(empresas, empresa) { empresa = it }
            Filtros(PERIODOS, periodo) { periodo = it }
            val corte = if (periodo == "TODO") null else LocalDate.now().minusDays(periodo.toLong())
            val visibles = lista
                .filter { empresa == "TODAS" || it.empresaNombre == empresa }
                .filter { corte == null || !LocalDate.parse(it.fechaHora.take(10)).isBefore(corte) }
            if (visibles.isEmpty()) Vacio("No hay pagos con estos filtros.")
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(visibles, key = { it.id }) { p ->
                    Tarjeta(onClick = { nav.navigate("comprobante/${p.id}") }) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(p.empresaNombre ?: "-", fontWeight = FontWeight.Bold)
                            Text(Formato.clp(p.montoPagado), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Text(p.concepto ?: "-", color = Ink600, fontSize = 14.sp)
                        Text("${Formato.fechaHora(p.fechaHora)} · ${p.canal} · ${p.comprobante}", color = Ink500, fontSize = 12.sp)
                    }
                }
            }
        } else if (estado.cargando) {
            Cargando()
        } else if (estado.error != null) {
            CajaError(estado.error ?: "", { vm.cargarPagos() })
        }
    }
}

@Composable
fun MisReportesScreen(vm: AppViewModel) {
    val estado by vm.reportes.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.cargarReportes() }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Titulo("Mis reportes")
        val lista = estado.datos
        when {
            lista != null -> {
                if (lista.isEmpty()) Vacio("Aún no has reportado ningún problema.")
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(lista, key = { it.id }) { r ->
                        Tarjeta {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(r.numero, fontWeight = FontWeight.Bold)
                                EstadoChip(r.estado)
                            }
                            Text("Compromiso ${r.folio ?: ""} · ${Formato.fecha(r.fecha)}", color = Ink500, fontSize = 12.sp)
                            Text(r.motivo, fontSize = 14.sp)
                            r.respuesta?.let { Text("Respuesta: $it", fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary) }
                        }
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
    var enviando by remember { mutableStateOf(false) }
    var foto by remember { mutableStateOf<ImageBitmap?>(null) }
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp: Bitmap? ->
        if (bmp != null) foto = bmp.asImageBitmap()
    }
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val opciones = BitmapFactory.Options().apply { inSampleSize = 4 }
            contexto.contentResolver.openInputStream(uri)?.use { flujo ->
                BitmapFactory.decodeStream(flujo, null, opciones)?.let { foto = it.asImageBitmap() }
            }
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Titulo("Reportar un problema")
        if (enviado != null) {
            Tarjeta {
                Text("Recibimos tu reporte ${enviado}.", fontWeight = FontWeight.Bold)
                Text("Un agente lo revisará y verás la respuesta en Mis reportes.", fontSize = 14.sp)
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
        Text("Evidencia (opcional, solo para tu referencia)", fontSize = 14.sp, color = Ink600)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { camara.launch(null) }) {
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
                    .onSuccess { enviado = it.numero; vm.cargarCompromisos() }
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
