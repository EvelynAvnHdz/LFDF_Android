package com.ifd.scr.licenciafederaldigital.ui.dialogs

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ifd.scr.licenciafederaldigital.util.UserPrefs
import com.ifd.scr.licenciafederaldigital.viewmodel.DataViewModel
import kotlinx.coroutines.launch
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.window.Dialog
import com.ifd.scr.licenciafederaldigital.R

@Composable
fun DialogTerminosCondiciones(
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    val dataViewModel: DataViewModel = viewModel()
    val scope = rememberCoroutineScope()
    val activity = LocalContext.current as? Activity
    val appContext = LocalContext.current.applicationContext

    LaunchedEffect(Unit) {
        dataViewModel.termsCondition()
    }
    Dialog(
        onDismissRequest = { }
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(16.dp)
            ) {
                Text(
                    "Términos y Condiciones",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .padding(top = 16.dp)
                ) {
                    item {
                        val termsState = dataViewModel.termsResult.collectAsState().value

                        when {
                            termsState == null -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(300.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = colorResource(id = R.color.main_color)
                                    )
                                }
                            }
                            termsState.results.isEmpty() -> {
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Sin información.",
                                        color = Color.Gray
                                    )
                                }
                            }
                            else -> {
                                termsState.results.firstOrNull()?.CDSCLEYENDA?.let { content ->
                                    Text(
                                        text = content,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = {
                        scope.launch {
                            UserPrefs.setTermsAccepted(appContext, true)
                        }
                        onAccept()
                    },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Acepto",
                            color = colorResource(id = R.color.main_color))
                    }
                    OutlinedButton(onClick = {
                        onReject()
                        activity?.finish()
                    }) {
                        Text("No Acepto",
                            color = colorResource(id = R.color.main_color))
                    }
                }
            }
        }
    }
}
