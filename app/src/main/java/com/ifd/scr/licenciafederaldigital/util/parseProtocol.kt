package com.ifd.scr.licenciafederaldigital.util

import android.util.Log
import com.ifd.scr.licenciafederaldigital.data.model.ScannedLicenseData

fun parseProtocol(protocol: String?): ScannedLicenseData? {
    if (protocol.isNullOrEmpty()) return null

    return try {
        val parts = protocol.split("|")
        if (parts.size < 10) return null

        ScannedLicenseData(
            tipo = parts.getOrNull(0) ?: "",
            nombre = parts.getOrNull(1) ?: "",
            apellidoPaterno = parts.getOrNull(2) ?: "",
            apellidoMaterno = parts.getOrNull(3) ?: "",
            rfc = parts.getOrNull(4) ?: "",
            curp = parts.getOrNull(5) ?: "",
            nacionalidad = parts.getOrNull(6) ?: "",
            numLicencia = parts.getOrNull(7) ?: "",
            inicioVigencia = parts.getOrNull(8) ?: "",
            finVigencia = parts.getOrNull(9) ?: "",
            expedicion = parts.getOrNull(10) ?: "",
            antiguedad = parts.getOrNull(11) ?: "",
            leyenda = parts.getOrNull(12) ?: "",
            validez = parts.getOrNull(13) ?: "",
            tipoLicencia = parts.getOrNull(14) ?: "",
            tipoLicenciaArticulo = parts.getOrNull(15) ?: "",
            numExpedienteMed = parts.getOrNull(16) ?: "",
            lugarTramite = parts.getOrNull(17) ?: "",
            empresa = parts.getOrNull(18) ?: "",
            capacidades = parts.getOrNull(19) ?: "",
            textValidez = parts.getOrNull(20) ?: "",
            nombreDirector = parts.getOrNull(21) ?: "",
            cargoDirector = parts.getOrNull(22) ?: "",
            leyenda2 = parts.getOrNull(23) ?: "",
            observaciones = parts.getOrNull(24) ?: ""
        )
    } catch (e: Exception) {
        Log.e("ParseProtocol", "Error al parsear protocolo: ${e.message}")
        null
    }
}