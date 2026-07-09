package com.ifd.scr.licenciafederaldigital.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import mx.sct.licencia.ferroviaria.R

/**
 * Pie de pantalla institucional — línea dorada + fondo negro + logo footer.
 * Usado en LoginPin, AddPin, ConfirmPin.
 */
@Composable
fun InstitutionalFooter() {
    val gold = colorResource(id = R.color.gobmx_gold)
    val black = colorResource(id = R.color.gobmx_black)

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(gold)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .background(black)
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.footer),
                contentDescription = "Footer institucional",
                modifier = Modifier.fillMaxWidth(0.55f)
            )
        }
    }
}
