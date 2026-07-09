package mx.sct.licencia

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.navigation.BottomBar
import com.ifd.scr.licenciafederaldigital.ui.components.ScanBackButton
import com.ifd.scr.licenciafederaldigital.ui.theme.patria
import com.ifd.scr.licenciafederaldigital.util.UserPrefs
import com.ifd.scr.licenciafederaldigital.viewmodel.LicenseViewModel
import kotlinx.coroutines.launch
import mx.sct.licencia.ferroviaria.R

// ── Paleta unificada ────────────────────────────────────────
private val NeutralBlackTR = Color(0xFF161A1D)
private val BurgundyTR     = Color(0xFF611232)
private val CoolGrayTR     = Color(0xFF98989A)
private val GoldTR         = Color(0xFFA57F2C)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TerminosScreen(
    navController: NavHostController
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp

    // Configuración responsive
    val isSmallScreen  = screenWidth < 360.dp
    val isMediumScreen = screenWidth in 360.dp..600.dp

    val titleFontSize     = if (isSmallScreen) 20.sp else 22.sp
    val bodyFontSize      = if (isSmallScreen) 15.sp else 16.sp
    val horizontalPadding = if (isSmallScreen) 20.dp else 24.dp
    val activity          = LocalContext.current as Activity

    // ── Destino de regreso según autenticación ──────────
    var backDestination by remember { mutableStateOf("home") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val db = AppDatabase.getDatabase(context)
        val pin = db.userDao().pinDao()?.pin
        backDestination = if (pin != null) "login_pin" else "home"
    }

    val isScanSession by UserPrefs.isScanSession(context).collectAsState(initial = false)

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
        UserPrefs.setUpdate(context, "2")
        licenseViewModel.loadLocalLicense(userId = 1)
    }

    Scaffold(
        bottomBar = { BottomBar(navController) }
    ) { padding ->

        BackHandler { activity.finishAffinity() }

        // ── Botón de regreso — ambos flujos ──
        ScanBackButton {
            if (isScanSession) {
                scope.launch { UserPrefs.setScanSession(context, false) }
                navController.navigate(backDestination) {
                    popUpTo(0) { inclusive = true }
                }
            } else {
                navController.navigate("login_pin") {
                    popUpTo(0) { inclusive = true }
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize().padding(padding)) {

            // 🔹 FONDO
            Image(
                painter = painterResource(id = R.drawable.bg_app),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // 🔹 OVERLAY CLARO — homologado con el resto
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.65f))
            )

            // ─── LOADING STATE ───────────────────────────
            if (currentLicense == null) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(56.dp),
                        color = BurgundyTR,
                        strokeWidth = 3.dp
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Cargando términos...",
                        fontFamily = patria,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = BurgundyTR
                    )
                }
            } else {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = horizontalPadding),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Spacer(modifier = Modifier.height(24.dp))

                    // 🔹 LOGO — igual que las demás pantallas
                    Image(
                        painter = painterResource(R.drawable.headerimage),
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth(0.55f)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // 🔹 TÍTULO
                    Text(
                        text = "Licencia Federal Digital",
                        fontFamily = patria,
                        fontSize = titleFontSize,
                        fontWeight = FontWeight.Bold,
                        color = BurgundyTR,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (tipoLicencia == 3) {
                        Text(
                            text = "Ferroviaria",
                            fontFamily = patria,
                            fontSize = titleFontSize,
                            fontWeight = FontWeight.Bold,
                            color = BurgundyTR,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Separador dorado
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .size(width = 48.dp, height = 2.dp)
                            .background(GoldTR, RoundedCornerShape(1.dp))
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // 🔹 ETIQUETA "TÉRMINOS"
                    Text(
                        text = "FUNDAMENTO",
                        color = BurgundyTR,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // 🔹 CUERPO DE LA LEYENDA
                    Text(
                        text = leyendaTexto,
                        fontSize = bodyFontSize,
                        color = NeutralBlackTR,
                        textAlign = TextAlign.Justify,
                        lineHeight = 22.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}