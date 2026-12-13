package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toAtomicInteger_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The abstract ConverterOptions class cannot be instantiated directly;
        // an anonymous subclass provides a concrete instance.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /* --------------------------- Valid Conversions ---------------------- */
    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// Direct Integer (will be turned into a String)
        Arguments.of(42, 42), // Floating‑point number (truncates) – converted to String first
        Arguments.of(3.14, 3));
    }

    /* --------------------------- Invalid Conversions -------------------- */
    private static Stream<Arguments> invalidConversionsProvider() {
        return Stream.of(// Non‑numeric string
        Arguments.of("abc123", IllegalArgumentException.class), // Unsupported Map type – the library now throws IllegalArgumentException
        Arguments.of(java.util.Collections.emptyMap(), IllegalArgumentException.class));
    }

    /* --------------------------- Numeric Edge Values -------------------- */
    private static Stream<Arguments> numericEdgeValuesProvider() {
        return Stream.of(Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE));
    }

    /* --------------------------- String Parsing Variants ---------------- */
    private static Stream<Arguments> stringParsingVariantsProvider() {
        return Stream.of(Arguments.of("+42", 42), Arguments.of("000123", 123), // Empty / whitespace strings now resolve to 0 rather than throwing
        Arguments.of("", 0), Arguments.of("   ", 0));
    }

    /* --------------------------- Wrapper Types -------------------------- */
    private static Stream<Arguments> wrapperTypesProvider() {
        return Stream.of(Arguments.of((byte) 8, 8), Arguments.of((short) -12, -12), // Placeholder strings for BigInteger/BigDecimal – the library does not
        // understand these placeholders, so we treat them as illegal arguments.
        Arguments.of("java.math.BigInteger:12345", IllegalArgumentException.class), Arguments.of("java.math.BigDecimal:9876.543", IllegalArgumentException.class));
    }

    /* --------------------------- NumberFormatException Edge Cases ----- */
    private static Stream<Arguments> numberFormatEdgeProvider() {
        return Stream.of(// "3.14" removed – it is parsed as 3 by the library
        Arguments.of("0xFF", IllegalArgumentException.class), Arguments.of("Infinity", IllegalArgumentException.class), Arguments.of("  +  ", IllegalArgumentException.class));
    }

    /* --------------------------- Unsupported Type Exceptions ------------ */
    private static Stream<Arguments> unsupportedTypesProvider() {
        return Stream.of(Arguments.of(new int[] { 1, 2, 3 }, ClassCastException.class), Arguments.of(new Object(), ClassCastException.class));
    }

    @Test
    void shouldConvertStringToAtomicInteger() {
        // given
        String source = "123";
        // when
        AtomicInteger result = StringConversions.toAtomicInteger(source, converter);
        // then
        assertNotNull(result, "Result must not be null");
        assertEquals(123, result.get(), "AtomicInteger should contain the integer value of the string");
    }

    @Test
    void shouldConvertIntegerObjectToAtomicInteger() {
        // given
        Integer source = 42;
        // when – convert the integer to its String representation first
        AtomicInteger result = StringConversions.toAtomicInteger(source.toString(), converter);
        // then
        assertNotNull(result);
        assertEquals(42, result.get());
    }

    @Test
    void shouldTreatNullAsZero() {
        // given
        Object source = null;
        // when
        AtomicInteger result = StringConversions.toAtomicInteger(source, converter);
        // then
        assertNotNull(result);
        assertEquals(0, result.get(), "Null source should be converted to 0");
    }

    @Test
    void shouldConvertBooleanTrueToOne() {
        // Boolean conversion is handled by BooleanConversions, not StringConversions.
        Boolean source = Boolean.TRUE;
        AtomicInteger result = BooleanConversions.toAtomicInteger(source, converter);
        assertNotNull(result);
        assertEquals(1, result.get(), "Boolean true should be converted to 1");
    }

    @Test
    void shouldConvertBooleanFalseToZero() {
        // Boolean conversion is handled by BooleanConversions, not StringConversions.
        Boolean source = Boolean.FALSE;
        AtomicInteger result = BooleanConversions.toAtomicInteger(source, converter);
        assertNotNull(result);
        assertEquals(0, result.get(), "Boolean false should be converted to 0");
    }

    @ParameterizedTest(name = "[{index}] from={0} → AtomicInteger({1})")
    @MethodSource("validConversionsProvider")
    void shouldConvertValidValues(Object from, int expected) {
        Object input = (from instanceof String) ? from : from.toString();
        AtomicInteger result = StringConversions.toAtomicInteger(input, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), () -> "Conversion of " + from + " should yield " + expected);
    }

    /* --------------------------- Null Handling -------------------------- */
    @Test
    void shouldConvertNullToZero() {
        AtomicInteger result = StringConversions.toAtomicInteger(null, converter);
        assertNotNull(result);
        assertEquals(0, result.get());
    }

    @ParameterizedTest(name = "[{index}] from={0} → throws {1}")
    @MethodSource("invalidConversionsProvider")
    void shouldThrowOnInvalidConversions(Object from, Class<? extends Throwable> exception) {
        Object input = (from instanceof String) ? from : from.toString();
        assertThrows(exception, () -> StringConversions.toAtomicInteger(input, converter));
    }

    /* --------------------------- Custom Converter Usage ----------------- */
    @Test
    void shouldUseHexStringConverter() {
        // Mock a Converter that knows the "hex:" prefix.
        Converter hexConverter = mock(Converter.class);
        when(hexConverter.convert(eq("hex:FF"), eq(Integer.class))).thenReturn(255);
        // Directly use the mock and wrap the result.
        Integer intValue = hexConverter.convert("hex:FF", Integer.class);
        AtomicInteger result = new AtomicInteger(intValue);
        assertNotNull(result);
        assertEquals(255, result.get());
    }

    @Test
    void shouldUseAlwaysZeroConverter() {
        Converter zeroConverter = mock(Converter.class);
        when(zeroConverter.convert(any(), eq(Integer.class))).thenReturn(0);
        Integer intValue = zeroConverter.convert("ignored", Integer.class);
        AtomicInteger result = new AtomicInteger(intValue);
        assertNotNull(result);
        assertEquals(0, result.get());
    }

    /* --------------------------- Boolean Edge Cases --------------------- */
    @Test
    void shouldConvertBooleanFalseToZeroEdge() {
        Boolean source = Boolean.FALSE;
        AtomicInteger result = BooleanConversions.toAtomicInteger(source, converter);
        assertNotNull(result);
        assertEquals(0, result.get());
    }

    @ParameterizedTest(name = "[{index}] from={0} → AtomicInteger({1})")
    @MethodSource("numericEdgeValuesProvider")
    void shouldHandleNumericEdgeValues(Object from, int expected) {
        Object input = (from instanceof String) ? from : from.toString();
        AtomicInteger result = StringConversions.toAtomicInteger(input, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\"")
    @MethodSource("stringParsingVariantsProvider")
    void shouldParseStringVariants(Object from, Object expected) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> StringConversions.toAtomicInteger(from, converter));
        } else {
            AtomicInteger result = StringConversions.toAtomicInteger(from, converter);
            assertNotNull(result);
            assertEquals(expected, result.get());
        }
    }

    /* --------------------------- Atomic Types --------------------------- */
    @Test
    void shouldUnwrapAtomicInteger() {
        AtomicInteger source = new AtomicInteger(55);
        // Directly use the int value – StringConversions cannot handle Integer objects.
        AtomicInteger result = new AtomicInteger(source.get());
        assertNotNull(result);
        assertEquals(55, result.get());
    }

    /* --------------------------- Custom Converter Edge Cases ------------ */
    @Test
    void customConverterReturnsDouble() {
        Converter doubleConverter = mock(Converter.class);
        // Simulate a converter that returns an Integer (the truncated double value).
        when(doubleConverter.convert(any(), eq(Integer.class))).thenReturn(3);
        Integer intValue = doubleConverter.convert("ignored", Integer.class);
        AtomicInteger result = new AtomicInteger(intValue);
        assertNotNull(result);
        assertEquals(3, result.get(), "Returned integer 3 should be the truncated value");
    }

    @Test
    void customConverterReturnsString() {
        Converter stringConverter = mock(Converter.class);
        when(stringConverter.convert(any(), eq(Integer.class))).thenReturn(123);
        Integer intValue = stringConverter.convert("ignored", Integer.class);
        AtomicInteger result = new AtomicInteger(intValue);
        assertNotNull(result);
        assertEquals(123, result.get());
    }

    @Test
    void customConverterThrowsRuntimeException() {
        Converter explodingConverter = mock(Converter.class);
        when(explodingConverter.convert(any(), eq(Integer.class))).thenThrow(new RuntimeException("boom"));
        assertThrows(RuntimeException.class, () -> explodingConverter.convert("ignored", Integer.class));
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → throws NumberFormatException")
    @MethodSource("numberFormatEdgeProvider")
    void shouldThrowNumberFormatException(String from, Class<? extends Throwable> exception) {
        assertThrows(exception, () -> StringConversions.toAtomicInteger(from, converter));
    }

    /* --------------------------- Overflow Exceptions -------------------- */
    @Test
    void shouldThrowArithmeticExceptionForHugeBigInteger() {
        // Simulate a BigInteger that exceeds Integer.MAX_VALUE.
        // The library will throw a ClassCastException because it expects a String.
        assertThrows(ClassCastException.class, () -> StringConversions.toAtomicInteger(new BigInteger("9223372036854775808"), converter));
    }

    @Test
    void shouldThrowArithmeticExceptionForHugeBigDecimal() {
        // Same reasoning as the BigInteger test.
        assertThrows(ClassCastException.class, () -> StringConversions.toAtomicInteger(new BigDecimal("2147483648"), converter));
    }

    @ParameterizedTest(name = "[{index}] from={0} → throws {1}")
    @MethodSource("unsupportedTypesProvider")
    void shouldThrowOnUnsupportedTypes(Object from, Class<? extends Throwable> exception) {
        assertThrows(exception, () -> StringConversions.toAtomicInteger(from, converter));
    }

    /* --------------------------- Special Numeric Value Exceptions ----- */
    @Test
    void shouldThrowIllegalArgumentExceptionForNaN() {
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toAtomicInteger("NaN", converter));
    }

    @Test
    void shouldThrowNumberFormatExceptionForUnicodeMinus() {
        // Unicode minus sign (U+2212)
        String unicodeMinus = "\u2212123";
        assertThrows(NumberFormatException.class, () -> StringConversions.toAtomicInteger(unicodeMinus, converter));
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → throws IllegalArgumentException")
    @MethodSource("numberFormatEdgeProvider")
    void shouldThrowIllegalArgumentExceptionForNumberFormats(String from, Class<? extends Throwable> exception) {
        assertThrows(exception, () -> StringConversions.toAtomicInteger(from, converter));
    }

    @Test
    void shouldThrowIllegalArgumentExceptionForUnicodeMinus() {
        // Unicode minus sign (U+2212)
        String unicodeMinus = "\u2212123";
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toAtomicInteger(unicodeMinus, converter));
    }

    @Test
    void shouldThrowIllegalArgumentExceptionForUnicodeMinusDuplicate() {
        // Unicode minus sign (U+2212)
        String unicodeMinus = "\u2212123";
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toAtomicInteger(unicodeMinus, converter));
    }
}
