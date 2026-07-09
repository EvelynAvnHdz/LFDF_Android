package com.ifd.scr.licenciafederaldigital.ui.screens

import android.app.Activity
import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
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
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.data.database.entity.LicenseEntity
import com.ifd.scr.licenciafederaldigital.data.model.Licencia
import com.ifd.scr.licenciafederaldigital.navigation.BottomBar
import com.ifd.scr.licenciafederaldigital.ui.components.ScanBackButton
import com.ifd.scr.licenciafederaldigital.ui.theme.patria
import com.ifd.scr.licenciafederaldigital.util.LZString
import com.ifd.scr.licenciafederaldigital.util.LZStringJS
import com.ifd.scr.licenciafederaldigital.util.UserPrefs
import com.ifd.scr.licenciafederaldigital.viewmodel.LicenseViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mx.sct.licencia.ferroviaria.R
import mx.sct.licencia.ScanQR
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ── Paleta unificada ────────────────────────────────────────
private val NeutralBlackQR = Color(0xFF161A1D)
private val BurgundyQR     = Color(0xFF611232)
private val CoolGrayQR     = Color(0xFF98989A)
private val GoldQR         = Color(0xFFA57F2C)

@Composable
fun QRCodeView(
    navController: NavHostController,
) {
    val context = LocalContext.current
    val database = AppDatabase.getDatabase(context)

    val licenseViewModel: LicenseViewModel = viewModel(
        factory = LicenseViewModel.LicenseViewModelFactory(database)
    )
    val activity = LocalContext.current as Activity

    // ── Destino de regreso según autenticación ──────────
    var backDestination by remember { mutableStateOf("home") }

    LaunchedEffect(Unit) {
        val db = AppDatabase.getDatabase(context)
        val pin = db.userDao().pinDao()?.pin
        backDestination = if (pin != null) "login_pin" else "home"
    }

    val isScanSession by UserPrefs.isScanSession(context).collectAsState(initial = false)

    val localLicenseWithMedia by licenseViewModel.localLicenseWithMedia.collectAsState()
    val dataStoreLicense by UserPrefs.getLicenciaScan(context).collectAsState(initial = null)
    val dataStoreTime by UserPrefs.getTime(context).collectAsState(initial = "")

    val currentDate by remember(dataStoreTime) {
        derivedStateOf { parseDateFromDataStore(dataStoreTime) }
    }
    val currentTime by remember(dataStoreTime) {
        derivedStateOf { parseTimeFromDataStore(dataStoreTime) }
    }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        UserPrefs.clearUpdate(context)
        UserPrefs.setUpdate(context, "2")
        licenseViewModel.loadLocalLicense(userId = 1)
    }

    // Determina la fuente del QR
    val isFromDataStore = dataStoreLicense != null

    val protocol: String? = when {
        dataStoreLicense != null -> {
            Log.d("QR_DEBUG", "Generando QR desde DATASTORE")
            scope.launch { UserPrefs.clearTime(context) }
            generateQRDataPipeFormatFromDataStore(dataStoreLicense!!)
        }
        localLicenseWithMedia != null -> {
            Log.d("QR_DEBUG", "Generando QR desde BD LOCAL")
            generateQRDataPipeFormat(localLicenseWithMedia!!.license)
        }
        else -> null
    }

    // ── QR bitmap generado asíncronamente ──────────────
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isGeneratingQR by remember { mutableStateOf(false) }

    LaunchedEffect(protocol) {
        if (protocol != null) {
            isGeneratingQR = true
            qrBitmap = withContext(Dispatchers.Default) {
                val payload = compressQRData(protocol!!)
                Log.d("QR_DEBUG", "PROTOCOLO PLANO:\n$protocol")
                Log.d("QR_DEBUG", "QR PAYLOAD:\n$payload")
                createQRBitmap(payload)
            }
            isGeneratingQR = false
        }
    }

    Scaffold(
        bottomBar = { BottomBar(navController) },
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->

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

        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {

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

            if (protocol == null || isGeneratingQR) {
                // ── Loading state homologado ──
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(56.dp),
                        color = BurgundyQR,
                        strokeWidth = 3.dp
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = if (isGeneratingQR) "Generando QR…" else "Cargando datos de la licencia…",
                        fontFamily = patria,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = BurgundyQR
                    )
                }
            } else {
                val qrBitmapVal = qrBitmap ?: return@Box

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp),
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
                        text = "Código QR",
                        fontFamily = patria,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = BurgundyQR,
                        textAlign = TextAlign.Center
                    )

                    // Separador dorado
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .size(width = 48.dp, height = 2.dp)
                            .background(GoldQR, RoundedCornerShape(1.dp))
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Presenta este código para validar tu licencia",
                        fontSize = 13.sp,
                        color = CoolGrayQR,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // 🔹 QR EN CONTENEDOR
                    Box(
                        modifier = Modifier
                            .shadow(
                                elevation = 12.dp,
                                shape = RoundedCornerShape(20.dp),
                                ambientColor = NeutralBlackQR,
                                spotColor = NeutralBlackQR
                            )
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White)
                            .padding(16.dp)
                    ) {
                        Image(
                            bitmap = qrBitmapVal.asImageBitmap(),
                            contentDescription = "Código QR",
                            modifier = Modifier.size(300.dp)
                        )
                    }

                    // Solo muestra fecha y hora si viene de BD local y hay datos
                    if (!isFromDataStore && currentDate.isNotEmpty()) {

                        Spacer(modifier = Modifier.height(28.dp))

                        // Línea divisoria sutil
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 32.dp)
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(CoolGrayQR.copy(alpha = 0.3f))
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Fecha + Hora en Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = currentDate,
                                    fontFamily = patria,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = NeutralBlackQR,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Última conexión",
                                    color = BurgundyQR,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = currentTime,
                                    fontFamily = patria,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = NeutralBlackQR,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Hora",
                                    color = BurgundyQR,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}

// ─── Funciones de parseo de fecha/hora desde DataStore ───────────────────────

fun parseTimeFromDataStore(dateTimeString: String?): String {
    if (dateTimeString.isNullOrEmpty()) return ""
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val date = sdf.parse(dateTimeString) ?: return ""
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
    } catch (e: Exception) {
        ""
    }
}

fun parseDateFromDataStore(dateTimeString: String?): String {
    if (dateTimeString.isNullOrEmpty()) return ""
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val date = sdf.parse(dateTimeString) ?: return ""
        SimpleDateFormat("d MMMM yyyy", Locale("es", "ES")).format(date)
    } catch (e: Exception) {
        ""
    }
}

// ─── GenerateQRScreen ─────────────────────────────────────────────────────────

@Composable
fun GenerateQRScreen(navController: NavHostController) {

    var inputText by remember { mutableStateOf(getSampleProtocol()) }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        bottomBar = { BottomBar(navController) },
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->

        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {

            // 🔹 FONDO
            Image(
                painter = painterResource(id = R.drawable.bg_app),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // 🔹 OVERLAY CLARO
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.65f))
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Spacer(modifier = Modifier.height(20.dp))

                // 🔹 LOGO
                Image(
                    painter = painterResource(R.drawable.headerimage),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth(0.5f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 🔹 TÍTULO
                Text(
                    text = "Generador de QR",
                    fontFamily = patria,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = BurgundyQR
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Separador dorado
                Box(
                    modifier = Modifier
                        .size(width = 48.dp, height = 2.dp)
                        .background(GoldQR, RoundedCornerShape(1.dp))
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 🔹 CARD DE INPUT
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.92f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Ingresa el protocolo (formato: campo1|campo2|campo3|...)",
                            fontSize = 12.sp,
                            color = CoolGrayQR,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        )

                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            label = {
                                Text(
                                    "Protocolo",
                                    color = BurgundyQR,
                                    fontSize = 12.sp
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            shape = RoundedCornerShape(12.dp),
                            maxLines = 10,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor   = Color.White.copy(alpha = 0.9f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.75f),
                                focusedBorderColor      = BurgundyQR,
                                unfocusedBorderColor    = CoolGrayQR.copy(alpha = 0.5f),
                                focusedLabelColor       = BurgundyQR,
                                cursorColor             = BurgundyQR
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 🔹 BOTONES
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            try {
                                errorMessage = null
                                qrBitmap = generateCompatibleQR(inputText)
                                Log.d("QR_GENERATOR", "QR generado exitosamente")
                            } catch (e: Exception) {
                                errorMessage = "Error: ${e.message}"
                                qrBitmap = null
                                Log.e("QR_GENERATOR", "Error generando QR", e)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BurgundyQR,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            "Generar QR",
                            fontFamily = patria,
                            fontSize = 14.sp
                        )
                    }

                    OutlinedButton(
                        onClick = { inputText = getSampleProtocol() },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, BurgundyQR)
                    ) {
                        Text(
                            "Ejemplo",
                            color = BurgundyQR,
                            fontFamily = patria,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 🔹 ERROR
                errorMessage?.let { error ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFEBEE)
                        )
                    ) {
                        Text(
                            text = error,
                            color = Color(0xFF9B2247),
                            fontSize = 13.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // 🔹 QR GENERADO
                qrBitmap?.let { bitmap ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White.copy(alpha = 0.95f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Código QR Generado",
                                fontFamily = patria,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = BurgundyQR,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .padding(8.dp)
                            ) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Código QR",
                                    modifier = Modifier.size(280.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Compatible con ScanQR",
                                color = Color(0xFF1E5B4F),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Formato Ionic: Base64 → LZString UTF-16",
                                color = CoolGrayQR,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                // 🔹 INFO
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.92f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "ℹ️ Información",
                            fontFamily = patria,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = BurgundyQR,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = "• El protocolo debe estar separado por pipes (|)\n" +
                                    "• Usa el mismo formato que Ionic\n" +
                                    "• Compatible 100% con tu ScanQR\n" +
                                    "• Presiona 'Ejemplo' para ver el formato",
                            fontSize = 13.sp,
                            color = NeutralBlackQR,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

// ─── Funciones de generación de QR ───────────────────────────────────────────

fun generateCompatibleQR(
    protocol: String,
    size: Int = 1400
): Bitmap {
    val base64 = Base64.encodeToString(
        protocol.toByteArray(Charsets.UTF_8),
        Base64.NO_WRAP
    )
    Log.d("QR_GENERATOR", "Protocolo original: $protocol")
    Log.d("QR_GENERATOR", "Base64: $base64")
    val compressed = LZStringJS.compressToUTF16(base64)
    Log.d("QR_GENERATOR", "LZStringJS comprimido: $compressed")
    val hints = hashMapOf<EncodeHintType, Any>(
        EncodeHintType.CHARACTER_SET to "UTF-8",
        EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
        EncodeHintType.MARGIN to 0,
        EncodeHintType.QR_VERSION to 40
    )

    val bitMatrix = QRCodeWriter().encode(
        compressed,
        BarcodeFormat.QR_CODE,
        size,
        size,
        hints
    )
    return Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).apply {
        for (x in 0 until size) {
            for (y in 0 until size) {
                setPixel(
                    x,
                    y,
                    if (bitMatrix[x, y]) android.graphics.Color.BLACK
                    else android.graphics.Color.WHITE
                )
            }
        }
    }
}

fun getSampleProtocol(): String {
    return buildString {
        append("0|")
        append("JUAN|")
        append("PEREZ|")
        append("GARCIA|")
        append("PEGJ900101XXX|")
        append("PEGJ900101HDFRRN00|")
        append("MEXICANA|")
        append("A12345678|")
        append("01/01/2024|")
        append("01/01/2027|")
        append("CDMX|")
        append("3 años|")
        append("VIGENTE|")
        append("1|")
        append("AUTOMOVILISTA|")
        append("ART. 25|")
        append("12345|")
        append("CENTRO DE LICENCIAS CDMX|")
        append("NINGUNA|")
        append("|")
        append("|")
        append("DIRECTOR GENERAL|")
        append("DIRECTOR|")
        append("LICENCIA VALIDA|")
        append("DOCUMENTO OFICIAL|")
        append("")
    }
}

// ─── Funciones de generación de protocolo ────────────────────────────────────

fun generateQRDataPipeFormat(license: LicenseEntity): String {
    fun String?.safe() = this ?: ""

    return buildString {
        append("${license.transporte}|")
        append("${license.nombre.safe()}|")
        append("${license.appellido_paterno.safe()}|")
        append("${license.appellido_materno.safe()}|")
        append("${license.rfc.safe()}|")
        append("${license.curp.safe()}|")
        append("${license.nacionalidad.safe()}|")
        append("${license.num_licencia.safe()}|")
        append("${license.inicio_vigencia.safe()}|")
        append("${license.fin_vigencia.safe()}|")
        append("${license.expedicion.safe()}|")
        append("${license.antiguedad.safe()}|")
        append("${license.text_validez.safe()}|")
        append("${license.validez.safe()}|")
        append("${license.tipo_licencia.safe()}|")
        append("${license.tipo_licencia_articulo.safe()}|")
        append("${license.num_expediente_med}|")
        append("${license.lugar_tramite.safe()}|")
        append("${license.capacidades.safe()}|")
        append("${license.empresa.safe()}|")
        append("|")
        append("${license.nombre_director.safe()}|")
        append("${license.cargo_director.safe()}|")
        append("${license.leyenda.safe()}|")
        append("${license.leyenda2.safe()}|")
        append("")
    }
}

fun generateQRDataPipeFormatFromDataStore(license: Licencia): String {
    fun String?.safe() = this ?: ""

    return buildString {
        append("${license.transporte}|")
        append("${license.nombre.safe()}|")
        append("${license.apellidoPaterno.safe()}|")
        append("${license.apellidoMaterno.safe()}|")
        append("${license.rfc.safe()}|")
        append("${license.curp.safe()}|")
        append("${license.nacionalidad.safe()}|")
        append("${license.numLicencia.safe()}|")
        append("${license.inicioVigencia.safe()}|")
        append("${license.finVigencia.safe()}|")
        append("${license.expedicion.safe()}|")
        append("${license.antiguedad.safe()}|")
        append("${license.textValidez.safe()}|")
        append("${license.validez.safe()}|")
        append("${license.tipoLicencia.safe()}|")
        append("${license.tipoLicenciaArticulo.safe()}|")
        append("${license.numExpedienteMed}|")
        append("${license.lugarTramite.safe()}|")
        append("${license.capacidades.safe()}|")
        append("${license.empresa.safe()}|")
        append("|")
        append("${license.nombreDirector.safe()}|")
        append("${license.cargoDirector.safe()}|")
        append("${license.leyenda.safe()}|")
        append("|") // leyenda2 no está en el modelo Licencia
        append("")
    }
}

fun compressQRData(data: String): String {
    val base64 = Base64.encodeToString(
        data.toByteArray(Charsets.UTF_8),
        Base64.NO_WRAP
    )
    return LZStringJS.compressToUTF16(base64)
}

fun decodeQrPayload(qrText: String): String {
    val base64 = LZString.decompressFromUTF16(qrText)
        ?: error("No se pudo descomprimir el QR")

    return String(
        Base64.decode(base64, Base64.NO_WRAP),
        Charsets.UTF_8
    )
}

fun createQRBitmap(
    content: String,
    size: Int = 1400
): Bitmap {
    val hints = hashMapOf<EncodeHintType, Any>(
        EncodeHintType.CHARACTER_SET to "UTF-8",
        EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.L,
        EncodeHintType.MARGIN to 0
    )

    val matrix: BitMatrix = QRCodeWriter().encode(
        content,
        BarcodeFormat.QR_CODE,
        size,
        size,
        hints
    )

    return Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).apply {
        for (x in 0 until size) {
            for (y in 0 until size) {
                setPixel(
                    x,
                    y,
                    if (matrix[x, y]) android.graphics.Color.BLACK
                    else android.graphics.Color.WHITE
                )
            }
        }
    }
}

fun decodeQrPayloadSafe(qrText: String): String {
    val decompressed = LZString.decompressFromUTF16(qrText)
        ?: throw IllegalArgumentException("QR no compatible (no LZString UTF-16)")

    if (!isBase64(decompressed)) {
        throw IllegalArgumentException("QR no compatible (contenido no Base64)")
    }

    return String(
        Base64.decode(decompressed, Base64.NO_WRAP),
        Charsets.UTF_8
    )
}

fun isBase64(text: String): Boolean {
    return text.matches(Regex("^[A-Za-z0-9+/=\\r\\n]+$"))
}

// ─── Helpers de fecha/hora del dispositivo (fallback) ────────────────────────

fun getCurrentTime(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

fun getCurrentDate(): String =
    SimpleDateFormat("d MMMM yyyy", Locale("es", "ES")).format(Date())

// ─── Previews ─────────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
fun QRCodeViewPreview() {
    QRCodeView(
        navController = rememberNavController(),
    )
}

@Preview(showBackground = true)
@Composable
fun GenerateQRScreenPreview() {
    ScanQR(rememberNavController())
}