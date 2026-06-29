package com.ifd.scr.licenciafederaldigital.ui.screens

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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.ui.theme.patria
import mx.sct.licencia.ferroviaria.R
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext

@Composable
fun AddPin(
    navController: NavController,
    database: AppDatabase? = null
) {

    // 🎨 PALETA GOB.MX
    val burgundy = colorResource(id = R.color.gobmx_burgundy)
    val gold     = colorResource(id = R.color.gobmx_gold)
    val black    = colorResource(id = R.color.gobmx_black)
    val green    = colorResource(id = R.color.gobmx_green)

    var pin by remember { mutableStateOf("") }

    BackHandler(enabled = true) {}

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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        Icons.Default.Lock,
                        contentDescription = null,
                        tint = burgundy,
                        modifier = Modifier.size(42.dp)
                    )

                    Spacer(modifier = Modifier.width(15.dp))

                    Text(
                        text = "Asignar PIN",
                        textAlign = TextAlign.Center,
                        fontFamily = patria,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        color = burgundy,
                        lineHeight = 36.sp
                    )
                }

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
                    text = "Crea un PIN de 4 dígitos para proteger tu licencia digital.",
                    textAlign = TextAlign.Center,
                    color = black.copy(alpha = 0.75f),
                    fontSize = 16.sp,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Este PIN será solicitado para acceder a tu licencia.",
                    textAlign = TextAlign.Center,
                    color = black.copy(alpha = 0.65f),
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 🔹 OTP / PIN
                PinInputField(
                    otpValue = pin,
                    burgundy = burgundy,
                    onOtpChange = {
                        if (it.length <= 4 && it.all(Char::isDigit)) {
                            pin = it
                        }
                    }
                )

                Spacer(modifier = Modifier.height(28.dp))

                // 🔹 Botón principal
                Button(
                    onClick = {
                        navController.navigate("confirm_pin/$pin")
                    },
                    enabled = pin.length == 4,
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

                    Text(
                        text = "Continuar",
                        fontFamily = patria,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.weight(0.5f))
            }
        }
    }
}

@Composable
fun PinInputField(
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

            PinDigitBox(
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
            keyboardType = KeyboardType.NumberPassword,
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
fun PinDigitBox(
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
fun AddPinPreview() {
    //AddPin( navController = rememberNavController(),database = null)
    AddPin(navController = rememberNavController(), database = AppDatabase.getDatabase(LocalContext.current))
}