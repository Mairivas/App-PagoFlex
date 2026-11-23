package com.example.pagoflex.data.remote.dto

data class CompromisoDto(
    val id: Long,
    val folio: String,
    val usuarioId: Long,
    val empresaId: Long,
    val empresaNombre: String,
    val concepto: String,
    val cuotaNumero: Int?,
    val cuotaTotal: Int?,
    val monto: Int,
    val recargo: Int,
    val total: Int,
    val vencimiento: String,
    val estado: String,
    val diasAtraso: Int?,
    val fechaPago: String?,
    val motivoAnulacion: String?
)

data class ResumenDto(
    val totalPorPagarMes: Int,
    val proximoVencimiento: String?,
    val vencidos: Long,
    val actualizadoEn: String
)

data class CobranzaDto(
    val mes: String,
    val compromisos: Long,
    val anulados: Long,
    val pagados: Long,
    val vencidos: Long,
    val pendientes: Long,
    val montoRecaudado: Int,
    val tasa: Double?
)

data class CrearCompromisoRequest(
    val rutUsuario: String,
    val concepto: String,
    val monto: Int,
    val vencimiento: String,
    val cuotaNumero: Int?,
    val cuotaTotal: Int?
)

data class AnularRequest(val motivo: String, val comentario: String?)

data class PagoRequest(val compromisoId: Long, val medioPago: String?)

data class PagoDto(
    val id: Long,
    val comprobante: String,
    val compromisoId: Long,
    val folio: String?,
    val empresaId: Long?,
    val empresaNombre: String?,
    val concepto: String?,
    val cuota: String?,
    val monto: Int,
    val recargo: Int,
    val montoPagado: Int,
    val medioPago: String,
    val canal: String,
    val fechaHora: String,
    val aTiempo: Boolean
)

data class CumplimientoDto(
    val considerados: Int,
    val aTiempo: Int,
    val porcentaje: Double?,
    val categoria: String,
    val historialSuficiente: Boolean,
    val mensaje: String
)

data class ReporteRequest(val compromisoId: Long, val motivo: String, val comentario: String?)

data class ResolverRequest(val respuesta: String)

data class ReporteDto(
    val id: Long,
    val numero: String,
    val compromisoId: Long,
    val folio: String?,
    val usuarioId: Long,
    val motivo: String,
    val comentario: String?,
    val fecha: String,
    val estado: String,
    val agenteId: Long?,
    val respuesta: String?,
    val atrasado: Boolean?,
    val fechaResolucion: String?,
    val tieneEvidencia: Boolean? = null
)

data class PerfilDto(
    val id: Long?,
    val rut: String?,
    val nombres: String?,
    val apellidos: String?,
    val correo: String? = null,
    val telefono: String? = null,
    val comunaId: Long? = null
)

data class ActualizarPerfilRequest(val nombres: String, val apellidos: String, val telefono: String?, val comunaId: Long)

data class CambiarClaveRequest(val claveActual: String, val nuevaClave: String, val confirmacionClave: String)

data class MensajeDto(val mensaje: String?)

data class MindicadorDto(val uf: ValorDto?, val dolar: ValorDto?)

data class ValorDto(val valor: Double?, val fecha: String?)

data class SolicitudRecuperacionRequest(val correo: String)

data class ConfirmacionRecuperacionRequest(val correo: String, val codigo: String, val nuevaClave: String, val confirmacionClave: String)

data class EvidenciaDto(val imagenBase64: String)
