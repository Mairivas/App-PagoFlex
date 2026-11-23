package com.example.pagoflex.data.remote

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
import com.example.pagoflex.data.remote.dto.PagoDto
import com.example.pagoflex.data.remote.dto.PagoRequest
import com.example.pagoflex.data.remote.dto.PerfilDto
import com.example.pagoflex.data.remote.dto.ReporteDto
import com.example.pagoflex.data.remote.dto.ReporteRequest
import com.example.pagoflex.data.remote.dto.ResolverRequest
import com.example.pagoflex.data.remote.dto.ResumenDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface PagoFlexApi {
    @POST("api/auth/recuperar-clave/solicitud")
    suspend fun solicitarRecuperacion(@Body request: SolicitudRecuperacionRequest): Response<MensajeDto>

    @POST("api/auth/recuperar-clave/confirmacion")
    suspend fun confirmarRecuperacion(@Body request: ConfirmacionRecuperacionRequest): Response<MensajeDto>

    @GET("api/usuarios/perfil")
    suspend fun perfil(): Response<PerfilDto>

    @PUT("api/usuarios/perfil")
    suspend fun actualizarPerfil(@Body request: ActualizarPerfilRequest): Response<PerfilDto>

    @POST("api/usuarios/cambiar-clave")
    suspend fun cambiarClave(@Body request: CambiarClaveRequest): Response<MensajeDto>

    @GET("api/compromisos")
    suspend fun compromisos(@Query("estado") estado: String?): Response<List<CompromisoDto>>

    @GET("api/compromisos/resumen")
    suspend fun resumen(): Response<ResumenDto>

    @GET("api/compromisos/cobranza")
    suspend fun cobranza(@Query("mes") mes: String?): Response<CobranzaDto>

    @GET("api/compromisos/{id}")
    suspend fun compromiso(@Path("id") id: Long): Response<CompromisoDto>

    @POST("api/compromisos")
    suspend fun crearCompromiso(@Body request: CrearCompromisoRequest): Response<CompromisoDto>

    @POST("api/compromisos/{id}/anular")
    suspend fun anular(@Path("id") id: Long, @Body request: AnularRequest): Response<CompromisoDto>

    @POST("api/pagos")
    suspend fun pagar(@Body request: PagoRequest): Response<PagoDto>

    @GET("api/pagos")
    suspend fun pagos(
        @Query("empresaId") empresaId: Long?,
        @Query("desde") desde: String?,
        @Query("hasta") hasta: String?
    ): Response<List<PagoDto>>

    @GET("api/pagos/cumplimiento")
    suspend fun cumplimiento(): Response<CumplimientoDto>

    @GET("api/pagos/{id}")
    suspend fun pago(@Path("id") id: Long): Response<PagoDto>

    @POST("api/reportes")
    suspend fun crearReporte(@Body request: ReporteRequest): Response<ReporteDto>

    @GET("api/reportes")
    suspend fun reportes(@Query("estado") estado: String?): Response<List<ReporteDto>>

    @GET("api/reportes/compromiso/{compromisoId}")
    suspend fun reporteDeCompromiso(@Path("compromisoId") compromisoId: Long): Response<ReporteDto>

    @PUT("api/reportes/{id}/tomar")
    suspend fun tomar(@Path("id") id: Long): Response<ReporteDto>

    @PUT("api/reportes/{id}/resolver")
    suspend fun resolver(@Path("id") id: Long, @Body request: ResolverRequest): Response<ReporteDto>

    @PUT("api/reportes/{id}/evidencia")
    suspend fun subirEvidencia(@Path("id") id: Long, @Body request: EvidenciaDto): Response<ReporteDto>

    @GET("api/reportes/{id}/evidencia")
    suspend fun evidencia(@Path("id") id: Long): Response<EvidenciaDto>
}
