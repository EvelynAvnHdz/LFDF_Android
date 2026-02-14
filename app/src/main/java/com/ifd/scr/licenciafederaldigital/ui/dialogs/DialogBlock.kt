package com.ifd.scr.licenciafederaldigital.ui.dialogs
import android.app.Activity
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun MaxAttemptsDialog() {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = {
            //Intentos agotados
            //Has alcanzado el límite de 3 intentos para descargar tu licencia. Por favor espera 24 horas para intentarlo nuevamente.
        },
        title = { Text("Intentos agotados") },
        text = {
            Text("Has alcanzado el límite de 3 intentos para descargar tu licencia. Por favor espera 24 horas para intentarlo nuevamente.")
        },
        confirmButton = {
            TextButton(
                onClick = {
                    // Cierra la app
                    (context as? Activity)?.finishAffinity()
                }
            ) {
                Text("Aceptar", color = Color(0xFF9D2449))
            }
        },
        dismissButton = null, // Sin botón cancelar
        // Opcional: estilos
        containerColor = Color.White
    )
}

@Preview(showBackground = true)
@Composable
fun MaxAttemptsDialogPreview(){
    MaxAttemptsDialog()
}