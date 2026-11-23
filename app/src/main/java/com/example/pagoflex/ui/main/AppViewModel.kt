package com.example.pagoflex.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pagoflex.data.Session
import com.example.pagoflex.data.remote.dto.CobranzaDto
import com.example.pagoflex.data.remote.dto.CompromisoDto
import com.example.pagoflex.data.remote.dto.CumplimientoDto
import com.example.pagoflex.data.remote.dto.MindicadorDto
import com.example.pagoflex.data.remote.dto.PagoDto
import com.example.pagoflex.data.remote.dto.ReporteDto
import com.example.pagoflex.data.remote.dto.ResumenDto
import com.example.pagoflex.data.repository.PagoFlexRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class Carga<T>(val cargando: Boolean = false, val datos: T? = null, val error: String? = null)

class AppViewModel(val repo: PagoFlexRepository = PagoFlexRepository()) : ViewModel() {

    private val _compromisos = MutableStateFlow(Carga<List<CompromisoDto>>())
    val compromisos: StateFlow<Carga<List<CompromisoDto>>> = _compromisos.asStateFlow()

    private val _resumen = MutableStateFlow(Carga<ResumenDto>())
    val resumen: StateFlow<Carga<ResumenDto>> = _resumen.asStateFlow()

    private val _cumplimiento = MutableStateFlow(Carga<CumplimientoDto>())
    val cumplimiento: StateFlow<Carga<CumplimientoDto>> = _cumplimiento.asStateFlow()

    private val _pagos = MutableStateFlow(Carga<List<PagoDto>>())
    val pagos: StateFlow<Carga<List<PagoDto>>> = _pagos.asStateFlow()

    private val _reportes = MutableStateFlow(Carga<List<ReporteDto>>())
    val reportes: StateFlow<Carga<List<ReporteDto>>> = _reportes.asStateFlow()

    private val _cobranza = MutableStateFlow(Carga<CobranzaDto>())
    val cobranza: StateFlow<Carga<CobranzaDto>> = _cobranza.asStateFlow()

    private val _indicadores = MutableStateFlow(Carga<MindicadorDto>())
    val indicadores: StateFlow<Carga<MindicadorDto>> = _indicadores.asStateFlow()

    private fun <T> cargar(flujo: MutableStateFlow<Carga<T>>, llamada: suspend () -> Result<T>) {
        viewModelScope.launch {
            flujo.value = Carga(cargando = true, datos = flujo.value.datos)
            llamada()
                .onSuccess { flujo.value = Carga(datos = it) }
                .onFailure { flujo.value = Carga(datos = flujo.value.datos, error = it.message) }
        }
    }

    fun cargarCompromisos() = cargar(_compromisos) { repo.compromisos() }

    fun cargarResumen() = cargar(_resumen) { repo.resumen() }

    fun cargarCumplimiento() = cargar(_cumplimiento) { repo.cumplimiento() }

    fun cargarPagos() = cargar(_pagos) { repo.pagos() }

    fun cargarReportes() = cargar(_reportes) { repo.reportes() }

    fun cargarCobranza() = cargar(_cobranza) { repo.cobranza() }

    fun cargarIndicadores() = cargar(_indicadores) { repo.indicadores() }

    fun cargarPerfil() {
        viewModelScope.launch {
            repo.perfil().onSuccess { Session.rut = it.rut }
        }
    }

    suspend fun solicitarRecuperacion(correo: String) = repo.solicitarRecuperacion(correo)

    suspend fun confirmarRecuperacion(correo: String, codigo: String, nueva: String, confirmacion: String) =
        repo.confirmarRecuperacion(correo, codigo, nueva, confirmacion)

    suspend fun perfil() = repo.perfil()

    suspend fun actualizarPerfil(nombres: String, apellidos: String, telefono: String?, comunaId: Long) =
        repo.actualizarPerfil(com.example.pagoflex.data.remote.dto.ActualizarPerfilRequest(nombres, apellidos, telefono, comunaId))

    suspend fun cambiarClave(actual: String, nueva: String, confirmacion: String) =
        repo.cambiarClave(actual, nueva, confirmacion)

    suspend fun compromiso(id: Long) = repo.compromiso(id)

    suspend fun pago(id: Long) = repo.pago(id)

    suspend fun reporteDeCompromiso(compromisoId: Long) = repo.reporteDeCompromiso(compromisoId)

    suspend fun pagar(id: Long, medio: String?) = repo.pagar(id, medio)

    suspend fun reportar(id: Long, motivo: String, comentario: String?) = repo.crearReporte(id, motivo, comentario)

    suspend fun subirEvidencia(id: Long, imagenBase64: String) = repo.subirEvidencia(id, imagenBase64)

    suspend fun evidencia(id: Long) = repo.evidencia(id)

    suspend fun tomar(id: Long) = repo.tomar(id)

    suspend fun resolver(id: Long, respuesta: String) = repo.resolver(id, respuesta)

    suspend fun anular(id: Long, motivo: String, comentario: String?) = repo.anular(id, motivo, comentario)

    suspend fun registrar(request: com.example.pagoflex.data.remote.dto.CrearCompromisoRequest) =
        repo.crearCompromiso(request)
}
