package com.ifd.scr.licenciafederaldigital.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import mx.sct.licencia.ferroviaria.R
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.navigation.BottomBar
import com.ifd.scr.licenciafederaldigital.ui.components.ScanBackButton
import com.ifd.scr.licenciafederaldigital.ui.theme.patria
import com.ifd.scr.licenciafederaldigital.util.UserPrefs
import com.ifd.scr.licenciafederaldigital.viewmodel.LicenseViewModel
import kotlinx.coroutines.launch



// ── Paleta unificada ────────────────────────────────────────
private val NeutralBlackPN = Color(0xFF161A1D)
private val BurgundyPN     = Color(0xFF611232)
private val CoolGrayPN     = Color(0xFF98989A)
private val GoldPN         = Color(0xFFA57F2C)

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun PageNav(navController: NavHostController) {
    val context       = LocalContext.current
    val configuration = LocalConfiguration.current
    val screenWidth   = configuration.screenWidthDp.dp
    val isSmallScreen = screenWidth < 360.dp

    val titleFontSize     = if (isSmallScreen) 20.sp else 22.sp
    val horizontalPadding = if (isSmallScreen) 16.dp else 20.dp

    val isScanSession by UserPrefs.isScanSession(context).collectAsState(initial = false)

    val database: AppDatabase = AppDatabase.getDatabase(context)
    val licenseViewModel: LicenseViewModel = viewModel(
        factory = LicenseViewModel.LicenseViewModelFactory(database)
    )

    val activity = LocalContext.current as Activity

    // ── Destino de regreso según autenticación ──────────
    var backDestination by remember { mutableStateOf("home") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val db = AppDatabase.getDatabase(context)
        val pin = db.userDao().pinDao()?.pin
        backDestination = if (pin != null) "login_pin" else "home"
    }

    // ── Sin cambios de backend ───────────────────────────────────────────────
    val localLicenseWithMedia by licenseViewModel.localLicenseWithMedia.collectAsState()
    val localRemarks          by licenseViewModel.localRemarks.collectAsState()
    val scannedLicense        by UserPrefs.getLicenciaScan(context).collectAsState(initial = null)

    val nombreTitular = when {
        scannedLicense != null -> {
            "${scannedLicense?.nombre} ${scannedLicense?.apellidoPaterno} ${scannedLicense?.apellidoMaterno}"
        }
        localLicenseWithMedia?.license != null -> {
            val l = localLicenseWithMedia!!.license
            "${l.nombre} ${l.appellido_paterno} ${l.appellido_materno}"
        }
        else -> "No Disponible"
    }

    val nacionalidadTitular = scannedLicense?.nacionalidad
        ?: localLicenseWithMedia?.license?.nacionalidad
        ?: "No Disponible"

    val base64Imagen = scannedLicense?.media?.image?.base64
        ?: localLicenseWithMedia?.media?.find { it.name == "image" }?.value

    LaunchedEffect(Unit) {
        UserPrefs.clearUpdate(context)
        UserPrefs.setUpdate(context, "2")
        licenseViewModel.loadLocalLicense(userId = 1)
        licenseViewModel.loadLocalRemarks(licenseId = 1)
    }
    // ────────────────────────────────────────────────────────────────────────

    Scaffold(
        bottomBar = { BottomBar(navController) }
    ) { padding ->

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

        // ── CONTENEDOR PRINCIPAL con fondo ────────────────────────────────
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {

            // 🔹 FONDO — sin cambios
            Image(
                painter = painterResource(R.drawable.bg_app),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // 🔹 OVERLAY — sin cambios
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.65f))
            )

            // ── ESTRUCTURA: encabezado fijo + contenido scrolleable ────────
            Column(modifier = Modifier.fillMaxSize()) {

                // ════════════════════════════════════════════════════════════
                // ENCABEZADO FIJO — NO hace scroll (sin cambios de diseño)
                // ════════════════════════════════════════════════════════════
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(24.dp))

                    // Logo — sin cambios
                    Image(
                        painter = painterResource(R.drawable.headerimage),
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth(0.54f)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Título — sin cambios
                    Text(
                        text = "Licencia Federal Digital",
                        fontFamily = patria,
                        fontSize = titleFontSize,
                        fontWeight = FontWeight.Bold,
                        color = BurgundyPN,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    val tipoTransporteText = when {
                        scannedLicense?.transporte != null ->
                            if (scannedLicense!!.transporte == 3) "Ferroviaria" else ""
                        localLicenseWithMedia?.license?.transporte != null ->
                            if (localLicenseWithMedia!!.license.transporte == 3) "Ferroviaria" else ""
                        else -> ""
                    }

                    if (tipoTransporteText.isNotEmpty()) {
                        Text(
                            text = tipoTransporteText,
                            fontFamily = patria,
                            fontSize = titleFontSize,
                            fontWeight = FontWeight.Bold,
                            color = BurgundyPN,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Línea dorada — sin cambios
                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .size(width = 48.dp, height = 2.dp)
                            .background(GoldPN, RoundedCornerShape(1.dp))
                    )



                    Spacer(modifier = Modifier.height(20.dp))
                }

                // ════════════════════════════════════════════════════════════
                // CONTENIDO SCROLLEABLE — foto en adelante
                // ════════════════════════════════════════════════════════════
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = horizontalPadding),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    // ── FOTO + NOMBRE ─────────────────────────────────────
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // CAMBIO: Marco guinda a la foto igual que en la credencial
                        // Para ajustar el tamaño del marco modifica border width (actualmente 3.dp)
                        // Para ajustar el radio de las esquinas modifica RoundedCornerShape (actualmente 14.dp)
                        Box(
                            modifier = Modifier
                                .weight(0.42f)
                                .shadow(
                                    elevation = 6.dp,
                                    shape = RoundedCornerShape(14.dp),
                                    ambientColor = Color.Black,
                                    spotColor = Color.Black
                                )
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .border(
                                    width = 3.dp,           // MODIFICA AQUÍ — grosor del marco
                                    color = BurgundyPN,     // MODIFICA AQUÍ — color del marco
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .padding(4.dp)
                        ) {
                            val profileImage = remember(base64Imagen) {
                                base64ToImageBitmapEPI(base64Imagen)
                            }
                            if (profileImage != null) {
                                Image(
                                    bitmap = profileImage,
                                    contentDescription = "Foto del titular",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(0.75f),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Image(
                                    painter = painterResource(R.drawable.image_ic),
                                    contentDescription = "Foto por defecto",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(0.75f),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }

                        // CAMBIO: Nombre en color verde (gobmx_green) con fuente Patria
                        // Para modificar el color del nombre cambia colorResource aquí:
                        Text(
                            text = nombreTitular,
                            fontFamily = patria,                                  // Patria: nombre es dato importante
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = colorResource(id = R.color.gobmx_green),      // MODIFICA AQUÍ — color del nombre
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp,
                            modifier = Modifier.weight(0.58f)
                        )
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    SectionDividerPN()
                    Spacer(modifier = Modifier.height(5.dp))
                    // ── DATOS PERSONALES en dos columnas para aprovechar espacio ──
                    // CAMBIO: Expediente y CURP en la misma fila para reducir altura
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // No. Expediente — columna izquierda
                        InfoItemPN(
                            label = "No. Expediente",
                            value = when {
                                scannedLicense != null        -> "${scannedLicense?.numExpedienteMed}"
                                localLicenseWithMedia != null -> "${localLicenseWithMedia!!.license.num_expediente_med}"
                                else                          -> ""
                            },
                            // MODIFICA AQUÍ para cambiar el tamaño del valor de Expediente:
                            valueFontSize = 17.sp,  // MODIFICA AQUÍ
                            modifier = Modifier.weight(1f)
                        )

                        InfoItemPN(
                            // Nacionalidad — fila completa centrada
                                label = "Nacionalidad",
                                value = nacionalidadTitular,
                                // MODIFICA AQUÍ para cambiar el tamaño del valor de Nacionalidad:
                                valueFontSize = 17.sp,  // MODIFICA AQUÍ
                                modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(19.dp))

                    // CURP — fila completa centrada
                    InfoItemPN(
                        label = "CURP",
                        value = when {
                            scannedLicense != null        -> "${scannedLicense?.curp}"
                            localLicenseWithMedia != null -> "${localLicenseWithMedia!!.license.curp}"
                            else                          -> ""
                        },
                        // MODIFICA AQUÍ para cambiar el tamaño del valor de CURP:
                        valueFontSize = 17.sp,  // MODIFICA AQUÍ — más pequeño porque el CURP es largo
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    SectionDividerPN()
                    Spacer(modifier = Modifier.height(5.dp))
                    // ── OBSERVACIONES ─────────────────────────────────────
                    // CAMBIO: "OBSERVACIONES" mantiene fuente Patria (dato importante)
                    Text(
                        text = "OBSERVACIONES",
                        fontFamily = patria,        // Patria: encabezado de sección importante
                        color = BurgundyPN,
                        // MODIFICA AQUÍ para cambiar el tamaño del título de observaciones:
                        fontSize = 16.sp,           // MODIFICA AQUÍ (era 13.sp)
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Observaciones — sin cambios de backend
                    if (scannedLicense?.observaciones != null) {
                        val obs = scannedLicense!!.observaciones
                        obs.LENTES?.takeIf { it.isNotBlank() }?.let {
                            ObservationRow("LENTES", it)
                        }
                        obs.DIABETES?.takeIf { it.isNotBlank() }?.let {
                            ObservationRow("DIABETES", it)
                        }
                        obs.HIPERTENSION?.takeIf { it.isNotBlank() }?.let {
                            ObservationRow("HIPERTENSIÓN", it)
                        }
                    } else if (!localRemarks.isNullOrEmpty()) {
                        localRemarks!!.forEach { remark ->
                            val label = remark.name
                            val value = remark.value
                            if (!label.isNullOrBlank() && !value.isNullOrBlank()) {
                                ObservationRow(label, value)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

// ─── Item de información ────────────────────────────────────────────────────
// CAMBIO: Se agregó modifier para poder usarlo en Row (weight) o fillMaxWidth
// CAMBIO: Fuente cambiada a sistema (sin Patria) — los datos no son "importantes"
//         Solo el nombre y OBSERVACIONES usan Patria
@Composable
private fun InfoItemPN(
    label: String,
    value: String,
    valueFontSize: androidx.compose.ui.unit.TextUnit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Valor del dato — sin Patria, dato informativo
        // MODIFICA AQUÍ para cambiar el tamaño de los valores en general:
        Text(
            text = value.ifEmpty { "—" },
            fontWeight = FontWeight.Bold,   // Sin fontFamily = patria (solo datos, no encabezados)
            fontSize = valueFontSize,
            color = NeutralBlackPN,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(4.dp))
        // Etiqueta del campo — guinda, pequeña
        // MODIFICA AQUÍ para cambiar el tamaño de las etiquetas (No. Expediente, CURP, etc.):
        Text(
            text = label.uppercase(),
            color = BurgundyPN,
            fontSize = 12.sp,               // MODIFICA AQUÍ — tamaño de etiquetas
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.6.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// ─── Separador sutil ────────────────────────────────────────────────────────
@Composable
private fun SectionDividerPN() {
    Box(
        modifier = Modifier
            .padding(horizontal = 32.dp, vertical = 18.dp)
            .fillMaxWidth()
            .height(1.dp)
            .background(CoolGrayPN.copy(alpha = 0.3f))
    )
}

// ─── Fila de observación ────────────────────────────────────────────────────
// CAMBIO: Se quitó el parámetro fontSize — se unifica en un tamaño fijo legible
// CAMBIO: Fuente Patria se mantiene aquí porque son datos que remarcan condiciones médicas
// Para modificar el tamaño del texto de observaciones cambia el fontSize aquí:
@Composable
fun ObservationRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            fontFamily = patria,            // Patria: condición médica importante
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,              // MODIFICA AQUÍ — tamaño del nombre de la observación
            color = BurgundyPN
        )
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            fontFamily = patria,            // Patria: valor de condición médica importante
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,              // MODIFICA AQUÍ — tamaño del valor de la observación
            color = NeutralBlackPN
        )
    }
}

fun base64ToImageBitmapEPI(base64: String?): ImageBitmap? {
    if (base64.isNullOrEmpty()) return null
    return try {
        val cleanBase64 = base64.substringAfter(",")
        val imageBytes  = Base64.decode(cleanBase64, Base64.DEFAULT)
        val bitmap      = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
        bitmap?.asImageBitmap()
    } catch (e: Exception) {
        null
    }
}