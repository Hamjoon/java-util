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
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toLocalTime_Test {

    @Mock
    private Converter // Converter is not used by the method but required as a parameter
    mockConverter;

    /**
     * Helper that mirrors the conversion logic used inside DoubleConversions.toLocalTime
     */
    private static LocalTime expectedLocalTime(double seconds) {
        long nanos = (long) (seconds * 1_000_000_000L);
        return LocalTime.ofNanoOfDay(nanos);
    }

    private static Stream<Arguments> validBoundaryAndTypicalProvider() {
        return Stream.of(Arguments.of(0.0, "00:00", null, "Zero seconds should convert to midnight (00:00)."), Arguments.of(0.5, "00:00:00.500000000", null, "Half a second should produce a LocalTime with 500 000 000 nanoseconds."), Arguments.of(43200.0, "12:00", null, "12 hours (43 200 seconds) should convert to noon."), Arguments.of(86399.999999999, "23:59:59.999999999", null, "Maximum allowed seconds (just before next day) should map to the last nanosecond of the day."));
    }

    private static Stream<Arguments> invalidOutOfRangeProvider() {
        return Stream.of(Arguments.of(-1.0, null, IllegalArgumentException.class, "Negative seconds must cause an IllegalArgumentException."), Arguments.of(86400.0, null, IllegalArgumentException.class, "Exactly 24 hours exceeds the day range and should raise IllegalArgumentException."), Arguments.of(1_000_000_000_000.0, null, IllegalArgumentException.class, "A very large number of seconds (far beyond a day) must be rejected."), Arguments.of(9.223372036854776e+18, null, IllegalArgumentException.class, "Using Double.MAX_VALUE (or a value close to it) should trigger the catch block."));
    }

    private static Stream<Arguments> edgeSpecialDoubleValuesProvider() {
        return Stream.of(Arguments.of(Double.NaN, "00:00", null, "NaN cast to long becomes 0, so the method returns midnight rather than throwing."), Arguments.of(Double.POSITIVE_INFINITY, null, IllegalArgumentException.class, "Infinity multiplied by 1e9 yields a value that overflows the day range, causing an exception."), Arguments.of(null, null, NullPointerException.class, "Passing null for the 'from' argument results in a NullPointerException before the try‑catch."));
    }

    private static Stream<Arguments> additionalValidRoundingProvider() {
        return Stream.of(Arguments.of(1.5e-9, "00:00:00.000000001", null, "1.5 nanoseconds (1.5e-9 seconds) should be truncated to 1 nanosecond."), Arguments.of(Double.MIN_VALUE, "00:00", null, "Double.MIN_VALUE (the smallest positive sub‑normal double) converts to 0 nanoseconds."), Arguments.of(-0.0, "00:00", null, "Negative zero is treated as zero; casting to long yields 0."), Arguments.of(86399.9999999995, "23:59:59.999999999", null, "A value just below the maximum (by 0.5 ns) is truncated to the last nanosecond of the day."), Arguments.of(86400.000000001, null, IllegalArgumentException.class, "A value infinitesimally greater than 24 hours overflows the day range and must raise IllegalArgumentException."), // The converter is non‑null in this test case; we always pass the mockConverter.
        Arguments.of(0.0, "00:00", null, "Passing a non‑null Converter does not affect the conversion; 0 seconds still maps to midnight."));
    }

    private static Stream<Arguments> additionalInvalidSpecialProvider() {
        return Stream.of(Arguments.of(Double.NEGATIVE_INFINITY, null, IllegalArgumentException.class, "Negative infinity casts to Long.MIN_VALUE, which is out of range, causing IllegalArgumentException."), Arguments.of(Integer.valueOf(123), null, ClassCastException.class, "An Integer cannot be cast to double; the method should throw ClassCastException."), Arguments.of(new BigDecimal("123.45"), null, ClassCastException.class, "A BigDecimal (or any non‑Double Number) cannot be cast to double, resulting in ClassCastException."));
    }

    private static Stream<Arguments> additionalInvalidTypeMismatchesProvider() {
        return Stream.of(Arguments.of(Float.valueOf(1.23f), null, ClassCastException.class, "A Float cannot be cast to double via ((double) from), causing a ClassCastException."), Arguments.of(Long.valueOf(1234567890L), null, ClassCastException.class, "A Long instance is not a Double; the cast to double triggers a ClassCastException."), Arguments.of(Short.valueOf((short) 12), null, ClassCastException.class, "A Short cannot be cast to double directly, resulting in a ClassCastException."), Arguments.of(Byte.valueOf((byte) 7), null, ClassCastException.class, "A Byte instance also leads to a ClassCastException when cast to double."), Arguments.of("not a number", null, ClassCastException.class, "A String that does not represent a Double causes a ClassCastException during the cast."));
    }

    private static Stream<Arguments> tinyNegativeValuesProvider() {
        return Stream.of(Arguments.of(-1e-12, null, IllegalArgumentException.class, "A very small negative double results in a negative nanosecond count after truncation, which is out of range and triggers IllegalArgumentException."));
    }

    @Test
    void toLocalTime_zeroSeconds_returnsMidnight() {
        double seconds = 0.0;
        LocalTime result = DoubleConversions.toLocalTime(seconds, mockConverter);
        assertEquals(expectedLocalTime(seconds), result);
    }

    @Test
    void toLocalTime_typicalValue_returnsCorrectTime() {
        // 1 second and 500 milliseconds
        double seconds = 1.5;
        LocalTime result = DoubleConversions.toLocalTime(seconds, mockConverter);
        assertEquals(expectedLocalTime(seconds), result);
    }

    @Test
    void toLocalTime_maximumAllowed_returnsLastNanosecondOfDay() {
        // just under 24 hours
        double seconds = 86_399.999_999_999;
        LocalTime result = DoubleConversions.toLocalTime(seconds, mockConverter);
        assertEquals(expectedLocalTime(seconds), result);
    }

    @Test
    void toLocalTime_negativeValue_throwsIllegalArgumentException() {
        double seconds = -0.1;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toLocalTime(seconds, mockConverter));
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399.999999999"));
    }

    @Test
    void toLocalTime_valueExceedingDay_throwsIllegalArgumentException() {
        // exactly 24 hours, which is out of range
        double seconds = 86_400.0;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toLocalTime(seconds, mockConverter));
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399.999999999"));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validBoundaryAndTypicalProvider")
    void testValidBoundaryAndTypical(Object from, String expectedTime, Class<? extends Throwable> exception, String description) {
        if (exception != null) {
            Throwable thrown = assertThrows(exception, () -> DoubleConversions.toLocalTime(from, mockConverter));
            if (exception == IllegalArgumentException.class) {
                assertTrue(thrown.getMessage().contains("must be >= 0 && <= 86399.999999999"));
            }
        } else {
            LocalTime result = DoubleConversions.toLocalTime(from, mockConverter);
            LocalTime expected = LocalTime.parse(expectedTime);
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("invalidOutOfRangeProvider")
    void testInvalidOutOfRange(Object from, String ignored, Class<? extends Throwable> exception, String description) {
        Throwable thrown = assertThrows(exception, () -> DoubleConversions.toLocalTime(from, mockConverter));
        assertTrue(thrown.getMessage().contains("must be >= 0 && <= 86399.999999999"));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("edgeSpecialDoubleValuesProvider")
    void testEdgeSpecialDoubleValues(Object from, String expectedTime, Class<? extends Throwable> exception, String description) {
        if (exception != null) {
            Throwable thrown = assertThrows(exception, () -> DoubleConversions.toLocalTime(from, mockConverter));
            if (exception == IllegalArgumentException.class) {
                assertTrue(thrown.getMessage().contains("must be >= 0 && <= 86399.999999999"));
            }
        } else {
            LocalTime result = DoubleConversions.toLocalTime(from, mockConverter);
            LocalTime expected = LocalTime.parse(expectedTime);
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("additionalValidRoundingProvider")
    void testAdditionalValidRounding(Object from, String expectedTime, Class<? extends Throwable> exception, String description) {
        if (exception != null) {
            Throwable thrown = assertThrows(exception, () -> DoubleConversions.toLocalTime(from, mockConverter));
            if (exception == IllegalArgumentException.class) {
                assertTrue(thrown.getMessage().contains("must be >= 0 && <= 86399.999999999"));
            }
        } else {
            LocalTime result = DoubleConversions.toLocalTime(from, mockConverter);
            LocalTime expected = LocalTime.parse(expectedTime);
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("additionalInvalidSpecialProvider")
    void testAdditionalInvalidSpecial(Object from, String ignored, Class<? extends Throwable> exception, String description) {
        Throwable thrown = assertThrows(exception, () -> DoubleConversions.toLocalTime(from, mockConverter));
        if (exception == IllegalArgumentException.class) {
            assertTrue(thrown.getMessage().contains("must be >= 0 && <= 86399.999999999"));
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("additionalInvalidTypeMismatchesProvider")
    void testAdditionalInvalidTypeMismatches(Object from, String ignored, Class<? extends Throwable> exception, String description) {
        assertThrows(exception, () -> DoubleConversions.toLocalTime(from, mockConverter));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("tinyNegativeValuesProvider")
    void testTinyNegativeValues(Object from, String ignored, Class<? extends Throwable> exception, String description) {
        Throwable thrown = assertThrows(exception, () -> DoubleConversions.toLocalTime(from, mockConverter));
        assertTrue(thrown.getMessage().contains("must be >= 0 && <= 86399.999999999"));
    }
}
