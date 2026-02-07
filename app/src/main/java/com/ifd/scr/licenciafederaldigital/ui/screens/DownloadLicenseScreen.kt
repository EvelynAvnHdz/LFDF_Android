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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.ifd.scr.licenciafederaldigital.R
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.navigation.BottomBar
import com.ifd.scr.licenciafederaldigital.viewmodel.DataViewModel
import com.ifd.scr.licenciafederaldigital.viewmodel.LicenseViewModel

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun PageNav(navController: NavHostController) {

    val context = LocalContext.current
    val database: AppDatabase = AppDatabase.getDatabase(context)
    val dataViewModel: DataViewModel = viewModel()
    val licenseData by dataViewModel.licenceResult.collectAsState()

    // Agregar LicenseViewModel
    val licenseViewModel: LicenseViewModel = viewModel(
        factory = LicenseViewModel.LicenseViewModelFactory(database)
    )

    // Observar datos locales
    val localLicenseWithMedia by licenseViewModel.localLicenseWithMedia.collectAsState()
    val localRemarks by licenseViewModel.localRemarks.collectAsState()

    val localLicense = localLicenseWithMedia?.license
    val localMediaList = localLicenseWithMedia?.media

    // Obtener imagen y firma de media
    val imageMedia = localMediaList?.find { it.name == "image" }
    val firmaMedia = localMediaList?.find { it.name == "firma" }

    // Cargar datos locales
    LaunchedEffect(Unit) {
        licenseViewModel.loadLocalLicense(userId = 1)
        licenseViewModel.loadLocalRemarks(licenseId = 1)
    }

    Log.e("DATA ALL: ", licenseData.toString())

    Scaffold(
        bottomBar = { BottomBar(navController) }
    ) { padding ->

        Box(modifier = Modifier.fillMaxSize()) {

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
                    .padding(top = padding.calculateTopPadding())
            ) {

                // LOGO
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.bg_forms),
                        contentDescription = null,
                        modifier = Modifier.size(width = 280.dp, height = 60.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    "Licencia Federal Digital",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9D2449)
                )

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // Mostrar imagen desde base de datos
                    val imageBase64 = imageMedia?.value
                    val profileImage = remember(imageBase64) {
                        base64ToImageBitmap(imageBase64)
                    }

                    if (profileImage != null) {
                        Image(
                            bitmap = profileImage,
                            contentDescription = "Foto del titular",
                            modifier = Modifier
                                .size(width = 170.dp, height = 220.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Image(
                            painter = painterResource(R.drawable.usuario_dummie),
                            contentDescription = null,
                            modifier = Modifier
                                .size(width = 170.dp, height = 220.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Mostrar tipo de licencia desde base de datos
                        Text(
                            text = localLicense?.tipo_licencia ?: "No Disponible",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = localLicense?.tipo_licencia_articulo ?: "No Disponible",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Tipo Licencia", color = Color(0xFF9D2449))
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Mostrar observaciones/remarks desde base de datos
                localRemarks?.forEach { remark ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            remark.name ?: "",
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )
                        Text(
                            remark.value ?: "",
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }

                Spacer(modifier = Modifier.height(78.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        localLicense?.fin_vigencia ?: "No disponible",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Fecha de último exámen.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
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
