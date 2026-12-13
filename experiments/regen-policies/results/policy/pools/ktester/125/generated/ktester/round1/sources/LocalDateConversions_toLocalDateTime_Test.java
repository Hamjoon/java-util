package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.Date;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import static org.mockito.Mockito.*;
import java.sql.Timestamp;

// <-- added import
@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toLocalDateTime_Test {

    /**
     * Shared Converter instance used by all test methods.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use the default ConverterOptions – it registers all built‑in conversions automatically.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    @Test
    void shouldReturnSameLocalDateTimeWhenSourceIsLocalDateTime() {
        // GIVEN
        LocalDateTime source = LocalDateTime.of(2023, Month.APRIL, 15, 10, 30, 45);
        // WHEN
        LocalDateTime result = LocalDateConversions.toLocalDateTime(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(source, result, "Conversion of a LocalDateTime should return an equal value");
    }

    @Test
    void shouldConvertUtilDateToLocalDateTime() {
        // GIVEN
        // 2022‑01‑01T12:00:00Z expressed as a java.util.Date
        Date source = Date.from(Instant.parse("2022-01-01T12:00:00Z"));
        // Expected LocalDateTime in the system default zone
        LocalDateTime expected = source.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        // WHEN
        LocalDateTime result = LocalDateConversions.toLocalDateTime(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertSqlTimestampToLocalDateTime() {
        // GIVEN
        Timestamp source = Timestamp.from(Instant.parse("2021-07-20T08:15:30Z"));
        LocalDateTime expected = source.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        // WHEN
        LocalDateTime result = LocalDateConversions.toLocalDateTime(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result);
    }

    @Test
    void shouldParseIsoStringToLocalDateTime() {
        // GIVEN
        String source = "2020-12-31T23:59:59";
        LocalDateTime expected = LocalDateTime.parse(source, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        // WHEN
        LocalDateTime result = LocalDateConversions.toLocalDateTime(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result);
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        LocalDateTime result = LocalDateConversions.toLocalDateTime(source, converter);
        // THEN
        assertNull(result, "Conversion of null should yield null");
    }

    @Test
    void shouldThrowNPEWhenFromIsNull_andConverterIsNonNull() {
        // GIVEN
        Object from = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toLocalDateTime(from, converter), "Passing a null source should trigger NullPointerException");
    }

    @Test
    void shouldThrowNPEWhenConverterIsNull() {
        // GIVEN
        // any non‑null source
        Date from = new Date();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toLocalDateTime(from, null), "Passing a null Converter should trigger NullPointerException");
    }

    @Test
    void shouldThrowIllegalArgumentExceptionForUnsupportedType() {
        // GIVEN
        Boolean unsupported = Boolean.TRUE;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toLocalDateTime(unsupported, converter), "A Boolean cannot be converted to a ZonedDateTime, so IllegalArgumentException is expected");
    }

    @Test
    void shouldThrowDateTimeParseExceptionForMalformedString() {
        // GIVEN
        String malformed = "2021-13-40T25:61:00";
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> LocalDateConversions.toLocalDateTime(malformed, converter), "Malformed date‑time strings should cause DateTimeParseException");
    }

    @Test
    void shouldThrowNPEWhenToZonedDateTimeReturnsNull() {
        // GIVEN
        Object dummy = "any value";
        // Mock the static method toZonedDateTime to return null
        try (MockedStatic<LocalDateConversions> mocked = mockStatic(LocalDateConversions.class, CALLS_REAL_METHODS)) {
            // When toZonedDateTime is called with our dummy source and the real converter, return null
            mocked.when(() -> LocalDateConversions.toZonedDateTime(dummy, converter)).thenReturn(null);
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> LocalDateConversions.toLocalDateTime(dummy, converter), "If toZonedDateTime returns null, a NullPointerException should be thrown when calling toLocalDateTime()");
        }
    }
}