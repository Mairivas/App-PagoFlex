package com.example.pagoflex.ui.inicio

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.ContentScale
import androidx.navigation.NavController
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.example.pagoflex.R
import com.example.pagoflex.data.repository.TokenDataStore
import com.example.pagoflex.ui.theme.Ink600
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineScope

@Composable
fun InicioUsuarioFinalScreen(navController: NavController) {
    var nombre by remember { mutableStateOf("Usuario Final") }
    val context = LocalContext.current
    val tokenDataStore = remember { TokenDataStore(context) }
    val token by tokenDataStore.tokenFlow.collectAsStateWithLifecycle(initialValue = null)

    LaunchedEffect(token) {
        val currentToken = token
        if (currentToken != null) {
            try {
                val parts = currentToken.split(".")
                if (parts.size == 3) {
                    val payload = parts[1]
                    val decoded = android.util.Base64.decode(payload, android.util.Base64.URL_SAFE)
                    val json = String(decoded)
                    val idx = json.indexOf("\"nombres\":\"")
                    if (idx != -1) {
                        val start = idx + 11
                        val end = json.indexOf('"', start)
                        if (end != -1) {
                            val nombres = json.substring(start, end)
                            val idxApe = json.indexOf("\"apellidos\":\"")
                            if (idxApe != -1) {
                                val startApe = idxApe + 13
                                val endApe = json.indexOf('"', startApe)
                                if (endApe != -1) {
                                    val apellidos = json.substring(startApe, endApe)
                                    nombre = "$nombres $apellidos"
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .widthIn(max = 400.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                androidx.compose.ui.res.painterResource(id = R.drawable.ic_launcher_foreground)
                    .let { painter ->
                        androidx.compose.foundation.Image(
                            painter = painter,
                            contentDescription = "Logo PagoFlex",
                            modifier = Modifier.size(80.dp),
                            contentScale = ContentScale.Fit
                        )
                    }

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "PagoFlex",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Bienvenido, $nombre",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Rol: Usuario Final",
                    fontSize = 14.sp,
                    color = Ink600
                )

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        val scope = CoroutineScope(Dispatchers.Main)
                        scope.launch {
                            tokenDataStore.clearToken()
                            navController.navigate("login") { popUpTo("inicio_usuario_final") { inclusive = true } }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        androidx.compose.material3.Icon(Icons.Default.Logout, contentDescription = null)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        Text("Cerrar sesión", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun InicioAgenteScreen(navController: NavController) {
    var nombre by remember { mutableStateOf("Agente PagoFlex") }
    val context = LocalContext.current
    val tokenDataStore = remember { TokenDataStore(context) }
    val token by tokenDataStore.tokenFlow.collectAsStateWithLifecycle(initialValue = null)

    LaunchedEffect(token) {
        val currentToken = token
        if (currentToken != null) {
            try {
                val parts = currentToken.split(".")
                if (parts.size == 3) {
                    val payload = parts[1]
                    val decoded = android.util.Base64.decode(payload, android.util.Base64.URL_SAFE)
                    val json = String(decoded)
                    val idx = json.indexOf("\"nombres\":\"")
                    if (idx != -1) {
                        val start = idx + 11
                        val end = json.indexOf('"', start)
                        if (end != -1) {
                            val nombres = json.substring(start, end)
                            val idxApe = json.indexOf("\"apellidos\":\"")
                            if (idxApe != -1) {
                                val startApe = idxApe + 13
                                val endApe = json.indexOf('"', startApe)
                                if (endApe != -1) {
                                    val apellidos = json.substring(startApe, endApe)
                                    nombre = "$nombres $apellidos"
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .widthIn(max = 400.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                androidx.compose.ui.res.painterResource(id = R.drawable.ic_launcher_foreground)
                    .let { painter ->
                        androidx.compose.foundation.Image(
                            painter = painter,
                            contentDescription = "Logo PagoFlex",
                            modifier = Modifier.size(80.dp),
                            contentScale = ContentScale.Fit
                        )
                    }

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "PagoFlex",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Bienvenido, $nombre",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Rol: Agente PagoFlex",
                    fontSize = 14.sp,
                    color = Ink600
                )

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        val scope = CoroutineScope(Dispatchers.Main)
                        scope.launch {
                            tokenDataStore.clearToken()
                            navController.navigate("login") { popUpTo("inicio_agente") { inclusive = true } }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        androidx.compose.material3.Icon(Icons.Default.Logout, contentDescription = null)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        Text("Cerrar sesión", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun InicioEjecutivoScreen(navController: NavController) {
    var nombre by remember { mutableStateOf("Ejecutivo Empresa") }
    val context = LocalContext.current
    val tokenDataStore = remember { TokenDataStore(context) }
    val token by tokenDataStore.tokenFlow.collectAsStateWithLifecycle(initialValue = null)

    LaunchedEffect(token) {
        val currentToken = token
        if (currentToken != null) {
            try {
                val parts = currentToken.split(".")
                if (parts.size == 3) {
                    val payload = parts[1]
                    val decoded = android.util.Base64.decode(payload, android.util.Base64.URL_SAFE)
                    val json = String(decoded)
                    val idx = json.indexOf("\"nombres\":\"")
                    if (idx != -1) {
                        val start = idx + 11
                        val end = json.indexOf('"', start)
                        if (end != -1) {
                            val nombres = json.substring(start, end)
                            val idxApe = json.indexOf("\"apellidos\":\"")
                            if (idxApe != -1) {
                                val startApe = idxApe + 13
                                val endApe = json.indexOf('"', startApe)
                                if (endApe != -1) {
                                    val apellidos = json.substring(startApe, endApe)
                                    nombre = "$nombres $apellidos"
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .widthIn(max = 400.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                androidx.compose.ui.res.painterResource(id = R.drawable.ic_launcher_foreground)
                    .let { painter ->
                        androidx.compose.foundation.Image(
                            painter = painter,
                            contentDescription = "Logo PagoFlex",
                            modifier = Modifier.size(80.dp),
                            contentScale = ContentScale.Fit
                        )
                    }

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "PagoFlex",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Bienvenido, $nombre",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Rol: Ejecutivo Empresa",
                    fontSize = 14.sp,
                    color = Ink600
                )

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        val scope = CoroutineScope(Dispatchers.Main)
                        scope.launch {
                            tokenDataStore.clearToken()
                            navController.navigate("login") { popUpTo("inicio_ejecutivo") { inclusive = true } }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        androidx.compose.material3.Icon(Icons.Default.Logout, contentDescription = null)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        Text("Cerrar sesión", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}