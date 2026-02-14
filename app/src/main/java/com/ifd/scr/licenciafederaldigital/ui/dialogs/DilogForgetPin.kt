import android.util.Log
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ifd.scr.licenciafederaldigital.data.database.dao.LicenseDao
import com.ifd.scr.licenciafederaldigital.data.database.dao.UserDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import androidx.compose.runtime.Composable

@Composable
fun ResetPinDialog(
    showDialog: Boolean,
    onDismiss: () -> Unit,
    licenseDao: LicenseDao,
    userDao: UserDao,
    navController: NavController
) {
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { onDismiss() },
            title = { Text(text = "Restablecer PIN") },
            text = { Text(text = "Para restablecer su PIN, tendrá que repetir el proceso desde el inicio.") },
            confirmButton = {
                TextButton(onClick = {
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            // 🔹 Borrar todas las tablas
                            licenseDao.deleteAllRemarks()
                            licenseDao.deleteAllMedia()
                            licenseDao.deleteAllLicenses()
                            licenseDao.deleteAllUsers()

                            // 🔹 Reiniciar autoincrementos
                            licenseDao.resetRemarksAutoIncrement()
                            licenseDao.resetMediaAutoIncrement()
                            licenseDao.resetLicenseAutoIncrement()
                            licenseDao.resetUserAutoIncrement()

                            withContext(Dispatchers.Main) {
                                // Navegar a login y limpiar la pila
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        } catch (e: Exception) {
                            Log.e("DB_RESET", "Error al resetear la base de datos: ${e.message}")
                        }
                    }
                }) {
                    Text("Aceptar", color = Color(0xFF9D2449))
                }
            },
            dismissButton = {
                TextButton(onClick = { onDismiss() }) {
                    Text(
                        "Cancelar",
                        color = Color(0xFF9D2449)
                    )
                }
            }
        )
    }
}
