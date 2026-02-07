package com.ifd.scr.licenciafederaldigital.util

import com.ifd.scr.licenciafederaldigital.data.model.Image
import com.ifd.scr.licenciafederaldigital.data.model.Licencia
import com.ifd.scr.licenciafederaldigital.data.model.Media
import com.ifd.scr.licenciafederaldigital.data.model.ObsModel
import kotlin.String
import kotlin.math.pow
/*
object LZString {
    fun decompressFromUTF16(input: String?): String? {
        if (input == null) return ""
        if (input.isEmpty()) return null
        return _decompress(input.length, 16384) { index -> input[index].code - 32 }
    }

    private fun _decompress(length: Int, resetValue: Int, getNextValue: (Int) -> Int): String? {
        val dictionary = mutableListOf<String>()
        var enlargeIn = 4
        var dictSize = 4
        var numBits = 3
        var entry: String
        val result = StringBuilder()
        var w: String
        var bits: Int
        var resb: Int
        var maxpower: Int
        var power: Int
        var dataVal = getNextValue(0)
        var dataPosition = 1
        var dataIndex = 1

        // Inicializar diccionario base
        for (i in 0..2) {
            dictionary.add(i.toChar().toString())
        }

        bits = 0
        maxpower = 2.0.pow(2.0).toInt()
        power = 1
        while (power != maxpower) {
            resb = dataVal and dataPosition
            dataPosition = dataPosition shl 1
            if (dataPosition == resetValue) {
                dataPosition = 1
                dataVal = getNextValue(dataIndex++)
            }
            bits = bits or (if (resb > 0) 1 else 0) * power
            power = power shl 1
        }

        val next = bits
        when (next) {
            0 -> {
                bits = 0
                maxpower = 2.0.pow(8.0).toInt()
                power = 1
                while (power != maxpower) {
                    resb = dataVal and dataPosition
                    dataPosition = dataPosition shl 1
                    if (dataPosition == resetValue) {
                        dataPosition = 1
                        dataVal = getNextValue(dataIndex++)
                    }
                    bits = bits or (if (resb > 0) 1 else 0) * power
                    power = power shl 1
                }
                val c = bits.toChar().toString()
                if (dictionary.size <= 3) dictionary.add(c) else dictionary[3] = c
                bits = 3
            }
            1 -> {
                bits = 0
                maxpower = 2.0.pow(16.0).toInt()
                power = 1
                while (power != maxpower) {
                    resb = dataVal and dataPosition
                    dataPosition = dataPosition shl 1
                    if (dataPosition == resetValue) {
                        dataPosition = 1
                        dataVal = getNextValue(dataIndex++)
                    }
                    bits = bits or (if (resb > 0) 1 else 0) * power
                    power = power shl 1
                }
                val c = bits.toChar().toString()
                if (dictionary.size <= 3) dictionary.add(c) else dictionary[3] = c
                bits = 3
            }
            2 -> return ""
        }

        dictSize = 4
        w = dictionary[bits]
        result.append(w)

        while (true) {
            if (dataIndex > length + 1) return ""
            bits = 0
            maxpower = 2.0.pow(numBits.toDouble()).toInt()
            power = 1
            while (power != maxpower) {
                resb = dataVal and dataPosition
                dataPosition = dataPosition shl 1
                if (dataPosition == resetValue) {
                    dataPosition = 1
                    dataVal = getNextValue(dataIndex++)
                }
                bits = bits or (if (resb > 0) 1 else 0) * power
                power = power shl 1
            }

            var c = bits
            when (c) {
                0 -> {
                    bits = 0
                    maxpower = 2.0.pow(8.0).toInt()
                    power = 1
                    while (power != maxpower) {
                        resb = dataVal and dataPosition
                        dataPosition = dataPosition shl 1
                        if (dataPosition == resetValue) {
                            dataPosition = 1
                            dataVal = getNextValue(dataIndex++)
                        }
                        bits = bits or (if (resb > 0) 1 else 0) * power
                        power = power shl 1
                    }
                    dictionary.add(bits.toChar().toString())
                    c = dictSize++
                    enlargeIn--
                }
                1 -> {
                    bits = 0
                    maxpower = 2.0.pow(16.0).toInt()
                    power = 1
                    while (power != maxpower) {
                        resb = dataVal and dataPosition
                        dataPosition = dataPosition shl 1
                        if (dataPosition == resetValue) {
                            dataPosition = 1
                            dataVal = getNextValue(dataIndex++)
                        }
                        bits = bits or (if (resb > 0) 1 else 0) * power
                        power = power shl 1
                    }
                    dictionary.add(bits.toChar().toString())
                    c = dictSize++
                    enlargeIn--
                }
                2 -> return result.toString()
            }

            if (enlargeIn == 0) {
                enlargeIn = 2.0.pow(numBits.toDouble()).toInt()
                numBits++
            }

            if (c < dictionary.size) {
                entry = dictionary[c]
            } else {
                if (c == dictSize) {
                    entry = w + w[0]
                } else {
                    return null
                }
            }
            result.append(entry)
            dictionary.add(w + entry[0])
            dictSize++
            enlargeIn--
            w = entry

            if (enlargeIn == 0) {
                enlargeIn = 2.0.pow(numBits.toDouble()).toInt()
                numBits++
            }
        }
    }
}

*/
/*
object LZString {

    private const val KEY_STR =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/="

    fun decompressFromUTF16(input: String?): String? {
        if (input == null) return null
        if (input.isEmpty()) return ""

        val result = StringBuilder()
        val data = Data(
            string = input,
            valPos = 0,
            position = 16384,
            index = 1
        )

        var c: Int
        val dictionary = mutableMapOf<Int, String>()
        var enlargeIn = 4
        var dictSize = 4
        var numBits = 3

        var bits: Int
        var maxpower: Int
        var power: Int
        var resb: Int

        fun readBits(n: Int): Int {
            bits = 0
            maxpower = 1 shl n
            power = 1
            while (power != maxpower) {
                resb = data.position and data.valPos
                data.valPos = data.valPos shr 1
                if (data.valPos == 0) {
                    data.valPos = 16384
                    data.position = input[data.index++].code
                }
                if (resb > 0) bits = bits or power
                power = power shl 1
            }
            return bits
        }

        c = readBits(2)
        var w: String

        when (c) {
            0 -> w = readBits(8).toChar().toString()
            1 -> w = readBits(16).toChar().toString()
            else -> return ""
        }

        dictionary[3] = w
        result.append(w)

        while (true) {
            if (data.index > input.length) return ""

            c = readBits(numBits)

            val entry = when (c) {
                0 -> {
                    val char = readBits(8).toChar().toString()
                    dictionary[dictSize++] = char
                    enlargeIn--
                    char
                }
                1 -> {
                    val char = readBits(16).toChar().toString()
                    dictionary[dictSize++] = char
                    enlargeIn--
                    char
                }
                2 -> return result.toString()
                else -> dictionary[c] ?: return ""
            }

            result.append(entry)

            dictionary[dictSize++] = w + entry[0]
            enlargeIn--

            w = entry

            if (enlargeIn == 0) {
                enlargeIn = 1 shl numBits
                numBits++
            }
        }
    }

    private data class Data(
        val string: String,
        var valPos: Int,
        var position: Int,
        var index: Int
    )
}*/

/*
object LZString {

    fun decompressFromUTF16(input: String?): String? {
        if (input == null) return null
        if (input.isEmpty()) return ""

        var current = 0
        var status = 0
        var i = 0

        val output = StringBuilder()
        val dictionary = mutableMapOf<Int, String>()
        var dictSize = 3
        var numBits = 2
        var enlargeIn = 4

        fun readBit(): Int {
            val res = current and (1 shl status)
            status++
            if (status == 15) {
                status = 0
                i++
                if (i < input.length) {
                    current = input[i].code - 32   // 🔥 CLAVE
                }
            }
            return if (res > 0) 1 else 0
        }

        fun readBits(n: Int): Int {
            var res = 0
            for (j in 0 until n) {
                res = res or (readBit() shl j)
            }
            return res
        }

        if (input.isEmpty()) return null
        current = input[0].code - 32

        var c = readBits(2)
        var w = when (c) {
            0 -> readBits(8).toChar().toString()
            1 -> readBits(16).toChar().toString()
            else -> return ""
        }

        output.append(w)
        dictionary[3] = w

        while (true) {
            val cc = readBits(numBits)

            val entry = when (cc) {
                0 -> {
                    val ch = readBits(8).toChar().toString()
                    dictionary[dictSize++] = ch
                    enlargeIn--
                    ch
                }
                1 -> {
                    val ch = readBits(16).toChar().toString()
                    dictionary[dictSize++] = ch
                    enlargeIn--
                    ch
                }
                2 -> return output.toString()
                else -> dictionary[cc] ?: return ""
            }

            output.append(entry)
            dictionary[dictSize++] = w + entry[0]
            enlargeIn--

            w = entry

            if (enlargeIn == 0) {
                enlargeIn = 1 shl numBits
                numBits++
            }
        }
    }
}
*/

object LZString {

    fun decompressFromUTF16(input: String?): String? {
        if (input == null) return null
        if (input.isEmpty()) return ""

        return _decompress(input.length, 16384) { index ->
            input[index].code - 32
        }
    }

    private fun _decompress(
        length: Int,
        resetValue: Int,
        getNextValue: (Int) -> Int
    ): String? {

        val dictionary = ArrayList<String>(4096)
        var enlargeIn = 4
        var dictSize = 4
        var numBits = 3
        var entry: String
        val result = StringBuilder()

        var bits: Int
        var resb: Int
        var maxpower: Int
        var power: Int

        var dataVal = getNextValue(0)
        var dataPosition = resetValue
        var dataIndex = 1

        for (i in 0..2) dictionary.add(i.toChar().toString())

        bits = 0
        maxpower = 4
        power = 1
        while (power != maxpower) {
            resb = dataVal and dataPosition
            dataPosition = dataPosition shr 1
            if (dataPosition == 0) {
                dataPosition = resetValue
                dataVal = getNextValue(dataIndex++)
            }
            bits = bits or (if (resb > 0) power else 0)
            power = power shl 1
        }

        var c = bits
        var w = when (c) {
            0 -> {
                bits = 0
                maxpower = 256
                power = 1
                while (power != maxpower) {
                    resb = dataVal and dataPosition
                    dataPosition = dataPosition shr 1
                    if (dataPosition == 0) {
                        dataPosition = resetValue
                        dataVal = getNextValue(dataIndex++)
                    }
                    bits = bits or (if (resb > 0) power else 0)
                    power = power shl 1
                }
                bits.toChar().toString()
            }
            1 -> {
                bits = 0
                maxpower = 65536
                power = 1
                while (power != maxpower) {
                    resb = dataVal and dataPosition
                    dataPosition = dataPosition shr 1
                    if (dataPosition == 0) {
                        dataPosition = resetValue
                        dataVal = getNextValue(dataIndex++)
                    }
                    bits = bits or (if (resb > 0) power else 0)
                    power = power shl 1
                }
                bits.toChar().toString()
            }
            else -> return ""
        }

        dictionary.add(w)
        result.append(w)

        while (true) {
            if (dataIndex > length) return ""

            bits = 0
            maxpower = 1 shl numBits
            power = 1
            while (power != maxpower) {
                resb = dataVal and dataPosition
                dataPosition = dataPosition shr 1
                if (dataPosition == 0) {
                    dataPosition = resetValue
                    dataVal = getNextValue(dataIndex++)
                }
                bits = bits or (if (resb > 0) power else 0)
                power = power shl 1
            }

            c = bits
            when (c) {
                0 -> {
                    bits = 0
                    maxpower = 256
                    power = 1
                    while (power != maxpower) {
                        resb = dataVal and dataPosition
                        dataPosition = dataPosition shr 1
                        if (dataPosition == 0) {
                            dataPosition = resetValue
                            dataVal = getNextValue(dataIndex++)
                        }
                        bits = bits or (if (resb > 0) power else 0)
                        power = power shl 1
                    }
                    dictionary.add(bits.toChar().toString())
                    c = dictSize++
                    enlargeIn--
                }
                1 -> {
                    bits = 0
                    maxpower = 65536
                    power = 1
                    while (power != maxpower) {
                        resb = dataVal and dataPosition
                        dataPosition = dataPosition shr 1
                        if (dataPosition == 0) {
                            dataPosition = resetValue
                            dataVal = getNextValue(dataIndex++)
                        }
                        bits = bits or (if (resb > 0) power else 0)
                        power = power shl 1
                    }
                    dictionary.add(bits.toChar().toString())
                    c = dictSize++
                    enlargeIn--
                }
                2 -> return result.toString()
            }

            if (enlargeIn == 0) {
                enlargeIn = 1 shl numBits
                numBits++
            }

            entry = if (c < dictionary.size) {
                dictionary[c]
            } else if (c == dictSize) {
                w + w[0]
            } else {
                return null
            }

            result.append(entry)
            dictionary.add(w + entry[0])
            dictSize++
            enlargeIn--

            if (enlargeIn == 0) {
                enlargeIn = 1 shl numBits
                numBits++
            }

            w = entry
        }
    }
}

fun protocolToLicense(d: String): Licencia {
    val data = d.split("|")
    return Licencia(
        transporte = data.getOrNull(0)?.toIntOrNull() ?: 0,
        nombre = data.getOrNull(1) ?: "",
        apellidoPaterno = data.getOrNull(2) ?: "",
        apellidoMaterno = data.getOrNull(3) ?: "",
        rfc = data.getOrNull(4) ?: "",
        curp = data.getOrNull(5) ?: "",
        nacionalidad = data.getOrNull(6) ?: "",
        numLicencia = data.getOrNull(7) ?: "",
        inicioVigencia = data.getOrNull(8) ?: "",
        finVigencia = data.getOrNull(9) ?: "",
        expedicion = data.getOrNull(10) ?: "",
        antiguedad = data.getOrNull(11) ?: "",
        textValidez = data.getOrNull(12) ?: "",
        validez = data.getOrNull(13) ?: "",
        tipoLicencia = data.getOrNull(14) ?: "",
        tipoLicenciaArticulo = data.getOrNull(15) ?: "",
        numExpedienteMed = data.getOrNull(16)?.toIntOrNull() ?: 0,
        lugarTramite = data.getOrNull(17) ?: "",
        nombreDirector = data.getOrNull(21) ?: "",
        cargoDirector = data.getOrNull(22) ?: "",
        leyenda = data.getOrNull(23) ?: "",
        // Para observaciones y media, como son objetos,
        // podrías necesitar funciones que conviertan el string a esos modelos:
        observaciones = remarksFromProtocol(data.getOrNull(25) ?: ""),
        media = Media(
            image = Image("", ""),
            firma = Image("", "")
        ),
         // O el mapeo correspondiente
    )
}

// Ejemplo de cómo procesar las observaciones si ObsModel recibe un String
fun remarksFromProtocol(obs: String): ObsModel {
    return ObsModel(
        LENTES = "",
        DIABETES = "",
        HIPERTENSION = ""
    )
}