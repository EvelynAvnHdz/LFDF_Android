package mx.sct.licencia

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.fragment.app.FragmentActivity
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.ui.theme.LicenciaFederalDigitalTheme
import mx.sct.licencia.navigation.AppNavHost
import java.io.File

class MainActivity : FragmentActivity() {
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("app_migration_prefs", Context.MODE_PRIVATE)
        val isFirstRun = prefs.getBoolean("is_first_run_after_update", true)

        if (isFirstRun) {
            deleteSctDatabase()
            prefs.edit().putBoolean("is_first_run_after_update", false).apply()
            Log.d("MainActivity", "Limpieza inicial completada y flag guardado.")
        }

        database = AppDatabase.getDatabase(applicationContext)

        setContent {
            LicenciaFederalDigitalTheme {
                AppNavHost(
                    database = database,
                    startDestination = "home"
                )
            }
        }
    }

    private fun deleteSctDatabase() {
        try {
            val dbName = "sct.db"
            applicationContext.deleteDatabase(dbName)
            val manualPaths = listOf(
                File(applicationInfo.dataDir + "/databases/$dbName"),
                File(applicationInfo.dataDir + "/app_webview/databases/$dbName"),
                File(filesDir, dbName)
            )
            manualPaths.forEach { file ->
                if (file.exists()) {
                    file.delete()
                    File(file.absolutePath + "-journal").delete()
                    File(file.absolutePath + "-shm").delete()
                    File(file.absolutePath + "-wal").delete()
                }
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Error durante limpieza: ${e.message}")
        }
    }
}
