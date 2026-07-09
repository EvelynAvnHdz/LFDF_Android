package com.ifd.scr.licenciafederaldigital.ui.dialogs

import android.app.Activity
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
fun MaxAttemptsDialog() {
    val context = LocalContext.current
    AppDialog(
        onDismiss = { (context as? Activity)?.finishAffinity() },
        icon = Icons.Default.Warning,
        title = "Intentos agotados",
        message = "Has alcanzado el límite de intentos. Por favor espera 24 horas para intentarlo nuevamente.",
        confirmText = "Aceptar",
        onConfirm = { (context as? Activity)?.finishAffinity() }
    )
}
