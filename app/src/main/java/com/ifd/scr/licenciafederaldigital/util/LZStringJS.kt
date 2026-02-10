package com.ifd.scr.licenciafederaldigital.util


/**
 * LZString compatible 100% con la librería JavaScript original (lz-string.js)
 * Genera QRs idénticos a los de Ionic/TypeScript
 */
object LZStringJS {

    fun compressToUTF16(input: String?): String {
        if (input == null) return ""
        if (input.isEmpty()) return " "

        return compress(input, 15) { (it + 32).toChar() } + " "
    }

    private fun compress(
        uncompressed: String,
        bitsPerChar: Int,
        getCharFromInt: (Int) -> Char
    ): String {
        var i: Int
        var value: Int
        val context_dictionary = HashMap<String, Int>()
        val context_dictionaryToCreate = HashSet<String>()
        var context_c = ""
        var context_wc = ""
        var context_w = ""
        var context_enlargeIn = 2
        var context_dictSize = 3
        var context_numBits = 2
        val context_data = StringBuilder()
        var context_data_val = 0
        var context_data_position = 0

        for (ii in 0 until uncompressed.length) {
            context_c = uncompressed[ii].toString()
            if (!context_dictionary.containsKey(context_c)) {
                context_dictionary[context_c] = context_dictSize++
                context_dictionaryToCreate.add(context_c)
            }

            context_wc = context_w + context_c

            if (context_dictionary.containsKey(context_wc)) {
                context_w = context_wc
            } else {
                if (context_dictionaryToCreate.contains(context_w)) {
                    if (context_w[0].code < 256) {
                        i = 0
                        while (i < context_numBits) {
                            context_data_val = context_data_val shl 1
                            if (context_data_position == bitsPerChar - 1) {
                                context_data_position = 0
                                context_data.append(getCharFromInt(context_data_val))
                                context_data_val = 0
                            } else {
                                context_data_position++
                            }
                            i++
                        }
                        value = context_w[0].code
                        i = 0
                        while (i < 8) {
                            context_data_val = (context_data_val shl 1) or (value and 1)
                            if (context_data_position == bitsPerChar - 1) {
                                context_data_position = 0
                                context_data.append(getCharFromInt(context_data_val))
                                context_data_val = 0
                            } else {
                                context_data_position++
                            }
                            value = value shr 1
                            i++
                        }
                    } else {
                        value = 1
                        i = 0
                        while (i < context_numBits) {
                            context_data_val = (context_data_val shl 1) or value
                            if (context_data_position == bitsPerChar - 1) {
                                context_data_position = 0
                                context_data.append(getCharFromInt(context_data_val))
                                context_data_val = 0
                            } else {
                                context_data_position++
                            }
                            value = 0
                            i++
                        }
                        value = context_w[0].code
                        i = 0
                        while (i < 16) {
                            context_data_val = (context_data_val shl 1) or (value and 1)
                            if (context_data_position == bitsPerChar - 1) {
                                context_data_position = 0
                                context_data.append(getCharFromInt(context_data_val))
                                context_data_val = 0
                            } else {
                                context_data_position++
                            }
                            value = value shr 1
                            i++
                        }
                    }
                    context_enlargeIn--
                    if (context_enlargeIn == 0) {
                        context_enlargeIn = 1 shl context_numBits
                        context_numBits++
                    }
                    context_dictionaryToCreate.remove(context_w)
                } else {
                    value = context_dictionary[context_w]!!
                    i = 0
                    while (i < context_numBits) {
                        context_data_val = (context_data_val shl 1) or (value and 1)
                        if (context_data_position == bitsPerChar - 1) {
                            context_data_position = 0
                            context_data.append(getCharFromInt(context_data_val))
                            context_data_val = 0
                        } else {
                            context_data_position++
                        }
                        value = value shr 1
                        i++
                    }
                }
                context_enlargeIn--
                if (context_enlargeIn == 0) {
                    context_enlargeIn = 1 shl context_numBits
                    context_numBits++
                }
                context_dictionary[context_wc] = context_dictSize++
                context_w = context_c
            }
        }

        if (context_w != "") {
            if (context_dictionaryToCreate.contains(context_w)) {
                if (context_w[0].code < 256) {
                    i = 0
                    while (i < context_numBits) {
                        context_data_val = context_data_val shl 1
                        if (context_data_position == bitsPerChar - 1) {
                            context_data_position = 0
                            context_data.append(getCharFromInt(context_data_val))
                            context_data_val = 0
                        } else {
                            context_data_position++
                        }
                        i++
                    }
                    value = context_w[0].code
                    i = 0
                    while (i < 8) {
                        context_data_val = (context_data_val shl 1) or (value and 1)
                        if (context_data_position == bitsPerChar - 1) {
                            context_data_position = 0
                            context_data.append(getCharFromInt(context_data_val))
                            context_data_val = 0
                        } else {
                            context_data_position++
                        }
                        value = value shr 1
                        i++
                    }
                } else {
                    value = 1
                    i = 0
                    while (i < context_numBits) {
                        context_data_val = (context_data_val shl 1) or value
                        if (context_data_position == bitsPerChar - 1) {
                            context_data_position = 0
                            context_data.append(getCharFromInt(context_data_val))
                            context_data_val = 0
                        } else {
                            context_data_position++
                        }
                        value = 0
                        i++
                    }
                    value = context_w[0].code
                    i = 0
                    while (i < 16) {
                        context_data_val = (context_data_val shl 1) or (value and 1)
                        if (context_data_position == bitsPerChar - 1) {
                            context_data_position = 0
                            context_data.append(getCharFromInt(context_data_val))
                            context_data_val = 0
                        } else {
                            context_data_position++
                        }
                        value = value shr 1
                        i++
                    }
                }
                context_enlargeIn--
                if (context_enlargeIn == 0) {
                    context_enlargeIn = 1 shl context_numBits
                    context_numBits++
                }
                context_dictionaryToCreate.remove(context_w)
            } else {
                value = context_dictionary[context_w]!!
                i = 0
                while (i < context_numBits) {
                    context_data_val = (context_data_val shl 1) or (value and 1)
                    if (context_data_position == bitsPerChar - 1) {
                        context_data_position = 0
                        context_data.append(getCharFromInt(context_data_val))
                        context_data_val = 0
                    } else {
                        context_data_position++
                    }
                    value = value shr 1
                    i++
                }
            }
            context_enlargeIn--
            if (context_enlargeIn == 0) {
                context_enlargeIn = 1 shl context_numBits
                context_numBits++
            }
        }

        value = 2
        i = 0
        while (i < context_numBits) {
            context_data_val = (context_data_val shl 1) or (value and 1)
            if (context_data_position == bitsPerChar - 1) {
                context_data_position = 0
                context_data.append(getCharFromInt(context_data_val))
                context_data_val = 0
            } else {
                context_data_position++
            }
            value = value shr 1
            i++
        }

        while (true) {
            context_data_val = context_data_val shl 1
            if (context_data_position == bitsPerChar - 1) {
                context_data.append(getCharFromInt(context_data_val))
                break
            } else {
                context_data_position++
            }
        }

        return context_data.toString()
    }
}