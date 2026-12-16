@file:Suppress(
    "TooManyFunctions", "MagicNumber", "LongParameterList",
    "CyclomaticComplexMethod", "ComplexCondition", "ReturnCount"
)

package com.starkdroid.quicknotch.media

/**
 * Minimal read-only binary-plist reader for usernoted's `record.data`
 * blobs, whose `req` dictionary carries a notification's titl/subt/body
 * strings. Supports the container and scalar types those blobs use
 * (dict, array, ASCII/UTF-16 strings, ints, reals, bools, data, UID);
 * anything else reads as null so a surprising blob degrades to "no
 * banner" instead of failing the mirror. No dependency: the format is
 * small and fixed, and only this one source needs it.
 */
internal object BinaryPlist {

    fun parse(bytes: ByteArray): Any? {
        if (bytes.size < 32 || !bytes.decodeToString(0, 6).startsWith("bplist")) return null
        val trailer = bytes.size - 32
        val offsetSize = bytes[trailer + 6].toInt() and 0xFF
        val refSize = bytes[trailer + 7].toInt() and 0xFF
        val numObjects = beLong(bytes, trailer + 8)
        val topObject = beLong(bytes, trailer + 16).toInt()
        val offsetTableStart = beLong(bytes, trailer + 24).toInt()
        if (offsetSize <= 0 || refSize <= 0 || numObjects <= 0L ||
            topObject < 0 || topObject >= numObjects ||
            offsetTableStart < 0 || offsetTableStart >= bytes.size
        ) {
            return null
        }
        val offsets = LongArray(numObjects.toInt()) { i ->
            val at = offsetTableStart + i * offsetSize
            if (at + offsetSize > bytes.size) -1 else beUnsigned(bytes, at, offsetSize)
        }
        return readObject(bytes, offsets, refSize, topObject, depth = 0)
    }

    /** The string at [key] of a parsed root dictionary, or null. */
    fun string(root: Any?, key: String): String? =
        ((root as? Map<*, *>)?.get(key) as? String)?.takeIf { it.isNotEmpty() }

    /** The nested dictionary at [key], or null. */
    fun dict(root: Any?, key: String): Map<*, *>? = (root as? Map<*, *>)?.get(key) as? Map<*, *>

    private fun readObject(
        bytes: ByteArray,
        offsets: LongArray,
        refSize: Int,
        index: Int,
        depth: Int
    ): Any? {
        if (depth > 24 || index < 0 || index >= offsets.size) return null
        val start = offsets[index].toInt()
        if (start < 0 || start >= bytes.size) return null
        val marker = bytes[start].toInt() and 0xFF
        val type = marker ushr 4
        var info = marker and 0x0F
        var cursor = start + 1
        if (info == 0x0F) {
            val intMarker = if (cursor < bytes.size) bytes[cursor].toInt() and 0xFF else return null
            val intBytes = 1 shl (intMarker and 0x0F)
            if (cursor + 1 + intBytes > bytes.size) return null
            val length = beUnsigned(bytes, cursor + 1, intBytes)
            if (length > Int.MAX_VALUE) return null
            info = length.toInt()
            cursor += 1 + intBytes
        }
        return when (type) {
            0x0 -> when (info) {
                0x9 -> true
                0x8 -> false
                else -> null
            }
            0x1 -> if (cursor + info <= bytes.size) beSigned(bytes, cursor, info) else null
            0x2 -> if (cursor + info <= bytes.size) {
                java.lang.Double.longBitsToDouble(beUnsigned(bytes, cursor, info))
            } else null
            0x4 -> bytes.copyOfRange(cursor, (cursor + info).coerceAtMost(bytes.size))
            0x5 -> if (cursor + info <= bytes.size) {
                bytes.decodeToString(cursor, cursor + info)
            } else null
            0x6 -> if (cursor + info * 2 <= bytes.size) {
                String(bytes, cursor, info * 2, Charsets.UTF_16BE)
            } else null
            0x8 -> if (cursor + info <= bytes.size) beUnsigned(bytes, cursor, info).toInt() else null
            0xA -> readArray(bytes, offsets, refSize, cursor, info, depth)
            0xD -> readDict(bytes, offsets, refSize, cursor, info, depth)
            else -> null
        }
    }

    private fun readArray(
        bytes: ByteArray,
        offsets: LongArray,
        refSize: Int,
        cursor: Int,
        count: Int,
        depth: Int
    ): Any? {
        if (cursor + count * refSize > bytes.size) return null
        return (0 until count).map { i ->
            readObject(bytes, offsets, refSize, beUnsigned(bytes, cursor + i * refSize, refSize).toInt(), depth + 1)
        }
    }

    private fun readDict(
        bytes: ByteArray,
        offsets: LongArray,
        refSize: Int,
        cursor: Int,
        count: Int,
        depth: Int
    ): Any? {
        if (cursor + count * 2 * refSize > bytes.size) return null
        val keysAt = cursor
        val valuesAt = cursor + count * refSize
        val result = LinkedHashMap<String, Any?>()
        for (i in 0 until count) {
            val keyRef = beUnsigned(bytes, keysAt + i * refSize, refSize).toInt()
            val valueRef = beUnsigned(bytes, valuesAt + i * refSize, refSize).toInt()
            val key = readObject(bytes, offsets, refSize, keyRef, depth + 1) as? String ?: continue
            result[key] = readObject(bytes, offsets, refSize, valueRef, depth + 1)
        }
        return result
    }

    private fun beLong(bytes: ByteArray, at: Int): Long = beUnsigned(bytes, at, 8)

    private fun beUnsigned(bytes: ByteArray, at: Int, length: Int): Long {
        var value = 0L
        for (i in 0 until length) {
            value = (value shl 8) or (bytes[at + i].toLong() and 0xFF)
        }
        return value
    }

    private fun beSigned(bytes: ByteArray, at: Int, length: Int): Long {
        if (length <= 0 || at < 0 || at >= bytes.size) return 0L
        var value = bytes[at].toLong()
        for (i in 1 until length) {
            value = (value shl 8) or (bytes[at + i].toLong() and 0xFF)
        }
        val shift = 64 - length * 8
        return (value shl shift) shr shift
    }
}
