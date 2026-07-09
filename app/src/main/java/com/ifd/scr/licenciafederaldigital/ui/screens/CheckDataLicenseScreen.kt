package com.ifd.scr.licenciafederaldigital.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import mx.sct.licencia.ferroviaria.R
import com.ifd.scr.licenciafederaldigital.ui.dialogs.AppDialog
import com.ifd.scr.licenciafederaldigital.ui.dialogs.ServerErrorDialog
import com.ifd.scr.licenciafederaldigital.ui.theme.patria
import com.ifd.scr.licenciafederaldigital.util.UserPrefs
import com.ifd.scr.licenciafederaldigital.viewmodel.DataViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DownloadLicense(
    navController: NavController
) {

    // ─── Paleta importada desde colors.xml ─────────────
    val burgundy    = colorResource(id = R.color.gobmx_burgundy)
    val burgundyAlt = colorResource(id = R.color.gobmx_burgundy_alt)
    val gold        = colorResource(id = R.color.gobmx_gold)
    val black       = colorResource(id = R.color.gobmx_black)
    val gray        = colorResource(id = R.color.gobmx_gray)

    var curp     by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val dataViewModel: DataViewModel = viewModel()
    val context = LocalContext.current
    var passwordVisible by remember { mutableStateOf(false) }

    val isCurpValid  = curp.length == 18
    val isPhoneValid = telefono.length == 10

    val scope = rememberCoroutineScope()

    var showServerErrorDialog by remember { mutableStateOf(false) }
    var showApiErrorDialog  by remember { mutableStateOf(false) }
    var apiErrorMessage     by remember { mutableStateOf("") }
    var isLoading             by remember { mutableStateOf(false) }

    var showCurpError     by remember { mutableStateOf(false) }
    var showPhoneError    by remember { mutableStateOf(false) }
    var showPasswordError by remember { mutableStateOf(false) }

    val formsResult by dataViewModel.formsResult.collectAsState()
    val error       by dataViewModel.error.collectAsState()

    // RESULTADO
    LaunchedEffect(formsResult) {
        formsResult?.let { result ->
            delay(500)
            isLoading = false

            if (result.send_sms == "Envio Correcto") {
                UserPrefs.setPhone(context, telefono)
                UserPrefs.setEmail(context, result.correo)

                navController.navigate(
                    "pin_screen/${result.codigo}/$curp/$telefono/$password"
                )
            } else {
                showApiErrorDialog = true
                apiErrorMessage = "No se pudo enviar la solicitud. Intenta de nuevo."
            }
        }
    }

    // ERROR
    LaunchedEffect(error) {
        if (error.isNotEmpty()) {
            delay(300)
            isLoading = false

            if (error.contains("timed")) {
                showServerErrorDialog = true
            } else {
                showApiErrorDialog = true
                apiErrorMessage = error
            }
        }
    }


    Box(modifier = Modifier.fillMaxSize()) {

        Scaffold(

            // ─── FOOTER ─────────────────────────────────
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
                            contentDescription = null,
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

                // 🔹 FONDO con imagen institucional
                Image(
                    painter = painterResource(id = R.drawable.bg_app),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // 🔹 OVERLAY MUY BLANCO (más sutil)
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

                    // 🔹 LOGO
                    Image(
                        painter = painterResource(id = R.drawable.headerimage),
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth(0.6f)
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    // 🔹 TÍTULO H1 (PATRIA BOLD) — alineado a la izquierda
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(id = R.string.title_screen_download_license),
                            fontFamily = patria,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = burgundy,
                            textAlign = TextAlign.Start,
                            lineHeight = 36.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Línea decorativa institucional dorada
                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .height(4.dp)
                                .background(gold)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = stringResource(id = R.string.subtitle_download_license),
                            fontSize = 14.sp,
                            color = black,
                            lineHeight = 20.sp,
                            textAlign = TextAlign.Start
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // ─── FORMULARIO ──────────────────────
                    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {

                        // CURP
                        OutlinedTextField(
                            value = curp,
                            onValueChange = {
                                if (it.length <= 18) curp = it.uppercase()
                                if (it.isNotEmpty()) showCurpError = false
                            },
                            label = {
                                Text(
                                    text = stringResource(id = R.string.field_curp),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            placeholder = {
                                Text(
                                    text = stringResource(id = R.string.placeholder_curp),
                                    color = gray,
                                    fontSize = 14.sp
                                )
                            },
                            supportingText = {
                                Text(
                                    text = stringResource(id = R.string.helper_curp),
                                    fontSize = 11.sp,
                                    color = gray
                                )
                            },
                            singleLine = true,
                            isError = (showCurpError && curp.isEmpty()) ||
                                    (!isCurpValid && curp.isNotEmpty()),
                            enabled = !isLoading,
                            shape = RoundedCornerShape(10.dp),
                            textStyle = TextStyle(
                                color = black,
                                fontSize = 15.sp,
                                letterSpacing = 0.5.sp
                            ),
                            colors = gobMxFieldColors(
                                burgundy = burgundy,
                                burgundyAlt = burgundyAlt,
                                gray = gray
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Teléfono
                        OutlinedTextField(
                            value = telefono,
                            onValueChange = {
                                if (it.length <= 10 && it.all(Char::isDigit)) {
                                    telefono = it
                                    showPhoneError = false
                                }
                            },
                            label = {
                                Text(
                                    text = stringResource(id = R.string.field_phone),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            placeholder = {
                                Text(
                                    text = stringResource(id = R.string.placeholder_phone),
                                    color = gray,
                                    fontSize = 14.sp
                                )
                            },
                            supportingText = {
                                Text(
                                    text = stringResource(id = R.string.helper_phone),
                                    fontSize = 11.sp,
                                    color = gray
                                )
                            },
                            singleLine = true,
                            enabled = !isLoading,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            textStyle = TextStyle(
                                color = black,
                                fontSize = 15.sp
                            ),
                            colors = gobMxFieldColors(
                                burgundy = burgundy,
                                burgundyAlt = burgundyAlt,
                                gray = gray
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Contraseña
                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                showPasswordError = false
                            },
                            label = {
                                Text(
                                    text = stringResource(id = R.string.field_password),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            placeholder = {
                                Text(
                                    text = stringResource(id = R.string.placeholder_password),
                                    color = gray,
                                    fontSize = 14.sp
                                )
                            },
                            supportingText = {
                                Text(
                                    text = stringResource(id = R.string.helper_password),
                                    fontSize = 11.sp,
                                    color = gray
                                )
                            },
                            singleLine = true,
                            enabled = !isLoading,
                            visualTransformation = if (passwordVisible)
                                VisualTransformation.None
                            else
                                PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible)
                                            Icons.Default.Visibility
                                        else
                                            Icons.Default.VisibilityOff,
                                        contentDescription = null,
                                        tint = burgundy
                                    )
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            textStyle = TextStyle(
                                color = black,
                                fontSize = 15.sp
                            ),
                            colors = gobMxFieldColors(
                                burgundy = burgundy,
                                burgundyAlt = burgundyAlt,
                                gray = gray
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // ─── BOTÓN VALIDAR ───────────────────
                    Button(
                        onClick = {
                            when {
                                curp.isEmpty()     -> showCurpError = true
                                telefono.isEmpty() -> showPhoneError = true
                                password.isEmpty() -> showPasswordError = true
                                else -> {
                                    isLoading = true
                                    scope.launch {
                                        UserPrefs.setPassword(context, password)
                                        dataViewModel.dataForms(curp, telefono, password)
                                    }
                                }
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor         = burgundy,
                            contentColor           = Color.White,
                            disabledContainerColor = burgundy.copy(alpha = 0.5f),
                            disabledContentColor   = Color.White.copy(alpha = 0.6f)
                        )
                    ) {
                        Text(
                            text = stringResource(id = R.string.button_valid_screen_download_license),
                            fontFamily = patria,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // ─── LOADING OVERLAY ────────────────────────────
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .padding(28.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(
                            color = burgundy,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = stringResource(id = R.string.loading_validating),
                            fontFamily = patria,
                            fontSize = 14.sp,
                            color = black,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // ─── DIÁLOGO DE ERROR ───────────────────────────
        if (showServerErrorDialog) {
            ServerErrorDialog(
                onDismiss = { showServerErrorDialog = false }
            )
        }
        if (showApiErrorDialog) {
            AppDialog(
                onDismiss = { showApiErrorDialog = false },
                icon = Icons.Default.ErrorOutline,
                title = "Error",
                message = apiErrorMessage,
                confirmText = "Aceptar",
                iconTintColor = Color(0xFF611232),
                buttonColor = Color(0xFF611232)
            )
        }
    }
}

// ─── Colores unificados de los campos (estilo gob.mx) ──────────────────
@Composable
private fun gobMxFieldColors(
    burgundy: Color,
    burgundyAlt: Color,
    gray: Color
) = OutlinedTextFieldDefaults.colors(
    focusedContainerColor   = Color.White,
    unfocusedContainerColor = Color.White.copy(alpha = 0.85f),
    disabledContainerColor  = Color.White.copy(alpha = 0.5f),
    focusedBorderColor      = burgundy,
    unfocusedBorderColor    = gray.copy(alpha = 0.6f),
    errorBorderColor        = burgundyAlt,
    focusedLabelColor       = burgundy,
    unfocusedLabelColor     = gray,
    cursorColor             = burgundy
)

@Preview(showBackground = true)
@Composable
fun DownloadLicensePreview() {
    DownloadLicense(rememberNavController())
}