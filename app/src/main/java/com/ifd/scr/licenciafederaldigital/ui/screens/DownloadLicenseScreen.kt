package com.ifd.scr.licenciafederaldigital.ui.screens

import android.annotation.SuppressLint
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import mx.sct.licencia.R
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.navigation.BottomBar
import com.ifd.scr.licenciafederaldigital.viewmodel.DataViewModel
import com.ifd.scr.licenciafederaldigital.viewmodel.LicenseViewModel

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun PageNav(navController: NavHostController) {

    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp

    // Configuración responsive
    val isSmallScreen = screenWidth < 360.dp
    val isMediumScreen = screenWidth in 360.dp..600.dp
    val isLargeScreen = screenWidth > 600.dp

    // Tamaños de fuente adaptativos
    val titleFontSize = when {
        isSmallScreen -> 20.sp
        isMediumScreen -> 24.sp
        else -> 28.sp
    }

    val typeFontSize = when {
        isSmallScreen -> 10.sp
        isMediumScreen -> 12.sp
        else -> 14.sp
    }

    val remarkFontSize = when {
        isSmallScreen -> 18.sp
        isMediumScreen -> 22.sp
        else -> 24.sp
    }

    val dateFontSize = when {
        isSmallScreen -> 20.sp
        isMediumScreen -> 24.sp
        else -> 26.sp
    }

    val labelFontSize = when {
        isSmallScreen -> 10.sp
        isMediumScreen -> 12.sp
        else -> 14.sp
    }

    val horizontalPadding = when {
        isSmallScreen -> 12.dp
        isMediumScreen -> 16.dp
        else -> 20.dp
    }

    val verticalSpacing = when {
        isSmallScreen -> 16.dp
        isMediumScreen -> 24.dp
        else -> 32.dp
    }

    val database: AppDatabase = AppDatabase.getDatabase(context)

    val dataViewModel: DataViewModel = viewModel()
    val licenseViewModel: LicenseViewModel = viewModel(
        factory = LicenseViewModel.LicenseViewModelFactory(database)
    )

    val localLicenseWithMedia by licenseViewModel.localLicenseWithMedia.collectAsState()
    val localRemarks by licenseViewModel.localRemarks.collectAsState()

    val localLicense = localLicenseWithMedia?.license
    val localMediaList = localLicenseWithMedia?.media
    val imageMedia = localMediaList?.find { it.name == "image" }

    LaunchedEffect(Unit) {
        licenseViewModel.loadLocalLicense(userId = 1)
        licenseViewModel.loadLocalRemarks(licenseId = 1)
    }

    Scaffold(
        bottomBar = { BottomBar(navController) }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            Image(
                painter = painterResource(R.drawable.bg_app),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.9f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        bottom = if (isSmallScreen) 80.dp else 90.dp
                    )
            ) {

                // Logo header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.bg_forms),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(60.dp)
                    )
                }

                Spacer(modifier = Modifier.height(if (isSmallScreen) 16.dp else 24.dp))

                // Título principal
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

                Spacer(modifier = Modifier.height(verticalSpacing))

                // Sección de foto y tipo de licencia
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // Foto del titular
                    Box(
                        modifier = Modifier
                            .weight(0.45f)
                            .padding(end = 8.dp)
                    ) {
                        val imageBase64 = imageMedia?.value
                        val profileImage = remember(imageBase64) {
                            base64ToImageBitmapEPI(imageBase64)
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
                                contentDescription = "Foto del titular",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(0.75f)
                                    .clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    // Tipo de licencia
                    Column(
                        modifier = Modifier
                            .weight(0.55f)
                            .padding(start = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = localLicense?.tipo_licencia ?: "No Disponible",
                            fontWeight = FontWeight.Bold,
                            fontSize = typeFontSize,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = localLicense?.tipo_licencia_articulo ?: "No Disponible",
                            fontWeight = FontWeight.Bold,
                            fontSize = typeFontSize,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Tipo Licencia",
                            color = Color(0xFF9D2449),
                            fontSize = labelFontSize,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(verticalSpacing))

                // Observaciones/Remarks
                if (!localRemarks.isNullOrEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPadding)
                    ) {
                        localRemarks?.forEach { remark ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = remark.name ?: "",
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = remarkFontSize,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = remark.value ?: "",
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = remarkFontSize,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(if (isSmallScreen) 16.dp else 24.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(if (isSmallScreen) 40.dp else 78.dp))

                // Fecha de último examen
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = localLicense?.fin_vigencia ?: "No disponible",
                        fontSize = dateFontSize,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Fecha de último examen.",
                        fontSize = labelFontSize,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Leyenda en la parte inferior (si la necesitas)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(
                        bottom = if (isSmallScreen) 8.dp else 16.dp,
                        start = horizontalPadding,
                        end = horizontalPadding
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                /*Text(
                    modifier = Modifier.padding(8.dp),
                    text = localLicense?.leyenda ?: "No disponible",
                    fontSize = labelFontSize,
                    textAlign = TextAlign.Center
                )*/
            }
        }
    }
}


fun base64ToImageBitmapEPI(base64: String?): ImageBitmap? {
    if (base64.isNullOrEmpty()) {
        return null
    }

    return try {
        val cleanBase64 = base64
            .replace("data:image/jpeg;base64,", "")
            .replace("data:image/jpg;base64,", "")
            .replace("data:image/png;base64,", "")
            .replace("\n", "")
            .replace("\r", "")
            .replace(" ", "")
            .trim()

        val imageBytes = Base64.decode(cleanBase64, Base64.DEFAULT)
        val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
        bitmap?.asImageBitmap()
    } catch (e: Exception) {
        Log.e("Base64ToImageBitmap", "Error decoding: ${e.message}", e)
        null
    }
}


@Preview(showBackground = true)
@Composable
fun PagePreview() {
    PageNav(navController = rememberNavController())
}