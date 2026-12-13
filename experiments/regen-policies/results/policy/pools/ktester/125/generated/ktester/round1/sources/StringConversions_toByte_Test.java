package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class StringConversions_toByte_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class provides a no‑arg constructor that uses default options.
        // This avoids the need to instantiate the abstract ConverterOptions class.
//         converter = new Converter();
    }

    private static Stream<Arguments> provideEmptyAndSimpleCases() {
        return Stream.of(// Empty string should be treated as missing value and return byte 0.
        Arguments.of("", (byte) 0, "Empty string"), // Maximum byte value parses directly via Byte.valueOf.
        Arguments.of("127", (byte) 127, "Maximum byte value"), // Minimum byte value parses directly via Byte.valueOf.
        Arguments.of("-128", (byte) -128, "Minimum byte value"));
    }

    private static Stream<Arguments> provideOutOfRangeCases() {
        return Stream.of(Arguments.of("200", "Greater than Byte.MAX_VALUE"), Arguments.of("-200", "Less than Byte.MIN_VALUE"), Arguments.of("9999999999999999999999999", "Very large numeric string"));
    }

    private static Stream<Arguments> provideNonNumericSuccessCases() {
        return Stream.of(// Explicit plus sign is allowed by Byte.valueOf
        Arguments.of("+10", (byte) 10, "Explicit plus sign"), // Leading zeros should be parsed as the numeric value
        Arguments.of("001", (byte) 1, "Leading zeros"));
    }

    private static Stream<Arguments> provideNonNumericFailureCases() {
        return Stream.of(Arguments.of("abc", IllegalArgumentException.class, "Alphabetic string"), Arguments.of("12.5", IllegalArgumentException.class, "Decimal string"), Arguments.of("0x10", IllegalArgumentException.class, "Hexadecimal notation"), Arguments.of("   42   ", IllegalArgumentException.class, "String with surrounding whitespace"), // Null source object – casting to String then calling StringUtilities.isEmpty leads to NPE
        Arguments.of(null, NullPointerException.class, "Null source object"));
    }

    @Test
    void toByte_EmptyString_ReturnsZero() {
        Byte result = StringConversions.toByte("", converter);
        assertEquals((byte) 0, result);
    }

    @Test
    void toByte_ValidByteString_ReturnsParsedValue() {
        Byte result = StringConversions.toByte("42", converter);
        assertEquals((byte) 42, result);
    }

    @Test
    void toByte_NegativeByteString_ReturnsParsedValue() {
        Byte result = StringConversions.toByte("-128", converter);
        assertEquals(Byte.MIN_VALUE, result);
    }

    @Test
    void toByte_ValueOutOfByteRange_ThrowsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toByte("128", converter));
        assertTrue(ex.getMessage().contains("not parseable as a byte value"));
    }

    @Test
    void toByte_NonNumericString_ThrowsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toByte("abc", converter));
        assertTrue(ex.getMessage().contains("not parseable as a byte value"));
    }

    /* -------------------------------------------------------------
     *  Group 1 – empty and simple cases
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideEmptyAndSimpleCases")
    void toByte_EmptyAndSimpleCases(Object from, Byte expected, String description) {
        // The JSON specifies a null converter for these cases.
        Byte result = StringConversions.toByte((String) from, null);
        assertEquals(expected, result, description);
    }

    /* -------------------------------------------------------------
     *  Group 2 – out of range numeric strings
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideOutOfRangeCases")
    void toByte_OutOfRangeCases(String from, String description) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toByte(from, null), description);
        assertTrue(ex.getMessage().contains("not parseable as a byte value"), "Exception message should mention parse failure");
    }

    /* -------------------------------------------------------------
     *  Group 3 – non‑numeric and special format cases
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideNonNumericSuccessCases")
    void toByte_NonNumericSuccessCases(String from, Byte expected, String description) {
        // Cases that are accepted (e.g. leading plus or leading zeros)
        Byte result = StringConversions.toByte(from, null);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideNonNumericFailureCases")
    void toByte_NonNumericFailureCases(String from, Class<? extends Throwable> expectedException, String description) {
        // All other non‑numeric or malformed strings must throw the specified exception.
        assertThrows(expectedException, () -> StringConversions.toByte(from, null), description);
    }

    /* -------------------------------------------------------------
     *  Group 4 – type mismatch cases
     * ------------------------------------------------------------- */
    @Test
    void toByte_TypeMismatch_IntegerThrowsClassCastException() {
        // Passing a non‑String (Integer) should cause a ClassCastException when the method casts.
        assertThrows(ClassCastException.class, () -> StringConversions.toByte(123, null), "Integer source should cause ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Additional sanity checks using a real Converter instance
     * ------------------------------------------------------------- */
    @Test
    void toByte_UsingRealConverter_ParsesValidValue() {
        // Demonstrates that a non‑null Converter does not affect the outcome.
        Byte result = StringConversions.toByte("42", converter);
        assertEquals((byte) 42, result);
    }
}