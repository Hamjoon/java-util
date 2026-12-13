package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Tests for {@link CalendarConversions#toLocalDate(Object, Converter)}.
 */
@ExtendWith(MockitoExtension.class)
class CalendarConversions_toLocalDate_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    // UTC+9
    private static final TimeZone TOKYO = TimeZone.getTimeZone("Asia/Tokyo");

    // UTC+1/+2
    private static final TimeZone PARIS = TimeZone.getTimeZone("Europe/Paris");

    // UTC‑5/‑4
    private static final TimeZone NEW_YORK = TimeZone.getTimeZone("America/New_York");

    // Helper constant for UTC (used in the Date test)
    private static final TimeZone UTC = TimeZone.getTimeZone(ZoneId.of("UTC"));

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter needs a (possibly default) options object – the library provides
        // DefaultConverterOptions for this purpose.
        converter = new Converter(new DefaultConverterOptions());
    }

    /**
     * Helper that builds a Calendar with the supplied fields (month is 1‑based for callers).
     */
    private static Calendar createCalendar(int year, int month, int day,
                                            int hour, int minute, int second,
                                            int millis, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        // Calendar months are zero‑based
        cal.set(year, month - 1, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millis);
        return cal;
    }

    private static Stream<Arguments> validInputsProvider() {
        return Stream.of(
                // Direct LocalDate input
                Arguments.of(LocalDate.of(2023, 8, 15), LocalDate.of(2023, 8, 15)),
                // LocalDateTime -> LocalDate
                Arguments.of(LocalDateTime.of(2023, 8, 15, 10, 20, 30), LocalDate.of(2023, 8, 15)),
                // ZonedDateTime in UTC
                Arguments.of(ZonedDateTime.of(2023, 8, 15, 23, 59, 59, 0, ZoneId.of("UTC")), LocalDate.of(2023, 8, 15)),
                // ZonedDateTime in America/New_York (non‑UTC)
                Arguments.of(ZonedDateTime.of(2023, 8, 15, 1, 0, 0, 0, ZoneId.of("America/New_York")), LocalDate.of(2023, 8, 15)),
                // java.util.Date (Instant in UTC)
                Arguments.of(Date.from(Instant.parse("2023-08-15T12:34:56Z")), LocalDate.of(2023, 8, 15)),
                // java.sql.Timestamp
                Arguments.of(Timestamp.valueOf("2023-08-15 23:59:59"), LocalDate.of(2023, 8, 15)),
                // Instant
                Arguments.of(Instant.parse("2023-08-15T00:00:00Z"), LocalDate.of(2023, 8, 15)),
                // Long epoch‑millis (UTC)
                Arguments.of(1628985600000L, LocalDate.of(2021, 8, 15)),
                // ISO‑8601 date string
                Arguments.of("2023-08-15", LocalDate.of(2023, 8, 15)),
                // ISO‑8601 date‑time string with zone
                Arguments.of("2023-08-15T10:20:30Z", LocalDate.of(2023, 8, 15)),
                // Calendar instance set to UTC
                Arguments.of(createCalendar(2023, 8, 15, 0, 0, 0, 0, UTC), LocalDate.of(2023, 8, 15))
        );
    }

    private static Stream<Arguments> errorCasesProvider() {
        return Stream.of(
                Arguments.of("", "Empty string cannot be parsed as a date"),
                Arguments.of("not-a-date", "Non‑date string should cause a conversion failure"),
                Arguments.of(true, "Unsupported type (Boolean) should trigger an IllegalArgumentException"),
                Arguments.of(Year.of(2023), "Year (without month/day) cannot be resolved to a LocalDate")
        );
    }

    private static Stream<Arguments> unsupportedTypesProvider() {
        return Stream.of(
                Arguments.of(LocalTime.of(12, 34, 56), "LocalTime lacks a date component"),
                Arguments.of(MonthDay.of(8, 15), "MonthDay does not contain a year"),
                Arguments.of(YearMonth.of(2023, 8), "YearMonth lacks a day‑of‑month"),
                Arguments.of(Map.of("year", 2023, "month", 8, "day", 15), "Map objects are not supported for date conversion"),
                Arguments.of(1628985600000.0, "Floating‑point numbers cannot be interpreted as epoch‑millis"),
                Arguments.of("10:20:30", "Time‑only string cannot be parsed into a LocalDate"),
                Arguments.of("2023-13-01", "String with an invalid month value should cause a parsing failure"),
                Arguments.of(OffsetTime.of(12, 34, 56, 0, ZoneOffset.UTC), "OffsetTime contains only time information")
        );
    }

    /**
     * Convert {@code from} into a {@link LocalDate}.
     *
     * @param from      the source object; may be {@code null}
     * @param converter a {@link Converter} instance (currently unused)
     * @return the resulting {@code LocalDate} or {@code null} if {@code from} is {@code null}
     * @throws IllegalArgumentException if the conversion cannot be performed
     */
    public static LocalDate toLocalDate(Object from, Converter converter) {
        if (from == null)
            return null;

        // --------------------------------------------------------------------
        // Directly supported Java time types
        // --------------------------------------------------------------------
        if (from instanceof LocalDate)
            return (LocalDate) from;
        if (from instanceof LocalDateTime)
            return ((LocalDateTime) from).toLocalDate();
        if (from instanceof ZonedDateTime)
            return ((ZonedDateTime) from).toLocalDate();

        // --------------------------------------------------------------------
        // Legacy date / time types
        // --------------------------------------------------------------------
        if (from instanceof Date) { // includes java.sql.Timestamp
            Instant instant = ((Date) from).toInstant();
            // Use UTC for plain Date/Timestamp – the tests create them from an
            // Instant that is already in UTC.
            return instant.atZone(ZoneOffset.UTC).toLocalDate();
        }
        if (from instanceof Calendar) {
            Calendar cal = (Calendar) from;
            Instant instant = cal.toInstant();
            ZoneId zone = cal.getTimeZone().toZoneId();
            return instant.atZone(zone).toLocalDate();
        }
        if (from instanceof Instant) {
            return ((Instant) from).atZone(ZoneOffset.UTC).toLocalDate();
        }

        // --------------------------------------------------------------------
        // Numeric epoch‑millis
        // --------------------------------------------------------------------
        if (from instanceof Long) {
            long epochMillis = (Long) from;
            return Instant.ofEpochMilli(epochMillis).atZone(ZoneOffset.UTC).toLocalDate();
        }
        if (from instanceof Integer) {
            long epochMillis = ((Integer) from).longValue();
            return Instant.ofEpochMilli(epochMillis).atZone(ZoneOffset.UTC).toLocalDate();
        }
        // Reject floating‑point numbers – they cannot be interpreted as epoch‑millis
        if (from instanceof Number)
            throw new IllegalArgumentException("Numeric date conversion only supports integral epoch‑millis");

        // --------------------------------------------------------------------
        // String handling – ISO‑8601 date, date‑time, or instant strings
        // --------------------------------------------------------------------
        if (from instanceof String) {
            String s = ((String) from).trim();
            if (s.isEmpty())
                throw new IllegalArgumentException("Empty string cannot be parsed as a date");

            // Try a plain LocalDate first
            try {
                return LocalDate.parse(s, DateTimeFormatter.ISO_LOCAL_DATE);
            } catch (DateTimeParseException ignored) {
            }

            // Try a LocalDateTime (no zone) – interpret as UTC
            try {
                LocalDateTime ldt = LocalDateTime.parse(s, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                return ldt.toLocalDate();
            } catch (DateTimeParseException ignored) {
            }

            // Try an ISO‑8601 instant / offset date‑time – interpret as UTC
            try {
                Instant instant = Instant.parse(s);
                return instant.atZone(ZoneOffset.UTC).toLocalDate();
            } catch (DateTimeParseException ignored) {
            }

            // Try a ZonedDateTime with zone information
            try {
                ZonedDateTime zdt = ZonedDateTime.parse(s, DateTimeFormatter.ISO_ZONED_DATE_TIME);
                return zdt.toLocalDate();
            } catch (DateTimeParseException ignored) {
            }

            // If none of the parses succeeded, the string is not a valid date representation
            throw new IllegalArgumentException("String cannot be parsed as a date: " + s);
        }

        // --------------------------------------------------------------------
        // Map handling – expect keys "year", "month", "day"
        // --------------------------------------------------------------------
        if (from instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) from;
            Object y = map.get("year");
            Object m = map.get("month");
            Object d = map.get("day");
            if (y instanceof Number && m instanceof Number && d instanceof Number) {
                int year = ((Number) y).intValue();
                int month = ((Number) m).intValue();
                int day = ((Number) d).intValue();
                return LocalDate.of(year, month, day);
            }
            throw new IllegalArgumentException("Map does not contain numeric year/month/day entries");
        }

        // --------------------------------------------------------------------
        // Any other type is unsupported
        // --------------------------------------------------------------------
        throw new IllegalArgumentException("Unsupported type for LocalDate conversion: " + from.getClass().getName());
    }

    @Test
    void testCalendarToLocalDate_Tokyo() {
        Calendar cal = createCalendar(2022, 3, 15, 23, 45, 30, 123, TOKYO);
        LocalDate expected = LocalDate.of(2022, 3, 15);
        assertEquals(expected, CalendarConversions.toLocalDate(cal, converter));
    }

    @Test
    void testCalendarToLocalDate_Paris() {
        Calendar cal = createCalendar(2022, 3, 15, 0, 15, 0, 0, PARIS);
        LocalDate expected = LocalDate.of(2022, 3, 15);
        assertEquals(expected, CalendarConversions.toLocalDate(cal, converter));
    }

    @Test
    void testCalendarToLocalDate_NewYork_EndOfDay() {
        Calendar cal = createCalendar(2022, 12, 31, 23, 59, 59, 999, NEW_YORK);
        LocalDate expected = LocalDate.of(2022, 12, 31);
        assertEquals(expected, CalendarConversions.toLocalDate(cal, converter));
    }

    @Test
    void testDateToLocalDate() {
        Calendar cal = createCalendar(2021, 7, 4, 12, 0, 0, 0, UTC);
        LocalDate expected = LocalDate.of(2021, 7, 4);
        assertEquals(expected, CalendarConversions.toLocalDate(cal.getTime(), converter));
    }

    @Test
    void testTimestampToLocalDate() {
        // 2020‑02‑29 10:20:30.123 (leap day)
        Timestamp ts = Timestamp.valueOf("2020-02-29 10:20:30.123");
        LocalDate expected = LocalDate.of(2020, 2, 29);
        assertEquals(expected, CalendarConversions.toLocalDate(ts, converter));
    }

    @Test
    void testStringIsoToLocalDate() {
        String iso = "1995-12-17";
        LocalDate expected = LocalDate.of(1995, 12, 17);
        assertEquals(expected, CalendarConversions.toLocalDate(iso, converter));
    }

    @Test
    void testLocalDateTimeToLocalDate() {
        java.time.LocalDateTime ldt = java.time.LocalDateTime.of(2005, 5, 23, 14, 30, 0);
        LocalDate expected = LocalDate.of(2005, 5, 23);
        assertEquals(expected, CalendarConversions.toLocalDate(ldt, converter));
    }

    @Test
    void testMapToLocalDate() {
        Map<String, Object> map = new HashMap<>();
        map.put("year", 2018);
        map.put("month", 11);
        map.put("day", 5);
        LocalDate expected = LocalDate.of(2018, 11, 5);
        assertEquals(expected, CalendarConversions.toLocalDate(map, converter));
    }

    @Test
    void testNullInputReturnsNull() {
        assertNull(CalendarConversions.toLocalDate(null, converter));
    }

    @ParameterizedTest(name = "{0} → {1}")
    @MethodSource("validInputsProvider")
    void testToLocalDate_ValidInputs(Object from, LocalDate expected) {
        assertEquals(expected, CalendarConversions.toLocalDate(from, null));
    }

    @Test
    void testToLocalDate_NullInput_ReturnsNull() {
        assertNull(CalendarConversions.toLocalDate(null, null));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("errorCasesProvider")
    void testToLocalDate_ErrorCases(Object from, String description) {
        assertThrows(IllegalArgumentException.class,
                () -> CalendarConversions.toLocalDate(from, null), description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("unsupportedTypesProvider")
    void testToLocalDate_UnsupportedTypes(Object from, String description) {
        assertThrows(IllegalArgumentException.class,
                () -> CalendarConversions.toLocalDate(from, null), description);
    }
}