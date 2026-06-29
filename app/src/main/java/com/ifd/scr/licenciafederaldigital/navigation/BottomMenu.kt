package com.ifd.scr.licenciafederaldigital.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import mx.sct.licencia.ferroviaria.R
import com.ifd.scr.licenciafederaldigital.ui.theme.patria

// ── Paleta — consistente con el resto de la aplicación ──────────────────────
private val BarBackground  = Color(0xFFFFFFFF)   // fondo blanco puro
private val BurgundyBar    = Color(0xFF611232)   // guinda — ítem seleccionado
private val GoldBar        = Color(0xFFA57F2C)   // dorado — línea superior y dot indicador
private val GrayBar        = Color(0xFF98989A)   // gris — ítem no seleccionado
private val IndicatorColor = Color(0xFFF5E8EC)   // guinda muy claro — pill del ítem activo

@Composable
fun BottomBar(navController: NavHostController) {

    val items = listOf(
        BottomNavItem(
            "license_preview/138993",
            rememberVectorPainter(Icons.Default.Person),
            "Licencia"
        ),
        BottomNavItem(
            "page_navigation",
            painterResource(id = R.drawable.ig_heart),
            "EPI"
        ),
        BottomNavItem(
            "terminos_screen",
            rememberVectorPainter(Icons.Default.Badge),
            "Fundamento"
        ),
        BottomNavItem(
            "create_qr",
            rememberVectorPainter(Icons.Default.QrCode),
            "QR"
        )
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)           // MODIFICA AQUÍ — grosor de la línea dorada
                .background(GoldBar)
        )

        NavigationBar {
            val currentRoute = navController
                .currentBackStackEntryAsState().value?.destination?.route

            items.forEach { item ->
                NavigationBarItem(
                    selected = currentRoute == item.route,
                    onClick = {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = {
                        Icon(
                            painter = item.icon,
                            contentDescription = item.label
                        )
                    },
                    label = {
                        Text(item.label,
                            fontFamily = patria, // MODIFICA AQUÍ
                            fontWeight =  FontWeight.Normal,
                            fontSize   = 13.sp  // MODIFICA AQUÍ — tamaño de las etiquetas
                        )
                    }
                )
            }
        }
    }
}
data class BottomNavItem(
    val route: String,
    val icon: Painter,
    val label: String
)
