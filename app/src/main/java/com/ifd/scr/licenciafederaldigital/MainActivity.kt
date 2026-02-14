package mx.sct.licencia

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity

import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope

import androidx.fragment.app.FragmentActivity
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.ui.theme.LicenciaFederalDigitalTheme
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.verificarBloqueo
import mx.sct.licencia.navigation.AppNavHost

//class MainActivity : FragmentActivity() {
class MainActivity : FragmentActivity() {
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        database = AppDatabase.getDatabase(applicationContext)

        setContent {
            LicenciaFederalDigitalTheme {
                val startDestination by produceState<String?>(initialValue = null) {
                    val pin = database.userDao().pinDao()?.pin
                    value = if ( pin != null) {
                        Log.d("MainActivity", "PIN: ${pin}")
                        "login_pin"
                    } else {
                        "home"
                    }
                }

                startDestination?.let {
                    AppNavHost(
                        database = database,
                        startDestination = it
                    )
                }
            }
        }
    }
}


