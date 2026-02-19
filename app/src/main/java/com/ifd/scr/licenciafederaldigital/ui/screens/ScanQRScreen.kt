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

@OptIn(ExperimentalGetImage::class)
@Composable
fun ScanQR(navController: NavController) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var isProcessing by remember { mutableStateOf(false) }
    var scanAttempts by remember { mutableStateOf(0) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // ⚡ Scanner ML Kit optimizado para QR densos
    val scanner = remember {
        BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .build()
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            scanner.close()
        }
    }

    if (hasCameraPermission) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()

                        val preview = Preview.Builder()
                            .build()
                            .also {
                                it.setSurfaceProvider(previewView.surfaceProvider)
                            }

                        val imageAnalyzer = ImageAnalysis.Builder()
                            .setTargetResolution(android.util.Size(1920, 1080)) // ⚡ Alta resolución
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                            .also { analysis ->
                                analysis.setAnalyzer(
                                    ContextCompat.getMainExecutor(ctx)
                                ) { imageProxy ->
                                    if (!isProcessing) {
                                        val mediaImage = imageProxy.image
                                        if (mediaImage != null) {
                                            val image = InputImage.fromMediaImage(
                                                mediaImage,
                                                imageProxy.imageInfo.rotationDegrees
                                            )

                                            scanner.process(image)
                                                .addOnSuccessListener { barcodes ->
                                                    scanAttempts++

                                                    for (barcode in barcodes) {
                                                        val qrText = barcode.rawValue
                                                        if (!isProcessing && qrText != null && qrText.isNotEmpty()) {
                                                            isProcessing = true

                                                            Log.d("ML_KIT", "QR detectado: ${qrText.take(50)}...")

                                                            scope.launch {
                                                                try {
                                                                    val decompressed = LZString.decompressFromUTF16(qrText)
                                                                    /*val protocol = String(
                                                                        Base64.decode(decompressed, Base64.DEFAULT),
                                                                        Charsets.UTF_8
                                                                    )*/
                                                                    val protocol = String(
                                                                        Base64.decode(decompressed, Base64.DEFAULT),
                                                                        Charsets.ISO_8859_1
                                                                    )

                                                                    Log.e("Protocol New", protocol.toString())
                                                                    if(protocol.length < 100){
                                                                        Toast.makeText(context,"QR No valido para esta app",
                                                                            Toast.LENGTH_SHORT).show()
                                                                        isProcessing = false
                                                                    }else{
                                                                        context.saveProtocol(protocol)

                                                                        Log.d("ML_KIT", "✓ Procesamiento exitoso")

                                                                        navController.navigate("license_preview/-1") {
                                                                            popUpTo("scan_qr") { inclusive = true }
                                                                        }
                                                                    }
                                                                } catch (e: Exception) {
                                                                    Log.e("ML_KIT", "Error: ${e.message}", e)
                                                                    Toast.makeText(
                                                                        context,
                                                                        "Error: ${e.message}",
                                                                        Toast.LENGTH_SHORT
                                                                    ).show()
                                                                    isProcessing = false
                                                                }
                                                            }
                                                            break
                                                        }
                                                    }
                                                }
                                                .addOnFailureListener { e ->
                                                    Log.e("ML_KIT", "Scan failed: ${e.message}")
                                                }
                                                .addOnCompleteListener {
                                                    imageProxy.close()
                                                }
                                        } else {
                                            imageProxy.close()
                                        }
                                    } else {
                                        imageProxy.close()
                                    }
                                }
                            }

                        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                        try {
                            cameraProvider.unbindAll()

                            // ⚡ Bind con configuración optimizada
                            val camera = cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                preview,
                                imageAnalyzer
                            )

                            // Habilitar tap to focus
                            previewView.setOnTouchListener { _, event ->
                                if (event.action == android.view.MotionEvent.ACTION_DOWN) {
                                    val factory = previewView.meteringPointFactory
                                    val point = factory.createPoint(event.x, event.y)
                                    val action = androidx.camera.core.FocusMeteringAction.Builder(point).build()
                                    camera.cameraControl.startFocusAndMetering(action)
                                    true
                                } else false
                            }

                        } catch (e: Exception) {
                            Log.e("ML_KIT", "Camera binding failed: ${e.message}", e)
                        }
                    }, ContextCompat.getMainExecutor(ctx))

                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )

            ScannerOverlayDense(isScanning = !isProcessing, scanAttempts = scanAttempts)

            if (isProcessing) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF9D2449),
                            strokeWidth = 6.dp,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = "Procesando código QR...",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    } else {
        Box(
            modifier = Modifier.fillMaxSize().background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color.White)
        }
    }
}
@Composable
fun ScannerOverlayDense(isScanning: Boolean = true, scanAttempts: Int = 0) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanner")
    val yOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLine"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isScanning) Color(0xFF00E5FF) else Color(0xFF9D2449),
        animationSpec = tween(durationMillis = 300),
        label = "borderColor"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Fondo semi-transparente más oscuro
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.7f)))

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val screenWidth = maxWidth
            // Marco más grande para capturar QR denso
            val frameSize = (screenWidth * 0.85f).coerceAtMost(400.dp)

            // Marco principal con borde más grueso
            Box(
                modifier = Modifier
                    .size(frameSize)
                    .align(Alignment.Center)
                    .border(4.dp, borderColor, RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.05f))
            )

            // Línea de escaneo animada más visible
            if (isScanning) {
                Canvas(
                    modifier = Modifier
                        .size(frameSize)
                        .align(Alignment.Center)
                ) {
                    val y = size.height * yOffset

                    // Línea principal brillante
                    drawLine(
                        color = Color(0xFF9D2449),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 6.dp.toPx()
                    )

                    // Efecto glow/resplandor
                    drawLine(
                        color = Color(0xFF9D2449).copy(alpha = 0.3f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 12.dp.toPx()
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(frameSize)
                    .align(Alignment.Center)
            ) {
                val cornerSize = 40.dp
                val cornerThickness = 6.dp
                val cornerColor = if (isScanning) Color(0xFF00E5FF) else Color(0xFF9D2449)

                Canvas(modifier = Modifier.size(cornerSize).align(Alignment.TopStart)) {
                    drawLine(
                        color = cornerColor,
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = cornerThickness.toPx()
                    )
                    drawLine(
                        color = cornerColor,
                        start = Offset(0f, 0f),
                        end = Offset(0f, size.height),
                        strokeWidth = cornerThickness.toPx()
                    )
                }
                Canvas(modifier = Modifier.size(cornerSize).align(Alignment.TopEnd)) {
                    drawLine(
                        color = cornerColor,
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = cornerThickness.toPx()
                    )
                    drawLine(
                        color = cornerColor,
                        start = Offset(size.width, 0f),
                        end = Offset(size.width, size.height),
                        strokeWidth = cornerThickness.toPx()
                    )
                }

                // Esquina inferior izquierda
                Canvas(modifier = Modifier.size(cornerSize).align(Alignment.BottomStart)) {
                    drawLine(
                        color = cornerColor,
                        start = Offset(0f, 0f),
                        end = Offset(0f, size.height),
                        strokeWidth = cornerThickness.toPx()
                    )
                    drawLine(
                        color = cornerColor,
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = cornerThickness.toPx()
                    )
                }

                Canvas(modifier = Modifier.size(cornerSize).align(Alignment.BottomEnd)) {
                    drawLine(
                        color = cornerColor,
                        start = Offset(size.width, 0f),
                        end = Offset(size.width, size.height),
                        strokeWidth = cornerThickness.toPx()
                    )
                    drawLine(
                        color = cornerColor,
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = cornerThickness.toPx()
                    )
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 50.dp, start = 32.dp, end = 32.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isScanning) {
                    if (scanAttempts > 0) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            repeat(3) { index ->
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(
                                            color = if (scanAttempts > index * 10)
                                                Color(0xFF9D2449)
                                            else
                                                Color.White.copy(alpha = 0.3f),
                                            shape = RoundedCornerShape(50)
                                        )
                                )
                            }
                        }
                    }


                    Text(
                        text = "ACÉRCATE 8-15cm AL QR",
                        color = Color(0xFF9D2449),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )
                    )

                    Text(
                        text = "• Mantén el teléfono FIRME\n• Asegura BUENA ILUMINACIÓN\n• Centra el QR completamente en el marco",
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 20.sp
                    )

                    if (scanAttempts > 50) {
                        Text(
                            text = "Intenta limpiar la cámara o el código QR",
                            color = Color.Yellow,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .background(
                                    Color.Black.copy(alpha = 0.5f),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }

                    if (scanAttempts > 100) {
                        Text(
                            text = "Prueba con más luz o desde otro ángulo",
                            color = Color(0xFFFFAA00),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .background(
                                    Color.Black.copy(alpha = 0.5f),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                } else {
                    // Mensaje de éxito
                    Text(
                        text = "Código detectado",
                        color = Color(0xFF00FF00),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

/*
@Composable
fun ScanQR(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    var isProcessing by remember { mutableStateOf(false) }

    val scanner = remember {
        BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .build()
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).apply {
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()

                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(surfaceProvider)
                        }

                        val imageAnalyzer = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                            .also {
                                it.setAnalyzer(Executors.newSingleThreadExecutor()) { imageProxy ->
                                    if (!isProcessing) {
                                        @OptIn(ExperimentalGetImage::class)
                                        val mediaImage = imageProxy.image
                                        if (mediaImage != null) {
                                            val image = InputImage.fromMediaImage(
                                                mediaImage,
                                                imageProxy.imageInfo.rotationDegrees
                                            )

                                            scanner.process(image)
                                                .addOnSuccessListener { barcodes ->
                                                    for (barcode in barcodes) {
                                                        barcode.rawValue?.let { qrText ->
                                                            if (!isProcessing) {
                                                                isProcessing = true
                                                                scope.launch {
                                                                    try {
                                                                        val decompressed = LZString.decompressFromUTF16(qrText)
                                                                        val protocol = String(
                                                                            Base64.decode(decompressed, Base64.DEFAULT),
                                                                            Charsets.UTF_8
                                                                        )
                                                                        context.saveProtocol(protocol)
                                                                        navController.navigate("license_preview/-1") {
                                                                            popUpTo("scan_qr") { inclusive = true }
                                                                        }
                                                                    } catch (e: Exception) {
                                                                        isProcessing = false
                                                                        Toast.makeText(ctx, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                                .addOnCompleteListener {
                                                    imageProxy.close()
                                                }
                                        } else {
                                            imageProxy.close()
                                        }
                                    } else {
                                        imageProxy.close()
                                    }
                                }
                            }

                        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                preview,
                                imageAnalyzer
                            )
                        } catch (e: Exception) {
                            Log.e("MLKit", "Error: ${e.message}", e)
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        ScannerOverlayDense(isScanning = !isProcessing)
    }
}


*/
/*
@Composable
fun ScannerOverlayDense(isScanning: Boolean = true) {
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
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)))

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val screenWidth = maxWidth
            val frameSize = (screenWidth * 0.75f).coerceAtMost(350.dp)

            Box(
                modifier = Modifier
                    .size(frameSize)
                    .align(Alignment.Center)
                    .border(3.dp, borderColor, RoundedCornerShape(12.dp))
            )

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

            Box(
                modifier = Modifier
                    .size(frameSize)
                    .align(Alignment.Center)
            ) {
                val cornerSize = 30.dp
                val cornerThickness = 4.dp

                Canvas(modifier = Modifier.size(cornerSize).align(Alignment.TopStart)) {
                    drawLine(color = Color.White, start = Offset(0f, 0f), end = Offset(size.width, 0f), strokeWidth = cornerThickness.toPx())
                    drawLine(color = Color.White, start = Offset(0f, 0f), end = Offset(0f, size.height), strokeWidth = cornerThickness.toPx())
                }
                Canvas(modifier = Modifier.size(cornerSize).align(Alignment.TopEnd)) {
                    drawLine(color = Color.White, start = Offset(0f, 0f), end = Offset(size.width, 0f), strokeWidth = cornerThickness.toPx())
                    drawLine(color = Color.White, start = Offset(size.width, 0f), end = Offset(size.width, size.height), strokeWidth = cornerThickness.toPx())
                }
                Canvas(modifier = Modifier.size(cornerSize).align(Alignment.BottomStart)) {
                    drawLine(color = Color.White, start = Offset(0f, 0f), end = Offset(0f, size.height), strokeWidth = cornerThickness.toPx())
                    drawLine(color = Color.White, start = Offset(0f, size.height), end = Offset(size.width, size.height), strokeWidth = cornerThickness.toPx())
                }
                Canvas(modifier = Modifier.size(cornerSize).align(Alignment.BottomEnd)) {
                    drawLine(color = Color.White, start = Offset(size.width, 0f), end = Offset(size.width, size.height), strokeWidth = cornerThickness.toPx())
                    drawLine(color = Color.White, start = Offset(0f, size.height), end = Offset(size.width, size.height), strokeWidth = cornerThickness.toPx())
                }
            }

            // ⚡ Instrucciones específicas para QR denso
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 40.dp)
                    .fillMaxWidth(0.85f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isScanning) "⚠️ QR de alta densidad - Acércate MÁS"
                    else "✓ Código detectado",
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = "• Mantén el teléfono a 8-12cm del QR\n• Asegura buena iluminación\n• Mantén el teléfono firme",
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
*/




/*
@Composable
fun ScanQR(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isProcessing by remember { mutableStateOf(false) }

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
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            AndroidView(
                factory = { ctx ->
                    com.journeyapps.barcodescanner.CompoundBarcodeView(ctx).apply {
                        val formats = listOf(com.google.zxing.BarcodeFormat.QR_CODE)

                        // ✅ Configuración correcta con hints
                        val hints = mutableMapOf<com.google.zxing.DecodeHintType, Any>(
                            com.google.zxing.DecodeHintType.TRY_HARDER to true,
                            com.google.zxing.DecodeHintType.POSSIBLE_FORMATS to formats
                        )

                        // Constructor correcto: (formats, hints, charset, scanType)
                        // scanType: 0 = normal, 1 = inverted, 2 = mixed
                        barcodeView.decoderFactory = com.journeyapps.barcodescanner.DefaultDecoderFactory(
                            formats,
                            hints,
                            "UTF-8",
                            0  // 0 = scan normal, 1 = invertido, 2 = ambos
                        )

                        // ✅ Configuración de cámara (solo propiedades públicas)
                        val settings = com.journeyapps.barcodescanner.camera.CameraSettings().apply {
                            requestedCameraId = -1  // Auto-selecciona la mejor cámara
                            isAutoFocusEnabled = true
                            isContinuousFocusEnabled = true
                            isExposureEnabled = true
                            isMeteringEnabled = true
                            focusMode = com.journeyapps.barcodescanner.camera.CameraSettings.FocusMode.CONTINUOUS
                        }
                        barcodeView.cameraSettings = settings

                        // ✅ Callback optimizado
                        decodeContinuous { result ->
                            if (!isProcessing && result?.text != null) {
                                isProcessing = true
                                barcodeView.pause()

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
                                        isProcessing = false
                                        barcodeView.resume()
                                    }
                                }
                            }
                        }
                        barcodeView.resume()
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            ScannerOverlay(isScanning = !isProcessing)

            if (isProcessing) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(color = Color.White)
                        Text(
                            text = "Procesando código QR...",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }


}
*/

    /*if (hasCameraPermission) {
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
    }*/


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