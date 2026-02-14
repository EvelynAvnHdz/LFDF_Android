package com.ifd.scr.licenciafederaldigital.ui.screens

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.TextUnit
import com.ifd.scr.licenciafederaldigital.util.UserPrefs
import kotlinx.coroutines.launch
import mx.sct.licencia.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmPin(navController: NavController, confirmPIN: String?) {

    var pinConfirm by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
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
        isMediumScreen -> 24.dp
        else -> 32.dp
    }

    Scaffold() { paddingValues ->
        BackHandler(enabled = true) {
            // 👈 no hacer nada = bloquear botón atrás
        }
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
                    "Confirmar PIN",
                    fontSize = titleFontSize,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9D2449)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Ingresa el PIN que has creado anteriormente para confirmarlo.",
                    textAlign = TextAlign.Center,
                    color = Color.Gray,
                    fontSize = if (isSmallScreen) 14.sp else 16.sp
                )

                Spacer(modifier = Modifier.height(48.dp))

                OtpInputFieldPIN(
                    otpValue = pinConfirm,
                    onOtpChange = {
                        if (it.length <= 4 && it.all(Char::isDigit)) {
                            pinConfirm = it
                        }
                    },
                    focusRequester = focusRequester
                )

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        Log.e("ConfirmPin", "PIN: $pinConfirm , ConfirmPIN: $confirmPIN")
                        if(confirmPIN == pinConfirm){
                            Toast.makeText(context, "PIN Creado con éxito", Toast.LENGTH_SHORT).show()
                            scope.launch {
                                UserPrefs.setPIN(context, pinConfirm)
                            }
                            navController.navigate("expediente_screen")
                        }else{
                            Toast.makeText(context, "Revise PIN", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = pinConfirm.length == 4,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF9D2449),
                        contentColor = Color.White
                    )
                ) {
                    Text("Confirmar", fontSize = 24.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}

@Composable
fun OtpInputFieldPIN(
    otpValue: String,
    onOtpChange: (String) -> Unit,
    focusRequester: FocusRequester
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    // 🎯 Usando BoxWithConstraints para obtener el ancho real disponible
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                focusRequester.requestFocus()
                keyboardController?.show()
            }
    ) {
        val availableWidth = maxWidth

        // 📐 Cálculo inteligente basado en el ancho disponible
        // Restar padding horizontal (32dp total: 16dp cada lado)
        val effectiveWidth = availableWidth - 32.dp

        val totalSpacing = 3
        val spacingRatio = 0.03f // 3% del ancho para cada espacio
        val spacingValue = (effectiveWidth.value * spacingRatio).coerceIn(6f, 16f)
        val spacing = spacingValue.dp

        // Calcular el tamaño de caja óptimo
        val totalSpacingWidth = spacing.value * totalSpacing
        val boxSizeValue = ((effectiveWidth.value - totalSpacingWidth) / 4).coerceIn(50f, 95f)
        val boxSize = boxSizeValue.dp

        // 🔤 Ajustar fontSize proporcionalmente al tamaño de la caja
        val fontSizeValue = (boxSizeValue * 0.42f).coerceIn(22f, 38f)
        val fontSize = fontSizeValue.sp

        // 🎨 Radio de esquinas proporcional
        val cornerRadiusValue = (boxSizeValue * 0.2f).coerceIn(8f, 18f)
        val cornerRadius = cornerRadiusValue.dp

        Box(
            contentAlignment = Alignment.Center
        ) {
            // TextField invisible para capturar el input
            TextField(
                value = otpValue,
                onValueChange = onOtpChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .alpha(0f),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        keyboardController?.hide()
                    }
                ),
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            // Cajas OTP visibles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterHorizontally)
            ) {
                repeat(4) { index ->
                    OtpDigitBoxPIN(
                        digit = otpValue.getOrNull(index)?.toString() ?: "",
                        isFocused = index == otpValue.length,
                        boxSize = boxSize,
                        fontSize = fontSize,
                        cornerRadius = cornerRadius
                    )
                }
            }
        }
    }
}

@Composable
fun OtpDigitBoxPIN(
    digit: String,
    isFocused: Boolean,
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
            ),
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

@Composable
@Preview(showBackground = true)
fun ConfirmPinPreview() {
    ConfirmPin(navController = rememberNavController(),"")
}