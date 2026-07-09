package com.ifd.scr.licenciafederaldigital.ui.dialogs

import android.app.Activity
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController

@Composable
fun ErrorInfoDialog(
    showDialog: Boolean,
    navController: NavController
) {
    if (!showDialog) return

    val context = LocalContext.current

    AppDialog(
        onDismiss = { (context as? Activity)?.finish() },
        icon = Icons.Default.ErrorOutline,
        title = "Tenemos un problema",
        message = "Estamos teniendo problemas para conseguir tu información, intenta más tarde.",
        confirmText = "Aceptar",
        onConfirm = { (context as? Activity)?.finish() }
    )
}
