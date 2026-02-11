package com.example.licenciaferroviaria

import android.util.Log
import android.widget.Toast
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.TextUnit
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ifd.scr.licenciafederaldigital.ui.dialogs.DialogPIN
import mx.sct.licencia.R
import com.ifd.scr.licenciafederaldigital.viewmodel.DataViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmsVerificationScreen(
    navController: NavController,
    codigo: String?,
    curp: String?,
    telefono: String?,
    contrasena: String?
) {
    var code by remember { mutableStateOf("") }
    var timeLeft by remember { mutableStateOf(60) }
    var visibility by remember { mutableStateOf(false) }
    var show_dialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val dataViewModel: DataViewModel = viewModel()
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp

    // Configuración responsive
    val isSmallScreen = screenWidth < 360.dp
    val isMediumScreen = screenWidth in 360.dp..600.dp

    val titleFontSize = when {
        isSmallScreen -> 24.sp
        isMediumScreen -> 28.sp
        else -> 32.sp
    }

    val horizontalPadding = when {
        isSmallScreen -> 16.dp
        isMediumScreen -> 20.dp
        else -> 24.dp
    }

    Log.e("Codigo recibido: ", "$codigo")

    LaunchedEffect(timeLeft) {
        if (timeLeft > 0) {
            delay(1000L)
            timeLeft--
        } else {
            visibility = true
        }
    }

    Scaffold { paddingValues ->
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
                    .padding(paddingValues.calculateTopPadding())
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = paddingValues.calculateTopPadding() + 80.dp)
                    .padding(horizontal = horizontalPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Spacer(modifier = Modifier.height(40.dp))

                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(if (isSmallScreen) 56.dp else 64.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Verificar Código SMS",
                    fontSize = titleFontSize,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9D2449),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Ingresa el código de 4 dígitos que enviamos a tu número.",
                    textAlign = TextAlign.Center,
                    color = Color.Gray,
                    fontSize = if (isSmallScreen) 14.sp else 16.sp,
                    modifier = Modifier.padding(horizontal = if (isSmallScreen) 8.dp else 0.dp)
                )

                Spacer(modifier = Modifier.height(48.dp))

                OtpInputField(
                    otpValue = code,
                    onOtpChange = {
                        if (it.length <= 4 && it.all(Char::isDigit)) {
                            code = it
                        }
                    }
                )

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = "00:${"%02d".format(timeLeft)}",
                    fontSize = if (isSmallScreen) 16.sp else 18.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.weight(1f))

                if (visibility) {
                    Button(
                        onClick = {
                            timeLeft = 60
                            visibility = false
                            dataViewModel.dataForms(curp.toString(), telefono.toString(), contrasena.toString())
                            Log.e("FORM RESULT", dataViewModel.formsResult.value.toString())
                            if (dataViewModel.formsResult.value != null) {
                                if (dataViewModel.formsResult.value?.send_sms == "Envio Correcto") {
                                    navController.navigate("add_pin")
                                } else {
                                    Toast.makeText(context, "Algo salió mal.", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                Toast.makeText(context, "Algo salió mal.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF9D2449),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Reenviar Código")
                    }
                }

                Button(
                    onClick = {
                        if (codigo != null) {
                            if (codigo.trim() == code.trim()) {
                                navController.navigate("add_pin")
                            } else {
                                show_dialog = true
                            }
                        }
                    },
                    enabled = code.length == 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF9D2449),
                        contentColor = Color.White
                    )
                ) {
                    Text("Verificar")
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    if (show_dialog) {
        DialogPIN {
            show_dialog = false
        }
    }
}

@Composable
fun OtpInputField(
    otpValue: String,
    onOtpChange: (String) -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp

    // Calcular tamaño de las cajas según el ancho de pantalla
    val boxSize = when {
        screenWidth < 360.dp -> 60.dp  // Pantallas pequeñas
        screenWidth < 400.dp -> 68.dp  // Pantallas medianas pequeñas
        screenWidth < 600.dp -> 72.dp  // Pantallas medianas
        else -> 80.dp                   // Pantallas grandes/tablets
    }

    val spacing = when {
        screenWidth < 360.dp -> 8.dp
        screenWidth < 400.dp -> 10.dp
        else -> 12.dp
    }

    val fontSize = when {
        screenWidth < 360.dp -> 28.sp
        screenWidth < 400.dp -> 30.sp
        else -> 32.sp
    }

    Row(
        modifier = Modifier.fillMaxWidth(0.9f),
        horizontalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterHorizontally)
    ) {
        repeat(4) { index ->
            OtpDigitBox(
                digit = otpValue.getOrNull(index)?.toString() ?: "",
                isFocused = index == otpValue.length,
                onClick = {
                    focusRequester.requestFocus()
                    keyboardController?.show()
                },
                boxSize = boxSize,
                fontSize = fontSize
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

    // Auto-focus cuando se carga la pantalla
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
    boxSize: androidx.compose.ui.unit.Dp = 72.dp,
    fontSize: TextUnit = 32.sp
) {
    Box(
        modifier = Modifier
            .size(boxSize)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(
                width = if (isFocused) 3.dp else 1.dp,
                color = if (isFocused) Color(0xFF9D2449) else Color.LightGray,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = digit,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SmsVerificationScreenPreview() {
    SmsVerificationScreen(
        navController = rememberNavController(),
        "", "", "", ""
    )
}