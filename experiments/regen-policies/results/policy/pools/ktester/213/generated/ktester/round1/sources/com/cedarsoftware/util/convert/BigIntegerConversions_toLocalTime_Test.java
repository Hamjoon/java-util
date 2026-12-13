package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.math.BigInteger;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.format.DateTimeFormatter;
import java.util.stream.Stream;

class BigIntegerConversions_toLocalTime_Test {

    /**
     * Shared {@link Converter} instance – the method under test does not use it, but it must be supplied.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // Using the default constructor of ConverterOptions supplies the standard options.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy.
        converter = null;
    }

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// Zero nanoseconds → midnight
        Arguments.of("Zero nanoseconds should convert to midnight (00:00)", BigInteger.ZERO, "00:00"), // 1 second = 1_000_000_000 nanoseconds
        Arguments.of("One second expressed in nanoseconds converts to 00:00:01", BigInteger.valueOf(1_000_000_000L), "00:00:01"), // Maximum nanoseconds in a day (23:59:59.999999999)
        Arguments.of("Maximum allowed nanosecond value should produce 23:59:59.999999999", BigInteger.valueOf(86_399_999_999_999L), "23:59:59.999999999"), // Typical mid‑range value: 12:34:56.012345678
        Arguments.of("Typical time of day (12:34:56.012345678) expressed in nanoseconds", BigInteger.valueOf(45_296_012_345_678L), "12:34:56.012345678"));
    }

    @Test
    void toLocalTime_zeroNanoseconds_returnsMidnight() {
        // given
        BigInteger from = BigInteger.ZERO;
        // when
        LocalTime result = BigIntegerConversions.toLocalTime(from, converter);
        // then
        assertEquals(LocalTime.MIDNIGHT, result);
    }

    @Test
    void toLocalTime_oneSecondNanoseconds_returnsCorrectTime() {
        // given
        BigInteger from = BigInteger.valueOf(1_000_000_000L);
        // when
        LocalTime result = BigIntegerConversions.toLocalTime(from, converter);
        // then
        assertEquals(LocalTime.ofSecondOfDay(1), result);
    }

    @Test
    void toLocalTime_maxNanoseconds_returnsLastMomentOfDay() {
        // given
        BigInteger from = BigInteger.valueOf(86_399_999_999_999L);
        // when
        LocalTime result = BigIntegerConversions.toLocalTime(from, converter);
        // then
        assertEquals(LocalTime.of(23, 59, 59, 999_999_999), result);
    }

    @Test
    void toLocalTime_negativeValue_throwsIllegalArgumentException() {
        // given
        BigInteger from = BigInteger.valueOf(-1L);
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toLocalTime(from, converter));
        assertTrue(ex.getMessage().contains("Input value [-1]"));
    }

    @Test
    void toLocalTime_valueBeyondDay_throwsIllegalArgumentException() {
        // given
        // One nanosecond beyond the maximum allowed (86_400_000_000_000)
        BigInteger from = BigInteger.valueOf(86_400_000_000_000L);
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toLocalTime(from, converter));
        assertTrue(ex.getMessage().contains("Input value [86400000000000]"));
    }

    /* -------------------------------------------------------------
     *  Successful conversions – parameterized for readability.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulConversionProvider")
    void toLocalTime_successfulConversions(String description, BigInteger from, String expectedIsoTime) {
        // when
        LocalTime result = BigIntegerConversions.toLocalTime(from, converter);
        // then
        LocalTime expected = LocalTime.parse(expectedIsoTime, DateTimeFormatter.ISO_LOCAL_TIME);
        assertEquals(expected, result, description);
    }

    /* -------------------------------------------------------------
     *  Invalid conversions – type and null handling.
     * ------------------------------------------------------------- */
    @Test
    void toLocalTime_nullFrom_throwsNullPointerException() {
        // given
        Object from = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toLocalTime(from, converter));
    }

    @Test
    void toLocalTime_wrongTypeFrom_throwsClassCastException() {
        // given
        Object from = Integer.valueOf(5);
        // when / then
        assertThrows(ClassCastException.class, () -> BigIntegerConversions.toLocalTime(from, converter));
    }
}