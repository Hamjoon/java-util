package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toOffsetTime_Test {

    /**
     * The Converter is not used by the method under test, but it must be supplied.
     */
    @Mock
    private Converter converter;

    /**
     * The Converter is not used by the method under test, but it must be supplied.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(Arguments.of("Converts a fully populated OffsetDateTime to an OffsetTime preserving hour, minute, second, nano and zone offset.", OffsetDateTime.of(2023, 5, 15, 10, 30, 45, 123_000_000, ZoneOffset.ofHoursMinutes(2, 30)), OffsetTime.of(10, 30, 45, 123_000_000, ZoneOffset.ofHoursMinutes(2, 30))), Arguments.of("Converts the epoch Instant wrapped in an OffsetDateTime (UTC) to an OffsetTime representing 00:00 UTC.", OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC), OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC)), Arguments.of("Ensures that the method works with the current time and a negative offset.", OffsetDateTime.now(ZoneOffset.ofHours(-5)), // Expected is derived from the source instance itself.
        // We compute it lazily inside the test to avoid time‑drift issues.
        // placeholder – will be replaced in the test body
        null)).map(arg -> {
            // Replace the placeholder for the "now" case with the actual expected value.
            Object[] array = arg.get();
            if (array[2] == null) {
                OffsetDateTime odt = (OffsetDateTime) array[1];
                array[2] = odt.toOffsetTime();
            }
            return Arguments.of(array);
        });
    }

    private static Stream<Arguments> nullAndTypeSafetyProvider() {
        return Stream.of(Arguments.of("Passing a null reference as the source object should result in a NullPointerException because the method casts directly to OffsetDateTime.", null, NullPointerException.class), Arguments.of("Providing an object that is not an OffsetDateTime (e.g., LocalDateTime) must cause a ClassCastException due to the unchecked cast.", LocalDateTime.of(2023, 5, 15, 10, 30, 45), ClassCastException.class));
    }

    private static Stream<Arguments> edgeOffsetsProvider() {
        return Stream.of(Arguments.of("Maximum allowed ZoneOffset (+18:00) should be preserved in the resulting OffsetTime.", OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.MAX), OffsetTime.of(23, 59, 59, 0, ZoneOffset.MAX)), Arguments.of("Minimum allowed ZoneOffset (‑18:00) should be preserved in the resulting OffsetTime.", OffsetDateTime.of(2022, 1, 1, 0, 0, 0, 0, ZoneOffset.MIN), OffsetTime.of(0, 0, 0, 0, ZoneOffset.MIN)), Arguments.of("A non‑standard offset with both hour and minute components (+05:45) must be retained.", OffsetDateTime.of(2023, 3, 10, 12, 15, 30, 0, ZoneOffset.ofHoursMinutes(5, 45)), OffsetTime.of(12, 15, 30, 0, ZoneOffset.ofHoursMinutes(5, 45))));
    }

    private static Stream<Arguments> nanosecondPrecisionProvider() {
        return Stream.of(Arguments.of("The method must keep the full nanosecond resolution (max 999,999,999) when converting.", OffsetDateTime.of(2021, 1, 1, 12, 0, 0, 999_999_999, ZoneOffset.UTC), OffsetTime.of(12, 0, 0, 999_999_999, ZoneOffset.UTC)), Arguments.of("Zero nanoseconds should be represented exactly in the resulting OffsetTime.", OffsetDateTime.of(2021, 1, 1, 12, 0, 0, 0, ZoneOffset.UTC), OffsetTime.of(12, 0, 0, 0, ZoneOffset.UTC)));
    }

    @Test
    void testToOffsetTimeReturnsCorrectOffsetTime() {
        // GIVEN
        OffsetDateTime offsetDateTime = OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 123_456_789, ZoneOffset.ofHours(2));
        OffsetTime expected = offsetDateTime.toOffsetTime();
        // WHEN
        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(offsetDateTime, mockConverter);
        // THEN
        assertEquals(expected, actual, "The converted OffsetTime should match the source OffsetDateTime's offset time.");
    }

    @Test
    void testToOffsetTimeNullSourceThrowsNullPointerException() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toOffsetTime(nullSource, mockConverter), "Passing a null source should result in a NullPointerException.");
    }

    @Test
    void testToOffsetTimeInvalidSourceThrowsClassCastException() {
        // GIVEN
        Object notAnOffsetDateTime = "I am not an OffsetDateTime";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toOffsetTime(notAnOffsetDateTime, mockConverter), "Passing a non‑OffsetDateTime source should result in a ClassCastException.");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validConversionsProvider")
    void testValidConversions(String description, OffsetDateTime from, OffsetTime expected) {
        // Converter argument is deliberately set to null to verify that it is ignored.
        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(from, null);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullAndTypeSafetyProvider")
    void testNullAndTypeSafety(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toOffsetTime(from, null), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("edgeOffsetsProvider")
    void testEdgeOffsets(String description, OffsetDateTime from, OffsetTime expected) {
        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(from, null);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nanosecondPrecisionProvider")
    void testNanosecondPrecision(String description, OffsetDateTime from, OffsetTime expected) {
        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(from, null);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @Test
    void testConverterArgumentIgnored() {
        // GIVEN
        OffsetDateTime from = OffsetDateTime.of(2024, 7, 20, 8, 45, 15, 250_000_000, ZoneOffset.ofHours(-3));
        OffsetTime expected = OffsetTime.of(8, 45, 15, 250_000_000, ZoneOffset.ofHours(-3));
        // A dummy Converter implementation – we use a Mockito mock to avoid needing the real class.
        Converter dummyConverter = mock(Converter.class);
        // WHEN
        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(from, dummyConverter);
        // THEN
        assertEquals(expected, actual, "Even when a non‑null Converter instance is supplied, the method should ignore it and still return the correct OffsetTime.");
    }

    // -----------------------------------------------------------------
    @Test
    void testLeapDayHandling() {
        // GIVEN
        OffsetDateTime from = OffsetDateTime.of(2020, 2, 29, 6, 30, 15, 250_000_000, ZoneOffset.ofHours(1));
        OffsetTime expected = OffsetTime.of(6, 30, 15, 250_000_000, ZoneOffset.ofHours(1));
        // WHEN
        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(from, null);
        // THEN
        assertEquals(expected, actual, "A date that exists only in a leap year (Feb 29) should not affect the time component conversion.");
    }
}
