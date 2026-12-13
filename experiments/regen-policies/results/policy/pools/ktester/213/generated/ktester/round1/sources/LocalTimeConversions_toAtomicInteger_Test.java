package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.util.stream.Stream;

class LocalTimeConversions_toAtomicInteger_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; we only need a concrete instance.
        // An anonymous subclass provides the required concrete instance.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy.
        converter = null;
    }

    private static Stream<Arguments> validNumberInputProvider() {
        return Stream.of(// Long within int range
        Arguments.of(123L, 123), // Integer
        Arguments.of(Integer.valueOf(456), 456), // BigDecimal that represents an integer value
        Arguments.of(new BigDecimal("789"), 789));
    }

    private static Stream<Arguments> validStringInputProvider() {
        return Stream.of(// simple numeric string
        Arguments.of("321", 321), // leading/trailing whitespace
        Arguments.of("   654   ", 654));
    }

    private static Stream<Arguments> invalidStringInputProvider() {
        return Stream.of(Arguments.of("abc123"));
    }

    private static Stream<Arguments> overflowBeyondIntRangeProvider() {
        return Stream.of(// Long.MAX_VALUE casts to -1
        Arguments.of(Long.MAX_VALUE, -1), // Long.MIN_VALUE casts to 0 (lower 32 bits are zero)
        Arguments.of(Long.MIN_VALUE, 0));
    }

    private static Stream<Arguments> unsupportedTypeProvider() {
        return Stream.of(Arguments.of(new Object()));
    }

    @Test
    void shouldConvertLongToAtomicInteger() {
        Long source = 123L;
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        assertNotNull(result, "Result must not be null");
        assertEquals(123, result.intValue(), "AtomicInteger should contain the long value cast to int");
    }

    @Test
    void shouldConvertIntegerToAtomicInteger() {
        Integer source = 42;
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        assertEquals(42, result.intValue());
    }

    @Test
    void shouldConvertStringNumberToAtomicInteger() {
        String source = "256";
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        assertEquals(256, result.intValue());
    }

    @Test
    void shouldConvertLocalTimeToAtomicInteger() {
        // LocalTime is converted to a long representing the number of nanoseconds since midnight.
        // The conversion logic lives in LocalTimeConversions.toLong – we only verify that the
        // wrapper method correctly returns an AtomicInteger with the same numeric value.
        // 1:02:03.004
        LocalTime time = LocalTime.of(1, 2, 3, 4_000_000);
        // Expected nanos = ((1 hour * 3600) + (2 min * 60) + 3) * 1_000_000_000 + 4_000_000
        long expectedNanos = ((1L * 3600) + (2L * 60) + 3L) * 1_000_000_000L + 4_000_000L;
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(time, converter);
        assertEquals((int) expectedNanos, result.intValue(), "AtomicInteger should contain the nanosecond representation of the LocalTime");
    }

    @Test
    void shouldReturnZeroWhenSourceIsNull() {
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(null, converter);
        assertNotNull(result);
        assertEquals(0, result.intValue(), "Null source should be converted to an AtomicInteger with value 0");
    }

    /* -------------------------------------------------------------
     *  Valid numeric inputs – the source is already a number type.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} → expected={1}")
    @MethodSource("validNumberInputProvider")
    void shouldConvertValidNumberInputs(Object from, int expected) {
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(from, converter);
        assertNotNull(result, "Result must not be null");
        assertEquals(expected, result.intValue(), () -> "AtomicInteger should contain the expected int value for source: " + from);
    }

    /* -------------------------------------------------------------
     *  Valid string inputs – numeric strings (with optional whitespace).
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from=\"{0}\" → expected={1}")
    @MethodSource("validStringInputProvider")
    void shouldConvertValidStringInputs(String from, int expected) {
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.intValue(), () -> "String \"" + from + "\" should be parsed to " + expected);
    }

    /* -------------------------------------------------------------
     *  Invalid numeric strings – expect NumberFormatException.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from=\"{0}\" → NumberFormatException")
    @MethodSource("invalidStringInputProvider")
    void shouldThrowWhenStringIsNotNumeric(String from) {
        assertThrows(NumberFormatException.class, () -> LocalTimeConversions.toAtomicInteger(from, converter), () -> "Parsing non‑numeric string \"" + from + "\" should throw NumberFormatException");
    }

    /* -------------------------------------------------------------
     *  Overflow beyond int range – casting long to int truncates high bits.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} (Long) → expected AtomicInteger({1})")
    @MethodSource("overflowBeyondIntRangeProvider")
    void shouldHandleLongOverflowCasting(Long from, int expected) {
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.intValue(), () -> "Casting long " + from + " to int should yield " + expected);
    }

    /* -------------------------------------------------------------
     *  Unsupported source types – expect ClassCastException from toLong().
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} (Object) → ClassCastException")
    @MethodSource("unsupportedTypeProvider")
    void shouldThrowWhenSourceTypeIsUnsupported(Object from) {
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toAtomicInteger(from, converter), () -> "Converting unsupported type " + from.getClass().getName() + " should throw ClassCastException");
    }
}
