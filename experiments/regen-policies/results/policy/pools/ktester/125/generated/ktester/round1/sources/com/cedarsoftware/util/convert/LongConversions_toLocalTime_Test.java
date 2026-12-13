package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalTime;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class LongConversions_toLocalTime_Test {

    @Mock
    private Converter // not used by the method, just a placeholder
    mockConverter;

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// group: Valid conversions
        // 00:00:00.000
        arguments(0L), // 00:00:00.001
        arguments(1L), // 23:59:59.999 (max‑1)
        arguments(86_399_99L), // 23:59:59.999 (max)
        arguments(86_399_99L + 1), // group: Additional valid conversions
        // 00:00:12.345
        arguments(12_345L), // 12:00:00.000
        arguments(43_200_000L), // 23:59:59.998
        arguments(86_399_98L));
    }

    private static Stream<Arguments> outOfRangeProvider() {
        return Stream.of(// exactly one day – too large
        arguments(86_400_000L), // negative value
        arguments(-1L));
    }

    private static Stream<Arguments> overflowProvider() {
        return Stream.of(// huge positive value – multiplication overflows
        arguments(Long.MAX_VALUE), // huge negative value – also overflows
        arguments(Long.MIN_VALUE));
    }

    @Test
    void toLocalTime_zeroMillis_returnsMidnight() {
        // given
        Long from = 0L;
        // when
        LocalTime result = LongConversions.toLocalTime(from, mockConverter);
        // then
        assertEquals(LocalTime.MIDNIGHT, result);
    }

    @Test
    void toLocalTime_typicalValue_returnsCorrectLocalTime() {
        // given: 12 hours expressed in milliseconds
        // 43_200_000 ms
        Long from = 12L * 60 * 60 * 1000;
        // when
        LocalTime result = LongConversions.toLocalTime(from, mockConverter);
        // then
        assertEquals(LocalTime.of(12, 0), result);
    }

    @Test
    void toLocalTime_maximumAllowedMillis_returnsLastMomentOfDay() {
        // given: maximum value allowed by the method (86_399_999 ms)
        Long from = 86_399_999L;
        // when
        LocalTime result = LongConversions.toLocalTime(from, mockConverter);
        // then
        // 86_399_999 ms = 23:59:59.999
        LocalTime expected = LocalTime.of(23, 59, 59, 999_000_000);
        assertEquals(expected, result);
    }

    @Test
    void toLocalTime_negativeMillis_throwsIllegalArgumentException() {
        // given
        Long from = -1L;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> LongConversions.toLocalTime(from, mockConverter));
        assertTrue(ex.getMessage().contains("Input value [-1] for conversion to LocalTime"));
    }

    @Test
    void toLocalTime_exceedsMaximumMillis_throwsIllegalArgumentException() {
        // given: one millisecond beyond the allowed maximum
        // 24 hours in ms, which is out of range
        Long from = 86_400_000L;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> LongConversions.toLocalTime(from, mockConverter));
        assertTrue(ex.getMessage().contains("Input value [86400000] for conversion to LocalTime"));
    }

    /* --------------------------------------------------------------
     *  Valid conversion test cases (group: "Valid conversions" &
     *  "Additional valid conversions")
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] millis={0}")
    @MethodSource("validConversionsProvider")
    void toLocalTime_validValues_returnsExpectedLocalTime(Long millis) {
        // when
        LocalTime result = LongConversions.toLocalTime(millis, mockConverter);
        // then – compute the expected value using the same JDK conversion logic
        LocalTime expected = LocalTime.ofNanoOfDay(millis * 1_000_000L);
        assertEquals(expected, result, () -> "Conversion of " + millis + " ms should yield " + expected);
    }

    /* --------------------------------------------------------------
     *  Invalid conversion test cases – out of range values
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] millis={0} (out of range)")
    @MethodSource("outOfRangeProvider")
    void toLocalTime_outOfRangeValues_throwsIllegalArgumentException(Long millis) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> LongConversions.toLocalTime(millis, mockConverter));
        assertTrue(ex.getMessage().contains("Input value [" + millis + "]"), "Exception message should contain the offending value");
    }

    /* --------------------------------------------------------------
     *  Invalid conversion test cases – null or wrong type
     * -------------------------------------------------------------- */
    @Test
    void toLocalTime_nullFrom_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> LongConversions.toLocalTime(null, mockConverter));
    }

    @Test
    void toLocalTime_wrongTypeFrom_throwsClassCastException() {
        assertThrows(ClassCastException.class, () -> LongConversions.toLocalTime("12345", mockConverter));
    }

    /* --------------------------------------------------------------
     *  Invalid conversion test cases – overflow scenarios
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] millis={0} (overflow)")
    @MethodSource("overflowProvider")
    void toLocalTime_overflowValues_throwsIllegalArgumentException(Long millis) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> LongConversions.toLocalTime(millis, mockConverter));
        assertTrue(ex.getMessage().contains("Input value [" + millis + "]"), "Exception message should contain the offending overflow value");
    }
}