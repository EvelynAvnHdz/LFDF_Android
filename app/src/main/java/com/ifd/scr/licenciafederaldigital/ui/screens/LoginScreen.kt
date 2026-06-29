package com.ifd.scr.licenciafederaldigital.ui.screens

import ResetPinDialog
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.fragment.app.FragmentActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Fingerprint
import androidx.core.content.ContextCompat
import mx.sct.licencia.ferroviaria.R
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.util.UserPrefs
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginPin(navController: NavController) {
    lateinit var database: AppDatabase
    var pinConfirm by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val context = LocalContext.current
    database = AppDatabase.getDatabase(context)
    val activity = remember(context) {
        context as? FragmentActivity
    }

    var biometricAvailable by remember { mutableStateOf(false) }
    var biometricPromptShown by remember { mutableStateOf(false) }
    // Guardamos qué tipo de autenticador se usará para mostrar el ícono correcto
    var authenticatorType by remember { mutableStateOf<Int?>(null) }
    val coroutineScope = rememberCoroutineScope()

    BackHandler(enabled = true) {}

    fun resolveAuthenticator(): Int? {
        val bm = BiometricManager.from(context)
        return when {
            bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
                    BiometricManager.BIOMETRIC_SUCCESS ->
                BiometricManager.Authenticators.BIOMETRIC_STRONG

            bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) ==
                    BiometricManager.BIOMETRIC_SUCCESS ->
                BiometricManager.Authenticators.BIOMETRIC_WEAK

            bm.canAuthenticate(BiometricManager.Authenticators.DEVICE_CREDENTIAL) ==
                    BiometricManager.BIOMETRIC_SUCCESS ->
                BiometricManager.Authenticators.DEVICE_CREDENTIAL

            else -> null
        }
    }

    fun showBiometricPrompt(onSuccess: () -> Unit) {
        if (activity == null) {
            Toast.makeText(context, "Error: No se puede acceder a la actividad", Toast.LENGTH_SHORT).show()
            return
        }

        val authenticator = resolveAuthenticator()

        if (authenticator == null) {
            biometricAvailable = false
            focusRequester.requestFocus()
            return
        }

        val subtitleText = when (authenticator) {
            BiometricManager.Authenticators.BIOMETRIC_STRONG ->
                "Usa reconocimiento facial o huella digital"
            BiometricManager.Authenticators.BIOMETRIC_WEAK ->
                "Usa reconocimiento facial o huella digital"
            else ->
                "Usa el desbloqueo de tu teléfono"
        }

        val executor = ContextCompat.getMainExecutor(context)
        val biometricPrompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    Log.e("BIOMETRIC_ERROR", "Code: $errorCode - $errString")
                    if (errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
                        errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON
                    ) {
                        focusRequester.requestFocus()
                    } else {
                        Toast.makeText(
                            context,
                            "Error de autenticación: $errString",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    Log.e("BIOMETRIC_SUCCESS", "Authentication succeeded")
                    Toast.makeText(context, "Autenticación exitosa", Toast.LENGTH_SHORT).show()
                    onSuccess()
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    Log.e("BIOMETRIC_FAILED", "Authentication failed")
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Autenticación Biométrica")
            .setSubtitle(subtitleText)
            .setAllowedAuthenticators(authenticator)
            .apply {
                if (authenticator != BiometricManager.Authenticators.DEVICE_CREDENTIAL) {
                    setNegativeButtonText("Usar PIN")
                }
            }
            .build()

        biometricPrompt.authenticate(promptInfo)
    }

    LaunchedEffect(Unit) {
        UserPrefs.clearLicenciaScan(context)
        UserPrefs.clearUpdate(context)

        val bm = BiometricManager.from(context)

        val strongOk = bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
                BiometricManager.BIOMETRIC_SUCCESS
        val weakOk = bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) ==
                BiometricManager.BIOMETRIC_SUCCESS
        val credentialOk = bm.canAuthenticate(BiometricManager.Authenticators.DEVICE_CREDENTIAL) ==
                BiometricManager.BIOMETRIC_SUCCESS

        biometricAvailable = strongOk || weakOk || credentialOk

        // Guardamos el tipo para mostrar el ícono correcto en el botón
        authenticatorType = when {
            strongOk -> BiometricManager.Authenticators.BIOMETRIC_STRONG
            weakOk   -> BiometricManager.Authenticators.BIOMETRIC_WEAK
            credentialOk -> BiometricManager.Authenticators.DEVICE_CREDENTIAL
            else -> null
        }

        Log.d("BIOMETRIC_CHECK", "Strong: $strongOk | Weak: $weakOk | Credential: $credentialOk | Available: $biometricAvailable")

        if (biometricAvailable && !biometricPromptShown && activity != null) {
            biometricPromptShown = true
            kotlinx.coroutines.delay(300)
            showBiometricPrompt {
                Log.e("BIOMETRIC_NAVIGATE", "Navegando a license_preview...")
                coroutineScope.launch {
                    UserPrefs.setUpdate(context, "1")
                    val savedPin = database.userDao().pinDao()?.pin
                    navController.navigate("license_preview/${savedPin}") {
                        popUpTo("login_pin") { inclusive = true }
                    }
                }
            }
        } else if (!biometricAvailable) {
            focusRequester.requestFocus()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Transparent
    ) {
        Scaffold { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.bg_app),
                    contentDescription = "Background",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alpha = 0.7F
                )
                Image(
                    painter = painterResource(id = R.drawable.bg_forms),
                    contentDescription = "Logo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(paddingValues.calculateTopPadding() + 8.dp)
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = paddingValues.calculateTopPadding() + 80.dp)
                        .padding(horizontal = 24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(40.dp))

                    Icon(
                        Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        stringResource(id = R.string.title_login_screen),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF9D2449)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(id = R.string.login_message),
                        textAlign = TextAlign.Center,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(48.dp))

                    OtpInputFieldPINLogin(
                        otpValue = pinConfirm,
                        onOtpChange = {
                            if (it.length <= 4 && it.all(Char::isDigit)) {
                                pinConfirm = it
                            }
                        },
                        focusRequester = focusRequester,
                        navController = navController
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    if (biometricAvailable) {
                        OutlinedButton(
                            onClick = {
                                Log.e("BIOMETRIC_CLICK", "Botón presionado")
                                showBiometricPrompt {
                                    coroutineScope.launch {
                                        UserPrefs.setUpdate(context, "1")
                                        val savedPin = database.userDao().pinDao()?.pin
                                        navController.navigate("license_preview/${savedPin}") {
                                            popUpTo("login_pin") { inclusive = true }
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFF9D2449)
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                Color(0xFF9D2449)
                            )
                        ) {
                            // Ícono y texto cambian según el método disponible
                            Icon(
                                imageVector = when (authenticatorType) {
                                    BiometricManager.Authenticators.BIOMETRIC_WEAK ->
                                        Icons.Default.Face
                                    else ->
                                        Icons.Default.Fingerprint
                                },
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                when (authenticatorType) {
                                    BiometricManager.Authenticators.BIOMETRIC_STRONG ->
                                        "Usar Huella o Rostro"
                                    BiometricManager.Authenticators.BIOMETRIC_WEAK ->
                                        "Usar Reconocimiento Facial"
                                    else ->
                                        "Usar Biometría"
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    OutlinedButton(
                        onClick = { navController.navigate("scan_qr") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF9D2449)
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            Color(0xFF9D2449)
                        )
                    ) {
                        Text("Validar Otra Licencia")
                    }

                    Button(
                        onClick = {
                            if (pinConfirm.length == 4) {
                                coroutineScope.launch {
                                    UserPrefs.setUpdate(context, "1")
                                    val savedPin = database.userDao().pinDao()?.pin
                                    if (savedPin == pinConfirm) {
                                        navController.navigate("license_preview/${savedPin}")
                                    } else {
                                        Toast.makeText(context, "PIN incorrecto", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                Log.e("Confirm PIN", pinConfirm)
                            }
                        },
                        enabled = pinConfirm.length == 4,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF9D2449),
                            contentColor = Color.White
                        )
                    ) {
                        Text(stringResource(id = R.string.title_login_screen))
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun OtpInputFieldPINLogin(
    otpValue: String,
    onOtpChange: (String) -> Unit,
    focusRequester: FocusRequester,
    navController: NavController
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { focusRequester.requestFocus() },
        contentAlignment = Alignment.Center
    ) {
        TextField(
            value = otpValue,
            onValueChange = onOtpChange,
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .alpha(0f),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(4) { index ->
                    OtpDigitBoxPINLogin(
                        modifier = Modifier.weight(1f),
                        digit = otpValue.getOrNull(index)?.toString() ?: "",
                        isFocused = index == otpValue.length
                    )
                }
            }

            val context = LocalContext.current
            val database = AppDatabase.getDatabase(context)
            var forgetPin by remember { mutableStateOf(false) }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    "Olvide mi PIN",
                    modifier = Modifier
                        .padding(10.dp)
                        .clickable { forgetPin = true },
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9D2449)
                )
            }

            if (forgetPin) {
                ResetPinDialog(
                    showDialog = true,
                    onDismiss = { forgetPin = false },
                    userDao = database.userDao(),
                    licenseDao = database.licenseDao(),
                    navController = navController
                )
            }
        }
    }
}

@Composable
fun OtpDigitBoxPINLogin(
    modifier: Modifier = Modifier,
    digit: String,
    isFocused: Boolean
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(
                width = if (isFocused) 3.dp else 1.dp,
                color = if (isFocused) Color(0xFF9D2449) else Color.LightGray,
                shape = RoundedCornerShape(16.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = digit,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
@Preview(showBackground = true)
fun ConfirmPinLoginPreview() {
    LoginPin(navController = rememberNavController())
}