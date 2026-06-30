package com.ifd.scr.licenciafederaldigital.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.ui.dialogs.DialogTerminosCondiciones
import com.ifd.scr.licenciafederaldigital.ui.dialogs.MaxAttemptsDialog
import com.ifd.scr.licenciafederaldigital.ui.theme.patria
import com.ifd.scr.licenciafederaldigital.util.Constants
import com.ifd.scr.licenciafederaldigital.util.NetworkUtils
import com.ifd.scr.licenciafederaldigital.util.UserPrefs
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.getIntentos
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.verificarBloqueo
import com.ifd.scr.licenciafederaldigital.viewmodel.DataViewModel
import mx.sct.licencia.ferroviaria.R

@Composable
fun HomeScreen(navController: NavController) {

    // ─── Paleta importada desde colors.xml ─────────────
    val burgundy = colorResource(id = R.color.gobmx_burgundy)
    val gold     = colorResource(id = R.color.gobmx_gold)
    val green    = colorResource(id = R.color.gobmx_green)
    val black    = colorResource(id = R.color.gobmx_black)

    val appContext = LocalContext.current.applicationContext
    var showDialog by remember { mutableStateOf(false) }
    var itemAdd    by remember { mutableStateOf(false) }
    val context    = LocalContext.current

    // CAMBIO: initial = null en lugar de false
    // para no mostrar el diálogo antes de que DataStore cargue el valor real
    val termsAccepted by UserPrefs.isTermsAccepted(appContext).collectAsState(initial = null)

    val data: DataViewModel = viewModel()
    val error by data.error.collectAsState()

    val hasInternet by remember { mutableStateOf(NetworkUtils.isNetworkAvailable(context)) }

    var enableButton by remember { mutableStateOf(false) }

    LaunchedEffect(error) {
        if (error.isNotEmpty()) {
            showDialog = false
            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(Unit) {
        verificarBloqueo(context)
        val intentosActuales = getIntentos(context)

        if (intentosActuales >= 4) {
            itemAdd = true
        } else {
            enableButton = true
        }

        UserPrefs.clearLicenciaScan(context)
    }

    // ── Redirección si el usuario ya tiene PIN ──────────────
    LaunchedEffect(Unit) {
        val db = AppDatabase.getDatabase(appContext)
        val pin = db.userDao().pinDao()?.pin
        if (pin != null) {
            navController.navigate("login_pin") {
                popUpTo("home") { inclusive = true }
            }
        }
    }

    LaunchedEffect(termsAccepted) {
        if (termsAccepted != null) {
            showDialog = termsAccepted == false && hasInternet
        }
    }

    Scaffold(
        bottomBar = { FooterWithFab(navController) }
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

            // 🔹 OVERLAY MUY BLANCO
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

                Spacer(modifier = Modifier.height(32.dp))

                // 🔹 LOGO SUPERIOR — tamaño grande original
                Image(
                    painter = painterResource(id = R.drawable.headerimage),
                    contentDescription = "Logo",
                    modifier = Modifier.fillMaxWidth(0.8f)
                )

                Spacer(modifier = Modifier.height(36.dp))

                // 🔹 TÍTULO H1 — CENTRADO
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(id = R.string.title_home_dos),
                        textAlign = TextAlign.Center,
                        fontFamily = patria,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        color = burgundy,
                        lineHeight = 36.sp,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Línea decorativa institucional dorada — centrada
                    Box(
                        modifier = Modifier
                            .width(60.dp)
                            .height(4.dp)
                            .background(gold)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Subtítulo descriptivo — centrado
                    Text(
                        text = stringResource(id = R.string.subtitle_home_screen),
                        fontSize = 14.sp,
                        color = black,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // 🔹 Empujamos hacia el centro/abajo con un peso menor arriba
                Spacer(modifier = Modifier.height(25.dp))

                // 🔹 LOGO CENTRAL — con esquinas redondeadas
                Image(
                    painter = painterResource(id = R.drawable.logo_aplicacion),
                    contentDescription = "Logo de la aplicación",
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(24.dp)),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 🔹 BOTÓN PRINCIPAL — verde institucional
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    onClick = { navController.navigate("download_license") },
                    enabled = enableButton,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor         = green,
                        contentColor           = Color.White,
                        disabledContainerColor = green.copy(alpha = 0.5f),
                        disabledContentColor   = Color.White.copy(alpha = 0.6f)
                    )
                ) {
                    Text(
                        text = stringResource(id = R.string.button_download_license),
                        fontFamily = patria,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // 🔹 Espacio menor abajo del botón para que quede más arriba
                Spacer(modifier = Modifier.weight(0.15f))
            }
        }
    }

    if (showDialog) {
        DialogTerminosCondiciones(
            onAccept = {},
            onReject = {}
        )
    }

    if (itemAdd) {
        MaxAttemptsDialog()
    }
}

@Composable
fun FooterWithFab(navController: NavController) {

    val context = LocalContext.current
    val gold    = colorResource(id = R.color.gobmx_gold)
    val black   = colorResource(id = R.color.gobmx_black)
    val gray    = colorResource(id = R.color.gobmx_gray)

    Column {

        // Cintillo dorado superior — sello institucional
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(gold)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .background(black)
                .padding(vertical = 12.dp)
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.Center
            ) {

                // 🔹 IMAGEN DEL FOOTER MÁS PEQUEÑA
                Image(
                    painter = painterResource(id = R.drawable.footer),
                    contentDescription = "Footer",
                    modifier = Modifier
                        .fillMaxWidth(0.45f)
                        .align(Alignment.Center)
                )

                FloatingActionButton(
                    onClick = { navController.navigate("scan_qr") },
                    modifier = Modifier.align(Alignment.CenterEnd),
                    containerColor = Color.White,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.codigoqr),
                        contentDescription = stringResource(id = R.string.button_scan_qr),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth()) {

                Text(
                    text = stringResource(id = R.string.title_terms_and_conditions),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(Constants.TERMS_URL)
                            )
                            context.startActivity(intent)
                        },
                    textAlign = TextAlign.Center,
                    color = Color.White,
                    fontSize = 12.sp
                )

                Text(
                    text = "${stringResource(id = R.string.version_show)}: 1.0",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    color = gray,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeContent() {
    HomeScreen(navController = rememberNavController())
}