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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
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
    contrasena: String?) {
    var code by remember { mutableStateOf("") }
    var timeLeft by remember { mutableStateOf(60) }
    var visibility by remember { mutableStateOf(false) }
    var show_dialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val dataViewModel: DataViewModel = viewModel()

    Log.e("Codigo recibido: ", "$codigo")
    LaunchedEffect(timeLeft) {
        if (timeLeft > 0) {
            delay(1000L)
            timeLeft--
        }else{
            visibility = true
        }
    }
    Scaffold{ paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.bg_app),
                contentDescription = "Background",
                modifier = Modifier
                    .fillMaxSize(),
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
                    .padding(top = paddingValues.calculateTopPadding() + 80.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Spacer(modifier = Modifier.height(40.dp))

                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(64.dp))

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Verificar Código SMS",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9D2449)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Ingresa el código de 4 dígitos que enviamos a tu número.",
                    textAlign = TextAlign.Center,
                    color = Color.Gray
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


                Text(text = "00:${"%02d".format(timeLeft)}")

                Spacer(modifier = Modifier.weight(1f))

                if(visibility){
                    Button(
                        onClick = {
                            //Enviamos peticion con los campos necesarios
                            timeLeft = 60
                            dataViewModel.dataForms(curp.toString(), telefono.toString(), contrasena.toString())
                            Log.e("FORM RESULT", dataViewModel.formsResult.value.toString())
                            if(dataViewModel.formsResult.value != null){
                                if(dataViewModel.formsResult.value?.send_sms == "Envio Correcto"){
                                    navController.navigate("add_pin")
                                }else{
                                    Toast.makeText(context, "Algo salio mal.", Toast.LENGTH_SHORT).show()

                                }
                            }else{
                                Toast.makeText(context, "Algo salio mal.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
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
                        if(codigo != null){
                            if(codigo.trim() == code.trim()){
                                navController.navigate("add_pin")
                            }else{
                                //Mostrar dialog, revisar SMS
                                show_dialog = true
                                Toast.makeText(context, "Código incorrecto.", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    enabled = code.length == 4,
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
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

    if(show_dialog){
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

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
    ) {
        repeat(4) { index ->
            OtpDigitBox(
                digit = otpValue.getOrNull(index)?.toString() ?: "",
                isFocused = index == otpValue.length,
                onClick = {
                    focusRequester.requestFocus()
                    keyboardController?.show()
                }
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
            keyboardType = KeyboardType.Number
        )
    )
}


@Composable
fun OtpDigitBox(
    digit: String,
    isFocused: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(72.dp)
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
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SmsVerificationScreenPreview() {
    SmsVerificationScreen(navController = rememberNavController(),
        "","","","")
}
