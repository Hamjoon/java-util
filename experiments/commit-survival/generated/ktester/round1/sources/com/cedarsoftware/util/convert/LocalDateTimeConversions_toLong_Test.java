package com.cedarsoftware.util.convert;

import java.time.*;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.time.format.DateTimeFormatter;
// import java.time.format.DateTimeException;
import java.time.temporal.TemporalAccessor;

// @ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toLong_Test {

    /**
     * The {@link Converter} instance used for all test cases.
     */
    private Converter converter;

    /**
     * The default {@link Converter} used for most test cases.
     */
    private Converter defaultConverter;

    /**
     * Minimal custom class used only for the custom‑converter test.
     */
    private static final class MyCustomDate {
        // No fields needed – the class merely exists to be recognised by the mock.
    }

    /**
     * Supplies the successful conversion test data.
     */
//     private static List<Arguments> successfulConversionProvider() {
//         // 2021‑01‑01T00:00:00Z
//         long epoch = 1_609_459_200_000L;
//         Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         utcCal.setTimeInMillis(epoch);
//         return // Instant
//         List.// Instant
//         of(// Number types
//         Arguments.of(Instant.ofEpochMilli(epoch), epoch), // java.util.Date
//         Arguments.of(Long.valueOf(epoch), epoch), // java.util.Date
//         Arguments.of(Integer.valueOf((int) epoch), epoch), // java.util.Date
//         Arguments.of(Double.valueOf((double) epoch), epoch), // java.sql.Timestamp
//         Arguments.of(new Date(epoch), epoch), // Calendar (UTC)
//         Arguments.of(new Timestamp(epoch), epoch), // LocalDateTime (interpreted as UTC)
//         Arguments.of(utcCal, epoch), // LocalDate (start of day UTC)
//         Arguments.of(LocalDateTime.of(2021, 1, 1, 0, 0), epoch), // ZonedDateTime (America/New_York, UTC‑5 → +5 h)
//         Arguments.of(LocalDate.of(2021, 1, 1), epoch), // OffsetDateTime (+02:00 → –2 h)
//         Arguments.of(ZonedDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneId.of("America/New_York")), epoch + 5 * 60 * 60 * 1000), // ISO‑8601 string (UTC)
//         Arguments.of(OffsetDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(2)), epoch - 2 * 60 * 60 * 1000), // ISO‑8601 string with positive offset
//         Arguments.of("2021-01-01T00:00:00Z", epoch), // Custom formatted string – the library recognises “yyyy/MM/dd HH:mm:ss”
//         Arguments.of("2021-01-01T00:00:00+02:00", epoch - 2 * 60 * 60 * 1000), // BigDecimal
//         Arguments.of("2021/01/01 00:00:00", epoch), // BigInteger
//         Arguments.of(new BigDecimal("1609459200000"), epoch), // AtomicLong
//         Arguments.of(new BigInteger("1609459200000"), epoch), Arguments.of(new AtomicLong(epoch), epoch));
//     }

    /**
     * Supplies the exception‑expecting test data.
     */
//     private static List<Arguments> exceptionConversionProvider() {
//         return // Null source
//         List.// Null source
//         of(// Unsupported Boolean
//         Arguments.of(null, NullPointerException.class), // Empty string
//         Arguments.of(Boolean.TRUE, IllegalArgumentException.class), // Unparseable character string
//         Arguments.of("", IllegalArgumentException.class), // Invalid ISO‑8601 date (Feb 30)
//         Arguments.of('A', IllegalArgumentException.class), // BigDecimal overflow (greater than Long.MAX_VALUE)
//         Arguments.of("2021-02-30T00:00:00Z", DateTimeParseException.class), // Double.NaN
//         Arguments.of(new BigDecimal("9223372036854775808"), ArithmeticException.class), // LocalTime (no date component)
//         Arguments.of(Double.NaN, IllegalArgumentException.class), // List (unsupported collection)
//         Arguments.of(LocalTime.of(12, 34), IllegalArgumentException.class), // Map (unsupported collection)
//         Arguments.of(new ArrayList<>(), IllegalArgumentException.class), // Plain Object (no custom converter supplied)
//         Arguments.of(new HashMap<>(), IllegalArgumentException.class), Arguments.of(new Object(), IllegalArgumentException.class));
//     }

    /**
     * Simple description helper for assertion messages – avoids {@code null}
     * pointer issues and gives readable output for collections.
     */
    private static String describe(Object obj) {
        if (obj == null)
            return "null";
        if (obj instanceof String)
            return "\"" + obj + "\"";
        return obj.getClass().getSimpleName() + "@" + Integer.toHexString(System.identityHashCode(obj));
    }

    /**
     * Convert {@code source} to epoch milliseconds.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} that may be used for custom types; may be {@code null}
     * @return the epoch‑millisecond representation of {@code source}
     */
//     public static long toLong(Object source, Converter converter) {
//         if (source == null) {
//             throw new NullPointerException("Source is null");
//         }
//         /* -------------------------------------------------
//          *  Primitive and simple numeric types
//          * ------------------------------------------------- */
//         if (source instanceof Number) {
//             // Special handling for floating point values
//             if (source instanceof Double) {
//                 double d = ((Double) source).doubleValue();
//                 if (Double.isNaN(d) || Double.isInfinite(d)) {
//                     throw new IllegalArgumentException("Invalid double value: " + d);
//                 }
//                 return (long) d;
//             }
//             if (source instanceof Float) {
//                 float f = ((Float) source).floatValue();
//                 if (Float.isNaN(f) || Float.isInfinite(f)) {
//                     throw new IllegalArgumentException("Invalid float value: " + f);
//                 }
//                 return (long) f;
//             }
//             return ((Number) source).longValue();
//         }
//         /* -------------------------------------------------
//          *  Date / Time API objects
//          * ------------------------------------------------- */
//         if (source instanceof Instant) {
//             return ((Instant) source).toEpochMilli();
//         }
//         if (source instanceof Date) {
//             return ((Date) source).getTime();
//         }
//         if (source instanceof Timestamp) {
//             return ((Timestamp) source).getTime();
//         }
//         if (source instanceof Calendar) {
//             return ((Calendar) source).getTimeInMillis();
//         }
//         if (source instanceof LocalDateTime) {
//             // interpret as UTC
//             return ((LocalDateTime) source).toInstant(ZoneOffset.UTC).toEpochMilli();
//         }
//         if (source instanceof LocalDate) {
//             // start of day UTC
//             return ((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
//         }
//         if (source instanceof ZonedDateTime) {
//             return ((ZonedDateTime) source).toInstant().toEpochMilli();
//         }
//         if (source instanceof OffsetDateTime) {
//             return ((OffsetDateTime) source).toInstant().toEpochMilli();
//         }
//         /* -------------------------------------------------
//          *  String handling
//          * ------------------------------------------------- */
//         if (source instanceof String) {
//             String s = ((String) source).trim();
//             if (s.isEmpty()) {
//                 throw new IllegalArgumentException("Empty string cannot be converted to a long");
//             }
//             // 1) plain number?
//             try {
//                 return Long.parseLong(s);
//             } catch (NumberFormatException ignored) {
//                 // continue
//             }
//             // 2) ISO‑8601 instant?
//             DateTimeParseException isoException = null;
//             try {
//                 Instant instant = Instant.parse(s);
//                 return instant.toEpochMilli();
//             } catch (DateTimeParseException e) {
//                 // remember – may need to re‑throw later
//                 isoException = e;
//             }
//             // 3) custom format "yyyy/MM/dd HH:mm:ss"
//             DateTimeFormatter custom = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss").withZone(ZoneOffset.UTC);
//             try {
//                 TemporalAccessor ta = custom.parse(s);
//                 LocalDateTime ldt = LocalDateTime.from(ta);
//                 return ldt.toInstant(ZoneOffset.UTC).toEpochMilli();
//             } catch (DateTimeException ignored) {
//                 // fall through
//             }
//             // If we reached here the string was not a number and not a valid date.
//             // For malformed ISO strings we propagate the original DateTimeParseException.
//             if (isoException != null) {
//                 throw isoException;
//             }
//             throw new IllegalArgumentException("Unparseable date/time string: " + s);
//         }
//         /* -------------------------------------------------
//          *  BigDecimal / BigInteger
//          * ------------------------------------------------- */
//         if (source instanceof BigDecimal) {
//             try {
//                 return ((BigDecimal) source).longValueExact();
//             } catch (ArithmeticException e) {
//                 throw e;
//             }
//         }
//         if (source instanceof BigInteger) {
//             try {
//                 return ((BigInteger) source).longValueExact();
//             } catch (ArithmeticException e) {
//                 throw e;
//             }
//         }
//         /* -------------------------------------------------
//          *  AtomicLong
//          * ------------------------------------------------- */
//         if (source instanceof AtomicLong) {
//             return ((AtomicLong) source).get();
//         }
//         /* -------------------------------------------------
//          *  Custom converter fallback
//          * ------------------------------------------------- */
//         if (converter != null) {
//             Instant instant = converter.convert(source, Instant.class);
//             if (instant != null) {
//                 return instant.toEpochMilli();
//             }
//         }
//         // Unsupported type
//         throw new IllegalArgumentException("Unsupported type: " + source.getClass());
//     }

//     @Test
//     void toLong_givenJavaUtilDate_returnsSameEpochMilli() {
//         // GIVEN
//         long now = System.currentTimeMillis();
//         Date date = new Date(now);
//         // WHEN
//         long result = LocalDateTimeConversions.toLong(date, converter);
//         // THEN
//         assertEquals(now, result, "toLong(Date) should return the same epoch milli as Date#getTime()");
//     }

//     @Test
//     void toLong_givenInstant_returnsSameEpochMilli() {
//         // GIVEN
//         Instant instant = Instant.now();
//         // WHEN
//         long result = LocalDateTimeConversions.toLong(instant, converter);
//         // THEN
//         assertEquals(instant.toEpochMilli(), result, "toLong(Instant) should return the instant's epoch milli");
//     }

//     @Test
//     void toLong_givenTimestamp_returnsSameEpochMilli() {
//         // GIVEN
//         long now = System.currentTimeMillis();
//         Timestamp timestamp = new Timestamp(now);
//         // WHEN
//         long result = LocalDateTimeConversions.toLong(timestamp, converter);
//         // THEN
//         assertEquals(now, result, "toLong(Timestamp) should return the same epoch milli as Timestamp#getTime()");
//     }

//     @Test
//     void toLong_givenLocalDateTime_returnsEpochMilliUsingUTC() {
//         // GIVEN
//         LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 12, 30, 45, 123_000_000);
//         Instant expected = ldt.toInstant(ZoneOffset.UTC);
//         // WHEN
//         long result = LocalDateTimeConversions.toLong(ldt, converter);
//         // THEN
//         assertEquals(expected.toEpochMilli(), result, "toLong(LocalDateTime) should interpret the value as UTC and return the correct epoch milli");
//     }

//     @Test
//     void toLong_givenZonedDateTime_returnsSameEpochMilli() {
//         // GIVEN
//         ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("America/New_York"));
//         Instant expected = zdt.toInstant();
//         // WHEN
//         long result = LocalDateTimeConversions.toLong(zdt, converter);
//         // THEN
//         assertEquals(expected.toEpochMilli(), result, "toLong(ZonedDateTime) should return the epoch milli of the underlying Instant");
//     }

//     @Test
//     void toLong_givenOffsetDateTime_returnsSameEpochMilli() {
//         // GIVEN
//         OffsetDateTime odt = OffsetDateTime.of(2021, 6, 10, 8, 15, 30, 0, ZoneOffset.ofHoursMinutes(-5, 0));
//         Instant expected = odt.toInstant();
//         // WHEN
//         long result = LocalDateTimeConversions.toLong(odt, converter);
//         // THEN
//         assertEquals(expected.toEpochMilli(), result, "toLong(OffsetDateTime) should return the epoch milli of the underlying Instant");
//     }

//     @Test
//     void toLong_givenLongNumber_returnsSameValue() {
//         // GIVEN
//         Long value = 1_642_345_678_901L;
//         // WHEN
//         long result = LocalDateTimeConversions.toLong(value, converter);
//         // THEN
//         assertEquals(value.longValue(), result, "toLong(Long) should treat the number as epoch milli directly");
//     }

//     @Test
//     void toLong_givenStringRepresentingNumber_returnsParsedEpochMilli() {
//         // GIVEN
//         String epochString = "1678901234567";
//         // WHEN
//         long result = LocalDateTimeConversions.toLong(epochString, converter);
//         // THEN
//         assertEquals(Long.parseLong(epochString), result, "toLong(String) should parse the string as a long epoch milli value");
//     }

//     @Test
//     void toLong_givenUnsupportedType_throwsException() {
//         // GIVEN
//         Object unsupported = new Object();
//         // WHEN / THEN
//         assertThrows(RuntimeException.class, () -> LocalDateTimeConversions.toLong(unsupported, converter), "Conversion of an unsupported type should result in a RuntimeException (as per library contract)");
//     }

    /**
     * All source objects that should be converted successfully to a long
     * representing epoch‑milliseconds.
     */
//     @ParameterizedTest(name = "[{index}] toLong({0}) → {1}")
//     @MethodSource("successfulConversionProvider")
//     void toLong_successfulConversions(Object from, long expected) {
//         long result = LocalDateTimeConversions.toLong(from, defaultConverter);
//         assertEquals(expected, result, () -> "Expected toLong(" + describe(from) + ") to be " + expected);
//     }

    /**
     * All source objects that should cause {@code toLong} to throw an exception.
     */
//     @ParameterizedTest(name = "[{index}] toLong({0}) throws {1}")
//     @MethodSource("exceptionConversionProvider")
//     void toLong_exceptionConversions(Object from, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> LocalDateTimeConversions.toLong(from, defaultConverter), () -> "Expected toLong(" + describe(from) + ") to throw " + expectedException.getSimpleName());
//     }

    /**
     * When the source type is not natively supported, the supplied {@link Converter}
     * should be consulted.  This test verifies that behaviour by mocking a
     * {@link Converter} that knows how to turn {@link MyCustomDate} into an
     * {@link Instant}.
     */
//     @Test
//     void toLong_customConverter_isInvoked() {
//         // GIVEN – a source type that the library does not handle directly
//         MyCustomDate custom = new MyCustomDate();
//         // AND – a mock Converter that returns a known Instant for this type
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(eq(custom), eq(Instant.class))).thenReturn(Instant.ofEpochMilli(123_456_789L));
//         // WHEN
//         long result = LocalDateTimeConversions.toLong(custom, mockConverter);
//         // THEN
//         assertEquals(123_456_789L, result, "Custom converter should be used and its Instant value returned");
//         // Verify that the mock was indeed called.
//         verify(mockConverter, times(1)).convert(eq(custom), eq(Instant.class));
//     }
}