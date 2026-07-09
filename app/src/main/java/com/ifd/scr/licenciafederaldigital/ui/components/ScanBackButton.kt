package com.ifd.scr.licenciafederaldigital.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

/**
 * Botón de regreso visible durante la sesión de escaneo QR.
 * Mismo diseño que el botón de ScanQRScreen pero con los
 * colores institucionales: fondo verde (#1E5B4F), flecha blanca.
 *
 * Se usa en las 4 pantallas del BottomBar cuando el usuario
 * está visualizando una licencia escaneada desde QR.
 */
@Composable
fun ScanBackButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .statusBarsPadding()
            .padding(start = 16.dp, top = 16.dp)
            .size(48.dp)
            .zIndex(Float.MAX_VALUE)
            .shadow(
                elevation = 6.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = 0.20f),
                spotColor = Color.Black.copy(alpha = 0.12f)
            )
            .background(
                color = Color(0xFF1E5B4F).copy(alpha = 0.5f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(48.dp),
            colors = IconButtonDefaults.iconButtonColors(
                contentColor = Color.White
            )
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = "Salir",
                modifier = Modifier.size(28.dp).scale(scaleX = -1f, scaleY = 1f)
            )
        }
    }
}
