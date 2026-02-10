package com.ifd.scr.licenciafederaldigital.util

import com.ifd.scr.licenciafederaldigital.data.model.Image
import com.ifd.scr.licenciafederaldigital.data.model.Licencia
import com.ifd.scr.licenciafederaldigital.data.model.Media
import com.ifd.scr.licenciafederaldigital.data.model.ObsModel
import kotlin.String
/*
object LZString {

    fun decompressFromUTF16(input: String?): String {
        if (input == null || input.isEmpty()) return ""

        return decompress(
            input.length,
            16384
        ) { index -> input[index].code - 32 }
    }

    private fun decompress(
        length: Int,
        resetValue: Int,
        getNextValue: (Int) -> Int
    ): String {

        val dictionary = mutableListOf<String>()
        var enlargeIn = 4
        var dictSize = 4
        var numBits = 3
        val result = StringBuilder()

        var dataVal = getNextValue(0)
        var dataPosition = resetValue
        var dataIndex = 1

        for (i in 0..2) dictionary.add(i.toChar().toString())

        fun readBits(bits: Int): Int {
            var res = 0
            var maxpower = 1 shl bits
            var power = 1
            while (power != maxpower) {
                val bit = dataVal and dataPosition
                dataPosition = dataPosition shr 1
                if (dataPosition == 0) {
                    dataPosition = resetValue
                    dataVal = if (dataIndex < length) getNextValue(dataIndex++) else 0
                }
                if (bit > 0) res = res or power
                power = power shl 1
            }
            return res
        }

        var c = readBits(2)
        var w = when (c) {
            0 -> readBits(8).toChar().toString()
            1 -> readBits(16).toChar().toString()
            else -> return ""
        }

        dictionary.add(w)
        result.append(w)

        while (true) {
            if (dataIndex > length) return result.toString()

            c = readBits(numBits)

            val entry = when (c) {
                0 -> {
                    val ch = readBits(8).toChar().toString()
                    dictionary.add(ch)
                    dictSize++
                    enlargeIn--
                    ch
                }
                1 -> {
                    val ch = readBits(16).toChar().toString()
                    dictionary.add(ch)
                    dictSize++
                    enlargeIn--
                    ch
                }
                2 -> return result.toString()
                else -> if (c < dictionary.size) dictionary[c] else w + w[0]
            }

            result.append(entry)
            dictionary.add(w + entry[0])
            dictSize++
            enlargeIn--
            w = entry

            if (enlargeIn == 0) {
                enlargeIn = 1 shl numBits
                numBits++
            }
        }
    }
    fun remarksFromProtocol(obs: String): ObsModel {
        return ObsModel(
            LENTES = "",
            DIABETES = "",
            HIPERTENSION = ""
        )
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
            //!!Observaciones
            observaciones = remarksFromProtocol(data.getOrNull(25) ?: ""),
            capacidades = data.getOrNull(26) ?: "",
            empresa = data.getOrNull(27) ?: "",
            media = Media(
                image = Image("", ""),
                firma = Image("", "")
            ),
        )
    }
}
*/





object LZString {

    /* =======================
       COMPRESIÓN UTF-16
       ======================= */

    fun compressToUTF16(input: String?): String {
        if (input == null) return ""
        if (input.isEmpty()) return " "

        return _compress(input, 15) { code ->
            (code + 32).toChar()
        } + " "
    }

    /* =======================
       DESCOMPRESIÓN UTF-16
       ======================= */

    fun decompressFromUTF16(input: String): String? {
        if (input.isEmpty()) return ""

        return _decompress(
            input.length,
            16384,
            { index -> input[index].code - 32 }
        )
    }

    /* =======================
       COMPRESIÓN INTERNA
       ======================= */

    private fun _compress(
        uncompressed: String,
        bitsPerChar: Int,
        getCharFromInt: (Int) -> Char
    ): String {

        val dictionary = HashMap<String, Int>()
        val dictionaryToCreate = HashSet<String>()
        var c: String
        var wc: String
        var w = ""
        var enlargeIn = 2
        var dictSize = 3
        var numBits = 2

        val data = StringBuilder()
        var dataVal = 0
        var dataPosition = 0

        fun writeBit(value: Int) {
            dataVal = dataVal shl 1 or value
            if (dataPosition == bitsPerChar - 1) {
                dataPosition = 0
                data.append(getCharFromInt(dataVal))
                dataVal = 0
            } else {
                dataPosition++
            }
        }

        fun writeBits(numBits: Int, value: Int) {
            for (i in 0 until numBits) {
                writeBit(value shr i and 1)
            }
        }

        for (element in uncompressed) {
            c = element.toString()
            if (!dictionary.containsKey(c)) {
                dictionary[c] = dictSize++
                dictionaryToCreate.add(c)
            }

            wc = w + c
            if (dictionary.containsKey(wc)) {
                w = wc
            } else {
                if (dictionaryToCreate.contains(w)) {
                    writeBits(numBits, 0)
                    writeBits(8, w[0].code)
                    dictionaryToCreate.remove(w)
                } else {
                    writeBits(numBits, dictionary[w]!!)
                }

                enlargeIn--
                if (enlargeIn == 0) {
                    enlargeIn = 1 shl numBits
                    numBits++
                }

                dictionary[wc] = dictSize++
                w = c
            }
        }

        if (w.isNotEmpty()) {
            if (dictionaryToCreate.contains(w)) {
                writeBits(numBits, 0)
                writeBits(8, w[0].code)
                dictionaryToCreate.remove(w)
            } else {
                writeBits(numBits, dictionary[w]!!)
            }

            enlargeIn--
            if (enlargeIn == 0) {
                enlargeIn = 1 shl numBits
                numBits++
            }
        }

        writeBits(numBits, 2)

        while (true) {
            dataVal = dataVal shl 1
            if (dataPosition == bitsPerChar - 1) {
                data.append(getCharFromInt(dataVal))
                break
            } else {
                dataPosition++
            }
        }

        return data.toString()
    }

    /* =======================
       DESCOMPRESIÓN INTERNA
       ======================= */

    private fun _decompress(
        length: Int,
        resetValue: Int,
        getNextValue: (Int) -> Int
    ): String? {
        val dictionary = mutableListOf<String>()
        var enlargeIn = 4
        var dictSize = 4
        var numBits = 3
        var entry: String
        val result = StringBuilder()
        var i: Int
        var w: String
        var bits: Int
        var resb: Int
        var maxpower: Int
        var power: Int
        var c: Int

        val data = object {
            var val_ = getNextValue(0)
            var position = resetValue
            var index = 1
        }

        for (i2 in 0..2) dictionary.add(i2.toString())

        bits = 0
        maxpower = 4
        power = 1
        while (power != maxpower) {
            resb = data.val_ and data.position
            data.position = data.position shr 1
            if (data.position == 0) {
                data.position = resetValue
                data.val_ = getNextValue(data.index++)
            }
            bits = bits or ((if (resb > 0) 1 else 0) * power)
            power = power shl 1
        }

        when (bits) {
            0 -> {
                bits = 0
                maxpower = 256
                power = 1
                while (power != maxpower) {
                    resb = data.val_ and data.position
                    data.position = data.position shr 1
                    if (data.position == 0) {
                        data.position = resetValue
                        data.val_ = getNextValue(data.index++)
                    }
                    bits = bits or ((if (resb > 0) 1 else 0) * power)
                    power = power shl 1
                }
                c = bits
            }
            1 -> {
                bits = 0
                maxpower = 65536
                power = 1
                while (power != maxpower) {
                    resb = data.val_ and data.position
                    data.position = data.position shr 1
                    if (data.position == 0) {
                        data.position = resetValue
                        data.val_ = getNextValue(data.index++)
                    }
                    bits = bits or ((if (resb > 0) 1 else 0) * power)
                    power = power shl 1
                }
                c = bits
            }
            2 -> return ""
            else -> return null
        }

        w = c.toChar().toString()
        dictionary.add(w)
        result.append(w)

        while (true) {
            if (data.index > length) return ""

            bits = 0
            maxpower = 1 shl numBits
            power = 1
            while (power != maxpower) {
                resb = data.val_ and data.position
                data.position = data.position shr 1
                if (data.position == 0) {
                    data.position = resetValue
                    data.val_ = getNextValue(data.index++)
                }
                bits = bits or ((if (resb > 0) 1 else 0) * power)
                power = power shl 1
            }

            when (bits) {
                0 -> {
                    bits = 0
                    maxpower = 256
                    power = 1
                    while (power != maxpower) {
                        resb = data.val_ and data.position
                        data.position = data.position shr 1
                        if (data.position == 0) {
                            data.position = resetValue
                            data.val_ = getNextValue(data.index++)
                        }
                        bits = bits or ((if (resb > 0) 1 else 0) * power)
                        power = power shl 1
                    }
                    dictionary.add(bits.toChar().toString())
                    bits = dictSize++
                    enlargeIn--
                }
                1 -> {
                    bits = 0
                    maxpower = 65536
                    power = 1
                    while (power != maxpower) {
                        resb = data.val_ and data.position
                        data.position = data.position shr 1
                        if (data.position == 0) {
                            data.position = resetValue
                            data.val_ = getNextValue(data.index++)
                        }
                        bits = bits or ((if (resb > 0) 1 else 0) * power)
                        power = power shl 1
                    }
                    dictionary.add(bits.toChar().toString())
                    bits = dictSize++
                    enlargeIn--
                }
                2 -> return result.toString()
            }

            if (enlargeIn == 0) {
                enlargeIn = 1 shl numBits
                numBits++
            }

            entry = if (bits < dictionary.size) {
                dictionary[bits]
            } else {
                w + w[0]
            }

            result.append(entry)
            dictionary.add(w + entry[0])
            dictSize++
            enlargeIn--
            w = entry

            if (enlargeIn == 0) {
                enlargeIn = 1 shl numBits
                numBits++
            }
        }
    }
}





/*
object LZString {

    fun compressToUTF16(input: String?): String {
        if (input == null) return ""
        if (input.isEmpty()) return " "

        return _compress(input, 15) { code ->
            (code + 32).toChar()
        } + " "
    }

    fun decompressFromUTF16(input: String): String? {
        if (input.isEmpty()) return ""

        return _decompress(
            input.length,
            16384,
            { index -> input[index].code - 32 }
        )
    }

    private fun _compress(
        uncompressed: String,
        bitsPerChar: Int,
        getCharFromInt: (Int) -> Char
    ): String {

        val dictionary = HashMap<String, Int>()
        val dictionaryToCreate = HashSet<String>()
        var c: String
        var wc: String
        var w = ""
        var enlargeIn = 2
        var dictSize = 3
        var numBits = 2

        val data = StringBuilder()
        var dataVal = 0
        var dataPosition = 0

        // ⭐ CORRECCIÓN: Escribir bits de derecha a izquierda (LSB primero)
        fun writeBit(value: Int) {
            dataVal = dataVal or (value shl dataPosition)
            dataPosition++
            if (dataPosition == bitsPerChar) {
                dataPosition = 0
                data.append(getCharFromInt(dataVal))
                dataVal = 0
            }
        }

        fun writeBits(numBits: Int, value: Int) {
            for (i in 0 until numBits) {
                writeBit(value shr i and 1)
            }
        }

        for (element in uncompressed) {
            c = element.toString()
            if (!dictionary.containsKey(c)) {
                dictionary[c] = dictSize++
                dictionaryToCreate.add(c)
            }

            wc = w + c
            if (dictionary.containsKey(wc)) {
                w = wc
            } else {
                if (dictionaryToCreate.contains(w)) {
                    writeBits(numBits, 0)
                    writeBits(8, w[0].code)
                    dictionaryToCreate.remove(w)
                } else {
                    writeBits(numBits, dictionary[w]!!)
                }

                enlargeIn--
                if (enlargeIn == 0) {
                    enlargeIn = 1 shl numBits
                    numBits++
                }

                dictionary[wc] = dictSize++
                w = c
            }
        }

        if (w.isNotEmpty()) {
            if (dictionaryToCreate.contains(w)) {
                writeBits(numBits, 0)
                writeBits(8, w[0].code)
                dictionaryToCreate.remove(w)
            } else {
                writeBits(numBits, dictionary[w]!!)
            }

            enlargeIn--
            if (enlargeIn == 0) {
                enlargeIn = 1 shl numBits
                numBits++
            }
        }

        writeBits(numBits, 2)

        // ⭐ CORRECCIÓN: Flush final con padding de ceros
        while (dataPosition != 0) {
            writeBit(0)
        }

        return data.toString()
    }

    private fun _decompress(
        length: Int,
        resetValue: Int,
        getNextValue: (Int) -> Int
    ): String? {
        val dictionary = mutableListOf<String>()
        var enlargeIn = 4
        var dictSize = 4
        var numBits = 3
        var entry: String
        val result = StringBuilder()
        var i: Int
        var w: String
        var bits: Int
        var resb: Int
        var maxpower: Int
        var power: Int
        var c: Int

        val data = object {
            var val_ = getNextValue(0)
            var position = resetValue
            var index = 1
        }

        for (i2 in 0..2) dictionary.add(i2.toString())

        bits = 0
        maxpower = 4
        power = 1
        while (power != maxpower) {
            resb = data.val_ and data.position
            data.position = data.position shr 1
            if (data.position == 0) {
                data.position = resetValue
                data.val_ = getNextValue(data.index++)
            }
            bits = bits or ((if (resb > 0) 1 else 0) * power)
            power = power shl 1
        }

        when (bits) {
            0 -> {
                bits = 0
                maxpower = 256
                power = 1
                while (power != maxpower) {
                    resb = data.val_ and data.position
                    data.position = data.position shr 1
                    if (data.position == 0) {
                        data.position = resetValue
                        data.val_ = getNextValue(data.index++)
                    }
                    bits = bits or ((if (resb > 0) 1 else 0) * power)
                    power = power shl 1
                }
                c = bits
            }
            1 -> {
                bits = 0
                maxpower = 65536
                power = 1
                while (power != maxpower) {
                    resb = data.val_ and data.position
                    data.position = data.position shr 1
                    if (data.position == 0) {
                        data.position = resetValue
                        data.val_ = getNextValue(data.index++)
                    }
                    bits = bits or ((if (resb > 0) 1 else 0) * power)
                    power = power shl 1
                }
                c = bits
            }
            2 -> return ""
            else -> return null
        }

        w = c.toChar().toString()
        dictionary.add(w)
        result.append(w)

        while (true) {
            if (data.index > length) return ""

            bits = 0
            maxpower = 1 shl numBits
            power = 1
            while (power != maxpower) {
                resb = data.val_ and data.position
                data.position = data.position shr 1
                if (data.position == 0) {
                    data.position = resetValue
                    data.val_ = getNextValue(data.index++)
                }
                bits = bits or ((if (resb > 0) 1 else 0) * power)
                power = power shl 1
            }

            when (bits) {
                0 -> {
                    bits = 0
                    maxpower = 256
                    power = 1
                    while (power != maxpower) {
                        resb = data.val_ and data.position
                        data.position = data.position shr 1
                        if (data.position == 0) {
                            data.position = resetValue
                            data.val_ = getNextValue(data.index++)
                        }
                        bits = bits or ((if (resb > 0) 1 else 0) * power)
                        power = power shl 1
                    }
                    dictionary.add(bits.toChar().toString())
                    bits = dictSize++
                    enlargeIn--
                }
                1 -> {
                    bits = 0
                    maxpower = 65536
                    power = 1
                    while (power != maxpower) {
                        resb = data.val_ and data.position
                        data.position = data.position shr 1
                        if (data.position == 0) {
                            data.position = resetValue
                            data.val_ = getNextValue(data.index++)
                        }
                        bits = bits or ((if (resb > 0) 1 else 0) * power)
                        power = power shl 1
                    }
                    dictionary.add(bits.toChar().toString())
                    bits = dictSize++
                    enlargeIn--
                }
                2 -> return result.toString()
            }

            if (enlargeIn == 0) {
                enlargeIn = 1 shl numBits
                numBits++
            }

            entry = if (bits < dictionary.size) {
                dictionary[bits]
            } else {
                w + w[0]
            }

            result.append(entry)
            dictionary.add(w + entry[0])
            dictSize++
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
/*
object LZString {

    /* =======================
       PUBLIC API
       ======================= */

    /*
    fun decompressFromUTF16(input: String?): String? {
        if (input == null) return null
        if (input.isEmpty()) return ""

        return _decompress(input.length, 16384) { index ->
            input[index].code - 32
        }
    }*/
    fun decompressFromUTF16(input: String): String? {
        if (input.isEmpty()) return ""

        return _decompress(
            input.length,
            16384,
            { index -> input[index].code - 32 }
        )
    }

    private fun _decompress(
        length: Int,
        resetValue: Int,
        getNextValue: (Int) -> Int
    ): String? {
        val dictionary = mutableListOf<String>()
        var enlargeIn = 4
        var dictSize = 4
        var numBits = 3
        var entry: String
        val result = StringBuilder()
        var i: Int
        var w: String
        var bits: Int
        var resb: Int
        var maxpower: Int
        var power: Int
        var c: Int

        val data = object {
            var val_ = getNextValue(0)
            var position = resetValue
            var index = 1
        }

        for (i2 in 0..2) dictionary.add(i2.toString())

        bits = 0
        maxpower = 4
        power = 1
        while (power != maxpower) {
            resb = data.val_ and data.position
            data.position = data.position shr 1
            if (data.position == 0) {
                data.position = resetValue
                data.val_ = getNextValue(data.index++)
            }
            bits = bits or ((if (resb > 0) 1 else 0) * power)
            power = power shl 1
        }

        when (bits) {
            0 -> {
                bits = 0
                maxpower = 256
                power = 1
                while (power != maxpower) {
                    resb = data.val_ and data.position
                    data.position = data.position shr 1
                    if (data.position == 0) {
                        data.position = resetValue
                        data.val_ = getNextValue(data.index++)
                    }
                    bits = bits or ((if (resb > 0) 1 else 0) * power)
                    power = power shl 1
                }
                c = bits
            }
            1 -> {
                bits = 0
                maxpower = 65536
                power = 1
                while (power != maxpower) {
                    resb = data.val_ and data.position
                    data.position = data.position shr 1
                    if (data.position == 0) {
                        data.position = resetValue
                        data.val_ = getNextValue(data.index++)
                    }
                    bits = bits or ((if (resb > 0) 1 else 0) * power)
                    power = power shl 1
                }
                c = bits
            }
            2 -> return ""
            else -> return null
        }

        w = c.toChar().toString()
        dictionary.add(w)
        result.append(w)

        while (true) {
            if (data.index > length) return ""

            bits = 0
            maxpower = 1 shl numBits
            power = 1
            while (power != maxpower) {
                resb = data.val_ and data.position
                data.position = data.position shr 1
                if (data.position == 0) {
                    data.position = resetValue
                    data.val_ = getNextValue(data.index++)
                }
                bits = bits or ((if (resb > 0) 1 else 0) * power)
                power = power shl 1
            }

            when (bits) {
                0 -> {
                    bits = 0
                    maxpower = 256
                    power = 1
                    while (power != maxpower) {
                        resb = data.val_ and data.position
                        data.position = data.position shr 1
                        if (data.position == 0) {
                            data.position = resetValue
                            data.val_ = getNextValue(data.index++)
                        }
                        bits = bits or ((if (resb > 0) 1 else 0) * power)
                        power = power shl 1
                    }
                    dictionary.add(bits.toChar().toString())
                    bits = dictSize++
                    enlargeIn--
                }
                1 -> {
                    bits = 0
                    maxpower = 65536
                    power = 1
                    while (power != maxpower) {
                        resb = data.val_ and data.position
                        data.position = data.position shr 1
                        if (data.position == 0) {
                            data.position = resetValue
                            data.val_ = getNextValue(data.index++)
                        }
                        bits = bits or ((if (resb > 0) 1 else 0) * power)
                        power = power shl 1
                    }
                    dictionary.add(bits.toChar().toString())
                    bits = dictSize++
                    enlargeIn--
                }
                2 -> return result.toString()
            }

            if (enlargeIn == 0) {
                enlargeIn = 1 shl numBits
                numBits++
            }

            entry = if (bits < dictionary.size) {
                dictionary[bits]
            } else {
                w + w[0]
            }

            result.append(entry)
            dictionary.add(w + entry[0])
            dictSize++
            enlargeIn--
            w = entry

            if (enlargeIn == 0) {
                enlargeIn = 1 shl numBits
                numBits++
            }
        }
    }

    fun compressToUTF16(input: String?): String {
        if (input == null) return ""
        if (input.isEmpty()) return " "

        return _compress(input, 15) { code ->
            (code + 32).toChar()
        } + " "
    }

    /* =======================
       INTERNALS
       ======================= */

    private fun _compress(
        uncompressed: String,
        bitsPerChar: Int,
        getCharFromInt: (Int) -> Char
    ): String {

        val dictionary = HashMap<String, Int>()
        val dictionaryToCreate = HashSet<String>()
        var c: String
        var wc: String
        var w = ""
        var enlargeIn = 2
        var dictSize = 3
        var numBits = 2

        val data = StringBuilder()
        var dataVal = 0
        var dataPosition = 0

        fun writeBit(value: Int) {
            dataVal = dataVal shl 1 or value
            if (dataPosition == bitsPerChar - 1) {
                dataPosition = 0
                data.append(getCharFromInt(dataVal))
                dataVal = 0
            } else {
                dataPosition++
            }
        }

        fun writeBits(numBits: Int, value: Int) {
            for (i in 0 until numBits) {
                writeBit(value shr i and 1)
            }
        }

        for (element in uncompressed) {
            c = element.toString()
            if (!dictionary.containsKey(c)) {
                dictionary[c] = dictSize++
                dictionaryToCreate.add(c)
            }

            wc = w + c
            if (dictionary.containsKey(wc)) {
                w = wc
            } else {
                if (dictionaryToCreate.contains(w)) {
                    writeBits(numBits, 0)
                    writeBits(8, w[0].code)
                    dictionaryToCreate.remove(w)
                } else {
                    writeBits(numBits, dictionary[w]!!)
                }

                enlargeIn--
                if (enlargeIn == 0) {
                    enlargeIn = 1 shl numBits
                    numBits++
                }

                dictionary[wc] = dictSize++
                w = c
            }
        }

        if (w.isNotEmpty()) {
            if (dictionaryToCreate.contains(w)) {
                writeBits(numBits, 0)
                writeBits(8, w[0].code)
                dictionaryToCreate.remove(w)
            } else {
                writeBits(numBits, dictionary[w]!!)
            }

            enlargeIn--
            if (enlargeIn == 0) {
                enlargeIn = 1 shl numBits
                numBits++
            }
        }

        writeBits(numBits, 2)

        while (true) {
            dataVal = dataVal shl 1
            if (dataPosition == bitsPerChar - 1) {
                data.append(getCharFromInt(dataVal))
                break
            } else {
                dataPosition++
            }
        }

        return data.toString()
    }

    /*
    private fun _decompress(
        length: Int,
        resetValue: Int,
        getNextValue: (Int) -> Int
    ): String? {

        val dictionary = ArrayList<String>(4096)
        var enlargeIn = 4
        var dictSize = 4
        var numBits = 3
        val result = StringBuilder()

        var dataVal = getNextValue(0)
        var dataPosition = resetValue
        var dataIndex = 1

        for (i in 0..2) dictionary.add(i.toChar().toString())

        fun readBits(bits: Int): Int {
            var res = 0
            var maxpower = 1 shl bits
            var power = 1
            while (power != maxpower) {
                val bit = dataVal and dataPosition
                dataPosition = dataPosition shr 1
                if (dataPosition == 0) {
                    dataPosition = resetValue
                    dataVal = getNextValue(dataIndex++)
                }
                if (bit > 0) res = res or power
                power = power shl 1
            }
            return res
        }

        var c = readBits(2)
        val w = when (c) {
            0 -> readBits(8).toChar().toString()
            1 -> readBits(16).toChar().toString()
            else -> return ""
        }

        dictionary.add(w)
        result.append(w)

        while (true) {
            if (dataIndex > length) return ""

            c = readBits(numBits)

            val entry = when (c) {
                0 -> {
                    val ch = readBits(8).toChar().toString()
                    dictionary.add(ch)
                    dictSize++
                    enlargeIn--
                    ch
                }
                1 -> {
                    val ch = readBits(16).toChar().toString()
                    dictionary.add(ch)
                    dictSize++
                    enlargeIn--
                    ch
                }
                2 -> return result.toString()
                else -> {
                    if (c < dictionary.size) dictionary[c]
                    else return null
                }
            }

            result.append(entry)
            dictionary.add(w + entry[0])
            dictSize++
            enlargeIn--

            if (enlargeIn == 0) {
                enlargeIn = 1 shl numBits
                numBits++
            }
        }
    }*/
}
*/

/*object LZString {

    fun decompressFromUTF16(input: String?): String? {
        if (input == null) return null
        if (input.isEmpty()) return ""

        return _decompress(input.length, 16384) { index ->
            input[index].code - 32
        }
    }

    fun compressToUTF16(input: String?): String {
        if (input == null) return ""
        if (input.isEmpty()) return ""

        return _compress(input, 15) { it + 32 }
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
    private fun _compress(
        uncompressed: String,
        bitsPerChar: Int,
        getCharFromInt: (Int) -> Int
    ): String {

        val dictionary = HashMap<String, Int>()
        val dictionaryToCreate = HashSet<String>()

        var w = ""
        var enlargeIn = 2
        var dictSize = 3
        var numBits = 2

        val data = StringBuilder()
        var dataVal = 0
        var dataPosition = 0

        fun writeBit(value: Int) {
            dataVal = dataVal or (value shl dataPosition)
            dataPosition++
            if (dataPosition == bitsPerChar) {
                dataPosition = 0
                data.append(getCharFromInt(dataVal).toChar())
                dataVal = 0
            }
        }

        fun writeBits(numBits: Int, value: Int) {
            for (i in 0 until numBits) {
                writeBit(value shr i and 1)
            }
        }

        for (c in uncompressed) {
            val ch = c.toString()
            if (!dictionary.containsKey(ch)) {
                dictionary[ch] = dictSize++
                dictionaryToCreate.add(ch)
            }

            val wc = w + ch
            if (dictionary.containsKey(wc)) {
                w = wc
            } else {
                if (dictionaryToCreate.contains(w)) {
                    writeBits(numBits, 0)
                    writeBits(8, w[0].code)
                    dictionaryToCreate.remove(w)
                    enlargeIn--
                } else {
                    writeBits(numBits, dictionary[w]!!)
                }

                enlargeIn--
                if (enlargeIn == 0) {
                    enlargeIn = 1 shl numBits
                    numBits++
                }

                dictionary[wc] = dictSize++
                w = ch
            }
        }

        if (w.isNotEmpty()) {
            if (dictionaryToCreate.contains(w)) {
                writeBits(numBits, 0)
                writeBits(8, w[0].code)
                dictionaryToCreate.remove(w)
                enlargeIn--
            } else {
                writeBits(numBits, dictionary[w]!!)
            }

            enlargeIn--
            if (enlargeIn == 0) {
                enlargeIn = 1 shl numBits
                numBits++
            }
        }

        writeBits(numBits, 2)

        while (true) {
            writeBit(0)
            if (dataPosition == 0) break
        }

        return data.toString()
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
        //!!Observaciones
        observaciones = remarksFromProtocol(data.getOrNull(25) ?: ""),
        capacidades = data.getOrNull(26) ?: "",
        empresa = data.getOrNull(27) ?: "",
        media = Media(
            image = Image("", ""),
            firma = Image("", "")
        ),
    )
}

fun remarksFromProtocol(obs: String): ObsModel {
    return ObsModel(
        LENTES = "",
        DIABETES = "",
        HIPERTENSION = ""
    )
}*/


/*
fun compressToUTF16(input: String?): String {
    if (input == null) return ""
    if (input.isEmpty()) return ""

    return _compress(input, 15) { it + 32 }
}*/


