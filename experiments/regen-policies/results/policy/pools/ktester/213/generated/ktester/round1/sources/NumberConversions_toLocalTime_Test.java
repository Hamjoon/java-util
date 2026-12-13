package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toLocalTime_Test {

    @Mock
    Converter // Converter is not used by the method but must be supplied
    mockConverter;

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Group: Valid conversions
        Arguments.of(0L, "00:00", "Minimum valid millisecond value (0) should convert to midnight (00:00)."), Arguments.of(1L, "00:00:00.001", "One millisecond should be converted to 00:00:00.001 (1,000,000 nanoseconds)."), Arguments.of(86_399_999L, "23:59:59.999", "Maximum allowed millisecond value (86,399,999) should produce the last possible time of the day."), Arguments.of(1234.567D, "00:00:01.234", "Double value is truncated to long (1234) and converted; 1,234 ms = 00:00:01.234."), Arguments.of(new BigInteger("5000"), "00:00:05", "BigInteger implements Number; 5,000 ms should become 00:00:05."), Arguments.of(new BigDecimal("2500.9"), "00:00:02.500", "BigDecimal is truncated to long (2500) and converted; 2.5 seconds."), // Group: Additional valid conversions
        Arguments.of(new AtomicInteger(1000), "00:00:01", "AtomicInteger implements Number; 1000 ms should convert to 00:00:01."), Arguments.of(new AtomicLong(2500L), "00:00:02.500", "AtomicLong implements Number; 2500 ms should convert to 00:00:02.500."), Arguments.of(new Float(12345.678f), "00:00:12.345", "Float value is truncated to long (12345) and converted; 12.345 seconds."), Arguments.of(Byte.valueOf((byte) 10), "00:00:00.010", "Byte primitive boxed to Byte; 10 ms should become 00:00:00.010."), Arguments.of(Short.valueOf((short) 500), "00:00:00.500", "Short value 500 ms should become 00:00:00.500."), Arguments.of(Integer.valueOf(1_234_567), "00:20:34.567", "Integer value 1,234,567 ms equals 20 minutes 34.567 seconds."), Arguments.of(new BigInteger("86399999"), "23:59:59.999", "BigInteger at the exact upper bound should produce the last valid time of the day."));
    }

    private static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(// Group: Invalid conversions - exceptions
        Arguments.of(-1L, IllegalArgumentException.class, "Negative millisecond value must cause IllegalArgumentException."), Arguments.of(86_400_000L, IllegalArgumentException.class, "Value equal to 24 hours (86,400,000 ms) exceeds the allowed range and should throw IllegalArgumentException."), Arguments.of(Long.MAX_VALUE, IllegalArgumentException.class, "An extremely large millisecond value far beyond the day's length must result in IllegalArgumentException."), Arguments.of(null, NullPointerException.class, "Passing null as the source object leads to a NullPointerException when .longValue() is invoked."), Arguments.of("not a number", ClassCastException.class, "A non‑Number object (String) cannot be cast to Number and should cause ClassCastException."), Arguments.of(new AtomicBoolean(true), ClassCastException.class, "AtomicBoolean does not implement Number; casting should fail with ClassCastException."), Arguments.of(new BigDecimal("-500.0"), IllegalArgumentException.class, "Negative BigDecimal value (after truncation to -500) must trigger IllegalArgumentException."), Arguments.of(new BigInteger("100000000"), IllegalArgumentException.class, "BigInteger exceeding the maximum allowed milliseconds should cause IllegalArgumentException."), // Group: Invalid conversions - infinities and overflow
        Arguments.of(Double.POSITIVE_INFINITY, IllegalArgumentException.class, "Positive infinity is converted to Long.MAX_VALUE, multiplication overflows and LocalTime.ofNanoOfDay throws, which is wrapped as IllegalArgumentException."), Arguments.of(Double.NEGATIVE_INFINITY, IllegalArgumentException.class, "Negative infinity becomes Long.MIN_VALUE (negative), causing LocalTime.ofNanoOfDay to throw and be wrapped as IllegalArgumentException."), Arguments.of(Float.MAX_VALUE, IllegalArgumentException.class, "Float.MAX_VALUE truncates to a very large long; multiplying by 1_000_000 overflows, leading to IllegalArgumentException."), Arguments.of(new BigDecimal("100000000"), IllegalArgumentException.class, "BigDecimal value exceeds the maximum allowed milliseconds (86,399,999) after truncation, causing IllegalArgumentException."));
    }

    @Test
    void toLocalTime_zeroMillis_returnsMidnight() {
        Long millis = 0L;
        LocalTime result = NumberConversions.toLocalTime(millis, mockConverter);
        assertEquals(LocalTime.MIDNIGHT, result);
    }

    @Test
    void toLocalTime_validMiddayMillis_returnsCorrectTime() {
        // 12:34:56.789  ->  (12*3600 + 34*60 + 56) seconds = 45296 seconds
        // milliseconds = 45296_000 + 789 = 45_296_789
        Long millis = 45_296_789L;
        LocalTime expected = LocalTime.of(12, 34, 56, 789_000_000);
        LocalTime result = NumberConversions.toLocalTime(millis, mockConverter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalTime_maxValidMillis_returnsLastMillisecondOfDay() {
        // 86,399,999 ms = 23:59:59.999
        Long millis = 86_399_999L;
        LocalTime expected = LocalTime.of(23, 59, 59, 999_000_000);
        LocalTime result = NumberConversions.toLocalTime(millis, mockConverter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalTime_negativeMillis_throwsIllegalArgumentException() {
        Long millis = -1L;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toLocalTime(millis, mockConverter));
        assertTrue(ex.getMessage().contains("Input value [-1]"));
    }

    @Test
    void toLocalTime_tooLargeMillis_throwsIllegalArgumentException() {
        // 86,400,000 ms would be exactly 24:00:00 which is out of range
        Long millis = 86_400_000L;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toLocalTime(millis, mockConverter));
        assertTrue(ex.getMessage().contains("Input value [86400000]"));
    }

    /**
     * Successful conversions – the method returns a LocalTime that matches the expected string.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    void toLocalTime_validConversions(Object from, String expectedTimeString, String description) {
        LocalTime expected = LocalTime.parse(expectedTimeString);
        LocalTime result = NumberConversions.toLocalTime(from, mockConverter);
        assertEquals(expected, result, description);
    }

    /**
     * Invalid conversions – the method is expected to throw the specified exception type.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionConversionProvider")
    void toLocalTime_invalidConversions(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> NumberConversions.toLocalTime(from, mockConverter), description);
    }
}
