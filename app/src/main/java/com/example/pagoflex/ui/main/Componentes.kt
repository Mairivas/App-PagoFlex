package com.example.pagoflex.ui.main

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    Card(
        modifier = Modifier.fillMaxWidth(),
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
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun Filtros(opciones: List<Pair<String, String>>, seleccionado: String, onSeleccion: (String) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        opciones.forEach { (valor, etiqueta) ->
            FilterChip(selected = seleccionado == valor, onClick = { onSeleccion(valor) }, label = { Text(etiqueta) })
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
