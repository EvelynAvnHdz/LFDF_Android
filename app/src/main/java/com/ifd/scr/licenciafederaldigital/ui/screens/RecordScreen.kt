package com.ifd.scr.licenciafederaldigital.ui.screens


import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Help
import androidx.compose.material3.*
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.ifd.scr.licenciafederaldigital.R


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpedienteScreen(navController: NavHostController) {
    var expedienteNumber by remember { mutableStateOf("") }
    val isButtonEnabled = expedienteNumber.isNotEmpty()

    Scaffold() { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.bg_app),
                contentDescription = "Background",
                modifier = Modifier
                    .fillMaxSize(),
                alpha = 0.7F,
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = padding.calculateTopPadding() + 80.dp)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(painter = painterResource(id = R.drawable.bg_forms), contentDescription = "")
                Spacer(modifier = Modifier.height(40.dp))
                Text(
                    text = "Ingresa tu Número de",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = Color(0xFF9D2449)
                )
                Text(
                    text = "Expediente Médico",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = Color(0xFF9D2449)

                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Este número se encuentra en la parte superior derecha de tu constancia de aptitud psicofísica vigente.",
                    fontSize = 15.sp,
                    color = Color(0xFF6B7280),
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(40.dp))

                Text(
                    text = "Número de Expediente",
                    fontSize = 15.sp,
                    color = Color(0xFF1F2937),
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(8.dp))


                OutlinedTextField(
                    value = expedienteNumber,
                    onValueChange = { expedienteNumber = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "000000",
                            color = Color(0xFFD1D5DB)
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = {

                        }) {

                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        errorContainerColor = Color.White,
                        focusedBorderColor = colorResource(id = R.color.main_color),
                        unfocusedBorderColor = Color.LightGray,
                        errorBorderColor = Color.Red,
                        cursorColor = colorResource(id = R.color.main_color)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,

                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Help,
                        contentDescription = null,
                        tint = Color(0xFF9D2449),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(
                        onClick = {

                        },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = "¿No encuentras tu número?",
                            color = Color(0xFF9D2449),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        //license_preview
                        Log.e("Expediente", "Número de Expediente: $expedienteNumber")
                        //navController.navigate("license_preview")
                        navController.navigate("license_preview/$expedienteNumber")
                    },
                    modifier = Modifier
                        .fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF9D2449),
                        contentColor = Color.White
                    ),
                    enabled = isButtonEnabled
                ) {
                    Text(
                        text = "Siguiente",
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }

    }
}

@Composable
@Preview(showBackground = true)
fun ExpedienteScreenPreview() {
    ExpedienteScreen(rememberNavController())
}

