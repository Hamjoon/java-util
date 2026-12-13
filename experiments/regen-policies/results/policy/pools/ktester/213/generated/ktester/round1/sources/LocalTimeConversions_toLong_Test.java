package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.LocalDate;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toLong_Test {

    @Mock
    private Converter // not used by the method but required by signature
    converter;

    private static Stream<Arguments> provideValidLocalTimeCases() {
        return Stream.of(Arguments.of(LocalTime.of(0, 0), 0L, "Midnight should be converted to 0 milliseconds."), Arguments.of(LocalTime.NOON, 43_200_000L, "Noon (12:00) equals 12 hours → 43 200 000 ms."), Arguments.of(LocalTime.of(1, 2, 3, 4_005_006), 3_723_004L, "1 h 2 m 3 s 4 ms 5 µs 6 ns → 3 723 004 ms after truncating sub‑millisecond part."), Arguments.of(LocalTime.of(23, 59, 59, 999_999_999), 86_399_999L, "Maximum time of the day (23:59:59.999999999) yields 86 399 999 ms (nanoseconds truncated to ms)."));
    }

    private static Stream<Arguments> provideRoundingCases() {
        return Stream.of(Arguments.of(LocalTime.of(0, 0, 0, 999_999), 0L, "Nanoseconds less than one millisecond (999 999 ns) are truncated, yielding 0 ms."), Arguments.of(LocalTime.of(0, 0, 0, 1_000_000), 1L, "Exactly one millisecond (1 000 000 ns) converts to 1 ms."), Arguments.of(LocalTime.of(0, 0, 0, 1_500_000), 1L, "1.5 ms (1 500 000 ns) is truncated to 1 ms."), Arguments.of(LocalTime.of(0, 0, 0, 999_999_999), 999L, "Maximum sub‑second nanoseconds (999 999 999 ns) become 999 ms after truncation."), Arguments.of(LocalTime.of(12, 34, 56, 789_000_000), 45_296_789L, "Mixed hour/minute/second with exact‑millisecond nanoseconds; total = 45 296 789 ms."));
    }

    private static Stream<Arguments> provideInvalidInputCases() {
        return Stream.of(Arguments.of(null, NullPointerException.class, "Passing a null `from` argument should result in a NullPointerException."), Arguments.of("2023-01-01", ClassCastException.class, "A non‑LocalTime object (String) causes a ClassCastException during the cast."), Arguments.of(LocalDate.now(), ClassCastException.class, "An object of a different temporal type (LocalDate) also triggers a ClassCastException."));
    }

    @Test
    void toLong_midnight_returnsZero() {
        // given
        LocalTime midnight = LocalTime.MIDNIGHT;
        // when
        long result = LocalTimeConversions.toLong(midnight, converter);
        // then
        assertEquals(0L, result, "Midnight should be converted to 0 milliseconds");
    }

    @Test
    void toLong_specificTime_returnsCorrectMilliseconds() {
        // given
        // 12:34:56.789 (nanoseconds part = 789,000,000)
        LocalTime time = LocalTime.of(12, 34, 56, 789_000_000);
        long expected = time.toNanoOfDay() / 1_000_000L;
        // when
        long result = LocalTimeConversions.toLong(time, converter);
        // then
        assertEquals(expected, result, "The conversion should return the number of milliseconds since start of day");
    }

    @Test
    void toLong_nullInput_throwsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toLong(nullObj, converter), "Passing null should result in a NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Group 1 – Valid LocalTime to milliseconds
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideValidLocalTimeCases")
    void toLong_validLocalTime_returnsExpectedMilliseconds(LocalTime input, long expected, String description) {
        // when
        long result = LocalTimeConversions.toLong(input, null);
        // then
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Group 2 – Rounding and sub‑millisecond truncation
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideRoundingCases")
    void toLong_roundingTruncation_returnsExpectedMilliseconds(LocalTime input, long expected, String description) {
        long result = LocalTimeConversions.toLong(input, null);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Group 3 – Invalid inputs – exception handling
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideInvalidInputCases")
    void toLong_invalidInputs_throwsExpectedException(Object input, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> LocalTimeConversions.toLong(input, null), description);
    }

    /* --------------------------------------------------------------
     *  Group 4 – Converter argument ignored
     * -------------------------------------------------------------- */
    @Test
    void toLong_converterArgumentIgnored_nonNullConverterNotUsed() {
        // Create a mock Converter that throws if its convert method is ever called
        Converter explodingConverter = mock(Converter.class);
        doAnswer(invocation -> {
            throw new RuntimeException("Converter should not be invoked");
        }).when(explodingConverter).convert(any(), any());
        // given
        LocalTime noon = LocalTime.NOON;
        long expected = 43_200_000L;
        // when
        long result = LocalTimeConversions.toLong(noon, explodingConverter);
        // then
        assertEquals(expected, result, "Even when a non‑null Converter that would throw if used is supplied, " + "the method ignores it and correctly returns 43 200 000 ms.");
    }
}
