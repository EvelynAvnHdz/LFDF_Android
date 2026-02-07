package com.ifd.scr.licenciafederaldigital

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.fragment.app.FragmentActivity
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.navigation.AppNavHost
import com.ifd.scr.licenciafederaldigital.ui.screens.HomeScreen
import com.ifd.scr.licenciafederaldigital.ui.theme.LicenciaFederalDigitalTheme
import com.ifd.scr.licenciafederaldigital.util.BiometricHelper

//class MainActivity : FragmentActivity() {
class MainActivity : ComponentActivity() {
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


