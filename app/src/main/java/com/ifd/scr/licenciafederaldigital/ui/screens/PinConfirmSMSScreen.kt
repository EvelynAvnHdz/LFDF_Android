package com.example.licenciaferroviaria

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ifd.scr.licenciafederaldigital.ui.dialogs.AppDialog
import com.ifd.scr.licenciafederaldigital.ui.dialogs.DialogPIN
import com.ifd.scr.licenciafederaldigital.ui.theme.patria
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.estaBloqueado
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.getIntentos
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.resetIntentos
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.setIntentos
import com.ifd.scr.licenciafederaldigital.viewmodel.DataViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import mx.sct.licencia.ferroviaria.R
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.Dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmsVerificationScreen(
    navController: NavController,
    codigo: String?,
    curp: String?,
    telefono: String?,
    contrasena: String?
) {

    // 🎨 PALETA GOB.MX
    val burgundy = colorResource(id = R.color.gobmx_burgundy)
    val gold     = colorResource(id = R.color.gobmx_gold)
    val green    = colorResource(id = R.color.gobmx_green)
    val black    = colorResource(id = R.color.gobmx_black)

    var code by remember { mutableStateOf("") }
    var codeResend by remember { mutableStateOf("") }
    var timeLeft by remember { mutableStateOf(150) }
    var visibility by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    var showLimitDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val dataViewModel: DataViewModel = viewModel()
    val scope = rememberCoroutineScope()

    LaunchedEffect(timeLeft) {
        if (timeLeft > 0) {
            delay(1000L)
            timeLeft--
        } else {
            visibility = true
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

                Text(
                    text = "Verificar Código SMS",
                    textAlign = TextAlign.Center,
                    fontFamily = patria,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    color = burgundy,
                    lineHeight = 36.sp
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
                    text = "Ingresa el código de 4 dígitos enviado a tu teléfono.",
                    textAlign = TextAlign.Center,
                    //fontFamily = patria,
                    color = black.copy(alpha = 0.75f),
                    fontSize = 16.sp,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "El mensaje puede llegar a la bandeja de SPAM.",
                    textAlign = TextAlign.Center,
                    color = black.copy(alpha = 0.65f),
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 🔹 OTP
                OtpInputField(
                    otpValue = code,
                    burgundy = burgundy,
                    onOtpChange = {
                        if (it.length <= 4 && it.all(Char::isDigit)) {
                            code = it
                        }
                    }
                )

                Spacer(modifier = Modifier.height(22.dp))

                // 🔹 Timer
                Text(
                    text = "${"%02d".format(timeLeft / 60)}:${"%02d".format(timeLeft % 60)}",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = green
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 🔹 Reenviar código
                if (visibility) {

                    OutlinedButton(
                        onClick = {

                            scope.launch {

                                if (estaBloqueado(context)) {
                                    Toast.makeText(
                                        context,
                                        "Has alcanzado el límite.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                    return@launch
                                }

                                val intentosActuales = getIntentos(context) + 1
                                setIntentos(context, intentosActuales)

                                if (intentosActuales < 4) {

                                    timeLeft = 150
                                    visibility = false

                                    dataViewModel.dataForms(
                                        curp.toString(),
                                        telefono.toString(),
                                        contrasena.toString()
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        border = BorderStroke(1.5.dp, gold),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Reenviar Código",
                            color = burgundy,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }

                // 🔹 Botón principal
                Button(
                    onClick = {

                        if (codigo != null) {

                            if (
                                codigo.trim() == code.trim() ||
                                codeResend.trim() == code.trim()
                            ) {

                                navController.navigate("add_pin")

                                scope.launch {
                                    resetIntentos(context)
                                }

                            } else {
                                showDialog = true
                            }
                        }
                    },
                    enabled = code.length == 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF611232),
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFF611232).copy(alpha = 0.5f),
                        disabledContentColor = Color.White.copy(alpha = 0.6f)
                    )
                ) {

                    Text(
                        text = "Verificar",
                        fontFamily = patria,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.weight(0.5f))
            }
        }
    }

    if (showDialog) {
        DialogPIN {
            showDialog = false
        }
    }
    if (showLimitDialog) {
        AppDialog(
            onDismiss = { showLimitDialog = false },
            icon = Icons.Default.Warning,
            title = "Límite alcanzado",
            message = "Has alcanzado el límite de intentos. Intenta de nuevo más tarde.",
            confirmText = "Aceptar",
            iconTintColor = Color(0xFF611232),
            buttonColor = Color(0xFF611232)
        )
    }
}

@Composable
fun OtpInputField(
    otpValue: String,
    burgundy: Color,
    onOtpChange: (String) -> Unit
) {

    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(
            14.dp,
            Alignment.CenterHorizontally
        )
    ) {

        repeat(4) { index ->

            OtpDigitBox(
                digit = otpValue.getOrNull(index)?.toString() ?: "",
                isFocused = index == otpValue.length,
                onClick = {
                    focusRequester.requestFocus()
                    keyboardController?.show()
                },
                burgundy = burgundy
            )
        }
    }

    BasicTextField(
        value = otpValue,
        onValueChange = onOtpChange,
        modifier = Modifier
            .size(1.dp)
            .alpha(0f)
            .focusRequester(focusRequester),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = {
                keyboardController?.hide()
            }
        )
    )

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }
}

@Composable
fun OtpDigitBox(
    digit: String,
    isFocused: Boolean,
    onClick: () -> Unit,
    burgundy: Color,
    boxSize: Dp = 72.dp,
    fontSize: TextUnit = 32.sp
) {

    Box(
        modifier = Modifier
            .size(boxSize)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.92f))
            .border(
                width = if (isFocused) 3.dp else 1.dp,
                color = if (isFocused) burgundy else Color(0xFFD6D6D6),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {

        Text(
            text = digit,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SmsVerificationScreenPreview() {

    SmsVerificationScreen(
        navController = rememberNavController(),
        codigo = "",
        curp = "",
        telefono = "",
        contrasena = ""
    )
}