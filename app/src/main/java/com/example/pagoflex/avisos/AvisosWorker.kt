package com.example.pagoflex.avisos

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.pagoflex.data.remote.ApiModule
import com.example.pagoflex.data.remote.PagoFlexApi
import com.example.pagoflex.data.repository.TokenDataStore
import com.example.pagoflex.util.Formato
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit

class AvisosWorker(contexto: Context, parametros: WorkerParameters) : CoroutineWorker(contexto, parametros) {

    override suspend fun doWork(): Result {
        val dias = AvisosPrefs.dias(applicationContext)
        val hora = LocalTime.now().hour
        if (dias == 0 || hora >= 22 || hora < 8) return Result.success()
        val token = TokenDataStore(applicationContext).getToken() ?: return Result.success()
        val api = ApiModule.provideRetrofit(applicationContext, { token }).create(PagoFlexApi::class.java)
        val compromisos = try {
            api.compromisos(null).body().orEmpty()
        } catch (e: Exception) {
            return Result.retry()
        }
        val hoy = LocalDate.now()
        compromisos.filter { it.estado == "PENDIENTE" }.forEach { c ->
            val faltan = ChronoUnit.DAYS.between(hoy, LocalDate.parse(c.vencimiento))
            if (faltan in 0..dias.toLong() && AvisosPrefs.marcarAvisado(applicationContext, c.id, hoy)) {
                Notificador.mostrar(applicationContext, c.id.toInt(), "Un recordatorio amable", textoAviso(c.empresaNombre, c.concepto, c.total, faltan))
            }
        }
        return Result.success()
    }

    companion object {
        private const val NOMBRE = "avisos_vencimiento"

        fun textoAviso(empresa: String, concepto: String, total: Int, faltan: Long): String {
            val cuando = when (faltan) {
                0L -> "vence hoy"
                1L -> "vence mañana"
                else -> "vence en $faltan días"
            }
            return "$concepto en $empresa (${Formato.clp(total)}) $cuando. Un pago a tiempo suma."
        }

        fun programar(contexto: Context) {
            val pedido = PeriodicWorkRequestBuilder<AvisosWorker>(1, TimeUnit.HOURS).build()
            WorkManager.getInstance(contexto).enqueueUniquePeriodicWork(NOMBRE, ExistingPeriodicWorkPolicy.UPDATE, pedido)
        }

        fun cancelar(contexto: Context) {
            WorkManager.getInstance(contexto).cancelUniqueWork(NOMBRE)
        }
    }
}
