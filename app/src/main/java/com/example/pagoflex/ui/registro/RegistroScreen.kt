package com.example.pagoflex.ui.registro

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.filled.Business
import androidx.compose.material3.FilterChip
import androidx.compose.ui.platform.LocalContext
import com.example.pagoflex.data.remote.dto.EmpresaDto
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.runtime.remember
import com.example.pagoflex.data.remote.dto.ComunaDto
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Error
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.wrapContentSize
import com.example.pagoflex.R
import com.example.pagoflex.ui.theme.Error as ErrorColor
import com.example.pagoflex.ui.theme.ErrorBg
import com.example.pagoflex.ui.theme.Ink400
import com.example.pagoflex.ui.theme.Ink500
import com.example.pagoflex.ui.theme.Ink600

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    navController: NavController,
    paraAgente: Boolean = false,
    viewModel: RegistroViewModel = viewModel(factory = RegistroViewModelFactory())
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val rutError by viewModel.rutError.collectAsStateWithLifecycle()
    val nombresError by viewModel.nombresError.collectAsStateWithLifecycle()
    val apellidosError by viewModel.apellidosError.collectAsStateWithLifecycle()
    val correoError by viewModel.correoError.collectAsStateWithLifecycle()
    val telefonoError by viewModel.telefonoError.collectAsStateWithLifecycle()
    val comunaError by viewModel.comunaError.collectAsStateWithLifecycle()
    val claveError by viewModel.claveError.collectAsStateWithLifecycle()
    val confirmarClaveError by viewModel.confirmarClaveError.collectAsStateWithLifecycle()

    var rut by remember { mutableStateOf("") }
    var nombres by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var comuna by remember { mutableStateOf<ComunaDto?>(null) }
    var comunaMenu by remember { mutableStateOf(false) }
    var clave by remember { mutableStateOf("") }
    var confirmarClave by remember { mutableStateOf("") }
    var showClave by remember { mutableStateOf(false) }
    var showConfirmarClave by remember { mutableStateOf(false) }

    val comunas by viewModel.comunas.collectAsStateWithLifecycle()
    val empresas by viewModel.empresas.collectAsStateWithLifecycle()
    val empresaError by viewModel.empresaError.collectAsStateWithLifecycle()
    var rol by remember { mutableStateOf("USUARIO") }
    var empresa by remember { mutableStateOf<EmpresaDto?>(null) }
    var empresaMenu by remember { mutableStateOf(false) }
    val contexto = LocalContext.current

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.cargarComunas()
        if (paraAgente) viewModel.cargarEmpresas()
    }

    androidx.compose.runtime.LaunchedEffect(uiState) {
        when (uiState) {
            is RegistroUiState.Success -> {
                if (paraAgente) {
                    val creada = (uiState as RegistroUiState.Success).response
                    Toast.makeText(contexto, "Cuenta creada para ${creada.correo}", Toast.LENGTH_LONG).show()
                    rut = ""
                    nombres = ""
                    apellidos = ""
                    correo = ""
                    telefono = ""
                    comuna = null
                    clave = ""
                    confirmarClave = ""
                    empresa = null
                    viewModel.nuevoIntento()
                } else {
                    navController.navigate("login") { popUpTo("registro") { inclusive = true } }
                }
            }
            is RegistroUiState.Error -> {
            }
            is RegistroUiState.Loading, is RegistroUiState.Idle -> {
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
                .padding(16.dp)
                .widthIn(max = 400.dp)
                .heightIn(max = 700.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    androidx.compose.ui.res.painterResource(id = R.drawable.ic_favicon)
                        .let { painter ->
                            androidx.compose.foundation.Image(
                                painter = painter,
                                contentDescription = "Logo PagoFlex",
                                modifier = Modifier.size(70.dp),
                                contentScale = ContentScale.Fit
                            )
                        }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "PagoFlex",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = if (paraAgente) "Cree una cuenta de cliente o de ejecutivo" else "Cree su cuenta de usuario final",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    if (paraAgente) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = rol == "USUARIO",
                                onClick = { rol = "USUARIO" },
                                label = { Text("Cliente") }
                            )
                            FilterChip(
                                selected = rol == "EJECUTIVO",
                                onClick = { rol = "EJECUTIVO" },
                                label = { Text("Ejecutivo") }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        AnimatedVisibility(visible = rol == "EJECUTIVO") {
                            Column {
                                ExposedDropdownMenuBox(
                                    expanded = empresaMenu,
                                    onExpandedChange = { empresaMenu = !empresaMenu }
                                ) {
                                    OutlinedTextField(
                                        value = empresa?.nombre ?: "",
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Empresa del ejecutivo") },
                                        leadingIcon = { Icon(Icons.Filled.Business, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)) },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = empresaMenu) },
                                        singleLine = true,
                                        isError = empresaError != null,
                                        colors = textFieldColors(),
                                        modifier = Modifier
                                            .menuAnchor()
                                            .fillMaxWidth()
                                    )
                                    ExposedDropdownMenu(
                                        expanded = empresaMenu,
                                        onDismissRequest = { empresaMenu = false }
                                    ) {
                                        empresas.forEach { opcion ->
                                            DropdownMenuItem(
                                                text = { Text(opcion.nombre) },
                                                onClick = {
                                                    empresa = opcion
                                                    empresaMenu = false
                                                }
                                            )
                                        }
                                    }
                                }

                                if (empresaError != null) errorText(empresaError as String) else Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }

                    OutlinedTextField(
                        value = rut,
                        onValueChange = { rut = it },
                        label = { Text("RUT") },
                        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)) },
                        trailingIcon = {
                            if (rutError != null) {
                                Icon(Icons.Filled.Error, contentDescription = "Error", tint = ErrorColor)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        singleLine = true,
                        isError = rutError != null,
                        colors = textFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (rutError != null) errorText(rutError as String) else Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = nombres,
                        onValueChange = { nombres = it },
                        label = { Text("Nombres") },
                        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)) },
                        trailingIcon = {
                            if (nombresError != null) Icon(Icons.Filled.Error, contentDescription = "Error", tint = ErrorColor)
                        },
                        singleLine = true,
                        isError = nombresError != null,
                        colors = textFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (nombresError != null) errorText(nombresError as String) else Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = apellidos,
                        onValueChange = { apellidos = it },
                        label = { Text("Apellidos") },
                        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)) },
                        trailingIcon = {
                            if (apellidosError != null) Icon(Icons.Filled.Error, contentDescription = "Error", tint = ErrorColor)
                        },
                        singleLine = true,
                        isError = apellidosError != null,
                        colors = textFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (apellidosError != null) errorText(apellidosError as String) else Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = correo,
                        onValueChange = { correo = it },
                        label = { Text("Correo electrónico") },
                        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)) },
                        trailingIcon = {
                            if (correoError != null) Icon(Icons.Filled.Error, contentDescription = "Error", tint = ErrorColor)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        isError = correoError != null,
                        colors = textFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (correoError != null) errorText(correoError as String) else Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = telefono,
                        onValueChange = { telefono = it },
                        label = { Text("Teléfono (9 dígitos)") },
                        leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)) },
                        trailingIcon = {
                            if (telefonoError != null) Icon(Icons.Filled.Error, contentDescription = "Error", tint = ErrorColor)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        isError = telefonoError != null,
                        colors = textFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (telefonoError != null) errorText(telefonoError as String) else Spacer(modifier = Modifier.height(12.dp))

                    ExposedDropdownMenuBox(
                        expanded = comunaMenu,
                        onExpandedChange = { comunaMenu = !comunaMenu }
                    ) {
                        OutlinedTextField(
                            value = comuna?.nombre ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Comuna") },
                            leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = comunaMenu) },
                            singleLine = true,
                            isError = comunaError != null,
                            colors = textFieldColors(),
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = comunaMenu,
                            onDismissRequest = { comunaMenu = false }
                        ) {
                            comunas.forEach { opcion ->
                                DropdownMenuItem(
                                    text = { Text(opcion.nombre) },
                                    onClick = {
                                        comuna = opcion
                                        comunaMenu = false
                                    }
                                )
                            }
                        }
                    }

                    if (comunaError != null) errorText(comunaError as String) else Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = clave,
                        onValueChange = { clave = it },
                        label = { Text("Clave") },
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)) },
                        trailingIcon = {
                            IconButton(onClick = { showClave = !showClave }) {
                                Icon(
                                    imageVector = if (showClave) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (showClave) "Ocultar" else "Mostrar",
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                        },
                        visualTransformation = if (showClave) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        isError = claveError != null,
                        colors = textFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (claveError != null) errorText(claveError as String) else Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = confirmarClave,
                        onValueChange = { confirmarClave = it },
                        label = { Text("Confirmar clave") },
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)) },
                        trailingIcon = {
                            IconButton(onClick = { showConfirmarClave = !showConfirmarClave }) {
                                Icon(
                                    imageVector = if (showConfirmarClave) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (showConfirmarClave) "Ocultar" else "Mostrar",
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                        },
                        visualTransformation = if (showConfirmarClave) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        isError = confirmarClaveError != null,
                        colors = textFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (confirmarClaveError != null) errorText(confirmarClaveError as String) else Spacer(modifier = Modifier.height(8.dp))

                    val errorRegistro = uiState as? RegistroUiState.Error
                    if (errorRegistro != null) {
                        Text(
                            text = errorRegistro.message,
                            fontSize = 14.sp,
                            color = ErrorColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            if (paraAgente) {
                                viewModel.crearCuenta(
                                    rut = rut,
                                    nombres = nombres,
                                    apellidos = apellidos,
                                    correo = correo,
                                    telefono = telefono,
                                    comunaId = comuna?.id,
                                    clave = clave,
                                    confirmarClave = confirmarClave,
                                    rol = rol,
                                    empresaId = empresa?.id
                                )
                            } else {
                                viewModel.registro(
                                    rut = rut,
                                    nombres = nombres,
                                    apellidos = apellidos,
                                    correo = correo,
                                    telefono = telefono,
                                    comunaId = comuna?.id,
                                    clave = clave,
                                    confirmarClave = confirmarClave
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = uiState !is RegistroUiState.Loading,
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (uiState is RegistroUiState.Loading) {
                            androidx.compose.material3.CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text(if (paraAgente) "Crear cuenta" else "Registrarse", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    if (!paraAgente) {
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "¿Ya tiene cuenta? ",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "Inicie sesión",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .paddingFromBaseline(top = 4.dp, bottom = 4.dp)
                                    .wrapContentSize(align = Alignment.Center)
                                    .clickable { navController.navigate("login") { popUpTo("registro") { inclusive = true } } }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun textFieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    disabledContainerColor = MaterialTheme.colorScheme.surface,
    errorContainerColor = ErrorBg,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
    disabledLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
    cursorColor = MaterialTheme.colorScheme.primary,
    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
    unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
    disabledIndicatorColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.38f),
    errorIndicatorColor = ErrorColor,
    errorLabelColor = ErrorColor
)

@Composable
private fun errorText(message: String) {
    Text(
        text = message,
        fontSize = 12.sp,
        color = ErrorColor,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 8.dp, start = 8.dp)
    )
}

class RegistroViewModelFactory : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        val context = com.example.pagoflex.PagoFlexApplication.instance
        val authRepository = com.example.pagoflex.data.repository.AuthRepository(context)
        return RegistroViewModel(authRepository) as T
    }
}