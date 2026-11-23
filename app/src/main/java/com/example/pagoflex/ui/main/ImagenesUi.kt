package com.example.pagoflex.ui.main

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.pagoflex.util.Imagen
import java.io.ByteArrayOutputStream

fun comprimirABase64(bmp: Bitmap): String {
    val (ancho, alto) = Imagen.escala(bmp.width, bmp.height)
    val reducida = if (ancho == bmp.width) bmp else Bitmap.createScaledBitmap(bmp, ancho, alto, true)
    val salida = ByteArrayOutputStream()
    reducida.compress(Bitmap.CompressFormat.JPEG, 75, salida)
    return Base64.encodeToString(salida.toByteArray(), Base64.NO_WRAP)
}

@Composable
fun EvidenciaImagen(vm: AppViewModel, reporteId: Long) {
    var imagen by remember(reporteId) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(reporteId) {
        vm.evidencia(reporteId).onSuccess {
            val bytes = Base64.decode(it.imagenBase64, Base64.DEFAULT)
            imagen = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }
    }
    imagen?.let {
        Image(
            bitmap = it,
            contentDescription = "Imagen adjunta al reporte",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp))
        )
    }
}

@Composable
fun rememberLanzadorCamara(onFoto: (Bitmap) -> Unit): () -> Unit {
    val contexto = LocalContext.current
    val alTomarFoto = rememberUpdatedState(onFoto)
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp: Bitmap? ->
        if (bmp != null) alTomarFoto.value(bmp)
    }
    val permiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) {
            camara.launch(null)
        } else {
            Toast.makeText(contexto, "Necesitamos el permiso de cámara para tomar la foto. Puedes elegir una desde la galería.", Toast.LENGTH_LONG).show()
        }
    }
    return {
        if (ContextCompat.checkSelfPermission(contexto, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            camara.launch(null)
        } else {
            permiso.launch(Manifest.permission.CAMERA)
        }
    }
}
