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
import android.graphics.Bitmap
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
import com.ifd.scr.licenciafederaldigital.data.model.Media
import com.ifd.scr.licenciafederaldigital.navigation.BottomBar
import com.ifd.scr.licenciafederaldigital.util.UserPrefs
import com.ifd.scr.licenciafederaldigital.viewmodel.DataViewModel
import com.ifd.scr.licenciafederaldigital.viewmodel.LicenseViewModel
import kotlinx.coroutines.flow.first
import mx.sct.licencia.getProtocol

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RailwayLicenseScreen(
    navController: NavHostController,
    expedienteMedico: String?
) {
    val database: AppDatabase = AppDatabase.getDatabase(LocalContext.current)
    val dataViewModel: DataViewModel = viewModel()
    val licenseData by dataViewModel.licenceResult.collectAsState()
    val context = LocalContext.current
    val licenseViewModel: LicenseViewModel = viewModel(
        factory = LicenseViewModel.LicenseViewModelFactory(database)
    )


    val localLicenseWithMedia by licenseViewModel.localLicenseWithMedia.collectAsState()

    val localLicense = localLicenseWithMedia?.license
    val localMediaList = localLicenseWithMedia?.media

    val imageMedia = localMediaList?.find { it.name == "image" }
    val firmaMedia = localMediaList?.find { it.name == "firma" }

    val displayLicense = licenseData?.licencia ?: localLicense

    var savedProtocol by remember { mutableStateOf<String?>(null) }
    if (expedienteMedico.toString() == "-1") {
        LaunchedEffect(Unit) {
            savedProtocol = context.getProtocol()
            Log.e("DataStore", "Protocolo guardado: $savedProtocol")
        }
    }



    LaunchedEffect(Unit) {
        licenseViewModel.loadLocalLicense(userId = 1)
        val password = UserPrefs.getPassword(context).first()
        //dataViewModel.getLicense("E41R93", "586133")
        if (password != null) {
            dataViewModel.getLicense(password, expedienteMedico)
        }
    }
    LaunchedEffect(licenseData) {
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

    Scaffold(
        bottomBar = { BottomBar(navController) }
    ) { padding ->

        if(expedienteMedico.toString() == "-1"){
            //Data guardar en data store
            Log.e("Datos de data store ", expedienteMedico.toString())
        }else{
            if (displayLicense == null && localLicense == null) {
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
                            text = "Esto tomara solo un momento.",
                            modifier = Modifier
                                .padding(8.dp)
                                .fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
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
                        // Header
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

                            Log.e("IMAGE", "=== STARTING IMAGE DECODE ===")
                            Log.e("IMAGE", "Image Base64 is null? ${imageBase64 == null}")
                            Log.e("IMAGE", "Image Base64 length: ${imageBase64?.length ?: 0}")
                            Log.e("IMAGE", "Source: ${if (licenseData != null) "API" else "LOCAL DB"}")

                            val profileImage = remember(imageBase64) {
                                val result = base64ToImageBitmap(imageBase64)
                                Log.e("IMAGE", "Decode result: ${if (result != null) "SUCCESS" else "FAILED"}")
                                result
                            }

                            if (profileImage != null) {
                                Log.e("IMAGE", "✅ Showing decoded image")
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
                                Log.e("IMAGE", "Showing default image - decode failed")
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

                        // Vigencia y Expediente
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                Text(
                                    text = if (licenseData != null) {
                                        "${licenseData!!.licencia.inicioVigencia} - ${licenseData!!.licencia.finVigencia}" ?: "N/A"
                                    } else {
                                        "${localLicense?.inicio_vigencia} - ${localLicense?.fin_vigencia}" ?: "N/A"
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

fun base64ToBitmap(base64String: String): Bitmap? {
    return try {
        val decodedBytes = Base64.decode(base64String, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
    } catch (e: Exception) {
        Log.e("Base64", "Error al decodificar base64", e)
        null
    }
}

fun base64ToImageBitmap(base64: String?): ImageBitmap? {
    if (base64.isNullOrEmpty()) {
        Log.e("Base64ToImageBitmap", "Base64 string is null or empty")
        return null
    }

    return try {
        Log.e("Base64ToImageBitmap", "Starting decode")
        Log.e("Base64ToImageBitmap", "Original length: ${base64.length}")
        Log.e("Base64ToImageBitmap", "First 50 chars: ${base64.take(50)}")

        // Limpiar el base64 de posibles prefijos y espacios
        val cleanBase64 = base64
            .replace("data:image/jpeg;base64,", "")
            .replace("data:image/jpg;base64,", "")
            .replace("data:image/png;base64,", "")
            .replace("\n", "")
            .replace("\r", "")
            .replace(" ", "")
            .trim()

        Log.e("Base64ToImageBitmap", "Clean base64 length: ${cleanBase64.length}")
        Log.e("Base64ToImageBitmap", "Clean first 50 chars: ${cleanBase64.take(50)}")

        // Decodificar
        val imageBytes = Base64.decode(cleanBase64, Base64.DEFAULT)
        Log.e("Base64ToImageBitmap", "Decoded bytes length: ${imageBytes.size}")

        // Crear bitmap
        val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)

        if (bitmap == null) {
            Log.e("Base64ToImageBitmap", "❌ BitmapFactory returned NULL")

            // Intentar con diferentes flags
            val options = BitmapFactory.Options()
            options.inJustDecodeBounds = true
            BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size, options)
            Log.e("Base64ToImageBitmap", "Image info - Width: ${options.outWidth}, Height: ${options.outHeight}, MimeType: ${options.outMimeType}")

            return null
        }

        Log.e("Base64ToImageBitmap", "✅ Bitmap created successfully: ${bitmap.width}x${bitmap.height}")

        val imageBitmap = bitmap.asImageBitmap()
        Log.e("Base64ToImageBitmap", "✅ ImageBitmap created successfully")

        imageBitmap

    } catch (e: IllegalArgumentException) {
        Log.e("Base64ToImageBitmap", "❌ IllegalArgumentException - Invalid base64: ${e.message}", e)
        null
    } catch (e: OutOfMemoryError) {
        Log.e("Base64ToImageBitmap", "❌ OutOfMemoryError - Image too large: ${e.message}", e)
        null
    } catch (e: Exception) {
        Log.e("Base64ToImageBitmap", "❌ Exception - Error decoding: ${e.message}", e)
        e.printStackTrace()
        null
    }
}