package mx.sct.licencia

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.fragment.app.FragmentActivity
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.ui.theme.LicenciaFederalDigitalTheme
import mx.sct.licencia.navigation.AppNavHost
import java.io.File

class MainActivity : FragmentActivity() {
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // --- LÓGICA DE EJECUCIÓN ÚNICA ---
        val prefs = getSharedPreferences("app_migration_prefs", Context.MODE_PRIVATE)
        val isFirstRun = prefs.getBoolean("is_first_run_after_update", true)

        if (isFirstRun) {
            // Solo se ejecuta la primera vez que abren la app de Kotlin
            deleteSctDatabase()

            // Marcamos como "hecho" para que no se repita
            prefs.edit().putBoolean("is_first_run_after_update", false).apply()
            Log.d("MainActivity", "Limpieza inicial completada y flag guardado.")
        }
        // ---------------------------------

        database = AppDatabase.getDatabase(applicationContext)

        setContent {
            LicenciaFederalDigitalTheme {
                // Determinamos el destino inicial basándonos en la base de datos de Room
                val startDestination by produceState<String?>(initialValue = null) {
                    val pin = database.userDao().pinDao()?.pin
                    value = if (pin != null) {
                        Log.d("MainActivity", "PIN encontrado: $pin")
                        "login_pin"
                    } else {
                        "home"
                    }
                }

                startDestination?.let { destination ->
                    AppNavHost(
                        database = database,
                        startDestination = destination
                    )
                }
            }
        }
    }

    /**
     * Intenta borrar la base de datos de la versión anterior (Ionic/Cordova)
     */
    private fun deleteSctDatabase() {
        try {
            val dbName = "sct.db"

            // 1. Intentar borrar usando el método estándar de Android (más seguro)
            val deletedStandard = applicationContext.deleteDatabase(dbName)
            Log.d("MainActivity", "Borrado estándar de $dbName: $deletedStandard")

            // 2. Rutas manuales por si Ionic guardó la DB en lugares no estándar
            val manualPaths = listOf(
                File(applicationInfo.dataDir + "/databases/$dbName"),
                File(applicationInfo.dataDir + "/app_webview/databases/$dbName"),
                File(filesDir, dbName)
            )

            manualPaths.forEach { file ->
                if (file.exists()) {
                    val deleted = file.delete()
                    Log.d("MainActivity", "Archivo manual encontrado en ${file.absolutePath} -> Borrado: $deleted")

                    // Borrar archivos auxiliares de SQLite si existen (.db-journal, .db-shm, .db-wal)
                    File(file.absolutePath + "-journal").delete()
                    File(file.absolutePath + "-shm").delete()
                    File(file.absolutePath + "-wal").delete()
                }
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Error durante el proceso de limpieza: ${e.message}")
        }
    }
}