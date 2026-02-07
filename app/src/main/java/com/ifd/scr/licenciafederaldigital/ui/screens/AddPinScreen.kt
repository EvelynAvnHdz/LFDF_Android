package com.ifd.scr.licenciafederaldigital.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ifd.scr.licenciafederaldigital.R
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.data.database.entity.UserEntity
import com.ifd.scr.licenciafederaldigital.viewmodel.AddPinViewModelFactory
import com.ifd.scr.licenciafederaldigital.viewmodel.PinViewModel
import kotlin.String

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPin(navController: NavController, database: AppDatabase) {

    var pin by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    var viewModel: PinViewModel = viewModel(
        factory = AddPinViewModelFactory(database)
    )

    LaunchedEffect(Unit) {
        viewModel.insertInitialUser(
            UserEntity(
            name = "LUIS",
            lastName1 = "AGUILAR SANDOVAL",
            lastName2 =  "U T I C PRUEBAS",
            curp = "AUSL020130MMCNLT04",
            phone = "2482671184",
            email =  "kevin@email.com",
            password = "12345678",
            pin = "1234"
        ))
    }




    Scaffold(

    ) { paddingValues ->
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
                    .padding(top = paddingValues.calculateTopPadding() + 80.dp)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Spacer(modifier = Modifier.height(40.dp))

                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(64.dp))

                Spacer(modifier = Modifier.height(24.dp))

                Text("Asignar PIN", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9D2449))

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Crea un PIN de 4 dígitos para proteger tu licencia digital.",
                    textAlign = TextAlign.Center,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(48.dp))

                OtpInputField(
                    otpValue = pin,
                    onOtpChange = {
                        if (it.length <= 4 && it.all(Char::isDigit)) {
                            pin = it
                        }
                    },
                    focusRequester = focusRequester
                )

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        navController.navigate("confirm_pin/$pin")
                              },
                    enabled = pin.length == 4,
                    modifier = Modifier.fillMaxWidth(),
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
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}

@Composable
fun OtpInputField(
    otpValue: String,
    onOtpChange: (String) -> Unit,
    focusRequester: FocusRequester
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                focusRequester.requestFocus()
            },
        contentAlignment = Alignment.Center
    ) {

        TextField(
            value = otpValue,
            onValueChange = onOtpChange,
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .alpha(0f), 
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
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

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            repeat(4) { index ->
                OtpDigitBox(
                    digit = otpValue.getOrNull(index)?.toString() ?: "",
                    isFocused = index == otpValue.length
                )
            }
        }
    }
}



@Composable
fun OtpDigitBox(
    digit: String,
    isFocused: Boolean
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
            ),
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
fun AddPinPreview() {

}
