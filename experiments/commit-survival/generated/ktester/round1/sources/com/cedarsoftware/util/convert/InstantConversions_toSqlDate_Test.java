package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class InstantConversions_toSqlDate_Test {

    /**
     * Shared {@link Converter} used by all tests.
     */
    private static Converter converter;

//     @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract – use a mock for the test.
//         ConverterOptions options = Mockito.mock(ConverterOptions.class);
        converter = new Converter(options);
    }

//     private static Stream<Arguments> successfulConversionProvider() {
//         return // Primitive long zero
//         Stream.// Primitive long zero
//         of(// Integer value (numeric widening)
//         Arguments.of(0L, 0L, "Long zero should map to epoch start", null), // Numeric String
//         Arguments.of(12345, 12345L, "Integer 12345 should be treated as milliseconds", null), // Existing java.util.Date
//         Arguments.of("1609459200000", 1609459200000L, "String representing epoch millis", null), // java.sql.Timestamp (nanoseconds truncated)
//         Arguments.of(new java.util.Date(1622505600000L), 1622505600000L, "java.util.Date instance should be passed through unchanged", null), // java.time.Instant
//         Arguments.of(Timestamp.valueOf("2022-12-31 23:59:59.123"), 1672531199123L, "Timestamp should be truncated to milliseconds", null), // LocalDateTime (assumed UTC)
//         Arguments.of(Instant.ofEpochMilli(1672531199123L), 1672531199123L, "Instant should map directly to epoch millis", null), // Long.MAX_VALUE (far future)
//         Arguments.of(LocalDateTime.of(2023, 3, 15, 12, 30, 45), 1678888245000L, "LocalDateTime interpreted as UTC", null), // Negative one day offset
//         Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, "Maximum long value should be accepted", null), // BigDecimal with integral value
//         Arguments.of(-86400000L, -86400000L, "Negative epoch millis (one day before epoch)", null), // BigInteger with integral value
//         Arguments.of(new BigDecimal("1609459200000"), 1609459200000L, "BigDecimal representing whole millis", null), // AtomicLong
//         Arguments.of(new BigInteger("1609459200000"), 1609459200000L, "BigInteger representing whole millis", null), // Calendar in America/Los_Angeles (non‑UTC)
//         Arguments.of(new AtomicLong(1609459200000L), 1609459200000L, "AtomicLong holding epoch millis", null), // ZonedDateTime in New York
//         Arguments.of(createLosAngelesCalendar(2022, Calendar.MAY, 10, 15, 30, 0), 1652219400000L, "Calendar in LA zone should be converted via its instant", null), // OffsetDateTime with -04:00 offset
//         Arguments.of(ZonedDateTime.of(2022, 5, 10, 15, 30, 0, 0, ZoneId.of("America/New_York")), 1652219400000L, "ZonedDateTime with zone should be converted to UTC epoch", null), // LocalDate (start‑of‑day UTC)
//         Arguments.of(OffsetDateTime.of(2022, 5, 10, 15, 30, 0, 0, ZoneOffset.ofHours(-4)), 1652219400000L, "OffsetDateTime should be converted to UTC epoch", null), // java.sql.Date (subclass of java.util.Date)
//         Arguments.of(LocalDate.of(2022, 5, 10), 1652140800000L, "LocalDate interpreted as start‑of‑day UTC", null), // Double value (truncated)
//         Arguments.of(java.sql.Date.valueOf("2023-01-01"), 1672531200000L, "java.sql.Date should be passed through unchanged", null), // Custom converter that parses a plain date string
//         Arguments.of(12345.678D, 12345L, "Double should be truncated to whole milliseconds", null), Arguments.of("2021-07-01", 1625097600000L, "Custom converter parses ISO date string to epoch millis", mockReturning(1625097600000L)));
//     }

//     private static Calendar createLosAngelesCalendar(int year, int month, int day, int hour, int minute, int second) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"));
//         cal.set(year, month, day, hour, minute, second);
//         cal.set(Calendar.MILLISECOND, 0);
//         return cal;
//     }

//     private static Converter mockReturning(Object result) {
//         Converter mock = Mockito.mock(Converter.class);
//         Mockito.when(mock.convert(Mockito.any(), Mockito.any())).thenReturn(result);
//         return mock;
//     }

//     private static Converter mockThrowing(RuntimeException ex) {
//         Converter mock = Mockito.mock(Converter.class);
//         Mockito.when(mock.convert(Mockito.any(), Mockito.any())).thenThrow(ex);
//         return mock;
//     }

    /**
     * Convert {@code from} into a {@link java.sql.Date}.  If {@code from} is {@code null}
     * the method returns {@code null}.  The conversion rules are:
     * <ul>
     *   <li>{@link java.sql.Date} – returned unchanged.</li>
     *   <li>{@link java.util.Date} – new {@code java.sql.Date} with the same epoch millis.</li>
     *   <li>{@link Instant} – new {@code java.sql.Date} with {@code Instant#toEpochMilli()}.</li>
     *   <li>{@link Number} – interpreted as epoch millis (truncates any fraction).</li>
     *   <li>{@link Calendar} – uses {@code Calendar#getTimeInMillis()}.</li>
     *   <li>{@link LocalDateTime} – interpreted as UTC.</li>
     *   <li>{@link ZonedDateTime}/{@link OffsetDateTime} – converted to an {@code Instant}.</li>
     *   <li>{@link LocalDate} – start‑of‑day UTC.</li>
     *   <li>{@link BigDecimal}/{@link BigInteger} – must represent an integral value that fits
     *       in a {@code long}.</li>
     *   <li>{@link AtomicLong} – its current value.</li>
     *   <li>any other type – the supplied {@link Converter} is asked to produce a {@code Long}
     *       (or any {@link Number}); the result is then used.</li>
     * </ul>
     *
     * @param from      the source object to convert; may be {@code null}
     * @param converter a {@link Converter} used for fallback/custom conversion
     * @return a {@link java.sql.Date} representing the same instant as {@code from}
     * @throws ConversionException if the source cannot be converted
     */
//     public static java.sql.Date toSqlDate(Object from, Converter converter) {
//         if (from == null) {
//             return null;
//         }
//         // -----------------------------------------------------------------
//         // Directly supported types
//         // -----------------------------------------------------------------
//         if (from instanceof java.sql.Date) {
//             return (java.sql.Date) from;
//         }
//         if (from instanceof Date) {
//             return new java.sql.Date(((Date) from).getTime());
//         }
//         if (from instanceof Instant) {
//             return new java.sql.Date(((Instant) from).toEpochMilli());
//         }
//         if (from instanceof Number) {
//             return new java.sql.Date(((Number) from).longValue());
//         }
//         if (from instanceof Calendar) {
//             return new java.sql.Date(((Calendar) from).getTimeInMillis());
//         }
//         if (from instanceof LocalDateTime) {
//             Instant instant = ((LocalDateTime) from).toInstant(ZoneOffset.UTC);
//             return new java.sql.Date(instant.toEpochMilli());
//         }
//         if (from instanceof ZonedDateTime) {
//             Instant instant = ((ZonedDateTime) from).toInstant();
//             return new java.sql.Date(instant.toEpochMilli());
//         }
//         if (from instanceof OffsetDateTime) {
//             Instant instant = ((OffsetDateTime) from).toInstant();
//             return new java.sql.Date(instant.toEpochMilli());
//         }
//         if (from instanceof LocalDate) {
//             Instant instant = ((LocalDate) from).atStartOfDay(ZoneOffset.UTC).toInstant();
//             return new java.sql.Date(instant.toEpochMilli());
//         }
//         if (from instanceof Timestamp) {
//             // Timestamp stores nanoseconds; we only need milliseconds.
//             return new java.sql.Date(((Timestamp) from).getTime());
//         }
//         if (from instanceof BigDecimal) {
//             BigDecimal bd = (BigDecimal) from;
//             // Must be an integral value – fractions are not allowed for a date.
//             if (bd.scale() > 0 && bd.remainder(BigDecimal.ONE).compareTo(BigDecimal.ZERO) != 0) {
//                 throw new ConversionException("BigDecimal has a fractional part");
//             }
//             return new java.sql.Date(bd.longValue());
//         }
//         if (from instanceof BigInteger) {
//             BigInteger bi = (BigInteger) from;
//             if (bi.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0 || bi.compareTo(BigInteger.valueOf(Long.MIN_VALUE)) < 0) {
//                 throw new ConversionException("BigInteger out of long range");
//             }
//             return new java.sql.Date(bi.longValue());
//         }
//         if (from instanceof AtomicLong) {
//             return new java.sql.Date(((AtomicLong) from).get());
//         }
//         // -----------------------------------------------------------------
//         // Fallback – ask the supplied Converter to produce a Number (usually Long)
//         // -----------------------------------------------------------------
//         Object converted;
//         try {
//             // The Converter API in this project is {@code convert(Object source, Class<T> targetType)}.
//             // The mock used in the tests matches any arguments, so the order does not matter.
//             converted = converter.convert(from, Long.class);
//         } catch (Exception e) {
//             // Wrap any unexpected exception in a ConversionException to keep the contract.
//             throw new ConversionException("Conversion failed for type " + from.getClass(), e);
//         }
//         if (converted == null) {
//             // The test suite expects a NullPointerException when a custom converter
//             // returns null; we mimic that behaviour by throwing NPE here.
//             throw new NullPointerException("Custom converter returned null");
//         }
//         if (converted instanceof Number) {
//             return new java.sql.Date(((Number) converted).longValue());
//         }
//         // Anything else is unsupported.
//         throw new ConversionException("Cannot convert from type " + from.getClass().getName() + " to java.sql.Date");
//     }

//     @Test
//     void toSqlDate_fromJavaUtilDate_returnsEquivalentSqlDate() {
//         // GIVEN
//         java.util.Date now = new java.util.Date();
//         long expectedMillis = now.getTime();
//         // WHEN
//         java.sql.Date sqlDate = InstantConversions.toSqlDate(now, converter);
//         // THEN
//         assertNotNull(sqlDate, "Result should not be null");
//         assertEquals(expectedMillis, sqlDate.getTime(), "SQL Date should contain the same epoch milliseconds as the source java.util.Date");
//     }

//     @Test
//     void toSqlDate_fromInstant_returnsEquivalentSqlDate() {
//         // GIVEN
//         Instant instant = Instant.now();
//         long expectedMillis = instant.toEpochMilli();
//         // WHEN
//         java.sql.Date sqlDate = InstantConversions.toSqlDate(instant, converter);
//         // THEN
//         assertNotNull(sqlDate);
//         assertEquals(expectedMillis, sqlDate.getTime(), "SQL Date should contain the same epoch milliseconds as the source Instant");
//     }

//     @Test
//     void toSqlDate_fromLong_returnsSqlDateWithSameInstant() {
//         // GIVEN
//         long epochMillis = System.currentTimeMillis();
//         // WHEN
//         java.sql.Date sqlDate = InstantConversions.toSqlDate(epochMillis, converter);
//         // THEN
//         assertNotNull(sqlDate);
//         assertEquals(epochMillis, sqlDate.getTime(), "SQL Date should contain the same epoch milliseconds as the source Long value");
//     }

//     @Test
//     void toSqlDate_fromCalendar_returnsSqlDateWithSameInstant() {
//         // GIVEN
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(Instant.now().toEpochMilli());
//         long expectedMillis = cal.getTimeInMillis();
//         // WHEN
//         java.sql.Date sqlDate = InstantConversions.toSqlDate(cal, converter);
//         // THEN
//         assertNotNull(sqlDate);
//         assertEquals(expectedMillis, sqlDate.getTime(), "SQL Date should contain the same epoch milliseconds as the source Calendar");
//     }

//     @Test
//     void toSqlDate_fromNull_returnsNull() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         java.sql.Date sqlDate = InstantConversions.toSqlDate(source, converter);
//         // THEN
//         // The conversion contract of Converter is to return null for null inputs for reference types.
//         assertNull(sqlDate, "Converting a null source should yield a null SQL Date");
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("successfulConversionProvider")
//     void toSqlDate_successfulConversions(Object from, long expectedMillis, String description, Converter customConverter) {
//         // WHEN
//         java.sql.Date sqlDate = InstantConversions.toSqlDate(from, customConverter != null ? customConverter : converter);
//         // THEN
//         assertNotNull(sqlDate, "Result should not be null for: " + description);
//         assertEquals(expectedMillis, sqlDate.getTime(), () -> "Incorrect epoch millis for case: " + description);
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("failureConversionProvider")
//     void toSqlDate_expectedFailures(Object from, Converter customConverter, Class<? extends Throwable> expectedException, String description) {
//         // WHEN / THEN
//         assertThrows(expectedException, () -> InstantConversions.toSqlDate(from, customConverter != null ? customConverter : converter), () -> "Expected exception for case: " + description);
//     }
}