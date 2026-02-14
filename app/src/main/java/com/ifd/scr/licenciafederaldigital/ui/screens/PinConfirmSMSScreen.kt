package com.example.licenciaferroviaria

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.estaBloqueado
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.getIntentos
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.resetIntentos
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.setIntentos
import mx.sct.licencia.R
import com.ifd.scr.licenciafederaldigital.viewmodel.DataViewModel
import kotlinx.coroutines.launch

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
    var codeResend by remember { mutableStateOf("") }
    var intentos by remember { mutableStateOf(0) }
    var timeLeft by remember { mutableStateOf(150) }
    var visibility by remember { mutableStateOf(false) }
    var show_dialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val dataViewModel: DataViewModel = viewModel()
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp

    val scope = rememberCoroutineScope()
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

    BackHandler(enabled = true) {

    }

    val formsResult = dataViewModel.formsResult.value

    LaunchedEffect(formsResult) {
        formsResult?.let {

            if (it.send_sms == "Envio Correcto") {
                Toast.makeText(context, "Código reenviado", Toast.LENGTH_SHORT).show()

                // ✅ AQUI GUARDAS EL NUEVO CODIGO
                codeResend = it.codigo ?: ""  // usa el campo real que te mande el backend
                Log.e("SEND",codeResend)
            } else {
                Toast.makeText(context, "Error al reenviar", Toast.LENGTH_SHORT).show()
            }
        }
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
        Box(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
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
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9D2449),
                    textAlign = TextAlign.Center,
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
                    text = "${"%02d".format(timeLeft / 60)}:${"%02d".format(timeLeft % 60)}",
                    fontSize = if (isSmallScreen) 16.sp else 18.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.weight(1f))
                /*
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
                                    //Toast.makeText(context, "Algo salió mal 1.", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                //Toast.makeText(context, "Algo salió mal 2.", Toast.LENGTH_SHORT).show()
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
                        Text("Reenviar Código", fontSize = 24.sp)
                    }
                }
                */

                val formsResult = dataViewModel.formsResult.value

                if (visibility) {
                    Button(
                        onClick = {

                            scope.launch {

                                if (estaBloqueado(context)) {
                                    Toast.makeText(
                                        context,
                                        "Has alcanzado el límite. Intenta en 24 horas.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                    return@launch
                                }

                                val intentosActuales = getIntentos(context) + 1
                                setIntentos(context, intentosActuales)
                                Log.e("INTENTOS ACTUALES", intentosActuales.toString())

                                if (intentosActuales >= 4) {
                                    Toast.makeText(
                                        context,
                                        "Has alcanzado el límite de intentos. Espera 24 horas para volver a intentarlo.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } else {
                                    timeLeft = 150
                                    visibility = false
                                    dataViewModel.dataForms(
                                        curp.toString(),
                                        telefono.toString(),
                                        contrasena.toString()
                                    )
                                }
                            }
                        }
                        ,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF9D2449),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Reenviar Código", fontSize = 24.sp)
                    }
                }

                LaunchedEffect(formsResult) {
                    formsResult?.let {
                        if (it.send_sms == "Envio Correcto") {
                            Toast.makeText(context, "Código reenviado", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Error al reenviar", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                Button(
                    onClick = {
                        Log.e("DATA NEW CODE", codeResend)
                        if (codigo != null) {
                            if (codigo.trim() == code.trim()) {
                                navController.navigate("add_pin")
                                scope.launch {
                                    resetIntentos(context)
                                }


                            } else if(codeResend.trim() == code.trim()) {
                                navController.navigate("add_pin")
                                scope.launch {
                                    resetIntentos(context)
                                }



                            }else{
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
                    Text("Verificar",fontSize = 24.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))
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

    // 🎯 Usando BoxWithConstraints para obtener el ancho real disponible
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        val availableWidth = maxWidth

        // 📐 Cálculo inteligente basado en el ancho disponible
        // Formula: ancho_disponible = (4 * boxSize) + (3 * spacing) + margen
        val totalSpacing = 3
        val spacingRatio = 0.03f // 3% del ancho para cada espacio
        val spacingValue = (availableWidth.value * spacingRatio).coerceIn(6f, 16f)
        val spacing = spacingValue.dp

        // Calcular el tamaño de caja óptimo
        val totalSpacingWidth = spacing * totalSpacing
        val boxSizeValue = ((availableWidth.value - totalSpacingWidth.value) / 4).coerceIn(50f, 95f)
        val boxSize = boxSizeValue.dp

        // 🔤 Ajustar fontSize proporcionalmente al tamaño de la caja
        val fontSizeValue = (boxSizeValue * 0.42f).coerceIn(22f, 38f)
        val fontSize = fontSizeValue.sp

        // 🎨 Radio de esquinas proporcional
        val cornerRadiusValue = (boxSizeValue * 0.2f).coerceIn(8f, 18f)
        val cornerRadius = cornerRadiusValue.dp

        Row(
            modifier = Modifier.fillMaxWidth(),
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
                    fontSize = fontSize,
                    cornerRadius = cornerRadius
                )
            }
        }
    }

    // TextField invisible para capturar el input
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
    fontSize: TextUnit = 32.sp,
    cornerRadius: androidx.compose.ui.unit.Dp = 16.dp
) {
    // 🎯 Calcular grosor del borde proporcionalmente
    val borderWidthValue = if (isFocused) {
        (boxSize.value * 0.04f).coerceIn(2f, 4f)
    } else {
        (boxSize.value * 0.015f).coerceIn(1f, 2f)
    }
    val borderWidth = borderWidthValue.dp

    Box(
        modifier = Modifier
            .size(boxSize)
            .clip(RoundedCornerShape(cornerRadius))
            .background(Color.White)
            .border(
                width = borderWidth,
                color = if (isFocused) Color(0xFF9D2449) else Color.LightGray,
                shape = RoundedCornerShape(cornerRadius)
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
        "", "", "", ""
    )
}