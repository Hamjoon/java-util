package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class StringConversions_toInt_Test {

    /**
     * The Converter instance used for the tests.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The focal method does not actually use the Converter, but a real instance
        // is supplied to keep the API contract intact and to guard against future changes.
        // ConverterOptions is abstract, so we instantiate it via an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        converter = null;
    }

    private static Stream<Arguments> provideNormalParsing() {
        return Stream.of(Arguments.of("123", 123), // plus sign is accepted by Integer.valueOf
        Arguments.of("-45", -45), // leading zeros are ignored
        Arguments.of("+7", 7), Arguments.of("00123", 123));
    }

    private static Stream<Arguments> provideBoundaryValues() {
        return Stream.of(Arguments.of(String.valueOf(Integer.MAX_VALUE), Integer.MAX_VALUE), Arguments.of(String.valueOf(Integer.MIN_VALUE), Integer.MIN_VALUE));
    }

    private static Stream<Arguments> provideOutOfRangeValues() {
        return Stream.of(// Just above Integer.MAX_VALUE
        Arguments.of(String.valueOf((long) Integer.MAX_VALUE + 1)), // Just below Integer.MIN_VALUE
        Arguments.of(String.valueOf((long) Integer.MIN_VALUE - 1)), // A huge number that fits in a long but is far outside int range
        Arguments.of("9223372036854775807"));
    }

    private static Stream<Arguments> provideInvalidFormats() {
        return Stream.of(Arguments.of("abc"), Arguments.of("12.34"), // leading whitespace
        Arguments.of(" 5"), // only spaces – not considered empty by StringUtilities.isEmpty
        Arguments.of("   "), // empty string – covered by empty‑string test, but kept for completeness
        Arguments.of(""));
    }

    /**
     * Empty or null strings should be interpreted as 0.
     */
    @Test
    void toInt_EmptyString_ReturnsZero() {
        assertEquals(0, StringConversions.toInt("", converter));
        assertEquals(0, StringConversions.toInt(null, converter));
    }

    /**
     * A well‑formed integer string is parsed directly.
     */
    @Test
    void toInt_ValidIntegerString_ReturnsParsedValue() {
        assertEquals(42, StringConversions.toInt("42", converter));
        assertEquals(-7, StringConversions.toInt("-7", converter));
    }

    /**
     * A numeric string that does not fit into an int but fits into a long
     *  should be converted via the fallback path and then truncated.
     */
    @Test
    void toInt_NumericStringOutsideIntRange_ThrowsException() {
        // One above Integer.MAX_VALUE
        String tooBig = String.valueOf((long) Integer.MAX_VALUE + 1);
        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class, () -> StringConversions.toInt(tooBig, converter));
        assertTrue(ex1.getMessage().contains("not parseable as an int value"));
        // One below Integer.MIN_VALUE
        String tooSmall = String.valueOf((long) Integer.MIN_VALUE - 1);
        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class, () -> StringConversions.toInt(tooSmall, converter));
        assertTrue(ex2.getMessage().contains("not parseable as an int value"));
    }

    /**
     * Non‑numeric strings should result in an IllegalArgumentException.
     */
    @Test
    void toInt_NonNumericString_ThrowsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toInt("abc123", converter));
        assertTrue(ex.getMessage().contains("not parseable as an int value"));
    }

    /**
     * Decimal numbers are not directly parseable as int; they are handled by the
     *  fallback toLong logic which will reject them because they are not integral.
     */
    @Test
    void toInt_DecimalString_ThrowsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toInt("12.34", converter));
        assertTrue(ex.getMessage().contains("not parseable as an int value"));
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → expected={1}")
    @MethodSource("provideNormalParsing")
    void toInt_NormalParsing_ReturnsExpected(String from, Integer expected) {
        assertEquals(expected, StringConversions.toInt(from, converter));
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → expected={1}")
    @MethodSource("provideBoundaryValues")
    void toInt_BoundaryValues_ReturnsExpected(String from, Integer expected) {
        assertEquals(expected, StringConversions.toInt(from, converter));
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → IllegalArgumentException")
    @MethodSource("provideOutOfRangeValues")
    void toInt_OutOfRange_ThrowsIllegalArgumentException(String from) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toInt(from, converter));
        assertTrue(ex.getMessage().contains("not parseable as an int value"));
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → IllegalArgumentException")
    @MethodSource("provideInvalidFormats")
    void toInt_InvalidFormat_ThrowsIllegalArgumentException(String from) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toInt(from, converter));
        assertTrue(ex.getMessage().contains("not parseable as an int value"));
    }

    @Test
    void toInt_WithNonNullConverter_IgnoresConverter() {
        // a real instance, could be a mock if desired
        Converter dummy = new Converter(new ConverterOptions() {
        });
        assertEquals(42, StringConversions.toInt("42", dummy));
    }

    @Test
    void toInt_NonStringInput_IntegerObject_ThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> StringConversions.toInt(Integer.valueOf(42), converter));
    }

    @Test
    void toInt_NonStringInput_StringBuilder_ThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> StringConversions.toInt(new StringBuilder("123"), converter));
    }
}
