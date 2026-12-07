package com.example.matterstorage.domain.matter

import java.io.ByteArrayOutputStream

data class MatterQrPayload(
    val version: Int,
    val vendorId: Int,
    val productId: Int,
    val commissioningFlow: Int,
    val discoveryCapabilities: Int,
    val discriminator: Int,
    val passcode: Int,
    val extraBytes: Int
) {
    override fun toString(): String = "MatterQrPayload(vendorId=$vendorId, productId=$productId)"
}

enum class QrError {
    MISSING_PREFIX,
    INVALID_CHARACTER,
    INVALID_LENGTH,
    VALUE_OVERFLOW,
    TOO_SHORT
}

enum class QrWarning {
    UNKNOWN_VERSION,
    INVALID_PASSCODE
}

sealed interface QrParseResult {
    data class Valid(val payload: MatterQrPayload, val warnings: List<QrWarning>) : QrParseResult
    data class Invalid(val error: QrError) : QrParseResult
}

object MatterQrParser {
    private const val PREFIX = "MT:"
    private const val ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ-."
    private const val BASE_PAYLOAD_BYTES = 11

    private val FORBIDDEN_PASSCODES = setOf(
        0, 11111111, 22222222, 33333333, 44444444, 55555555,
        66666666, 77777777, 88888888, 99999999, 12345678, 87654321
    )

    fun parse(input: String): QrParseResult {
        if (!input.startsWith(PREFIX)) return QrParseResult.Invalid(QrError.MISSING_PREFIX)
        val body = input.removePrefix(PREFIX)

        if (body.any { it !in ALPHABET }) return QrParseResult.Invalid(QrError.INVALID_CHARACTER)

        if (body.length % 5 == 1 || body.length % 5 == 3) {
            return QrParseResult.Invalid(QrError.INVALID_LENGTH)
        }

        val bytes = decodeBase38(body) ?: return QrParseResult.Invalid(QrError.VALUE_OVERFLOW)
        if (bytes.size < BASE_PAYLOAD_BYTES) return QrParseResult.Invalid(QrError.TOO_SHORT)

        val payload = MatterQrPayload(
            version = readBits(bytes, 0, 3),
            vendorId = readBits(bytes, 3, 16),
            productId = readBits(bytes, 19, 16),
            commissioningFlow = readBits(bytes, 35, 2),
            discoveryCapabilities = readBits(bytes, 37, 8),
            discriminator = readBits(bytes, 45, 12),
            passcode = readBits(bytes, 57, 27),
            extraBytes = bytes.size - BASE_PAYLOAD_BYTES
        )

        val warnings = buildList {
            if (payload.version != 0) add(QrWarning.UNKNOWN_VERSION)
            if (!isValidPasscode(payload.passcode)) add(QrWarning.INVALID_PASSCODE)
        }

        return QrParseResult.Valid(payload, warnings)
    }

    private fun isValidPasscode(passcode: Int): Boolean =
        passcode in 1..99999998 && passcode !in FORBIDDEN_PASSCODES

    private fun decodeBase38(text: String): ByteArray? {
        val out = ByteArrayOutputStream()
        var i = 0
        while (i < text.length) {
            val chars = minOf(5, text.length - i)
            val byteCount = when (chars) {
                5 -> 3
                4 -> 2
                else -> 1
            }
            var value = 0L

            for (j in chars - 1 downTo 0) {
                value = value * 38 + ALPHABET.indexOf(text[i + j])
            }

            if (value >= (1L shl (8 * byteCount))) return null

            repeat(byteCount) { out.write(((value shr (8 * it)) and 0xFF).toInt()) }
            i += chars
        }

        return out.toByteArray()
    }

    private fun readBits(data: ByteArray, offset: Int, count: Int): Int {
        var value = 0
        for (k in 0 until count) {
            val pos = offset + k
            val bit = (data[pos / 8].toInt() shr (pos % 8)) and 1
            value = value or (bit shl k)
        }

        return value
    }
}