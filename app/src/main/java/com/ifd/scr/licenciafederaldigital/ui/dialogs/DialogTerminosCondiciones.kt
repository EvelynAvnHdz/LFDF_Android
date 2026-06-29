package com.ifd.scr.licenciafederaldigital.ui.dialogs

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.tv.material3.OutlinedButtonDefaults
import com.ifd.scr.licenciafederaldigital.ui.theme.patria
import com.ifd.scr.licenciafederaldigital.util.UserPrefs
import kotlinx.coroutines.launch
import mx.sct.licencia.ferroviaria.R

// ─── TEXTO DE TÉRMINOS Y CONDICIONES ────────────────────────────────────────
// MODIFICA AQUÍ el contenido del mensaje de términos y condiciones:
private const val TERMINOS_TEXTO = """
Términos y Condiciones de Uso de la Aplicación Móvil de la Licencia Federal Digital Ferroviaria, para el personal técnico ferroviario regulado por el organismo descentralizado Agencia de Trenes y Transporte Público Integrado, sectorizado a la Secretaría de Infraestructura, Comunicaciones y Transportes.

Condiciones generales

Las condiciones generales que integran la aplicación “Licencia Federal Digital Ferroviaria”, que otorga la Agencia de Trenes y Transporte Público Integrado, sectorizada a la Secretaría de Infraestructura, Comunicaciones y Transportes, a través de las tiendas de los sistemas operativos para dispositivos móviles; IOS- App Store y ANDROID- Play Store/Google Play, serán aplicables al contenido de los términos y condiciones de uso descritas en el presente documento.

1. Definiciones

En lo sucesivo se entenderá para efectos de este documento como:

Aplicación para la Licencia Federal Digital Ferroviaria: Programa informático que permite descargar la Licencia Federal Digital Ferroviaria en un dispositivo de telefonía celular móvil y en donde se visualiza la licencia correspondiente.

ATTRAPI: La Agencia de Trenes y Transporte Público Integrado; organismo descentralizado con personalidad jurídica, patrimonio propio, autonomía técnica y de gestión sectorizado a la Secretaría.

Caso fortuito o de fuerza mayor: Sucesos de la naturaleza o hechos del hombre que provocan una imposibilidad material a la ATTRAPI para ofrecer el servicio del aplicativo Licencia Federal Digital Ferroviaria.

Licencia Federal Digital Ferroviaria: Documento emitido a través de la Ventanilla Única (VU) por la ATTRAPI, que acredita que el personal técnico ferroviario cuenta con las capacidades técnicas y psicofísicas para operar o auxiliar en la operación del equipo ferroviario, de acuerdo con sus funciones y previo cumplimiento de los requisitos previstos en la Ley Reglamentaria del Servicio Ferroviario, Reglamento y demás disposiciones aplicables.

Personal Técnico Ferroviario: Trabajador de un concesionario o asignatario que cuenta con licencia federal ferroviaria a que se refiere el artículo 40 de la Ley Reglamentaria del Servicio Ferroviario que opere o auxilie en la operación del Equipo Ferroviario.

PIN: Contraseña de cuatro dígitos registrada en el aplicativo de Licencia Federal Digital Ferroviaria.

SICT: Secretaría de Infraestructura, Comunicaciones y Transportes.

Usuario: El titular de la Licencia Federal Digital Ferroviaria.

2. Términos

I.	El Usuario manifiesta haber solicitado a la SICT / ATTRAPI su Licencia Federal Digital Ferroviaria descargable en su dispositivo de telefonía celular móvil.
II.	La SICT / ATTRAPI manifiesta que los datos personales recabados del Usuario serán incorporados y protegidos en sus sistemas, de conformidad las disposiciones legales, y administrativas vigentes y aplicables a la confidencialidad y protección de datos.
III.	La SICT / ATTRAPI manifiesta que no almacena, ni conoce el contenido de la clave privada de la e. firma y/o de su PIN utilizados en el aplicativo para la Licencia Federal Digital Ferroviaria.
IV.	La SICT / ATTRAPI manifiesta que el Usuario podrá corregir y/o actualizar sus datos personales, para ello, deberá realizar el trámite que corresponda de acuerdo con el dato que se requiera cambiar o actualizar.
V.	El Usuario será el único responsable de la información y datos que integre y capture para el uso de la aplicación Licencia Federal Digital Ferroviaria.
VI.	El Usuario reconoce y acepta que el uso de la Licencia Federal Digital Ferroviaria está bajo su exclusiva responsabilidad, por lo que asume el compromiso de su buen uso, de conformidad con la normatividad aplicable para la operación, conducción, pilotaje o auxilio en la operación de los vehículos autorizados de acuerdo con la categoría o las categorías que tenga autorizadas.
VII.	El usuario contará con un PIN con el cual podrá acceder al aplicativo para descargar y mostrar su Licencia Federal Digital Ferroviaria.
VIII.	El Usuario se obliga a realizar los trámites necesarios para mantener vigentes y resguardados los medios de autenticación de su Licencia Federal Digital Ferroviaria, sin embargo, en caso de que la licencia sea revocada, suspendida o cancelada no podrá utilizarla en el apartado que requiera las credenciales de acceso. En caso de pérdida u olvidó del PIN, el sistema le permitirá capturar su número de expediente y registrar un nuevo PIN.
IX.	El usuario reconoce y acepta que no se genera una obligación para la ATTRAPI/SICT, de ofrecer funcionalidades distintas o adicionales a las proporcionadas por la Licencia Federal Digital Ferroviaria.
X.	La SICT / ATTRAPI deberá mantener la funcionalidad del aplicativo para la Licencia Federal Digital de forma permanente, pudiendo suspenderse únicamente por caso fortuito o fuerza mayor, debiendo informarlo oportunamente a los Usuarios.

3. Condiciones

El servicio del aplicativo estará disponible una vez instalado en un dispositivo móvil con sistema operativo IOS o Android y con datos para el consumo de internet; previa operación, el usuario deberá autenticarse con su PIN. El aplicativo podrá operar con conexión a internet o sin ella.

El Usuario acepta las condiciones de operación y límites de responsabilidad de la SICT / ATTRAPI en su calidad de prestador del servicio electrónico, por lo que reconoce la aceptación de los términos y condiciones descritas y especificadas en este documento.

4. Modificaciones

Las presentes Condiciones de Uso y Términos de la Aplicación Licencia Federal Digital Ferroviaria de la SICT / ATTRAPI pueden sufrir modificaciones, cambios o actualizaciones con la finalidad de optimizar su operación y garantizar la legalidad de su uso, por lo que le mantendremos informado sobre los cambios que puedan efectuarse, a través del sitio https://www.gob.mx/attrapi/articulos/licencia-federal-ferroviaria-ferroviaria

Ciudad de México, a 8 de mayo de 2026.

"""

// ─── Paleta — consistente con el resto de la aplicación ─────────────────────
private val BurgundyD = Color(0xFF611232)
private val GoldD     = Color(0xFFA57F2C)
private val GrayD     = Color(0xFF98989A)
private val BlackD    = Color(0xFF161A1D)

@Composable
fun DialogTerminosCondiciones(
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    // val dataViewModel: DataViewModel = viewModel()   // ← comentado: ya no se usa API
    val scope      = rememberCoroutineScope()
    val activity   = LocalContext.current as? Activity
    val appContext = LocalContext.current.applicationContext

    // LaunchedEffect(Unit) {
    //     dataViewModel.termsCondition()               // ← comentado: texto manual
    // }

    Dialog(onDismissRequest = { }) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape    = RoundedCornerShape(16.dp),
            colors   = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
            ) {

                // ── ENCABEZADO con fondo guinda ──────────────────────────
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BurgundyD)
                        .padding(vertical = 18.dp, horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // MODIFICA AQUÍ para cambiar el título del diálogo:
                    Text(
                        text       = "Términos y Condiciones",
                        fontFamily = patria,
                        fontSize   = 20.sp,          // MODIFICA AQUÍ — tamaño del título
                        fontWeight = FontWeight.Bold,
                        color      = Color.White,
                        textAlign  = TextAlign.Center,
                        modifier   = Modifier.fillMaxWidth()
                    )
                }

                // Línea dorada bajo el encabezado — igual que en las demás pantallas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(GoldD)
                )

                // ── CUERPO DEL TEXTO ─────────────────────────────────────
                // La columna tiene scroll propio para no agrandar demasiado el diálogo
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)              // MODIFICA AQUÍ — altura del área de texto
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    // El texto se toma directamente de la constante TERMINOS_TEXTO de arriba
                    // MODIFICA el contenido en la constante al inicio del archivo

                    // ── Código original comentado (carga desde API) ──
                    // val termsState = dataViewModel.termsResult.collectAsState().value
                    // when {
                    //     termsState == null -> {
                    //         CircularProgressIndicator(color = colorResource(id = R.color.main_color))
                    //     }
                    //     termsState.results.isEmpty() -> {
                    //         Text(text = "Sin información.", color = Color.Gray)
                    //     }
                    //     else -> {
                    //         termsState.results.firstOrNull()?.CDSCLEYENDA?.let { content ->
                    //             Text(text = content, fontSize = 16.sp)
                    //         }
                    //     }
                    // }

                    // MODIFICA AQUÍ para cambiar el tamaño y color del texto del cuerpo:
                    Text(
                        text       = TERMINOS_TEXTO.trim(),
                        fontSize   = 14.sp,          // MODIFICA AQUÍ — tamaño del texto
                        color      = BlackD,          // MODIFICA AQUÍ — color del texto
                        lineHeight = 22.sp,
                        textAlign  = TextAlign.Justify
                    )
                }

                // Línea divisora sutil antes de los botones
                Box(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(GrayD.copy(alpha = 0.25f))
                )

                // ── BOTONES ───────────────────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    // Botón "No Acepto" — contorno guinda
                    OutlinedButton(
                        onClick = {
                            onReject()
                            activity?.finish()
                        },
                        shape  = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = BurgundyD
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BurgundyD)
                    ) {
                        // MODIFICA AQUÍ para cambiar el texto del botón de rechazo:
                        Text("No Acepto", fontFamily = patria, fontSize = 14.sp)
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    // Botón "Acepto" — relleno guinda (acción principal)
                    Button(
                        onClick = {
                            scope.launch { UserPrefs.setTermsAccepted(appContext, true) }
                            onAccept()
                        },
                        shape  = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BurgundyD,  // MODIFICA AQUÍ — fondo del botón
                            contentColor   = Color.White // MODIFICA AQUÍ — texto del botón
                        )
                    ) {
                        // MODIFICA AQUÍ para cambiar el texto del botón de aceptar:
                        Text("Acepto", fontFamily = patria, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}