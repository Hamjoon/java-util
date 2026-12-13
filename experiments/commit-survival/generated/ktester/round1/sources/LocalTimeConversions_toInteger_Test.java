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
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toInteger_Test {

    @Mock
    private Converter // Converter is not used by the method, but required by the signature.
    mockConverter;

    /**
     * Provides a stream of normal (non‑exceptional) test data:
     * each argument consists of a {@link LocalTime} instance and the expected integer
     * milliseconds result.
     */
    private static Stream<Arguments> provideNormalCases() {
        return Stream.of(// Midnight – already covered but kept for completeness
        Arguments.of(LocalTime.of(0, 0, 0, 0), 0, "Midnight (00:00:00.000000000)"), // Typical time with nanoseconds
        Arguments.of(LocalTime.of(13, 45, 30, 123_456_789), 49_530_312, "13:45:30.123456789 → 49 530 312 ms"), // Just under one millisecond – 0 ms
        Arguments.of(LocalTime.of(23, 59, 59, 999_999_999), 86_399_999, "23:59:59.999999999 → 86 399 999 ms"), // Exactly one nanosecond – 0 ms
        Arguments.of(LocalTime.of(0, 0, 0, 1), 0, "00:00:00.000000001 → 0 ms"), // Just over one nanosecond – still 0 ms
        Arguments.of(LocalTime.of(0, 0, 0, 999_999), 0, "00:00:00.000999999 → 0 ms"), // Exactly one millisecond – 1 ms
        Arguments.of(LocalTime.of(0, 0, 0, 1_000_000), 1, "00:00:00.001000000 → 1 ms"), // Just under two milliseconds – 1 ms
        Arguments.of(LocalTime.of(0, 0, 0, 1_999_999), 1, "00:00:00.001999999 → 1 ms"), // Exactly two milliseconds – 2 ms
        Arguments.of(LocalTime.of(0, 0, 0, 2_000_000), 2, "00:00:00.002000000 → 2 ms"), // Afternoon time without nanoseconds
        Arguments.of(LocalTime.of(15, 30, 45, 0), 55_845_000, "15:30:45.000 → 55 845 000 ms"), // One second before midnight, no nanoseconds
        Arguments.of(LocalTime.of(23, 59, 59, 0), 86_399_000, "23:59:59.000 → 86 399 000 ms"), // Maximum positive int‑range nanoseconds (~2.147 s) → 2 147 ms
        Arguments.of(LocalTime.of(0, 0, 0, 2_147_483_647), 2_147, "00:00:00.002147483647 → 2 147 ms"));
    }

    @Test
    void toInteger_midnightReturnsZero() {
        // given
        LocalTime midnight = LocalTime.MIDNIGHT;
        // when
        int result = LocalTimeConversions.toInteger(midnight, mockConverter);
        // then
        assertEquals(0, result, "Midnight should convert to 0 milliseconds");
    }

    @Test
    void toInteger_variousTimesReturnCorrectMilliseconds() {
        // given
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);
        int expected = (int) (time.toNanoOfDay() / 1_000_000L);
        // when
        int result = LocalTimeConversions.toInteger(time, mockConverter);
        // then
        assertEquals(expected, result, "Conversion should match the number of milliseconds since start of day");
    }

    @Test
    void toInteger_nonLocalTimeThrowsClassCastException() {
        // given
        Object notALocalTime = "2023-01-01T12:00:00";
        // when / then
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toInteger(notALocalTime, mockConverter), "Passing a non‑LocalTime object should result in ClassCastException");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideNormalCases")
    void toInteger_variousNormalCases(LocalTime from, int expected, String description) {
        // when
        int result = LocalTimeConversions.toInteger(from, mockConverter);
        // then
        assertEquals(expected, result, () -> "Failed for case: " + description);
    }

    /**
     * Tests that a {@code null} {@code from} argument results in a {@link NullPointerException}
     * because the method attempts to cast it to {@link LocalTime}.
     */
    @Test
    void toInteger_nullFromThrowsNullPointerException() {
        // given
        Object nullFrom = null;
        // when / then
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toInteger(nullFrom, mockConverter), "Null `from` argument should cause NullPointerException");
    }

    /**
     * Tests that passing a non‑{@link LocalTime} object (e.g., a {@link String})
     * results in a {@link ClassCastException}.
     */
    @Test
    void toInteger_stringFromThrowsClassCastException() {
        // given
        Object stringFrom = "12:34:56";
        // when / then
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toInteger(stringFrom, mockConverter), "Passing a String should cause ClassCastException");
    }

    /**
     * Verifies that providing a real (non‑mock) {@link Converter} does not influence
     * the conversion result.
     */
//     @Test
//     void toInteger_withRealConverterDoesNotAffectResult() {
//         // given
//         LocalTime midnight = LocalTime.ofSecondOfDay(0);
//         // Use the no‑arg constructor which supplies default options.
//         Converter realConverter = new Converter();
//         // when
//         int result = LocalTimeConversions.toInteger(midnight, realConverter);
//         // then
//         assertEquals(0, result, "Midnight should still convert to 0 ms with a real Converter");
//     }
}