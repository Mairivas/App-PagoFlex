package com.example.pagoflex.ui.perfil

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pagoflex.data.Session
import com.example.pagoflex.data.remote.dto.PerfilDto
import com.example.pagoflex.ui.main.AppViewModel
import com.example.pagoflex.ui.main.BotonPrincipal
import com.example.pagoflex.ui.main.CajaError
import com.example.pagoflex.ui.main.Cargando
import com.example.pagoflex.ui.main.Fila
import com.example.pagoflex.ui.main.Tarjeta
import com.example.pagoflex.ui.main.Titulo
import com.example.pagoflex.ui.main.rememberLanzadorCamara
import com.example.pagoflex.ui.main.CampoValidado
import com.example.pagoflex.ui.theme.Ink500
import com.example.pagoflex.ui.theme.Success
import com.example.pagoflex.util.RutValidator
import kotlinx.coroutines.launch
import java.io.File

data class ErroresClave(val actual: String?, val nueva: String?, val confirmacion: String?) {
    fun hayError() = actual != null || nueva != null || confirmacion != null
}

fun erroresClave(actual: String, nueva: String, confirmacion: String) = ErroresClave(
    actual = if (actual.isBlank()) "Escribe tu clave actual." else null,
    nueva = if (nueva.length < 8) "Usa al menos 8 caracteres." else null,
    confirmacion = if (nueva != confirmacion) "Las claves nuevas no coinciden." else null
)

fun validarClaveNueva(actual: String, nueva: String, confirmacion: String): String? {
    if (actual.isBlank()) return "Escribe tu clave actual."
    if (nueva.length < 8) return "La nueva clave debe tener al menos 8 caracteres."
    if (nueva != confirmacion) return "Las claves nuevas no coinciden."
    return null
}

@Composable
fun PerfilScreen(vm: AppViewModel) {
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()
    var perfil by remember { mutableStateOf<Result<PerfilDto>?>(null) }
    var nombres by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var errNombres by remember { mutableStateOf<String?>(null) }
    var errApellidos by remember { mutableStateOf<String?>(null) }
    var errClave by remember { mutableStateOf(ErroresClave(null, null, null)) }
    var actual by remember { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf("") }
    var mensajeClave by remember { mutableStateOf<String?>(null) }
    var errorClave by remember { mutableStateOf<String?>(null) }
    val archivoFoto = remember { File(contexto.filesDir, "perfil_${Session.id}.jpg") }
    var foto by remember { mutableStateOf<ImageBitmap?>(null) }

    fun guardarFoto(bmp: Bitmap) {
        archivoFoto.outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        foto = bmp.asImageBitmap()
    }

    val tomarFoto = rememberLanzadorCamara { bmp -> guardarFoto(bmp) }
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val opciones = BitmapFactory.Options().apply { inSampleSize = 4 }
            contexto.contentResolver.openInputStream(uri)?.use { flujo ->
                BitmapFactory.decodeStream(flujo, null, opciones)?.let { guardarFoto(it) }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (archivoFoto.exists()) foto = BitmapFactory.decodeFile(archivoFoto.absolutePath)?.asImageBitmap()
        perfil = vm.perfil()
        perfil?.getOrNull()?.let {
            nombres = it.nombres.orEmpty()
            apellidos = it.apellidos.orEmpty()
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Titulo("Mi perfil")
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            val imagen = foto
            if (imagen != null) {
                Image(bitmap = imagen, contentDescription = "Foto de perfil", contentScale = ContentScale.Crop, modifier = Modifier.size(110.dp).clip(CircleShape))
            } else {
                Box(Modifier.size(110.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Person, contentDescription = "Sin foto", modifier = Modifier.size(56.dp), tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
            OutlinedButton(onClick = { tomarFoto() }) {
                Icon(Icons.Filled.CameraAlt, contentDescription = null)
                Text("  Cámara")
            }
            OutlinedButton(onClick = { galeria.launch("image/*") }) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                Text("  Galería")
            }
        }
        val r = perfil
        if (r == null) {
            Cargando()
            return@Column
        }
        val p = r.getOrNull()
        if (p == null) {
            CajaError(r.exceptionOrNull()?.message ?: "No pudimos cargar tu perfil.")
            return@Column
        }
        Tarjeta {
            Fila("RUT", p.rut?.let { RutValidator.format(it) } ?: "-")
            Fila("Correo", p.correo ?: "-")
            Fila("Teléfono", p.telefono ?: "-")
        }
        Text("Datos personales", fontWeight = FontWeight.SemiBold)
        CampoValidado(nombres, { nombres = it; errNombres = null }, "Nombres", errNombres, Icons.Filled.Person)
        CampoValidado(apellidos, { apellidos = it; errApellidos = null }, "Apellidos", errApellidos, Icons.Filled.Person)
        error?.let { CajaError(it) }
        mensaje?.let { Text(it, color = Success, fontWeight = FontWeight.SemiBold) }
        BotonPrincipal("Guardar cambios") {
            mensaje = null
            error = null
            val comuna = p.comunaId
            errNombres = if (nombres.isBlank()) "Escribe tus nombres." else null
            errApellidos = if (apellidos.isBlank()) "Escribe tus apellidos." else null
            when {
                errNombres != null || errApellidos != null -> Unit
                comuna == null -> error = "Tu cuenta no tiene comuna registrada, no se puede editar desde la app."
                else -> scope.launch {
                    vm.actualizarPerfil(nombres.trim(), apellidos.trim(), p.telefono, comuna)
                        .onSuccess {
                            Session.actualizarNombre("${nombres.trim()} ${apellidos.trim()}")
                            mensaje = "Datos actualizados."
                        }
                        .onFailure { error = it.message }
                }
            }
        }
        Text("Cambiar clave", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        CampoValidado(actual, { actual = it; errClave = errClave.copy(actual = null) }, "Clave actual", errClave.actual, Icons.Filled.Lock, esClave = true)
        CampoValidado(nueva, { nueva = it; errClave = errClave.copy(nueva = null) }, "Clave nueva (mínimo 8 caracteres)", errClave.nueva, Icons.Filled.Lock, esClave = true)
        CampoValidado(confirmacion, { confirmacion = it; errClave = errClave.copy(confirmacion = null) }, "Repite la clave nueva", errClave.confirmacion, Icons.Filled.Lock, esClave = true)
        errorClave?.let { CajaError(it) }
        mensajeClave?.let { Text(it, color = Success, fontWeight = FontWeight.SemiBold) }
        BotonPrincipal("Cambiar clave") {
            mensajeClave = null
            errorClave = null
            errClave = erroresClave(actual, nueva, confirmacion)
            if (!errClave.hayError()) {
                scope.launch {
                    vm.cambiarClave(actual, nueva, confirmacion)
                        .onSuccess {
                            mensajeClave = "Clave actualizada."
                            actual = ""; nueva = ""; confirmacion = ""
                        }
                        .onFailure { errorClave = it.message }
                }
            }
        }
        Text("Tu foto se guarda solo en este teléfono.", color = Ink500, fontSize = 12.sp)
    }
}
