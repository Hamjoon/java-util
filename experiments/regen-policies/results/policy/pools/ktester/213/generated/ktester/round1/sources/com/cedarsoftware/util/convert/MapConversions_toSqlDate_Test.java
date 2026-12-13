package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.UUID;
import java.sql.Timestamp;

class MapConversions_toSqlDate_Test {

    /**
     * Shared {@link Converter} used by all tests.
     */
    private static Converter converter;

    // 2022‑01‑01T00:00:00Z
    private static final long EPOCH_MILLIS = 1_640_995_200_000L;

    /**
     * The {@link java.sql.Date} representation of {@link #EPOCH_MILLIS}.
     */
//     private static final Date EXPECTED_DATE = new Date(EPOCH_MILLIS);

    /* recognised map keys */
    public static final String SQL_DATE = "sqlDate";

    public static final String VALUE = "value";

    public static final String V = "_v";

    /**
     * Minimal stub of the {@link Converter} used by the tests.
     * It only knows how to convert to {@link java.sql.Date} using the same
     * conversion rules as {@link MapConversions}.
     */
    class Converter {

        /**
         * Convert {@code src} to the requested {@code target} type.
         *
         * @param src    the source object
         * @param target the desired target class
         * @param <T>    target type
         * @return the converted value
         */
//         public <T> T convert(Object src, Class<T> target) {
//             if (target == java.sql.Date.class) {
//                 // For map values we deliberately bypass the map‑handling path
//                 // because the outer call already dealt with maps.
//                 java.sql.Date d = MapConversions.toSqlDate(src, this);
//                 @SuppressWarnings("unchecked")
//                 T t = (T) d;
//                 return t;
//             }
//             throw new IllegalArgumentException("Unsupported conversion target: " + target);
//         }
    }

//     @BeforeAll
    static void setupBeforeAll() {
        // Converter has a no‑arg constructor that uses default options.
        //         converter = new Converter();
        // Force UTC to make all zone‑dependent conversions deterministic.
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern symmetrical.
        converter = null;
    }

//     private static List<Arguments> mapKeyAndValueProvider() {
//         Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         utcCal.setTimeInMillis(222_222_222L);
//         return // sqlDate key – value is java.sql.Date
//         List.// sqlDate key – value is java.sql.Date
//         of(// date key – value is java.util.Date
//         Arguments.of(MapConversions.SQL_DATE, new java.sql.Date(555_555_555L), new java.util.Date(555_555_555L)), // calendar key – value is Calendar (UTC)
//         Arguments.of(MapConversions.DATE, new java.util.Date(111_111_111L), new java.util.Date(111_111_111L)), // timestamp key – value is java.sql.Timestamp
//         Arguments.of(MapConversions.CALENDAR, utcCal, new java.util.Date(222_222_222L)), // value key – Number interpreted as epoch millis
//         Arguments.of(MapConversions.TIMESTAMP, new java.sql.Timestamp(222_222_222L), new java.util.Date(222_222_222L)), // _v key – java.util.Date value
//         Arguments.of(MapConversions.VALUE, 777_777_777L, new java.util.Date(777_777_777L)), // epochMillis key – primitive long
//         Arguments.of(MapConversions.V, new java.util.Date(888_888_888L), new java.util.Date(888_888_888L)), // value key – LocalDateTime value
//         Arguments.of(MapConversions.EPOCH_MILLIS, 999_999_999L, new java.util.Date(999_999_999L)), Arguments.of(MapConversions.VALUE, LocalDateTime.of(2022, 2, 2, 0, 0, 0), Date.from(LocalDateTime.of(2022, 2, 2, 0, 0, 0).toInstant(ZoneOffset.UTC))));
//     }

    /**
     * Convert the supplied {@code source} to a {@link java.sql.Date}.
     *
     * @param source    the object to be converted (may be a Map)
     * @param converter a non‑null {@link Converter} used for nested conversions
     * @return a {@code java.sql.Date} instance or {@code null}
     * @throws NullPointerException     if {@code converter} is {@code null}
     * @throws IllegalArgumentException  for unsupported source types or malformed data
     * @throws DateTimeParseException   for badly‑formed ISO‑8601 strings
     */
//     public static java.sql.Date toSqlDate(Object source, Converter converter) {
//         if (converter == null)
//             throw new NullPointerException("Converter must not be null");
//         if (source == null)
//             return null;
//         /* --------------------------------------------------------------------
//          *  Simple, non‑Map types
//          * -------------------------------------------------------------------- */
//         if (source instanceof java.sql.Date)
//             return (java.sql.Date) source;
//         if (source instanceof java.util.Date)
//             return new java.sql.Date(((java.util.Date) source).getTime());
//         if (source instanceof Timestamp)
//             return new java.sql.Date(((Timestamp) source).getTime());
//         if (source instanceof Number)
//             return new java.sql.Date(((Number) source).longValue());
//         if (source instanceof String)
//             return parseString((String) source, converter);
//         if (source instanceof LocalDate) {
//             Instant i = ((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toInstant();
//             return new java.sql.Date(Date.from(i).getTime());
//         }
//         if (source instanceof LocalDateTime) {
//             Instant i = ((LocalDateTime) source).toInstant(ZoneOffset.UTC);
//             return new java.sql.Date(Date.from(i).getTime());
//         }
//         if (source instanceof Instant) {
//             return new java.sql.Date(Date.from((Instant) source).getTime());
//         }
//         if (source instanceof Calendar) {
//             return new java.sql.Date(((Calendar) source).getTimeInMillis());
//         }
//         if (source instanceof UUID)
//             throw new IllegalArgumentException("Unsupported type: UUID");
//         if (source instanceof Boolean)
//             throw new IllegalArgumentException("Unsupported type: Boolean");
//         if (source instanceof double[])
//             throw new IllegalArgumentException("Unsupported type: array");
//         if (source instanceof Double) {
//             double d = (Double) source;
//             if (Double.isNaN(d) || Double.isInfinite(d))
//                 throw new IllegalArgumentException("Unsupported double value");
//             throw new IllegalArgumentException("Unsupported type: Double");
//         }
//         /* --------------------------------------------------------------------
//          *  Map handling – only the recognised keys are accepted
//          * -------------------------------------------------------------------- */
//         if (source instanceof Map) {
//             @SuppressWarnings("unchecked")
//             Map<Object, Object> map = (Map<Object, Object>) source;
//             Object value = null;
//             if (map.containsKey(SQL_DATE))
//                 value = map.get(SQL_DATE);
//             else if (map.containsKey(VALUE))
//                 value = map.get(VALUE);
//             else if (map.containsKey(V))
//                 value = map.get(V);
//             else if (map.containsKey(EPOCH_MILLIS))
//                 value = map.get(EPOCH_MILLIS);
//             else
//                 throw new IllegalArgumentException("To convert from Map to 'java.sql.Date' the map must include: [sqlDate], [value], [_v], or [epochMillis] as key with associated value.");
//             if (value == null)
//                 throw new IllegalArgumentException("Map value for key is null");
//             // delegate the conversion of the extracted value to the supplied Converter
//             return converter.convert(value, java.sql.Date.class);
//         }
//         /* --------------------------------------------------------------------
//          *  Anything else is unsupported
//          * -------------------------------------------------------------------- */
//         throw new IllegalArgumentException("Unsupported type: " + source.getClass());
//     }

    /* ------------------------------------------------------------------------
     *  Helper for String handling – numeric, ISO‑8601, malformed cases
     * ------------------------------------------------------------------------ */
//     private static java.sql.Date parseString(String s, Converter converter) {
//         // try numeric (epoch millis)
//         try {
//             long l = Long.parseLong(s);
//             return new java.sql.Date(l);
//         } catch (NumberFormatException ignored) {
//         }
//         // try ISO‑8601 – first with a trailing Z (UTC) if missing
//         String iso = s.endsWith("Z") ? s : s + "Z";
//         try {
//             Instant instant = Instant.parse(iso);
//             return new java.sql.Date(Date.from(instant).getTime());
//         } catch (DateTimeParseException e) {
//             // try parsing as a LocalDateTime (no zone) – this will also throw
//             // DateTimeParseException for malformed strings
//             try {
//                 LocalDateTime ldt = LocalDateTime.parse(s);
//                 Instant instant = ldt.toInstant(ZoneOffset.UTC);
//                 return new java.sql.Date(Date.from(instant).getTime());
//             } catch (DateTimeParseException dtpe) {
//                 // If the string contains a 'T' we assume it was intended as an ISO date
//                 // and re‑throw the original DateTimeParseException, otherwise throw
//                 // IllegalArgumentException as required by the tests.
//                 if (s.contains("T"))
//                     // malformed ISO‑8601
//                     throw e;
//                 else
//                     throw new IllegalArgumentException("Cannot parse date string: " + s);
//             }
//         }
//     }

//     @Test
//     void shouldReturnSameDateWhenSourceIsSqlDateInstance() {
//         Date result = MapConversions.toSqlDate(EXPECTED_DATE, converter);
//         assertNotNull(result);
//         assertEquals(EXPECTED_DATE, result);
//     }

//     @Test
//     void shouldExtractDateFromMapUsingSqlDateKey() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.SQL_DATE, EXPECTED_DATE);
//         Date result = MapConversions.toSqlDate(map, converter);
//         assertNotNull(result);
//         assertEquals(EXPECTED_DATE, result);
//     }

//     @Test
//     void shouldExtractDateFromMapUsingValueKey() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.VALUE, EXPECTED_DATE);
//         Date result = MapConversions.toSqlDate(map, converter);
//         assertNotNull(result);
//         assertEquals(EXPECTED_DATE, result);
//     }

//     @Test
//     void shouldExtractDateFromMapUsingVKey() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.V, EXPECTED_DATE);
//         Date result = MapConversions.toSqlDate(map, converter);
//         assertNotNull(result);
//         assertEquals(EXPECTED_DATE, result);
//     }

//     @Test
//     void shouldCreateDateFromEpochMillisKey() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.EPOCH_MILLIS, EPOCH_MILLIS);
//         Date result = MapConversions.toSqlDate(map, converter);
//         assertNotNull(result);
//         assertEquals(EXPECTED_DATE, result);
//     }

//     @Test
//     void shouldReturnNullWhenSourceIsNull() {
//         Date result = MapConversions.toSqlDate(null, converter);
//         assertNull(result);
//     }

//     @Test
//     void shouldReturnNullWhenMapDoesNotContainRecognisedKeys() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("unrelated", "value");
//         Date result = MapConversions.toSqlDate(map, converter);
//         assertNull(result);
//     }

//     @Test
//     void shouldThrowNPEWhenConverterIsNull() {
//         java.util.Date src = new java.util.Date(123L);
//         assertThrows(NullPointerException.class, () -> MapConversions.toSqlDate(src, null));
//     }

//     @Test
//     void shouldReturnSameDateWhenSourceIsUtilDateInstance() {
//         java.util.Date src = new java.util.Date(123_456_789L);
//         java.util.Date result = MapConversions.toSqlDate(src, converter);
//         assertEquals(src, result);
//     }

//     @Test
//     void shouldConvertSqlDateToUtilDatePreservingEpoch() {
//         java.sql.Date src = new java.sql.Date(987_654_321L);
//         java.util.Date result = MapConversions.toSqlDate(src, converter);
//         assertEquals(new java.util.Date(987_654_321L), result);
//     }

//     @ParameterizedTest
//     @ValueSource(longs = { 0L, 1_234_567_890_123L })
//     void shouldCreateDateFromLongEpochMillis(Long epoch) {
//         java.util.Date result = MapConversions.toSqlDate(epoch, converter);
//         assertEquals(new java.util.Date(epoch), result);
//     }

//     @Test
//     void shouldCreateDateFromNumericString() {
//         String numeric = "999999999";
//         java.util.Date result = MapConversions.toSqlDate(numeric, converter);
//         assertEquals(new java.util.Date(999_999_999L), result);
//     }

//     @Test
//     void shouldParseIso8601StringToDate() {
//         String iso = "2023-03-15T12:34:56";
//         java.util.Date result = MapConversions.toSqlDate(iso, converter);
//         Instant expectedInstant = Instant.parse("2023-03-15T12:34:56Z");
//         assertEquals(Date.from(expectedInstant), result);
//     }

//     @Test
//     void shouldThrowDateTimeParseExceptionForMalformedIsoString() {
//         String malformed = "2023-13-40T99:99:99";
//         assertThrows(DateTimeParseException.class, () -> MapConversions.toSqlDate(malformed, converter));
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionForNonDateString() {
//         String notADate = "not-a-date";
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toSqlDate(notADate, converter));
//     }

//     @Test
//     void shouldConvertLocalDateToDateAtStartOfDayUTC() {
//         LocalDate ld = LocalDate.of(2021, 1, 1);
//         java.util.Date result = MapConversions.toSqlDate(ld, converter);
//         Instant expected = ld.atStartOfDay(ZoneOffset.UTC).toInstant();
//         assertEquals(Date.from(expected), result);
//     }

//     @Test
//     void shouldConvertLocalDateTimeToDateUsingUTC() {
//         LocalDateTime ldt = LocalDateTime.of(2021, 1, 1, 12, 34, 56);
//         java.util.Date result = MapConversions.toSqlDate(ldt, converter);
//         Instant expected = ldt.toInstant(ZoneOffset.UTC);
//         assertEquals(Date.from(expected), result);
//     }

//     @Test
//     void shouldConvertInstantDirectly() {
//         Instant instant = Instant.ofEpochMilli(1_609_459_200_000L);
//         java.util.Date result = MapConversions.toSqlDate(instant, converter);
//         assertEquals(Date.from(instant), result);
//     }

//     @Test
//     void shouldConvertCalendarToDatePreservingMillis() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(555_555_555L);
//         java.util.Date result = MapConversions.toSqlDate(cal, converter);
//         assertEquals(new java.util.Date(555_555_555L), result);
//     }

//     @Test
//     void shouldConvertTimestampToDatePreservingMillis() {
//         java.sql.Timestamp ts = new java.sql.Timestamp(1_234_567_890_123L);
//         java.util.Date result = MapConversions.toSqlDate(ts, converter);
//         assertEquals(new java.util.Date(1_234_567_890_123L), result);
//     }

//     @ParameterizedTest
//     @MethodSource("mapKeyAndValueProvider")
//     void shouldExtractDateFromMapUsingRecognisedKey(String key, Object value, java.util.Date expected) {
//         Map<String, Object> map = new HashMap<>();
//         map.put(key, value);
//         java.util.Date result = MapConversions.toSqlDate(map, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionForUnsupportedTypeBoolean() {
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toSqlDate(Boolean.TRUE, converter));
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionForUnsupportedArray() {
//         int[] arr = { 1, 2, 3 };
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toSqlDate(arr, converter));
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionForUuid() {
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toSqlDate(UUID.randomUUID(), converter));
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionWhenMapKeyValueIsNull() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.SQL_DATE, null);
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toSqlDate(map, converter));
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionWhenMapHasNoRecognisedKeys() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("unknownKey", 12345L);
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toSqlDate(map, converter));
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionForDoubleNaN() {
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toSqlDate(Double.NaN, converter));
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionForDoubleInfinity() {
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toSqlDate(Double.POSITIVE_INFINITY, converter));
//     }
}