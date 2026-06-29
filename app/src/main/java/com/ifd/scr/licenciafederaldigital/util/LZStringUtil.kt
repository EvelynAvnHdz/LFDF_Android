package com.ifd.scr.licenciafederaldigital.util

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