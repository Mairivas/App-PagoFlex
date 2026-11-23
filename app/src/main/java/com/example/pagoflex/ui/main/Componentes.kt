package com.example.pagoflex.ui.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Error as IconoError
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pagoflex.data.remote.dto.CompromisoDto
import com.example.pagoflex.ui.theme.Error
import com.example.pagoflex.ui.theme.ErrorBg
import com.example.pagoflex.ui.theme.Ink500
import com.example.pagoflex.ui.theme.Ink600
import com.example.pagoflex.ui.theme.Success
import com.example.pagoflex.ui.theme.SuccessBg
import com.example.pagoflex.ui.theme.Warning
import com.example.pagoflex.ui.theme.WarningBg
import com.example.pagoflex.util.Formato

@Composable
fun Titulo(texto: String, modifier: Modifier = Modifier) {
    Text(texto, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = modifier)
}

@Composable
fun Cargando() {
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun CajaError(mensaje: String, onReintentar: (() -> Unit)? = null) {
    val temblor = remember { androidx.compose.animation.core.Animatable(0f) }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(mensaje) {
        visible = true
        repeat(3) {
            temblor.animateTo(8f, androidx.compose.animation.core.tween(40))
            temblor.animateTo(-8f, androidx.compose.animation.core.tween(40))
        }
        temblor.animateTo(0f, androidx.compose.animation.core.tween(40))
    }
    androidx.compose.animation.AnimatedVisibility(
        visible = visible,
        enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.expandVertically()
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().offset(x = temblor.value.dp),
            colors = CardDefaults.cardColors(containerColor = ErrorBg),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(mensaje, color = Error, fontSize = 15.sp)
                if (onReintentar != null) {
                    OutlinedButton(onClick = onReintentar) { Text("Reintentar") }
                }
            }
        }
    }
}

@Composable
fun Vacio(texto: String) {
    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(texto, color = Ink500, fontSize = 15.sp)
    }
}

@Composable
fun Fila(etiqueta: String, valor: String, destacado: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(etiqueta, color = Ink600, fontSize = 15.sp)
        Text(
            valor,
            fontSize = if (destacado) 18.sp else 15.sp,
            fontWeight = if (destacado) FontWeight.Bold else FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun Tarjeta(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, contenido: @Composable () -> Unit) {
    val base = Modifier.fillMaxWidth()
    Card(
        modifier = if (onClick != null) base.clickable { onClick() }.then(modifier) else base.then(modifier),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp)) { contenido() }
    }
}

@Composable
fun EstadoChip(estado: String) {
    val (fondo, texto) = when (estado) {
        "PAGADO", "RESUELTO" -> SuccessBg to Success
        "VENCIDO", "ANULADO" -> ErrorBg to Error
        "EN_REVISION", "EN_GESTION", "ABIERTO" -> WarningBg to Warning
        else -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary
    }
    Box(
        Modifier
            .padding(vertical = 2.dp)
            .background(fondo, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(Formato.estado(estado), color = texto, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun TarjetaCompromiso(c: CompromisoDto, onClick: () -> Unit) {
    Tarjeta(onClick = onClick) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(c.empresaNombre, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(c.concepto, color = Ink600, fontSize = 14.sp)
            }
            EstadoChip(c.estado)
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(Formato.cuota(c.cuotaNumero, c.cuotaTotal), color = Ink500, fontSize = 13.sp)
            Text("Vence ${Formato.fecha(c.vencimiento)}", color = Ink500, fontSize = 13.sp)
        }
        Text(Formato.clp(c.total), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
        if (c.estado == "PAGADO" && c.fechaPago != null) {
            Text("Pagado el ${Formato.fechaHora(c.fechaPago)}", color = Success, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun Filtros(opciones: List<Pair<String, String>>, seleccionado: String, onSeleccion: (String) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        opciones.forEach { (valor, etiqueta) ->
            val activo = seleccionado == valor
            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (activo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                    .clickable { onSeleccion(valor) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    etiqueta,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (activo) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun BotonPrincipal(texto: String, habilitado: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = habilitado,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(12.dp)
    ) { Text(texto, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
fun Buscador(valor: String, etiqueta: String, onCambio: (String) -> Unit) {
    androidx.compose.material3.OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        singleLine = true,
        leadingIcon = { androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (valor.isNotEmpty()) {
                androidx.compose.material3.IconButton(onClick = { onCambio("") }) {
                    androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Filled.Clear, contentDescription = "Borrar búsqueda")
                }
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun BotonVerMas(restantes: Int, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text("Ver más ($restantes restantes)")
    }
}

@Composable
fun CampoValidado(
    valor: String,
    alCambiar: (String) -> Unit,
    etiqueta: String,
    error: String?,
    icono: ImageVector,
    modifier: Modifier = Modifier,
    esClave: Boolean = false,
    habilitado: Boolean = true,
    teclado: KeyboardType = KeyboardType.Text
) {
    val temblor = remember { Animatable(0f) }
    LaunchedEffect(error) {
        if (error != null) {
            repeat(3) {
                temblor.animateTo(8f, tween(40))
                temblor.animateTo(-8f, tween(40))
            }
            temblor.animateTo(0f, tween(40))
        }
    }
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        leadingIcon = { Icon(icono, contentDescription = null) },
        trailingIcon = { if (error != null) Icon(Icons.Filled.IconoError, contentDescription = "Error", tint = Error) },
        supportingText = { if (error != null) Text(error, color = Error) },
        isError = error != null,
        enabled = habilitado,
        singleLine = true,
        visualTransformation = if (esClave) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (esClave) KeyboardType.Password else teclado),
        modifier = modifier.fillMaxWidth().offset(x = temblor.value.dp)
    )
}
