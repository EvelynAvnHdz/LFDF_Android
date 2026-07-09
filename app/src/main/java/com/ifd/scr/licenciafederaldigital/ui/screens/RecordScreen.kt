package com.ifd.scr.licenciafederaldigital.ui.screens

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Description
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
import com.ifd.scr.licenciafederaldigital.ui.dialogs.AppDialog
import com.ifd.scr.licenciafederaldigital.ui.theme.patria
import com.ifd.scr.licenciafederaldigital.util.UserPrefs
import com.ifd.scr.licenciafederaldigital.viewmodel.DataViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import mx.sct.licencia.ferroviaria.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpedienteScreen(
    navController: NavHostController
) {

    // 🎨 PALETA GOB.MX
    val burgundy = colorResource(id = R.color.gobmx_burgundy)
    val gold     = colorResource(id = R.color.gobmx_gold)
    val black    = colorResource(id = R.color.gobmx_black)
    val gray     = colorResource(id = R.color.gobmx_gray)
    val green    = colorResource(id = R.color.gobmx_green)

    var expedienteNumber by remember { mutableStateOf("") }
    var isLoading        by remember { mutableStateOf(false) }
    var showError        by remember { mutableStateOf(false) }
    var errorMessage     by remember { mutableStateOf("") }
    var showErrorDialog  by remember { mutableStateOf(false) }
    var dialogErrorMessage by remember { mutableStateOf("") }

    val context = LocalContext.current

    val dataViewModel: DataViewModel = viewModel()

    val scope = rememberCoroutineScope()

    val keyboardController = LocalSoftwareKeyboardController.current

    val licenseData by dataViewModel.licenceResult.collectAsState()
    val error by dataViewModel.error.collectAsState()

    val isButtonEnabled =
        expedienteNumber.isNotEmpty() && !isLoading

    BackHandler(enabled = true) {}

    // 🔹 RESULTADO
    LaunchedEffect(licenseData) {

        licenseData?.let { data ->

            delay(100)

            isLoading = false

            if (data.licencia != null) {

                Log.e(
                    "ExpedienteScreen",
                    "Licencia encontrada: ${data.licencia.nombre}"
                )

            } else {

                showError = true

                errorMessage =
                    "No se encontró ninguna licencia con este número de expediente"
                showErrorDialog = true
                dialogErrorMessage = errorMessage
            }
        }
    }

    // 🔹 ERROR
    LaunchedEffect(error) {

        if (error.isNotEmpty()) {

            delay(100)

            isLoading = false

            showError = true

            errorMessage = when {

                error.contains("timed") ->
                    "Tiempo de espera agotado. Verifica tu conexión."

                error.contains("401") ||
                        error.contains("Credenciales") ->
                    "Expediente médico no válido o no encontrado"

                error.contains("404") ->
                    "No se encontró el expediente médico"

                error.contains("500") ->
                    "Error del servidor. Intenta más tarde."

                else ->
                    "Error al validar el expediente. Intenta nuevamente."
            }

            showErrorDialog = true
            dialogErrorMessage = errorMessage
        }
    }

    Scaffold(

        bottomBar = {

            Column {

                // Línea dorada institucional
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(gold)
                )

                // Footer
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .background(black)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {

                    Image(
                        painter = painterResource(id = R.drawable.footer),
                        contentDescription = "Footer",
                        modifier = Modifier.fillMaxWidth(0.55f)
                    )
                }
            }
        }

    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            // 🔹 Fondo institucional
            Image(
                painter = painterResource(id = R.drawable.bg_app),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // 🔹 Overlay suave
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.45f))
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Spacer(modifier = Modifier.height(36.dp))

                // 🔹 Header
                Image(
                    painter = painterResource(id = R.drawable.headerimage),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth(0.78f)
                )

                Spacer(modifier = Modifier.height(30.dp))
                // 🔹 Título
                Text(
                    text = "Ingresar el Número de\nExpediente Médico",
                    textAlign = TextAlign.Center,
                    fontFamily = patria,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = burgundy,
                    lineHeight = 32.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Línea dorada decorativa
                Box(
                    modifier = Modifier
                        .width(56.dp)
                        .height(4.dp)
                        .background(gold)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Este número se encuentra en la parte superior derecha de tu constancia de aptitud psicofísica vigente.",
                    textAlign = TextAlign.Center,
                    color = black.copy(alpha = 0.75f),
                    fontSize = 13.sp,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 🔹 Campo expediente
                OutlinedTextField(
                    value = expedienteNumber,
                    onValueChange = {

                        if (it.all(Char::isDigit)) {

                            expedienteNumber = it

                            if (it.isNotEmpty()) {
                                showError = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = {

                        Text(
                            text = "Número de Expediente",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    placeholder = {

                        Text(
                            text = "000000",
                            color = gray,
                            fontSize = 14.sp
                        )
                    },
                    supportingText = {

                        if (showError) {

                            Text(
                                text = errorMessage,
                                color = burgundy,
                                fontSize = 11.sp
                            )
                        } else {

                            Text(
                                text = "Ingresa únicamente números",
                                color = gray,
                                fontSize = 11.sp
                            )
                        }
                    },
                    singleLine = true,
                    enabled = !isLoading,
                    isError = showError,
                    textStyle = TextStyle(
                        color = black,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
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
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White.copy(alpha = 0.85f),
                        disabledContainerColor = Color.White.copy(alpha = 0.5f),

                        focusedBorderColor = burgundy,
                        unfocusedBorderColor = gray.copy(alpha = 0.6f),
                        errorBorderColor = burgundy,

                        focusedLabelColor = burgundy,
                        unfocusedLabelColor = gray,

                        cursorColor = burgundy
                    )
                )

                Spacer(modifier = Modifier.height(28.dp))

                // 🔹 Botón principal
                Button(
                    onClick = {

                        if (expedienteNumber.isEmpty()) {

                            showError = true

                            errorMessage =
                                "Por favor ingresa el número de expediente"
                            showError = true
                            showErrorDialog = true
                            dialogErrorMessage = errorMessage

                            return@Button
                        }

                        keyboardController?.hide()

                        isLoading = true

                        showError = false

                        scope.launch {

                            try {

                                val password =
                                    UserPrefs.getPassword(context).first()

                                if (password != null) {

                                    Log.e(
                                        "ExpedienteScreen",
                                        "Password: $password"
                                    )

                                    UserPrefs.clearUpdate(context)

                                    UserPrefs.setUpdate(
                                        context,
                                        "0"
                                    )

                                    delay(600)

                                    isLoading = false

                                    navController.navigate(
                                        "license_preview/$expedienteNumber"
                                    )

                                } else {

                                    isLoading = false

                                    showError = true

                                    errorMessage =
                                        "No se encontró la sesión del usuario"
                                    showErrorDialog = true
                                    dialogErrorMessage = errorMessage
                                }

                            } catch (e: Exception) {

                                Log.e(
                                    "ExpedienteScreen",
                                    "Error: ${e.message}"
                                )

                                isLoading = false

                                showError = true

                                errorMessage =
                                    "Error inesperado: ${e.message}"
                                showErrorDialog = true
                                dialogErrorMessage = errorMessage
                            }
                        }
                    },
                    enabled = isButtonEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = green,
                        contentColor = Color.White,
                        disabledContainerColor = green.copy(alpha = 0.5f),
                        disabledContentColor = Color.White.copy(alpha = 0.6f)
                    )
                ) {

                    if (isLoading) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )

                    } else {

                        Text(
                            text = "Continuar",
                            fontFamily = patria,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(0.5f))
            }
        }
    }

    if (showErrorDialog) {
        AppDialog(
            onDismiss = { showErrorDialog = false },
            icon = Icons.Default.ErrorOutline,
            title = "Error",
            message = dialogErrorMessage,
            confirmText = "Aceptar",
            iconTintColor = Color(0xFF611232),
            buttonColor = Color(0xFF611232)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ExpedienteScreenPreview() {

    ExpedienteScreen(
        rememberNavController()
    )
}