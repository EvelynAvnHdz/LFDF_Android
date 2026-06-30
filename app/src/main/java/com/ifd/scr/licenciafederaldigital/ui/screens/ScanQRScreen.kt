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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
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
import com.ifd.scr.licenciafederaldigital.ui.theme.patria
import com.ifd.scr.licenciafederaldigital.util.LZString
import com.ifd.scr.licenciafederaldigital.util.UserPrefs
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey

// ── Paleta unificada — sin cambios ──────────────────────────
private val NeutralBlackSC  = Color(0xFF161A1D)
private val BurgundySC      = Color(0xFF611232)
private val BurgundyLightSC = Color(0xFF9B2247)
private val GoldSC          = Color(0xFFA57F2C)
private val GoldLightSC     = Color(0xFFE6D194)
private val GreenSuccessSC  = Color(0xFF1E5B4F)

// ── Backend sin cambios ──────────────────────────────────────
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
    val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints)
    val bitmap = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
    for (x in 0 until size) {
        for (y in 0 until size) {
            bitmap.setPixel(x, y, if (bitMatrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
        }
    }
    return bitmap
}
// ── Fin backend ──────────────────────────────────────────────

@OptIn(ExperimentalGetImage::class)
@Composable
fun ScanQR(navController: NavController) {
    val context        = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope          = rememberCoroutineScope()

    var isProcessing  by remember { mutableStateOf(false) }
    var scanAttempts  by remember { mutableStateOf(0) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    val pin by UserPrefs.getPIN(context).collectAsState(initial = null)

    val scanner = remember {
        BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .build()
        )
    }

    DisposableEffect(Unit) { onDispose { scanner.close() } }

    if (hasCameraPermission) {
        Box(modifier = Modifier.fillMaxSize().background(NeutralBlackSC)) {
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()

                        val preview = Preview.Builder()
                            .build()
                            .also { it.setSurfaceProvider(previewView.surfaceProvider) }

                        val imageAnalyzer = ImageAnalysis.Builder()
                            .setTargetResolution(android.util.Size(1920, 1080))
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                            .also { analysis ->
                                analysis.setAnalyzer(ContextCompat.getMainExecutor(ctx)) { imageProxy ->
                                    if (!isProcessing) {
                                        val mediaImage = imageProxy.image
                                        if (mediaImage != null) {
                                            val image = InputImage.fromMediaImage(
                                                mediaImage, imageProxy.imageInfo.rotationDegrees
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
                                                                    val protocol = String(
                                                                        Base64.decode(decompressed, Base64.DEFAULT),
                                                                        Charsets.ISO_8859_1
                                                                    )
                                                                    Log.e("Protocol New", protocol.toString())
                                                                    if (protocol.length < 100) {
                                                                        Toast.makeText(context, "QR No valido para esta app", Toast.LENGTH_SHORT).show()
                                                                        isProcessing = false
                                                                    } else {
                                                                        context.saveProtocol(protocol)
                                                                        navController.navigate("license_preview/-1") {
                                                                            popUpTo("scan_qr") { inclusive = true }
                                                                        }
                                                                    }
                                                                } catch (e: Exception) {
                                                                    Log.e("ML_KIT", "Error: ${e.message}", e)
                                                                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                                                                    isProcessing = false
                                                                }
                                                            }
                                                            break
                                                        }
                                                    }
                                                }
                                                .addOnFailureListener { e -> Log.e("ML_KIT", "Scan failed: ${e.message}") }
                                                .addOnCompleteListener { imageProxy.close() }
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
                            val camera = cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageAnalyzer)
                            previewView.setOnTouchListener { _, event ->
                                if (event.action == android.view.MotionEvent.ACTION_DOWN) {
                                    val factory = previewView.meteringPointFactory
                                    val point   = factory.createPoint(event.x, event.y)
                                    val action  = androidx.camera.core.FocusMeteringAction.Builder(point).build()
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

            ScannerOverlayDense(
                isScanning = !isProcessing,
                scanAttempts = scanAttempts,
                onBackClick = {
                    if (pin != null) {
                        navController.navigate("login_pin") {
                            popUpTo("scan_qr") { inclusive = true }
                        }
                    } else {
                        navController.navigate("home") {
                            popUpTo("scan_qr") { inclusive = true }
                        }
                    }
                }
            )

            // ── PROCESANDO ──────────────────────────────────────────────────
            if (isProcessing) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        // CAMBIO: overlay de procesamiento más claro para no tapar todo
                        // MODIFICA AQUÍ para ajustar la oscuridad al procesar:
                        .background(NeutralBlackSC.copy(alpha = 0.75f)), // era 0.85f → MODIFICA AQUÍ
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        CircularProgressIndicator(color = GoldSC, strokeWidth = 4.dp, modifier = Modifier.size(56.dp))
                        Text(
                            text = "Procesando código QR...",
                            color = GoldLightSC,
                            fontFamily = patria,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    } else {
        // ── PERMISO PENDIENTE ────────────────────────────────────────────────
        Box(
            modifier = Modifier.fillMaxSize().background(NeutralBlackSC),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CircularProgressIndicator(color = GoldSC, strokeWidth = 3.dp, modifier = Modifier.size(48.dp))
                Text(
                    text = "Esperando permiso de cámara…",
                    color = GoldLightSC,
                    fontFamily = patria,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ─── Overlay principal ────────────────────────────────────────────────────────
@Composable
fun ScannerOverlayDense(isScanning: Boolean = true, scanAttempts: Int = 0, onBackClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanner")
    val yOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue  = 1f,
        animationSpec = infiniteRepeatable(
            animation  = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLine"
    )

    val cornerColor by animateColorAsState(
        targetValue   = if (isScanning) GoldSC else GreenSuccessSC,
        animationSpec = tween(durationMillis = 300),
        label         = "cornerColor"
    )

    Box(modifier = Modifier.fillMaxSize()) {

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val screenWidth  = maxWidth
            val screenHeight = maxHeight
            val frameSize    = (screenWidth * 0.85f).coerceAtMost(400.dp)
            val topPadding   = screenHeight * 0.20f
            val density      = LocalDensity.current

            // ── FLECHA REGRESAR — círculo blanco + flecha negra ──
            Box(
                modifier = Modifier
                    .statusBarsPadding()
                    .align(Alignment.TopStart)
                    .padding(start = 16.dp, top = 16.dp)
                    .size(48.dp)
                    .shadow(
                        elevation = 6.dp,
                        shape = CircleShape,
                        ambientColor = Color.Black.copy(alpha = 0.20f),
                        spotColor = Color.Black.copy(alpha = 0.12f)
                    )
                    .background(
                        color = Color.White,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(48.dp),
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = Color.Black
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Regresar",
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            // ── OVERLAY CON RECORTE ──────────────────────────────────────
            // Oscurece toda la pantalla excepto el área de escaneo,
            // permitiendo ver la cámara con total nitidez dentro del marco.
            Canvas(modifier = Modifier.fillMaxSize()) {
                val frameSizePx  = with(density) { frameSize.toPx() }
                val topPaddingPx = with(density) { topPadding.toPx() }

                val scanLeft   = (size.width - frameSizePx) / 2
                val scanTop    = topPaddingPx
                val scanRight  = scanLeft + frameSizePx
                val scanBottom = scanTop + frameSizePx

                val overlayPath = Path().apply {
                    addRect(Rect(0f, 0f, size.width, size.height))
                }
                val cutoutPath = Path().apply {
                    addRoundRect(
                        RoundRect(
                            scanLeft, scanTop, scanRight, scanBottom,
                            12.dp.toPx(), 12.dp.toPx()
                        )
                    )
                }
                drawPath(
                    path = Path().apply {
                        op(overlayPath, cutoutPath, PathOperation.Difference)
                    },
                    color = NeutralBlackSC.copy(alpha = 0.55f)
                )
            }

            // ── RECUADRO QR — desplazado hacia arriba ─────────────────────
            //
            // El frame se ubica en la parte superior de la pantalla para dejar
            // espacio a las instrucciones sin que éstas tapen el recuadro.
            //
            // Solo las esquinas cuadradas dibujadas con Canvas forman el marco
            // de lectura del QR.
            //
            // Para ajustar la posición vertical del recuadro modifica el topPadding:
            // val topPadding = screenHeight * 0.20f  // definido arriba

            // Línea de escaneo animada — dentro del frame
            if (isScanning) {
                Canvas(
                    modifier = Modifier
                        .size(frameSize)
                        .align(Alignment.TopCenter)
                        .offset(y = topPadding)
                ) {
                    val y = size.height * yOffset

                    // Línea principal
                    drawLine(
                        color       = BurgundyLightSC,
                        start       = Offset(0f, y),
                        end         = Offset(size.width, y),
                        strokeWidth = 5.dp.toPx()
                    )
                    // Resplandor suave
                    drawLine(
                        color       = BurgundyLightSC.copy(alpha = 0.30f),
                        start       = Offset(0f, y),
                        end         = Offset(size.width, y),
                        strokeWidth = 14.dp.toPx()
                    )
                }
            }

            // Esquinas cuadradas — único marco visible del QR
            // CAMBIO: Solo estas esquinas definen el recuadro; el borde redondeado fue eliminado
            // Para ajustar el tamaño y grosor de las esquinas modifica cornerSize y cornerThickness:
            Box(
                modifier = Modifier
                    .size(frameSize)
                    .align(Alignment.TopCenter)
                    .offset(y = topPadding)
            ) {
                val cornerSize      = 40.dp  // MODIFICA AQUÍ — largo de cada esquina
                val cornerThickness = 5.dp   // MODIFICA AQUÍ — grosor de cada esquina

                // Esquina superior izquierda
                Canvas(modifier = Modifier.size(cornerSize).align(Alignment.TopStart)) {
                    drawLine(color = cornerColor, start = Offset(0f, 0f), end = Offset(size.width, 0f), strokeWidth = cornerThickness.toPx())
                    drawLine(color = cornerColor, start = Offset(0f, 0f), end = Offset(0f, size.height), strokeWidth = cornerThickness.toPx())
                }
                // Esquina superior derecha
                Canvas(modifier = Modifier.size(cornerSize).align(Alignment.TopEnd)) {
                    drawLine(color = cornerColor, start = Offset(0f, 0f), end = Offset(size.width, 0f), strokeWidth = cornerThickness.toPx())
                    drawLine(color = cornerColor, start = Offset(size.width, 0f), end = Offset(size.width, size.height), strokeWidth = cornerThickness.toPx())
                }
                // Esquina inferior izquierda
                Canvas(modifier = Modifier.size(cornerSize).align(Alignment.BottomStart)) {
                    drawLine(color = cornerColor, start = Offset(0f, 0f), end = Offset(0f, size.height), strokeWidth = cornerThickness.toPx())
                    drawLine(color = cornerColor, start = Offset(0f, size.height), end = Offset(size.width, size.height), strokeWidth = cornerThickness.toPx())
                }
                // Esquina inferior derecha
                Canvas(modifier = Modifier.size(cornerSize).align(Alignment.BottomEnd)) {
                    drawLine(color = cornerColor, start = Offset(size.width, 0f), end = Offset(size.width, size.height), strokeWidth = cornerThickness.toPx())
                    drawLine(color = cornerColor, start = Offset(0f, size.height), end = Offset(size.width, size.height), strokeWidth = cornerThickness.toPx())
                }
            }

            // ── INSTRUCCIONES — al fondo, con fondo propio para legibilidad ─
            //
            // CAMBIO: Las instrucciones se agrupan en una Card con fondo semi-oscuro
            // propio para garantizar que las letras se lean bien sin depender del
            // overlay global. Los colores se aclaran para contrastar mejor sobre la cámara.
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        // MODIFICA AQUÍ para ajustar la oscuridad del fondo de instrucciones:
                        color = NeutralBlackSC.copy(alpha = 0.70f), // MODIFICA AQUÍ
                        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                    )
                    .padding(horizontal = 28.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isScanning) {

                    // Indicador de intentos
                    if (scanAttempts > 0) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment      = Alignment.CenterVertically
                        ) {
                            repeat(3) { index ->
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(
                                            color  = if (scanAttempts > index * 10) GoldSC else Color.White.copy(alpha = 0.3f),
                                            shape  = RoundedCornerShape(50)
                                        )
                                )
                            }
                        }
                    }

                    // Separador dorado
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 2.dp)
                            .background(GoldSC, RoundedCornerShape(1.dp))
                    )

                    // CAMBIO: Texto principal en GoldLightSC (más claro y legible sobre fondo oscuro)
                    // MODIFICA AQUÍ para cambiar el color del texto de instrucción principal:
                    Text(
                        text = "ACÉRCATE 8-15 cm AL QR",
                        color = GoldLightSC, // MODIFICA AQUÍ
                        textAlign = TextAlign.Center,
                        fontFamily = patria,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )

                    // CAMBIO: Texto secundario en blanco con alta opacidad para mejor lectura
                    // MODIFICA AQUÍ para cambiar el color de las instrucciones secundarias:
                    Text(
                        text = "• Mantén el teléfono firme\n• Asegura buena iluminación\n• Centra el QR en el marco",
                        color = Color.White.copy(alpha = 0.95f), // era 0.85f → MODIFICA AQUÍ
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )

                    // Tips de ayuda — siempre visibles
                    Text(
                        text = "Intenta limpiar la cámara o el código QR",
                        color = Color.White.copy(alpha = 0.90f),
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .background(BurgundySC.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    )

                    Text(
                        text = "Prueba con más luz o desde otro ángulo",
                        color = GoldLightSC,
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .background(BurgundySC.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    )

                } else {
                    // ── ÉXITO ─────────────────────────────────────────────
                    Text(
                        text = "✓ CÓDIGO DETECTADO",
                        color = GreenSuccessSC,
                        textAlign = TextAlign.Center,
                        fontFamily = patria,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                }
            }
        }
    }
}

// ─── ScannerOverlay simple — sin cambios funcionales ─────────────────────────
@Composable
fun ScannerOverlay(isScanning: Boolean = true) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanner")
    val yOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue  = 1f,
        animationSpec = infiniteRepeatable(
            animation  = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLine"
    )

    val borderColor by animateColorAsState(
        targetValue   = if (isScanning) GoldSC else GreenSuccessSC,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label         = "borderColor"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize().background(NeutralBlackSC.copy(alpha = 0.38f)))

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val screenWidth = maxWidth
            val frameSize   = (screenWidth * 0.75f).coerceAtMost(350.dp)

            Box(
                modifier = Modifier
                    .size(frameSize)
                    .align(Alignment.Center)
                    .border(3.dp, borderColor, RoundedCornerShape(16.dp))
            )

            if (isScanning) {
                Canvas(modifier = Modifier.size(frameSize).align(Alignment.Center)) {
                    val y = size.height * yOffset
                    drawLine(color = BurgundyLightSC, start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = 4.dp.toPx())
                }
            }

            Box(modifier = Modifier.size(frameSize).align(Alignment.Center)) {
                val cornerSize      = 30.dp
                val cornerThickness = 4.dp
                val cornerColor     = if (isScanning) GoldSC else GreenSuccessSC

                Canvas(modifier = Modifier.size(cornerSize).align(Alignment.TopStart)) {
                    drawLine(color = cornerColor, start = Offset(0f, 0f), end = Offset(size.width, 0f), strokeWidth = cornerThickness.toPx())
                    drawLine(color = cornerColor, start = Offset(0f, 0f), end = Offset(0f, size.height), strokeWidth = cornerThickness.toPx())
                }
                Canvas(modifier = Modifier.size(cornerSize).align(Alignment.TopEnd)) {
                    drawLine(color = cornerColor, start = Offset(0f, 0f), end = Offset(size.width, 0f), strokeWidth = cornerThickness.toPx())
                    drawLine(color = cornerColor, start = Offset(size.width, 0f), end = Offset(size.width, size.height), strokeWidth = cornerThickness.toPx())
                }
                Canvas(modifier = Modifier.size(cornerSize).align(Alignment.BottomStart)) {
                    drawLine(color = cornerColor, start = Offset(0f, 0f), end = Offset(0f, size.height), strokeWidth = cornerThickness.toPx())
                    drawLine(color = cornerColor, start = Offset(0f, size.height), end = Offset(size.width, size.height), strokeWidth = cornerThickness.toPx())
                }
                Canvas(modifier = Modifier.size(cornerSize).align(Alignment.BottomEnd)) {
                    drawLine(color = cornerColor, start = Offset(size.width, 0f), end = Offset(size.width, size.height), strokeWidth = cornerThickness.toPx())
                    drawLine(color = cornerColor, start = Offset(0f, size.height), end = Offset(size.width, size.height), strokeWidth = cornerThickness.toPx())
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(NeutralBlackSC.copy(alpha = 0.70f), RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (isScanning) "Centra el código QR en el marco" else "✓ Código detectado",
                    color = if (isScanning) GoldLightSC else GreenSuccessSC,
                    textAlign = TextAlign.Center,
                    fontFamily = patria,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "Asegúrate de tener buena iluminación",
                    color = Color.White.copy(alpha = 0.90f),
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp
                )
            }
        }
    }
}