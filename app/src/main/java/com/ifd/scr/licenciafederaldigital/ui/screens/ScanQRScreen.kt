package com.ifd.scr.licenciafederaldigital.ui.screens

import android.Manifest
import android.content.pm.PackageManager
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
import androidx.compose.material3.Text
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
import java.util.concurrent.Executors
import android.util.Base64
import com.ifd.scr.licenciafederaldigital.util.protocolToLicense
import java.nio.charset.StandardCharsets


@OptIn(ExperimentalGetImage::class)
@Composable
fun ScanQR(navController: NavController) {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val cameraProviderFuture = remember {
        ProcessCameraProvider.getInstance(context)
    }

    // ---------- PERMISO CÁMARA ----------
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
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

    // ---------- CONTROL DE ESCANEO ----------
    var scanned by rememberSaveable { mutableStateOf(false) }

    // ---------- UI ----------
    if (hasCameraPermission) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {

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

                                val image = InputImage.fromMediaImage(
                                    mediaImage,
                                    imageProxy.imageInfo.rotationDegrees
                                )

                                scanner.process(image)
                                    .addOnSuccessListener { barcodes ->
                                        val barcode = barcodes.firstOrNull()
                                        if (barcode != null && !scanned) {
                                            val compressedText = barcode.rawValue
                                            Log.e("QR 1", "QR: $compressedText")
                                            if (compressedText.isNullOrEmpty()) {
                                                Log.e("QR 2", "QR vacío o inválido")
                                                return@addOnSuccessListener
                                            }

                                            try {
                                                val decompressed = LZString.decompressFromUTF16(compressedText)
                                                    ?: throw Exception("Error al descomprimir")

                                                Log.e("QR 3", "Texto descomprimido: $decompressed")

                                                // Paso siguiente (Base64)
                                                val protocol = String(
                                                    android.util.Base64.decode(decompressed, android.util.Base64.DEFAULT),
                                                    Charsets.UTF_8
                                                )

                                                Log.e("QR 4", protocol)

                                            } catch (e: Exception) {
                                                Log.e("QR 5", "QR no compatible", e)
                                            }
                                        }
                                        /*
                                        if (barcode != null && !scanned) {
                                            val compressedText = barcode.rawValue
                                            val decompressed = LZString.decompressFromUTF16(compressedText)
                                            Log.e("Descomprimir", "Texto descomprimido: $decompressed")
                                            val rawQR = barcode.rawValue ?: ""
                                            try {
                                                // PASO 1: Descomprimir
                                                val decompressed = LZString.decompressFromUTF16(rawQR)

                                                if (!decompressed.isNullOrEmpty()) {
                                                    // PASO 2: Verificar si es directo o Base64
                                                    val finalString = if (decompressed.contains("|")) {
                                                        decompressed // Ya es el texto final
                                                    } else {
                                                        // Es un Base64, lo limpiamos y decodificamos
                                                        var cleanB64 = decompressed.replace(Regex("[^A-Za-z0-9+/=]"), "")
                                                        while (cleanB64.length % 4 != 0) cleanB64 += "="

                                                        val decoded = Base64.decode(cleanB64, Base64.DEFAULT)
                                                        String(decoded, StandardCharsets.UTF_8)
                                                    }

                                                    // PASO 3: Mapear
                                                    if (finalString.contains("|")) {
                                                        val license = protocolToLicense(finalString)
                                                        if (license.nombre.isNotEmpty()) {
                                                            scanned = true
                                                            ContextCompat.getMainExecutor(context).execute {
                                                                navController.navigate("home") {
                                                                    popUpTo("scan_qr") { inclusive = true }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            } catch (e: Exception) {
                                                Log.e("LFD", "Error en proceso: ${e.message}")
                                            }
                                        }
                                        */
                                    }.addOnCompleteListener { imageProxy.close() }
                            } else {
                                imageProxy.close()
                            }
                        }

                        try {
                            cameraProvider.unbindAll()

                            val cameraSelector = CameraSelector.Builder()
                                .requireLensFacing(CameraSelector.LENS_FACING_BACK)
                                .build()

                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                preview,
                                imageAnalysis
                            )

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

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Esperando permiso de cámara…",
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ScannerOverlay() {

    Box(modifier = Modifier.fillMaxSize()) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
        )

        val frameSize = 300.dp

        Box(
            modifier = Modifier
                .size(frameSize)
                .align(Alignment.Center)
                .border(
                    3.dp,
                    Color.White.copy(alpha = 0.7f),
                    RoundedCornerShape(12.dp)
                )
        )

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

        Text(
            text = "Mantenga el QR enfocado y bien iluminado",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp)
                .fillMaxWidth(),
            color = Color.White,
            textAlign = TextAlign.Center
        )
    }
}
fun decodeUtf16(bytes: ByteArray): String {
    // Usa UTF-16 con detección automática del BOM (Byte Order Mark)
    return String(bytes, Charsets.UTF_16)
}