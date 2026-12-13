package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toLocalTime_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// minimum (midnight)
        Arguments.of(BigInteger.ZERO, LocalTime.MIDNIGHT, "Convert the minimum allowed nanosecond value (0) to LocalTime; should return midnight."), // 12:00 exactly
        Arguments.of(BigInteger.valueOf(43_200_000_000_000L), LocalTime.NOON, "Convert 12 hours expressed in nanoseconds to LocalTime; should return 12:00."), // maximum (23:59:59.999999999)
        Arguments.of(BigInteger.valueOf(86_399_999_999_999L), LocalTime.of(23, 59, 59, 999_999_999), "Convert the maximum allowed nanosecond value (one nanosecond before next day) to LocalTime; should return the last possible time of the day."), // 01:01:01.000000001
        Arguments.of(BigInteger.valueOf(3_660_000_000_001L), LocalTime.of(1, 1, 1, 1), "Convert 1 hour, 1 minute, 1 second and 1 nanosecond to LocalTime; should return 01:01:01.000000001."), // 12:00:01
        Arguments.of(BigInteger.valueOf(43_201_000_000_000L), LocalTime.of(12, 0, 1, 0), "Convert 12 hours plus 1 second to LocalTime; should return 12:00:01."), // non‑null converter (should be ignored)
        Arguments.of(BigInteger.ZERO, LocalTime.MIDNIGHT, "Pass a non‑null Converter instance; method should still convert correctly because the converter argument is not used."));
    }

    private static Stream<Arguments> outOfRangeProvider() {
        return Stream.of(Arguments.of(BigInteger.valueOf(-1L), "Negative nanosecond count; method should throw IllegalArgumentException with message indicating the allowed range."), Arguments.of(BigInteger.valueOf(86_400_000_000_000L), "Nanosecond count equal to 24 hours (out of valid range); method should throw IllegalArgumentException."));
    }

    private static Stream<Arguments> overflowProvider() {
        return Stream.of(Arguments.of(BigInteger.valueOf(Long.MAX_VALUE), "BigInteger value exceeds the maximum allowed nanoseconds and also exceeds Long.MAX_VALUE; longValue() overflows causing IllegalArgumentException."), Arguments.of(BigInteger.valueOf(Long.MAX_VALUE).add(BigInteger.ONE), "BigInteger value is greater than Long.MAX_VALUE; longValue() wraps to a negative number, leading to IllegalArgumentException."));
    }

    @Test
    void toLocalTime_validNanoseconds_returnsExpectedLocalTime() {
        // given
        // 01:23:45.123456789  ->  (1*3600 + 23*60 + 45) seconds = 5025 seconds
        // plus 123456789 nanos = total nanos = 5025_000_000_000 + 123_456_789 = 5_025_123_456_789
        long nanosOfDay = 5_025_123_456_789L;
        BigInteger bigInt = BigInteger.valueOf(nanosOfDay);
        // when
        LocalTime result = BigIntegerConversions.toLocalTime(bigInt, mockConverter);
        // then
        LocalTime expected = LocalTime.of(1, 23, 45, 123_456_789);
        assertEquals(expected, result);
    }

    @Test
    void toLocalTime_negativeNanoseconds_throwsIllegalArgumentException() {
        // given
        BigInteger negative = BigInteger.valueOf(-1L);
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toLocalTime(negative, mockConverter));
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399999999999"));
    }

    @Test
    void toLocalTime_nanosecondsExceedingDay_throwsIllegalArgumentException() {
        // given
        // One nanosecond more than the maximum allowed (23:59:59.999999999 = 86_399_999_999_999 ns)
        long maxNanos = 86_399_999_999_999L;
        BigInteger tooLarge = BigInteger.valueOf(maxNanos + 1);
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toLocalTime(tooLarge, mockConverter));
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399999999999"));
    }

    /* -------------------------------------------------------------
     *  Valid conversion test cases (including edge values)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    void toLocalTime_validConversions(BigInteger from, LocalTime expected, String description) {
        // when
        LocalTime result = BigIntegerConversions.toLocalTime(from, mockConverter);
        // then
        assertEquals(expected, result, description);
    }

    /* -------------------------------------------------------------
     *  Out‑of‑range values – expect IllegalArgumentException
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("outOfRangeProvider")
    void toLocalTime_outOfRange_throwsIllegalArgumentException(BigInteger from, String description) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toLocalTime(from, mockConverter), description);
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399999999999"), "Exception message should mention the allowed range");
    }

    /* -------------------------------------------------------------
     *  Invalid source type – expect ClassCastException
     * ------------------------------------------------------------- */
    @Test
    void toLocalTime_invalidSourceType_throwsClassCastException() {
        Long invalid = Long.valueOf(0L);
        assertThrows(ClassCastException.class, () -> BigIntegerConversions.toLocalTime(invalid, mockConverter), "Passing a Long should cause a ClassCastException before the try block.");
    }

    /* -------------------------------------------------------------
     *  Null source value – expect NullPointerException
     * ------------------------------------------------------------- */
    @Test
    void toLocalTime_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toLocalTime(null, mockConverter), "A null source should cause a NullPointerException before entering the try block.");
    }

    /* -------------------------------------------------------------
     *  Overflow beyond Long range – expect IllegalArgumentException
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("overflowProvider")
    void toLocalTime_overflowBeyondLongRange_throwsIllegalArgumentException(BigInteger from, String description) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toLocalTime(from, mockConverter), description);
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399999999999"), "Exception message should mention the allowed range");
    }
}
