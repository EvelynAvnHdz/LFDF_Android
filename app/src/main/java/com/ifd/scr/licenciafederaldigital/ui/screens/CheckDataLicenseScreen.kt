package com.ifd.scr.licenciafederaldigital.ui.screens

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import mx.sct.licencia.R
import com.ifd.scr.licenciafederaldigital.ui.dialogs.ServerErrorDialog
import com.ifd.scr.licenciafederaldigital.util.UserPrefs
import com.ifd.scr.licenciafederaldigital.viewmodel.DataViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DownloadLicense(
    navController: NavController
) {
    var curp by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val dataViewModel: DataViewModel = viewModel()
    val context = LocalContext.current
    var passwordVisible by remember { mutableStateOf(false) }
    val isCurpValid = curp.length == 18
    val isPhoneValid = telefono.length == 10
    val scope = rememberCoroutineScope()
    var showServerErrorDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var showCurpError by remember { mutableStateOf(false) }
    var showPhoneError by remember { mutableStateOf(false) }
    var showPasswordError by remember { mutableStateOf(false) }
    val formsResult by dataViewModel.formsResult.collectAsState()
    val error by dataViewModel.error.collectAsState()

    // Observar el resultado del formulario
    LaunchedEffect(formsResult) {
        formsResult?.let { result ->
            // Pequeño delay para asegurar que el loading se vea
            delay(500)
            isLoading = false

            if (result.send_sms == "Envio Correcto") {
                // Guardar datos
                UserPrefs.setPhone(context, telefono)
                UserPrefs.setEmail(context, result.correo)

                navController.navigate(
                    "pin_screen/${result.codigo}/$curp/$telefono/$password"
                )
            } else {
                Toast.makeText(context, result.toString(), Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Observar errores del servidor
    LaunchedEffect(error) {
        if (error.isNotEmpty()) {
            delay(300)
            isLoading = false

            if (error.contains("timed")) {
                showServerErrorDialog = true
            } else {
                Toast.makeText(context, "Error: $error", Toast.LENGTH_LONG).show()
            }
        }
    }

    // Observar errores de validación
    LaunchedEffect(Unit) {
        dataViewModel.validationErrors.collect { errors ->
            if (errors.isNotEmpty()) {
                delay(300)
                isLoading = false

                errors.forEach { (field, message) ->
                    Log.e("ValidationError", "Field: $field, Message: $message")

                    when (field) {
                        "curp" -> {
                            showCurpError = true
                            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                        }
                        "telefono" -> {
                            showPhoneError = true
                            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                        }
                        "contrasena" -> {
                            showPasswordError = true
                            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                        }
                        else -> {
                            Log.e("ERROR", "Error desconocido: $message")
                            showServerErrorDialog = true
                        }
                    }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {

        Scaffold(
            bottomBar = {
                OutlinedButton(
                    onClick = {
                        // Resetear errores
                        showCurpError = false
                        showPhoneError = false
                        showPasswordError = false

                        // Validar campos vacíos
                        when {
                            curp.isEmpty() -> {
                                showCurpError = true
                                Toast.makeText(context, "Por favor ingrese su CURP", Toast.LENGTH_SHORT).show()
                            }
                            !isCurpValid -> {
                                showCurpError = true
                                Toast.makeText(context, "La CURP debe tener exactamente 18 caracteres", Toast.LENGTH_SHORT).show()
                            }
                            telefono.isEmpty() -> {
                                showPhoneError = true
                                Toast.makeText(context, "Por favor ingrese su número celular", Toast.LENGTH_SHORT).show()
                            }
                            !isPhoneValid -> {
                                showPhoneError = true
                                Toast.makeText(context, "El número debe tener exactamente 10 dígitos", Toast.LENGTH_SHORT).show()
                            }
                            password.isEmpty() -> {
                                showPasswordError = true
                                Toast.makeText(context, "Por favor ingrese su contraseña", Toast.LENGTH_SHORT).show()
                            }
                            else -> {
                                // Activar loading ANTES de hacer la petición
                                isLoading = true

                                scope.launch {
                                    try {
                                        // Guardar password
                                        UserPrefs.setPassword(context, password)

                                        // Hacer la petición
                                        dataViewModel.dataForms(curp, telefono, password)

                                        // El isLoading = false se maneja en los LaunchedEffect

                                    } catch (e: Exception) {
                                        Log.e("ERROR", "Exception: ${e.message}")
                                        isLoading = false
                                        Toast.makeText(
                                            context,
                                            "Error inesperado: ${e.message}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 8.dp, bottom=12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF9D2449),
                        contentColor = Color.White
                    )
                ) {
                    Text("Validar",fontSize = 24.sp)
                }
            },
            modifier = Modifier.background(Color(0xFF9D2449))
        ) { paddingValues ->
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.bg_app),
                    contentDescription = "Background",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alpha = 0.7F
                )
                Image(
                    painter = painterResource(id = R.drawable.bg_forms),
                    contentDescription = "Logo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(paddingValues.calculateTopPadding()+8.dp)
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            top = paddingValues.calculateTopPadding(),
                            bottom = paddingValues.calculateBottomPadding()
                        )
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Validar Datos",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp,end=16.dp,bottom= 48.dp, top = 0.dp),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = Color(0xFF9D2449)
                    )

                    OutlinedTextField(
                        value = curp,
                        onValueChange = {
                            if (it.length <= 18) curp = it.uppercase()
                            if (it.isNotEmpty()) showCurpError = false
                        },
                        placeholder = {
                            Text("CURP (18 caracteres)")
                        },
                        textStyle = TextStyle(fontSize = 24.sp),
                        isError = (showCurpError && curp.isEmpty()) || (!isCurpValid && curp.isNotEmpty()),
                        supportingText = {
                            when {
                                showCurpError && curp.isEmpty() -> {
                                    Text("Este campo es obligatorio")
                                }
                                !isCurpValid && curp.isNotEmpty() -> {
                                    Text("La CURP debe tener exactamente 18 caracteres")
                                }
                            }
                        },
                        enabled = !isLoading,
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            errorContainerColor = Color.White,
                            disabledContainerColor = Color.White,
                            focusedBorderColor = Color(0xFF9D2449),
                            unfocusedBorderColor = Color.LightGray,
                            errorBorderColor = Color.Red,
                            cursorColor = Color(0xFF9D2449)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, end = 4.dp)
                    )

                    OutlinedTextField(
                        value = telefono,
                        onValueChange = {
                            if (it.length <= 10 && it.all { char -> char.isDigit() }) {
                                telefono = it
                                if (it.isNotEmpty()) showPhoneError = false
                            }
                        },
                        placeholder = {
                            Text("Número celular (10 dígitos)")
                        },
                        textStyle = TextStyle(fontSize = 24.sp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        singleLine = true,
                        isError = (showPhoneError && telefono.isEmpty()) || (!isPhoneValid && telefono.isNotEmpty()),
                        supportingText = {
                            when {
                                showPhoneError && telefono.isEmpty() -> {
                                    Text("Este campo es obligatorio")
                                }
                                !isPhoneValid && telefono.isNotEmpty() -> {
                                    Text("El número debe tener exactamente 10 dígitos")
                                }
                            }
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            disabledContainerColor = Color.White,
                            errorContainerColor = Color.White,
                            focusedBorderColor = Color(0xFF9D2449),
                            unfocusedBorderColor = Color.LightGray,
                            errorBorderColor = Color.Red,
                            cursorColor = Color(0xFF9D2449)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, end = 4.dp)
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            if (it.isNotEmpty()) showPasswordError = false
                        },
                        placeholder = {
                            Text("Contraseña")
                        },
                        textStyle = TextStyle(fontSize = 24.sp),
                        singleLine = true,
                        isError = showPasswordError && password.isEmpty(),
                        supportingText = {
                            if (showPasswordError && password.isEmpty()) {
                                Text("Este campo es obligatorio")
                            }
                        },
                        visualTransformation = if (passwordVisible)
                            VisualTransformation.None
                        else
                            PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),
                        enabled = !isLoading,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            disabledContainerColor = Color.White,
                            errorContainerColor = Color.White,
                            focusedBorderColor = Color(0xFF9D2449),
                            unfocusedBorderColor = Color.LightGray,
                            errorBorderColor = Color.Red,
                            cursorColor = Color(0xFF9D2449)
                        ),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible)
                                        Icons.Default.Visibility
                                    else
                                        Icons.Default.VisibilityOff,
                                    contentDescription = if (passwordVisible)
                                        "Ocultar contraseña"
                                    else
                                        "Mostrar contraseña",
                                    tint = Color(0xFF9D2449)
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, end = 4.dp)
                    )
                }
            }
        }

        // Loading overlay
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(64.dp),
                    color = Color(0xFF9D2449),
                    strokeWidth = 4.dp
                )
            }
        }

        // Error dialog
        if (showServerErrorDialog) {
            ServerErrorDialog(
                onDismiss = { showServerErrorDialog = false }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DownloadLicensePreview() {
    DownloadLicense(rememberNavController())
}