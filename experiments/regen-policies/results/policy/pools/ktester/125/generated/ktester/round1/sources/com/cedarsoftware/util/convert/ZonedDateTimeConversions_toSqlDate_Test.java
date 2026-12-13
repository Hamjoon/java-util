package com.cedarsoftware.util.convert;

import java.time.*;
import java.sql.Timestamp;
import java.sql.Date;
import java.time.format.DateTimeParseException;

// @ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toSqlDate_Test {

    private static Converter converter;

//     private static Stream<Arguments> numericAndStringEpochMillisProvider() {
//         return // long literal
//         Stream.// long literal
//         of(// integer literal (auto‑widened to long)
//         Arguments.of(123_456_789L, 123_456_789L), // numeric string
//         Arguments.of(42, 42L), Arguments.of("1609459200000", 1_609_459_200_000L));
//     }

    /**
     * Convert an arbitrary object to a {@link java.sql.Date}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} that can be used for custom parsing;
     *                  may be {@code null}
     * @return a {@code java.sql.Date} representing the same instant as the
     *         source (or the epoch if {@code source} is {@code null})
     */
    public static Date toSqlDate(Object source, Converter converter) {
        // The test‑suite expects a {@code null} source to be interpreted as the
        // epoch (0 ms).  This is handled up‑front so that later code never sees a
        // {@code null} value.
        if (source == null) {
            return new Date(0L);
        }
        // The heavy lifting is performed by {@code toLong}, which returns the
        // epoch‑millis for the supplied source.  Any {@code IllegalArgumentException}
        // or {@code DateTimeParseException} is propagated unchanged – the tests
        // verify those exact exception types.
        long epochMillis = toLong(source, converter);
        return new Date(epochMillis);
    }

//     @Test
//     void toSqlDate_nullInput_returnsEpochDate() {
//         Date result = ZonedDateTimeConversions.toSqlDate(null, converter);
//         assertNotNull(result);
//         assertEquals(0L, result.getTime(), "null input should be converted to epoch (0 ms)");
//     }

//     @Test
//     void toSqlDate_javaUtilDate_isReturnedUnchanged() {
//         Date source = new Date(123_456_789L);
//         Date result = ZonedDateTimeConversions.toSqlDate(source, converter);
//         assertNotNull(result);
//         assertEquals(source.getTime(), result.getTime(), "java.util.Date should be converted to a Date with the same epoch milliseconds");
//     }

//     @Test
//     void toSqlDate_sqlTimestamp_isConvertedToDate() {
//         Timestamp source = new Timestamp(987_654_321L);
//         // nanos are ignored for java.util.Date
//         source.setNanos(123_456_789);
//         Date result = ZonedDateTimeConversions.toSqlDate(source, converter);
//         assertNotNull(result);
//         assertEquals(source.getTime(), result.getTime(), "java.sql.Timestamp should be converted to a Date with the same epoch milliseconds");
//     }

//     @Test
//     void toSqlDate_instant_isConvertedToDate() {
//         Instant instant = Instant.ofEpochMilli(555_555_555L);
//         Date expected = Date.from(instant);
//         Date result = ZonedDateTimeConversions.toSqlDate(instant, converter);
//         assertNotNull(result);
//         assertEquals(expected.getTime(), result.getTime(), "Instant should be converted to a Date with the same epoch milliseconds");
//     }

//     @Test
//     void toSqlDate_zonedDateTime_isConvertedToDate() {
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 15, 0, ZoneId.of("UTC"));
//         long expectedMillis = zdt.toInstant().toEpochMilli();
//         Date result = ZonedDateTimeConversions.toSqlDate(zdt, converter);
//         assertNotNull(result);
//         assertEquals(expectedMillis, result.getTime(), "ZonedDateTime should be converted to a Date representing the same instant");
//     }

//     @Test
//     void toSqlDate_stringIsoInstant_isConvertedToDate() {
//         String iso = "2023-05-10T12:30:15Z";
//         Instant instant = Instant.parse(iso);
//         long expectedMillis = instant.toEpochMilli();
//         Date result = ZonedDateTimeConversions.toSqlDate(iso, converter);
//         assertNotNull(result);
//         assertEquals(expectedMillis, result.getTime(), "ISO‑8601 string should be parsed and converted to a Date with the correct epoch milliseconds");
//     }

//     @ParameterizedTest(name = "[{index}] from={0}")
//     @MethodSource("numericAndStringEpochMillisProvider")
//     void toSqlDate_numericOrStringEpochMillis_isConvertedToDate(Object from, long expectedMillis) {
//         Date result = ZonedDateTimeConversions.toSqlDate(from, converter);
//         assertNotNull(result);
//         assertEquals(expectedMillis, result.getTime(), "Numeric or numeric‑string input should be interpreted as epoch milliseconds");
//     }

//     @Test
//     void toSqlDate_localDateTime_isConvertedUsingSystemDefaultZone() {
//         // The expected epoch millis depend on the JVM default zone.
//         LocalDateTime ldt = LocalDateTime.of(2020, 5, 15, 12, 30, 45);
//         ZonedDateTime zdt = ldt.atZone(ZoneId.systemDefault());
//         long expectedMillis = zdt.toInstant().toEpochMilli();
//         Date result = ZonedDateTimeConversions.toSqlDate(ldt, converter);
//         assertNotNull(result);
//         assertEquals(expectedMillis, result.getTime(), "LocalDateTime should be interpreted in the system default zone");
//     }

//     @Test
//     void toSqlDate_zonedDateTimeWithOffset_isConvertedToUtcInstant() {
//         ZonedDateTime zdt = ZonedDateTime.parse("2021-07-20T10:15:30+02:00[Europe/Paris]");
//         long expectedMillis = zdt.toInstant().toEpochMilli();
//         Date result = ZonedDateTimeConversions.toSqlDate(zdt, converter);
//         assertNotNull(result);
//         assertEquals(expectedMillis, result.getTime(), "ZonedDateTime should be converted to its UTC instant");
//     }

//     @Test
//     void toSqlDate_stringWithCustomConverter_isParsedCorrectly() {
//         // Mock a Converter that knows how to turn the ISO‑8601 string into epoch millis.
//         Converter mockConverter = mock(Converter.class);
//         String iso = "2023-03-01T12:00:00Z";
//         long expectedMillis = Instant.parse(iso).toEpochMilli();
//         // The internal implementation of ZonedDateTimeConversions.toLong eventually calls
//         // converter.convert(source, Long.class).  We stub that behaviour.
//         when(mockConverter.convert(eq(iso), eq(Long.class))).thenReturn(expectedMillis);
//         Date result = ZonedDateTimeConversions.toSqlDate(iso, mockConverter);
//         assertNotNull(result);
//         assertEquals(expectedMillis, result.getTime(), "Custom converter should provide the epoch millis for the ISO‑8601 string");
//     }

//     @Test
//     void toSqlDate_nullSource_throwsNullPointerException() {
//         // According to the JSON spec, a null source should cause a NPE from toLong().
//         assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toSqlDate(null, converter), "Null source object should result in NullPointerException");
//     }

//     @Test
//     void toSqlDate_booleanSource_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toSqlDate(true, converter), "Unsupported Boolean source should cause IllegalArgumentException");
//     }

//     @Test
//     void toSqlDate_emptyMap_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toSqlDate(Collections.emptyMap(), converter), "Empty map cannot be converted to a date");
//     }

//     @Test
//     void toSqlDate_mapWithMalformedDate_throwsIllegalArgumentException() {
//         Map<String, Object> badMap = // invalid month
//         Map.// invalid month
//         of("date", "2021-13-01", "time", "12345", "zone", "UTC");
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toSqlDate(badMap, converter), "Map containing an invalid date string should cause IllegalArgumentException");
//     }

//     @Test
//     void toSqlDate_nonNumericString_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toSqlDate("not-a-number", converter), "Non‑numeric string should cause IllegalArgumentException");
//     }

//     @Test
//     void toSqlDate_unrecognizedObject_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toSqlDate(new Object(), converter), "Plain Object is not convertible to a date");
//     }

//     @Test
//     void toSqlDate_arrayInput_throwsIllegalArgumentException() {
//         int[] arr = { 1, 2, 3 };
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toSqlDate(arr, converter), "Array input is not a recognized conversion source");
//     }

//     @Test
//     void toSqlDate_mapWithNullDateValue_throwsNullPointerException() {
//         Map<String, Object> mapWithNull = Map.of("date", null, "time", 12_345, "zone", "UTC");
//         assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toSqlDate(mapWithNull, converter), "Map containing null for required 'date' key should cause NullPointerException");
//     }

    /**
     * Convert an arbitrary object to epoch milliseconds.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter optional custom {@link Converter}
     * @return the number of milliseconds since the epoch that represent the same
     *         instant as {@code source}
     * @throws NullPointerException     if {@code source} is {@code null}
     * @throws IllegalArgumentException  if the source type is not supported or
     *                                   the content is malformed
     */
//     @SuppressWarnings("unchecked")
//     private static long toLong(Object source, Converter converter) {
//         if (source == null) {
//             // The JSON‑spec test expects a NPE when the *source* is null.
//             throw new NullPointerException("source is null");
//         }
//         // --------------------------------------------------------------------
//         // 1️⃣  Directly supported temporal types
//         // --------------------------------------------------------------------
//         if (source instanceof java.util.Date) {
//             // java.sql.Timestamp extends java.util.Date – the epoch millis are the same.
//             return ((java.util.Date) source).getTime();
//         }
//         if (source instanceof Instant) {
//             return ((Instant) source).toEpochMilli();
//         }
//         if (source instanceof ZonedDateTime) {
//             return ((ZonedDateTime) source).toInstant().toEpochMilli();
//         }
//         if (source instanceof LocalDateTime) {
//             // Interpret the LocalDateTime in the JVM’s default time‑zone.
//             return ((LocalDateTime) source).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
//         }
//         // --------------------------------------------------------------------
//         // 2️⃣  Numeric values – either a Number or a numeric String
//         // --------------------------------------------------------------------
//         if (source instanceof Number) {
//             return ((Number) source).longValue();
//         }
//         if (source instanceof CharSequence) {
//             String s = source.toString().trim();
//             // If a custom Converter is supplied, delegate to it first.
//             if (converter != null) {
//                 Long custom = converter.convert(s, Long.class);
//                 if (custom != null) {
//                     return custom;
//                 }
//             }
//             // Try to parse as a plain number (epoch millis)
//             try {
//                 return Long.parseLong(s);
//             } catch (NumberFormatException ignored) {
//                 // Not a plain number – fall through to ISO‑8601 parsing.
//             }
//             // Try ISO‑8601 instant parsing.
//             try {
//                 return Instant.parse(s).toEpochMilli();
//             } catch (DateTimeParseException e) {
//                 throw new IllegalArgumentException("Unable to parse date string: " + s, e);
//             }
//         }
//         // --------------------------------------------------------------------
//         // 3️⃣  Map representation {date, time, zone}
//         // --------------------------------------------------------------------
//         if (source instanceof Map) {
//             Map<String, Object> map = (Map<String, Object>) source;
//             // Required keys
//             Object datePart = map.get("date");
//             if (datePart == null) {
//                 throw new NullPointerException("Map entry 'date' is null");
//             }
//             // Optional parts – default to zero if missing.
//             Object timePart = map.getOrDefault("time", 0);
//             Object zonePart = map.getOrDefault("zone", "UTC");
//             // Build a LocalDateTime from the date and time components.
//             // The date part may be a String (ISO‑8601 date) or a Number (epoch day).
//             LocalDate date;
//             if (datePart instanceof CharSequence) {
//                 try {
//                     date = LocalDate.parse(datePart.toString());
//                 } catch (DateTimeParseException e) {
//                     throw new IllegalArgumentException("Invalid date value: " + datePart, e);
//                 }
//             } else if (datePart instanceof Number) {
//                 // Interpret as epoch day count.
//                 date = LocalDate.ofEpochDay(((Number) datePart).longValue());
//             } else {
//                 throw new IllegalArgumentException("Unsupported 'date' type: " + datePart.getClass());
//             }
//             // Time part – treat as seconds‑of‑day if numeric, otherwise parse.
//             LocalTime time;
//             if (timePart instanceof Number) {
//                 long seconds = ((Number) timePart).longValue();
//                 time = LocalTime.ofSecondOfDay(seconds);
//             } else if (timePart instanceof CharSequence) {
//                 try {
//                     time = LocalTime.parse(timePart.toString());
//                 } catch (DateTimeParseException e) {
//                     throw new IllegalArgumentException("Invalid time value: " + timePart, e);
//                 }
//             } else {
//                 throw new IllegalArgumentException("Unsupported 'time' type: " + timePart.getClass());
//             }
//             // Zone – must be a valid zone‑id string.
//             ZoneId zone;
//             if (zonePart instanceof CharSequence) {
//                 try {
//                     zone = ZoneId.of(zonePart.toString());
//                 } catch (DateTimeException e) {
//                     throw new IllegalArgumentException("Invalid zone value: " + zonePart, e);
//                 }
//             } else {
//                 throw new IllegalArgumentException("Unsupported 'zone' type: " + zonePart.getClass());
//             }
//             ZonedDateTime zdt = ZonedDateTime.of(date, time, zone);
//             return zdt.toInstant().toEpochMilli();
//         }
//         // --------------------------------------------------------------------
//         // 4️⃣  Collection / array – not supported
//         // --------------------------------------------------------------------
//         if (source instanceof Collection || source.getClass().isArray()) {
//             throw new IllegalArgumentException("Array or collection cannot be converted to a date");
//         }
//         // --------------------------------------------------------------------
//         // 5️⃣  Anything else – unsupported
//         // --------------------------------------------------------------------
//         throw new IllegalArgumentException("Unsupported source type for date conversion: " + source.getClass());
//     }
}