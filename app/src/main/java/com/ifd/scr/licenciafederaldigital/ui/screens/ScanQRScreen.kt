package mx.sct.licencia

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Base64
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.ifd.scr.licenciafederaldigital.util.LZString
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import java.util.concurrent.Executors
import kotlinx.coroutines.delay

val Context.dataStore by preferencesDataStore(name = "my_datastore")
val QR_PROTOCOL_KEY = stringPreferencesKey("qr_protocol")

suspend fun Context.saveProtocol(protocol: String) {
    dataStore.edit { preferences ->
        preferences[QR_PROTOCOL_KEY] = protocol
    }
}

suspend fun Context.getProtocol(): String? {
    val preferences = dataStore.data.first()
    return preferences[QR_PROTOCOL_KEY]
}

fun fragmentQrData(data: String, chunkSize: Int = 800): List<String> {
    val chunks = mutableListOf<String>()
    var index = 0
    while (index < data.length) {
        val end = (index + chunkSize).coerceAtMost(data.length)
        chunks.add(data.substring(index, end))
        index += chunkSize
    }
    return chunks
}

fun generateDenseQrCode(
    content: String,
    size: Int = 1400,
    qrVersion: Int = 40
): android.graphics.Bitmap {
    val hints = hashMapOf<EncodeHintType, Any>().apply {
        put(EncodeHintType.CHARACTER_SET, "UTF-8")
        put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H)
        put(EncodeHintType.MARGIN, 0)
        put(EncodeHintType.QR_VERSION, qrVersion)
    }

    val bitMatrix = QRCodeWriter().encode(
        content,
        BarcodeFormat.QR_CODE,
        size,
        size,
        hints
    )

    val bitmap = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
    for (x in 0 until size) {
        for (y in 0 until size) {
            bitmap.setPixel(
                x,
                y,
                if (bitMatrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
            )
        }
    }
    return bitmap
}
@Composable
fun ScanQR(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            Toast.makeText(context, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (hasCameraPermission) {
        var scanned by remember { mutableStateOf(false) }

        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            AndroidView(
                factory = { ctx ->
                    com.journeyapps.barcodescanner.CompoundBarcodeView(ctx).apply {
                        val formats = listOf(com.google.zxing.BarcodeFormat.QR_CODE)
                        barcodeView.decoderFactory = com.journeyapps.barcodescanner.DefaultDecoderFactory(formats)

                        // ✅ Configuración clave para orientación correcta
                        val settings = com.journeyapps.barcodescanner.camera.CameraSettings().apply {
                            requestedCameraId = -1 // Auto-selecciona mejor cámara
                            isAutoFocusEnabled = true
                            isContinuousFocusEnabled = true
                            isAutoTorchEnabled = false
                        }
                        barcodeView.cameraSettings = settings

                        decodeContinuous { result ->
                            if (!scanned && result.text != null) {
                                scanned = true
                                pause()
                                barcodeView.stopDecoding()

                                scope.launch {
                                    try {
                                        val decompressed = LZString.decompressFromUTF16(result.text)
                                        val protocol = String(
                                            Base64.decode(decompressed, Base64.DEFAULT),
                                            Charsets.UTF_8
                                        )
                                        context.saveProtocol(protocol)

                                        navController.navigate("license_preview/-1") {
                                            popUpTo("scan_qr") { inclusive = true }
                                        }
                                    } catch (e: Exception) {
                                        Log.e("QR_SCAN", "Error procesando QR", e)
                                        Toast.makeText(
                                            context,
                                            "QR inválido: ${e.message}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        scanned = false
                                        resume()
                                    }
                                }
                            }
                        }
                        resume()
                    }
                },
                modifier = Modifier.fillMaxSize(),
                update = { view ->
                    if (!scanned) {
                        view.resume()
                    }
                }
            )

            // Tu overlay personalizado
            ScannerOverlay(isScanning = !scanned)

            if (scanned) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.White)
                }
            }
        }

        DisposableEffect(Unit) {
            onDispose {
                // Cleanup automático por ZXing
            }
        }
    } else {
        Box(
            modifier = Modifier.fillMaxSize().background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CircularProgressIndicator(color = Color.White)
                Text(
                    text = "Esperando permiso de cámara…",
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun ScannerOverlay(isScanning: Boolean = true) {
    // Tu código existente del overlay
    val infiniteTransition = rememberInfiniteTransition(label = "scanner")
    val yOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLine"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isScanning) Color.White.copy(alpha = 0.7f)
        else Color.Green.copy(alpha = 0.8f),
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "borderColor"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Fondo semi-transparente
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)))

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val screenWidth = maxWidth
            val frameSize = (screenWidth * 0.75f).coerceAtMost(350.dp)

            // Marco de escaneo
            Box(
                modifier = Modifier
                    .size(frameSize)
                    .align(Alignment.Center)
                    .border(3.dp, borderColor, RoundedCornerShape(12.dp))
            )

            // Línea de escaneo animada
            if (isScanning) {
                Canvas(
                    modifier = Modifier
                        .size(frameSize)
                        .align(Alignment.Center)
                ) {
                    val y = size.height * yOffset
                    drawLine(
                        color = Color.Red,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 4.dp.toPx()
                    )
                }
            }

            // Esquinas del marco
            Box(
                modifier = Modifier
                    .size(frameSize)
                    .align(Alignment.Center)
            ) {
                val cornerSize = 30.dp
                val cornerThickness = 4.dp

                // Esquina superior izquierda
                Canvas(modifier = Modifier.size(cornerSize).align(Alignment.TopStart)) {
                    drawLine(
                        color = Color.White,
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = cornerThickness.toPx()
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(0f, 0f),
                        end = Offset(0f, size.height),
                        strokeWidth = cornerThickness.toPx()
                    )
                }

                // Esquina superior derecha
                Canvas(modifier = Modifier.size(cornerSize).align(Alignment.TopEnd)) {
                    drawLine(
                        color = Color.White,
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = cornerThickness.toPx()
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(size.width, 0f),
                        end = Offset(size.width, size.height),
                        strokeWidth = cornerThickness.toPx()
                    )
                }

                // Esquina inferior izquierda
                Canvas(modifier = Modifier.size(cornerSize).align(Alignment.BottomStart)) {
                    drawLine(
                        color = Color.White,
                        start = Offset(0f, 0f),
                        end = Offset(0f, size.height),
                        strokeWidth = cornerThickness.toPx()
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = cornerThickness.toPx()
                    )
                }

                // Esquina inferior derecha
                Canvas(modifier = Modifier.size(cornerSize).align(Alignment.BottomEnd)) {
                    drawLine(
                        color = Color.White,
                        start = Offset(size.width, 0f),
                        end = Offset(size.width, size.height),
                        strokeWidth = cornerThickness.toPx()
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = cornerThickness.toPx()
                    )
                }
            }

            // Instrucciones
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 40.dp)
                    .fillMaxWidth(0.85f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isScanning) "Centra el código QR en el marco"
                    else "✓ Código detectado",
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = "Asegúrate de tener buena iluminación",
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}