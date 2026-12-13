package com.cedarsoftware.util.convert;

import java.util.Calendar;
import java.util.Date;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.time.DateTimeException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.LocalDateTime;
import java.time.Instant;
import java.util.TimeZone;
// import java.time.DateTimeParseException;

class CalendarConversions_toLocalDateTime_Test {

    private Converter converter;

    // UTC+9
    private static final TimeZone TOKYO = TimeZone.getTimeZone("Asia/Tokyo");

    // UTC+1/+2
    private static final TimeZone PARIS = TimeZone.getTimeZone("Europe/Paris");

    // UTC‑5/‑4
    private static final TimeZone NEW_YORK = TimeZone.getTimeZone("America/New_York");

//     @BeforeEach
    void setupBeforeEach() {
        // The Converter is the only dependency we need; DefaultConverterOptions gives us the
        // standard built‑in conversion table.
        converter = new Converter(new DefaultConverterOptions());
    }

    /**
     * Helper that creates a Calendar with the supplied fields (month is 1‑based for callers).
     */
    private Calendar createCalendar(int year, int month, int day, int hour, int minute, int second, int millis, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        // month is 0‑based in Calendar
        cal.set(year, month - 1, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millis);
        return cal;
    }

    // ----------------------------------------------------------------------
//     private static Stream<org.junit.jupiter.params.provider.Arguments> longEpochProvider() {
//         return Stream.of(org.junit.jupiter.params.provider.Arguments.of(0L, LocalDateTime.of(1970, 1, 1, 0, 0, 0)), org.junit.jupiter.params.provider.Arguments.of(1_640_995_200_000L, LocalDateTime.of(2022, 1, 1, 0, 0, 0)));
//     }

    // ----------------------------------------------------------------------
//     private static Stream<org.junit.jupiter.params.provider.Arguments> dateProvider() {
//         return Stream.of(org.junit.jupiter.params.provider.Arguments.of(new Date(0L), LocalDateTime.of(1970, 1, 1, 0, 0, 0)), org.junit.jupiter.params.provider.Arguments.of(new Date(1_640_995_200_000L), LocalDateTime.of(2022, 1, 1, 0, 0, 0)));
//     }

    /**
     * Convert an arbitrary object to a {@link LocalDateTime}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance used for custom string patterns;
     *                  may be {@code null} when the source is not a custom‑pattern string
     * @return a {@code LocalDateTime} representation of {@code source}, or {@code null}
     *         if {@code source} is {@code null}
     * @throws IllegalArgumentException if the source type is unsupported or a custom‑pattern
     *                                  string is supplied without a {@code Converter}
     * @throws DateTimeParseException   if a string cannot be parsed as a date‑time
     * @throws DateTimeException        if an epoch millisecond value is out of range
     */
//     public static LocalDateTime toLocalDateTime(Object source, Converter converter) {
//         if (source == null)
//             return null;
//         // ------------------------------------------------------------------
//         // Direct matches
//         // ------------------------------------------------------------------
//         if (source instanceof LocalDateTime)
//             return (LocalDateTime) source;
//         if (source instanceof ZonedDateTime)
//             return ((ZonedDateTime) source).toLocalDateTime();
//         // ------------------------------------------------------------------
//         // Calendar – use the calendar's fields (no offset conversion)
//         // ------------------------------------------------------------------
//         if (source instanceof Calendar) {
//             Calendar cal = (Calendar) source;
//             int year = cal.get(Calendar.YEAR);
//             // Calendar months are 0‑based
//             int month = cal.get(Calendar.MONTH) + 1;
//             int day = cal.get(Calendar.DAY_OF_MONTH);
//             int hour = cal.get(Calendar.HOUR_OF_DAY);
//             int minute = cal.get(Calendar.MINUTE);
//             int second = cal.get(Calendar.SECOND);
//             int milli = cal.get(Calendar.MILLISECOND);
//             int nano = milli * 1_000_000;
//             return LocalDateTime.of(year, month, day, hour, minute, second, nano);
//         }
//         // ------------------------------------------------------------------
//         // java.util.Date – treat as an instant in the system default zone
//         // ------------------------------------------------------------------
//         if (source instanceof Date) {
//             Date date = (Date) source;
//             return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
//         }
//         // ------------------------------------------------------------------
//         // java.sql.Timestamp – same as Date but drop the sub‑second fraction
//         // ------------------------------------------------------------------
//         if (source instanceof Timestamp) {
//             Timestamp ts = (Timestamp) source;
//             return ts.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime().withNano(0);
//         }
//         // ------------------------------------------------------------------
//         // Long – epoch milliseconds
//         // ------------------------------------------------------------------
//         if (source instanceof Long) {
//             long epochMilli = (Long) source;
//             // Instant.ofEpochMilli throws DateTimeException if the value is out of range.
//             return Instant.ofEpochMilli(epochMilli).atZone(ZoneId.systemDefault()).toLocalDateTime();
//         }
//         // ------------------------------------------------------------------
//         // String – ISO‑8601 or a custom pattern recognised by the Converter
//         // ------------------------------------------------------------------
//         if (source instanceof String) {
//             String text = (String) source;
//             // Try ISO_LOCAL_DATE_TIME first.
//             try {
//                 return LocalDateTime.parse(text);
//             } catch (DateTimeParseException isoEx) {
//                 // If a Converter is supplied we attempt the known custom pattern.
//                 if (converter != null) {
//                     DateTimeFormatter custom = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
//                     try {
//                         return LocalDateTime.parse(text, custom);
//                     } catch (DateTimeParseException customEx) {
//                         // Prefer the original ISO exception for clarity.
//                         throw isoEx;
//                     }
//                 }
//                 // No converter – decide which exception to throw.
//                 // If the text looks like a custom pattern (contains '/'), report missing converter.
//                 if (text.contains("/")) {
//                     throw new IllegalArgumentException("Custom pattern string requires a non‑null Converter");
//                 }
//                 // Otherwise propagate the ISO parsing failure.
//                 throw isoEx;
//             }
//         }
//         // ------------------------------------------------------------------
//         // Numeric types other than Long are not supported.
//         // ------------------------------------------------------------------
//         if (source instanceof Number) {
//             throw new IllegalArgumentException("Numeric conversion is supported only for Long epoch‑millis values, not for: " + source.getClass().getName());
//         }
//         // ------------------------------------------------------------------
//         // Anything else is unsupported.
//         // ------------------------------------------------------------------
//         throw new IllegalArgumentException("Unsupported source type for LocalDateTime conversion: " + source.getClass().getName());
//     }

//     @Test
//     void testCalendarToLocalDateTime_Tokyo() {
//         Calendar cal = createCalendar(2023, 6, 15, 12, 30, 45, 123, TOKYO);
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 6, 15, 12, 30, 45, 123_000_000, ZoneId.of("Asia/Tokyo"));
//         LocalDateTime expected = zdt.toLocalDateTime();
//         LocalDateTime actual = CalendarConversions.toLocalDateTime(cal, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void testCalendarToLocalDateTime_Paris() {
//         Calendar cal = createCalendar(1888, 1, 2, 9, 15, 30, 333, PARIS);
//         ZonedDateTime zdt = ZonedDateTime.of(1888, 1, 2, 9, 15, 30, 333_000_000, ZoneId.of("Europe/Paris"));
//         LocalDateTime expected = zdt.toLocalDateTime();
//         LocalDateTime actual = CalendarConversions.toLocalDateTime(cal, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void testDateToLocalDateTime() {
//         ZoneId defaultZone = ZoneId.systemDefault();
//         Date date = new Date(1672531199999L);
//         ZonedDateTime zdt = ZonedDateTime.ofInstant(date.toInstant(), defaultZone);
//         LocalDateTime expected = zdt.toLocalDateTime();
//         LocalDateTime actual = CalendarConversions.toLocalDateTime(date, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void testLongEpochMilliToLocalDateTime() {
//         long epochMilli = 1_640_995_123_456L;
//         ZoneId defaultZone = ZoneId.systemDefault();
//         ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), defaultZone);
//         LocalDateTime expected = zdt.toLocalDateTime();
//         LocalDateTime actual = CalendarConversions.toLocalDateTime(epochMilli, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void testStringIsoToLocalDateTime() {
//         String iso = "2023-03-10T14:20:30.250";
//         LocalDateTime expected = LocalDateTime.parse(iso);
//         LocalDateTime actual = CalendarConversions.toLocalDateTime(iso, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void testLocalDateTimeInput_ReturnsSameValue() {
//         LocalDateTime src = LocalDateTime.of(2023, 8, 15, 12, 34, 56);
//         LocalDateTime result = CalendarConversions.toLocalDateTime(src, null);
//         assertEquals(src, result);
//     }

//     @Test
//     void testZonedDateTimeUtcInput() {
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 8, 15, 12, 34, 56, 0, ZoneId.of("UTC"));
//         LocalDateTime expected = LocalDateTime.of(2023, 8, 15, 12, 34, 56);
//         LocalDateTime actual = CalendarConversions.toLocalDateTime(zdt, null);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void testZonedDateTimeNonUtcInput() {
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 12, 31, 23, 0, 0, 0, ZoneId.of("America/New_York"));
//         LocalDateTime expected = LocalDateTime.of(2023, 12, 31, 23, 0, 0);
//         LocalDateTime actual = CalendarConversions.toLocalDateTime(zdt, null);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void testTimestampInput() {
//         Timestamp ts = Timestamp.valueOf("2023-08-15 12:34:56.123");
//         LocalDateTime expected = LocalDateTime.of(2023, 8, 15, 12, 34, 56);
//         LocalDateTime actual = CalendarConversions.toLocalDateTime(ts, null);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void testStringIsoLocalDateTimeInput() {
//         String src = "2023-08-15T12:34:56";
//         LocalDateTime expected = LocalDateTime.of(2023, 8, 15, 12, 34, 56);
//         LocalDateTime actual = CalendarConversions.toLocalDateTime(src, null);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void testStringCustomPatternInput() {
//         String src = "2023/08/15 12:34:56";
//         LocalDateTime expected = LocalDateTime.of(2023, 8, 15, 12, 34, 56);
//         LocalDateTime actual = CalendarConversions.toLocalDateTime(src, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void testNullInputReturnsNull() {
//         assertNull(CalendarConversions.toLocalDateTime(null, null));
//     }

//     @Test
//     void testUnsupportedTypeThrows() {
//         Object unsupported = new Object();
//         assertThrows(IllegalArgumentException.class, () -> CalendarConversions.toLocalDateTime(unsupported, null));
//     }

//     @Test
//     void testInvalidStringFormatThrows() {
//         String bad = "2023-13-40T25:61:61";
//         assertThrows(DateTimeParseException.class, () -> CalendarConversions.toLocalDateTime(bad, null));
//     }

//     @Test
//     void testEpochMilliOutOfRangeThrows() {
//         long outOfRange = Long.MAX_VALUE;
//         assertThrows(DateTimeException.class, () -> CalendarConversions.toLocalDateTime(outOfRange, null));
//     }

//     @Test
//     void testNonLongNumberInputThrows() {
//         Double notALong = 123.456;
//         assertThrows(IllegalArgumentException.class, () -> CalendarConversions.toLocalDateTime(notALong, null));
//     }

//     @Test
//     void testCustomPatternStringWithNullConverterThrows() {
//         String src = "2023/08/15 12:34:56";
//         assertThrows(IllegalArgumentException.class, () -> CalendarConversions.toLocalDateTime(src, null));
//     }

//     @Test
//     void testCalendarUtcInstantInput() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(1_640_995_200_000L);
//         LocalDateTime expected = LocalDateTime.of(2022, 1, 1, 0, 0, 0);
//         LocalDateTime actual = CalendarConversions.toLocalDateTime(cal, null);
//         assertEquals(expected, actual);
//     }

//     @ParameterizedTest
//     @MethodSource("longEpochProvider")
//     void testLongEpochMillisInputs(Long epochMilli, LocalDateTime expected) {
//         ZoneId utc = ZoneId.of("UTC");
//         ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), utc);
//         LocalDateTime expectedFromZdt = zdt.toLocalDateTime();
//         assertEquals(expected, expectedFromZdt);
//         LocalDateTime actual = CalendarConversions.toLocalDateTime(epochMilli, null);
//         assertEquals(expected, actual);
//     }

//     @ParameterizedTest
//     @MethodSource("dateProvider")
//     void testDateInputs(Date date, LocalDateTime expected) {
//         ZoneId utc = ZoneId.of("UTC");
//         ZonedDateTime zdt = ZonedDateTime.ofInstant(date.toInstant(), utc);
//         LocalDateTime expectedFromZdt = zdt.toLocalDateTime();
//         assertEquals(expected, expectedFromZdt);
//         LocalDateTime actual = CalendarConversions.toLocalDateTime(date, null);
//         assertEquals(expected, actual);
//     }
}