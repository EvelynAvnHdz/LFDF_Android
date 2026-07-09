package com.ifd.scr.licenciafederaldigital.ui.dialogs

import android.util.Log
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.ifd.scr.licenciafederaldigital.data.database.dao.LicenseDao
import com.ifd.scr.licenciafederaldigital.data.database.dao.UserDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ResetPinDialog(
    showDialog: Boolean,
    onDismiss: () -> Unit,
    licenseDao: LicenseDao,
    userDao: UserDao,
    navController: NavController
) {
    if (!showDialog) return

    val scope = rememberCoroutineScope()

    AppDialog(
        onDismiss = onDismiss,
        icon = Icons.Default.Key,
        title = "Restablecer PIN",
        message = "Para restablecer su PIN, tendrá que repetir el proceso de registro desde el inicio.",
        confirmText = "Aceptar",
        iconTintColor = Color(0xFFA57F2C),
        buttonColor = Color(0xFFA57F2C),
        buttonTextColor = Color(0xFF161A1D),
        onConfirm = {
            scope.launch(Dispatchers.IO) {
                try {
                    licenseDao.deleteAllRemarks()
                    licenseDao.deleteAllMedia()
                    licenseDao.deleteAllLicenses()
                    licenseDao.deleteAllUsers()
                    licenseDao.resetRemarksAutoIncrement()
                    licenseDao.resetMediaAutoIncrement()
                    licenseDao.resetLicenseAutoIncrement()
                    licenseDao.resetUserAutoIncrement()
                    withContext(Dispatchers.Main) {
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("DB_RESET", "Error al resetear: ${e.message}")
                }
            }
        }
    )
}
