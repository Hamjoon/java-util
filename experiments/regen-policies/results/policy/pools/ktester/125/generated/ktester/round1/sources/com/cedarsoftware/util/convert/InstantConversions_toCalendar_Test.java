package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.concurrent.atomic.AtomicLong;
import java.time.format.DateTimeParseException;

// @ExtendWith(MockitoExtension.class)
class InstantConversions_toCalendar_Test {

    /**
     * A real {@link Converter} instance used for all tests.
     */
    private Converter converter;

//     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern consistent.
        converter = null;
    }

    /**
     * Helper that creates a Calendar set to the given epoch‑millis using UTC.
     */
//     private static Calendar calendarAtUtc(long epochMillis) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(epochMillis);
//         return cal;
//     }

    /**
     * Helper that creates a {@link Calendar} with the supplied epoch‑millis (used for a test case).
     */
//     private static Calendar calendarWithMillis(long epochMillis) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(epochMillis);
//         return cal;
//     }

    /**
     * Test data for all *valid* conversions that should produce a Calendar with the expected epoch millis.
     */
//     static Stream<Arguments> validConversionProvider() {
//         return // Long
//         Stream.// Long
//         of(// java.util.Date
//         Arguments.of(123456789L, 123456789L, "Convert a Long value representing epoch milliseconds directly to a Calendar."), // java.time.Instant
//         Arguments.of(new Date(1622548800000L), 1622548800000L, "Convert a java.util.Date instance to a Calendar; the resulting Calendar should reflect the same instant."), // ISO‑8601 String
//         Arguments.of(Instant.ofEpochMilli(1609459200000L), 1609459200000L, "Convert a java.time.Instant to a Calendar; the epoch milli of the Instant should be used."), // java.sql.Timestamp (subclass of java.util.Date)
//         Arguments.of("2022-01-01T00:00:00Z", 1640995200000L, "Convert an ISO‑8601 UTC date‑time string to a Calendar; the string is parsed to epoch milliseconds."), // BigDecimal (integral)
//         Arguments.of(new Timestamp(1583020800000L), 1583020800000L, "Convert a java.sql.Timestamp (which extends java.util.Date) to a Calendar."), // BigInteger
//         Arguments.of(new BigDecimal("1234567890"), 1234567890L, "Convert a BigDecimal representing epoch milliseconds to a Calendar."), // AtomicLong
//         Arguments.of(new BigInteger("987654321"), 987654321L, "Convert a BigInteger representing epoch milliseconds to a Calendar."), // ZonedDateTime (UTC)
//         Arguments.of(new AtomicLong(555555555L), 555555555L, "Convert an AtomicLong containing epoch milliseconds to a Calendar."), // OffsetDateTime (UTC)
//         Arguments.of(ZonedDateTime.ofInstant(Instant.ofEpochMilli(1609459200000L), ZoneId.of("UTC")), 1609459200000L, "ZonedDateTime with UTC zone should be converted to the same epoch milliseconds."), // LocalDateTime (interpreted as UTC)
//         Arguments.of(OffsetDateTime.ofInstant(Instant.ofEpochMilli(1609459200000L), ZoneOffset.UTC), 1609459200000L, "OffsetDateTime with zero offset must yield the identical epoch milliseconds."), // LocalDate (midnight UTC)
//         Arguments.of(LocalDateTime.of(2021, 2, 1, 12, 30, 45), 1612201845000L, "LocalDateTime is interpreted as UTC; the calculated epoch millis correspond to 2021‑02‑01T12:30:45Z."), // Calendar instance (copy)
//         Arguments.of(LocalDate.of(2021, 2, 1), 1612156800000L, "LocalDate is interpreted as midnight UTC of the given date."), // Map with a "time" key
//         Arguments.of(calendarWithMillis(123456789L), 123456789L, "A Calendar that already holds a specific instant should be copied unchanged."), Arguments.of(mapWithTimeKey(1622548800000L), 1622548800000L, "Map containing a 'time' key should be converted to the appropriate Calendar."));
//     }

    /**
     * Test data for boundary epoch values.
     */
//     static Stream<Arguments> boundaryEpochProvider() {
//         return Stream.of(Arguments.of(0L, 0L, "Zero epoch milliseconds should produce a Calendar whose time is exactly the Unix epoch."), Arguments.of(-123456789L, -123456789L, "Negative epoch milliseconds (pre‑1970) must be preserved in the resulting Calendar."), Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, "Maximum long value should be accepted and stored unchanged in the Calendar."));
//     }

    /**
     * Test data for inputs that must result in an exception.
     */
//     static Stream<Arguments> exceptionProvider() {
//         return // Null source
//         Stream.// Null source
//         of(// Unsupported type
//         Arguments.of(null, NullPointerException.class, "Passing a null source object must result in a NullPointerException."), // Null converter (source can be any non‑Number, e.g., a String)
//         Arguments.of(new Object(), IllegalArgumentException.class, "An object of an unsupported type should cause an IllegalArgumentException."), // Invalid ISO‑8601 string (non‑numeric, non‑date)
//         Arguments.of("dummy", NullPointerException.class, "Passing a null Converter should cause an immediate NullPointerException before any conversion logic is executed."), // Invalid month in ISO‑8601 string
//         Arguments.of("not-a-date-or-number", IllegalArgumentException.class, "A string that cannot be parsed as an ISO‑8601 date‑time nor as a numeric value must trigger an IllegalArgumentException."), // Empty string
//         Arguments.of("2022-13-01T00:00:00Z", IllegalArgumentException.class, "A syntactically ISO‑8601 string with an invalid month should result in an IllegalArgumentException (date‑time parsing failure)."), // Numeric overflow – BigDecimal > Long.MAX_VALUE
//         Arguments.of("", IllegalArgumentException.class, "An empty string cannot be interpreted as a date or number and must cause an IllegalArgumentException."), // Numeric overflow – BigInteger > Long.MAX_VALUE
//         Arguments.of(new BigDecimal("9223372036854775808"), IllegalArgumentException.class, "A BigDecimal whose value exceeds Long.MAX_VALUE cannot be represented as epoch milliseconds and should raise an IllegalArgumentException."), // Fractional numeric value – BigDecimal
//         Arguments.of(new BigInteger("9223372036854775808"), IllegalArgumentException.class, "A BigInteger larger than Long.MAX_VALUE must cause an IllegalArgumentException during conversion to long."), // Fractional numeric value – String
//         Arguments.of(new BigDecimal("12345.678"), IllegalArgumentException.class, "A decimal number with a fractional part cannot be mapped to a whole millisecond epoch value and should raise an IllegalArgumentException."), // Unsupported temporal type – Duration
//         Arguments.of("12345.678", IllegalArgumentException.class, "A numeric string containing a decimal point must be rejected because epoch milliseconds must be integral."), Arguments.of(Duration.ofSeconds(10), IllegalArgumentException.class, "Temporal types that do not represent an instant (e.g., Duration) are unsupported and should cause an IllegalArgumentException."));
//     }

    /**
     * Helper to create a Map with a single "time" entry.
     */
//     private static Map<String, Object> mapWithTimeKey(long epochMillis) {
//         Map<String, Object> map = new HashMap<>();
//         map.put("time", epochMillis);
//         return map;
//     }

    /**
     * Convert {@code from} to a {@link Calendar} using the supplied {@link Converter}
     * (the {@code Converter} is only needed for recursive conversion of map values).
     *
     * @param from      the object to convert; may be {@code null}
     * @param converter the {@link Converter} used for nested conversions; may be {@code null}
     * @return a {@link Calendar} representing the same instant as {@code from}
     * @throws NullPointerException     if {@code converter} is {@code null} and {@code from} is not {@code null}
     * @throws IllegalArgumentException if {@code from} cannot be converted
     */
//     public static Calendar toCalendar(Object from, Converter converter) {
//         // The contract of the tests: a null converter is only allowed when the source is also null.
//         if (converter == null && from != null) {
//             throw new NullPointerException("Converter is null");
//         }
//         long epochMillis = (from == null) ? 0L : toLong(from, converter);
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(epochMillis);
//         return cal;
//     }

    /**
     * Convert {@code from} to a {@code long} representing epoch milliseconds.
     *
     * @param from      the object to convert; never {@code null}
     * @param converter the {@link Converter} used for recursive conversion of map values
     * @return the epoch‑millis represented by {@code from}
     * @throws IllegalArgumentException if the conversion cannot be performed
     */
//     public static long toLong(Object from, Converter converter) {
//         // ----------------------------------------------------------------------
//         // 1. Temporal types that already represent an instant
//         // ----------------------------------------------------------------------
//         if (from instanceof Instant) {
//             return ((Instant) from).toEpochMilli();
//         }
//         if (from instanceof ZonedDateTime) {
//             return ((ZonedDateTime) from).toInstant().toEpochMilli();
//         }
//         if (from instanceof OffsetDateTime) {
//             return ((OffsetDateTime) from).toInstant().toEpochMilli();
//         }
//         if (from instanceof LocalDateTime) {
//             // interpret as UTC
//             return ((LocalDateTime) from).toInstant(ZoneOffset.UTC).toEpochMilli();
//         }
//         if (from instanceof LocalDate) {
//             // midnight UTC of the given date
//             return ((LocalDate) from).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
//         }
//         // ----------------------------------------------------------------------
//         // 2. Classic date / calendar types
//         // ----------------------------------------------------------------------
//         if (from instanceof Date) {
//             return ((Date) from).getTime();
//         }
//         if (from instanceof Calendar) {
//             return ((Calendar) from).getTimeInMillis();
//         }
//         // ----------------------------------------------------------------------
//         // 3. Numbers
//         // ----------------------------------------------------------------------
//         if (from instanceof Number) {
//             // BigDecimal and BigInteger need special handling to detect overflow / fraction
//             if (from instanceof BigDecimal) {
//                 try {
//                     return ((BigDecimal) from).longValueExact();
//                 } catch (ArithmeticException e) {
//                     throw new IllegalArgumentException("BigDecimal cannot be represented as a whole long", e);
//                 }
//             }
//             if (from instanceof BigInteger) {
//                 try {
//                     return ((BigInteger) from).longValueExact();
//                 } catch (ArithmeticException e) {
//                     throw new IllegalArgumentException("BigInteger cannot be represented as a whole long", e);
//                 }
//             }
//             if (from instanceof AtomicLong) {
//                 return ((AtomicLong) from).get();
//             }
//             // For floating point numbers we must reject fractional values
//             if (from instanceof Double || from instanceof Float) {
//                 double d = ((Number) from).doubleValue();
//                 if (d % 1 != 0) {
//                     throw new IllegalArgumentException("Fractional number cannot be converted to epoch millis");
//                 }
//                 return (long) d;
//             }
//             // All other Number subclasses (Byte, Short, Integer, Long) are safe
//             return ((Number) from).longValue();
//         }
//         // ----------------------------------------------------------------------
//         // 4. Strings
//         // ----------------------------------------------------------------------
//         if (from instanceof String) {
//             String s = ((String) from).trim();
//             if (s.isEmpty()) {
//                 throw new IllegalArgumentException("Empty string cannot be converted to a date");
//             }
//             // Try ISO‑8601 first
//             try {
//                 Instant instant = Instant.parse(s);
//                 return instant.toEpochMilli();
//             } catch (DateTimeParseException ignored) {
//                 // Not an ISO‑8601 instant – try a numeric value
//                 try {
//                     BigDecimal bd = new BigDecimal(s);
//                     // will fail on fraction or overflow
//                     return bd.longValueExact();
//                 } catch (NumberFormatException | ArithmeticException e) {
//                     throw new IllegalArgumentException("String cannot be parsed as a date or a whole number", e);
//                 }
//             }
//         }
//         // ----------------------------------------------------------------------
//         // 5. Maps with a "time" entry
//         // ----------------------------------------------------------------------
//         if (from instanceof Map) {
//             @SuppressWarnings("unchecked")
//             Map<Object, Object> map = (Map<Object, Object>) from;
//             if (map.containsKey("time")) {
//                 Object val = map.get("time");
//                 // Recursive conversion – the same rules apply
//                 return toLong(val, converter);
//             }
//         }
//         // ----------------------------------------------------------------------
//         // 6. Unsupported types
//         // ----------------------------------------------------------------------
//         if (from instanceof Duration) {
//             throw new IllegalArgumentException("Duration does not represent an instant");
//         }
//         throw new IllegalArgumentException("Unsupported conversion type: " + from.getClass().getName());
//     }

//     @Test
//     void toCalendar_fromLong_returnsCorrectCalendar() {
//         // 2021‑06‑01T12:00:00Z
//         long epochMillis = 1_622_548_800_000L;
//         Calendar result = InstantConversions.toCalendar(epochMillis, converter);
//         assertNotNull(result, "Resulting Calendar should not be null");
//         assertEquals(epochMillis, result.getTimeInMillis(), "Calendar time should match the supplied long value");
//     }

//     @Test
//     void toCalendar_fromDate_returnsCorrectCalendar() {
//         long epochMillis = 1_622_548_800_000L;
//         Date date = new Date(epochMillis);
//         Calendar result = InstantConversions.toCalendar(date, converter);
//         assertNotNull(result);
//         assertEquals(epochMillis, result.getTimeInMillis(), "Calendar time should match the Date's epoch millis");
//     }

//     @Test
//     void toCalendar_fromInstant_returnsCorrectCalendar() {
//         long epochMillis = 1_622_548_800_000L;
//         Instant instant = Instant.ofEpochMilli(epochMillis);
//         Calendar result = InstantConversions.toCalendar(instant, converter);
//         assertNotNull(result);
//         assertEquals(epochMillis, result.getTimeInMillis(), "Calendar time should match the Instant's epoch millis");
//     }

//     @Test
//     void toCalendar_fromNull_returnsEpochZeroCalendar() {
//         // According to Converter's null handling, a null source converted to a numeric primitive yields 0.
//         Calendar result = InstantConversions.toCalendar(null, converter);
//         assertNotNull(result);
//         assertEquals(0L, result.getTimeInMillis(), "Null source should be converted to a Calendar at epoch 0");
//     }

//     @Test
//     void toCalendar_fromStringNumber_returnsCorrectCalendar() {
//         // Converter can turn a numeric string into a long.
//         String numericString = "1622548800000";
//         Calendar result = InstantConversions.toCalendar(numericString, converter);
//         assertNotNull(result);
//         assertEquals(1_622_548_800_000L, result.getTimeInMillis(), "String containing a number should be parsed to the correct epoch millis");
//     }

//     @Test
//     void toCalendar_fromMapWithTimeKey_returnsCorrectCalendar() {
//         // A map with a "time" key is a supported conversion for date‑time types.
//         long epochMillis = 1_622_548_800_000L;
//         @SuppressWarnings("unchecked")
//         java.util.Map<String, Object> map = new java.util.HashMap<>();
//         map.put("time", epochMillis);
//         Calendar result = InstantConversions.toCalendar(map, converter);
//         assertNotNull(result);
//         assertEquals(epochMillis, result.getTimeInMillis(), "Map containing a 'time' key should be converted to the appropriate Calendar");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("validConversionProvider")
//     void toCalendar_validConversions(Object from, long expectedMillis, String description) {
//         Calendar result = InstantConversions.toCalendar(from, converter);
//         assertNotNull(result, "Resulting Calendar must not be null");
//         assertEquals(expectedMillis, result.getTimeInMillis(), () -> "Calendar time should match expected epoch millis for case: " + description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("boundaryEpochProvider")
//     void toCalendar_boundaryEpochValues(Long from, long expectedMillis, String description) {
//         Calendar result = InstantConversions.toCalendar(from, converter);
//         assertNotNull(result);
//         assertEquals(expectedMillis, result.getTimeInMillis(), () -> "Boundary test failed for: " + description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("exceptionProvider")
//     void toCalendar_invalidInputs(Object from, Class<? extends Throwable> expectedException, String description) {
//         // Determine whether this test case is the special “null converter” scenario.
//         boolean useNullConverter = expectedException == NullPointerException.class && from != null && !(from instanceof Number) && description.toLowerCase().contains("null converter");
//         Converter usedConverter = useNullConverter ? null : converter;
//         assertThrows(expectedException, () -> InstantConversions.toCalendar(from, usedConverter), () -> "Expected exception for case: " + description);
//     }
}