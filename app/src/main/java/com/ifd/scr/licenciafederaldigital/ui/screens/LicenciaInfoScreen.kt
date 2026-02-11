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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.data.database.entity.LicenseEntity
import com.ifd.scr.licenciafederaldigital.data.database.entity.RemarkEntity
import com.ifd.scr.licenciafederaldigital.data.database.entity.UserEntity
import com.ifd.scr.licenciafederaldigital.data.model.Media
import com.ifd.scr.licenciafederaldigital.navigation.BottomBar
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.getEmail
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.getPIN
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.getPassword
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.getPhone
import com.ifd.scr.licenciafederaldigital.viewmodel.AddPinViewModelFactory
import com.ifd.scr.licenciafederaldigital.viewmodel.DataViewModel
import com.ifd.scr.licenciafederaldigital.viewmodel.LicenseViewModel
import com.ifd.scr.licenciafederaldigital.viewmodel.PinViewModel
import com.ifd.scr.licenciafederaldigital.viewmodel.LicenseLoadState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import mx.sct.licencia.getProtocol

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

    if (expedienteMedico.toString() == "-1") {
        LaunchedEffect(Unit) {
            savedProtocol = context.getProtocol()
            scannedData = parseProtocol(savedProtocol)
            Log.e("DataStore", "Protocolo guardado: $savedProtocol")
            Log.e("ParsedData", "Datos parseados: $scannedData")
        }
    }

    LaunchedEffect(Unit) {
        licenseViewModel.loadLocalLicense(userId = 1)
        val password = getPassword(context).first()
        Log.e("Expediente medico", expedienteMedico.toString())
        Log.e("Password", password.toString())

        if (password != null && expedienteMedico.toString() != "-1") {
            dataViewModel.getLicense(password, expedienteMedico)
        }
    }

    // Manejar cambios en loadState
    LaunchedEffect(loadState) {
        when (loadState) {
            is LicenseLoadState.Error -> {
                val error = loadState as LicenseLoadState.Error
                errorMessage = error.message
                showErrorDialog = true
                Log.e("RailwayLicenseScreen", "Error: ${error.message}, Code: ${error.code}")
            }
            else -> {

            }
        }
    }

    LaunchedEffect(licenseData) {
        val password = getPassword(context).first()
        val email = getEmail(context).first()
        val phone = getPhone(context).first()
        val pin = getPIN(context).first()

        licenseData?.let { data ->
            val licenciaInfo = data.licencia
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
                user_id = 1
            )

            Log.e("DATA CARGADA", licenciaInfo.toString())
            viewModel.insertInitialUser(
                UserEntity(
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

            val mediaData = Media(
                image = licenciaInfo.media.image,
                firma = licenciaInfo.media.firma
            )

            // Guardar licencia
            licenseViewModel.saveLicense(licenseEntity)

            // Guardar media
            Log.e("MEDIA", "Media data: $mediaData")
            licenseViewModel.saveMedia(mediaData)

            // Guardar remarks
            val remarkEntities: List<RemarkEntity> = buildList {
                licenciaInfo.observaciones?.let { obs ->
                    obs.LENTES?.let {
                        add(RemarkEntity(
                            id = 0,
                            name = "LENTES",
                            value = it,
                            license_id = 1
                        ))
                    }
                    obs.DIABETES?.let {
                        add(RemarkEntity(
                            id = 0,
                            name = "DIABETES",
                            value = it,
                            license_id = 1
                        ))
                    }
                    obs.HIPERTENSION?.let {
                        add(RemarkEntity(
                            id = 0,
                            name = "HIPERTENSION",
                            value = it,
                            license_id = 1
                        ))
                    }
                }
            }

            if (remarkEntities.isNotEmpty()) {
                licenseViewModel.saveRemarks(remarkEntities)
            } else {
                Log.e("REMARKS", "No hay observaciones para guardar")
            }
        }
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
            // Mostrar info al escanear
            Log.e("Datos de data store", expedienteMedico.toString())

            if (scannedData != null) {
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
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(height = 60.dp, width = 280.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(30.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                "Licencia Federal Digital",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF9D2449)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                "(Escaneada)",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Normal,
                                color = Color(0xFF9D2449)
                            )
                        }

                        Spacer(modifier = Modifier.height(30.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Imagen placeholder para licencia escaneada
                            Image(
                                painter = painterResource(R.drawable.image_ic),
                                contentDescription = "Foto escaneada",
                                modifier = Modifier
                                    .size(height = 220.dp, width = 170.dp)
                                    .padding(start = 22.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Crop
                            )

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Spacer(modifier = Modifier.height(20.dp))
                                Text("Categorías", color = Color(0xFF9D2449))
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = scannedData!!.nombre,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${scannedData!!.apellidoPaterno} ${scannedData!!.apellidoMaterno}",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(Modifier.height(30.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                Text(
                                    text = scannedData!!.inicioVigencia,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = Color.Black,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(8.dp)
                                )
                                Text(
                                    text = "Inicio",
                                    color = Color(0xFF9D2449),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                Text(
                                    text = scannedData!!.nacionalidad,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = Color.Black,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(8.dp)
                                )
                                Text(
                                    text = "Nacionalidad",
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
                                    text = "${scannedData!!.inicioVigencia} - ${scannedData!!.finVigencia}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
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

                            Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                Text(
                                    text = scannedData!!.numExpedienteMed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = Color.Black,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(8.dp)
                                )
                                Text(
                                    text = "Expediente Médico",
                                    color = Color(0xFF9D2449),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        Spacer(Modifier.height(30.dp))

                        // Información adicional
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White.copy(alpha = 0.9f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Información Adicional",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF9D2449)
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                InfoRow("CURP:", scannedData!!.curp)
                                InfoRow("RFC:", scannedData!!.rfc)
                                InfoRow("No. Licencia:", scannedData!!.numLicencia)
                                InfoRow("Tipo:", scannedData!!.tipoLicencia)
                                InfoRow("Lugar de Trámite:", scannedData!!.lugarTramite)

                                if (scannedData!!.observaciones.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Observaciones",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF9D2449)
                                    )
                                    Text(
                                        text = scannedData!!.observaciones.replace("-#-", "\n"),
                                        fontSize = 14.sp,
                                        color = Color.Black
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            } else {
                // Si no hay datos escaneados
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(64.dp),
                            color = Color(0xFF9D2449),
                            strokeWidth = 4.dp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Cargando información escaneada...",
                            textAlign = TextAlign.Center
                        )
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
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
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
                                    scope.launch {
                                        val password = getPassword(context).first()
                                        if (password != null) {
                                            dataViewModel.getLicense(password, expedienteMedico)
                                        }
                                    }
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
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(height = 60.dp, width = 280.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(30.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    "Licencia Federal Digital",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF9D2449)
                                )
                            }

                            Spacer(modifier = Modifier.height(30.dp))
                            Spacer(modifier = Modifier.height(30.dp))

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
                                        text = "",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp
                                    )
                                    Text(
                                        text = "",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp
                                    )
                                    Spacer(modifier = Modifier.height(20.dp))
                                    Text("Categorías", color = Color(0xFF9D2449))
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (licenseData != null) {
                                        licenseData!!.licencia.nombre ?: ""
                                    } else {
                                        localLicense?.nombre ?: ""
                                    },
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (licenseData != null) {
                                        "${licenseData!!.licencia.apellidoPaterno ?: ""} ${licenseData!!.licencia.apellidoMaterno ?: ""}"
                                    } else {
                                        "${localLicense?.appellido_paterno ?: ""} ${localLicense?.appellido_materno ?: ""}"
                                    },
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(Modifier.height(30.dp))

                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                    Text(
                                        text = if (licenseData != null) {
                                            licenseData!!.licencia.inicioVigencia ?: "N/A"
                                        } else {
                                            localLicense?.inicio_vigencia ?: "N/A"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )
                                    Text(
                                        text = "Inicio",
                                        color = Color(0xFF9D2449),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                    Text(
                                        text = if (licenseData != null) {
                                            licenseData!!.licencia.nacionalidad ?: "N/A"
                                        } else {
                                            localLicense?.nacionalidad ?: "N/A"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )
                                    Text(
                                        text = "Nacionalidad",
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
                                            "${licenseData!!.licencia.inicioVigencia} - ${licenseData!!.licencia.finVigencia}"
                                        } else {
                                            "${localLicense?.inicio_vigencia} - ${localLicense?.fin_vigencia}"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp,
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

                                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                    Text(
                                        text = if (licenseData != null) {
                                            licenseData!!.licencia.numExpedienteMed?.toString() ?: "N/A"
                                        } else {
                                            localLicense?.num_expediente_med ?: "N/A"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )
                                    Text(
                                        text = "Expediente Médico",
                                        color = Color(0xFF9D2449),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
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