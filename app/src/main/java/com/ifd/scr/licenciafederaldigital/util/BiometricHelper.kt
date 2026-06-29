package com.ifd.scr.licenciafederaldigital.util

import android.content.Context
import android.content.ContextWrapper
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.*
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

class BiometricHelper(private val activity: FragmentActivity) {

    fun Context.findActivity(): FragmentActivity? {
        var currentContext = this
        while (currentContext is ContextWrapper) {
            if (currentContext is FragmentActivity) return currentContext
            currentContext = currentContext.baseContext
        }
        return null
    }

    private val executor = ContextCompat.getMainExecutor(activity)
    private val biometricManager = BiometricManager.from(activity)

    // Detecta qué autenticadores están disponibles en orden de prioridad
    private fun resolveAuthenticators(): Int? {
        return when {
            // 1. Rostro o iris (BIOMETRIC_STRONG incluye face/fingerprint según el dispositivo)
            biometricManager.canAuthenticate(BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS ->
                BIOMETRIC_STRONG

            // 2. Huella (BIOMETRIC_WEAK como fallback)
            biometricManager.canAuthenticate(BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS ->
                BIOMETRIC_WEAK

            // 3. Ninguna biometría disponible -> deshabilitar
            else -> null
        }
    }

    fun canAuthenticate(): Boolean = resolveAuthenticators() != null

    fun authenticate(
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
        onDisabled: () -> Unit = {} // Callback cuando no hay biometría disponible
    ) {
        val authenticators = resolveAuthenticators()

        if (authenticators == null) {
            onDisabled()
            return
        }

        val biometricPrompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    onError(errString.toString())
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    onError("Autenticación biométrica no reconocida")
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setAllowedAuthenticators(authenticators)
            // Mostrar qué método está usando (opcional pero recomendado)
            .setSubtitle(buildSubtitle(subtitle, authenticators))
            .build()

        biometricPrompt.authenticate(promptInfo)
    }

    private fun buildSubtitle(base: String, authenticators: Int): String {
        val method = when (authenticators) {
            BIOMETRIC_STRONG -> "Usa reconocimiento facial o huella"
            BIOMETRIC_WEAK  -> "Usa tu huella digital"
            else            -> base
        }
        return "$base\n$method"
    }
}