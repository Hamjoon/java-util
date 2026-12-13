package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toAtomicInteger_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class provides a no‑arg constructor that uses default options.
//         converter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy.
        converter = null;
    }

    static Stream<Arguments> standardNumericProvider() {
        return Stream.of(// primitive int wrapped as Integer, value 0
        Arguments.of(0, null, 0, null, "Convert a primitive int (wrapped as Integer) with no custom converter; should produce AtomicInteger(0)."), // positive Integer
        Arguments.of(42, null, 42, null, "Convert a positive Integer; verifies normal path of toInt → AtomicInteger."), // negative Integer
        Arguments.of(-7, null, -7, null, "Convert a negative Integer; ensures sign is preserved."), // Long exceeding int range – Java casting truncates to low‑order 32 bits
        Arguments.of(1234567890123L, null, (int) 1234567890123L, null, "Convert a Long that exceeds int range; toInt should truncate according to Java casting rules."));
    }

    static Stream<Arguments> stringNumericProvider() {
        return Stream.of(Arguments.of("123", null, 123, null, "Convert a numeric String \"123\"; should produce AtomicInteger(123)."), Arguments.of("-45", null, -45, null, "Convert a negative numeric String \"-45\"; verifies sign handling."), Arguments.of("0", null, 0, null, "Convert the String \"0\"; ensures zero is correctly parsed."));
    }

    static Stream<Arguments> floatingPointProvider() {
        return Stream.of(Arguments.of(3.14, null, 3, null, "Convert a Double 3.14; fractional part truncated toward zero, yielding 3."), Arguments.of(-2.9, null, -2, null, "Convert a negative Double -2.9; truncation toward zero should produce -2."), Arguments.of(7.0, null, 7, null, "Convert a Double that is mathematically an integer (7.0); result should be 7."));
    }

    static Stream<Arguments> bigNumberProvider() {
        return Stream.of(// BigInteger larger than int range – intValue() returns low‑order 32 bits
        Arguments.of(new BigInteger("9876543210"), null, new BigInteger("9876543210").intValue(), null, "Convert a BigInteger larger than int range; intValue() returns low‑order 32 bits."), // BigDecimal with fractional part – fractional part discarded
        Arguments.of(new BigDecimal("12345.67"), null, 12345, null, "Convert a BigDecimal with a fractional part; the fractional part is discarded."));
    }

    static Stream<Arguments> nonNumericProvider() {
        return Stream.of(// non‑numeric String
        Arguments.of("abc", null, null, NumberFormatException.class, "Attempt to convert a non‑numeric String; should throw NumberFormatException."), // unsupported object type
        Arguments.of(new Object(), null, null, ClassCastException.class, "Pass an object of an unsupported type; should raise ClassCastException."));
    }

    static Stream<Arguments> customConverterProvider() {
        // Mock that returns 10 when asked to convert the String "ten" to Integer
        Converter mockReturning10 = mock(Converter.class);
        when(mockReturning10.convert(eq("ten"), any())).thenReturn(10);
        return Stream.of(Arguments.of("ten", mockReturning10, 10, null, "Custom Converter translates the String \"ten\" to the integer 10."));
    }

    static Stream<Arguments> converterExceptionProvider() {
        // Converter that throws a RuntimeException during conversion
        Converter mockThrowing = mock(Converter.class);
        when(mockThrowing.convert(any(), any())).thenThrow(new RuntimeException("forced"));
        // Converter that returns an unsupported object (e.g., a List)
        Converter mockUnsupported = mock(Converter.class);
        when(mockUnsupported.convert(any(), any())).thenReturn(java.util.Collections.emptyList());
        return Stream.of(Arguments.of("123", mockThrowing, null, RuntimeException.class, "Custom Converter throws RuntimeException while converting; exception should propagate."), Arguments.of("456", mockUnsupported, null, ClassCastException.class, "Custom Converter returns an object of a type that toInt cannot handle; should raise ClassCastException."));
    }

    static Stream<Arguments> stringEdgeCaseProvider() {
        return Stream.of(Arguments.of("", null, null, NumberFormatException.class, "Empty string cannot be parsed as a number; should throw NumberFormatException."), Arguments.of("   ", null, null, NumberFormatException.class, "String containing only whitespace is invalid; should throw NumberFormatException."));
    }

    @Test
    void toAtomicInteger_fromInteger() {
        Integer source = 42;
        AtomicInteger result = NumberConversions.toAtomicInteger(source, converter);
        assertNotNull(result, "Result must not be null");
        assertEquals(42, result.get(), "AtomicInteger should contain the integer value");
    }

    @Test
    void toAtomicInteger_fromString() {
        String source = "123";
        AtomicInteger result = NumberConversions.toAtomicInteger(source, converter);
        assertNotNull(result);
        assertEquals(123, result.get());
    }

    @Test
    void toAtomicInteger_fromLong() {
        Long source = 7L;
        AtomicInteger result = NumberConversions.toAtomicInteger(source, converter);
        assertNotNull(result);
        assertEquals(7, result.get());
    }

    @Test
    void toAtomicInteger_fromDouble() {
        // conversion should truncate/round as per Converter's int conversion rules (floor)
        Double source = 3.9;
        AtomicInteger result = NumberConversions.toAtomicInteger(source, converter);
        assertNotNull(result);
        // The built‑in Converter truncates toward zero when converting to int.
        assertEquals(3, result.get());
    }

    @Test
    void toAtomicInteger_fromNull() {
        // Converter returns 0 for null when converting to a primitive numeric type.
        AtomicInteger result = NumberConversions.toAtomicInteger(null, converter);
        assertNotNull(result);
        assertEquals(0, result.get());
    }

    @Test
    void toAtomicInteger_fromBooleanTrue() {
        // true converts to 1 for numeric primitives.
        Boolean source = Boolean.TRUE;
        AtomicInteger result = NumberConversions.toAtomicInteger(source, converter);
        assertNotNull(result);
        assertEquals(1, result.get());
    }

    @Test
    void toAtomicInteger_fromBooleanFalse() {
        // false converts to 0 for numeric primitives.
        Boolean source = Boolean.FALSE;
        AtomicInteger result = NumberConversions.toAtomicInteger(source, converter);
        assertNotNull(result);
        assertEquals(0, result.get());
    }

    @Test
    void toAtomicInteger_fromBigDecimal() {
        java.math.BigDecimal source = new java.math.BigDecimal("456.78");
        AtomicInteger result = NumberConversions.toAtomicInteger(source, converter);
        assertNotNull(result);
        // BigDecimal to int truncates the fractional part.
        assertEquals(456, result.get());
    }

    @Test
    void toAtomicInteger_fromUnsupportedType() {
        // An object that the Converter cannot turn into a number should cause a
        // NumberFormatException (or a similar runtime exception) from the internal conversion.
        Object source = new Object();
        assertThrows(RuntimeException.class, () -> NumberConversions.toAtomicInteger(source, converter));
    }

    /* -------------------------------------------------------------
     *  Standard numeric types
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("standardNumericProvider")
    void testStandardNumericTypes(Object from, Converter customConverter, Integer expected, Class<? extends Throwable> expectedException, String description) {
        Converter used = customConverter != null ? customConverter : converter;
        if (expectedException != null) {
            assertThrows(expectedException, () -> NumberConversions.toAtomicInteger(from, used), description);
        } else {
            AtomicInteger result = NumberConversions.toAtomicInteger(from, used);
            assertNotNull(result, "Result must not be null");
            assertEquals(expected.intValue(), result.get(), description);
        }
    }

    /* -------------------------------------------------------------
     *  String numeric inputs
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("stringNumericProvider")
    void testStringNumericInputs(Object from, Converter customConverter, Integer expected, Class<? extends Throwable> expectedException, String description) {
        Converter used = customConverter != null ? customConverter : converter;
        if (expectedException != null) {
            assertThrows(expectedException, () -> NumberConversions.toAtomicInteger(from, used), description);
        } else {
            AtomicInteger result = NumberConversions.toAtomicInteger(from, used);
            assertNotNull(result);
            assertEquals(expected.intValue(), result.get(), description);
        }
    }

    /* -------------------------------------------------------------
     *  Floating point inputs
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("floatingPointProvider")
    void testFloatingPointInputs(Object from, Converter customConverter, Integer expected, Class<? extends Throwable> expectedException, String description) {
        Converter used = customConverter != null ? customConverter : converter;
        if (expectedException != null) {
            assertThrows(expectedException, () -> NumberConversions.toAtomicInteger(from, used), description);
        } else {
            AtomicInteger result = NumberConversions.toAtomicInteger(from, used);
            assertNotNull(result);
            assertEquals(expected.intValue(), result.get(), description);
        }
    }

    /* -------------------------------------------------------------
     *  Big number types
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("bigNumberProvider")
    void testBigNumberTypes(Object from, Converter customConverter, Integer expected, Class<? extends Throwable> expectedException, String description) {
        Converter used = customConverter != null ? customConverter : converter;
        if (expectedException != null) {
            assertThrows(expectedException, () -> NumberConversions.toAtomicInteger(from, used), description);
        } else {
            AtomicInteger result = NumberConversions.toAtomicInteger(from, used);
            assertNotNull(result);
            assertEquals(expected.intValue(), result.get(), description);
        }
    }

    /* -------------------------------------------------------------
     *  Non‑numeric and error handling
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("nonNumericProvider")
    void testNonNumericAndErrorHandling(Object from, Converter customConverter, Integer expected, Class<? extends Throwable> expectedException, String description) {
        Converter used = customConverter != null ? customConverter : converter;
        if (expectedException != null) {
            assertThrows(expectedException, () -> NumberConversions.toAtomicInteger(from, used), description);
        } else {
            AtomicInteger result = NumberConversions.toAtomicInteger(from, used);
            assertNotNull(result);
            assertEquals(expected.intValue(), result.get(), description);
        }
    }

    /* -------------------------------------------------------------
     *  Custom converter usage
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("customConverterProvider")
    void testCustomConverterUsage(Object from, Converter customConverter, Integer expected, Class<? extends Throwable> expectedException, String description) {
        // customConverter is never null for this group
        if (expectedException != null) {
            assertThrows(expectedException, () -> NumberConversions.toAtomicInteger(from, customConverter), description);
        } else {
            AtomicInteger result = NumberConversions.toAtomicInteger(from, customConverter);
            assertNotNull(result);
            assertEquals(expected.intValue(), result.get(), description);
        }
    }

    /* -------------------------------------------------------------
     *  Null input handling
     * ------------------------------------------------------------- */
    @Test
    void testNullInputHandling() {
        // The shared converter treats null as zero for primitive numeric conversion.
        AtomicInteger result = NumberConversions.toAtomicInteger(null, converter);
        assertNotNull(result);
        assertEquals(0, result.get(), "Null source with default converter should yield AtomicInteger(0).");
    }

    /* -------------------------------------------------------------
     *  Converter induced exceptions
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("converterExceptionProvider")
    void testConverterInducedExceptions(Object from, Converter customConverter, Integer expected, Class<? extends Throwable> expectedException, String description) {
        if (expectedException != null) {
            assertThrows(expectedException, () -> NumberConversions.toAtomicInteger(from, customConverter), description);
        } else {
            AtomicInteger result = NumberConversions.toAtomicInteger(from, customConverter);
            assertNotNull(result);
            assertEquals(expected.intValue(), result.get(), description);
        }
    }

    /* -------------------------------------------------------------
     *  String parsing edge cases
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("stringEdgeCaseProvider")
    void testStringParsingEdgeCases(Object from, Converter customConverter, Integer expected, Class<? extends Throwable> expectedException, String description) {
        Converter used = customConverter != null ? customConverter : converter;
        if (expectedException != null) {
            assertThrows(expectedException, () -> NumberConversions.toAtomicInteger(from, used), description);
        } else {
            AtomicInteger result = NumberConversions.toAtomicInteger(from, used);
            assertNotNull(result);
            assertEquals(expected.intValue(), result.get(), description);
        }
    }

    /* -------------------------------------------------------------
     *  Unsupported type edge cases
     * ------------------------------------------------------------- */
    @Test
    void testUnsupportedArrayType() {
        int[] array = { 1, 2, 3 };
        assertThrows(ClassCastException.class, () -> NumberConversions.toAtomicInteger(array, converter), "Array types are not supported by toInt; should result in ClassCastException.");
    }
}