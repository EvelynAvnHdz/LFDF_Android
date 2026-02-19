package com.ifd.scr.licenciafederaldigital.ui.dialogs

import android.app.Activity
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController

@Composable
fun ErrorInfoDialog(
    showDialog: Boolean,
    navController: NavController
) {
    val context = LocalContext.current

    if (showDialog) {

        AlertDialog(
            onDismissRequest = {

            },

            title = {
                Text("Tenemos un problema")
            },

            text = {
                Text("Estamos teniendo problemas para conseguir tu información, intenta más tarde.")
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        (context as? Activity)?.finish()
                    }
                ) {
                    Text("Aceptar", color = Color(0xFF9D2449))
                }
            },

            dismissButton = null
        )
    }
}
