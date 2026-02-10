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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import java.util.concurrent.Executors
import java.util.*


/* ========================================================= */
/* ===================== DATASTORE EXTENSIONS ============= */
/* ========================================================= */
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

/* ========================================================= */
/* ===================== FUNCIONES AUX ==================== */
/* ========================================================= */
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

/* ========================================================= */
/* ===================== SCAN QR COMPOSABLE ============== */
/* ========================================================= */
@OptIn(ExperimentalGetImage::class)
@Composable
fun ScanQR(navController: NavController, qrDataString: String? = null) {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    var permissionRequested by rememberSaveable { mutableStateOf(false) }
    val cameraPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            hasCameraPermission = granted
            if (!granted) {
                Toast.makeText(context, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
            }
        }

    LaunchedEffect(hasCameraPermission) {
        if (!hasCameraPermission && !permissionRequested) {
            permissionRequested = true
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var scanned by rememberSaveable { mutableStateOf(false) }

    if (hasCameraPermission) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {

            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()

                        val preview = Preview.Builder().build().apply {
                            setSurfaceProvider(previewView.surfaceProvider)
                        }

                        val scanner = BarcodeScanning.getClient(
                            BarcodeScannerOptions.Builder()
                                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                                .build()
                        )

                        val imageAnalysis = ImageAnalysis.Builder()
                            .setTargetResolution(android.util.Size(1280, 720))
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()

                        val analysisExecutor = Executors.newSingleThreadExecutor()
                        imageAnalysis.setAnalyzer(analysisExecutor) { imageProxy ->
                            val mediaImage = imageProxy.image
                            if (mediaImage != null && !scanned) {
                                val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

                                scanner.process(image).addOnSuccessListener { barcodes ->
                                    val barcode = barcodes.firstOrNull()
                                    if (barcode != null && !scanned) {
                                        val compressedText = barcode.rawValue
                                        Log.e("QR 1", "QR: $compressedText")
                                        if (compressedText.isNullOrEmpty()) return@addOnSuccessListener
                                        try {
                                            val decompressed = LZString.decompressFromUTF16(compressedText)
                                                ?: throw Exception("Error al descomprimir")
                                            Log.e("QR 3", "Texto descomprimido: $decompressed")
                                            val protocol = String(Base64.decode(decompressed, Base64.DEFAULT), Charsets.UTF_8)
                                            Log.e("QR 4", protocol)

                                            // 🔹 Guardamos en DataStore
                                            scope.launch {
                                                context.saveProtocol(protocol)
                                            }

                                            scanned = true
                                            ContextCompat.getMainExecutor(context).execute {
                                                navController.navigate("license_preview/-1") {
                                                    popUpTo("scan_qr") { inclusive = true }
                                                }
                                            }
                                        } catch (e: Exception) {
                                            Log.e("QR 5", "QR no compatible", e)
                                        }
                                    }
                                }.addOnCompleteListener { imageProxy.close() }
                            } else {
                                imageProxy.close()
                            }
                        }

                        try {
                            cameraProvider.unbindAll()
                            val cameraSelector = CameraSelector.Builder().requireLensFacing(CameraSelector.LENS_FACING_BACK).build()
                            cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageAnalysis)
                        } catch (e: Exception) {
                            Log.e("QRScanner", "Error al iniciar cámara", e)
                        }

                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                }
            )

            ScannerOverlay()
        }

    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "Esperando permiso de cámara…", color = Color.White, textAlign = TextAlign.Center)
        }
    }
}

/* ========================================================= */
/* ==================== OVERLAY ESCANEO =================== */
/* ========================================================= */
@Composable
fun ScannerOverlay() {
    Box(modifier = Modifier.fillMaxSize()) {

        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)))

        val frameSize = 300.dp
        Box(
            modifier = Modifier.size(frameSize).align(Alignment.Center).border(
                3.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(12.dp)
            )
        )

        val infiniteTransition = rememberInfiniteTransition(label = "scanner")
        val yOffset by infiniteTransition.animateFloat(
            initialValue = 0f, targetValue = 1f,
            animationSpec = infiniteRepeatable(animation = tween(1400, easing = LinearEasing), repeatMode = RepeatMode.Reverse),
            label = "scanLine"
        )

        Canvas(modifier = Modifier.size(frameSize).align(Alignment.Center)) {
            val y = size.height * yOffset
            drawLine(color = Color.Red, start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = 4.dp.toPx())
        }

        Text(
            text = "Mantenga el QR enfocado y bien iluminado",
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 40.dp).fillMaxWidth(),
            color = Color.White, textAlign = TextAlign.Center
        )
    }
}

