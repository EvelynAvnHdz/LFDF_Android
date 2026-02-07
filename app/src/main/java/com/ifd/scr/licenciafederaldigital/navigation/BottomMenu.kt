package com.ifd.scr.licenciafederaldigital.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.ifd.scr.licenciafederaldigital.R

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
            "Términos"
        ),
        BottomNavItem(
            "create_qr",
            rememberVectorPainter(Icons.Default.QrCode),
            "QR"
        )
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
                    Text(item.label)
                }
            )
        }
    }
}
data class BottomNavItem(
    val route: String,
    val icon: Painter,
    val label: String
)
