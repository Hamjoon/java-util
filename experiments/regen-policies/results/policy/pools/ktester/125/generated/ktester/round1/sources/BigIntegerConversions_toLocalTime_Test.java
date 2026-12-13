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
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toLocalTime_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    private static Stream<Arguments> validLocalTimeProvider() {
        return Stream.of(Arguments.of(BigInteger.ZERO, LocalTime.ofNanoOfDay(0L), "Zero nanoseconds → 00:00"), Arguments.of(new BigInteger("86399999999999"), LocalTime.ofNanoOfDay(86_399_999_999_999L), "Maximum nanoseconds → 23:59:59.999999999"), Arguments.of(BigInteger.valueOf(1_000_000_000L), LocalTime.of(0, 0, 1), "One second (1,000,000,000 ns) → 00:00:01"), Arguments.of(new BigInteger("43212345678901"), LocalTime.of(12, 0, 12, 345_678_901), "Random midday value → 12:00:12.345678901"));
    }

    private static Stream<Arguments> invalidLocalTimeProvider() {
        return Stream.of(Arguments.of(BigInteger.valueOf(-1L), IllegalArgumentException.class, "Negative nanoseconds should be rejected"), Arguments.of(BigInteger.valueOf(86_400_000_000_000L), IllegalArgumentException.class, "Nanoseconds exceeding a day should be rejected"), Arguments.of("12345", ClassCastException.class, "Non‑BigInteger input should cause ClassCastException"), Arguments.of(null, IllegalArgumentException.class, "Null input should be wrapped into IllegalArgumentException"));
    }

    @Test
    void toLocalTime_ZeroNanos_ReturnsMidnight() {
        BigInteger input = BigInteger.ZERO;
        LocalTime expected = LocalTime.ofNanoOfDay(0L);
        LocalTime actual = BigIntegerConversions.toLocalTime(input, mockConverter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalTime_ValidNanos_ReturnsCorrectLocalTime() {
        // some arbitrary nanosecond count within the day
        long nanos = 123_456_789L;
        BigInteger input = BigInteger.valueOf(nanos);
        LocalTime expected = LocalTime.ofNanoOfDay(nanos);
        LocalTime actual = BigIntegerConversions.toLocalTime(input, mockConverter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalTime_MaximumNanos_ReturnsLastMomentOfDay() {
        // 24h * 1_000_000_000 - 1
        long maxNanos = 86_399_999_999_999L;
        BigInteger input = BigInteger.valueOf(maxNanos);
        LocalTime expected = LocalTime.ofNanoOfDay(maxNanos);
        LocalTime actual = BigIntegerConversions.toLocalTime(input, mockConverter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalTime_NegativeNanos_ThrowsIllegalArgumentException() {
        BigInteger input = BigInteger.valueOf(-1L);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toLocalTime(input, mockConverter));
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399999999999"));
    }

    @Test
    void toLocalTime_TooLargeNanos_ThrowsIllegalArgumentException() {
        // One nanosecond beyond the valid range
        BigInteger input = BigInteger.valueOf(86_400_000_000_000L);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toLocalTime(input, mockConverter));
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399999999999"));
    }

    /**
     * Group: testToLocalTime_OneSecond
     * Verifies that exactly one second (1_000_000_000 nanoseconds) is converted
     * to 00:00:01.
     */
    @Test
    void toLocalTime_OneSecond_ReturnsCorrectTime() {
        BigInteger input = BigInteger.valueOf(1_000_000_000L);
        // 00:00:01
        LocalTime expected = LocalTime.of(0, 0, 1);
        LocalTime actual = BigIntegerConversions.toLocalTime(input, mockConverter);
        assertEquals(expected, actual);
    }

    /**
     * Group: testToLocalTime_RandomMidday
     * Checks conversion of a typical mid‑day nanosecond value.
     */
    @Test
    void toLocalTime_RandomMidday_ReturnsCorrectTime() {
        // 43_212_345_678_901 nanoseconds = 12:00:12.345678901
        BigInteger input = new BigInteger("43212345678901");
        LocalTime expected = LocalTime.of(12, 0, 12, 345_678_901);
        LocalTime actual = BigIntegerConversions.toLocalTime(input, mockConverter);
        assertEquals(expected, actual);
    }

    /**
     * Group: testToLocalTime_NonBigIntegerInput
     * Passing a value that is not a {@link BigInteger} should result in a
     * {@link ClassCastException}.
     */
    @Test
    void toLocalTime_NonBigIntegerInput_ThrowsClassCastException() {
        String input = "12345";
        assertThrows(ClassCastException.class, () -> BigIntegerConversions.toLocalTime(input, mockConverter));
    }

    /**
     * Group: testToLocalTime_NullFrom
     * Passing {@code null} as the source object should be wrapped into an
     * {@link IllegalArgumentException} (the method catches the NPE from
     * {@code longValue()} and re‑throws).
     */
    @Test
    void toLocalTime_NullFrom_ThrowsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toLocalTime(null, mockConverter));
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399999999999"));
    }

    /**
     * Parameterised test covering the valid conversion cases defined in the
     * JSON (zero, maximum, one second, random midday).  Each argument consists of:
     * <ul>
     *   <li>the {@link BigInteger} input</li>
     *   <li>the expected {@link LocalTime} result</li>
     *   <li>a description for readability in test reports</li>
     * </ul>
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("validLocalTimeProvider")
    void toLocalTime_ValidValues_ReturnsExpected(BigInteger input, LocalTime expected, String description) {
        LocalTime actual = BigIntegerConversions.toLocalTime(input, mockConverter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("invalidLocalTimeProvider")
    void toLocalTime_InvalidValues_ThrowsExpectedException(Object input, Class<? extends Exception> expectedException, String description) {
        Exception ex = assertThrows(expectedException, () -> BigIntegerConversions.toLocalTime(input, mockConverter));
        // For IllegalArgumentException we also verify the message contains the range hint
        if (expectedException == IllegalArgumentException.class) {
            assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399999999999"));
        }
    }
}