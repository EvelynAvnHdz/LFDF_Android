package com.ifd.scr.licenciafederaldigital.util

import android.graphics.Bitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.ifd.scr.licenciafederaldigital.data.model.Licencia
import com.ifd.scr.licenciafederaldigital.data.model.ObsModel

fun generateQrCode(text: String, size: Int = 600): Bitmap {
    val qrCodeWriter = QRCodeWriter()
    val bitMatrix = qrCodeWriter.encode(
        text,
        BarcodeFormat.QR_CODE,
        size,
        size
    )

    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)

    for (x in 0 until size) {
        for (y in 0 until size) {
            bitmap.setPixel(
                x,
                y,
                if (bitMatrix[x, y]) android.graphics.Color.BLACK
                else android.graphics.Color.WHITE
            )
        }
    }
    return bitmap
}



fun compressToUTF16(input: String?): String {
    if (input == null) return ""
    if (input.isEmpty()) return ""

    return _compress(input, 15) { a -> (a + 32).toChar() }
}
private fun _compress(
    uncompressed: String,
    bitsPerChar: Int,
    getCharFromInt: (Int) -> Char
): String {
    val contextDictionary = HashMap<String, Int>()
    val contextDictionaryToCreate = HashMap<String, Boolean>()
    var contextC = ""
    var contextWC = ""
    var contextW = ""
    var contextEnlargeIn = 2
    var contextDictSize = 3
    var contextNumBits = 2
    val contextData = StringBuilder()
    var contextDataVal = 0
    var contextDataPosition = 0

    fun writeBit(value: Int) {
        contextDataVal = contextDataVal shl 1 or value
        if (contextDataPosition == bitsPerChar - 1) {
            contextDataPosition = 0
            contextData.append(getCharFromInt(contextDataVal))
            contextDataVal = 0
        } else {
            contextDataPosition++
        }
    }

    fun writeBits(numBits: Int, value: Int) {
        var v = value
        repeat(numBits) {
            writeBit(v and 1)
            v = v shr 1
        }
    }

    for (element in uncompressed) {
        contextC = element.toString()
        if (!contextDictionary.containsKey(contextC)) {
            contextDictionary[contextC] = contextDictSize++
            contextDictionaryToCreate[contextC] = true
        }

        contextWC = contextW + contextC
        if (contextDictionary.containsKey(contextWC)) {
            contextW = contextWC
        } else {
            if (contextDictionaryToCreate.containsKey(contextW)) {
                writeBits(contextNumBits, 0)
                writeBits(8, contextW[0].code)
                contextEnlargeIn--
                contextDictionaryToCreate.remove(contextW)
            } else {
                writeBits(contextNumBits, contextDictionary[contextW]!!)
            }

            contextEnlargeIn--
            if (contextEnlargeIn == 0) {
                contextEnlargeIn = 1 shl contextNumBits
                contextNumBits++
            }

            contextDictionary[contextWC] = contextDictSize++
            contextW = contextC
        }
    }

    if (contextW.isNotEmpty()) {
        if (contextDictionaryToCreate.containsKey(contextW)) {
            writeBits(contextNumBits, 0)
            writeBits(8, contextW[0].code)
            contextDictionaryToCreate.remove(contextW)
        } else {
            writeBits(contextNumBits, contextDictionary[contextW]!!)
        }
        contextEnlargeIn--
    }

    writeBits(contextNumBits, 2)

    while (true) {
        contextDataVal = contextDataVal shl 1
        if (contextDataPosition == bitsPerChar - 1) {
            contextData.append(getCharFromInt(contextDataVal))
            break
        } else contextDataPosition++
    }

    return contextData.toString()
}

fun licenseToProtocol(l: Licencia): String {
    return listOf(
        l.transporte,
        l.nombre,
        l.apellidoPaterno,
        l.apellidoMaterno,
        l.rfc,
        l.curp,
        l.nacionalidad,
        l.numLicencia,
        l.inicioVigencia,
        l.finVigencia,
        l.expedicion,
        l.antiguedad,
        l.textValidez,
        l.validez,
        l.tipoLicencia,
        l.tipoLicenciaArticulo,
        l.numExpedienteMed,
        l.lugarTramite,
        "", "", "",
        l.nombreDirector,
        l.cargoDirector,
        l.leyenda,
        "",
        remarksToProtocol(l.observaciones)
    ).joinToString("|")
}


fun remarksToProtocol(obs: ObsModel?): String {
    if (obs == null) return ""

    return listOf(
        "LENTES:${obs.LENTES}",
        "DIABETES:${obs.DIABETES}",
        "HIPERTENSION:${obs.HIPERTENSION}"
    ).joinToString("-#-")
}

