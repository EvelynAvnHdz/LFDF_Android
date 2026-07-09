package com.ifd.scr.licenciafederaldigital.ui.dialogs

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SmsFailed
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import mx.sct.licencia.ferroviaria.R

@Composable
fun DialogPIN(onDismiss: () -> Unit) {
    AppDialog(
        onDismiss = onDismiss,
        icon = Icons.Default.SmsFailed,
        title = stringResource(R.string.dialog_SMS_error_title),
        message = stringResource(R.string.dialog_SMS_error_message),
        confirmText = stringResource(R.string.button_understood)
    )
}
