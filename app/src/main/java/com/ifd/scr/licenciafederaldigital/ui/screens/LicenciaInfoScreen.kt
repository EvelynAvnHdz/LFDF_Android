package com.ifd.scr.licenciafederaldigital.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import mx.sct.licencia.ferroviaria.R
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.data.database.entity.LicenseEntity
import com.ifd.scr.licenciafederaldigital.data.database.entity.RemarkEntity
import com.ifd.scr.licenciafederaldigital.data.database.entity.UserEntity
import com.ifd.scr.licenciafederaldigital.data.model.Licencia
import com.ifd.scr.licenciafederaldigital.data.model.Media
import com.ifd.scr.licenciafederaldigital.data.model.UserJWT
import com.ifd.scr.licenciafederaldigital.navigation.BottomBar
import com.ifd.scr.licenciafederaldigital.ui.theme.patria
import com.ifd.scr.licenciafederaldigital.ui.components.ScanBackButton
import com.ifd.scr.licenciafederaldigital.util.UserPrefs
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.getEmail
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.getPIN
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.getPassword
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.getPhone
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.saveLicenciaScan
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.setLicencia
import com.ifd.scr.licenciafederaldigital.viewmodel.AddPinViewModelFactory
import com.ifd.scr.licenciafederaldigital.viewmodel.DataViewModel
import com.ifd.scr.licenciafederaldigital.viewmodel.LicenseViewModel
import com.ifd.scr.licenciafederaldigital.viewmodel.PinViewModel
import com.ifd.scr.licenciafederaldigital.viewmodel.LicenseLoadState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import mx.sct.licencia.getProtocol
import android.app.Activity
import androidx.activity.compose.BackHandler
import com.ifd.scr.licenciafederaldigital.data.model.ScannedLicenseData
import com.ifd.scr.licenciafederaldigital.ui.dialogs.ErrorInfoDialog
import com.ifd.scr.licenciafederaldigital.util.parseProtocol
import java.time.LocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RailwayLicenseScreen(
    navController: NavHostController,
    expedienteMedico: String?,
    origin: String = ""
) {
    val database: AppDatabase = AppDatabase.getDatabase(LocalContext.current)
    val licenseViewModel: LicenseViewModel = viewModel(
        factory = LicenseViewModel.LicenseViewModelFactory(database)
    )
    val dataViewModel: DataViewModel = viewModel()
    val licenseData by dataViewModel.licenceResult.collectAsState()
    val response by dataViewModel.response.collectAsState()
    val loadState by dataViewModel.loadState.collectAsState()
    val update by dataViewModel.update.collectAsState()
    val localLicenseWithMedia by licenseViewModel.localLicenseWithMedia.collectAsState()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val localLicense = localLicenseWithMedia?.license
    val localMediaList = localLicenseWithMedia?.media
    val imageMedia = localMediaList?.find { it.name == "image" }
    val firmaMedia = localMediaList?.find { it.name == "firma" }

    val viewModel: PinViewModel = viewModel(factory = AddPinViewModelFactory(database))

    val displayLicense = licenseData?.licencia ?: localLicense

    var savedProtocol by remember { mutableStateOf<String?>(null) }
    var scannedData by remember { mutableStateOf<ScannedLicenseData?>(null) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoadingScannedData by remember { mutableStateOf(false) }
    var showTransporteErrorDialog by remember { mutableStateOf(false) }

    var dataStoreLicense by remember { mutableStateOf<Licencia?>(null) }
    var hasCheckedDataStore by remember { mutableStateOf(false) }
    val activity = LocalContext.current as Activity
    var showDialog by remember { mutableStateOf(false) }

    var updateFlag by remember { mutableStateOf<Int?>(null) }
    var apiFailed by remember { mutableStateOf(false) }

    // ── Bandera de sesión de escaneo: persiste entre pestañas ──
    val isScanSession by UserPrefs.isScanSession(context).collectAsState(initial = false)

    val burgundy = colorResource(id = R.color.gobmx_burgundy)

    // ── Lógica de regreso según origen ────────────────────
    //     La determinación del destino para orígenes distintos
    //     de scan_qr se calcula asíncronamente para evitar
    //     bloquear el hilo principal.
    var backDestination by remember { mutableStateOf("") }
    var loadingTimedOut by remember { mutableStateOf(false) }

    LaunchedEffect(origin) {
        if (origin != "scan_qr") {
            backDestination = resolveBackDestination(context)
        }
    }

    val onBack: () -> Unit = {
        if (origin == "scan_qr") {
            scope.launch { UserPrefs.setScanSession(context, false) }
            navController.popBackStack()
        } else {
            navController.navigate(backDestination) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    // ── Timeout de carga: si tras 3 s no hay licencia,
    //     se muestra error en lugar de carga infinita.
    LaunchedEffect(Unit) {
        delay(3000)
        loadingTimedOut = true
    }

    BackHandler { onBack() }

    // ── Persistir sesión de escaneo entre pestañas ──────────
    LaunchedEffect(origin) {
        if (origin == "scan_qr") {
            UserPrefs.setScanSession(context, true)
        }
    }

    val isScanMode = expedienteMedico.toString() == "-1" ||
        (isScanSession && origin != "scan_qr")

    if (isScanMode) {

        LaunchedEffect(Unit) {
            savedProtocol = context.getProtocol()
            scannedData = parseProtocol(savedProtocol)
            Log.e("Tipo de transporte", scannedData?.tipo.toString())
            if (scannedData?.tipo == "2") {
                showTransporteErrorDialog = true
                return@LaunchedEffect
            }
            val existingScannedLicense = UserPrefs.getLicenciaScan(context).first()
            Log.e("Licencia escaneada en DataStore:", existingScannedLicense?.toString() ?: "NULL")
            dataStoreLicense = existingScannedLicense
            hasCheckedDataStore = true
        }

        LaunchedEffect(scannedData, hasCheckedDataStore, dataStoreLicense) {
            if (scannedData?.tipo == "2") return@LaunchedEffect
            if (hasCheckedDataStore && dataStoreLicense == null && scannedData != null) {
                val data = scannedData!!
                if (data.curp.isNotEmpty() && data.numExpedienteMed.isNotEmpty()) {
                    isLoadingScannedData = true
                    try {
                        dataViewModel.getToken(data.curp, data.numExpedienteMed)
                    } catch (e: Exception) {
                        Log.e("ScannedDataAPI", "Error al obtener token: ${e.message}")
                        errorMessage = "Error al cargar los datos: ${e.message}"
                        isLoadingScannedData = false
                    }
                } else {
                    Log.e("ScannedDataAPI", "Datos insuficientes en el protocolo escaneado")
                }
            } else if (dataStoreLicense != null) {
                Log.e("ScannedDataAPI", "Datos en DataStore ya existen, no se hará petición API")
            }
        }

        val token by dataViewModel.token.collectAsState()

        LaunchedEffect(response) {
            Log.e("Response Valid", response.toString())
            if (response == false) showDialog = true
        }

        LaunchedEffect(token, dataStoreLicense) {
            if (token != null && token!!.isNotEmpty() && scannedData != null && dataStoreLicense == null) {
                try {
                    dataViewModel.validJWT(
                        userJWT = UserJWT(
                            nombre = scannedData!!.nombre,
                            apellidop = scannedData!!.apellidoPaterno,
                            apellidom = scannedData!!.apellidoMaterno
                        )
                    )
                } catch (e: Exception) {
                    errorMessage = "Error al cargar la licencia: ${e.message}"
                    isLoadingScannedData = false
                }
            }
        }

    } else {

        LaunchedEffect(Unit) {
            licenseViewModel.loadLocalLicense(userId = 1)
        }

        LaunchedEffect(localLicense) {
            val updateValue = UserPrefs.getUpdate(context).first()
            updateFlag = updateValue?.toInt() ?: 2
            Log.e("USER PREF", updateFlag.toString())
            val password = getPassword(context).first()
            when (updateValue) {
                "1" -> {
                    Log.e("RailwayLicenseScreen", "Flag=1 → Actualizando desde API")
                    val licenseDao = database.licenseDao()
                    scope.launch {
                        try {
                            val license = licenseDao.getLicenseByUser(1)
                            val expedienteMedicoDB = license?.num_expediente_med ?: expedienteMedico
                            if (password != null && expedienteMedicoDB != null) {
                                dataViewModel.getLicense(password, expedienteMedicoDB)
                            } else {
                                Log.e("RailwayLicenseScreen", "Datos incompletos para llamar API")
                            }
                        } catch (e: Exception) {
                            Log.e("RailwayLicenseScreen", "Error al llamar API: ${e.message}")
                            apiFailed = true
                        }
                    }
                }
                "2" -> {
                    Log.e("RailwayLicenseScreen", "Flag=2 → Mostrando BD local directamente")
                }
                else -> {
                    if (password != null && expedienteMedico != null && localLicense == null) {
                        dataViewModel.getLicense(password, expedienteMedico)
                    }
                }
            }
        }

        LaunchedEffect(update) {
            if (update == true) {
                val currentDateTime = LocalDateTime.now()
                val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                val fechaHoraString = currentDateTime.format(formatter)
                UserPrefs.setTime(context, fechaHoraString)
                Log.e("SA_VE TIME", UserPrefs.getTime(context).first().toString())
            }
        }

        LaunchedEffect(loadState) {
            when (loadState) {
                is LicenseLoadState.Error -> {
                    val error = loadState as LicenseLoadState.Error
                    errorMessage = error.message
                    if (updateFlag == 1) apiFailed = true else showErrorDialog = true
                }
                else -> {}
            }
        }
    }

    LaunchedEffect(licenseData, dataStoreLicense) {
        if (expedienteMedico.toString() == "-1") {
            val transporte = licenseData?.licencia?.transporte
            if (transporte == 2) return@LaunchedEffect
            if (dataStoreLicense == null) {
                licenseData?.let { data ->
                    if (data.licencia.transporte == 2) return@let
                    scope.launch {
                        UserPrefs.saveLicenciaEscaneada(context, data.licencia)
                        setLicencia(context, data.licencia.toString())
                        saveLicenciaScan(context, data.licencia)
                    }
                }
            }
        } else {
            licenseData?.let { data ->
                if (data.licencia.transporte == 2) { isLoadingScannedData = false; return@let }
                val password = getPassword(context).first()
                val email    = getEmail(context).first()
                val phone    = getPhone(context).first()
                val pin      = getPIN(context).first()
                scope.launch(Dispatchers.IO) {
                    try {
                        val licenciaInfo = data.licencia
                        val userId = viewModel.insertInitialUser(
                            UserEntity(
                                id = 0, name = licenciaInfo.nombre,
                                lastName1 = licenciaInfo.apellidoPaterno,
                                lastName2 = licenciaInfo.apellidoMaterno,
                                curp = licenciaInfo.curp, phone = phone,
                                email = email, password = password, pin = pin
                            )
                        )
                        val licenseEntity = LicenseEntity(
                            id = 0, transporte = licenciaInfo.transporte,
                            nombre = licenciaInfo.nombre,
                            appellido_paterno = licenciaInfo.apellidoPaterno,
                            appellido_materno = licenciaInfo.apellidoMaterno,
                            rfc = licenciaInfo.rfc, nacionalidad = licenciaInfo.nacionalidad,
                            num_licencia = licenciaInfo.numLicencia,
                            inicio_vigencia = licenciaInfo.inicioVigencia,
                            fin_vigencia = licenciaInfo.finVigencia,
                            num_expediente_med = licenciaInfo.numExpedienteMed.toString(),
                            expedicion = licenciaInfo.expedicion,
                            antiguedad = licenciaInfo.antiguedad,
                            lugar_tramite = licenciaInfo.lugarTramite,
                            capacidades = licenciaInfo.capacidades,
                            empresa = licenciaInfo.empresa,
                            text_validez = licenciaInfo.textValidez,
                            validez = licenciaInfo.validez,
                            tipo_licencia = licenciaInfo.tipoLicencia,
                            tipo_licencia_articulo = licenciaInfo.tipoLicenciaArticulo,
                            nombre_titular = licenciaInfo.nombre,
                            nombre_director = licenciaInfo.nombreDirector,
                            cargo_director = licenciaInfo.cargoDirector,
                            curp = licenciaInfo.curp, leyenda = licenciaInfo.leyenda,
                            leyenda2 = licenciaInfo.leyenda, user_id = userId.toInt()
                        )
                        val licenseId = licenseViewModel.saveLicense(licenseEntity)
                        licenseViewModel.saveMedia(
                            Media(image = licenciaInfo.media.image, firma = licenciaInfo.media.firma),
                            licenseId
                        )
                        val remarkEntities: List<RemarkEntity> = buildList {
                            licenciaInfo.observaciones?.let { obs ->
                                obs.LENTES?.let { add(RemarkEntity(0, "LENTES", it, licenseId.toInt())) }
                                obs.DIABETES?.let { add(RemarkEntity(0, "DIABETES", it, licenseId.toInt())) }
                                obs.HIPERTENSION?.let { add(RemarkEntity(0, "HIPERTENSION", it, licenseId.toInt())) }
                            }
                        }
                        if (remarkEntities.isNotEmpty()) licenseViewModel.saveRemarks(remarkEntities)
                    } catch (e: Exception) {
                        Log.e("ROOM_ERROR", "Error al guardar en BD: ${e.message}", e)
                    }
                }
            }
        }
        isLoadingScannedData = false
    }

    LaunchedEffect(licenseData, dataStoreLicense) {
        val transporte = when {
            licenseData != null    -> licenseData!!.licencia.transporte
            dataStoreLicense != null -> dataStoreLicense!!.transporte
            else -> null
        }
        if (transporte == 2) showTransporteErrorDialog = true
    }

    LaunchedEffect(Unit) {
        if (expedienteMedico.toString() == "-1") {
            val existingLicense = UserPrefs.getLicenciaScan(context).first()
            Log.e("Licencia escaneada en DataStore:", existingLicense?.toString() ?: "NULL")
        }
    }

    if (showTransporteErrorDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = {
                Text("Tipo de licencia no válido", fontFamily = patria,
                    fontWeight = FontWeight.Bold, color = burgundy)
            },
            text = {
                Text("Esta licencia no es compatible con la aplicación. La aplicación se cerrará.",
                    color = colorResource(id = R.color.gobmx_black))
            },
            confirmButton = {
                Button(
                    onClick = { (context as? Activity)?.finishAffinity() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = burgundy, contentColor = Color.White)
                ) { Text("Aceptar", fontFamily = patria) }
            },
            containerColor = Color.White
        )
    }

    // ─── Scaffold ────────────────────────────────────────────────────────────
    Scaffold(bottomBar = { BottomBar(navController) }) { padding ->

        Box(modifier = Modifier.fillMaxSize()) {

            if (showTransporteErrorDialog) return@Scaffold

        if (isScanMode) {
            when {
                isLoadingScannedData || (loadState is LicenseLoadState.Loading && licenseData == null && dataStoreLicense == null) -> {
                    LoadingState(padding, "Cargando tu licencia...", "Esto tomará solo un momento.")
                }
                loadState is LicenseLoadState.Error && licenseData == null && dataStoreLicense == null -> {
                    ErrorState(padding, errorMessage.ifEmpty { "Error desconocido" }, "Volver") { navController.popBackStack() }
                }
                dataStoreLicense != null || licenseData != null -> {
                    LicenseContentScanned(dataStoreLicense, licenseData, padding)
                }
            }
        } else {
            val shouldShowLocalOnly = updateFlag == 2 || apiFailed
            val effectiveLicense = if (shouldShowLocalOnly) localLicense else displayLicense
            when {
                loadState is LicenseLoadState.Idle && effectiveLicense == null && localLicense == null -> {
                    if (loadingTimedOut) {
                        ErrorState(padding, "No se encontró una licencia disponible", "Regresar") { onBack() }
                    } else {
                        LoadingState(padding, "Cargando tu licencia", "Esto tomará solo un momento.")
                    }
                }
                updateFlag == 1 && !apiFailed && loadState is LicenseLoadState.Loading -> {
                    LoadingState(padding, "Actualizando tu licencia...", "Esto tomará solo un momento.")
                }
                updateFlag != 1 && loadState is LicenseLoadState.Loading && localLicense == null -> {
                    LoadingState(padding, "Cargando tu licencia", "Esto tomará solo un momento.")
                }
                loadState is LicenseLoadState.Error && effectiveLicense == null -> {
                    ErrorState(padding, errorMessage, "Reintentar") { navController.navigate("expediente_screen") }
                }
                effectiveLicense != null -> {
                    val imageBase64 = if (!shouldShowLocalOnly && licenseData != null) licenseData!!.licencia.media.image.base64 else imageMedia?.value
                    val firmaBase64 = if (!shouldShowLocalOnly && licenseData != null) licenseData!!.licencia.media.firma.base64 else firmaMedia?.value
                    LicenseContentNormal(
                        effectiveLicense = effectiveLicense,
                        licenseData = if (!shouldShowLocalOnly) licenseData else null,
                        localLicense = localLicense,
                        imageBase64 = imageBase64,
                        firmaBase64 = firmaBase64,
                        padding = padding,
                        apiFailed = apiFailed
                    )
                }
            }
        }
    }

    if (showDialog) {
        BackHandler(enabled = true) { }
        ErrorInfoDialog(showDialog = showDialog, navController = navController)
    }

            // ── Botón de regreso — visible en ambos flujos ──
            ScanBackButton(onClick = onBack)

        } // Cierre del Box wrapper del Scaffold
}

// ─── Estado de carga ─────────────────────────────────────────────────────────
@Composable
private fun LoadingState(padding: PaddingValues, title: String, subtitle: String) {
    val burgundy = colorResource(id = R.color.gobmx_burgundy)
    val gray     = colorResource(id = R.color.gobmx_gray)
    Box(modifier = Modifier.fillMaxSize().padding(padding)) {
        Image(painterResource(R.drawable.bg_app), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.85f)))
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            CircularProgressIndicator(Modifier.size(56.dp), color = burgundy, strokeWidth = 3.dp)
            Spacer(Modifier.height(20.dp))
            Text(title, fontFamily = patria, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                color = burgundy, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(subtitle, color = gray, fontSize = 14.sp, textAlign = TextAlign.Center)
        }
    }
}

// ─── Estado de error ──────────────────────────────────────────────────────────
@Composable
private fun ErrorState(padding: PaddingValues, message: String, buttonText: String, onClick: () -> Unit) {
    val burgundy = colorResource(id = R.color.gobmx_burgundy)
    val gray     = colorResource(id = R.color.gobmx_gray)
    Box(modifier = Modifier.fillMaxSize().padding(padding)) {
        Image(painterResource(R.drawable.bg_app), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.85f)))
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(painterResource(android.R.drawable.ic_dialog_alert), "Error",
                Modifier.size(56.dp), tint = burgundy)
            Spacer(Modifier.height(16.dp))
            Text("No se pudo cargar tu licencia", fontFamily = patria, fontSize = 22.sp,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = burgundy)
            Spacer(Modifier.height(8.dp))
            Text(message, textAlign = TextAlign.Center, fontSize = 14.sp, color = gray)
            Spacer(Modifier.height(28.dp))
            Button(onClick, Modifier.fillMaxWidth(0.6f).height(54.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = burgundy, contentColor = Color.White)
            ) { Text(buttonText, fontFamily = patria, fontSize = 16.sp) }
        }
    }
}

// ─── Encabezado FIJO (no hace scroll) ────────────────────────────────────────
//
// CAMBIO HEADER: Fondo con imagen de fondo + overlay difuminado en lugar de blanco
// sólido, para que el header se integre visualmente con el resto de la pantalla.
// Para ajustar cuánto se ve la imagen en el header modifica el alpha del overlay:
//   0.0f = solo imagen    /    1.0f = solo blanco
@Composable
private fun LicenseHeaderFixed(transporte: Int?) {
    val burgundy = colorResource(id = R.color.gobmx_burgundy)
    val gold     = colorResource(id = R.color.gobmx_gold)

    Box(modifier = Modifier.fillMaxWidth()) {
        // Capa 1 — imagen de fondo
        Image(
            painter = painterResource(id = R.drawable.bg_app),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().matchParentSize(),
            contentScale = ContentScale.Crop
        )
        // Capa 2 — overlay blanco para legibilidad
        // MODIFICA AQUÍ para ajustar la visibilidad de la imagen en el header:
        Box(Modifier.matchParentSize().background(Color.White.copy(alpha = 0.78f))) // MODIFICA AQUÍ

        // Capa 3 — contenido
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            // Logo — 0.55f igualado con TerminosScreen
            // MODIFICA AQUÍ (y en TerminosScreen) para cambiar el tamaño del logo:
            Image(
                painter = painterResource(id = R.drawable.headerimage),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth(0.48f) // MODIFICA AQUÍ
            )
            Spacer(Modifier.height(20.dp))

            // Título — 22.sp igualado con TerminosScreen
            // MODIFICA AQUÍ (y en TerminosScreen) para cambiar el tamaño del título:
            Text(
                "Licencia Federal Digital",
                fontFamily = patria, fontSize = 22.sp, // MODIFICA AQUÍ
                fontWeight = FontWeight.Bold, color = burgundy, textAlign = TextAlign.Center
            )
            if (transporte == 3) {
                Text(
                    "Ferroviaria",
                    fontFamily = patria, fontSize = 22.sp, // MODIFICA AQUÍ
                    fontWeight = FontWeight.Bold, color = burgundy, textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(8.dp))

            // Línea dorada — width 48.dp, height 2.dp igualado con TerminosScreen
            // MODIFICA AQUÍ (y en TerminosScreen) para cambiar el tamaño de la línea:
            Box(Modifier.size(width = 48.dp, height = 2.dp).background(gold, RoundedCornerShape(1.dp))) // MODIFICA AQUÍ
            Spacer(Modifier.height(4.dp))
        }
    }
}

// ─── Item de información reutilizable ────────────────────────────────────────
@Composable
private fun InfoItem(
    label: String, value: String,
    modifier: Modifier = Modifier, centerContent: Boolean = false
) {
    val burgundy = colorResource(id = R.color.gobmx_burgundy)
    val black    = colorResource(id = R.color.gobmx_black)
    val textAlign = if (centerContent) TextAlign.Center else TextAlign.Start
    val alignment = if (centerContent) Alignment.CenterHorizontally else Alignment.Start
    Column(modifier.padding(horizontal = 6.dp, vertical = 4.dp), horizontalAlignment = alignment) {
        // Etiqueta — 13.sp
        // MODIFICA AQUÍ para cambiar el tamaño de los títulos (No. Licencia, Tipo, etc.):
        Text(label.uppercase(), color = burgundy, fontSize = 13.sp, // MODIFICA AQUÍ
            fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, textAlign = textAlign)
        Spacer(Modifier.height(2.dp))
        // Valor — 17.sp
        // MODIFICA AQUÍ para cambiar el tamaño de los valores de datos:
        Text(value.ifEmpty { "—" }, fontWeight = FontWeight.SemiBold,
            fontSize = 17.sp, color = black, lineHeight = 21.sp, textAlign = textAlign) // MODIFICA AQUÍ
    }
}

// ─── Separador de sección ────────────────────────────────────────────────────
// MODIFICA AQUÍ height y alpha para cambiar grosor e intensidad de los separadores:
@Composable
private fun SectionDivider() {
    val gray = colorResource(id = R.color.gobmx_gray)
    Box(Modifier.padding(vertical = 14.dp).fillMaxWidth()
        .height(1.5.dp)                     // MODIFICA AQUÍ — grosor
        .background(gray.copy(alpha = 0.55f))) // MODIFICA AQUÍ — visibilidad
}

// ─── Foto enmarcada ───────────────────────────────────────────────────────────
@Composable
private fun FramedProfileImage(bitmap: ImageBitmap?, fallbackRes: Int, modifier: Modifier = Modifier) {
    val burgundy = colorResource(id = R.color.gobmx_burgundy)
    Box(modifier.shadow(6.dp, RoundedCornerShape(14.dp), ambientColor = Color.Black, spotColor = Color.Black)
        .clip(RoundedCornerShape(14.dp)).background(Color.White)
        .border(3.dp, burgundy, RoundedCornerShape(14.dp)).padding(4.dp)) {
        if (bitmap != null)
            Image(bitmap, "Foto del titular", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else
            Image(painterResource(fallbackRes), "Foto por defecto", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    }
}

// ─── Bloque de firma ─────────────────────────────────────────────────────────
//
// NOTA: El SectionDivider() que existía ANTES de este bloque fue eliminado
// para evitar confusión con la firma de autorización.
// El separador DESPUÉS de este bloque se mantiene para dividir del bloque de Autorización.
@Composable
private fun SignatureBlock(bitmap: ImageBitmap?, fallbackRes: Int) {
    val burgundy = colorResource(id = R.color.gobmx_burgundy)
    val gray     = colorResource(id = R.color.gobmx_gray)
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.fillMaxWidth(0.85f).heightIn(min = 70.dp, max = 130.dp)
                .background(Color.White, RoundedCornerShape(8.dp))
                .border(1.dp, gray.copy(alpha = 0.3f), RoundedCornerShape(8.dp)).padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            if (bitmap != null)
                Image(bitmap, "Firma", Modifier.fillMaxWidth(), contentScale = ContentScale.Fit)
            else
                Image(painterResource(fallbackRes), "Firma por defecto", Modifier.fillMaxWidth(0.7f), contentScale = ContentScale.Fit)
        }
        Spacer(Modifier.height(6.dp))
        // "Firma del titular" — 17.sp
        // MODIFICA AQUÍ para cambiar el tamaño de este texto:
        Text("Firma", color = burgundy,
            fontSize = 17.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp) // MODIFICA AQUÍ
    }
}

// ─── Bloque de Autorización ───────────────────────────────────────────────────
//
// Sección envuelta en contenedor propio con fondo semi-transparente y borde dorado
// para distinguirla claramente del contenido del titular.
// MODIFICA AQUÍ el padding para ajustar el espacio interno:
@Composable
private fun AutorizacionBlock(nombreDirector: String, cargoDirector: String) {
    val burgundy = colorResource(id = R.color.gobmx_burgundy)
    val gold     = colorResource(id = R.color.gobmx_gold)
    val black    = colorResource(id = R.color.gobmx_black)
    Column(
        modifier = Modifier.fillMaxWidth()
            .background(Color.White.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .border(1.dp, gold.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .padding(vertical = 16.dp, horizontal = 12.dp), // MODIFICA AQUÍ — espacio interno
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // "AUTORIZACIÓN" — 16.sp
        // MODIFICA AQUÍ para cambiar el tamaño de este título:
        Text("AUTORIZACIÓN", fontFamily = patria, color = burgundy,
            fontSize = 16.sp, fontWeight = FontWeight.Bold, // MODIFICA AQUÍ
            textAlign = TextAlign.Center, letterSpacing = 1.5.sp, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(5.dp))

        Image(
            painter = painterResource(id = R.drawable.firma_dg),
            contentDescription = "FirmaTitular",
            modifier = Modifier.fillMaxWidth(0.9f)
        )

        // Nombre del director — 18.sp
        // MODIFICA AQUÍ para cambiar el tamaño del nombre del director:
        Text(nombreDirector, fontWeight = FontWeight.Bold,
            fontSize = 18.sp, color = black, // MODIFICA AQUÍ
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(4.dp))
        // Cargo del director — gold, 15.sp
        // MODIFICA AQUÍ para cambiar el color o tamaño del cargo:
        Text(cargoDirector, fontSize = 15.sp, // MODIFICA AQUÍ
            color = gold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) // MODIFICA color AQUÍ
    }
}

// ─── Sección de validez legal ─────────────────────────────────────────────────
@Composable
private fun ValidezBlock(texto: String, fecha: String) {
    val burgundy = colorResource(id = R.color.gobmx_burgundy)
    val black    = colorResource(id = R.color.gobmx_black)
    // Texto legal — 15.sp
    // MODIFICA AQUÍ para cambiar el tamaño del texto legal:
    Text(texto, fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp, color = black, // MODIFICA AQUÍ
        textAlign = TextAlign.Center, lineHeight = 20.sp,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp))
    Spacer(Modifier.height(4.dp))
    // Fecha de renovación — 19.sp
    // MODIFICA AQUÍ para cambiar el tamaño de la fecha:
    Text(fecha, fontFamily = patria, fontSize = 19.sp, // MODIFICA AQUÍ
        fontWeight = FontWeight.Bold, color = burgundy,
        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
}

// ─── Licencia escaneada ───────────────────────────────────────────────────────
@Composable
private fun LicenseContentScanned(
    dataStoreLicense: Licencia?,
    licenseData: com.ifd.scr.licenciafederaldigital.data.model.LicenciaResponse?,
    padding: PaddingValues
) {
    fun transporte()     = dataStoreLicense?.transporte ?: licenseData?.licencia?.transporte
    fun nombre()         = dataStoreLicense?.let { "${it.nombre} ${it.apellidoPaterno} ${it.apellidoMaterno}" }
        ?: licenseData?.let { "${it.licencia.nombre} ${it.licencia.apellidoPaterno} ${it.licencia.apellidoMaterno}" } ?: ""
    fun imageBase64()    = dataStoreLicense?.media?.image?.base64 ?: licenseData?.licencia?.media?.image?.base64
    fun firmaBase64()    = dataStoreLicense?.media?.firma?.base64 ?: licenseData?.licencia?.media?.firma?.base64
    fun numLicencia()    = dataStoreLicense?.numLicencia ?: licenseData?.licencia?.numLicencia ?: "N/A"
    fun tipoLicencia()   = dataStoreLicense?.tipoLicencia ?: licenseData?.licencia?.tipoLicencia ?: "N/A"
    fun tipoArticulo()   = "${dataStoreLicense?.capacidades ?: licenseData?.licencia?.capacidades ?: ""}"
    fun antiguedad()     = dataStoreLicense?.antiguedad ?: licenseData?.licencia?.antiguedad
    fun inicioVigencia() = dataStoreLicense?.inicioVigencia ?: licenseData?.licencia?.inicioVigencia
    fun finVigencia()    = dataStoreLicense?.finVigencia ?: licenseData?.licencia?.finVigencia
    fun nombreDirector() = "${dataStoreLicense?.nombreDirector ?: licenseData?.licencia?.nombreDirector ?: "N/A"}"
    fun empresa()        = "${dataStoreLicense?.empresa ?: licenseData?.licencia?.empresa ?: "N/A"}"
    fun cargoDirector()  = "${dataStoreLicense?.cargoDirector ?: licenseData?.licencia?.cargoDirector ?: "N/A"}"
    fun validez()        = dataStoreLicense?.validez ?: licenseData?.licencia?.validez

    LicenseScreenLayout(padding, transporte()) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            val profileImage = remember(imageBase64()) { base64ToImageBitmap(imageBase64()) }
            FramedProfileImage(profileImage, R.drawable.image_ic, Modifier.size(width = 170.dp, height = 215.dp))
            Spacer(Modifier.height(14.dp))
            // Nombre del titular — color gobmx_green
            // MODIFICA AQUÍ para cambiar el color del nombre del titular:
            Text(nombre(), fontFamily = patria, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                color = colorResource(id = R.color.gobmx_green), // MODIFICA AQUÍ
                textAlign = TextAlign.Center, lineHeight = 24.sp, modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth()) {
            InfoItem("No. de Licencia", numLicencia(), Modifier.weight(1f))
            InfoItem("Tipo", tipoLicencia(), Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth()) {
            InfoItem("Capacidades", tipoArticulo(), Modifier.weight(1f))
            InfoItem("Antigüedad", formatearFecha(antiguedad()), Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        InfoItem("Vigencia", "${formatearFecha(inicioVigencia())} - ${formatearFecha(finVigencia())}",
            Modifier.fillMaxWidth(), centerContent = true)
        Spacer(Modifier.height(10.dp))
        InfoItem("Empresa", empresa(), Modifier.fillMaxWidth(), centerContent = true)
        // SectionDivider eliminado antes de la firma — descomenta para restaurar:
        // SectionDivider()
        Spacer(Modifier.height(18.dp))
        val firmaImage = remember(firmaBase64()) { base64ToImageBitmap(firmaBase64()) }
        SignatureBlock(firmaImage, R.drawable.image_ic)
        SectionDivider()
        AutorizacionBlock(nombreDirector(), cargoDirector())
        SectionDivider()
        ValidezBlock(
            "Esta licencia podrá renovarse a partir del",
            formatearFecha(validez()) ?: ""
        )
        Spacer(Modifier.height(40.dp))
    }
}

// ─── Licencia normal ──────────────────────────────────────────────────────────
@Composable
private fun LicenseContentNormal(
    effectiveLicense: Any?,
    licenseData: com.ifd.scr.licenciafederaldigital.data.model.LicenciaResponse?,
    localLicense: LicenseEntity?,
    imageBase64: String?,
    firmaBase64: String?,
    padding: PaddingValues,
    apiFailed: Boolean
) {
    val isFromApi = licenseData != null && !apiFailed
    val transporte     = if (isFromApi) licenseData!!.licencia.transporte else localLicense?.transporte
    val nombreCompleto = if (isFromApi)
        "${licenseData!!.licencia.nombre} ${licenseData.licencia.apellidoPaterno} ${licenseData.licencia.apellidoMaterno}"
    else "${localLicense?.nombre} ${localLicense?.appellido_paterno} ${localLicense?.appellido_materno}"
    val numLicencia    = if (isFromApi) licenseData!!.licencia.numLicencia ?: "N/A" else localLicense?.num_licencia ?: "N/A"
    val tipoLicencia   = if (isFromApi) licenseData!!.licencia.tipoLicencia ?: "N/A" else localLicense?.tipo_licencia ?: "N/A"
    val capacidades    = if (isFromApi) "${licenseData!!.licencia.capacidades}" else "${localLicense?.capacidades}"
    val antiguedad     = if (isFromApi) formatearFecha(licenseData!!.licencia.antiguedad) else formatearFecha(localLicense?.antiguedad)
    val vigencia       = if (isFromApi) "${formatearFecha(licenseData!!.licencia.inicioVigencia)} - ${formatearFecha(licenseData.licencia.finVigencia)}"
    else "${formatearFecha(localLicense?.inicio_vigencia)} - ${formatearFecha(localLicense?.fin_vigencia)}"
    val empresa        = licenseData?.licencia?.empresa ?: localLicense?.empresa ?: "-"
    val nombreDirector = if (isFromApi) "${licenseData!!.licencia.nombreDirector}" else "${localLicense?.nombre_director}"
    val cargoDirector  = if (isFromApi) "${licenseData!!.licencia.cargoDirector}" else "${localLicense?.cargo_director}"
    val validezFecha   = if (isFromApi) formatearFecha(licenseData!!.licencia.validez) ?: "N/A"
    else formatearFecha(localLicense?.validez) ?: "N/A"

    LicenseScreenLayout(padding, transporte) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            val profileImage = remember(imageBase64) { base64ToImageBitmap(imageBase64) }
            FramedProfileImage(profileImage, R.drawable.image_ic, Modifier.size(width = 170.dp, height = 215.dp))
            Spacer(Modifier.height(14.dp))
            // Nombre del titular — color gobmx_green
            // MODIFICA AQUÍ para cambiar el color del nombre del titular:
            Text(nombreCompleto, fontFamily = patria, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                color = colorResource(id = R.color.gobmx_green), // MODIFICA AQUÍ
                textAlign = TextAlign.Center, lineHeight = 24.sp, modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth()) {
            InfoItem("No. de Licencia", numLicencia, Modifier.weight(1f))
            InfoItem("Tipo", tipoLicencia, Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth()) {
            InfoItem("Capacidades", capacidades, Modifier.weight(1f))
            InfoItem("Antigüedad", antiguedad ?: "", Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        InfoItem("Vigencia", vigencia, Modifier.fillMaxWidth(), centerContent = true)
        Spacer(Modifier.height(10.dp))
        Log.e("Empresa", "Empresa: ${licenseData?.licencia?.empresa}")
        InfoItem("Empresa", empresa, Modifier.fillMaxWidth(), centerContent = true)
        // SectionDivider eliminado antes de la firma — descomenta para restaurar:
        // SectionDivider()
        Spacer(Modifier.height(18.dp))
        val firmaImage = remember(firmaBase64) { base64ToImageBitmap(firmaBase64) }
        SignatureBlock(firmaImage, R.drawable.image_ic)
        SectionDivider()
        AutorizacionBlock(nombreDirector, cargoDirector)
        SectionDivider()
        ValidezBlock(
            "Esta licencia podrá renovarse a partir del",
            validezFecha
        )
        Spacer(Modifier.height(40.dp))
    }
}

// ─── Layout reutilizable: header fijo + contenido scrolleable ─────────────────
//
// CAMBIO FONDO CLAVE: El padding del Scaffold ahora se aplica al Box exterior,
// igual que en TerminosScreen. Esto hace que la imagen de fondo empiece
// DEBAJO de la barra de notificaciones/cámara del teléfono.
//
// ┌─────────────────────────────────────────────────────────┐
// │  Barra de notificaciones / cámara  ← NO cubierta       │
// ├─────────────────────────────────────────────────────────┤  ← padding.top
// │  bg_app empieza aquí                                    │
// │  LicenseHeaderFixed                                     │
// │  ─────────────────────────────────────────────          │
// │  Contenido scrolleable                                  │
// └─────────────────────────────────────────────────────────┘
//
// Si quisieras que la imagen cubra TODA la pantalla (detrás de notificaciones),
// cambia  .padding(padding)  en el Box exterior por  Modifier.fillMaxSize()
// y devuelve el padding al Column interior:
//   Column(Modifier.fillMaxSize().padding(top=padding.calculateTopPadding(), bottom=...))
@Composable
private fun LicenseScreenLayout(
    padding: PaddingValues,
    transporte: Int?,
    content: @Composable ColumnScope.() -> Unit
) {
    // ↓ LÍNEA CLAVE — igual que TerminosScreen: .padding(padding) en el Box exterior
    Box(modifier = Modifier.fillMaxSize().padding(padding)) { // MODIFICA AQUÍ para cambiar el comportamiento del fondo

        // Imagen de fondo — respeta la zona del sistema gracias al padding exterior
        Image(
            painter = painterResource(id = R.drawable.bg_app),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Overlay general
        // MODIFICA AQUÍ para ajustar la transparencia del contenido (0.0=solo imagen, 1.0=solo blanco):
        Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.45f))) // MODIFICA AQUÍ

        Column(modifier = Modifier.fillMaxSize()) {
            LicenseHeaderFixed(transporte = transporte)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = content
            )
        }
    }
}

// ─── Utilidades ───────────────────────────────────────────────────────────────
@Composable
fun InfoRow(label: String, value: String) {
    val burgundy = colorResource(id = R.color.gobmx_burgundy)
    val black    = colorResource(id = R.color.gobmx_black)
    if (value.isNotEmpty()) {
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                color = burgundy, modifier = Modifier.width(140.dp))
            Text(value, fontSize = 14.sp, color = black, modifier = Modifier.weight(1f))
        }
    }
}

fun base64ToImageBitmap(base64: String?): ImageBitmap? {
    if (base64.isNullOrEmpty()) return null
    return try {
        val clean = base64
            .replace("data:image/jpeg;base64,", "").replace("data:image/jpg;base64,", "")
            .replace("data:image/png;base64,", "")
            .replace("\n", "").replace("\r", "").replace(" ", "").trim()
        val bytes = Base64.decode(clean, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    } catch (e: Exception) { e.printStackTrace(); null }
}

fun formatearFecha(fecha: String?): String {
    if (fecha.isNullOrEmpty()) return ""
    return try {
        LocalDate.parse(fecha, DateTimeFormatter.ofPattern("yyyy-MM-dd"))
            .format(DateTimeFormatter.ofPattern("dd/MM/yy"))
    } catch (e: Exception) { fecha }
}

/**
 * Determina el destino de regreso según autenticación.
 * Encapsulada aquí para facilitar futuras modificaciones
 * sin tocar el código del botón.
 */
private suspend fun resolveBackDestination(context: android.content.Context): String {
    val db = AppDatabase.getDatabase(context)
    val pin = db.userDao().pinDao()?.pin
    return if (pin != null) "login_pin" else "home"
}

@Preview(showBackground = true)
@Composable
fun showRailwayLicenseScreenPreview() {
    RailwayLicenseScreen(rememberNavController(), "1234")
}