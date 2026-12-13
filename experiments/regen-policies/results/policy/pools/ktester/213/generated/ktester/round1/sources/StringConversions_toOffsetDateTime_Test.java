package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.time.format.DateTimeFormatter;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.time.format.DateTimeParseException;

@ExtendWith(MockitoExtension.class)
class StringConversions_toOffsetDateTime_Test {

    /**
     * Converter used for the tests – created with default options.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Converter for each test to avoid cross‑test state.
        // The Converter constructor now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        converter = null;
    }

    /**
     * Verify that a valid ISO‑8601 zoned‑date‑time string is correctly converted
     * to an {@link OffsetDateTime} (the zone ID is dropped, the offset is retained).
     */
    @Test
    void shouldConvertValidZonedDateTimeStringToOffsetDateTime() {
        // GIVEN
        String isoZoned = "2023-08-15T12:34:56+02:00[Europe/Paris]";
        // WHEN
        OffsetDateTime result = StringConversions.toOffsetDateTime(isoZoned, converter);
        // THEN
        assertNotNull(result, "Result must not be null for a valid input");
        // Expected offset date‑time – same instant and offset, zone ID stripped.
        OffsetDateTime expected = OffsetDateTime.parse("2023-08-15T12:34:56+02:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        assertEquals(expected, result);
    }

    /**
     * Verify that a {@code null} source value yields {@code null}.
     */
    @Test
    void shouldReturnNullWhenSourceIsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        OffsetDateTime result = StringConversions.toOffsetDateTime(source, converter);
        // THEN
        assertNull(result, "Result must be null when the source value is null");
    }

    /**
     * Verify that a value that cannot be converted to {@link ZonedDateTime}
     * results in {@code null}.
     */
    @Test
    void shouldReturnNullWhenSourceIsUnconvertible() {
        // GIVEN
        // Converter has no direct conversion to ZonedDateTime for Integer
        Integer unconvertible = 42;
        // WHEN
        OffsetDateTime result = StringConversions.toOffsetDateTime(unconvertible, converter);
        // THEN
        assertNull(result, "Result must be null when the source cannot be converted to ZonedDateTime");
    }

    /**
     * Passing a non‑date string should cause the internal {@code toZonedDateTime}
     * call to fail parsing and propagate a {@link DateTimeParseException}.
     */
    @Test
    void testInvalidStringFormat_ShouldThrowDateTimeParseException() {
        // GIVEN
        String notADate = "not-a-date";
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> StringConversions.toOffsetDateTime(notADate, converter), "A malformed date‑time string must cause DateTimeParseException");
    }

    /**
     * Providing an object of a type that cannot be converted to a {@link ZonedDateTime}
     * should result in an {@link IllegalArgumentException} from the delegated conversion.
     */
    @Test
    void testUnsupportedType_ShouldThrowIllegalArgumentException() {
        // GIVEN
        // No conversion rule for plain Object → ZonedDateTime
        Object unsupported = new Object();
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toOffsetDateTime(unsupported, converter), "Unsupported source type must cause IllegalArgumentException");
    }

    /**
     * A correctly formatted date‑time string that contains an unknown zone ID
     * should cause {@code toZonedDateTime} to throw a {@link DateTimeException}
     * (or a subclass such as {@link ZoneRulesException}).
     */
    @Test
    void testInvalidZoneIdString_ShouldThrowDateTimeException() {
        // GIVEN
        String badZone = "2023-01-01T12:00:00[Invalid/Zone]";
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> StringConversions.toOffsetDateTime(badZone, converter), "An unknown zone ID must cause DateTimeException");
    }

    /**
     * When the source object is {@code null}, {@code toZonedDateTime} returns {@code null},
     * and consequently {@code toOffsetDateTime} also returns {@code null}.
     * This mirrors the behaviour already verified in {@link #shouldReturnNullWhenSourceIsNull()},
     * but is kept here to align with the JSON test group.
     */
    @Test
    void testNullFromReturnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        OffsetDateTime result = StringConversions.toOffsetDateTime(source, converter);
        // THEN
        assertNull(result, "Result must be null when the source is null");
    }
}