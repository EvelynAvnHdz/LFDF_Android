package mx.sct.licencia

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.navigation.BottomBar
import com.ifd.scr.licenciafederaldigital.util.UserPrefs
import com.ifd.scr.licenciafederaldigital.viewmodel.LicenseViewModel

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

    val titleFontSize = if (isSmallScreen) 20.sp else 24.sp
    val subtitleFontSize = if (isSmallScreen) 18.sp else 22.sp
    val labelFontSize = if (isSmallScreen) 14.sp else 16.sp
    val horizontalPadding = if (isSmallScreen) 12.dp else 16.dp
    val verticalSpacing = if (isSmallScreen) 16.dp else 24.dp
    val activity = LocalContext.current as Activity

    val database: AppDatabase = AppDatabase.getDatabase(context)
    val licenseViewModel: LicenseViewModel = viewModel(
        factory = LicenseViewModel.LicenseViewModelFactory(database)
    )

    // --- FUENTES DE DATOS ---
    val localLicenseWithMedia by licenseViewModel.localLicenseWithMedia.collectAsState()
    val licenciaDataStore by UserPrefs.getLicenciaScan(context).collectAsState(initial = null)

    // --- LÓGICA DE PRIORIDAD: DataStore > BD Local ---
    val currentLicense = licenciaDataStore ?: localLicenseWithMedia?.license

    // Transporte: DataStore primero, luego BD local
    val tipoLicencia = licenciaDataStore?.transporte
        ?: localLicenseWithMedia?.license?.transporte

    // Leyenda: DataStore primero, luego BD local
    val leyendaTexto = licenciaDataStore?.leyenda
        ?: localLicenseWithMedia?.license?.leyenda
        ?: "No disponible"

    LaunchedEffect(Unit) {
        UserPrefs.clearUpdate(context)
        UserPrefs.setUpdate(context,"2")
        licenseViewModel.loadLocalLicense(userId = 1)
    }

    Scaffold(
        bottomBar = { BottomBar(navController) }
    ) { padding ->

        BackHandler {
            activity.finishAffinity()
        }

        // Solo mostrar cargando si ambas fuentes son nulas
        if (currentLicense == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color(0xFF9D2449))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Cargando términos...", fontSize = subtitleFontSize)
                }
            }
        } else {
            Box(Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.bg_app),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.White.copy(alpha = 0.3f), Color.Transparent)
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
                    // Logo
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.bg_forms),
                            contentDescription = "Logo",
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .height(60.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(verticalSpacing))

                    // Título
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Licencia Federal Digital",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF9D2449)
                        )
                        Text(
                            text = if (tipoLicencia == 2) "De Conductor" else "",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = horizontalPadding),
                            fontSize = 24.sp,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF9D2449)
                        )
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    // Cuerpo de Términos (Leyenda)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPadding),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            text = leyendaTexto,
                            fontSize = if (isSmallScreen) 18.sp else 22.sp,
                            textAlign = TextAlign.Justify,
                            lineHeight = 28.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Términos",
                            color = Color(0xFF9D2449),
                            fontSize = labelFontSize,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(60.dp))
                }
            }
        }
    }
}