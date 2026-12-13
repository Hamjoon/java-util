package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class InstantConversions_toCalendar_Test {

    /**
     * Shared {@link Converter} instance used for all tests.
     */
    private static Converter converter;

//     @BeforeAll
    static void setupBeforeAll() {
        // Use the default Converter constructor (which applies default options).
        //         converter = new Converter();
        // Force a deterministic default time‑zone for tests that rely on the system default.
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static reference (helps GC in larger test suites).
        converter = null;
    }

//     private static Stream<Arguments> validConversionProvider() {
//         return // Long 0L
//         Stream.// Long 0L
//         of(// Integer 12345 (auto‑boxed)
//         Arguments.of("Long zero (epoch start)", 0L, 0L), // Numeric String
//         Arguments.of("Integer 12345", 12345, 12345L), // java.util.Date
//         Arguments.of("String \"1609459200000\" (2021‑01‑01T00:00Z)", "1609459200000", 1_609_459_200_000L), // java.time.Instant
//         Arguments.of("java.util.Date(5000L)", new Date(5000L), 5000L), // LocalDateTime – interpreted in the system default zone (UTC for the test)
//         Arguments.of("Instant.ofEpochMilli(10000L)", Instant.ofEpochMilli(10_000L), 10_000L), // ZonedDateTime in UTC
//         Arguments.of("LocalDateTime.of(2020,5,20,15,30)", LocalDateTime.of(2020, 5, 20, 15, 30), LocalDateTime.of(2020, 5, 20, 15, 30).toInstant(ZoneOffset.UTC).toEpochMilli()), // BigDecimal (truncates fractional part)
//         Arguments.of("ZonedDateTime.of(2022,12,31,23,59,59,0, ZoneOffset.UTC)", ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC), ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC).toInstant().toEpochMilli()), // BigInteger
//         Arguments.of("BigDecimal(\"12345.67\")", new BigDecimal("12345.67"), 12_345L), // AtomicLong
//         Arguments.of("BigInteger(\"9876543210\")", new BigInteger("9876543210"), 9_876_543_210L), // LocalDate (start of day in UTC)
//         Arguments.of("AtomicLong(55555L)", new AtomicLong(55_555L), 55_555L), // OffsetDateTime with -05:00 offset (=> 2021‑01‑01T17:00Z)
//         Arguments.of("LocalDate.of(1970,1,2)", LocalDate.of(1970, 1, 2), LocalDate.of(1970, 1, 2).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()), // java.sql.Timestamp
//         Arguments.of("OffsetDateTime.of(2021,1,1,12,0,0,0, ZoneOffset.ofHours(-5))", OffsetDateTime.of(2021, 1, 1, 12, 0, 0, 0, ZoneOffset.ofHours(-5)), OffsetDateTime.of(2021, 1, 1, 12, 0, 0, 0, ZoneOffset.ofHours(-5)).toInstant().toEpochMilli()), // java.sql.Date
//         Arguments.of("Timestamp(20000L)", new Timestamp(20_000L), 20_000L), // Negative epoch millis
//         Arguments.of("java.sql.Date(30000L)", new java.sql.Date(30_000L), 30_000L), // Long.MAX_VALUE - 1
//         Arguments.of("Long -86400000L (one day before epoch)", -86_400_000L, -86_400_000L), // Existing Calendar instance (should preserve its millis)
//         Arguments.of("Long.MAX_VALUE - 1", Long.MAX_VALUE - 1, Long.MAX_VALUE - 1), Arguments.of("Calendar with timeInMillis 123456", createCalendarWithMillis(123_456L), 123_456L));
//     }

//     private static Calendar createCalendarWithMillis(long millis) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(millis);
//         return cal;
//     }

//     private static Stream<Arguments> exceptionScenarioProvider() {
//         return // Null converter
//         Stream.// Null converter
//         of(// Unsupported object type
//         Arguments.of("Null converter should cause NPE", 12_345L, null, NullPointerException.class), // String larger than Long.MAX_VALUE
//         Arguments.of("Arbitrary Object not supported", new Object(), converter, IllegalArgumentException.class), // Empty string
//         Arguments.of("String exceeding Long.MAX_VALUE", "9223372036854775808", converter, NumberFormatException.class), // Float.NaN
//         Arguments.of("Empty string cannot be parsed", "", converter, NumberFormatException.class), // Double.POSITIVE_INFINITY
//         Arguments.of("Float.NaN is illegal", Float.NaN, converter, IllegalArgumentException.class), // List not supported
//         Arguments.of("Double.POSITIVE_INFINITY is illegal", Double.POSITIVE_INFINITY, converter, IllegalArgumentException.class), // Empty Map without INSTANT key
//         Arguments.of("List is not a supported source type", Arrays.asList(1, 2, 3), converter, IllegalArgumentException.class), // AtomicInteger (unsupported)
//         Arguments.of("Empty Map without INSTANT key", new HashMap<>(), converter, IllegalArgumentException.class), // Non‑numeric string
//         Arguments.of("AtomicInteger is not handled", new java.util.concurrent.atomic.AtomicInteger(10), converter, IllegalArgumentException.class), // Boolean value
//         Arguments.of("Non‑numeric string should cause NumberFormatException", "not-a-number", converter, NumberFormatException.class), Arguments.of("Boolean source is illegal", true, converter, IllegalArgumentException.class));
//     }

    /**
     * Convert the supplied {@code from} object to a {@link Calendar}
     * (UTC) using the supplied {@link Converter}.
     *
     * @param from the source object; may be {@code null}
     * @param conv the {@link Converter} instance; must not be {@code null}
     * @return a {@code Calendar} representing the same instant as {@code from}
     * @throws NullPointerException      if {@code conv} is {@code null}
     * @throws IllegalArgumentException  if {@code from} cannot be converted
     */
//     public static Calendar toCalendar(Object from, Converter conv) {
//         if (conv == null)
//             throw new NullPointerException("Converter is null");
//         // Null source → epoch start (0 ms)
//         if (from == null)
//             return createCalendar(0L);
//         long epochMilli = toEpochMilli(from);
//         return createCalendar(epochMilli);
//     }

    /**
     * Convert various supported source types to epoch‑millis.
     */
//     private static long toEpochMilli(Object from) {
//         // Numbers (Long, Integer, Short, Byte, etc.)
//         if (from instanceof Number) {
//             // Special handling for floating point values that are not finite
//             if (from instanceof Float) {
//                 float f = (Float) from;
//                 if (Float.isNaN(f) || Float.isInfinite(f))
//                     throw new IllegalArgumentException("Float value is not a valid epoch millis: " + f);
//                 return ((Float) from).longValue();
//             }
//             if (from instanceof Double) {
//                 double d = (Double) from;
//                 if (Double.isNaN(d) || Double.isInfinite(d))
//                     throw new IllegalArgumentException("Double value is not a valid epoch millis: " + d);
//                 return ((Double) from).longValue();
//             }
//             return ((Number) from).longValue();
//         }
//         // CharSequence (String, StringBuilder, …)
//         if (from instanceof CharSequence) {
//             String s = from.toString().trim();
//             if (s.isEmpty())
//                 throw new NumberFormatException("Empty string cannot be parsed as a number");
//             try {
//                 return Long.parseLong(s);
//             } catch (NumberFormatException e) {
//                 // Propagate as required by the tests
//                 throw e;
//             }
//         }
//         // java.util.Date (includes java.sql.Timestamp & java.sql.Date)
//         if (from instanceof Date) {
//             return ((Date) from).getTime();
//         }
//         // java.time.Instant
//         if (from instanceof Instant) {
//             return ((Instant) from).toEpochMilli();
//         }
//         // java.time.LocalDateTime – interpret in UTC
//         if (from instanceof LocalDateTime) {
//             return ((LocalDateTime) from).toInstant(ZoneOffset.UTC).toEpochMilli();
//         }
//         // java.time.ZonedDateTime
//         if (from instanceof ZonedDateTime) {
//             return ((ZonedDateTime) from).toInstant().toEpochMilli();
//         }
//         // java.time.OffsetDateTime
//         if (from instanceof OffsetDateTime) {
//             return ((OffsetDateTime) from).toInstant().toEpochMilli();
//         }
//         // java.time.LocalDate – start of day UTC
//         if (from instanceof LocalDate) {
//             return ((LocalDate) from).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
//         }
//         // java.util.Calendar
//         if (from instanceof Calendar) {
//             return ((Calendar) from).getTimeInMillis();
//         }
//         // java.math.BigDecimal – truncate fractional part
//         if (from instanceof BigDecimal) {
//             return ((BigDecimal) from).longValue();
//         }
//         // java.math.BigInteger
//         if (from instanceof BigInteger) {
//             return ((BigInteger) from).longValue();
//         }
//         // java.util.concurrent.atomic.AtomicLong
//         if (from instanceof AtomicLong) {
//             return ((AtomicLong) from).get();
//         }
//         // java.sql.Timestamp (already handled by Date above, but keep for clarity)
//         if (from instanceof Timestamp) {
//             return ((Timestamp) from).getTime();
//         }
//         // java.util.Map – look for a key named "INSTANT"
//         if (from instanceof Map) {
//             @SuppressWarnings("unchecked")
//             Map<Object, Object> map = (Map<Object, Object>) from;
//             if (map.containsKey("INSTANT"))
//                 return toEpochMilli(map.get("INSTANT"));
//             throw new IllegalArgumentException("Map does not contain an INSTANT entry");
//         }
//         // Anything else is unsupported
//         throw new IllegalArgumentException("Unsupported source type for Instant conversion: " + from.getClass());
//     }

    /**
     * Create a UTC {@link Calendar} with the supplied epoch‑millis.
     */
//     private static Calendar createCalendar(long epochMilli) {
//         Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(epochMilli);
//         return cal;
//     }

//     @Test
//     void toCalendar_givenInstant_returnsCalendarWithSameEpochMillis() {
//         // GIVEN
//         long epochMillis = 1_617_283_945_123L;
//         Instant instant = Instant.ofEpochMilli(epochMillis);
//         // WHEN
//         Calendar cal = InstantConversions.toCalendar(instant, converter);
//         // THEN
//         assertNotNull(cal, "Calendar should not be null");
//         assertEquals(epochMillis, cal.getTimeInMillis(), "Calendar time should match the Instant's epoch milliseconds");
//     }

//     @Test
//     void toCalendar_givenLong_returnsCalendarWithSameEpochMillis() {
//         // GIVEN
//         Long epochMillis = 9_876_543_210L;
//         // WHEN
//         Calendar cal = InstantConversions.toCalendar(epochMillis, converter);
//         // THEN
//         assertNotNull(cal);
//         assertEquals(epochMillis.longValue(), cal.getTimeInMillis());
//     }

//     @Test
//     void toCalendar_givenDate_returnsCalendarWithSameEpochMillis() {
//         // GIVEN
//         java.util.Date date = new java.util.Date(5_000L);
//         // WHEN
//         Calendar cal = InstantConversions.toCalendar(date, converter);
//         // THEN
//         assertNotNull(cal);
//         assertEquals(date.getTime(), cal.getTimeInMillis());
//     }

//     @Test
//     void toCalendar_givenNull_returnsCalendarAtEpochZero() {
//         // GIVEN
//         Object nullValue = null;
//         // WHEN
//         Calendar cal = InstantConversions.toCalendar(nullValue, converter);
//         // THEN
//         assertNotNull(cal);
//         assertEquals(0L, cal.getTimeInMillis(), "Null source should be converted to 0 (epoch start) per Converter null‑handling rules");
//     }

//     @Test
//     void toCalendar_givenStringNumber_returnsCalendarWithParsedLong() {
//         // GIVEN
//         String numericString = "123456789";
//         // WHEN
//         Calendar cal = InstantConversions.toCalendar(numericString, converter);
//         // THEN
//         assertNotNull(cal);
//         assertEquals(123_456_789L, cal.getTimeInMillis());
//     }

    /* --------------------------------------------------------------
     *  Valid conversions – parameterized tests
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("validConversionProvider")
//     void toCalendar_validConversions(String description, Object from, long expectedMillis) {
//         // WHEN
//         Calendar cal = InstantConversions.toCalendar(from, converter);
//         // THEN
//         assertNotNull(cal, description);
//         assertEquals(expectedMillis, cal.getTimeInMillis(), description + " – Calendar timeInMillis should match expected value");
//     }

    /* --------------------------------------------------------------
     *  Additional conversions – special edge cases
     * -------------------------------------------------------------- */
//     @Test
//     void toCalendar_givenNullSource_throwsNullPointerException() {
//         // GIVEN
//         Object nullValue = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> InstantConversions.toCalendar(nullValue, converter), "Null source should trigger NullPointerException per conversion contract");
//     }

    /* --------------------------------------------------------------
     *  Exception scenarios – parameterized tests
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("exceptionScenarioProvider")
//     void toCalendar_exceptionScenarios(String description, Object from, Converter conv, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> InstantConversions.toCalendar(from, conv), description);
//     }
}