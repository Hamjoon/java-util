package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.format.DateTimeFormatter;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toString_Test {

    /**
     * A mocked Converter – the implementation of {@code toString} does not use it,
     *  but the method signature requires a non‑null argument.
     */
    @Mock
    private Converter mockConverter;

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test to avoid cross‑test interference.
        // MockitoExtension already resets mocks, but an explicit reset makes intent clear.
        org.mockito.Mockito.reset(mockConverter);
    }

    /**
     * Provider for the valid conversion test cases.
     */
    private static Stream<Arguments> validZonedDateTimeProvider() {
        // Helper to create a dummy non‑null Converter (ignored by the method)
        Converter dummyConverter = new Converter(new ConverterOptions() {
        });
        return Stream.of(// ---- Valid ZonedDateTime conversion (region zone) ----
        Arguments.of("Typical ZonedDateTime with region zone (Europe/Paris)", ZonedDateTime.of(2023, 8, 15, 13, 45, 30, 0, ZoneId.of("Europe/Paris")), null, ZonedDateTime.of(2023, 8, 15, 13, 45, 30, 0, ZoneId.of("Europe/Paris")).format(DateTimeFormatter.ISO_DATE_TIME)), Arguments.of("ZonedDateTime created from an Instant (UTC) – trailing 'Z'", ZonedDateTime.ofInstant(Instant.parse("2022-01-01T00:00:00Z"), ZoneOffset.UTC), null, ZonedDateTime.ofInstant(Instant.parse("2022-01-01T00:00:00Z"), ZoneOffset.UTC).format(DateTimeFormatter.ISO_DATE_TIME)), Arguments.of("Nanosecond precision preserved (America/New_York)", ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 999_999_999, ZoneId.of("America/New_York")), null, ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 999_999_999, ZoneId.of("America/New_York")).format(DateTimeFormatter.ISO_DATE_TIME)), // ---- Boundary year values ----
        Arguments.of("Maximum supported year (positive) in UTC", ZonedDateTime.of(999_999_999, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC), null, ZonedDateTime.of(999_999_999, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC).format(DateTimeFormatter.ISO_DATE_TIME)), Arguments.of("Minimum supported year (negative) in UTC", ZonedDateTime.of(-999_999_999, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), null, ZonedDateTime.of(-999_999_999, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC).format(DateTimeFormatter.ISO_DATE_TIME)), // ---- ZoneOffset‑only identifiers ----
        Arguments.of("Pure offset +05:30 (no region)", ZonedDateTime.of(2022, 5, 10, 12, 0, 0, 0, ZoneOffset.ofHoursMinutes(5, 30)), null, ZonedDateTime.of(2022, 5, 10, 12, 0, 0, 0, ZoneOffset.ofHoursMinutes(5, 30)).format(DateTimeFormatter.ISO_DATE_TIME)), Arguments.of("Pure offset +09:00 with fractional seconds", ZonedDateTime.of(2022, 5, 10, 12, 0, 0, 123_000_000, ZoneOffset.ofHours(9)), null, ZonedDateTime.of(2022, 5, 10, 12, 0, 0, 123_000_000, ZoneOffset.ofHours(9)).format(DateTimeFormatter.ISO_DATE_TIME)), // ---- Daylight‑Saving‑Time transitions (Europe/Paris) ----
        Arguments.of("Before DST jump – offset +01:00", ZonedDateTime.of(2023, 3, 26, 1, 30, 0, 0, ZoneId.of("Europe/Paris")), null, ZonedDateTime.of(2023, 3, 26, 1, 30, 0, 0, ZoneId.of("Europe/Paris")).format(DateTimeFormatter.ISO_DATE_TIME)), Arguments.of("After DST jump – offset +02:00", ZonedDateTime.of(2023, 3, 26, 3, 30, 0, 0, ZoneId.of("Europe/Paris")), null, ZonedDateTime.of(2023, 3, 26, 3, 30, 0, 0, ZoneId.of("Europe/Paris")).format(DateTimeFormatter.ISO_DATE_TIME)), // ---- Zero nanosecond precision with region zone ----
        Arguments.of("Zero nanoseconds, region zone America/New_York", ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneId.of("America/New_York")), null, ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneId.of("America/New_York")).format(DateTimeFormatter.ISO_DATE_TIME)), // ---- Non‑null Converter argument (ignored) ----
        Arguments.of("Non‑null Converter instance is ignored", ZonedDateTime.of(2022, 5, 10, 12, 0, 0, 0, ZoneOffset.ofHoursMinutes(5, 30)), dummyConverter, ZonedDateTime.of(2022, 5, 10, 12, 0, 0, 0, ZoneOffset.ofHoursMinutes(5, 30)).format(DateTimeFormatter.ISO_DATE_TIME)));
    }

    /**
     * Provider for non‑ZonedDateTime inputs.
     */
    private static Stream<Arguments> invalidFromProvider() {
        return Stream.of(Arguments.of("String input", "2023-01-01T00:00:00Z"), Arguments.of("Plain Object instance", new Object()), Arguments.of("Integer input", 42));
    }

    @Test
    void toString_formatsZonedDateTimeUsingIsoDateTime() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(// year
        2023, // month
        5, // day
        10, // hour
        15, // minute
        30, // second
        45, // nanosecond
        123_456_789, ZoneId.of("UTC"));
        String expected = zdt.format(DateTimeFormatter.ISO_DATE_TIME);
        // WHEN
        String actual = ZonedDateTimeConversions.toString(zdt, mockConverter);
        // THEN
        assertEquals(expected, actual, "The string representation should match ISO_DATE_TIME formatting.");
    }

    @Test
    void toString_preservesZoneOffsetInOutput() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneId.of("America/New_York"));
        String expected = zdt.format(DateTimeFormatter.ISO_DATE_TIME);
        // WHEN
        String actual = ZonedDateTimeConversions.toString(zdt, mockConverter);
        // THEN
        assertEquals(expected, actual, "The formatted string must include the correct zone offset.");
    }

    @Test
    void toString_throwsClassCastExceptionWhenObjectIsNotZonedDateTime() {
        // GIVEN
        Object notZdt = "I am not a ZonedDateTime";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toString(notZdt, mockConverter), "A non‑ZonedDateTime argument should result in a ClassCastException.");
    }

    @Test
    void toString_throwsNullPointerExceptionWhenFromIsNull() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toString(nullObj, mockConverter), "Passing null as the source object should throw NullPointerException.");
    }

    /**
     * Valid conversions – covers typical values, boundary years, pure offsets,
     * DST transitions and zero‑nanosecond cases.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validZonedDateTimeProvider")
    void toString_validConversions(String description, ZonedDateTime from, Converter converter, String expected) {
        // WHEN
        String actual = ZonedDateTimeConversions.toString(from, converter);
        // THEN
        assertEquals(expected, actual, description);
    }

    /**
     * Tests that a {@code null} source object results in a {@link NullPointerException}.
     */
    @Test
    void toString_nullFrom_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toString(null, null), "Passing null as the source object should throw NullPointerException.");
    }

    /**
     * Tests that objects which are not {@link ZonedDateTime} cause a {@link ClassCastException}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidFromProvider")
    void toString_invalidFrom_throwsClassCastException(String description, Object invalidFrom) {
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toString(invalidFrom, mockConverter), description);
    }
}
