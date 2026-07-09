package com.ifd.scr.licenciafederaldigital.ui.dialogs

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import mx.sct.licencia.ferroviaria.R

@Composable
fun ServerErrorDialog(onDismiss: () -> Unit) {
    AppDialog(
        onDismiss = onDismiss,
        icon = Icons.Default.ErrorOutline,
        title = stringResource(R.string.dialog_server_error_title),
        message = stringResource(R.string.dialog_server_error_message),
        confirmText = stringResource(R.string.button_understood)
    )
}
