package com.ifd.scr.licenciafederaldigital.navigation


import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.licenciaferroviaria.SmsVerificationScreen
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.ui.screens.AddPin
import com.ifd.scr.licenciafederaldigital.ui.screens.ConfirmPin
import com.ifd.scr.licenciafederaldigital.ui.screens.DownloadLicense
import com.ifd.scr.licenciafederaldigital.ui.screens.ExpedienteScreen
import com.ifd.scr.licenciafederaldigital.ui.screens.HomeScreen
import com.ifd.scr.licenciafederaldigital.ui.screens.LoginPin
import com.ifd.scr.licenciafederaldigital.ui.screens.PageNav
import com.ifd.scr.licenciafederaldigital.ui.screens.QRCodeView
import com.ifd.scr.licenciafederaldigital.ui.screens.RailwayLicenseScreen
import com.ifd.scr.licenciafederaldigital.ui.screens.ScanQR
import com.ifd.scr.licenciafederaldigital.ui.screens.TerminosScreen


@Composable
fun AppNavHost(
    database: AppDatabase,
    startDestination:String,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        //Pantalla 0: Login si ya esta registrado
        composable("login") {
            HomeScreen(navController)
        }
        composable("login_pin") {
            LoginPin(navController)
        }


        //Pantalla 1
        composable("home") {
            HomeScreen(navController)
        }
        //Pantalla 2
        composable("download_license") {
            DownloadLicense(navController)
        }
        //Pantalla 3
        composable(
            route = "pin_screen/{codigo}/{curp}/{telefono}/{contrasena}",
            arguments = listOf(
                navArgument("codigo") {
                    type = NavType.StringType
                },
                navArgument("curp") {
                    type = NavType.StringType
                },
                navArgument("telefono") {
                    type = NavType.StringType
                },
                navArgument("contrasena") {
                    type = NavType.StringType
                },

            )
        ) { backStackEntry ->
            val codigo =
                backStackEntry.arguments?.getString("codigo")
            val curp =
                backStackEntry.arguments?.getString("curp")
            val telefono =
                backStackEntry.arguments?.getString("telefono")
            val contrasena =
                backStackEntry.arguments?.getString("contrasena")
            SmsVerificationScreen(
                navController = navController,
                codigo = codigo,
                curp = curp,
                telefono = telefono,
                contrasena = contrasena)
        }

        //Pantalla 4 : Crear pin
        composable("add_pin") {
            AddPin(navController, database)
        }
        //Pantalla 5 : Confirmar pin
        composable(
            route = "confirm_pin/{confirmPIN}",
            arguments = listOf(
                navArgument("confirmPIN") {
                    type = NavType.StringType
                }
            )) {backStackEntry ->
            val confirmPIN =
                backStackEntry.arguments?.getString("confirmPIN")
            ConfirmPin(navController,confirmPIN)
        }
        //Pantalla 6: Cuando el usuario ingresa expendiente
        composable("expediente_screen") {
            ExpedienteScreen(navController)
        }
        //Pantalla 7: Descargar Licencia
        composable(
            route = "license_preview/{expedienteMedico}",
            arguments = listOf(
                navArgument("expedienteMedico") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val expedienteMedico =
                backStackEntry.arguments?.getString("expedienteMedico")

            RailwayLicenseScreen(
                navController = navController,
                expedienteMedico = expedienteMedico
            )
        }


        //Flujo de escaneo de QR

        //Pantalla 8: Scan QR
        composable("scan_qr") {
            ScanQR(navController)
        }

        composable("page_navigation") {
            PageNav(navController)
        }

        composable("create_qr") {
            QRCodeView(navController, "138993")
        }
        composable("terminos_screen") {
            TerminosScreen(navController)
        }
    }
}
