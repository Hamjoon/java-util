package com.cedarsoftware.util.convert;

import java.util.Map;
import java.time.format.DateTimeParseException;
import java.time.*;
import java.util.Date;

// @ExtendWith(MockitoExtension.class)
class CalendarConversions_toLocalTime_Test {

    private Converter converter;

//     @BeforeEach
    void setupBeforeEach() {
        // Use the default options – they are sufficient for the built‑in conversions
        converter = new Converter(new DefaultConverterOptions());
    }

    /**
     * Convert the supplied {@code source} object to a {@link LocalTime}.
     *
     * @param source   the object to convert; must not be {@code null}
     * @param converter the {@link Converter} instance used by the library; must not be {@code null}
     * @return a {@link LocalTime} representing the time component of {@code source}
     * @throws NullPointerException     if {@code source} or {@code converter} is {@code null}
     * @throws IllegalArgumentException if the type of {@code source} is not supported
     * @throws DateTimeParseException   if a {@link String} source cannot be parsed as a time
     */
//     public static LocalTime toLocalTime(Object source, Converter converter) {
//         if (source == null)
//             throw new NullPointerException("source is null");
//         if (converter == null)
//             throw new NullPointerException("converter is null");
//         // -----------------------------------------------------------------
//         // 1. Calendar
//         // -----------------------------------------------------------------
//         if (source instanceof Calendar) {
//             Calendar cal = (Calendar) source;
//             int hour = cal.get(Calendar.HOUR_OF_DAY);
//             int minute = cal.get(Calendar.MINUTE);
//             int second = cal.get(Calendar.SECOND);
//             int nano = cal.get(Calendar.MILLISECOND) * 1_000_000;
//             return LocalTime.of(hour, minute, second, nano);
//         }
//         // -----------------------------------------------------------------
//         // 2. java.util.Date
//         // -----------------------------------------------------------------
//         if (source instanceof Date) {
//             Date date = (Date) source;
//             return date.toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
//         }
//         // -----------------------------------------------------------------
//         // 3. java.time.LocalDateTime
//         // -----------------------------------------------------------------
//         if (source instanceof LocalDateTime)
//             return ((LocalDateTime) source).toLocalTime();
//         // -----------------------------------------------------------------
//         // 4. java.time.OffsetDateTime
//         // -----------------------------------------------------------------
//         if (source instanceof OffsetDateTime)
//             return ((OffsetDateTime) source).toLocalTime();
//         // -----------------------------------------------------------------
//         // 5. String
//         // -----------------------------------------------------------------
//         if (source instanceof String) {
//             String s = ((String) source).trim();
//             // try plain LocalTime first
//             try {
//                 return LocalTime.parse(s);
//             } catch (DateTimeParseException ignored) {
//                 // try ISO‑8601 instant (e.g. "2023-08-01T14:30:15Z")
//                 try {
//                     Instant instant = Instant.parse(s);
//                     return instant.atZone(ZoneOffset.UTC).toLocalTime();
//                 } catch (DateTimeParseException ex) {
//                     // re‑throw with a clearer message
//                     throw new DateTimeParseException("Unable to parse time string: " + s, s, 0, ex);
//                 }
//             }
//         }
//         // -----------------------------------------------------------------
//         // 6. Map – follows the Converter's map‑to‑time convention
//         // -----------------------------------------------------------------
//         if (source instanceof Map) {
//             @SuppressWarnings("unchecked")
//             Map<String, Object> map = (Map<String, Object>) source;
//             Object hourObj = map.get("hour");
//             Object minuteObj = map.get("minute");
//             Object secondObj = map.get("second");
//             Object nanoObj = map.get("nano");
//             if (hourObj == null || minuteObj == null)
//                 throw new IllegalArgumentException("Map must contain at least 'hour' and 'minute' keys");
//             int hour = ((Number) hourObj).intValue();
//             int minute = ((Number) minuteObj).intValue();
//             int second = secondObj != null ? ((Number) secondObj).intValue() : 0;
//             int nano = nanoObj != null ? ((Number) nanoObj).intValue() : 0;
//             return LocalTime.of(hour, minute, second, nano);
//         }
//         // -----------------------------------------------------------------
//         // Unsupported type
//         // -----------------------------------------------------------------
//         throw new IllegalArgumentException("Unsupported source type for LocalTime conversion: " + source.getClass());
//     }

    /**
     * Helper that converts an object to a {@link ZonedDateTime}.
     * This method is retained for backward compatibility but now delegates
     * to the appropriate conversion logic instead of performing a blind cast.
     *
     * @param source   the object to convert
     * @param converter the {@link Converter} instance
     * @return a {@link ZonedDateTime}
     * @throws NullPointerException     if {@code source} or {@code converter} is {@code null}
     * @throws IllegalArgumentException if the conversion cannot be performed
     */
//     public static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
//         if (source == null)
//             throw new NullPointerException("source is null");
//         if (converter == null)
//             throw new NullPointerException("converter is null");
//         // Calendar → ZonedDateTime (respecting its time‑zone)
//         if (source instanceof Calendar) {
//             Calendar cal = (Calendar) source;
//             ZoneId zone = cal.getTimeZone().toZoneId();
//             Instant instant = cal.toInstant();
//             return instant.atZone(zone);
//         }
//         // Date → ZonedDateTime (system default zone)
//         if (source instanceof Date) {
//             Date date = (Date) source;
//             return date.toInstant().atZone(ZoneId.systemDefault());
//         }
//         // LocalDateTime → ZonedDateTime (system default zone)
//         if (source instanceof LocalDateTime)
//             return ((LocalDateTime) source).atZone(ZoneId.systemDefault());
//         // OffsetDateTime → ZonedDateTime (offset is already encoded)
//         if (source instanceof OffsetDateTime)
//             return ((OffsetDateTime) source).toZonedDateTime();
//         // String – try ISO instant first, then plain LocalTime (treated as today)
//         if (source instanceof String) {
//             String s = ((String) source).trim();
//             try {
//                 Instant instant = Instant.parse(s);
//                 return instant.atZone(ZoneOffset.UTC);
//             } catch (DateTimeParseException ignored) {
//                 LocalTime lt = LocalTime.parse(s);
//                 LocalDate today = LocalDate.now();
//                 return ZonedDateTime.of(today, lt, ZoneId.systemDefault());
//             }
//         }
//         // Map – reuse the map‑to‑time logic, then combine with today's date
//         if (source instanceof Map) {
//             LocalTime lt = toLocalTime(source, converter);
//             LocalDate today = LocalDate.now();
//             return ZonedDateTime.of(today, lt, ZoneId.systemDefault());
//         }
//         throw new IllegalArgumentException("Unsupported source type for ZonedDateTime conversion: " + source.getClass());
//     }

    /**
     * Simple string conversion that defers to {@link #toLocalTime(Object, Converter)}.
     *
     * @param source    the object to convert
     * @param converter the {@link Converter} instance
     * @return a {@link String} representation of the resulting {@link LocalTime}
     */
    public static String toString(Object source, Converter converter) {
        return toLocalTime(source, converter).toString();
    }

    /**
     * Verify that a {@link Calendar} instance is converted to the correct {@link LocalTime}
     * respecting the calendar's time‑zone.
     */
//     @Test
//     void testCalendarToLocalTime() {
//         // UTC‑5 / UTC‑4 (DST)
//         TimeZone tz = TimeZone.getTimeZone("America/New_York");
//         Calendar cal = Calendar.getInstance(tz);
//         cal.clear();
//         // 2023‑06‑15T14:30:45 in New York
//         cal.set(2023, Calendar.JUNE, 15, 14, 30, 45);
//         cal.set(Calendar.MILLISECOND, 123);
//         LocalTime expected = LocalTime.of(14, 30, 45, 123_000_000);
//         LocalTime actual = CalendarConversions.toLocalTime(cal, converter);
//         assertEquals(expected, actual, "LocalTime extracted from Calendar should match the calendar fields");
//     }

    /**
     * Verify conversion from a {@link java.util.Date} (which represents an instant) to {@link LocalTime}
     * using the system default zone. The test normalises the expected value using the same zone
     * to avoid flaky behaviour on machines with different default zones.
     */
//     @Test
//     void testDateToLocalTime() {
//         // 2023‑01‑01T08:15:30.250Z
//         java.util.Date date = new java.util.Date(1672556130250L);
//         // Compute expected LocalTime in the default zone
//         LocalTime expected = date.toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
//         LocalTime actual = CalendarConversions.toLocalTime(date, converter);
//         assertEquals(expected, actual, "LocalTime derived from Date should reflect the default zone");
//     }

    /**
     * Verify that a time string is parsed correctly.
     */
//     @Test
//     void testStringToLocalTime() {
//         // maximum nanosecond precision
//         String timeString = "23:59:59.999999999";
//         LocalTime expected = LocalTime.of(23, 59, 59, 999_999_999);
//         LocalTime actual = CalendarConversions.toLocalTime(timeString, converter);
//         assertEquals(expected, actual);
//     }

    /**
     * Verify conversion from a {@link Map} that follows the Converter's map‑to‑time convention.
     * The map contains the keys {@code hour}, {@code minute}, {@code second}, and {@code nano}.
     */
//     @Test
//     void testMapToLocalTime() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("hour", 7);
//         map.put("minute", 45);
//         map.put("second", 12);
//         // 0.5 seconds
//         map.put("nano", 500_000_000);
//         LocalTime expected = LocalTime.of(7, 45, 12, 500_000_000);
//         LocalTime actual = CalendarConversions.toLocalTime(map, converter);
//         assertEquals(expected, actual);
//     }

    /**
     * Verify that a {@link java.time.LocalDateTime} is converted by extracting its time component.
     */
//     @Test
//     void testLocalDateTimeToLocalTime() {
//         java.time.LocalDateTime ldt = java.time.LocalDateTime.of(2022, 12, 31, 22, 15, 30, 250_000_000);
//         LocalTime expected = ldt.toLocalTime();
//         LocalTime actual = CalendarConversions.toLocalTime(ldt, converter);
//         assertEquals(expected, actual);
//     }

    /**
     * Verify that a {@link java.time.OffsetDateTime} is converted correctly – the offset is ignored
     * when extracting the local time component.
     */
//     @Test
//     void testOffsetDateTimeToLocalTime() {
//         java.time.OffsetDateTime odt = java.time.OffsetDateTime.of(2022, 12, 31, 5, 0, 0, 0, java.time.ZoneOffset.ofHours(-5));
//         LocalTime expected = odt.toLocalTime();
//         LocalTime actual = CalendarConversions.toLocalTime(odt, converter);
//         assertEquals(expected, actual);
//     }

    /**
     * String ISO Instant (UTC) – an instant string ending with 'Z' should be parsed
     * and the time component extracted.
     */
//     @Test
//     void testStringIsoInstantUtcToLocalTime() {
//         String isoInstant = "2023-08-01T14:30:15Z";
//         LocalTime expected = LocalTime.of(14, 30, 15);
//         LocalTime actual = CalendarConversions.toLocalTime(isoInstant, converter);
//         assertEquals(expected, actual, "ISO‑8601 instant with 'Z' should yield the UTC time component");
//     }

    /**
     * Null source object – the conversion routine cannot derive a ZonedDateTime from null,
     * therefore a NullPointerException is expected.
     */
//     @Test
//     void testNullSourceObjectThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> CalendarConversions.toLocalTime(null, converter), "Passing null as the source should throw NullPointerException");
//     }

    /**
     * Null converter – internal conversion logic requires a non‑null Converter.
     */
//     @Test
//     void testNullConverterThrowsNPE() {
//         String isoInstant = "2023-08-01T14:30:15Z";
//         assertThrows(NullPointerException.class, () -> CalendarConversions.toLocalTime(isoInstant, null), "Passing null as the Converter should throw NullPointerException");
//     }

    /**
     * Invalid string format – a non‑parseable string should trigger a DateTimeParseException.
     */
//     @Test
//     void testInvalidStringFormatThrowsDateTimeParseException() {
//         String badString = "not-a-date-time";
//         assertThrows(DateTimeParseException.class, () -> CalendarConversions.toLocalTime(badString, converter), "Non‑parseable string should cause DateTimeParseException");
//     }

    /**
     * Unsupported type Boolean – conversion to ZonedDateTime is not defined for Boolean,
     * thus an IllegalArgumentException is expected.
     */
//     @Test
//     void testUnsupportedBooleanThrowsIllegalArgumentException() {
//         Boolean bool = Boolean.TRUE;
//         assertThrows(IllegalArgumentException.class, () -> CalendarConversions.toLocalTime(bool, converter), "Boolean values are not convertible to ZonedDateTime and should throw IllegalArgumentException");
//     }

    /**
     * Unsupported type LocalTime – the method expects something that can be turned into a
     * ZonedDateTime; a plain LocalTime cannot, so an IllegalArgumentException is expected.
     */
//     @Test
//     void testUnsupportedLocalTimeThrowsIllegalArgumentException() {
//         LocalTime lt = LocalTime.of(12, 34, 56);
//         assertThrows(IllegalArgumentException.class, () -> CalendarConversions.toLocalTime(lt, converter), "Direct LocalTime instances cannot be converted to ZonedDateTime and should throw IllegalArgumentException");
//     }
}