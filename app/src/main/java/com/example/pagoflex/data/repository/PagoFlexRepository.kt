package com.example.pagoflex.data.repository

import com.example.pagoflex.PagoFlexApplication
import com.example.pagoflex.data.Session
import com.example.pagoflex.data.remote.ApiModule
import com.example.pagoflex.data.remote.MindicadorApi
import com.example.pagoflex.data.remote.PagoFlexApi
import com.example.pagoflex.data.remote.dto.ActualizarPerfilRequest
import com.example.pagoflex.data.remote.dto.AnularRequest
import com.example.pagoflex.data.remote.dto.CambiarClaveRequest
import com.example.pagoflex.data.remote.dto.ConfirmacionRecuperacionRequest
import com.example.pagoflex.data.remote.dto.SolicitudRecuperacionRequest
import com.example.pagoflex.data.remote.dto.MensajeDto
import com.example.pagoflex.data.remote.dto.CobranzaDto
import com.example.pagoflex.data.remote.dto.CompromisoDto
import com.example.pagoflex.data.remote.dto.CrearCompromisoRequest
import com.example.pagoflex.data.remote.dto.CumplimientoDto
import com.example.pagoflex.data.remote.dto.EvidenciaDto
import com.example.pagoflex.data.remote.dto.MindicadorDto
import com.example.pagoflex.data.remote.dto.PagoDto
import com.example.pagoflex.data.remote.dto.PagoRequest
import com.example.pagoflex.data.remote.dto.PerfilDto
import com.example.pagoflex.data.remote.dto.ReporteDto
import com.example.pagoflex.data.remote.dto.ReporteRequest
import com.example.pagoflex.data.remote.dto.ResolverRequest
import com.example.pagoflex.data.remote.dto.ResumenDto
import com.example.pagoflex.util.Errores
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import java.io.IOException

class PagoFlexRepository(
    private val api: PagoFlexApi = ApiModule.provideRetrofit(PagoFlexApplication.instance, { Session.token })
        .create(PagoFlexApi::class.java),
    private val mindicador: MindicadorApi = MindicadorApi.crear(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private suspend fun <T> llamar(bloque: suspend () -> Response<T>): Result<T> = withContext(dispatcher) {
        try {
            val respuesta = bloque()
            val cuerpo = respuesta.body()
            when {
                respuesta.isSuccessful && cuerpo != null -> Result.success(cuerpo)
                respuesta.isSuccessful -> Result.failure(Exception("Respuesta vacía"))
                else -> Result.failure(Exception(Errores.mensaje(respuesta.code(), respuesta.errorBody()?.string())))
            }
        } catch (e: IOException) {
            Result.failure(Exception(Errores.SIN_CONEXION))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Algo salió mal. Intenta de nuevo."))
        }
    }

    suspend fun solicitarRecuperacion(correo: String): Result<MensajeDto> =
        llamar { api.solicitarRecuperacion(SolicitudRecuperacionRequest(correo)) }

    suspend fun confirmarRecuperacion(correo: String, codigo: String, nueva: String, confirmacion: String): Result<MensajeDto> =
        llamar { api.confirmarRecuperacion(ConfirmacionRecuperacionRequest(correo, codigo, nueva, confirmacion)) }

    suspend fun perfil(): Result<PerfilDto> = llamar { api.perfil() }

    suspend fun actualizarPerfil(request: ActualizarPerfilRequest): Result<PerfilDto> =
        llamar { api.actualizarPerfil(request) }

    suspend fun cambiarClave(actual: String, nueva: String, confirmacion: String): Result<MensajeDto> =
        llamar { api.cambiarClave(CambiarClaveRequest(actual, nueva, confirmacion)) }

    suspend fun compromisos(estado: String? = null): Result<List<CompromisoDto>> = llamar { api.compromisos(estado) }

    suspend fun resumen(): Result<ResumenDto> = llamar { api.resumen() }

    suspend fun cobranza(mes: String? = null): Result<CobranzaDto> = llamar { api.cobranza(mes) }

    suspend fun compromiso(id: Long): Result<CompromisoDto> = llamar { api.compromiso(id) }

    suspend fun crearCompromiso(request: CrearCompromisoRequest): Result<CompromisoDto> =
        llamar { api.crearCompromiso(request) }

    suspend fun anular(id: Long, motivo: String, comentario: String?): Result<CompromisoDto> =
        llamar { api.anular(id, AnularRequest(motivo, comentario)) }

    suspend fun pagar(compromisoId: Long, medio: String?): Result<PagoDto> =
        llamar { api.pagar(PagoRequest(compromisoId, medio)) }

    suspend fun pagos(empresaId: Long? = null, desde: String? = null, hasta: String? = null): Result<List<PagoDto>> =
        llamar { api.pagos(empresaId, desde, hasta) }

    suspend fun cumplimiento(): Result<CumplimientoDto> = llamar { api.cumplimiento() }

    suspend fun pago(id: Long): Result<PagoDto> = llamar { api.pago(id) }

    suspend fun crearReporte(compromisoId: Long, motivo: String, comentario: String?): Result<ReporteDto> =
        llamar { api.crearReporte(ReporteRequest(compromisoId, motivo, comentario)) }

    suspend fun reportes(estado: String? = null): Result<List<ReporteDto>> = llamar { api.reportes(estado) }

    suspend fun reporteDeCompromiso(compromisoId: Long): Result<ReporteDto> =
        llamar { api.reporteDeCompromiso(compromisoId) }

    suspend fun tomar(id: Long): Result<ReporteDto> = llamar { api.tomar(id) }

    suspend fun resolver(id: Long, respuesta: String): Result<ReporteDto> =
        llamar { api.resolver(id, ResolverRequest(respuesta)) }

    suspend fun indicadores(): Result<MindicadorDto> = llamar { mindicador.indicadores() }

    suspend fun subirEvidencia(id: Long, imagenBase64: String): Result<ReporteDto> =
        llamar { api.subirEvidencia(id, EvidenciaDto(imagenBase64)) }

    suspend fun evidencia(id: Long): Result<EvidenciaDto> = llamar { api.evidencia(id) }
}
