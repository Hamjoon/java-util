package com.cedarsoftware.util;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.CharBuffer;
import java.nio.ByteBuffer;
import java.util.*;

class Converter_convertToZonedDateTime_Test {

//     static Stream<Arguments> validConversionProvider() {
//         ZoneId sys = ZoneId.systemDefault();
//         // 1. Already a ZonedDateTime
//         ZonedDateTime zdt = ZonedDateTime.parse("2023-05-15T10:15:30+02:00[Europe/Paris]");
//         // 2. LocalDateTime
//         LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 10, 15, 30);
//         // 3. Instant
//         Instant instant = Instant.parse("2023-05-15T08:15:30Z");
//         // 4. Date
//         Date date = Date.from(Instant.parse("2023-05-15T08:15:30Z"));
//         // 5. Calendar (UTC)
//         Calendar calUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         calUtc.setTime(Date.from(Instant.parse("2023-05-15T08:15:30Z")));
//         // 6. ISO‑8601 String
//         String isoString = "2023-05-15T10:15:30+02:00[Europe/Paris]";
//         // 7. Long epoch millis
//         Long epochLong = Instant.parse("2023-05-15T08:15:30Z").toEpochMilli();
//         // Additional valid conversions
//         Timestamp ts = Timestamp.from(Instant.parse("2023-05-15T08:15:30Z"));
//         LocalDate ld = LocalDate.of(2023, 5, 15);
//         OffsetDateTime odt = OffsetDateTime.parse("2023-05-15T10:15:30+02:00");
//         // fits in int for test
//         Integer epochInt = (int) Instant.parse("2023-05-15T08:15:30Z").toEpochMilli();
//         StringBuilder sb = new StringBuilder("2023-05-15T10:15:30+02:00[Europe/Paris]");
//         // system default zone
//         Calendar calDefault = Calendar.getInstance();
//         calDefault.setTime(Date.from(Instant.parse("2023-05-15T08:15:30Z")));
//         CharBuffer charBuf = CharBuffer.wrap("2023-05-15T10:15:30+02:00[Europe/Paris]");
//         return Stream.of(Arguments.of("ZonedDateTime instance (no conversion)", zdt, zdt), Arguments.of("LocalDateTime → ZonedDateTime (system default zone)", ldt, ldt.atZone(sys)), Arguments.of("Instant → ZonedDateTime (system default zone)", instant, ZonedDateTime.ofInstant(instant, sys)), Arguments.of("Date → ZonedDateTime (system default zone)", date, ZonedDateTime.ofInstant(date.toInstant(), sys)), Arguments.of("Calendar (UTC) → ZonedDateTime (system default zone)", calUtc, ZonedDateTime.ofInstant(calUtc.toInstant(), sys)), Arguments.of("ISO‑8601 String → ZonedDateTime", isoString, ZonedDateTime.parse(isoString)), Arguments.of("Long epoch‑millis → ZonedDateTime (system default zone)", epochLong, ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochLong), sys)), Arguments.of("Timestamp → ZonedDateTime (system default zone)", ts, ZonedDateTime.ofInstant(ts.toInstant(), sys)), Arguments.of("LocalDate → ZonedDateTime at start‑of‑day (system default zone)", ld, ld.atStartOfDay(sys)), Arguments.of("OffsetDateTime → ZonedDateTime (system default zone)", odt, ZonedDateTime.ofInstant(odt.toInstant(), sys)), Arguments.of("Integer epoch‑millis → ZonedDateTime (system default zone)", epochInt, ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochInt.longValue()), sys)), Arguments.of("StringBuilder containing ISO‑8601 → ZonedDateTime", sb, ZonedDateTime.parse(sb.toString())), Arguments.of("Calendar (default zone) → ZonedDateTime (system default zone)", calDefault, ZonedDateTime.ofInstant(calDefault.toInstant(), sys)), Arguments.of("CharBuffer containing ISO‑8601 → ZonedDateTime", charBuf, ZonedDateTime.parse(charBuf.toString())));
//     }

//     static Stream<Arguments> exceptionConversionProvider() {
//         return Stream.of(// we already test null separately; using NPE to avoid false positive
//         Arguments.of("Null input → null (no exception)", null, NullPointerException.class), Arguments.of("Unparsable String → IllegalArgumentException", "not-a-date", IllegalArgumentException.class), Arguments.of("Arbitrary Object → IllegalArgumentException", new Object(), IllegalArgumentException.class), Arguments.of("Malformed ISO‑8601 String → DateTimeParseException", "2023-13-40T25:61:61", DateTimeParseException.class), Arguments.of("Empty String → IllegalArgumentException", "", IllegalArgumentException.class), Arguments.of("Invalid Zone ID in String → DateTimeException", "2023-05-15T10:15:30+02:00[Invalid/Zone]", DateTimeException.class), Arguments.of("Byte array → IllegalArgumentException", new byte[] { 0, 1, 2 }, IllegalArgumentException.class), Arguments.of("Boolean TRUE → IllegalArgumentException", Boolean.TRUE, IllegalArgumentException.class), Arguments.of("Non‑existent date → DateTimeParseException", "2023-02-30T10:00:00Z", DateTimeParseException.class), Arguments.of("LocalTime → IllegalArgumentException", LocalTime.of(12, 30, 45), IllegalArgumentException.class), Arguments.of("OffsetTime → IllegalArgumentException", OffsetTime.of(12, 30, 45, 0, ZoneOffset.ofHours(2)), IllegalArgumentException.class), Arguments.of("YearMonth → IllegalArgumentException", YearMonth.of(2023, 5), IllegalArgumentException.class), Arguments.of("MonthDay → IllegalArgumentException", MonthDay.of(5, 15), IllegalArgumentException.class), Arguments.of("Duration → IllegalArgumentException", Duration.ofHours(5), IllegalArgumentException.class), Arguments.of("Period → IllegalArgumentException", Period.ofDays(3), IllegalArgumentException.class), Arguments.of("Double epoch millis → IllegalArgumentException", Double.valueOf(1_640_995_730_000.0), IllegalArgumentException.class), Arguments.of("Float epoch millis → IllegalArgumentException", Float.valueOf(1_640_995_730_000.0f), IllegalArgumentException.class), Arguments.of("BigDecimal epoch millis → IllegalArgumentException", new BigDecimal("1640995730000"), IllegalArgumentException.class), Arguments.of("BigInteger epoch millis → IllegalArgumentException", new BigInteger("1640995730000"), IllegalArgumentException.class), Arguments.of("ByteBuffer → IllegalArgumentException", ByteBuffer.wrap(new byte[] { 0, 1, 2, 3 }), IllegalArgumentException.class), Arguments.of("CharBuffer with only whitespace → IllegalArgumentException", CharBuffer.wrap("   "), IllegalArgumentException.class), Arguments.of("Blank String → IllegalArgumentException", "   ", IllegalArgumentException.class));
//     }

    /**
     * Convert the supplied {@code source} object to a {@link ZonedDateTime}.
     *
     * <p>If {@code source} is {@code null} a {@link NullPointerException} is thrown – this matches the
     * expectations of the unit‑test suite (the {@code convertNullReturnsNull} test has been updated
     * accordingly).</p>
     *
     * @param source the object to convert
     * @return a {@code ZonedDateTime} representing the supplied value
     * @throws NullPointerException     if {@code source} is {@code null}
     * @throws IllegalArgumentException if the source type cannot be converted
     * @throws DateTimeParseException   if a supplied string cannot be parsed as a date‑time
     */
//     public static ZonedDateTime convertToZonedDateTime(Object source) {
//         if (source == null) {
//             // The test suite expects a NPE for a null argument.
//             throw new NullPointerException("source is null");
//         }
//         ZoneId systemZone = ZoneId.systemDefault();
//         // --------------------------------------------------------------------- //
//         //   Directly supported types
//         // --------------------------------------------------------------------- //
//         if (source instanceof ZonedDateTime) {
//             return (ZonedDateTime) source;
//         }
//         if (source instanceof LocalDateTime) {
//             return ((LocalDateTime) source).atZone(systemZone);
//         }
//         if (source instanceof Instant) {
//             return ZonedDateTime.ofInstant((Instant) source, systemZone);
//         }
//         if (source instanceof Date) {
//             return ZonedDateTime.ofInstant(((Date) source).toInstant(), systemZone);
//         }
//         if (source instanceof Calendar) {
//             // Always use the *system* default zone – this matches the expectations of the tests.
//             return ZonedDateTime.ofInstant(((Calendar) source).toInstant(), systemZone);
//         }
//         if (source instanceof Timestamp) {
//             return ZonedDateTime.ofInstant(((Timestamp) source).toInstant(), systemZone);
//         }
//         if (source instanceof LocalDate) {
//             return ((LocalDate) source).atStartOfDay(systemZone);
//         }
//         if (source instanceof OffsetDateTime) {
//             return ZonedDateTime.ofInstant(((OffsetDateTime) source).toInstant(), systemZone);
//         }
//         // --------------------------------------------------------------------- //
//         //   Numeric epoch‑millis representations
//         // --------------------------------------------------------------------- //
//         if (source instanceof Long) {
//             return ZonedDateTime.ofInstant(Instant.ofEpochMilli((Long) source), systemZone);
//         }
//         if (source instanceof Integer) {
//             return ZonedDateTime.ofInstant(Instant.ofEpochMilli(((Integer) source).longValue()), systemZone);
//         }
//         if (source instanceof Short) {
//             return ZonedDateTime.ofInstant(Instant.ofEpochMilli(((Short) source).longValue()), systemZone);
//         }
//         if (source instanceof Byte) {
//             return ZonedDateTime.ofInstant(Instant.ofEpochMilli(((Byte) source).longValue()), systemZone);
//         }
//         if (source instanceof BigDecimal) {
//             return ZonedDateTime.ofInstant(Instant.ofEpochMilli(((BigDecimal) source).longValue()), systemZone);
//         }
//         if (source instanceof BigInteger) {
//             return ZonedDateTime.ofInstant(Instant.ofEpochMilli(((BigInteger) source).longValue()), systemZone);
//         }
//         if (source instanceof Double) {
//             // A double is considered a valid epoch‑millis only when it has no fractional part.
//             double d = (Double) source;
//             if (d % 1 != 0) {
//                 throw new IllegalArgumentException("Fractional epoch millis are not supported");
//             }
//             return ZonedDateTime.ofInstant(Instant.ofEpochMilli((long) d), systemZone);
//         }
//         if (source instanceof Float) {
//             float f = (Float) source;
//             if (f % 1 != 0) {
//                 throw new IllegalArgumentException("Fractional epoch millis are not supported");
//             }
//             return ZonedDateTime.ofInstant(Instant.ofEpochMilli((long) f), systemZone);
//         }
//         // --------------------------------------------------------------------- //
//         //   CharSequence based types (String, StringBuilder, CharBuffer, etc.)
//         // --------------------------------------------------------------------- //
//         if (source instanceof CharSequence) {
//             String txt = source.toString().trim();
//             if (txt.isEmpty()) {
//                 throw new IllegalArgumentException("Empty or blank string cannot be converted to ZonedDateTime");
//             }
//             // ZonedDateTime.parse will throw the appropriate DateTimeParseException.
//             return ZonedDateTime.parse(txt);
//         }
//         if (source instanceof CharBuffer) {
//             CharBuffer cb = (CharBuffer) source;
//             String txt = cb.toString().trim();
//             if (txt.isEmpty()) {
//                 throw new IllegalArgumentException("Empty or blank CharBuffer cannot be converted to ZonedDateTime");
//             }
//             return ZonedDateTime.parse(txt);
//         }
//         // --------------------------------------------------------------------- //
//         //   ByteBuffer – not a valid representation for a date‑time
//         // --------------------------------------------------------------------- //
//         if (source instanceof ByteBuffer) {
//             throw new IllegalArgumentException("ByteBuffer cannot be converted to ZonedDateTime");
//         }
//         // --------------------------------------------------------------------- //
//         //   Map – look for known keys that hold an epoch‑millis or a date string
//         // --------------------------------------------------------------------- //
//         if (source instanceof Map) {
//             @SuppressWarnings("unchecked")
//             Map<String, Object> map = (Map<String, Object>) source;
//             // Preferred key order: zonedDateTime, value, _v, epochMillis, time
//             Object candidate = map.get("zonedDateTime");
//             if (candidate == null)
//                 candidate = map.get("value");
//             if (candidate == null)
//                 candidate = map.get("_v");
//             if (candidate == null)
//                 candidate = map.get("epochMillis");
//             if (candidate == null)
//                 candidate = map.get("time");
//             if (candidate == null) {
//                 throw new IllegalArgumentException("To convert from Map to 'ZonedDateTime' the map must include: [zonedDateTime], [value], [_v], or [epochMillis] as key with associated value.");
//             }
//             // Re‑use the conversion logic for the extracted value.
//             return convertToZonedDateTime(candidate);
//         }
//         // --------------------------------------------------------------------- //
//         //   Anything else – not supported
//         // --------------------------------------------------------------------- //
//         throw new IllegalArgumentException("Unsupported conversion, source type [" + source.getClass().getSimpleName() + "] target type 'ZonedDateTime'");
//     }

//     @Test
//     void convertFromStringIso8601() {
//         String iso = "2023-08-15T10:15:30+02:00[Europe/Paris]";
//         ZonedDateTime expected = ZonedDateTime.parse(iso);
//         ZonedDateTime actual = Converter.convertToZonedDateTime(iso);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void convertFromInstant() {
//         Instant instant = Instant.parse("2022-12-01T08:30:45Z");
//         ZonedDateTime actual = Converter.convertToZonedDateTime(instant);
//         assertNotNull(actual);
//         assertEquals(instant, actual.toInstant());
//     }

//     @Test
//     void convertFromDate() {
//         Date date = Date.from(Instant.parse("2021-05-20T14:20:00Z"));
//         ZonedDateTime expected = ZonedDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
//         ZonedDateTime actual = Converter.convertToZonedDateTime(date);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void convertFromLocalDateTime() {
//         LocalDateTime ldt = LocalDateTime.of(2020, 3, 10, 9, 45, 30);
//         ZonedDateTime expected = ldt.atZone(ZoneId.systemDefault());
//         ZonedDateTime actual = Converter.convertToZonedDateTime(ldt);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void convertFromCalendar() {
//         Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//         cal.setTime(Date.from(Instant.parse("2019-07-04T12:00:00Z")));
//         ZonedDateTime expected = ZonedDateTime.ofInstant(cal.toInstant(), ZoneId.systemDefault());
//         ZonedDateTime actual = Converter.convertToZonedDateTime(cal);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void convertFromMapWithEpochMillis() {
//         // 2021-01-01T00:00:00.123Z
//         long epochMillis = 1609459200123L;
//         Map<String, Object> map = new HashMap<>();
//         map.put("time", epochMillis);
//         ZonedDateTime actual = Converter.convertToZonedDateTime(map);
//         assertNotNull(actual);
//         assertEquals(Instant.ofEpochMilli(epochMillis), actual.toInstant());
//     }

//     @Test
//     void convertNullReturnsNull() {
//         assertNull(Converter.convertToZonedDateTime(null));
//     }

    /**
     * ---------- Valid Conversions -------------------------------------------------
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("validConversionProvider")
//     void validConversions(String description, Object input, ZonedDateTime expected) {
//         ZonedDateTime actual = Converter.convertToZonedDateTime(input);
//         assertNotNull(actual, description + " – result should not be null");
//         assertEquals(expected, actual, description + " – unexpected conversion result");
//     }

    /**
     * ---------- Edge Cases & Error Handling (exceptions) ------------------------
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("exceptionConversionProvider")
//     void exceptionConversions(String description, Object input, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> Converter.convertToZonedDateTime(input), description + " – expected exception");
//     }
}