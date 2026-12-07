package com.example.matterstorage.domain.matter

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import org.junit.Test

class MatterQrParserTest {
    private val sample = "MT:Y.K9042C00KA0648G00"

    private fun valid(code: String) = MatterQrParser.parse(code) as QrParseResult.Valid
    private fun errorOf(code: String) = (MatterQrParser.parse(code) as QrParseResult.Invalid).error

    @Test
    fun readsTheFieldsOfTheSampleCode() {
        val result = valid(sample)
        val p = result.payload

        assertEquals(0, p.version)
        assertEquals(0xFFF1, p.vendorId)
        assertEquals(0x8000, p.productId)
        assertEquals(0, p.commissioningFlow)
        assertEquals(2, p.discoveryCapabilities)
        assertEquals(3840, p.discriminator)
        assertEquals(20202021, p.passcode)
        assertEquals(0, p.extraBytes)
        assertTrue(result.warnings.isEmpty())
    }

    @Test
    fun readsAnotherCodeWithDifferentValues() {
        val p = valid("MT:CS.922FJ14U90P0C320").payload

        assertEquals(4, p.vendorId)
        assertEquals(9, p.productId)
        assertEquals(1, p.commissioningFlow)
        assertEquals(4, p.discoveryCapabilities)
        assertEquals(100, p.discriminator)
        assertEquals(98765432, p.passcode)
    }

    @Test
    fun acceptsOptionalExtraData() {
        val result = valid("MT:Y.K9042C00KA064WU710AK00")

        assertEquals(3, result.payload.extraBytes)
        assertEquals(20202021, result.payload.passcode)
    }

    @Test
    fun warnsAboutUnknownVersion() {
        val result = valid("MT:Z.K9042C00KA0648G00")

        assertEquals(listOf(QrWarning.UNKNOWN_VERSION), result.warnings)
    }

    @Test
    fun warnsAboutForbiddenPasscodes() {
        val forbidden = listOf(
            "MT:Y.K9042C004QG46Y900",   // 12345678
            "MT:Y.K9042C00KMSP0Z800",   // 11111111
            "MT:Y.K9042C00OC0000000",   // 0
            "MT:Y.K9042C00QPQ36B420"    // 99999999
        )
        forbidden.forEach { code ->
            assertTrue(code, QrWarning.INVALID_PASSCODE in valid(code).warnings)
        }
    }

    @Test
    fun rejectsInvalidCodes() {
        assertEquals(QrError.MISSING_PREFIX, errorOf("XT:Y.K9042C00KA0648G00"))
        assertEquals(QrError.INVALID_CHARACTER, errorOf("MT:Y.K9042C00KA0648G0!"))
        assertEquals(QrError.INVALID_CHARACTER, errorOf("MT:y.k9042c00ka0648g00"))   // minúsculas
        assertEquals(
            QrError.INVALID_LENGTH,
            errorOf("MT:Y.K9042C00KA0648G0")
        )       // 18 caracteres
        assertEquals(QrError.VALUE_OVERFLOW, errorOf("MT:" + ".".repeat(20)))
        assertEquals(QrError.TOO_SHORT, errorOf("MT:FJM30M77703G10"))                // só 8 bytes
        assertEquals(QrError.TOO_SHORT, errorOf("MT:"))
    }
}