package mx.sct.licencia

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import mx.sct.licencia.R
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.navigation.BottomBar
import com.ifd.scr.licenciafederaldigital.util.UserPrefs
import com.ifd.scr.licenciafederaldigital.viewmodel.LicenseViewModel
import kotlinx.coroutines.flow.first

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TerminosScreen(
    navController: NavHostController
) {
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

    val subtitleFontSize = when {
        isSmallScreen -> 18.sp
        isMediumScreen -> 22.sp
        else -> 26.sp
    }

    val dataFontSize = when {
        isSmallScreen -> 18.sp
        isMediumScreen -> 22.sp
        else -> 24.sp
    }

    val labelFontSize = when {
        isSmallScreen -> 14.sp
        isMediumScreen -> 16.sp
        else -> 18.sp
    }

    val horizontalPadding = when {
        isSmallScreen -> 8.dp
        isMediumScreen -> 12.dp
        else -> 16.dp
    }

    val verticalSpacing = when {
        isSmallScreen -> 16.dp
        isMediumScreen -> 24.dp
        else -> 30.dp
    }

    val database: AppDatabase = AppDatabase.getDatabase(context)

    val licenseViewModel: LicenseViewModel = viewModel(
        factory = LicenseViewModel.LicenseViewModelFactory(database)
    )

    val localLicenseWithMedia by licenseViewModel.localLicenseWithMedia.collectAsState()
    val localLicense = localLicenseWithMedia?.license

    LaunchedEffect(Unit) {
        licenseViewModel.loadLocalLicense(userId = 1)
        val password = UserPrefs.getPassword(context).first()
        Log.e("Expediente Médico en Licencia: ", "$password")
    }

    Scaffold(
        bottomBar = {
            BottomBar(navController)
        }
    ) { padding ->

        if (localLicense == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = horizontalPadding)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(64.dp),
                        color = Color(0xFF9D2449),
                        strokeWidth = 4.dp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Cargando licencia...",
                        fontSize = subtitleFontSize,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Box(Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.bg_app),
                    contentDescription = "Background",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.2f),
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
                            top = padding.calculateTopPadding(),
                            bottom = padding.calculateBottomPadding()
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
                            contentDescription = "Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .height(60.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(verticalSpacing))

                    // Título principal
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPadding),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "Licencia Federal Digital",
                            fontSize = titleFontSize,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF9D2449),
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(verticalSpacing))

                    // Transporte
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPadding),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        /*Text(
                            text = localLicense.transporte ?: "AUTOTRANSPORTE",
                            fontWeight = FontWeight.Bold,
                            fontSize = subtitleFontSize,
                            textAlign = TextAlign.Center
                        )*/
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Transporte",
                            color = Color(0xFF9D2449),
                            fontSize = labelFontSize
                        )
                    }

                    Spacer(Modifier.height(if (isSmallScreen) 24.dp else 40.dp))

                    // Tipo de licencia y empresa
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPadding),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            modifier = Modifier.fillMaxWidth(),
                            text = localLicense.tipo_licencia ?: "A) PASAJE Y TURISMO",
                            fontSize = when {
                                isSmallScreen -> 20.sp
                                isMediumScreen -> 24.sp
                                else -> 26.sp
                            },
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            modifier = Modifier.fillMaxWidth(),
                            text = localLicense.empresa ?: "No Disponible",
                            fontSize = when {
                                isSmallScreen -> 20.sp
                                isMediumScreen -> 24.sp
                                else -> 26.sp
                            },
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(Modifier.height(if (isSmallScreen) 32.dp else 60.dp))

                    // Antigüedad y Expedición
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPadding)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = localLicense.antiguedad ?: "N/A",
                                fontWeight = FontWeight.Bold,
                                fontSize = dataFontSize,
                                color = Color.Black,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Antigüedad",
                                color = Color(0xFF9D2449),
                                fontSize = labelFontSize,
                                textAlign = TextAlign.Center,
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
                                text = localLicense.expedicion ?: "N/A",
                                fontWeight = FontWeight.Bold,
                                fontSize = dataFontSize,
                                color = Color.Black,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Expedición",
                                color = Color(0xFF9D2449),
                                fontSize = labelFontSize,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(Modifier.height(verticalSpacing))

                    // Sección inferior con bordes redondeados
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = horizontalPadding, vertical = 16.dp)
                        ) {
                            // Nacionalidad y RFC
                            Row(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = localLicense.nacionalidad ?: "N/A",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = dataFontSize,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Nacionalidad",
                                        color = Color(0xFF9D2449),
                                        fontSize = labelFontSize,
                                        textAlign = TextAlign.Center,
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
                                        text = localLicense.rfc ?: "N/A",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = dataFontSize,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "RFC",
                                        color = Color(0xFF9D2449),
                                        fontSize = labelFontSize,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            Spacer(Modifier.height(verticalSpacing))

                            // Expediente Médico y No. de Licencia
                            Row(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = localLicense.num_expediente_med ?: "N/A",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = dataFontSize,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Expediente Médico",
                                        color = Color(0xFF9D2449),
                                        fontSize = labelFontSize,
                                        textAlign = TextAlign.Center,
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
                                        text = localLicense.num_licencia ?: "N/A",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = dataFontSize,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "No. de Licencia",
                                        color = Color(0xFF9D2449),
                                        fontSize = labelFontSize,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TerminosPreview() {
    TerminosScreen(navController = rememberNavController())
}