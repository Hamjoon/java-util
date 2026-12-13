package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toDuration_Test {

    /**
     * The Converter is required by the signature but not used by the method under test.
     */
    @Mock
    private Converter converter;

    private static Stream<Arguments> standardDurations() {
        return Stream.of(Arguments.of(BigDecimal.valueOf(0), "PT0S", "Zero value should produce a zero Duration."), Arguments.of(BigDecimal.valueOf(123), "PT123S", "Positive whole‑second value should produce a Duration with seconds only."), Arguments.of(BigDecimal.valueOf(-45), "-PT45S", "Negative whole‑second value should produce a negative Duration with seconds only."), Arguments.of(new BigDecimal("2.75"), "PT2.75S", "Positive fractional value should be split into seconds (2) and nanos (750 000 000)."));
    }

    private static Stream<Arguments> edgeRoundingAndLargeValues() {
        return Stream.of(Arguments.of(new BigDecimal("-3.2"), "-PT3.2S", "Negative fractional value: -3.2 seconds should be normalized by Duration.ofSeconds(-3, -200_000_000)."), Arguments.of(new BigDecimal("1.1234567899"), "PT1.123456789S", "Fractional part with more than 9 decimal places – extra precision is truncated, yielding 123 456 789 nanos."), Arguments.of(new BigDecimal("9223372036854775807"), "PT9223372036854775807S", "Maximum long value as seconds should be accepted without overflow."));
    }

    private static Stream<Arguments> fractionalNanosPrecision() {
        return Stream.of(// 0.0000000005 seconds = 0.5 nanoseconds → truncated to zero
        Arguments.of(new BigDecimal("0.0000000005"), "PT0S", "Fraction smaller than one nanosecond is truncated to zero nanos, resulting in a zero Duration."), // -0.000000001 seconds = -1 nanosecond
        Arguments.of(new BigDecimal("-0.000000001"), "-PT0.000000001S", "Negative sub‑nanosecond fraction becomes -1 nanosecond after truncation, yielding a negative Duration of one nanosecond."), // 1.9999999999 seconds → extra digit dropped, keep 9 nanos
        Arguments.of(new BigDecimal("1.9999999999"), "PT1.999999999S", "More than nine decimal places are truncated (not rounded); the extra digit is discarded, leaving 1 second and 999,999,999 nanos."));
    }

    @Test
    void toDuration_wholeSeconds() {
        // given
        // 5 seconds exactly
        BigDecimal source = BigDecimal.valueOf(5);
        // when
        Duration result = BigDecimalConversions.toDuration(source, converter);
        // then
        assertEquals(Duration.ofSeconds(5, 0), result, "Duration should represent exactly 5 seconds with no nanos");
    }

    @Test
    void toDuration_fractionalSeconds() {
        // given
        // 1.5 seconds = 1 second + 500_000_000 nanos
        BigDecimal source = new BigDecimal("1.5");
        // when
        Duration result = BigDecimalConversions.toDuration(source, converter);
        // then
        assertEquals(Duration.ofSeconds(1, 500_000_000), result, "Duration should correctly convert 1.5 seconds to 1 second and 500,000,000 nanos");
    }

    @Test
    void toDuration_zero() {
        // given
        BigDecimal source = BigDecimal.ZERO;
        // when
        Duration result = BigDecimalConversions.toDuration(source, converter);
        // then
        assertEquals(Duration.ZERO, result, "Zero seconds should produce Duration.ZERO");
    }

    @Test
    void toDuration_negativeFractionalSeconds() {
        // given
        // -2.75 seconds
        BigDecimal source = new BigDecimal("-2.75");
        // when
        Duration result = BigDecimalConversions.toDuration(source, converter);
        // then
        // BigDecimal.longValue() truncates toward zero, so seconds part is -2
        // remainder = -0.75, nanos = -0.75 * 1_000_000_000 = -750_000_000
        Duration expected = Duration.ofSeconds(-2, -750_000_000);
        assertEquals(expected, result, "Negative fractional seconds must be correctly normalised by Duration");
    }

    @Test
    void toDuration_largeNumber() {
        // given
        // large value with nanos
        BigDecimal source = new BigDecimal("1234567890.123456789");
        // when
        Duration result = BigDecimalConversions.toDuration(source, converter);
        // then
        long expectedSeconds = 1_234_567_890L;
        // 0.123456789 * 1e9
        long expectedNanos = 123_456_789L;
        assertEquals(Duration.ofSeconds(expectedSeconds, expectedNanos), result, "Large values with fractional part should be handled correctly");
    }

    /* --------------------------------------------------------------
     *  Standard durations (whole and fractional seconds)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("standardDurations")
    void toDuration_standardDurations(Object from, String expectedIso, String description) {
        // given
        // 'from' is already prepared (BigDecimal)
        // when
        Duration result = BigDecimalConversions.toDuration(from, converter);
        // then
        Duration expected = Duration.parse(expectedIso);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Edge rounding and large values
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("edgeRoundingAndLargeValues")
    void toDuration_edgeRoundingAndLargeValues(Object from, String expectedIso, String description) {
        Duration result = BigDecimalConversions.toDuration(from, converter);
        Duration expected = Duration.parse(expectedIso);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Invalid inputs (null and wrong type)
     * -------------------------------------------------------------- */
    @Test
    void toDuration_nullFrom_throwsNPE() {
        // given
        Object from = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toDuration(from, converter), "Null `from` argument should lead to NullPointerException.");
    }

    @Test
    void toDuration_nonBigDecimalFrom_throwsClassCastException() {
        // given
        // a String, not a BigDecimal
        Object from = "123";
        // when / then
        assertThrows(ClassCastException.class, () -> BigDecimalConversions.toDuration(from, converter), "Passing a non‑BigDecimal object should cause a ClassCastException.");
    }

    /* --------------------------------------------------------------
     *  Null converter handling (method should tolerate a null Converter)
     * -------------------------------------------------------------- */
    @Test
    void toDuration_nullConverter_isTolerated() {
        // given
        // 5.5 seconds
        BigDecimal source = new BigDecimal("5.5");
        // when
        // explicit null
        Duration result = BigDecimalConversions.toDuration(source, null);
        // then
        Duration expected = Duration.parse("PT5.5S");
        assertEquals(expected, result, "Method should ignore a null converter and produce correct Duration.");
    }

    /* --------------------------------------------------------------
     *  Fractional nanos precision (sub‑nanosecond handling)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("fractionalNanosPrecision")
    void toDuration_fractionalNanosPrecision(Object from, String expectedIso, String description) {
        Duration result = BigDecimalConversions.toDuration(from, converter);
        Duration expected = Duration.parse(expectedIso);
        assertEquals(expected, result, description);
    }
}
