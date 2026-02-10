package com.ifd.scr.licenciafederaldigital.ui.screens

import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.ifd.scr.licenciafederaldigital.navigation.BottomBar
import com.ifd.scr.licenciafederaldigital.util.LZString
import com.ifd.scr.licenciafederaldigital.util.LZStringJS
import com.ifd.scr.licenciafederaldigital.viewmodel.LicenseViewModel
import kotlinx.coroutines.delay
import mx.sct.licencia.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/* ========================================================= */
/* ======================= COMPOSABLE ORIGINAL ============= */
/* ========================================================= */

@Composable
fun QRCodeView(
    navController: NavHostController,
    expediente: String
) {

    val context = LocalContext.current
    val database = AppDatabase.getDatabase(context)

    val licenseViewModel: LicenseViewModel = viewModel(
        factory = LicenseViewModel.LicenseViewModelFactory(database)
    )

    val localLicenseWithMedia by licenseViewModel.localLicenseWithMedia.collectAsState()

    var currentTime by remember { mutableStateOf(getCurrentTime()) }
    val currentDate = remember { getCurrentDate() }

    LaunchedEffect(Unit) {
        licenseViewModel.loadLocalLicense(userId = 1)
        while (true) {
            currentTime = getCurrentTime()
            delay(60_000)
        }
    }

    Scaffold(
        bottomBar = { BottomBar(navController) },
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->

        Box(modifier = Modifier.fillMaxSize()) {

            Image(
                painter = painterResource(id = R.drawable.bg_app),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            if (localLicenseWithMedia == null) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = Color(0xFF9D2449))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Cargando datos de la licencia…",
                        color = Color(0xFF9D2449)
                    )
                }

            } else {

                val license = localLicenseWithMedia!!.license

                /* ========================================================= */
                /* ============ GENERACIÓN CORRECTA DEL QR ================= */
                /* ========================================================= */

                // 1️⃣ Protocolo plano con pipes (|) EXACTO a Ionic
                val protocol = generateQRDataPipeFormat(license)

                // 2️⃣ Base64 + LZString UTF-16 (COMPATIBLE CON IONIC)
                val qrPayload = compressQRData(protocol)

                // 3️⃣ Logs de verificación
                Log.d("QR_DEBUG", "PROTOCOLO PLANO:\n$protocol")
                Log.d("QR_DEBUG", "QR PAYLOAD:\n$qrPayload")

                // 4️⃣ Bitmap QR
                val qrBitmap = createQRBitmap(qrPayload)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "Código QR",
                        modifier = Modifier.size(380.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = currentDate,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Fecha última conexión",
                        color = Color(0xFF9D2449)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = currentTime,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Hora de última conexión",
                        color = Color(0xFF9D2449)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "${license.nombre} ${license.appellido_paterno} ${license.appellido_materno}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Licencia: ${license.num_licencia ?: "N/A"}",
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

/* ========================================================= */
/* =============== NUEVO: GENERADOR DE QR ================== */
/* ========================================================= */

@Composable
fun GenerateQRScreen(navController: NavHostController) {

    var inputText by remember { mutableStateOf(getSampleProtocol()) }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        bottomBar = { BottomBar(navController) },
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->

        Box(modifier = Modifier.fillMaxSize()) {

            Image(
                painter = painterResource(id = R.drawable.bg_app),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Generador de QR",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9D2449),
                    modifier = Modifier.padding(vertical = 16.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.95f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Ingresa el protocolo (formato: campo1|campo2|campo3|...)",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        )

                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            label = { Text("Protocolo") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            maxLines = 10
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF9D2449)
                        )
                    ) {
                        Text("Generar QR")
                    }

                    OutlinedButton(
                        onClick = { inputText = getSampleProtocol() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Ejemplo", color = Color(0xFF9D2449))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                errorMessage?.let { error ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFEBEE)
                        )
                    ) {
                        Text(
                            text = error,
                            color = Color.Red,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                qrBitmap?.let { bitmap ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White.copy(alpha = 0.95f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Código QR Generado",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color(0xFF9D2449),
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Código QR",
                                modifier = Modifier.size(300.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "✓ Compatible con ScanQR",
                                color = Color(0xFF4CAF50),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Formato Ionic: Base64 → LZString UTF-16",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.95f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "ℹ️ Información",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFF9D2449),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = "• El protocolo debe estar separado por pipes (|)\n" +
                                    "• Usa el mismo formato que Ionic\n" +
                                    "• Compatible 100% con tu ScanQR\n" +
                                    "• Presiona 'Ejemplo' para ver el formato",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }
    }
}

/* ========================================================= */
/* =============== FUNCIONES DE GENERACIÓN ================= */
/* ========================================================= */

/**
 * Genera un QR compatible con Ionic (JavaScript)
 * Proceso: Texto → Base64 → LZStringJS UTF-16 → QR
 */
fun generateCompatibleQR(
    protocol: String,
    size: Int = 1400
): Bitmap {

    // 1️⃣ Texto plano → Base64
    val base64 = Base64.encodeToString(
        protocol.toByteArray(Charsets.UTF_8),
        Base64.NO_WRAP
    )

    Log.d("QR_GENERATOR", "Protocolo original: $protocol")
    Log.d("QR_GENERATOR", "Base64: $base64")

    // 2️⃣ Base64 → LZStringJS UTF-16 (Compatible con JavaScript)
    val compressed = LZStringJS.compressToUTF16(base64)

    Log.d("QR_GENERATOR", "LZStringJS comprimido: $compressed")

    // 3️⃣ Generar QR con alta corrección de errores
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

    // 4️⃣ Crear bitmap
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

/**
 * Retorna un protocolo de ejemplo con el formato correcto
 */
fun getSampleProtocol(): String {
    return buildString {
        append("0|")                           // transporte
        append("JUAN|")                        // nombre
        append("PEREZ|")                       // apellidoPaterno
        append("GARCIA|")                      // apellidoMaterno
        append("PEGJ900101XXX|")              // rfc
        append("PEGJ900101HDFRRN00|")         // curp
        append("MEXICANA|")                    // nacionalidad
        append("A12345678|")                   // numLicencia
        append("01/01/2024|")                  // inicioVigencia
        append("01/01/2027|")                  // finVigencia
        append("CDMX|")                        // expedicion
        append("3 años|")                      // antiguedad
        append("VIGENTE|")                     // textValidez
        append("1|")                           // validez
        append("AUTOMOVILISTA|")               // tipoLicencia
        append("ART. 25|")                     // tipoLicenciaArticulo
        append("12345|")                       // numExpedienteMed
        append("CENTRO DE LICENCIAS CDMX|")    // lugarTramite
        append("NINGUNA|")                     // capacidades
        append("|")                            // empresa
        append("|")                            // nombreTitular
        append("DIRECTOR GENERAL|")            // nombreDirector
        append("DIRECTOR|")                    // cargoDirector
        append("LICENCIA VALIDA|")             // leyenda
        append("DOCUMENTO OFICIAL|")           // leyenda2
        append("")                             // remarksToProtocol
    }
}

/* ========================================================= */
/* ======================= UTILIDADES ORIGINALES =========== */
/* ========================================================= */

/**
 * Genera el protocolo EXACTO que usaba Ionic (toProtocol())
 * Campos separados por |
 */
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
        append("|")  // nombreTitular (no está en tu LicenseEntity)
        append("${license.nombre_director.safe()}|")
        append("${license.cargo_director.safe()}|")
        append("${license.leyenda.safe()}|")
        append("${license.leyenda2.safe()}|")
        append("")  // remarksToProtocol
    }
}

/**
 * COMPRESIÓN CORRECTA - Compatible con Ionic
 * Texto → Base64 → LZString UTF-16 (JavaScript)
 */
fun compressQRData(data: String): String {
    val base64 = Base64.encodeToString(
        data.toByteArray(Charsets.UTF_8),
        Base64.NO_WRAP
    )
    return LZStringJS.compressToUTF16(base64)
}

/**
 * DESCOMPRESIÓN (para pruebas / debug)
 * LZString UTF-16 → Base64 → Texto plano
 */
fun decodeQrPayload(qrText: String): String {
    val base64 = LZString.decompressFromUTF16(qrText)
        ?: error("No se pudo descomprimir el QR")

    return String(
        Base64.decode(base64, Base64.NO_WRAP),
        Charsets.UTF_8
    )
}

/**
 * Genera el Bitmap del QR
 */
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
    // 1️⃣ Intentar LZString UTF-16
    val decompressed = LZString.decompressFromUTF16(qrText)
        ?: throw IllegalArgumentException("QR no compatible (no LZString UTF-16)")

    // 2️⃣ Validar que sea Base64 REAL
    if (!isBase64(decompressed)) {
        throw IllegalArgumentException("QR no compatible (contenido no Base64)")
    }

    // 3️⃣ Base64 → texto plano
    return String(
        Base64.decode(decompressed, Base64.NO_WRAP),
        Charsets.UTF_8
    )
}

fun isBase64(text: String): Boolean {
    return text.matches(Regex("^[A-Za-z0-9+/=\\r\\n]+$"))
}


/* ========================================================= */
/* ======================= FECHA / HORA ==================== */
/* ========================================================= */

fun getCurrentTime(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

fun getCurrentDate(): String =
    SimpleDateFormat("d MMMM yyyy", Locale("es", "ES")).format(Date())

@Preview(showBackground = true)
@Composable
fun QRCodeViewPreview() {
    QRCodeView(
        navController = rememberNavController(),
        expediente = "123"
    )
}

@Preview(showBackground = true)
@Composable
fun GenerateQRScreenPreview() {
    GenerateQRScreen(
        navController = rememberNavController()
    )
}