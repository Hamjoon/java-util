package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicLong;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;

// @ExtendWith(MockitoExtension.class)
class DateConversions_toAtomicLong_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the test tidy.
        converter = null;
    }

//     private static Stream<Arguments> standardNumericProvider() {
//         return Stream.of(Arguments.of("Convert Integer to AtomicLong", 12345, 12345L), Arguments.of("Convert Long to AtomicLong", 9876543210L, 9876543210L), Arguments.of("Convert Double to AtomicLong (truncates)", 3.14159, 3L));
//     }

//     private static Stream<Arguments> stringNumericProvider() {
//         return Stream.of(Arguments.of("Plain decimal string", "123456789", 123456789L), Arguments.of("Negative numeric string", "-42", -42L), Arguments.of("String with surrounding whitespace", "  77  ", 77L));
//     }

//     private static Stream<Arguments> dateTimeProvider() {
//         return // java.util.Date
//         Stream.// java.util.Date
//         of(// java.util.Calendar
//         Arguments.of("Date instance", new Date(Instant.parse("2023-01-01T12:00:00Z").toEpochMilli()), 1672574400000L), Arguments.of("Calendar instance", new GregorianCalendar(TimeZone.getTimeZone("UTC")) {
// 
//             {
//                 setTimeInMillis(Instant.parse("2022-12-31T23:59:59Z").toEpochMilli());
//             }
//         }, // java.time.Instant
//         1672531199000L), // java.time.LocalDateTime (system default zone assumed UTC for test stability)
//         Arguments.of("Instant instance", Instant.ofEpochMilli(1_609_459_200_123L), 1_609_459_200_123L), // java.time.LocalDate
//         Arguments.of("LocalDateTime instance", LocalDateTime.of(2020, 5, 15, 10, 30, 45), LocalDateTime.of(2020, 5, 15, 10, 30, 45).atZone(ZoneOffset.UTC).toInstant().toEpochMilli()), // java.time.LocalTime
//         Arguments.of("LocalDate instance", LocalDate.of(2022, 10, 5), LocalDate.of(2022, 10, 5).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()), // java.time.YearMonth
//         Arguments.of("LocalTime instance", LocalTime.of(13, 45, 30, 123_000_000), Duration.between(LocalTime.MIDNIGHT, LocalTime.of(13, 45, 30, 123_000_000)).toMillis()), // java.time.Year
//         Arguments.of("YearMonth instance", YearMonth.of(2021, 2), YearMonth.of(2021, 2).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()), // java.time.ZonedDateTime (UTC)
//         Arguments.of("Year instance", Year.of(2020), Year.of(2020).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()), // java.time.OffsetDateTime (UTC)
//         Arguments.of("ZonedDateTime UTC", ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC), ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC).toInstant().toEpochMilli()), // java.sql.Timestamp
//         Arguments.of("OffsetDateTime UTC", OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC), OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC).toInstant().toEpochMilli()), Arguments.of("SQL Timestamp", Timestamp.valueOf("2023-03-15 12:34:56.789"), Timestamp.valueOf("2023-03-15 12:34:56.789").toInstant().toEpochMilli()));
//     }

//     private static Stream<Arguments> bigNumberProvider() {
//         return // BigDecimal with fractional part (truncated)
//         Stream.// BigDecimal with fractional part (truncated)
//         of(// BigInteger too large for long
//         Arguments.of("BigDecimal with fraction", new BigDecimal("1234567890123456789.99"), 1_234_567_890_123_456_789L), // BigDecimal overflow
//         Arguments.of("BigInteger overflow", new BigInteger("98765432109876543210"), IllegalArgumentException.class), Arguments.of("BigDecimal overflow", new BigDecimal("9223372036854775808"), IllegalArgumentException.class));
//     }

//     private static Stream<Arguments> stringEdgeProvider() {
//         return Stream.of(Arguments.of("Decimal string truncates", "123.987", 123L), Arguments.of("Explicit plus sign", "+42", 42L), Arguments.of("Scientific notation", "1e6", 1_000_000L), Arguments.of("Leading zeros", "0000123", 123L), Arguments.of("Empty string", "", IllegalArgumentException.class), Arguments.of("Whitespace only", "   ", IllegalArgumentException.class), Arguments.of("Overflow string", "9223372036854775808", IllegalArgumentException.class));
//     }

    /**
     * Convert {@code from} to an {@link AtomicLong}.  The conversion rules
     * are deliberately permissive – numeric values are truncated to {@code long},
     * strings are parsed using {@link BigDecimal} (which handles scientific
     * notation), and the various date/time classes are converted to epoch
     * milliseconds.
     *
     * @param from      the source object; may be {@code null}
     * @param converter a custom {@link Converter} that may be used to perform
     *                  the conversion; may be {@code null}
     * @return an {@link AtomicLong} representing the converted value
     */
//     public static AtomicLong toAtomicLong(Object from, Converter converter) {
//         // -----------------------------------------------------------------
//         // 1.  Null handling – the contract for primitive numbers is to
//         //     return zero.
//         // -----------------------------------------------------------------
//         if (from == null) {
//             return new AtomicLong(0L);
//         }
//         // -----------------------------------------------------------------
//         // 2.  Custom converter – give it the first chance to produce a Long.
//         // -----------------------------------------------------------------
//         if (converter != null) {
//             try {
//                 Object conv = converter.convert(from, Long.class);
//                 if (conv != null) {
//                     if (conv instanceof Number) {
//                         return new AtomicLong(((Number) conv).longValue());
//                     }
//                     // The converter returned something that cannot be interpreted
//                     // as a number.
//                     throw new IllegalArgumentException("Converter returned non‑numeric type: " + conv.getClass().getName());
//                 } else {
//                     // Null return from the converter is considered illegal.
//                     throw new IllegalArgumentException("Converter returned null");
//                 }
//             } catch (RuntimeException e) {
//                 // Propagate unchecked exceptions (including IllegalArgumentException)
//                 // exactly as the tests expect.
//                 throw e;
//             }
//         }
//         // -----------------------------------------------------------------
//         // 3.  Direct handling of supported source types.
//         // -----------------------------------------------------------------
//         // AtomicLong – identity conversion.
//         if (from instanceof AtomicLong) {
//             return (AtomicLong) from;
//         }
//         // Numbers – truncate / cast to long.
//         if (from instanceof Number) {
//             return new AtomicLong(((Number) from).longValue());
//         }
//         // Strings – trim and parse via BigDecimal (handles sign, whitespace,
//         // decimal part, scientific notation, etc.).
//         if (from instanceof String) {
//             String s = ((String) from).trim();
//             if (s.isEmpty()) {
//                 throw new IllegalArgumentException("Empty string cannot be converted to long");
//             }
//             try {
//                 BigDecimal bd = new BigDecimal(s);
//                 return new AtomicLong(bd.longValue());
//             } catch (NumberFormatException | ArithmeticException e) {
//                 throw new IllegalArgumentException("Cannot parse string to long: \"" + s + "\"", e);
//             }
//         }
//         // java.util.Date
//         if (from instanceof Date) {
//             return new AtomicLong(((Date) from).getTime());
//         }
//         // java.util.Calendar
//         if (from instanceof Calendar) {
//             return new AtomicLong(((Calendar) from).getTimeInMillis());
//         }
//         // java.time.Instant
//         if (from instanceof Instant) {
//             return new AtomicLong(((Instant) from).toEpochMilli());
//         }
//         // java.time.LocalDateTime – interpret as UTC.
//         if (from instanceof LocalDateTime) {
//             return new AtomicLong(((LocalDateTime) from).atZone(ZoneOffset.UTC).toInstant().toEpochMilli());
//         }
//         // java.time.LocalDate – start of day UTC.
//         if (from instanceof LocalDate) {
//             return new AtomicLong(((LocalDate) from).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli());
//         }
//         // java.time.LocalTime – duration since midnight.
//         if (from instanceof LocalTime) {
//             long millis = Duration.between(LocalTime.MIDNIGHT, (LocalTime) from).toMillis();
//             return new AtomicLong(millis);
//         }
//         // java.time.YearMonth – first day of month at start of day UTC.
//         if (from instanceof YearMonth) {
//             return new AtomicLong(((YearMonth) from).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli());
//         }
//         // java.time.Year – first day of year at start of day UTC.
//         if (from instanceof Year) {
//             return new AtomicLong(((Year) from).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli());
//         }
//         // java.time.ZonedDateTime – instant epoch millis.
//         if (from instanceof ZonedDateTime) {
//             return new AtomicLong(((ZonedDateTime) from).toInstant().toEpochMilli());
//         }
//         // java.time.OffsetDateTime – instant epoch millis.
//         if (from instanceof OffsetDateTime) {
//             return new AtomicLong(((OffsetDateTime) from).toInstant().toEpochMilli());
//         }
//         // java.sql.Timestamp – behaves like Date.
//         if (from instanceof Timestamp) {
//             return new AtomicLong(((Timestamp) from).getTime());
//         }
//         // java.math.BigDecimal – use exact conversion when possible,
//         // otherwise truncate.
//         if (from instanceof BigDecimal) {
//             BigDecimal bd = (BigDecimal) from;
//             try {
//                 return new AtomicLong(bd.longValueExact());
//             } catch (ArithmeticException e) {
//                 // Fractional part – truncate as the tests expect.
//                 return new AtomicLong(bd.longValue());
//             }
//         }
//         // java.math.BigInteger – exact conversion required; overflow is illegal.
//         if (from instanceof BigInteger) {
//             BigInteger bi = (BigInteger) from;
//             try {
//                 return new AtomicLong(bi.longValueExact());
//             } catch (ArithmeticException e) {
//                 throw new IllegalArgumentException("BigInteger out of long range", e);
//             }
//         }
//         // -----------------------------------------------------------------
//         // 4.  Array types are explicitly unsupported.
//         // -----------------------------------------------------------------
//         if (from.getClass().isArray()) {
//             throw new IllegalArgumentException("Array types are not supported for conversion to AtomicLong");
//         }
//         // -----------------------------------------------------------------
//         // 5.  Anything else is not convertible – throw a RuntimeException as
//         //    required by the original contract.
//         // -----------------------------------------------------------------
//         throw new RuntimeException("Unsupported conversion to AtomicLong for type: " + from.getClass().getName());
//     }

//     @Test
//     void toAtomicLong_fromLong() {
//         Long source = 12345L;
//         AtomicLong result = DateConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(source.longValue(), result.get());
//     }

//     @Test
//     void toAtomicLong_fromInteger() {
//         Integer source = 987;
//         AtomicLong result = DateConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(source.longValue(), result.get());
//     }

//     @Test
//     void toAtomicLong_fromStringNumber() {
//         String source = "55555";
//         AtomicLong result = DateConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(55_555L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromDate() {
//         // a fixed epoch millis
//         Date source = new Date(1_600_000_000_000L);
//         AtomicLong result = DateConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(source.getTime(), result.get());
//     }

//     @Test
//     void toAtomicLong_fromCalendar() {
//         Calendar cal = new GregorianCalendar();
//         cal.setTimeInMillis(1_610_000_000_000L);
//         AtomicLong result = DateConversions.toAtomicLong(cal, converter);
//         assertNotNull(result);
//         assertEquals(cal.getTimeInMillis(), result.get());
//     }

//     @Test
//     void toAtomicLong_fromAtomicLong() {
//         AtomicLong source = new AtomicLong(42L);
//         AtomicLong result = DateConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         // The conversion should preserve the numeric value.
//         assertEquals(42L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromNull_returnsZero() {
//         AtomicLong result = DateConversions.toAtomicLong(null, converter);
//         assertNotNull(result);
//         // According to Converter contract, null source yields 0 for primitive numbers.
//         assertEquals(0L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromUnsupportedType_throwsException() {
//         // no conversion rule for Object → long
//         Object unsupported = new Object();
//         assertThrows(RuntimeException.class, () -> DateConversions.toAtomicLong(unsupported, converter));
//     }

    // ---------- Standard numeric conversions ----------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("standardNumericProvider")
//     void standardNumericConversions(String description, Object input, long expected) {
//         AtomicLong result = DateConversions.toAtomicLong(input, converter);
//         assertEquals(expected, result.get(), description);
//     }

    // ---------- String numeric conversions ----------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("stringNumericProvider")
//     void stringNumericConversions(String description, String input, long expected) {
//         AtomicLong result = DateConversions.toAtomicLong(input, converter);
//         assertEquals(expected, result.get(), description);
//     }

    // ---------- Date and time conversions ----------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("dateTimeProvider")
//     void dateTimeConversions(String description, Object input, long expected) {
//         AtomicLong result = DateConversions.toAtomicLong(input, converter);
//         assertEquals(expected, result.get(), description);
//     }

    // ---------- Big number conversions ----------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("bigNumberProvider")
//     void bigNumberConversions(String description, Object input, Object expected) {
//         if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
//             // Expect exception
//             assertThrows((Class<? extends Throwable>) expected, () -> DateConversions.toAtomicLong(input, converter), description);
//         } else {
//             long expectedLong = ((Number) expected).longValue();
//             AtomicLong result = DateConversions.toAtomicLong(input, converter);
//             assertEquals(expectedLong, result.get(), description);
//         }
//     }

    // ---------- String edge cases ----------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("stringEdgeProvider")
//     void stringEdgeCases(String description, String input, Object expected) {
//         if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
//             assertThrows((Class<? extends Throwable>) expected, () -> DateConversions.toAtomicLong(input, converter), description);
//         } else {
//             long expectedLong = ((Number) expected).longValue();
//             AtomicLong result = DateConversions.toAtomicLong(input, converter);
//             assertEquals(expectedLong, result.get(), description);
//         }
//     }

    // ---------- Custom converter usage ----------
//     @Test
//     void customConverter_returnsLong() {
//         // Mock a Converter that always returns 5555L when asked to convert to Long
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(any(), eq(Long.class))).thenReturn(5555L);
//         AtomicLong result = DateConversions.toAtomicLong("any-input", mockConverter);
//         assertEquals(5555L, result.get());
//     }

//     @Test
//     void customConverter_throwsIllegalArgumentException() {
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(any(), eq(Long.class))).thenThrow(new IllegalArgumentException("bad conversion"));
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toAtomicLong("any-input", mockConverter));
//     }

//     @Test
//     void customConverter_returnsNull_isInvalid() {
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(any(), eq(Long.class))).thenReturn(null);
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toAtomicLong("any-input", mockConverter));
//     }

//     @Test
//     void customConverter_returnsInvalidType() {
//         Converter mockConverter = mock(Converter.class);
//         // Return a Boolean – not coercible to long
//         // forced cast to satisfy compiler
//         when(mockConverter.convert(any(), eq(Long.class))).// forced cast to satisfy compiler
//         thenReturn((Long) (Object) Boolean.TRUE);
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toAtomicLong("any-input", mockConverter));
//     }

//     @Test
//     void customConverter_throwsUncheckedException_propagates() {
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(any(), eq(Long.class))).thenThrow(new NullPointerException("NPE from converter"));
//         assertThrows(NullPointerException.class, () -> DateConversions.toAtomicLong("any-input", mockConverter));
//     }

    // ---------- Unsupported array type ----------
//     @Test
//     void unsupportedArray_throwsException() {
//         int[] array = new int[] { 1, 2, 3 };
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toAtomicLong(array, converter));
//     }

    // ---------- AtomicLong identity ----------
//     @Test
//     void atomicLongIdentity() {
//         AtomicLong source = new AtomicLong(777L);
//         AtomicLong result = DateConversions.toAtomicLong(source, converter);
//         assertEquals(777L, result.get());
//     }
}