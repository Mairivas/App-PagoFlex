package com.example.pagoflex.ui.recuperar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.pagoflex.ui.main.AppViewModel
import com.example.pagoflex.ui.main.BotonPrincipal
import com.example.pagoflex.ui.main.CajaError
import com.example.pagoflex.ui.main.CampoValidado
import com.example.pagoflex.ui.main.Titulo
import com.example.pagoflex.ui.theme.Ink600
import com.example.pagoflex.ui.theme.Success
import kotlinx.coroutines.launch

private val CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

fun validarCorreoRecuperacion(correo: String): String? =
    if (!CORREO.matches(correo.trim())) "Escribe un correo válido." else null

fun validarConfirmacionRecuperacion(codigo: String, nueva: String, confirmacion: String): String? {
    if (codigo.length != 6 || !codigo.all { it.isDigit() }) return "El código tiene 6 dígitos."
    if (nueva.length < 8) return "La nueva clave debe tener al menos 8 caracteres."
    if (nueva != confirmacion) return "Las claves no coinciden."
    return null
}

data class ErroresRecuperacion(val codigo: String?, val nueva: String?, val confirmacion: String?) {
    fun hayError() = codigo != null || nueva != null || confirmacion != null
}

fun erroresRecuperacion(codigo: String, nueva: String, confirmacion: String) = ErroresRecuperacion(
    codigo = if (codigo.length != 6 || !codigo.all { it.isDigit() }) "El código tiene 6 dígitos." else null,
    nueva = if (nueva.length < 8) "Usa al menos 8 caracteres." else null,
    confirmacion = if (nueva != confirmacion) "Las claves no coinciden." else null
)

@Composable
fun RecuperarScreen(navController: NavController, vm: AppViewModel = viewModel()) {
    var correo by remember { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf("") }
    var codigoEnviado by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var errCorreo by remember { mutableStateOf<String?>(null) }
    var errCampos by remember { mutableStateOf(ErroresRecuperacion(null, null, null)) }
    var info by remember { mutableStateOf<String?>(null) }
    var ocupado by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Titulo("Recuperar clave")
        Text(
            if (codigoEnviado) "Te enviamos un código de 6 dígitos a tu correo. Ingrésalo y elige tu nueva clave."
            else "Escribe el correo con el que te registraste y te enviaremos un código.",
            color = Ink600,
            fontSize = 14.sp
        )
        CampoValidado(
            correo, { correo = it; errCorreo = null }, "Correo electrónico", errCorreo, Icons.Filled.Email,
            habilitado = !codigoEnviado, teclado = KeyboardType.Email
        )
        if (codigoEnviado) {
            CampoValidado(
                codigo, { codigo = it.filter(Char::isDigit).take(6); errCampos = errCampos.copy(codigo = null) },
                "Código de 6 dígitos", errCampos.codigo, Icons.Filled.Lock, teclado = KeyboardType.Number
            )
            CampoValidado(
                nueva, { nueva = it; errCampos = errCampos.copy(nueva = null) },
                "Clave nueva (mínimo 8 caracteres)", errCampos.nueva, Icons.Filled.Lock, esClave = true
            )
            CampoValidado(
                confirmacion, { confirmacion = it; errCampos = errCampos.copy(confirmacion = null) },
                "Repite la clave nueva", errCampos.confirmacion, Icons.Filled.Lock, esClave = true
            )
        }
        error?.let { CajaError(it) }
        info?.let { Text(it, color = Success, fontWeight = FontWeight.SemiBold) }
        BotonPrincipal(
            texto = if (ocupado) "Procesando…" else if (codigoEnviado) "Cambiar clave" else "Enviar código",
            habilitado = !ocupado
        ) {
            error = null
            info = null
            if (!codigoEnviado) {
                errCorreo = validarCorreoRecuperacion(correo)
                if (errCorreo == null) {
                    ocupado = true
                    scope.launch {
                        vm.solicitarRecuperacion(correo.trim())
                            .onSuccess { codigoEnviado = true }
                            .onFailure { error = it.message }
                        ocupado = false
                    }
                }
            } else {
                errCampos = erroresRecuperacion(codigo, nueva, confirmacion)
                if (!errCampos.hayError()) {
                    ocupado = true
                    scope.launch {
                        vm.confirmarRecuperacion(correo.trim(), codigo, nueva, confirmacion)
                            .onSuccess {
                                info = "Clave actualizada. Ya puedes iniciar sesión."
                                navController.navigate("login") { popUpTo("login") { inclusive = true } }
                            }
                            .onFailure { error = it.message }
                        ocupado = false
                    }
                }
            }
        }
        OutlinedButton(onClick = { navController.popBackStack() }, modifier = Modifier.fillMaxWidth()) {
            Text("Volver")
        }
    }
}
