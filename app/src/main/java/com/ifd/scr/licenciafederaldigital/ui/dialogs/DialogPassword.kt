package com.ifd.scr.licenciafederaldigital.ui.dialogs

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import mx.sct.licencia.ferroviaria.R

@Composable
fun DialogPassword(onDismiss: () -> Unit) {
    AppDialog(
        onDismiss = onDismiss,
        icon = Icons.Default.LockReset,
        title = stringResource(R.string.dialog_PIN_error_title),
        message = stringResource(R.string.dialog_PIN_error_message),
        confirmText = stringResource(R.string.button_understood)
    )
}
