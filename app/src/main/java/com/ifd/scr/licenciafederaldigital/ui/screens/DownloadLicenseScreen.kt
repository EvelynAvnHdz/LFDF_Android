package com.ifd.scr.licenciafederaldigital.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import mx.sct.licencia.R
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.navigation.BottomBar
import com.ifd.scr.licenciafederaldigital.util.UserPrefs
import com.ifd.scr.licenciafederaldigital.viewmodel.LicenseViewModel

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun PageNav(navController: NavHostController) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val isSmallScreen = screenWidth < 360.dp
    val isMediumScreen = screenWidth in 360.dp..600.dp

    // Tamaños de fuente adaptativos
    val titleFontSize = if (isSmallScreen) 20.sp else 24.sp
    val remarkFontSize = if (isSmallScreen) 18.sp else 22.sp
    val horizontalPadding = if (isSmallScreen) 12.dp else 16.dp
    val verticalSpacing = if (isSmallScreen) 16.dp else 24.dp

    val database: AppDatabase = AppDatabase.getDatabase(context)
    val licenseViewModel: LicenseViewModel = viewModel(
        factory = LicenseViewModel.LicenseViewModelFactory(database)
    )

    val activity = LocalContext.current as Activity

    // Observar ambas fuentes de datos
    val localLicenseWithMedia by licenseViewModel.localLicenseWithMedia.collectAsState()
    val localRemarks by licenseViewModel.localRemarks.collectAsState()

    // Obtener datos del DataStore (Prioridad Principal)
    val scannedLicense by UserPrefs.getLicenciaScan(context).collectAsState(initial = null)

    // Lógica de Prioridad: DataStore > Base de Datos local
    val nombreTitular = when {
        scannedLicense != null -> {
            "${scannedLicense?.nombre} ${scannedLicense?.apellidoPaterno} ${scannedLicense?.apellidoMaterno}"
        }
        localLicenseWithMedia?.license != null -> {
            val l = localLicenseWithMedia!!.license
            "${l.nombre} ${l.appellido_paterno} ${l.appellido_materno}"
        }
        else -> "No Disponible"
    }

    val nacionalidadTitular = scannedLicense?.nacionalidad
        ?: localLicenseWithMedia?.license?.nacionalidad
        ?: "No Disponible"

    val base64Imagen = scannedLicense?.media?.image?.base64
        ?: localLicenseWithMedia?.media?.find { it.name == "image" }?.value

    LaunchedEffect(Unit) {
        UserPrefs.clearUpdate(context)
        UserPrefs.setUpdate(context,"2")
        licenseViewModel.loadLocalLicense(userId = 1)
        licenseViewModel.loadLocalRemarks(licenseId = 1)
    }

    Scaffold(
        bottomBar = { BottomBar(navController) }
    ) { padding ->
        BackHandler {
            activity.finishAffinity()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // Fondo
            Image(
                painter = painterResource(R.drawable.bg_app),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 90.dp)
            ) {
                // Header Logo
                Spacer(modifier = Modifier.height(34.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.bg_forms),
                        contentDescription = null,
                        modifier = Modifier
                            .height(60.dp)
                            .fillMaxWidth(0.7f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Licencia Federal Digital",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding),
                    textAlign = TextAlign.Center,
                    fontSize = titleFontSize,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9D2449)
                )

                Text(
                    text = when {
                        scannedLicense?.transporte != null -> {
                            if (scannedLicense!!.transporte == 2) "De Conductor" else ""
                        }
                        localLicenseWithMedia?.license?.transporte != null -> {
                            if (localLicenseWithMedia!!.license.transporte == 2) "De Conductor" else ""
                        }
                        else -> ""
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding),
                    fontSize = 24.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9D2449)
                )

                Spacer(modifier = Modifier.height(verticalSpacing))

                // Foto y Nombre
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(0.45f).padding(end = 8.dp)) {
                        val profileImage = remember(base64Imagen) {
                            base64ToImageBitmapEPI(base64Imagen)
                        }

                        if (profileImage != null) {
                            Image(
                                bitmap = profileImage,
                                contentDescription = "Foto del titular",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(0.75f)
                                    .clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Image(
                                painter = painterResource(R.drawable.image_ic),
                                contentDescription = "Foto por defecto",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(0.75f)
                                    .clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.55f)
                            .padding(start = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = nombreTitular,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 24.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(verticalSpacing))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding)
                ) {
                    // Num Expediente
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = when {
                                scannedLicense != null -> "${scannedLicense?.numExpedienteMed}"
                                localLicenseWithMedia != null -> "${localLicenseWithMedia!!.license.num_expediente_med}"
                                else -> ""
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = remarkFontSize,
                            color = Color.Black,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        )
                        Text(
                            text = "No. Expediente",
                            color = Color(0xFF9D2449),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(30.dp))

                    // CURP
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = when {
                                scannedLicense != null -> "${scannedLicense?.curp}"
                                localLicenseWithMedia != null -> "${localLicenseWithMedia!!.license.curp}"
                                else -> ""
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = remarkFontSize,
                            color = Color.Black,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        )
                        Text(
                            text = "CURP",
                            color = Color(0xFF9D2449),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(30.dp))

                    // Nacionalidad
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            nacionalidadTitular,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Nacionalidad",
                            color = Color(0xFF9D2449),
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(30.dp))

                    Text(
                        "Observaciones",
                        color = Color(0xFF9D2449),
                        fontSize = 16.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(30.dp))

                    // Observaciones: DataStore primero, luego BD local
                    if (scannedLicense?.observaciones != null) {
                        val obs = scannedLicense!!.observaciones
                        ObservationRow("LENTES", obs.LENTES ?: "NO", remarkFontSize)
                        ObservationRow("DIABETES", obs.DIABETES ?: "NO", remarkFontSize)
                        ObservationRow("HIPERTENSIÓN", obs.HIPERTENSION ?: "NO", remarkFontSize)
                    } else if (!localRemarks.isNullOrEmpty()) {
                        localRemarks?.forEach { remark ->
                            ObservationRow(remark.name ?: "", remark.value ?: "", remarkFontSize)
                        }
                    }

                    Spacer(modifier = Modifier.height(120.dp))
                }
            }
        }
    }
}

@Composable
fun ObservationRow(label: String, value: String, fontSize: androidx.compose.ui.unit.TextUnit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            label,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize
        )
        Text(
            value,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize
        )
    }
}

fun base64ToImageBitmapEPI(base64: String?): ImageBitmap? {
    if (base64.isNullOrEmpty()) return null
    return try {
        val cleanBase64 = base64.substringAfter(",")
        val imageBytes = Base64.decode(cleanBase64, Base64.DEFAULT)
        val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
        bitmap?.asImageBitmap()
    } catch (e: Exception) {
        null
    }
}