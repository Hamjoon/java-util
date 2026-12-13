package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toByte_Test {

    @Mock
    private Converter // Converter is not used by toByte, but required by signature
    mockConverter;

    private static Stream<Arguments> directParsingProvider() {
        return Stream.of(Arguments.of("127", (byte) 127), Arguments.of("-128", (byte) -128));
    }

    private static Stream<Arguments> fallbackParsingProvider() {
        return Stream.of(// leading plus sign
        Arguments.of("+5", (byte) 5), // leading whitespace
        Arguments.of(" 6", (byte) 6), // whitespace both sides
        Arguments.of("  7  ", (byte) 7), // tab character
        Arguments.of("\t9", (byte) 9), // plus sign with leading space
        Arguments.of(" +9", (byte) 9), // sign zero
        Arguments.of("+0", (byte) 0), // negative with leading zeros (direct parsing works)
        Arguments.of("-00128", (byte) -128));
    }

    private static Stream<Arguments> outOfRangeProvider() {
        return Stream.of(Arguments.of("128"), Arguments.of("-129"), Arguments.of("200"), Arguments.of("999999999999999999999999"), Arguments.of("-9223372036854775809"));
    }

    private static Stream<Arguments> invalidFormatProvider() {
        return Stream.of(Arguments.of("abc"), Arguments.of("12.34"), Arguments.of("0x1A"), Arguments.of("1_0"), // only whitespace – trimmed becomes empty -> illegal
        Arguments.of("   "));
    }

    @Test
    void toByte_EmptyString_ReturnsZero() {
        Byte result = StringConversions.toByte("", mockConverter);
        assertEquals((byte) 0, result);
    }

    @Test
    void toByte_ValidPositiveByteString_ReturnsByte() {
        Byte result = StringConversions.toByte("100", mockConverter);
        assertEquals((byte) 100, result);
    }

    @Test
    void toByte_ValidNegativeByteString_ReturnsByte() {
        Byte result = StringConversions.toByte("-128", mockConverter);
        assertEquals((byte) -128, result);
    }

    @Test
    void toByte_ValueOutOfByteRange_ThrowsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toByte("200", mockConverter));
        assertTrue(ex.getMessage().contains("not parseable as a byte value"));
    }

    @Test
    void toByte_NonNumericString_ThrowsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toByte("abc", mockConverter));
        assertTrue(ex.getMessage().contains("not parseable as a byte value"));
    }

    @Test
    void toByte_NullString_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringConversions.toByte(null, null));
    }

    /* --------------------------------------------------------------
     *  Direct Byte parsing (no exception path)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from=\"{0}\" => {1}")
    @MethodSource("directParsingProvider")
    void toByte_DirectParsing_ReturnsByte(String from, byte expected) {
        Byte result = StringConversions.toByte(from, null);
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------
     *  Fallback parsing via toLong (NumberFormatException path)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from=\"{0}\" => {1}")
    @MethodSource("fallbackParsingProvider")
    void toByte_FallbackParsing_ReturnsByte(String from, byte expected) {
        Byte result = StringConversions.toByte(from, null);
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------
     *  Out‑of‑range values – expect IllegalArgumentException
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from=\"{0}\" throws IllegalArgumentException")
    @MethodSource("outOfRangeProvider")
    void toByte_OutOfRange_ThrowsIllegalArgumentException(String from) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toByte(from, null));
        assertTrue(ex.getMessage().contains("not parseable as a byte value"), "Exception message should mention parsing failure");
    }

    /* --------------------------------------------------------------
     *  Non‑numeric or unsupported formats – expect IllegalArgumentException
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from=\"{0}\" throws IllegalArgumentException")
    @MethodSource("invalidFormatProvider")
    void toByte_InvalidFormat_ThrowsIllegalArgumentException(String from) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toByte(from, null));
        assertTrue(ex.getMessage().contains("not parseable as a byte value"));
    }

    /* --------------------------------------------------------------
     *  Non‑String input – expect ClassCastException
     * -------------------------------------------------------------- */
    @Test
    void toByte_NonStringInput_ThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> StringConversions.toByte(123, null));
    }

    /* --------------------------------------------------------------
     *  Non‑null Converter argument – should not affect result
     * -------------------------------------------------------------- */
    @Test
    void toByte_NonNullConverter_IgnoredByMethod() {
        Byte result = StringConversions.toByte("42", mockConverter);
        assertEquals((byte) 42, result);
    }
}
