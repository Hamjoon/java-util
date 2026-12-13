package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.math.BigDecimal;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toDuration_Test {

    /**
     * Converter instance required by the method signature.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // A mock Converter is enough – the method under test does not use it.
        converter = Mockito.mock(Converter.class);
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Integer number of seconds
        Arguments.of(new BigDecimal("10"), null, "PT10S", "Integer number of seconds – verifies that the method creates a Duration with zero nanos."), // Positive fractional seconds with exactly nine decimal places
        Arguments.of(new BigDecimal("2.345678901"), null, "PT2.345678901S", "Positive fractional seconds with exactly nine decimal places – nanos should be 345,678,901."), // Zero seconds
        Arguments.of(BigDecimal.ZERO, null, "PT0S", "Zero seconds – both seconds and nanos parts are zero."), // Negative whole seconds
        Arguments.of(new BigDecimal("-5"), null, "-PT5S", "Negative whole seconds – Duration should be negative with no nanos."), // Negative fractional seconds
        Arguments.of(new BigDecimal("-3.2"), null, "-PT3.2S", "Negative fractional seconds – verifies handling of a negative remainder and nanos adjustment."), // More than nine fractional digits (truncation)
        Arguments.of(new BigDecimal("1.123456789123"), null, "PT1.123456789S", "Fractional part has more than nine digits – extra digits are truncated when converting to nanos."), // Overflow case – longValue() overflows to Long.MIN_VALUE
        Arguments.of(new BigDecimal(Long.MAX_VALUE).add(BigDecimal.ONE), null, "OVERFLOW", "Value exceeds Long.MAX_VALUE – longValue() overflows to Long.MIN_VALUE; still returns a Duration."));
    }

    private static Stream<Arguments> edgePositiveFractionProvider() {
        return Stream.of(Arguments.of(new BigDecimal("0.123456789"), null, "PT0.123456789S", "Fractional seconds with exactly nine digits; nanos should be 123,456,789."), Arguments.of(new BigDecimal("0.000000001"), null, "PT0.000000001S", "Exactly one nanosecond; verifies that movePointRight(9) yields 1."), Arguments.of(new BigDecimal("0.999999999"), null, "PT0.999999999S", "Maximum nanosecond value (999,999,999) without whole seconds."), Arguments.of(new BigDecimal("5.1000"), null, "PT5.1S", "Trailing zeros after decimal should be ignored; nanos become 100,000,000."));
    }

    private static Stream<Arguments> edgeNegativeFractionProvider() {
        return Stream.of(Arguments.of(new BigDecimal("-0.7"), null, "-PT0.7S", "Negative fractional seconds less than one second; seconds part is 0, nanos are negative."), Arguments.of(new BigDecimal("-0.000000001"), null, "-PT0.000000001S", "Exactly minus one nanosecond; tests handling of negative nanos without whole seconds."));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(Arguments.of(null, null, NullPointerException.class, "The method casts the input to BigDecimal; passing null should throw NPE."), Arguments.of(Integer.valueOf(5), null, ClassCastException.class, "The method expects a BigDecimal; providing an Integer should result in a ClassCastException."));
    }

    private static Stream<Arguments> overflowProvider() {
        return Stream.of(Arguments.of(new BigDecimal(Long.MAX_VALUE).add(new BigDecimal("0.000000001")), null, "Seconds part overflows Long.MAX_VALUE when a positive nanosecond adjustment is added; Duration.ofSeconds should throw ArithmeticException."), Arguments.of(new BigDecimal(Long.MIN_VALUE).subtract(new BigDecimal("0.000000001")), null, "Seconds part underflows Long.MIN_VALUE when a negative nanosecond adjustment is added; Duration.ofSeconds should throw ArithmeticException."));
    }

    @Test
    void toDuration_wholeSeconds() {
        // given
        BigDecimal input = BigDecimal.valueOf(5L);
        // when
        Duration result = BigDecimalConversions.toDuration(input, converter);
        // then
        assertEquals(Duration.ofSeconds(5L, 0L), result, "Duration should represent exactly 5 seconds");
    }

    @Test
    void toDuration_fractionalNanosFullPrecision() {
        // given
        BigDecimal input = new BigDecimal("5.123456789");
        // when
        Duration result = BigDecimalConversions.toDuration(input, converter);
        // then
        assertEquals(Duration.ofSeconds(5L, 123_456_789L), result, "Duration should contain 5 seconds and 123,456,789 nanoseconds");
    }

    @Test
    void toDuration_fractionalNanosShorterScale() {
        // given
        BigDecimal input = new BigDecimal("2.5");
        // when
        Duration result = BigDecimalConversions.toDuration(input, converter);
        // then
        assertEquals(Duration.ofSeconds(2L, 500_000_000L), result, "Duration should contain 2 seconds and 500,000,000 nanoseconds");
    }

    @Test
    void toDuration_negativeWithFraction() {
        // given
        BigDecimal input = new BigDecimal("-3.250000001");
        // when
        Duration result = BigDecimalConversions.toDuration(input, converter);
        // then
        assertEquals(Duration.ofSeconds(-3L, -250_000_001L), result, "Duration should correctly handle negative values with fractional part");
    }

    @Test
    void toDuration_zero() {
        // given
        BigDecimal input = BigDecimal.ZERO;
        // when
        Duration result = BigDecimalConversions.toDuration(input, converter);
        // then
        assertEquals(Duration.ZERO, result, "Zero BigDecimal must yield Duration.ZERO");
    }

    /**
     * Valid conversions – whole and fractional seconds
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionProvider")
    void toDuration_validConversions(BigDecimal from, Converter conv, String expectedIso, String description) {
        Duration actual = BigDecimalConversions.toDuration(from, conv);
        // The special placeholder "OVERFLOW" is used for the Long.MAX_VALUE+1 case.
        if ("OVERFLOW".equals(expectedIso)) {
            assertEquals(Long.MIN_VALUE, actual.getSeconds(), "When the BigDecimal exceeds Long.MAX_VALUE, longValue() overflows to Long.MIN_VALUE.");
            assertEquals(0, actual.getNano(), "Overflowed value should have zero nanoseconds because the fractional part is zero.");
        } else {
            Duration expected = Duration.parse(expectedIso);
            assertEquals(expected, actual, description);
        }
    }

    /**
     * Edge fractional values – positive
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("edgePositiveFractionProvider")
    void toDuration_edgePositiveFractions(BigDecimal from, Converter conv, String expectedIso, String description) {
        Duration actual = BigDecimalConversions.toDuration(from, conv);
        Duration expected = Duration.parse(expectedIso);
        assertEquals(expected, actual, description);
    }

    /**
     * Edge fractional values – negative
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("edgeNegativeFractionProvider")
    void toDuration_edgeNegativeFractions(BigDecimal from, Converter conv, String expectedIso, String description) {
        Duration actual = BigDecimalConversions.toDuration(from, conv);
        Duration expected = Duration.parse(expectedIso);
        assertEquals(expected, actual, description);
    }

    /**
     * Converter argument handling – non‑null converter is ignored
     */
    @Test
    void toDuration_converterIgnored() {
        // given
        BigDecimal input = new BigDecimal("10");
        Converter dummy = Mockito.mock(Converter.class);
        Mockito.when(dummy.convert(Mockito.any(), Mockito.any())).thenReturn(null);
        // when
        Duration result = BigDecimalConversions.toDuration(input, dummy);
        // then
        assertEquals(Duration.parse("PT10S"), result, "Even when a non‑null Converter is supplied, the method must ignore it.");
    }

    /**
     * Invalid inputs – expect runtime exceptions
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidInputProvider")
    void toDuration_invalidInputs(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> BigDecimalConversions.toDuration(from, conv), description);
    }

    /**
     * Overflow scenarios – Duration.ofSeconds should throw ArithmeticException
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("overflowProvider")
    void toDuration_overflowScenarios(BigDecimal from, Converter conv, String description) {
        assertThrows(ArithmeticException.class, () -> BigDecimalConversions.toDuration(from, conv), description);
    }

    /**
     * Special handling for the overflow‑to‑Long.MIN_VALUE case in the valid‑conversion matrix
     */
    @Test
    void toDuration_overflowToLongMinValue() {
        // given – value just beyond Long.MAX_VALUE
        BigDecimal input = new BigDecimal(Long.MAX_VALUE).add(BigDecimal.ONE);
        // when
        Duration result = BigDecimalConversions.toDuration(input, converter);
        // then – the longValue() call overflows, yielding Long.MIN_VALUE seconds and zero nanos
        assertEquals(Long.MIN_VALUE, result.getSeconds(), "When the BigDecimal exceeds Long.MAX_VALUE, longValue() overflows to Long.MIN_VALUE.");
        assertEquals(0, result.getNano(), "Overflowed value should have zero nanoseconds because the fractional part is zero.");
    }
}
