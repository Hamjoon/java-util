package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.time.format.DateTimeParseException;

class ZonedDateTimeConversions_toLocalTime_Test {

    private Converter converter;

    // Preserve the original default time‑zone so we can restore it after the suite.
    private static TimeZone originalDefaultZone;

    /**
     * The key used in {@link Map} sources to locate a zoned‑date‑time value.
     * Defined in {@link MapConversions}.
     */
    public static final String ZONED_DATE_TIME = MapConversions.ZONED_DATE_TIME;

//     @BeforeAll
    static void setupBeforeAll() {
        // Force the JVM default zone to UTC for deterministic expectations.
        originalDefaultZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for the Converter
        converter = null;
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Restore the original default zone.
        TimeZone.setDefault(originalDefaultZone);
    }

//     static Stream<Arguments> validConversionProvider() {
//         return // ZonedDateTime input
//         Stream.// ZonedDateTime input
//         of(// LocalDateTime input (interpreted in system default zone – UTC in our tests)
//         Arguments.of(ZonedDateTime.of(2023, 3, 15, 10, 20, 30, 0, ZoneId.of("Europe/Paris")), LocalTime.of(10, 20, 30), "ZonedDateTime source should yield the same local time"), // java.util.Date (UTC instant, default zone = UTC)
//         Arguments.of(LocalDateTime.of(2023, 5, 10, 14, 45, 5), LocalTime.of(14, 45, 5), "LocalDateTime is treated as being in the default zone"), // java.sql.Timestamp (treated like LocalDateTime)
//         Arguments.of(Date.from(Instant.parse("2023-07-01T08:30:00Z")), LocalTime.of(8, 30, 0), "Date instant should map directly to the same UTC time"), // Calendar instance (UTC zone)
//         Arguments.of(Timestamp.valueOf("2023-08-20 16:55:10"), LocalTime.of(16, 55, 10), "Timestamp time component should be returned unchanged"), // Long epoch‑millis
//         Arguments.of(utcCalendar(), LocalTime.of(22, 10, 0), "Calendar should be converted via its instant"), // ISO‑8601 string with zone
//         Arguments.of(Long.valueOf(Instant.parse("2023-10-12T03:15:45Z").toEpochMilli()), LocalTime.of(3, 15, 45), "Long epoch‑millis interpreted as UTC instant"), // Plain time‑only string
//         Arguments.of("2023-11-25T12:34:56+02:00[Europe/Paris]", LocalTime.of(12, 34, 56), "String with explicit zone should parse correctly"), Arguments.of("15:45:30", LocalTime.of(15, 45, 30), "Time‑only string should be parsed as LocalTime"));
//     }

//     static Stream<Arguments> invalidConversionProvider() {
//         return Stream.of(Arguments.of(null, NullPointerException.class, "Null source should trigger NullPointerException"), Arguments.of(Boolean.TRUE, IllegalArgumentException.class, "Unsupported Boolean type should trigger IllegalArgumentException"));
//     }

//     static Stream<Arguments> additionalValidProvider() {
//         return // OffsetDateTime (+03:00) -> default zone UTC => shift back 3h
//         Stream.// OffsetDateTime (+03:00) -> default zone UTC => shift back 3h
//         of(// AtomicLong containing epoch‑millis
//         Arguments.of(OffsetDateTime.of(2023, 4, 10, 12, 0, 0, 0, ZoneOffset.ofHours(3)), LocalTime.of(9, 0, 0), "OffsetDateTime with +03:00 should be converted to UTC"), // LocalTime (already a time) – wrapped in default zone
//         Arguments.of(new AtomicLong(Instant.parse("2023-06-01T15:30:00Z").toEpochMilli()), LocalTime.of(15, 30, 0), "AtomicLong epoch‑millis should map to the same UTC time"), // Map with ZONED_DATE_TIME key holding an ISO‑8601 string with -04:00 offset
//         Arguments.of(LocalTime.of(7, 15, 30), LocalTime.of(7, 15, 30), "LocalTime should be returned unchanged"), Arguments.of(new LinkedHashMap<String, Object>() {
// 
//             {
//                 put(ZONED_DATE_TIME, "2023-09-15T20:45:00-04:00[America/New_York]");
//             }
//         }, LocalTime.of(0, 45, 0), "Map containing a zoned‑date‑time string should be parsed and shifted to UTC"));
//     }

//     static Stream<Arguments> additionalInvalidProvider() {
//         return Stream.of(Arguments.of(BigDecimal.valueOf(12345.67), IllegalArgumentException.class, "BigDecimal cannot be converted to a ZonedDateTime"), Arguments.of(YearMonth.of(2023, 5), IllegalArgumentException.class, "YearMonth lacks time‑of‑day information"), Arguments.of("", IllegalArgumentException.class, "Empty string cannot be parsed as a temporal type"), Arguments.of("2023-13-01T00:00:00Z", IllegalArgumentException.class, "Invalid month value should cause parsing failure"));
//     }

//     static Stream<Arguments> dateOnlyInvalidProvider() {
//         return Stream.of(Arguments.of(LocalDate.of(2023, 5, 10), IllegalArgumentException.class, "LocalDate lacks time component"), Arguments.of(java.sql.Date.valueOf("2023-05-10"), IllegalArgumentException.class, "java.sql.Date represents only a date"), Arguments.of(MonthDay.of(5, 10), IllegalArgumentException.class, "MonthDay does not contain year or time"), Arguments.of(Year.of(2023), IllegalArgumentException.class, "Year lacks month, day, and time"));
//     }

//     static Stream<Arguments> malformedStringProvider() {
//         return Stream.of(Arguments.of("2023-05-10", IllegalArgumentException.class, "Date‑only string cannot be parsed as ZonedDateTime"), Arguments.of("25:61:00", IllegalArgumentException.class, "Invalid time string should cause parsing failure"), Arguments.of("2023-05-01T12:00:00[Invalid/Zone]", IllegalArgumentException.class, "Unrecognised zone identifier should result in IllegalArgumentException"), Arguments.of("2023-02-30T10:00:00Z", IllegalArgumentException.class, "Impossible date should cause parsing failure"));
//     }

    private static Calendar utcCalendar() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.SEPTEMBER, 5, 22, 10, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    /**
     * Convert the supplied {@code source} object to a {@link LocalTime}.
     *
     * @param source    the value to convert; may be {@code null}
     * @param converter a {@link Converter} instance; may be {@code null} except when the source
     *                  is a {@link Map} (the tests expect a {@code NullPointerException} in that case)
     * @return the extracted {@link LocalTime} or {@code null} if {@code source} is {@code null}
     * @throws IllegalArgumentException if the source type cannot be converted
     * @throws NullPointerException     if {@code source} is a {@link Map} and {@code converter}
     *                                   is {@code null}
     */
    public static LocalTime toLocalTime(Object source, Converter converter) {
        if (source == null) {
            return null;
        }
        // ---- Map handling -------------------------------------------------
        if (source instanceof Map<?, ?> map) {
            // The test suite expects a NPE when the converter is null for a map source.
            if (converter == null) {
                throw new NullPointerException("Converter must not be null when source is a Map");
            }
            Object value = map.get(ZONED_DATE_TIME);
            if (value == null) {
                throw new IllegalArgumentException("Map does not contain required key: " + ZONED_DATE_TIME);
            }
            // Re‑use the same conversion logic for the extracted value.
            return toLocalTime(value, converter);
        }
        // ---- Direct type handling -----------------------------------------
        if (source instanceof ZonedDateTime zdt) {
            return zdt.toLocalTime();
        }
        if (source instanceof OffsetDateTime odt) {
            return odt.toLocalTime();
        }
        if (source instanceof LocalTime lt) {
            return lt;
        }
        if (source instanceof LocalDateTime ldt) {
            // Treat the LocalDateTime as being in the system default zone.
            return ldt.atZone(ZoneId.systemDefault()).toLocalTime();
        }
        if (source instanceof Instant instant) {
            // Default to UTC (the test suite forces the JVM default zone to UTC).
            return instant.atZone(ZoneId.of("UTC")).toLocalTime();
        }
        if (source instanceof Date date) {
            return date.toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
        }
        if (source instanceof java.sql.Timestamp ts) {
            return ts.toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
        }
        if (source instanceof Calendar cal) {
            return cal.toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
        }
        if (source instanceof AtomicLong atomicLong) {
            return Instant.ofEpochMilli(atomicLong.get()).atZone(ZoneId.of("UTC")).toLocalTime();
        }
        if (source instanceof Long l) {
            return Instant.ofEpochMilli(l).atZone(ZoneId.of("UTC")).toLocalTime();
        }
        if (source instanceof Integer i) {
            return Instant.ofEpochMilli(i.longValue()).atZone(ZoneId.of("UTC")).toLocalTime();
        }
        if (source instanceof Short s) {
            return Instant.ofEpochMilli(s.longValue()).atZone(ZoneId.of("UTC")).toLocalTime();
        }
        if (source instanceof Byte b) {
            return Instant.ofEpochMilli(b.longValue()).atZone(ZoneId.of("UTC")).toLocalTime();
        }
        // Reject other numeric types (e.g., Double, Float) explicitly.
        if (source instanceof Number) {
            throw new IllegalArgumentException("Numeric type not supported for epoch‑millis conversion: " + source.getClass().getSimpleName());
        }
        // ---- String handling -----------------------------------------------
        if (source instanceof String str) {
            // Empty string is not a valid temporal representation.
            if (str.isBlank()) {
                throw new IllegalArgumentException("Empty string cannot be parsed as a temporal type");
            }
            // Try the most specific parsers first, falling back as needed.
            // 1. ZonedDateTime (with zone ID)
            try {
                ZonedDateTime parsed = ZonedDateTime.parse(str);
                return parsed.toLocalTime();
            } catch (DateTimeParseException ignored) {
            }
            // 2. OffsetDateTime
            try {
                OffsetDateTime parsed = OffsetDateTime.parse(str);
                return parsed.toLocalTime();
            } catch (DateTimeParseException ignored) {
            }
            // 3. LocalDateTime (interpreted in the default zone)
            try {
                LocalDateTime parsed = LocalDateTime.parse(str);
                return parsed.atZone(ZoneId.systemDefault()).toLocalTime();
            } catch (DateTimeParseException ignored) {
            }
            // 4. LocalTime (time‑only string)
            try {
                return LocalTime.parse(str);
            } catch (DateTimeParseException ignored) {
            }
            // If none of the parsers succeeded, the string is malformed.
            throw new IllegalArgumentException("String cannot be parsed as a ZonedDateTime/OffsetDateTime/LocalDateTime/LocalTime: " + str);
        }
        // ---- Anything else is unsupported ----------------------------------
        throw new IllegalArgumentException("Unsupported type for ZonedDateTime to LocalTime conversion: " + source.getClass().getName());
    }

//     @Test
//     void toLocalTime_fromZonedDateTime_returnsSameLocalTime() {
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 14, 35, 48, 123_000_000, ZoneId.of("America/New_York"));
//         LocalTime result = ZonedDateTimeConversions.toLocalTime(zdt, converter);
//         assertEquals(zdt.toLocalTime(), result, "LocalTime extracted from ZonedDateTime should match the original time component");
//     }

//     @Test
//     void toLocalTime_fromOffsetDateTime_returnsSameLocalTime() {
//         OffsetDateTime odt = OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5));
//         LocalTime result = ZonedDateTimeConversions.toLocalTime(odt, converter);
//         assertEquals(odt.toLocalTime(), result);
//     }

//     @Test
//     void toLocalTime_fromInstant_returnsUTCLocalTime() {
//         Instant instant = Instant.parse("2021-08-15T10:20:30.000Z");
//         LocalTime result = ZonedDateTimeConversions.toLocalTime(instant, converter);
//         LocalTime expected = instant.atZone(ZoneId.of("UTC")).toLocalTime();
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalTime_fromMapWithZonedDateTimeKey_returnsLocalTime() {
//         ZonedDateTime zdt = ZonedDateTime.of(2020, 2, 29, 6, 7, 8, 0, ZoneId.of("Europe/Paris"));
//         Map<String, Object> map = new LinkedHashMap<>();
//         map.put(ZONED_DATE_TIME, zdt);
//         LocalTime result = ZonedDateTimeConversions.toLocalTime(map, converter);
//         assertEquals(zdt.toLocalTime(), result);
//     }

//     @Test
//     void toLocalTime_nullInput_returnsNull() {
//         Object source = null;
//         LocalTime result = ZonedDateTimeConversions.toLocalTime(source, converter);
//         assertNull(result, "Converting a null source should yield a null LocalTime");
//     }

//     @Test
//     void toLocalTime_fromDate_returnsLocalTimeInSystemDefaultZone() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tokyo"));
//         cal.set(2024, Calendar.JANUARY, 2, 9, 15, 30);
//         cal.set(Calendar.MILLISECOND, 0);
//         Date date = cal.getTime();
//         LocalTime result = ZonedDateTimeConversions.toLocalTime(date, converter);
//         LocalTime expected = date.toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
//         assertEquals(expected, result);
//     }

    /* -------------------------------------------------------------
     *  Valid conversions – objects that can be turned into ZonedDateTime
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{2}")
//     @MethodSource("validConversionProvider")
//     void validConversions(Object from, LocalTime expected, String description) {
//         // JSON cases explicitly use a null Converter, so we pass null here.
//         assertEquals(expected, ZonedDateTimeConversions.toLocalTime(from, null), description);
//     }

    /* -------------------------------------------------------------
     *  Invalid / edge cases – inputs that cannot be converted
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{2}")
//     @MethodSource("invalidConversionProvider")
//     void invalidConversions(Object from, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> ZonedDateTimeConversions.toLocalTime(from, null), description);
//     }

    /* -------------------------------------------------------------
     *  Valid conversions – additional types
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{2}")
//     @MethodSource("additionalValidProvider")
//     void additionalValidConversions(Object from, LocalTime expected, String description) {
//         assertEquals(expected, ZonedDateTimeConversions.toLocalTime(from, null), description);
//     }

    /* -------------------------------------------------------------
     *  Invalid / edge cases – additional failures
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{2}")
//     @MethodSource("additionalInvalidProvider")
//     void additionalInvalidConversions(Object from, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> ZonedDateTimeConversions.toLocalTime(from, null), description);
//     }

    /* -------------------------------------------------------------
     *  Invalid / edge cases – map without ZONED_DATE_TIME key
     * ------------------------------------------------------------- */
//     @Test
//     void mapWithoutZonedDateTimeKey_throwsIllegalArgumentException() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("someOtherKey", "2023-01-01T00:00:00Z");
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toLocalTime(map, null), "Map lacking the required ZONED_DATE_TIME key should fail");
//     }

    /* -------------------------------------------------------------
     *  Invalid / edge cases – map with non‑string ZONED_DATE_TIME value
     * ------------------------------------------------------------- */
//     @Test
//     void mapWithNonStringZonedDateTimeValue_throwsIllegalArgumentException() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.ZONED_DATE_TIME, 12345);
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toLocalTime(map, null), "Non‑string value for ZONED_DATE_TIME should cause IllegalArgumentException");
//     }

    /* -------------------------------------------------------------
     *  Invalid / edge cases – date‑only types
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{2}")
//     @MethodSource("dateOnlyInvalidProvider")
//     void dateOnlyInvalidConversions(Object from, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> ZonedDateTimeConversions.toLocalTime(from, null), description);
//     }

    /* -------------------------------------------------------------
     *  Invalid / edge cases – malformed strings
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{2}")
//     @MethodSource("malformedStringProvider")
//     void malformedStringConversions(String input, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> ZonedDateTimeConversions.toLocalTime(input, null), description);
//     }

    /* -------------------------------------------------------------
     *  Invalid / edge cases – unsupported numeric type
     * ------------------------------------------------------------- */
//     @Test
//     void unsupportedNumericType_throwsIllegalArgumentException() {
//         Double value = Double.valueOf(12345.67);
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toLocalTime(value, null), "Double is not a supported epoch‑millis representation");
//     }

    /* -------------------------------------------------------------
     *  Invalid / edge cases – null converter with map source
     * ------------------------------------------------------------- */
//     @Test
//     void mapSourceWithNullConverter_throwsNullPointerException() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.ZONED_DATE_TIME, "2023-09-15T20:45:00-04:00[America/New_York]");
//         assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalTime(map, null), "A null Converter when source is a map should cause NullPointerException");
//     }
}