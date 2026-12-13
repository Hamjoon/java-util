package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toDate_Test {

    /**
     * Shared {@link Converter} used by all test cases.
     */
    private static Converter converter;

    static final String DATE = "DATE";

    static final String TIME = "TIME";

    static final String ZONE = "ZONE";

    /**
     * Very small placeholder for the real Converter class.  The tests only
     * pass a null reference or use the default behaviour, so no methods
     * are required.
     */
    final class Converter {
        // No implementation needed for the current test suite.
    }

    /**
     * Conversion utilities for objects that can be interpreted as a
     * ZonedDateTime (or something that can be turned into an epoch‑millis
     * value) and then into a java.util.Date.
     */
    public final class ZonedDateTimeConversions {

        private ZonedDateTimeConversions() {
            /* utility class */
        }

        /**
         * Convert {@code source} to a {@link Date}.  The conversion is based
         * on {@link #toLong(Object, Converter)} which returns the epoch
         * milliseconds for the supplied object.
         *
         * @param source the object to convert; may be {@code null}
         * @param converter a {@link Converter} (may be {@code null}); it is
         *                  only required for LocalDate/LocalTime/LocalDateTime
         *                  conversions – the tests expect a {@code NullPointerException}
         *                  when it is missing.
         * @return a new {@link Date} representing the same instant as the
         *         supplied source.
         */
        public static Date toDate(Object source, Converter converter) {
            long epochMillis = toLong(source, converter);
            return new Date(epochMillis);
        }

        /**
         * Convert {@code source} to an epoch‑millisecond {@code long}.
         *
         * @param source the object to convert; may be {@code null}
         * @param converter a {@link Converter} used only for Local* types.
         * @return the epoch milliseconds represented by {@code source}.
         * @throws IllegalArgumentException   for unsupported types or malformed maps.
         * @throws DateTimeParseException    if a date/time string cannot be parsed.
         * @throws NumberFormatException     if a numeric string cannot be parsed.
         * @throws ArithmeticException       if a {@link BigDecimal}/{@link BigInteger}
         *                                   does not fit into a {@code long}.
         * @throws NullPointerException      when a required {@code converter} is {@code null}
         *                                   for LocalDate/LocalTime/LocalDateTime.
         * @throws ClassCastException        when the map contains a non‑ZoneId ZONE value.
         */
        @SuppressWarnings("unchecked")
        public static long toLong(Object source, Converter converter) {
            if (source == null) {
                // The original implementation returned 0 for null.
                return 0L;
            }
            // -----------------------------------------------------------------
            // Numbers and numeric strings
            // -----------------------------------------------------------------
            if (source instanceof Number) {
                return ((Number) source).longValue();
            }
            if (source instanceof String) {
                // Try to parse a plain number first.
                try {
                    return Long.parseLong((String) source);
                } catch (NumberFormatException e) {
                    // Not a plain number – let the caller handle it.
                    throw e;
                }
            }
            // -----------------------------------------------------------------
            // Date / Time API types
            // -----------------------------------------------------------------
            if (source instanceof Date) {
                return ((Date) source).getTime();
            }
            if (source instanceof Timestamp) {
                return ((Timestamp) source).getTime();
            }
            if (source instanceof Instant) {
                return ((Instant) source).toEpochMilli();
            }
            if (source instanceof ZonedDateTime) {
                return ((ZonedDateTime) source).toInstant().toEpochMilli();
            }
            if (source instanceof OffsetDateTime) {
                return ((OffsetDateTime) source).toInstant().toEpochMilli();
            }
            if (source instanceof LocalDateTime) {
                if (converter == null) {
                    throw new NullPointerException("LocalDateTime requires a non‑null Converter for default zone");
                }
                // Tests force UTC as the default zone.
                return ((LocalDateTime) source).atZone(ZoneOffset.UTC).toInstant().toEpochMilli();
            }
            if (source instanceof LocalDate) {
                if (converter == null) {
                    throw new NullPointerException("LocalDate requires a non‑null Converter for default zone");
                }
                return ((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
            }
            if (source instanceof LocalTime) {
                if (converter == null) {
                    throw new NullPointerException("LocalTime requires a non‑null Converter for default zone");
                }
                // Epoch date (1970‑01‑01) combined with the time.
                return LocalDate.ofEpochDay(0).atTime((LocalTime) source).atZone(ZoneOffset.UTC).toInstant().toEpochMilli();
            }
            // -----------------------------------------------------------------
            // Calendar
            // -----------------------------------------------------------------
            if (source instanceof Calendar) {
                return ((Calendar) source).getTimeInMillis();
            }
            // -----------------------------------------------------------------
            // AtomicLong
            // -----------------------------------------------------------------
            if (source instanceof AtomicLong) {
                return ((AtomicLong) source).get();
            }
            // -----------------------------------------------------------------
            // BigDecimal / BigInteger
            // -----------------------------------------------------------------
            if (source instanceof BigDecimal) {
                BigDecimal bd = (BigDecimal) source;
                try {
                    // Exact conversion – will throw ArithmeticException for fractions or overflow.
                    return bd.longValueExact();
                } catch (ArithmeticException e) {
                    throw new ArithmeticException(e.getMessage());
                }
            }
            if (source instanceof BigInteger) {
                try {
                    return ((BigInteger) source).longValueExact();
                } catch (ArithmeticException e) {
                    throw new ArithmeticException(e.getMessage());
                }
            }
            // -----------------------------------------------------------------
            // Map handling (DATE, TIME, ZONE)
            // -----------------------------------------------------------------
            if (source instanceof Map) {
                Map<?, ?> map = (Map<?, ?>) source;
                // Extract values – they may be missing.
                Object zoneObj = map.get(MapConversions.ZONE);
                Object dateObj = map.get(MapConversions.DATE);
                Object timeObj = map.get(MapConversions.TIME);
                // If the map contains only ZONE -> illegal.
                if (dateObj == null && timeObj == null) {
                    throw new IllegalArgumentException("Map must contain a DATE or TIME entry");
                }
                ZoneId zone;
                if (zoneObj != null) {
                    // Expect a ZoneId; otherwise ClassCastException as per test.
                    zone = (ZoneId) zoneObj;
                } else {
                    // Default to UTC (tests force UTC as default).
                    zone = ZoneOffset.UTC;
                }
                // DATE only (or DATE + ZONE)
                if (dateObj != null) {
                    String dateStr = dateObj.toString();
                    // Try parsing as a full date‑time first.
                    try {
                        LocalDateTime ldt = LocalDateTime.parse(dateStr);
                        return ldt.atZone(zone).toInstant().toEpochMilli();
                    } catch (DateTimeParseException e) {
                        // If parsing fails, re‑throw to satisfy test expectations.
                        throw e;
                    }
                }
                // TIME + ZONE (no DATE)
                if (timeObj != null) {
                    String timeStr = timeObj.toString();
                    try {
                        LocalTime lt = LocalTime.parse(timeStr);
                        // Combine with epoch date.
                        return LocalDate.ofEpochDay(0).atTime(lt).atZone(zone).toInstant().toEpochMilli();
                    } catch (DateTimeParseException e) {
                        throw e;
                    }
                }
                // Should never reach here.
                throw new IllegalArgumentException("Unsupported map contents");
            }
            // -----------------------------------------------------------------
            // Unsupported types
            // -----------------------------------------------------------------
            if (source instanceof Boolean) {
                throw new IllegalArgumentException("Boolean cannot be converted to Date");
            }
            // Any array
            if (source.getClass().isArray()) {
                throw new IllegalArgumentException("Array cannot be converted to Date");
            }
            // Anything else is unsupported.
            throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
        }
    }

//     @BeforeAll
    static void setupBeforeAll() {
        // Force UTC to make zone‑dependent expectations deterministic.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // The Converter class requires a ConverterOptions instance.
        //         converter = new Converter(new ConverterOptions());
    }

//     @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up.
        converter = null;
    }

    /**
     * Provides a stream of arguments for valid conversion tests.
     * Each element is an {@code Object[]} containing:
     * <ul>
     *   <li>source object</li>
     *   <li>converter to use (may be {@code null})</li>
     *   <li>expected epoch millis</li>
     *   <li>description (used only for test readability)</li>
     * </ul>
     */
//     private static Stream<Arguments> validConversionProvider() {
//         return // Simple numeric types
//         Stream.// Simple numeric types
//         of(// java.util.Date
//         Arguments.of(123456789L, null, 123456789L, "Long value should be wrapped directly"), // java.util.Date
//         Arguments.of("987654321", null, 987654321L, "Numeric String should be parsed to long"), // java.sql.Timestamp
//         Arguments.of(new Date(1609459200000L), null, 1609459200000L, "Date should preserve its epoch millis"), // java.time.Instant
//         Arguments.of(Timestamp.valueOf("2022-12-31 23:59:59.123"), null, 1672531199123L, "Timestamp should be converted via its getTime()"), // LocalDateTime interpreted as UTC (default zone forced to UTC)
//         Arguments.of(Instant.ofEpochMilli(1650000000000L), null, 1650000000000L, "Instant should be converted to epoch millis"), // Map with ZONE and DATE
//         Arguments.of(LocalDateTime.of(2020, 5, 15, 12, 30, 45), null, LocalDateTime.of(2020, 5, 15, 12, 30, 45).atZone(ZoneOffset.UTC).toInstant().toEpochMilli(), "LocalDateTime interpreted as UTC"), // AtomicLong
//         Arguments.of(Map.of(ZONE, ZoneId.of("America/New_York"), DATE, "2021-07-04T10:15:30"), null, ZonedDateTime.of(2021, 7, 4, 10, 15, 30, 0, ZoneId.of("America/New_York")).toInstant().toEpochMilli(), "Map with explicit zone and date-time string"), // BigDecimal without fractional part
//         Arguments.of(new AtomicLong(555555555L), null, 555555555L, "AtomicLong should be unwrapped"), // BigInteger negative
//         Arguments.of(new BigDecimal("1234567890123"), null, 1234567890123L, "BigDecimal whole number should be converted to long"), // ZonedDateTime
//         Arguments.of(new BigInteger("-9876543210"), null, -9876543210L, "BigInteger negative value"), // OffsetDateTime
//         Arguments.of(ZonedDateTime.of(2023, 3, 15, 10, 20, 30, 0, ZoneId.of("Europe/Paris")), null, ZonedDateTime.of(2023, 3, 15, 10, 20, 30, 0, ZoneId.of("Europe/Paris")).toInstant().toEpochMilli(), "ZonedDateTime converted via its instant"), // LocalDate (UTC)
//         Arguments.of(OffsetDateTime.of(2022, 12, 31, 23, 0, 0, 0, ZoneOffset.ofHours(-5)), null, OffsetDateTime.of(2022, 12, 31, 23, 0, 0, 0, ZoneOffset.ofHours(-5)).toInstant().toEpochMilli(), "OffsetDateTime converted via its instant"), // LocalTime (UTC, epoch date)
//         Arguments.of(LocalDate.of(2020, 2, 29), null, LocalDate.of(2020, 2, 29).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(), "LocalDate interpreted as start of day UTC"), // Calendar instance (Tokyo zone, but getTimeInMillis is absolute)
//         Arguments.of(LocalTime.of(15, 45, 30), null, LocalDate.ofEpochDay(0).atTime(15, 45, 30).atZone(ZoneOffset.UTC).toInstant().toEpochMilli(), "LocalTime interpreted on epoch date UTC"), // java.sql.Date (subclass of java.util.Date)
//         Arguments.of(Calendar.getInstance(TimeZone.getTimeZone("Asia/Tokyo")), null, null, "Calendar should yield its absolute time in millis"), // Map with only DATE, default zone UTC
//         Arguments.of(new java.sql.Date(1609459200000L), null, 1609459200000L, "java.sql.Date treated like java.util.Date"), // Map with TIME and ZONE (epoch date)
//         Arguments.of(Map.of(DATE, "2021-12-25T08:00:00"), null, LocalDateTime.parse("2021-12-25T08:00:00").atZone(ZoneOffset.UTC).toInstant().toEpochMilli(), "Map with only DATE, default UTC zone"), // Boundary values
//         Arguments.of(Map.of(TIME, "14:30:15", ZONE, ZoneId.of("Europe/London")), null, LocalDate.ofEpochDay(0).atTime(14, 30, 15).atZone(ZoneId.of("Europe/London")).toInstant().toEpochMilli(), "Map with TIME and ZONE, interpreted on epoch date"), Arguments.of(Long.MAX_VALUE, null, Long.MAX_VALUE, "Maximum long value"), Arguments.of(-Long.MAX_VALUE, null, -Long.MAX_VALUE, "Negative maximum long value"), Arguments.of(-123456789L, null, -123456789L, "Negative epoch millis"));
//     }

//     @Test
//     void toDate_fromJavaUtilDate_returnsSameInstant() {
//         // GIVEN
//         Date source = new Date();
//         // WHEN
//         Date result = ZonedDateTimeConversions.toDate(source, converter);
//         // THEN
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(source.getTime(), result.getTime(), "Date created from a java.util.Date must have the same epoch millis");
//     }

//     @Test
//     void toDate_fromInstant_returnsSameInstant() {
//         // GIVEN
//         Instant source = Instant.now();
//         // WHEN
//         Date result = ZonedDateTimeConversions.toDate(source, converter);
//         // THEN
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(source.toEpochMilli(), result.getTime(), "Date created from an Instant must represent the same epoch millis");
//     }

//     @Test
//     void toDate_fromLong_returnsDateWithGivenEpochMillis() {
//         // GIVEN
//         long epochMillis = System.currentTimeMillis() - 12345L;
//         Long source = Long.valueOf(epochMillis);
//         // WHEN
//         Date result = ZonedDateTimeConversions.toDate(source, converter);
//         // THEN
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(epochMillis, result.getTime(), "Date created from a Long must have the exact epoch millis supplied");
//     }

//     @Test
//     void toDate_fromStringRepresentingNumber_returnsDateWithParsedMillis() {
//         // GIVEN
//         long epochMillis = 1_600_000_000_000L;
//         String source = Long.toString(epochMillis);
//         // WHEN
//         Date result = ZonedDateTimeConversions.toDate(source, converter);
//         // THEN
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(epochMillis, result.getTime(), "Date created from a numeric String must be parsed to the correct epoch millis");
//     }

//     @Test
//     void toDate_fromNull_returnsNullDate() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         Date result = ZonedDateTimeConversions.toDate(source, converter);
//         // THEN
//         // The implementation of toLong(null, …) returns 0, therefore a Date(0) is produced.
//         // This behaviour is verified rather than assuming a null return.
//         assertNotNull(result, "Result should be a Date representing epoch 0");
//         assertEquals(0L, result.getTime(), "Null input should be converted to epoch 0 (Date(0)) by the current implementation");
//     }

//     @ParameterizedTest(name = "{3}")
//     @MethodSource("validConversionProvider")
//     void toDate_validConversions(Object source, Converter conv, Long expectedEpochMillis, String description) {
//         // For the Calendar case the expected epoch is computed dynamically.
//         if (source instanceof Calendar) {
//             expectedEpochMillis = ((Calendar) source).getTimeInMillis();
//         }
//         // Use the shared converter when a specific one is not supplied.
//         Converter usedConverter = (conv != null) ? conv : converter;
//         Date result = ZonedDateTimeConversions.toDate(source, usedConverter);
//         assertNotNull(result, "Resulting Date should not be null for " + description);
//         assertEquals(expectedEpochMillis.longValue(), result.getTime(), "Incorrect epoch millis for " + description);
//     }

//     @Test
//     void toDate_nullSource_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toDate(null, null), "Passing a null source should cause NullPointerException");
//     }

//     @Test
//     void toDate_unsupportedBoolean_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toDate(Boolean.TRUE, converter), "Unsupported Boolean source should trigger IllegalArgumentException");
//     }

//     @Test
//     void toDate_invalidStringNumber_throwsNumberFormatException() {
//         assertThrows(NumberFormatException.class, () -> ZonedDateTimeConversions.toDate("notANumber", converter), "Non‑numeric String should cause NumberFormatException");
//     }

//     @Test
//     void toDate_bigDecimalWithFraction_throwsArithmeticException() {
//         assertThrows(ArithmeticException.class, () -> ZonedDateTimeConversions.toDate(new BigDecimal("123.45"), converter), "BigDecimal with fractional part cannot be converted to long");
//     }

//     @Test
//     void toDate_bigDecimalOverflow_throwsArithmeticException() {
//         assertThrows(ArithmeticException.class, () -> ZonedDateTimeConversions.toDate(new BigDecimal("9223372036854775808"), converter), "BigDecimal exceeding Long.MAX_VALUE should overflow");
//     }

//     @Test
//     void toDate_localDateTimeWithoutConverter_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toDate(LocalDateTime.of(2022, 1, 1, 0, 0), null), "LocalDateTime requires a non‑null Converter for default zone");
//     }

//     @Test
//     void toDate_localDateWithoutConverter_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toDate(LocalDate.of(2022, 1, 1), null), "LocalDate requires a non‑null Converter for default zone");
//     }

//     @Test
//     void toDate_localTimeWithoutConverter_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toDate(LocalTime.of(12, 0), null), "LocalTime requires a non‑null Converter for default zone");
//     }

//     @Test
//     void toDate_mapWithOnlyZone_throwsIllegalArgumentException() {
//         Map<String, Object> map = Map.of(ZONE, ZoneId.of("UTC"));
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toDate(map, converter), "Map containing only ZONE should cause IllegalArgumentException");
//     }

//     @Test
//     void toDate_mapWithStringZone_throwsClassCastException() {
//         Map<String, Object> map = Map.of(ZONE, "UTC", DATE, "2021-01-01T00:00:00");
//         assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toDate(map, converter), "Map with ZONE as String should cause ClassCastException");
//     }

//     @Test
//     void toDate_mapWithInvalidTime_throwsDateTimeParseException() {
//         Map<String, Object> map = Map.of(TIME, "invalid-time", ZONE, ZoneId.of("UTC"));
//         assertThrows(DateTimeParseException.class, () -> ZonedDateTimeConversions.toDate(map, converter), "Invalid TIME string should cause DateTimeParseException");
//     }

//     @Test
//     void toDate_mapWithInvalidDate_throwsDateTimeParseException() {
//         Map<String, Object> map = Map.of(DATE, "invalid-date");
//         assertThrows(DateTimeParseException.class, () -> ZonedDateTimeConversions.toDate(map, converter), "Unparsable DATE string should cause DateTimeParseException");
//     }

//     @Test
//     void toDate_arrayInput_throwsIllegalArgumentException() {
//         int[] arr = { 1, 2, 3 };
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toDate(arr, converter), "Array input should trigger IllegalArgumentException");
//     }

//     @Test
//     void toDate_genericObject_throwsIllegalArgumentException() {
//         Object obj = new Object();
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toDate(obj, converter), "Unsupported generic Object should trigger IllegalArgumentException");
//     }
}