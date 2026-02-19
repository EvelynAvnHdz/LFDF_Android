package com.ifd.scr.licenciafederaldigital.ui.screens

import androidx.compose.foundation.Image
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
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import mx.sct.licencia.R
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
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.data.database.entity.LicenseEntity
import com.ifd.scr.licenciafederaldigital.data.database.entity.RemarkEntity
import com.ifd.scr.licenciafederaldigital.data.database.entity.UserEntity
import com.ifd.scr.licenciafederaldigital.data.model.Licencia
import com.ifd.scr.licenciafederaldigital.data.model.Media
import com.ifd.scr.licenciafederaldigital.data.model.UserJWT
import com.ifd.scr.licenciafederaldigital.navigation.BottomBar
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
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.room.Upsert
import com.ifd.scr.licenciafederaldigital.data.model.ScannedLicenseData
import com.ifd.scr.licenciafederaldigital.ui.dialogs.ErrorInfoDialog
import com.ifd.scr.licenciafederaldigital.util.parseProtocol
import kotlinx.coroutines.CoroutineScope
import java.time.LocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RailwayLicenseScreen(
    navController: NavHostController,
    expedienteMedico: String?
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

    BackHandler { activity.finishAffinity() }

    if (expedienteMedico.toString() == "-1") {

        LaunchedEffect(Unit) {
            savedProtocol = context.getProtocol()
            scannedData = parseProtocol(savedProtocol)

            Log.e("Tipo de transporte", scannedData?.tipo.toString())

            if (scannedData?.tipo == "3") {
                showTransporteErrorDialog = true
                return@LaunchedEffect
            }

            val existingScannedLicense = UserPrefs.getLicenciaScan(context).first()
            Log.e("Licencia escaneada en DataStore:", existingScannedLicense?.toString() ?: "NULL")
            dataStoreLicense = existingScannedLicense
            hasCheckedDataStore = true
        }

        LaunchedEffect(scannedData, hasCheckedDataStore, dataStoreLicense) {
            if (scannedData?.tipo == "3") return@LaunchedEffect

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
                    if (updateFlag == 1) {
                        apiFailed = true
                    } else {
                        showErrorDialog = true
                    }
                }
                else -> {}
            }
        }
    }

    LaunchedEffect(licenseData, dataStoreLicense) {
        if (expedienteMedico.toString() == "-1") {
            val transporte = licenseData?.licencia?.transporte
            if (transporte == 3) return@LaunchedEffect

            if (dataStoreLicense == null) {
                licenseData?.let { data ->
                    if (data.licencia.transporte == 3) return@let
                    scope.launch {
                        UserPrefs.saveLicenciaEscaneada(context, data.licencia)
                        setLicencia(context, data.licencia.toString())
                        saveLicenciaScan(context, data.licencia)
                    }
                }
            }
        } else {
            licenseData?.let { data ->
                if (data.licencia.transporte == 3) {
                    isLoadingScannedData = false
                    return@let
                }

                val password = getPassword(context).first()
                val email = getEmail(context).first()
                val phone = getPhone(context).first()
                val pin = getPIN(context).first()

                scope.launch(Dispatchers.IO) {
                    try {
                        val licenciaInfo = data.licencia
                        val userId = viewModel.insertInitialUser(
                            UserEntity(
                                id = 0,
                                name = licenciaInfo.nombre,
                                lastName1 = licenciaInfo.apellidoPaterno,
                                lastName2 = licenciaInfo.apellidoMaterno,
                                curp = licenciaInfo.curp,
                                phone = phone,
                                email = email,
                                password = password,
                                pin = pin
                            )
                        )
                        val licenseEntity = LicenseEntity(
                            id = 0,
                            transporte = licenciaInfo.transporte,
                            nombre = licenciaInfo.nombre,
                            appellido_paterno = licenciaInfo.apellidoPaterno,
                            appellido_materno = licenciaInfo.apellidoMaterno,
                            rfc = licenciaInfo.rfc,
                            nacionalidad = licenciaInfo.nacionalidad,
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
                            curp = licenciaInfo.curp,
                            leyenda = licenciaInfo.leyenda,
                            leyenda2 = licenciaInfo.leyenda,
                            user_id = userId.toInt()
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
            licenseData != null -> licenseData!!.licencia.transporte
            dataStoreLicense != null -> dataStoreLicense!!.transporte
            else -> null
        }
        if (transporte == 3) showTransporteErrorDialog = true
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
            title = { Text("Tipo de licencia no válido", fontWeight = FontWeight.Bold, color = Color(0xFF9D2449)) },
            text = { Text("Esta licencia no es compatible con la aplicación. La aplicación se cerrará.") },
            confirmButton = {
                Button(
                    onClick = { (context as? Activity)?.finishAffinity() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9D2449))
                ) { Text("Aceptar") }
            }
        )
    }

    // ─── Scaffold ────────────────────────────────────────────────────────────
    Scaffold(bottomBar = { BottomBar(navController) }) { padding ->

        // ← CAMBIO CLAVE: si el diálogo de error está activo, no renderizar nada
        if (showTransporteErrorDialog) return@Scaffold

        if (expedienteMedico.toString() == "-1") {

            when {
                isLoadingScannedData || (loadState is LicenseLoadState.Loading && licenseData == null && dataStoreLicense == null) -> {
                    Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(64.dp), color = Color(0xFF9D2449), strokeWidth = 4.dp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Cargando tu licencia...", fontSize = 20.sp, textAlign = TextAlign.Center)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Esto tomará solo un momento.", textAlign = TextAlign.Center, color = Color.Gray)
                        }
                    }
                }

                loadState is LicenseLoadState.Error && licenseData == null && dataStoreLicense == null -> {
                    Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                            Icon(
                                painter = painterResource(id = android.R.drawable.ic_dialog_alert),
                                contentDescription = "Error",
                                modifier = Modifier.size(64.dp),
                                tint = Color(0xFF9D2449)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("No se pudo cargar tu licencia", fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = Color(0xFF9D2449))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(errorMessage.ifEmpty { "Error desconocido" }, textAlign = TextAlign.Center, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                onClick = { navController.popBackStack() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9D2449))
                            ) { Text("Volver") }
                        }
                    }
                }

                dataStoreLicense != null || licenseData != null -> {
                    LicenseContentScanned(
                        dataStoreLicense = dataStoreLicense,
                        licenseData = licenseData,
                        padding = padding
                    )
                }
            }

        } else {
            val shouldShowLocalOnly = updateFlag == 2 || apiFailed
            val effectiveLicense = if (shouldShowLocalOnly) localLicense else displayLicense

            when {
                updateFlag == 1 && !apiFailed && loadState is LicenseLoadState.Loading -> {
                    val currentDateTime = LocalDateTime.now()
                    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                    val fechaHoraString = currentDateTime.format(formatter)
                    Log.e("Actualizamos", "Actualizamos")

                    Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(modifier = Modifier.size(64.dp), color = Color(0xFF9D2449), strokeWidth = 4.dp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Actualizando tu licencia...", modifier = Modifier.padding(8.dp).fillMaxWidth(), fontSize = 28.sp, textAlign = TextAlign.Center)
                            Text("Esto tomará solo un momento.", modifier = Modifier.padding(8.dp).fillMaxWidth(), textAlign = TextAlign.Center)
                        }
                    }
                }

                updateFlag != 1 && loadState is LicenseLoadState.Loading && localLicense == null -> {
                    Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(modifier = Modifier.size(64.dp), color = Color(0xFF9D2449), strokeWidth = 4.dp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Cargando tu licencia", modifier = Modifier.padding(8.dp).fillMaxWidth(), fontSize = 32.sp, textAlign = TextAlign.Center)
                            Text("Esto tomará solo un momento.", modifier = Modifier.padding(8.dp).fillMaxWidth(), textAlign = TextAlign.Center)
                        }
                    }
                }

                loadState is LicenseLoadState.Error && effectiveLicense == null -> {
                    Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                            Icon(
                                painter = painterResource(id = android.R.drawable.ic_dialog_alert),
                                contentDescription = "Error",
                                modifier = Modifier.size(64.dp),
                                tint = Color(0xFF9D2449)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("No se pudo cargar tu licencia", fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = Color(0xFF9D2449))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(errorMessage, textAlign = TextAlign.Center, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                onClick = { navController.navigate("expediente_screen") },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9D2449))
                            ) { Text("Reintentar") }
                        }
                    }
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
}

// ─── Composable para licencia escaneada ──────────────────────────────────────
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
    fun tipoArticulo()   = "${dataStoreLicense?.tipoLicenciaArticulo ?: licenseData?.licencia?.tipoLicenciaArticulo ?: ""}"
    fun antiguedad()     = dataStoreLicense?.antiguedad ?: licenseData?.licencia?.antiguedad
    fun inicioVigencia() = dataStoreLicense?.inicioVigencia ?: licenseData?.licencia?.inicioVigencia
    fun finVigencia()    = dataStoreLicense?.finVigencia ?: licenseData?.licencia?.finVigencia
    fun nombreDirector() = "${dataStoreLicense?.nombreDirector ?: licenseData?.licencia?.nombreDirector ?: "N/A"}"
    fun cargoDirector()  = "${dataStoreLicense?.cargoDirector ?: licenseData?.licencia?.cargoDirector ?: "N/A"}"
    fun textValidez()    = dataStoreLicense?.textValidez ?: licenseData?.licencia?.textValidez
    fun validez()        = dataStoreLicense?.validez ?: licenseData?.licencia?.validez

    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_app), contentDescription = "Background",
            contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
        )

        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = padding.calculateTopPadding())) {

            Row(modifier = Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.Center) {
                Image(
                    painter = painterResource(R.drawable.bg_forms), contentDescription = "Logo",
                    contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth(0.7f).height(60.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Licencia Federal Digital", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9D2449))
                    Text(if (transporte() == 2) "De Conductor" else "", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9D2449))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                val profileImage = remember(imageBase64()) { base64ToImageBitmap(imageBase64()) }
                if (profileImage != null) {
                    Image(
                        bitmap = profileImage, contentDescription = "Foto del titular",
                        modifier = Modifier.size(height = 220.dp, width = 170.dp).padding(start = 22.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Image(
                        painter = painterResource(R.drawable.image_ic), contentDescription = "Foto por defecto",
                        modifier = Modifier.size(height = 220.dp, width = 170.dp).padding(start = 22.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(nombre(), fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }
            }

            Column(modifier = Modifier.fillMaxWidth().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                val firmaImage = remember(firmaBase64()) { base64ToImageBitmap(firmaBase64()) }
                if (firmaImage != null) {
                    Image(
                        bitmap = firmaImage, contentDescription = "Firma",
                        modifier = Modifier.size(height = 130.dp, width = 290.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Image(
                        painter = painterResource(R.drawable.image_ic), contentDescription = "Firma por defecto",
                        modifier = Modifier.size(height = 130.dp, width = 290.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Fit
                    )
                }
                Text("Firma", color = Color(0xFF9D2449), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }

            Spacer(Modifier.height(30.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Text(numLicencia(), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(8.dp))
                    Text("No.De Licencia", color = Color(0xFF9D2449), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Text(tipoLicencia(), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(8.dp))
                    Text("Tipo De Licencia", color = Color(0xFF9D2449), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
            }

            Spacer(Modifier.height(30.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Text(tipoArticulo(), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(8.dp))
                    Text("Categoría", color = Color(0xFF9D2449), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Text("${formatearFecha(antiguedad())}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(8.dp))
                    Text("Antigüedad", color = Color(0xFF9D2449), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
            }

            Spacer(Modifier.height(30.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Text(
                        "${formatearFecha(inicioVigencia())} - ${formatearFecha(finVigencia())}",
                        fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black,
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(8.dp)
                    )
                    Text("Vigencia", color = Color(0xFF9D2449), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
            }

            Spacer(Modifier.height(30.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Text("AUTORIZACIÓN", color = Color(0xFF9D2449), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    Text(nombreDirector(), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(8.dp))
                }
            }

            Spacer(Modifier.height(30.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Text(cargoDirector(), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(8.dp))
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text("${formatearFecha(textValidez())}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(8.dp))
                    Text("${formatearFecha(validez())}", fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(8.dp))
                }
            }

            Spacer(Modifier.height(120.dp))
        }
    }
}

// ─── Composable para licencia normal ─────────────────────────────────────────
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

    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_app), contentDescription = "Background",
            contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
        )

        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = padding.calculateTopPadding())) {

            Row(modifier = Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.Center) {
                Image(
                    painter = painterResource(R.drawable.bg_forms), contentDescription = "Logo",
                    contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth(0.7f).height(60.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Licencia Federal Digital", modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9D2449)
                    )
                    Text(
                        text = if (isFromApi) { if (licenseData!!.licencia.transporte == 2) "De Conductor" else "" }
                        else { if (localLicense?.transporte == 2) "De Conductor" else "" },
                        modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                        fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9D2449)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                val profileImage = remember(imageBase64) { base64ToImageBitmap(imageBase64) }
                if (profileImage != null) {
                    Image(
                        bitmap = profileImage, contentDescription = "Foto del titular",
                        modifier = Modifier.size(height = 220.dp, width = 170.dp).padding(start = 22.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Image(
                        painter = painterResource(R.drawable.image_ic), contentDescription = "Foto por defecto",
                        modifier = Modifier.size(height = 220.dp, width = 170.dp).padding(start = 22.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isFromApi) "${licenseData!!.licencia.nombre} ${licenseData.licencia.apellidoPaterno} ${licenseData.licencia.apellidoMaterno}"
                        else "${localLicense?.nombre} ${localLicense?.appellido_paterno} ${localLicense?.appellido_materno}",
                        fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
                    )
                }
            }

            Column(modifier = Modifier.fillMaxWidth().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                val firmaImage = remember(firmaBase64) { base64ToImageBitmap(firmaBase64) }
                if (firmaImage != null) {
                    Image(
                        bitmap = firmaImage, contentDescription = "Firma",
                        modifier = Modifier.size(height = 130.dp, width = 290.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Image(
                        painter = painterResource(R.drawable.image_ic), contentDescription = "Firma por defecto",
                        modifier = Modifier.size(height = 130.dp, width = 290.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Fit
                    )
                }
                Text("Firma", color = Color(0xFF9D2449), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }

            Spacer(Modifier.height(30.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Text(
                        if (isFromApi) licenseData!!.licencia.numLicencia ?: "N/A" else localLicense?.num_licencia ?: "N/A",
                        fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black,
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(8.dp)
                    )
                    Text("No.De Licencia", color = Color(0xFF9D2449), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Text(
                        if (isFromApi) licenseData!!.licencia.tipoLicencia ?: "N/A" else localLicense?.tipo_licencia ?: "N/A",
                        fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black,
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(8.dp)
                    )
                    Text("Tipo De Licencia", color = Color(0xFF9D2449), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
            }

            Spacer(Modifier.height(30.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Text(
                        if (isFromApi) "${licenseData!!.licencia.tipoLicenciaArticulo}" else "${localLicense?.tipo_licencia_articulo}",
                        fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black,
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(8.dp)
                    )
                    Text("Categoría", color = Color(0xFF9D2449), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Text(
                        if (isFromApi) "${formatearFecha(licenseData!!.licencia.antiguedad)}" else "${formatearFecha(localLicense?.antiguedad)}",
                        fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black,
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(8.dp)
                    )
                    Text("Antigüedad", color = Color(0xFF9D2449), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
            }

            Spacer(Modifier.height(30.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Text(
                        text = if (isFromApi) "${formatearFecha(licenseData!!.licencia.inicioVigencia)} - ${formatearFecha(licenseData.licencia.finVigencia)}"
                        else "${formatearFecha(localLicense?.inicio_vigencia)} - ${formatearFecha(localLicense?.fin_vigencia)}",
                        fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black,
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(8.dp)
                    )
                    Text("Vigencia", color = Color(0xFF9D2449), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
            }

            Spacer(Modifier.height(30.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Text("AUTORIZACIÓN", color = Color(0xFF9D2449), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    Text(
                        if (isFromApi) "${licenseData!!.licencia.nombreDirector}" else "${localLicense?.nombre_director}",
                        fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black,
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(8.dp)
                    )
                }
            }

            Spacer(Modifier.height(30.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Text(
                        if (isFromApi) "${licenseData!!.licencia.cargoDirector}" else "${localLicense?.cargo_director}",
                        fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black,
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(8.dp)
                    )
                }
            }

            Spacer(Modifier.height(30.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        if (isFromApi) "${formatearFecha(licenseData!!.licencia.textValidez)}" else "${formatearFecha(localLicense?.text_validez)}",
                        fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black,
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(8.dp)
                    )
                    Text(
                        if (isFromApi) formatearFecha(licenseData!!.licencia.validez) ?: "N/A" else formatearFecha(localLicense?.validez) ?: "N/A",
                        fontSize = 16.sp, fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(8.dp)
                    )
                }
            }

            Spacer(Modifier.height(120.dp))
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    if (value.isNotEmpty()) {
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9D2449), modifier = Modifier.width(140.dp))
            Text(value, fontSize = 14.sp, color = Color.Black, modifier = Modifier.weight(1f))
        }
    }
}

fun base64ToImageBitmap(base64: String?): ImageBitmap? {
    if (base64.isNullOrEmpty()) return null
    return try {
        val cleanBase64 = base64
            .replace("data:image/jpeg;base64,", "")
            .replace("data:image/jpg;base64,", "")
            .replace("data:image/png;base64,", "")
            .replace("\n", "").replace("\r", "").replace(" ", "").trim()
        val imageBytes = Base64.decode(cleanBase64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)?.asImageBitmap()
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun formatearFecha(fecha: String?): String {
    if (fecha.isNullOrEmpty()) return ""
    return try {
        LocalDate.parse(fecha, DateTimeFormatter.ofPattern("yyyy-MM-dd"))
            .format(DateTimeFormatter.ofPattern("dd/MM/yy"))
    } catch (e: Exception) {
        fecha
    }
}

@Preview(showBackground = true)
@Composable
fun showRailwayLicenseScreenPreview() {
    RailwayLicenseScreen(rememberNavController(), "1234")
}