package com.ifd.scr.licenciafederaldigital.ui.screens

import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ifd.scr.licenciafederaldigital.ui.dialogs.DialogTerminosCondiciones
import com.ifd.scr.licenciafederaldigital.ui.dialogs.MaxAttemptsDialog
import com.ifd.scr.licenciafederaldigital.util.Constants
import com.ifd.scr.licenciafederaldigital.util.NetworkUtils
import com.ifd.scr.licenciafederaldigital.util.UserPrefs
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.getIntentos
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.setIntentos
import com.ifd.scr.licenciafederaldigital.util.UserPrefs.verificarBloqueo
import com.ifd.scr.licenciafederaldigital.viewmodel.DataViewModel
import mx.sct.licencia.R

@Composable
fun HomeScreen(navController: NavController) {

    val appContext = LocalContext.current.applicationContext
    var showDialog by remember { mutableStateOf(false) }

    var itemAdd by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val termsAccepted by UserPrefs.isTermsAccepted(appContext).collectAsState(initial = false)
    val data : DataViewModel = viewModel()
    val error by data.error.collectAsState()

    val hasInternet by remember { mutableStateOf(NetworkUtils.isNetworkAvailable(context)) }

    LaunchedEffect(error) {

        if (error.isNotEmpty()) {
            showDialog = false
            Toast.makeText(
                context,
                error,
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val scope = rememberCoroutineScope()

    var enableButton by remember { mutableStateOf(false) }


    LaunchedEffect(Unit) {
        verificarBloqueo(context)
        val intentosActuales = getIntentos(context)
        Log.e("INTENTOS ACTUALES", intentosActuales.toString())
        if(intentosActuales >= 4){
            itemAdd = true
        }else{
            enableButton = true
        }


            UserPrefs.clearLicenciaScan(context)
            Log.d("DataStore", "Licencia escaneada borrada al iniciar")

    }


    LaunchedEffect(termsAccepted) {
        Log.e("Terminos", data.error.value.toString())
        Log.e("Terminos", termsAccepted.toString())
        Log.e("Terminos", hasInternet.toString())
        showDialog = !termsAccepted && hasInternet
    }

    Scaffold(
        bottomBar = {
            FooterWithFab(navController)
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    bottom = paddingValues.calculateBottomPadding()
                )
                .background(colorResource(id = R.color.main_color))
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.headerimage),
                contentDescription = "Logo",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )
            Text(
                stringResource(id = R.string.title_home),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(32.dp))
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { navController.navigate("download_license") },
                enabled = enableButton,
            ) {
                Text(
                    stringResource(id = R.string.button_download_license),
                    color = Color.White, fontSize = 24.sp
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showDialog) {
        DialogTerminosCondiciones(
            onAccept = {},
            onReject = {}
        )
    }
    if(itemAdd){
        MaxAttemptsDialog()
    }
}
@Composable
fun FooterWithFab(navController: NavController) {
    val context = LocalContext.current
    val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .background(colorResource(id = R.color.main_color)
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.footer),
                contentDescription = "Logo",
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterStart)
            )
            FloatingActionButton(
                onClick = {
                     navController.navigate("scan_qr")
                },
                modifier = Modifier.align(Alignment.CenterEnd),
                containerColor = Color.White
            ) {
                Image(
                    painter = painterResource(id = R.drawable.codigoqr),
                    contentDescription = "Scan QR",
                    modifier = Modifier.size(32.dp)

                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()

        ) {
            val context = LocalContext.current
            Text(
                stringResource(id = R.string.title_terms_and_conditions),
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(Constants.TERMS_URL)
                        )
                        context.startActivity(intent)
                    },
                textAlign = TextAlign.Center,
                color = Color.White
            )

            Text(
                text = "${stringResource(id = R.string.version_show)}: ${packageInfo.versionName}",
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                color = Color.White
            )
        }
    }

}



@Preview(showBackground = true)
@Composable
fun HomeContent() {
    HomeScreen(navController = rememberNavController())
}