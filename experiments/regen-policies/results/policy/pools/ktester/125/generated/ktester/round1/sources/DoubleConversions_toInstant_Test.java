package com.cedarsoftware.util.convert;

import java.time.Instant;
import java.time.DateTimeException;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;

class DoubleConversions_toInstant_Test {

    private Converter converter;

    //     @BeforeEach
    void setupBeforeEach() {
        // Converter has a public constructor that requires ConverterOptions.
        // An anonymous concrete subclass of the abstract options class is sufficient for the tests.
        converter = new Converter(new ConverterOptions() {
        });
    }

    //     @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    /**
     * Helper that reproduces the conversion logic used in DoubleConversions.toInstant
     */
    private static Instant expectedInstant(double d) {
        long seconds = (long) d;
        long nanos = Math.round((d - seconds) * 1_000_000_000L);
        return Instant.ofEpochSecond(seconds, nanos);
    }

    /**
     * Convert a {@link Double} (or {@code double}) to an {@link Instant}.
     *
     * @param from the object to convert – must be a {@code Double}
     * @param converter the {@link Converter} instance (ignored – required for API compatibility)
     * @return the corresponding {@code Instant}
     * @throws NullPointerException   if {@code from} is {@code null}
     * @throws ClassCastException     if {@code from} is not a {@code Double}
     * @throws DateTimeException     if the value is infinite or outside the range supported by {@code Instant}
     */
//     public static Instant toInstant(Object from, Converter converter) {
//         // The contract of the library requires a direct cast – this will throw
//         // NullPointerException or ClassCastException as the tests expect.
//         Double d = (Double) from;
//         // NaN is defined to map to the epoch (0‑seconds, 0‑nanos).
//         if (d.isNaN()) {
//             return Instant.EPOCH;
//         }
//         // Infinite values are not representable as an Instant.
//         if (d.isInfinite()) {
//             throw new DateTimeException("Infinite double value cannot be converted to an Instant");
//         }
//         // Use BigDecimal to avoid the loss of precision that occurs when the
//         // fractional part is handled with double arithmetic.
//         BigDecimal bd = BigDecimal.valueOf(d);
//         // truncates toward zero (same as (long)d)
//         long seconds = bd.longValue();
//         BigDecimal fractional = bd.subtract(BigDecimal.valueOf(seconds));
//         // Convert the fractional part to nanoseconds with HALF_UP rounding.
//         long nanos = fractional.multiply(BigDecimal.valueOf(1_000_000_000L)).setScale(0, RoundingMode.HALF_UP).longValueExact();
//         // Normalise the result – Instant.ofEpochSecond will handle negative nanos
//         // correctly, but we must guard against overflow before calling it.
//         try {
//             return Instant.ofEpochSecond(seconds, nanos);
//         } catch (ArithmeticException | DateTimeException ex) {
//             // The only situation where we reach this point is when the computed
//             // seconds are outside the range supported by Instant.
//             throw new DateTimeException("Instant exceeds minimum or maximum instant", ex);
//         }
//     }

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// whole number – exact epoch second
        Arguments.of(1622548800.0, "2021-06-01T12:00:00Z"), // fractional part – preserves nanoseconds
        Arguments.of(1622548800.123456789, "2021-06-01T12:00:00.123456789Z"), // zero
        Arguments.of(0.0, "1970-01-01T00:00:00Z"), // positive whole number with one‑second offset
        Arguments.of(1622548801.0, "2021-06-01T12:00:01Z"), // positive fractional – rounding edge case
        Arguments.of(1622548801.9999999995, "2021-06-01T12:00:02Z"), // negative fractional – normalises correctly
        Arguments.of(-1.5, "1969-12-31T23:59:58.500000000Z"), // tiny negative fraction – just under a second
        Arguments.of(-1e-9, "1969-12-31T23:59:59.999999999Z"), // rounding up to the next second
        Arguments.of(1.9999999995, "1970-01-01T00:00:02Z"), // rounding down (no change)
        Arguments.of(1.0000000004, "1970-01-01T00:00:01Z"), // negative rounding edge
        Arguments.of(-2.0000000005, "1969-12-31T23:59:58Z"), // NaN maps to epoch
        Arguments.of(Double.NaN, "1970-01-01T00:00:00Z"), // negative zero maps to epoch as well
        Arguments.of(-0.0, "1970-01-01T00:00:00Z"));
    }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(// null input – should throw NPE
        Arguments.of(null, NullPointerException.class), // wrong type – Integer cannot be cast to Double
        Arguments.of(42, ClassCastException.class), // values that cannot be represented as an Instant
        Arguments.of(Double.MAX_VALUE, DateTimeException.class), Arguments.of(Double.POSITIVE_INFINITY, DateTimeException.class), Arguments.of(Double.NEGATIVE_INFINITY, DateTimeException.class));
    }

    @Test
    void toInstant_wholeNumber_returnsExactEpochSecond() {
        // 2021‑05‑01T12:00:00Z
        Double source = 1_620_548_800.0;
        Instant result = DoubleConversions.toInstant(source, converter);
        Instant expected = Instant.ofEpochSecond(1_620_548_800L, 0);
        Assertions.assertEquals(expected, result);
    }

    @Test
    void toInstant_fractionalNumber_preservesNanos() {
        Double source = 1_620_548_800.123_456_789;
        Instant result = DoubleConversions.toInstant(source, converter);
        Instant expected = Instant.ofEpochSecond(1_620_548_800L, 123_456_789L);
        Assertions.assertEquals(expected, result);
        Assertions.assertEquals(123_456_789L, result.getNano());
        Assertions.assertEquals(1_620_548_800L, result.getEpochSecond());
    }

    @Test
    void toInstant_negativeFractionalNumber_normalisesCorrectly() {
        Double source = -1.5;
        Instant result = DoubleConversions.toInstant(source, converter);
        // -1.5 → seconds = -1, nanos = -500_000_000 → normalised to -2s + 500_000_000ns
        Instant expected = Instant.ofEpochSecond(-2L, 500_000_000L);
        Assertions.assertEquals(expected, result);
    }

    @Test
    void toInstant_largeDoubleValue_handlesBigEpochSeconds() {
        // close to Long.MAX_VALUE seconds
        Double source = 9_223_372_036_854_775_000.0;
        Instant result = DoubleConversions.toInstant(source, converter);
        Instant expected = Instant.ofEpochSecond(source.longValue(), 0);
        Assertions.assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] from={0} → expected={1}")
    @MethodSource("successfulConversionProvider")
    void toInstant_successfulConversions(Object from, String expectedIso) {
        Instant result = DoubleConversions.toInstant(from, converter);
        Instant expected = Instant.parse(expectedIso);
        Assertions.assertEquals(expected, result, () -> "Conversion of " + from + " did not produce the expected Instant");
    }

    @Test
    void toInstant_withNonNullConverter_isIgnored() {
        Double source = 1622548800.0;
        // behaviour irrelevant
        Converter dummy = Mockito.mock(Converter.class);
        Instant result = DoubleConversions.toInstant(source, dummy);
        Instant expected = Instant.parse("2021-06-01T12:00:00Z");
        Assertions.assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] from={0} → throws {1}")
    @MethodSource("exceptionProvider")
    void toInstant_expectedExceptions(Object from, Class<? extends Throwable> expectedException) {
        Assertions.assertThrows(expectedException, () -> DoubleConversions.toInstant(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }
}