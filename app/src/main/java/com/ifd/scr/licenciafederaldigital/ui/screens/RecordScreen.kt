package com.ifd.scr.licenciafederaldigital.ui.screens

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.ifd.scr.licenciafederaldigital.util.UserPrefs
import com.ifd.scr.licenciafederaldigital.viewmodel.DataViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import mx.sct.licencia.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpedienteScreen(navController: NavHostController) {
    var expedienteNumber by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val context = LocalContext.current
    val dataViewModel: DataViewModel = viewModel()
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    val licenseData by dataViewModel.licenceResult.collectAsState()
    val error by dataViewModel.error.collectAsState()

    val isButtonEnabled = expedienteNumber.isNotEmpty() && !isLoading


    BackHandler(enabled = true) {

    }


    // Observar el resultado de la licencia
    LaunchedEffect(licenseData) {
        licenseData?.let { data ->
            delay(100)
            isLoading = false

            if (data.licencia != null) {
                // La licencia existe, navegar a la siguiente pantalla
                Log.e("ExpedienteScreen", "Licencia encontrada: ${data.licencia.nombre}")
                //navController.navigate("license_preview/$expedienteNumber")
            } else {
                // No se encontró la licencia
                showError = true
                errorMessage = "No se encontró ninguna licencia con este número de expediente"
                Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
            }
        }
    }

    // Observar errores
    LaunchedEffect(error) {
        if (error.isNotEmpty()) {
            delay(100)
            isLoading = false
            showError = true

            errorMessage = when {
                error.contains("timed") -> "Tiempo de espera agotado. Verifica tu conexión."
                error.contains("401") || error.contains("Credenciales") -> "Expediente médico no válido o no encontrado"
                error.contains("404") -> "No se encontró el expediente médico"
                error.contains("500") -> "Error del servidor. Intenta más tarde."
                else -> "Error al validar el expediente. Intenta de nuevo."
            }

            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
        }
    }

    Scaffold { padding ->
        Box(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            Image(
                painter = painterResource(id = R.drawable.bg_app),
                contentDescription = "Background",
                modifier = Modifier.fillMaxSize(),
                alpha = 0.7F,
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = padding.calculateTopPadding() + 80.dp)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.bg_forms),
                    contentDescription = ""
                )
                Spacer(modifier = Modifier.height(40.dp))
                Text(
                    text = "Ingresa tu Número de",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = Color(0xFF9D2449)
                )
                Text(
                    text = "Expediente Médico",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = Color(0xFF9D2449)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Este número se encuentra en la parte superior derecha de tu constancia de aptitud psicofísica vigente.",
                    fontSize = 15.sp,
                    color = Color(0xFF6B7280),
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(40.dp))

                Text(
                    text = "Número de Expediente",
                    fontSize = 15.sp,
                    color = Color(0xFF1F2937),
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = expedienteNumber,
                    onValueChange = {
                        // Solo permitir números
                        if (it.all { char -> char.isDigit() }) {
                            expedienteNumber = it
                            if (it.isNotEmpty()) showError = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "000000",
                            color = Color(0xFFD1D5DB)
                        )
                    },
                    textStyle = TextStyle(fontSize = 24.sp),
                    isError = showError,
                    supportingText = {
                        if (showError) {
                            Text(
                                text = errorMessage,
                                color = Color.Red
                            )
                        }
                    },
                    enabled = !isLoading,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        errorContainerColor = Color.White,
                        disabledContainerColor = Color.White,
                        focusedBorderColor = colorResource(id = R.color.main_color),
                        unfocusedBorderColor = Color.LightGray,
                        errorBorderColor = Color.Red,
                        cursorColor = colorResource(id = R.color.main_color)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            keyboardController?.hide()
                        }
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        if (expedienteNumber.isEmpty()) {
                            showError = true
                            errorMessage = "Por favor ingresa el número de expediente"
                            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        keyboardController?.hide()
                        isLoading = false

                        showError = false

                        scope.launch {
                            try {
                                // Obtener la contraseña del DataStore
                                val password = UserPrefs.getPassword(context).first()

                                if (password != null) {
                                    Log.e("ExpedienteScreen", "Validando - Password: $password, Expediente: $expedienteNumber")

                                    // CORRECCIÓN: El orden correcto es password, luego expediente
                                    // getLicense(password, expedienteNumber)
                                    //dataViewModel.getLicense(password as String, expedienteNumber)
                                    navController.navigate("license_preview/$expedienteNumber")
                                } else {
                                    isLoading = false
                                    showError = true
                                    errorMessage = "No se encontró la contraseña. Por favor inicia sesión nuevamente."
                                    Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                                }
                            } catch (e: Exception) {
                                Log.e("ExpedienteScreen", "Error: ${e.message}")
                                isLoading = false
                                showError = true
                                errorMessage = "Error inesperado: ${e.message}"
                                Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF9D2449),
                        contentColor = Color.White
                    ),
                    enabled = isButtonEnabled
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Siguiente",
                            fontSize = 24.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }

        // Loading overlay
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(64.dp),
                    color = Color(0xFF9D2449),
                    strokeWidth = 4.dp
                )
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
fun ExpedienteScreenPreview() {
    ExpedienteScreen(rememberNavController())
}
