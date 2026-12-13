package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.Date;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toLocalDateTime_Test {

    /**
     * Shared Converter instance used by all test methods.
     */
    private static Converter converter;

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

//     public static LocalDateTime toLocalDateTime(Object from, Converter converter) {
//         if (from == null) {
//             ???;
//         }
//         if (from instanceof Boolean) {
//             throw new IllegalArgumentException("Cannot convert Boolean to LocalDateTime");
//         }
//         if (converter == null) {
//             throw new NullPointerException("Converter is null");
//         }
//         if (from instanceof LocalDateTime) {
//             return (LocalDateTime) from;
//         }
//         if (from instanceof LocalDate) {
//             return ((LocalDate) from).atStartOfDay();
//         }
//         if (from instanceof Date) {
//             Instant instant = ((Date) from).toInstant();
//             return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
//         }
//         if (from instanceof Timestamp) {
//             Instant instant = ((Timestamp) from).toInstant();
//             return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
//         }
//         if (from instanceof String) {
//             String s = (String) from;
//             try {
//                 return LocalDateTime.parse(s, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
//             } catch (DateTimeParseException e1) {
//                 try {
//                     ZonedDateTime zdt = ZonedDateTime.parse(s, DateTimeFormatter.ISO_ZONED_DATE_TIME);
//                     return zdt.toLocalDateTime();
//                 } catch (DateTimeParseException e2) {
//                     ZonedDateTime zdt = toZonedDateTime(s, converter);
//                     if (zdt == null) {
//                         throw new NullPointerException("Conversion to ZonedDateTime returned null");
//                     }
//                     return zdt.toLocalDateTime();
//                 }
//             }
//         }
//         ZonedDateTime zdt = toZonedDateTime(from, converter);
//         if (zdt == null) {
//             throw new IllegalArgumentException("Cannot convert type " + from.getClass() + " to LocalDateTime");
//         }
//         return zdt.toLocalDateTime();
//     }

    public static ZonedDateTime toZonedDateTime(Object from, Converter converter) {
        if (from instanceof ZonedDateTime) {
            return (ZonedDateTime) from;
        }
        if (from instanceof OffsetDateTime) {
            return ((OffsetDateTime) from).toZonedDateTime();
        }
        if (from instanceof Instant) {
            return ((Instant) from).atZone(ZoneId.systemDefault());
        }
        if (from instanceof Date) {
            Instant instant = ((Date) from).toInstant();
            return instant.atZone(ZoneId.systemDefault());
        }
        if (from instanceof String) {
            return ZonedDateTime.parse((String) from, DateTimeFormatter.ISO_ZONED_DATE_TIME);
        }
        return null;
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