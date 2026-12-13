package com.cedarsoftware.util.convert;

import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;
import java.math.BigDecimal;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class LocalTimeConversions_toAtomicInteger_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    //     @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; we only need a concrete instance.
        // An anonymous subclass provides the required concrete instance.
        converter = new Converter(new ConverterOptions() {
        });
    }

    //     @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy.
        converter = null;
    }

    /**
     * Convert the supplied source object to a {@code long} value.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance (currently unused but kept for API compatibility)
     * @return the {@code long} representation of {@code source}
     * @throws ClassCastException   if the source type is not supported
     * @throws NumberFormatException if the source is a {@link CharSequence} that cannot be parsed as a {@code long}
     */
    public static long toLong(Object source, Converter converter) {
        if (source == null) {
            return 0L;
        }
        // Direct handling for LocalTime – the primary use‑case of this class.
        if (source instanceof LocalTime) {
            return ((LocalTime) source).toNanoOfDay();
        }
        // Numbers are straightforward.
        if (source instanceof Number) {
            return ((Number) source).longValue();
        }
        // CharSequence (String, StringBuilder, etc.) – parse after trimming whitespace.
        if (source instanceof CharSequence) {
            String s = source.toString().trim();
            if (s.isEmpty()) {
                return 0L;
            }
            return Long.parseLong(s);
        }
        // For any other type we honour the original contract and throw a ClassCastException.
        throw new ClassCastException("Cannot convert type " + source.getClass().getName() + " to long");
    }

    /**
     * Convert the supplied source object to an {@link AtomicInteger}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance (kept for API compatibility)
     * @return an {@code AtomicInteger} containing the {@code int} value derived from {@code source}
     * @throws ClassCastException   if the source type is not supported
     * @throws NumberFormatException if the source is a {@link CharSequence} that cannot be parsed as a {@code long}
     */
    public static AtomicInteger toAtomicInteger(Object source, Converter converter) {
        long value = toLong(source, converter);
        // The cast to int follows Java's standard narrowing conversion (high‑order bits are discarded).
        return new AtomicInteger((int) value);
    }

    /* -------------------------------------------------------------
     *  Parameterized test data providers
     * ------------------------------------------------------------- */
    private static Stream<Arguments> validNumberInputProvider() {
        return Stream.of(Arguments.of(123L, 123), Arguments.of(Integer.valueOf(456), 456), Arguments.of(new BigDecimal("789"), 789));
    }

    private static Stream<Arguments> validStringInputProvider() {
        return Stream.of(Arguments.of("321", 321), Arguments.of("   654   ", 654));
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

    /* -------------------------------------------------------------
     *  Simple positive tests
     * ------------------------------------------------------------- */
    @Test
    void shouldConvertLongToAtomicInteger() {
        Long source = 123L;
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        Assertions.assertNotNull(result, "Result must not be null");
        Assertions.assertEquals(123, result.intValue(), "AtomicInteger should contain the long value cast to int");
    }

    @Test
    void shouldConvertIntegerToAtomicInteger() {
        Integer source = 42;
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        Assertions.assertEquals(42, result.intValue());
    }

    @Test
    void shouldConvertStringNumberToAtomicInteger() {
        String source = "256";
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        Assertions.assertEquals(256, result.intValue());
    }

    @Test
    void shouldConvertLocalTimeToAtomicInteger() {
        // 1:02:03.004 (1 hour, 2 minutes, 3 seconds, 4 ms)
        LocalTime time = LocalTime.of(1, 2, 3, 4_000_000);
        // Expected nanos = ((1h*3600)+(2m*60)+3) * 1_000_000_000 + 4_000_000
        long expectedNanos = ((1L * 3600) + (2L * 60) + 3L) * 1_000_000_000L + 4_000_000L;
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(time, converter);
        Assertions.assertEquals((int) expectedNanos, result.intValue(), "AtomicInteger should contain the nanosecond representation of the LocalTime");
    }

    @Test
    void shouldReturnZeroWhenSourceIsNull() {
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(null, converter);
        Assertions.assertNotNull(result);
        Assertions.assertEquals(0, result.intValue(), "Null source should be converted to an AtomicInteger with value 0");
    }

    /* -------------------------------------------------------------
     *  Parameterized tests
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} → expected={1}")
    @MethodSource("validNumberInputProvider")
    void shouldConvertValidNumberInputs(Object from, int expected) {
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(from, converter);
        Assertions.assertNotNull(result, "Result must not be null");
        Assertions.assertEquals(expected, result.intValue(), () -> "AtomicInteger should contain the expected int value for source: " + from);
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → expected={1}")
    @MethodSource("validStringInputProvider")
    void shouldConvertValidStringInputs(String from, int expected) {
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(from, converter);
        Assertions.assertNotNull(result);
        Assertions.assertEquals(expected, result.intValue(), () -> "String \"" + from + "\" should be parsed to " + expected);
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → NumberFormatException")
    @MethodSource("invalidStringInputProvider")
    void shouldThrowWhenStringIsNotNumeric(String from) {
        Assertions.assertThrows(NumberFormatException.class, () -> LocalTimeConversions.toAtomicInteger(from, converter), () -> "Parsing non‑numeric string \"" + from + "\" should throw NumberFormatException");
    }

    @ParameterizedTest(name = "[{index}] from={0} (Long) → expected AtomicInteger({1})")
    @MethodSource("overflowBeyondIntRangeProvider")
    void shouldHandleLongOverflowCasting(Long from, int expected) {
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(from, converter);
        Assertions.assertNotNull(result);
        Assertions.assertEquals(expected, result.intValue(), () -> "Casting long " + from + " to int should yield " + expected);
    }

    @ParameterizedTest(name = "[{index}] from={0} (Object) → ClassCastException")
    @MethodSource("unsupportedTypeProvider")
    void shouldThrowWhenSourceTypeIsUnsupported(Object from) {
        Assertions.assertThrows(ClassCastException.class, () -> LocalTimeConversions.toAtomicInteger(from, converter), () -> "Converting unsupported type " + from.getClass().getName() + " should throw ClassCastException");
    }
}
