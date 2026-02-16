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
import com.ifd.scr.licenciafederaldigital.data.model.Media
import com.ifd.scr.licenciafederaldigital.data.model.UserJWT
import com.ifd.scr.licenciafederaldigital.navigation.BottomBar
import com.ifd.scr.licenciafederaldigital.util.UserPrefs
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.getEmail
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.getPIN
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.getPassword
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.getPhone
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.saveLicenciaEscaneada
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
import com.ifd.scr.licenciafederaldigital.ui.dialogs.ErrorInfoDialog

// Data class para parsear el protocolo escaneado
data class ScannedLicenseData(
    val tipo: String = "",
    val nombre: String = "",
    val apellidoPaterno: String = "",
    val apellidoMaterno: String = "",
    val rfc: String = "",
    val curp: String = "",
    val nacionalidad: String = "",
    val numLicencia: String = "",
    val inicioVigencia: String = "",
    val finVigencia: String = "",
    val expedicion: String = "",
    val antiguedad: String = "",
    val leyenda: String = "",
    val validez: String = "",
    val tipoLicencia: String = "",
    val tipoLicenciaArticulo: String = "",
    val numExpedienteMed: String = "",
    val lugarTramite: String = "",
    val empresa: String = "",
    val capacidades: String = "",
    val textValidez: String = "",
    val nombreDirector: String = "",
    val cargoDirector: String = "",
    val leyenda2: String = "",
    val observaciones: String = ""
)

fun parseProtocol(protocol: String?): ScannedLicenseData? {
    if (protocol.isNullOrEmpty()) return null

    return try {
        val parts = protocol.split("|")
        if (parts.size < 10) return null

        ScannedLicenseData(
            tipo = parts.getOrNull(0) ?: "",
            nombre = parts.getOrNull(1) ?: "",
            apellidoPaterno = parts.getOrNull(2) ?: "",
            apellidoMaterno = parts.getOrNull(3) ?: "",
            rfc = parts.getOrNull(4) ?: "",
            curp = parts.getOrNull(5) ?: "",
            nacionalidad = parts.getOrNull(6) ?: "",
            numLicencia = parts.getOrNull(7) ?: "",
            inicioVigencia = parts.getOrNull(8) ?: "",
            finVigencia = parts.getOrNull(9) ?: "",
            expedicion = parts.getOrNull(10) ?: "",
            antiguedad = parts.getOrNull(11) ?: "",
            leyenda = parts.getOrNull(12) ?: "",
            validez = parts.getOrNull(13) ?: "",
            tipoLicencia = parts.getOrNull(14) ?: "",
            tipoLicenciaArticulo = parts.getOrNull(15) ?: "",
            numExpedienteMed = parts.getOrNull(16) ?: "",
            lugarTramite = parts.getOrNull(17) ?: "",
            empresa = parts.getOrNull(18) ?: "",
            capacidades = parts.getOrNull(19) ?: "",
            textValidez = parts.getOrNull(20) ?: "",
            nombreDirector = parts.getOrNull(21) ?: "",
            cargoDirector = parts.getOrNull(22) ?: "",
            leyenda2 = parts.getOrNull(23) ?: "",
            observaciones = parts.getOrNull(24) ?: ""
        )
    } catch (e: Exception) {
        Log.e("ParseProtocol", "Error al parsear protocolo: ${e.message}")
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RailwayLicenseScreen(
    navController: NavHostController,
    expedienteMedico: String?
) {

    val database: AppDatabase = AppDatabase.getDatabase(LocalContext.current)
    val dataViewModel: DataViewModel = viewModel()
    val licenseData by dataViewModel.licenceResult.collectAsState()
    val response by dataViewModel.response.collectAsState()
    val loadState by dataViewModel.loadState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val licenseViewModel: LicenseViewModel = viewModel(
        factory = LicenseViewModel.LicenseViewModelFactory(database)
    )
    val localLicenseWithMedia by licenseViewModel.localLicenseWithMedia.collectAsState()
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

    // Estados para verificar datos existentes en DataStore
    var dataStoreLicense by remember { mutableStateOf<com.ifd.scr.licenciafederaldigital.data.model.Licencia?>(null) }
    var hasCheckedDataStore by remember { mutableStateOf(false) }
    val activity = LocalContext.current as Activity
    var showDialog by remember { mutableStateOf(false) }
    BackHandler {
        activity.finishAffinity()
    }
    // Primero cargar datos locales
    LaunchedEffect(Unit) {
        licenseViewModel.loadLocalLicense(userId = 1)
    }

    // Verificar si hay datos en DataStore para licencias escaneadas
    if (expedienteMedico.toString() == "-1") {
        LaunchedEffect(Unit) {
            savedProtocol = context.getProtocol()
            scannedData = parseProtocol(savedProtocol)

            // Verificar si ya existe licencia escaneada guardada
            val existingScannedLicense = UserPrefs.getLicenciaScan(context).first()
            dataStoreLicense = existingScannedLicense
            hasCheckedDataStore = true

            Log.e("DataStore", "Protocolo guardado: $savedProtocol")
            Log.e("ParsedData", "Datos parseados: $scannedData")
            Log.e("DataStore", "Licencia escaneada existente: ${existingScannedLicense != null}")
        }

        // Solo hacer peticiones API si NO hay datos locales NI en DataStore
        LaunchedEffect(localLicense, scannedData, hasCheckedDataStore, dataStoreLicense) {
            if (hasCheckedDataStore && localLicense == null && dataStoreLicense == null && scannedData != null) {
                val data = scannedData!!
                if (data.curp.isNotEmpty() && data.numExpedienteMed.isNotEmpty()) {
                    isLoadingScannedData = true
                    try {
                        Log.e("API_REQUEST", "Obteniendo token con CURP: ${data.curp} y Expediente: ${data.numExpedienteMed}")
                        dataViewModel.getToken(data.curp, data.numExpedienteMed)
                    } catch (e: Exception) {
                        Log.e("ScannedDataAPI", "Error al obtener token: ${e.message}")
                        errorMessage = "Error al cargar los datos: ${e.message}"
                        isLoadingScannedData = false
                    }
                } else {
                    Log.e("ScannedDataAPI", "Datos insuficientes en el protocolo escaneado")
                }
            } else if (localLicense != null) {
                Log.e("ScannedDataAPI", "Datos locales ya existen, no se hará petición API")
            } else if (dataStoreLicense != null) {
                Log.e("ScannedDataAPI", "Datos en DataStore ya existen, no se hará petición API")
            }
        }

        // Observar el token y ejecutar segunda petición cuando esté disponible
        val token by dataViewModel.token.collectAsState()
        LaunchedEffect(response) {
            Log.e("Response Valid", response.toString())
            if (response == false) {

                showDialog = true
            }
        }
        LaunchedEffect(token, localLicense, dataStoreLicense) {
            if (token != null && token!!.isNotEmpty() && scannedData != null && localLicense == null && dataStoreLicense == null) {
                try {
                    Log.e("API_REQUEST", "Token obtenido: $token")
                    Log.e("API_REQUEST", "Obteniendo licencia con expediente: ${scannedData!!.numExpedienteMed}")

                    Log.e("Apellido P", scannedData!!.apellidoPaterno.toString())
                    Log.e("Apellido M", scannedData!!.apellidoMaterno.toString())


                    dataViewModel.validJWT(
                        userJWT = UserJWT(
                            nombre = scannedData!!.nombre.toString(),
                            apellidop = scannedData!!.apellidoPaterno.toString(),
                            apellidom = scannedData!!.apellidoMaterno
                        )
                    )



                } catch (e: Exception) {
                    Log.e("ScannedDataAPI", "Error al obtener licencia: ${e.message}")
                    errorMessage = "Error al cargar la licencia: ${e.message}"
                    isLoadingScannedData = false
                }
            }
        }
    } else {
        // Para expedientes normales (no escaneados)
        LaunchedEffect(localLicense) {
            val password = getPassword(context).first()
            Log.e("Expediente medico", expedienteMedico.toString())
            Log.e("Password", password.toString())

            // Solo hacer petición si NO hay datos locales
            if (password != null && expedienteMedico != null && localLicense == null) {
                Log.e("RailwayLicenseScreen", "No hay datos locales, haciendo petición API")
                dataViewModel.getLicense(password, expedienteMedico)
            } else if (localLicense != null) {
                Log.e("RailwayLicenseScreen", "Datos locales encontrados, no se hará petición API")
            }
        }
    }

    // Validar transporte == 3 desde licenseData o dataStoreLicense
    LaunchedEffect(licenseData, dataStoreLicense) {

        val transporte = when {
            licenseData != null -> licenseData!!.licencia.transporte
            dataStoreLicense != null -> dataStoreLicense!!.transporte
            else -> null
        }

        if (transporte == 3) {
            showTransporteErrorDialog = true
            Log.e("TRANSPORTE_VALIDATION", "⚠️ Transporte = 3 detectado. No se guardará en BD local.")
        }
    }

    // Manejar cambios en loadState
    LaunchedEffect(loadState) {
        when (loadState) {
            is LicenseLoadState.Error -> {
                val error = loadState as LicenseLoadState.Error
                errorMessage = error.message
                showErrorDialog = false
                Log.e("RailwayLicenseScreen", "Error: ${error.message}, Code: ${error.code}")
            }
            else -> {

            }
        }
    }

    // Guardar en DataStore solo si no existe previamente Y transporte != 3
    LaunchedEffect(licenseData, dataStoreLicense) {
        if (expedienteMedico.toString() == "-1") {
            Log.e("ROOM", "Licencia escaneada → NO se guarda en BD local")

            // Validar que transporte NO sea 3 antes de guardar
            val transporte = licenseData?.licencia?.transporte
            if (transporte == 3) {
                Log.e("TRANSPORTE_VALIDATION", "⚠️ Transporte = 3. NO se guardará nada.")
                return@LaunchedEffect
            }

            // Solo guardar si no hay datos previos
            if (dataStoreLicense == null) {
                licenseData?.let { data ->
                    scope.launch {
                        UserPrefs.saveLicenciaEscaneada(context, data.licencia)
                        setLicencia(context, data.licencia.toString())
                        saveLicenciaScan(context, data.licencia)
                        Log.e("DataStore", "✅ Licencia escaneada guardada por primera vez")
                    }
                } ?: run {
                    Log.e("NULL", "licenseData es NULL → no se puede guardar")
                }
            } else {
                Log.e("DataStore", "⚠️ Ya existe licencia escaneada, no se sobrescribe")
            }
        } else {
            val password = getPassword(context).first()
            val email = getEmail(context).first()
            val phone = getPhone(context).first()
            val pin = getPIN(context).first()

            licenseData?.let { data ->
                scope.launch(Dispatchers.IO) {
                    try {
                        val licenciaInfo = data.licencia

                        // PASO 1: Insertar usuario y obtener su ID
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
                        Log.e("ROOM", "Usuario insertado con ID: $userId")

                        // PASO 2: Insertar licencia con el user_id correcto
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
                        Log.e("ROOM", "Licencia guardada con ID: $licenseId")

                        // PASO 3: Guardar media con el license_id correcto
                        val mediaData = Media(
                            image = licenciaInfo.media.image,
                            firma = licenciaInfo.media.firma
                        )
                        licenseViewModel.saveMedia(mediaData, licenseId)
                        Log.e("ROOM", "Media guardada")

                        // PASO 4: Guardar remarks con el license_id correcto
                        val remarkEntities: List<RemarkEntity> = buildList {
                            licenciaInfo.observaciones?.let { obs ->
                                obs.LENTES?.let {
                                    add(RemarkEntity(0, "LENTES", it, licenseId.toInt()))
                                }
                                obs.DIABETES?.let {
                                    add(RemarkEntity(0, "DIABETES", it, licenseId.toInt()))
                                }
                                obs.HIPERTENSION?.let {
                                    add(RemarkEntity(0, "HIPERTENSION", it, licenseId.toInt()))
                                }
                            }
                        }

                        if (remarkEntities.isNotEmpty()) {
                            licenseViewModel.saveRemarks(remarkEntities)
                            Log.e("ROOM", "Remarks guardados: ${remarkEntities.size}")
                        }

                        Log.e("ROOM", "✅ Todos los datos guardados exitosamente")

                    } catch (e: Exception) {
                        Log.e("ROOM_ERROR", "❌ Error al guardar en BD: ${e.message}", e)
                    }
                }
            }
        }

        isLoadingScannedData = false
    }

    // Mostrar datos de DataStore si existen
    LaunchedEffect(Unit) {
        if (expedienteMedico.toString() == "-1") {
            val existingLicense = UserPrefs.getLicenciaScan(context).first()
            Log.e("Licencia escaneada en DataStore:", existingLicense?.toString() ?: "NULL")
        }
    }

    // Diálogo de error de transporte = 3
    if (showTransporteErrorDialog) {
        AlertDialog(
            onDismissRequest = { /* No permitir cerrar sin presionar botón */ },
            title = {
                Text(
                    text = "Tipo de licencia no válido",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9D2449)
                )
            },
            text = {
                Text(text = "Esta licencia no es compatible con la aplicación. La aplicación se cerrará.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        // Cerrar la aplicación
                        (context as? Activity)?.finishAffinity()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF9D2449)
                    )
                ) {
                    Text("Aceptar")
                }
            }
        )
    }

    // Diálogo de error
    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = {
                showErrorDialog = false
                dataViewModel.resetState()
            },
            title = {
                Text(
                    text = "Error al cargar licencia",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9D2449)
                )
            },
            text = {
                Text(text = errorMessage)
            },
            confirmButton = {
                Button(
                    onClick = {
                        showErrorDialog = false
                        dataViewModel.resetState()
                        navController.navigate("expediente_screen")
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF9D2449)
                    )
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                if (localLicense != null) {
                    TextButton(onClick = {
                        showErrorDialog = false
                        dataViewModel.resetState()
                    }) {
                        Text("Ver licencia local", color = Color(0xFF9D2449))
                    }
                }
            }
        )
    }

    Scaffold(
        bottomBar = { BottomBar(navController) }
    ) { padding ->

        if (expedienteMedico.toString() == "-1") {
            // Mostrar licencia desde API (después del escaneo)
            Log.e("Datos de data store", expedienteMedico.toString())

            when {
                // Mostrar loading mientras se cargan los datos
                isLoadingScannedData || (loadState is LicenseLoadState.Loading && licenseData == null && localLicense == null && dataStoreLicense == null) -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(64.dp),
                                color = Color(0xFF9D2449),
                                strokeWidth = 4.dp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Cargando tu licencia...",
                                fontSize = 20.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Esto tomará solo un momento.",
                                textAlign = TextAlign.Center,
                                color = Color.Gray
                            )
                        }
                    }
                }

                // Mostrar error si falla la carga y no hay datos locales ni en DataStore
                loadState is LicenseLoadState.Error && licenseData == null && localLicense == null && dataStoreLicense == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = android.R.drawable.ic_dialog_alert),
                                contentDescription = "Error",
                                modifier = Modifier.size(64.dp),
                                tint = Color(0xFF9D2449)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "No se pudo cargar tu licencia",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = Color(0xFF9D2449)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = errorMessage.ifEmpty { "Error desconocido" },
                                textAlign = TextAlign.Center,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                onClick = {
                                    navController.popBackStack()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF9D2449)
                                )
                            ) {
                                Text("Volver")
                            }
                        }
                    }
                }

                // Mostrar licencia (obtenida de API, DataStore o local)
                licenseData != null || localLicense != null || dataStoreLicense != null -> {
                    Box(Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.bg_app),
                            contentDescription = "Background",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(top = padding.calculateTopPadding())
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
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

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "Licencia Federal Digital",
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF9D2449)
                                    )
                                    Text(
                                        text = when {
                                            licenseData?.licencia?.transporte == 2 -> "De Conductor"
                                            dataStoreLicense?.transporte == 2 -> "De Conductor"
                                            else -> ""
                                        },
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF9D2449)
                                    )
                                }
                            }


                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val imageBase64 = when {
                                    licenseData != null -> licenseData!!.licencia.media.image.base64
                                    dataStoreLicense != null -> dataStoreLicense!!.media.image.base64
                                    else -> imageMedia?.value
                                }

                                val profileImage = remember(imageBase64) {
                                    base64ToImageBitmap(imageBase64)
                                }

                                if (profileImage != null) {
                                    Image(
                                        bitmap = profileImage,
                                        contentDescription = "Foto del titular",
                                        modifier = Modifier
                                            .size(height = 220.dp, width = 170.dp)
                                            .padding(start = 22.dp)
                                            .clip(RoundedCornerShape(16.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(R.drawable.image_ic),
                                        contentDescription = "Foto por defecto",
                                        modifier = Modifier
                                            .size(height = 220.dp, width = 170.dp)
                                            .padding(start = 22.dp)
                                            .clip(RoundedCornerShape(16.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = when {
                                            licenseData != null -> "${licenseData!!.licencia.nombre} ${licenseData!!.licencia.apellidoPaterno} ${licenseData!!.licencia.apellidoMaterno}"
                                            dataStoreLicense != null -> "${dataStoreLicense!!.nombre} ${dataStoreLicense!!.apellidoPaterno} ${dataStoreLicense!!.apellidoMaterno}"
                                            else -> "${localLicense?.nombre} ${localLicense?.appellido_paterno} ${localLicense?.appellido_materno}"
                                        },
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                val imageBase64 = when {
                                    licenseData != null -> licenseData!!.licencia.media.firma.base64
                                    dataStoreLicense != null -> dataStoreLicense!!.media.firma.base64
                                    else -> firmaMedia?.value
                                }
                                val profileImage = remember(imageBase64) {
                                    base64ToImageBitmap(imageBase64)
                                }

                                if (profileImage != null) {
                                    Image(
                                        bitmap = profileImage,
                                        contentDescription = "Firma",
                                        modifier = Modifier
                                            .size(height = 130.dp, width = 290.dp)
                                            .clip(RoundedCornerShape(16.dp)),
                                        contentScale = ContentScale.Fit
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(R.drawable.image_ic),
                                        contentDescription = "Firma por defecto",
                                        modifier = Modifier
                                            .size(height = 130.dp, width = 290.dp)
                                            .clip(RoundedCornerShape(16.dp)),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                                Text(
                                    text = "Firma",
                                    color = Color(0xFF9D2449),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }


                            Spacer(Modifier.height(30.dp))

                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                    Text(
                                        text = when {
                                            licenseData != null -> licenseData!!.licencia.numLicencia ?: "N/A"
                                            dataStoreLicense != null -> dataStoreLicense!!.numLicencia ?: "N/A"
                                            else -> localLicense?.num_licencia ?: "N/A"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )
                                    Text(
                                        text = "No.De Licencia",
                                        color = Color(0xFF9D2449),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                    Text(
                                        text = when {
                                            licenseData != null -> licenseData!!.licencia.tipoLicencia ?: "N/A"
                                            dataStoreLicense != null -> dataStoreLicense!!.tipoLicencia ?: "N/A"
                                            else -> localLicense?.tipo_licencia ?: "N/A"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )
                                    Text(
                                        text = "Tipo De Licencia",
                                        color = Color(0xFF9D2449),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            Spacer(Modifier.height(30.dp))

                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                    Text(
                                        text = when {
                                            licenseData != null -> "${licenseData!!.licencia.tipoLicenciaArticulo}"
                                            dataStoreLicense != null -> "${dataStoreLicense!!.tipoLicenciaArticulo}"
                                            else -> "${localLicense?.tipo_licencia_articulo}"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )
                                    Text(
                                        text = "Categoría",
                                        color = Color(0xFF9D2449),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                    Text(
                                        text = when {
                                            licenseData != null -> "${formatearFecha(licenseData!!.licencia.antiguedad)}"
                                            dataStoreLicense != null -> "${formatearFecha(dataStoreLicense!!.antiguedad)}"
                                            else -> "${formatearFecha(localLicense?.antiguedad)}"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )
                                    Text(
                                        text = "Antigüedad",
                                        color = Color(0xFF9D2449),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            Spacer(Modifier.height(30.dp))

                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                    Text(
                                        text = when {
                                            licenseData != null -> "${ formatearFecha(licenseData!!.licencia.inicioVigencia)} - ${formatearFecha(licenseData!!.licencia.finVigencia)}" ?: "N/A"
                                            dataStoreLicense != null -> "${formatearFecha(dataStoreLicense!!.inicioVigencia)} - ${formatearFecha(dataStoreLicense!!.finVigencia)}" ?: "N/A"
                                            else -> "N/A"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )
                                    Text(
                                        text = "Vigencia",
                                        color = Color(0xFF9D2449),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }


                            }
                            Spacer(Modifier.height(30.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                    Text(
                                        text = "AUTORIZACIÓN",
                                        color = Color(0xFF9D2449),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        text = if (licenseData != null) {
                                            "${licenseData?.licencia?.nombreDirector}" ?: "N/A"
                                        } else {
                                            "${localLicense?.nombre_director}" ?: "N/A"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )

                                }
                            }
                            Spacer(Modifier.height(30.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                    Text(
                                        text = if (licenseData != null) {
                                            "${licenseData?.licencia?.cargoDirector}" ?: "N/A"
                                        } else {
                                            "${localLicense?.cargo_director}" ?: "N/A"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )

                                }
                            }


                            Spacer(Modifier.height(10.dp))

                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = when {
                                            licenseData != null -> "${formatearFecha(licenseData!!.licencia.textValidez)}" ?: "N/A"
                                            dataStoreLicense != null -> "${formatearFecha(dataStoreLicense!!.textValidez)}" ?: "N/A"
                                            else -> "${formatearFecha(localLicense?.text_validez)}" ?: "N/A"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )
                                    Text(
                                        text = when {
                                            licenseData != null -> "${formatearFecha(licenseData!!.licencia.validez)}" ?: "N/A"
                                            dataStoreLicense != null -> "${formatearFecha(dataStoreLicense!!.validez)}" ?: "N/A"
                                            else -> "${localLicense?.validez}" ?: "N/A"
                                        },
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.height(120.dp))
                        }
                    }
                }
            }
        } else {
            when {
                // Mostrar loading solo si está cargando y no hay datos locales
                loadState is LicenseLoadState.Loading && localLicense == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(64.dp),
                                color = Color(0xFF9D2449),
                                strokeWidth = 4.dp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Cargando tu licencia",
                                modifier = Modifier
                                    .padding(8.dp)
                                    .fillMaxWidth(),
                                fontSize = 32.sp,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Esto tomará solo un momento.",
                                modifier = Modifier
                                    .padding(8.dp)
                                    .fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Mostrar error si no hay datos locales ni de API
                loadState is LicenseLoadState.Error && localLicense == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = android.R.drawable.ic_dialog_alert),
                                contentDescription = "Error",
                                modifier = Modifier.size(64.dp),
                                tint = Color(0xFF9D2449)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "No se pudo cargar tu licencia",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = Color(0xFF9D2449)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = errorMessage,
                                textAlign = TextAlign.Center,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                onClick = {
                                    navController.navigate("expediente_screen")
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF9D2449)
                                )
                            ) {
                                Text("Reintentar")
                            }
                        }
                    }
                }

                // Mostrar licencia (local o de API)
                displayLicense != null -> {
                    Box(Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.bg_app),
                            contentDescription = "Background",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(top = padding.calculateTopPadding())
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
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

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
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
                                        text = if (localLicense?.transporte == 2) "De Conductor" else "",
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF9D2449)
                                    )
                                }


                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val imageBase64 = if (licenseData != null) {
                                    licenseData!!.licencia.media.image.base64
                                } else {
                                    imageMedia?.value
                                }
                                Log.e("IMAGE", "Source: ${if (licenseData != null) "API" else "LOCAL DB"}")

                                val profileImage = remember(imageBase64) {
                                    base64ToImageBitmap(imageBase64)
                                }

                                if (profileImage != null) {
                                    Image(
                                        bitmap = profileImage,
                                        contentDescription = "Foto del titular",
                                        modifier = Modifier
                                            .size(height = 220.dp, width = 170.dp)
                                            .padding(start = 22.dp)
                                            .clip(RoundedCornerShape(16.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(R.drawable.image_ic),
                                        contentDescription = "Foto por defecto",
                                        modifier = Modifier
                                            .size(height = 220.dp, width = 170.dp)
                                            .padding(start = 22.dp)
                                            .clip(RoundedCornerShape(16.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (licenseData != null) {
                                            "${licenseData!!.licencia.nombre} ${licenseData!!.licencia.apellidoPaterno} ${licenseData!!.licencia.apellidoMaterno}" ?: ""
                                        } else {
                                            "${localLicense?.nombre} ${localLicense?.appellido_paterno} ${localLicense?.appellido_materno}" ?: ""
                                        },
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {

                                val imageBase64 = if (licenseData != null) {
                                    licenseData!!.licencia.media.firma.base64
                                } else {
                                    firmaMedia?.value
                                }
                                val profileImage = remember(imageBase64) {
                                    base64ToImageBitmap(imageBase64)
                                }

                                if (profileImage != null) {
                                    Image(
                                        bitmap = profileImage,
                                        contentDescription = "Foto del titular",
                                        modifier = Modifier
                                            .size(height = 130.dp, width = 290.dp)
                                            .clip(RoundedCornerShape(16.dp)),
                                        contentScale = ContentScale.Fit
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(R.drawable.image_ic),
                                        contentDescription = "Foto por defecto",
                                        modifier = Modifier
                                            .size(height = 130.dp, width = 290.dp)
                                            .clip(RoundedCornerShape(16.dp)),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                                Text(
                                    text = "Firma",
                                    color = Color(0xFF9D2449),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )

                            }

                            Spacer(Modifier.height(30.dp))

                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                    Text(
                                        text = if (licenseData != null) {
                                            licenseData!!.licencia.numLicencia ?: "N/A"
                                        } else {
                                            localLicense?.num_licencia ?: "N/A"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )
                                    Text(
                                        text = "No.De Licencia",
                                        color = Color(0xFF9D2449),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                    Text(
                                        text = if (licenseData != null) {
                                            licenseData!!.licencia.tipoLicencia ?: "N/A"
                                        } else {
                                            localLicense?.tipo_licencia ?: "N/A"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )
                                    Text(
                                        text = "Tipo De Licencia",
                                        color = Color(0xFF9D2449),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            Spacer(Modifier.height(30.dp))

                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                    Text(
                                        text = if (licenseData != null) {
                                            "${licenseData!!.licencia.tipoLicenciaArticulo}"
                                        } else {
                                            "${localLicense?.tipo_licencia_articulo}"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )
                                    Text(
                                        text = "Categoría",
                                        color = Color(0xFF9D2449),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                    Text(
                                        text = if (licenseData != null) {
                                            "${formatearFecha(licenseData!!.licencia.antiguedad)}"
                                        } else {
                                            "${formatearFecha(localLicense?.antiguedad)}"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )
                                    Text(
                                        text = "Antigüedad",
                                        color = Color(0xFF9D2449),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            Spacer(Modifier.height(30.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                    Text(
                                        text = if (licenseData != null) {
                                            "${formatearFecha(licenseData?.licencia?.inicioVigencia)} - ${
                                                formatearFecha(
                                                    licenseData?.licencia?.finVigencia
                                                )
                                            } " ?: "N/A"
                                        } else {
                                            "${formatearFecha(localLicense?.inicio_vigencia)} - ${
                                                formatearFecha(
                                                    localLicense?.fin_vigencia
                                                )
                                            } " ?: "N/A"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )
                                    Text(
                                        text = "Vigencia",
                                        color = Color(0xFF9D2449),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }


                            Spacer(Modifier.height(30.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                    Text(
                                        text = "AUTORIZACIÓN",
                                        color = Color(0xFF9D2449),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        text = if (licenseData != null) {
                                            "${licenseData?.licencia?.nombreDirector}" ?: "N/A"
                                        } else {
                                            "${localLicense?.nombre_director}" ?: "N/A"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )

                                }
                            }
                            Spacer(Modifier.height(30.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                    Text(
                                        text = if (licenseData != null) {
                                            "${licenseData?.licencia?.cargoDirector}" ?: "N/A"
                                        } else {
                                            "${localLicense?.cargo_director}" ?: "N/A"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )

                                }
                            }
                            Spacer(Modifier.height(30.dp))

                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = if (licenseData != null) {
                                            "${formatearFecha(licenseData!!.licencia.textValidez)}" ?: "N/A"
                                        } else {
                                            "${formatearFecha(localLicense?.text_validez)}" ?: "N/A"

                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )
                                    Text(
                                        text = if (licenseData != null) {
                                            formatearFecha(licenseData!!.licencia.validez) ?: "N/A"
                                        } else {
                                            formatearFecha(localLicense?.validez) ?: "N/A"
                                        },

                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )
                                }

                            }
                            Spacer(Modifier.height(120.dp))
                        }
                    }
                }
            }
        }
    }

    if(showDialog == true){
        BackHandler(enabled = true) {

        }
        ErrorInfoDialog(
            showDialog = showDialog,
            navController = navController
        )
    }
}


@Composable
fun InfoRow(label: String, value: String) {
    if (value.isNotEmpty()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF9D2449),
                modifier = Modifier.width(140.dp)
            )
            Text(
                text = value,
                fontSize = 14.sp,
                color = Color.Black,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

fun base64ToImageBitmap(base64: String?): ImageBitmap? {
    if (base64.isNullOrEmpty()) {
        Log.e("Base64ToImageBitmap", "Base64 string is null or empty")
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

        if (bitmap == null) {
            val options = BitmapFactory.Options()
            options.inJustDecodeBounds = true
            BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size, options)
            return null
        }

        val imageBitmap = bitmap.asImageBitmap()
        imageBitmap
    } catch (e: IllegalArgumentException) {
        null
    } catch (e: OutOfMemoryError) {
        null
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }

}



fun formatearFecha(fecha: String?): String {
    if (fecha.isNullOrEmpty()) return ""

    return try {
        val entrada = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val salida = DateTimeFormatter.ofPattern("dd/MM/yy")

        LocalDate.parse(fecha, entrada).format(salida)
    } catch (e: Exception) {
        fecha
    }
}


@Preview(showBackground = true)
@Composable
fun showRailwayLicenseScreenPreview() {
    RailwayLicenseScreen(rememberNavController(), "1234")
}