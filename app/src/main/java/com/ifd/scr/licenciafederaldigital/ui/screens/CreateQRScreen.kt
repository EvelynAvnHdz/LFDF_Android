package com.ifd.scr.licenciafederaldigital.ui.screens
import android.graphics.Bitmap

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import android.util.Base64
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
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
import com.google.zxing.qrcode.QRCodeWriter
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.data.database.entity.LicenseEntity
import com.ifd.scr.licenciafederaldigital.navigation.BottomBar
import com.ifd.scr.licenciafederaldigital.util.LZString
import com.ifd.scr.licenciafederaldigital.util.generateQrCode
import com.ifd.scr.licenciafederaldigital.viewmodel.LicenseViewModel
import kotlinx.coroutines.delay
import mx.sct.licencia.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun QRCodeView(navController: NavHostController, text: String) {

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
                    Text("Cargando datos de la licencia…", color = Color(0xFF9D2449))
                }

            } else {

                val license = localLicenseWithMedia!!.license

                // ✅ 1. Generar protocolo PLANO (pipe-delimited)
                val protocol = generateQRDataPipeFormat(license)

                Log.d("QR_DATA", "Protocolo plano: $protocol")
                Log.d("QR_DATA", "Longitud protocolo: ${protocol.length}")

                // ✅ 2. Base64 + LZ-String UTF16 (COMPATIBLE CON IONIC)
                val qrPayload = generateQrPayload(protocol)

                Log.d("QR_DATA", "Payload QR (100): ${qrPayload.take(100)}")
                Log.d("QR_DATA", "Longitud QR payload: ${qrPayload.length}")

                // ✅ 3. Generar QR
                val qrBitmap = generateDenseQrCode(qrPayload)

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
                        modifier = Modifier.size(400.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = currentDate,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Fecha última conexión", color = Color(0xFF9D2449))

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = currentTime,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Hora de última conexión", color = Color(0xFF9D2449))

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
/* ======================= UTILIDADES ======================= */
/* ========================================================= */

// ✅ Protocolo pipe-delimited EXACTO
fun generateQRDataPipeFormat(license: LicenseEntity): String {

    fun String?.safe() = this ?: "null"

    return buildString {
        append("2|")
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
        append("${license.num_expediente_med.safe()}|")
        append("${license.lugar_tramite.safe()}|")
        append("${license.capacidades.safe()}|")
        append("${license.empresa.safe()}|")
        append("${license.transporte}|")
        append("${license.nombre_director.safe()}|")
        append("${license.cargo_director.safe()}|")
        append("${license.leyenda.safe()}|")
        append("${license.leyenda2.safe()}|")
        append("null")
    }
}

// ✅ BASE64 + LZ-STRING UTF16
fun generateQrPayload(protocol: String): String {

    val base64 = Base64.encodeToString(
        protocol.toByteArray(Charsets.UTF_8),
        Base64.NO_WRAP
    )

    return LZString.compressToUTF16(base64)
}

fun getCurrentTime(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

fun getCurrentDate(): String =
    SimpleDateFormat("d MMMM yyyy", Locale("es", "ES")).format(Date())







fun generateDenseQrCode(
    content: String,
    size: Int = 1400,
    qrVersion: Int = 40 // 🔥 CLAVE ABSOLUTA
): Bitmap {

    val hints = hashMapOf<EncodeHintType, Any>().apply {
        put(EncodeHintType.CHARACTER_SET, "UTF-8")
        put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H)
        put(EncodeHintType.MARGIN, 0)
        put(EncodeHintType.QR_VERSION, qrVersion) // 🚨 ESTO ES LO QUE FALTABA
    }

    val bitMatrix = QRCodeWriter().encode(
        content,
        BarcodeFormat.QR_CODE,
        size,
        size,
        hints
    )

    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)

    for (x in 0 until size) {
        for (y in 0 until size) {
            bitmap.setPixel(
                x,
                y,
                if (bitMatrix[x, y])
                    android.graphics.Color.BLACK
                else
                    android.graphics.Color.WHITE
            )
        }
    }

    return bitmap
}


@Preview(showBackground = true)
@Composable
fun QRCodeViewPreview() {
    QRCodeView(rememberNavController(), "")
}
