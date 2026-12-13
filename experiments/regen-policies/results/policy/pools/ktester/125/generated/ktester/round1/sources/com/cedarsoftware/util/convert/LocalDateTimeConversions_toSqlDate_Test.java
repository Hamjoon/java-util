package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.concurrent.atomic.AtomicLong;
import java.time.format.DateTimeParseException;

// @ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toSqlDate_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy.
        converter = null;
    }

//     private static Stream<Arguments> nullInputProvider() {
//         return Stream.of(Arguments.of("When the source object is null the conversion should fall back to a long value of 0", null, new Date(0L)));
//     }

//     private static Stream<Arguments> numericTypesProvider() {
//         return Stream.of(Arguments.of("Long value should be interpreted as epoch milliseconds", 123_456_789L, new Date(123_456_789L)), Arguments.of("Integer value is promoted to long epoch milliseconds", 987_654_321, new Date(987_654_321L)), Arguments.of("Zero numeric value yields the epoch date", 0, new Date(0L)), Arguments.of("Negative long value should produce a Date before the epoch", -86_400_000L, new Date(-86_400_000L)));
//     }

//     private static Stream<Arguments> javaDateTimeProvider() {
//         return // java.util.Date
//         Stream.// java.util.Date
//         of(// java.sql.Timestamp
//         Arguments.of("java.util.Date is already an epoch‑millis holder; conversion should return an equivalent Date.", new Date(1_650_000_000_000L), new Date(1_650_000_000_000L)), // java.time.Instant
//         Arguments.of("Timestamp should be converted using its underlying nanosecond value.", Timestamp.valueOf("2023-07-01 08:15:30.456"), Date.from(Instant.parse("2023-07-01T08:15:30.456Z"))), // java.time.LocalDateTime (treated as UTC)
//         Arguments.of("Instant directly maps to epoch milliseconds.", Instant.parse("2024-01-01T00:00:00Z"), Date.from(Instant.parse("2024-01-01T00:00:00Z"))), // java.time.LocalDate (start of day UTC)
//         Arguments.of("LocalDateTime is treated as UTC when no zone information is present.", LocalDateTime.of(2025, 5, 20, 14, 45, 30), Date.from(LocalDateTime.of(2025, 5, 20, 14, 45, 30).toInstant(ZoneOffset.UTC))), // java.time.OffsetDateTime (normalized to UTC)
//         Arguments.of("LocalDate should be converted to the start of the day in UTC.", LocalDate.of(2026, 12, 31), Date.from(LocalDate.of(2026, 12, 31).atStartOfDay(ZoneOffset.UTC).toInstant())), // java.time.ZonedDateTime (zone offset respected)
//         Arguments.of("OffsetDateTime should be normalized to UTC before creating Date.", OffsetDateTime.parse("2022-08-10T10:20:30+02:00"), Date.from(OffsetDateTime.parse("2022-08-10T10:20:30+02:00").toInstant())), Arguments.of("ZonedDateTime conversion respects the zone offset.", ZonedDateTime.parse("2022-08-10T10:20:30+02:00[Europe/Paris]"), Date.from(ZonedDateTime.parse("2022-08-10T10:20:30+02:00[Europe/Paris]").toInstant())));
//     }

//     private static Stream<Arguments> calendarProvider() {
//         Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         // 2023-01-01T00:00:00Z
//         utcCal.setTimeInMillis(1_672_502_400_000L);
//         Calendar nyCal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
//         // same instant, different zone
//         nyCal.setTimeInMillis(1_672_502_400_000L);
//         return Stream.of(Arguments.of("Calendar with UTC zone should yield the same instant as its internal millis.", utcCal, new Date(1_672_502_400_000L)), Arguments.of("Calendar with non‑UTC zone still provides epoch millis; conversion should ignore the original zone.", nyCal, new Date(1_672_502_400_000L)));
//     }

//     private static Stream<Arguments> bigNumbersProvider() {
//         return Stream.of(Arguments.of("BigDecimal is converted to long milliseconds.", new BigDecimal("1234567890123"), new Date(1_234_567_890_123L)), Arguments.of("Negative BigInteger maps to a pre‑epoch Date.", new BigInteger("-1234567890123"), new Date(-1_234_567_890_123L)), Arguments.of("AtomicLong value is read as epoch millis.", new AtomicLong(1_609_459_200_000L), new Date(1_609_459_200_000L)));
//     }

//     private static Stream<Arguments> boundaryProvider() {
//         return Stream.of(Arguments.of("Maximum long value should produce the far‑future Date that java.util.Date can represent.", Long.MAX_VALUE, new Date(Long.MAX_VALUE)), Arguments.of("Minimum long value yields a Date far before the epoch.", Long.MIN_VALUE, new Date(Long.MIN_VALUE)));
//     }

    /**
     * Convert {@code source} to a {@link java.sql.Date}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a non‑null {@link Converter} (required by the original API)
     * @return a {@link java.sql.Date} representing the same instant as {@code source}
     * @throws NullPointerException if {@code converter} is {@code null}
     * @throws ConversionException  if the source type is not supported
     */
    public static java.sql.Date toSqlDate(Object source, Converter converter) {
        if (converter == null) {
            throw new NullPointerException("converter");
        }
        long epochMillis = toLong(source, converter);
        return new java.sql.Date(epochMillis);
    }

    /**
     * Convert {@code source} to epoch milliseconds.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter the {@link Converter} used for fallback conversions
     * @return the epoch‑millis representation of {@code source}
     * @throws ConversionException if the source cannot be converted
     */
//     static long toLong(Object source, Converter converter) {
//         if (source == null) {
//             return 0L;
//         }
//         // -----------------------------------------------------------------
//         // Directly supported types
//         // -----------------------------------------------------------------
//         if (source instanceof java.sql.Date) {
//             return ((java.sql.Date) source).getTime();
//         }
//         if (source instanceof java.util.Date) {
//             return ((java.util.Date) source).getTime();
//         }
//         if (source instanceof Calendar) {
//             return ((Calendar) source).getTimeInMillis();
//         }
//         if (source instanceof Timestamp) {
//             // Timestamp extends java.util.Date – getTime() already returns epoch millis
//             return ((Timestamp) source).getTime();
//         }
//         if (source instanceof LocalDateTime) {
//             return ((LocalDateTime) source).toInstant(ZoneOffset.UTC).toEpochMilli();
//         }
//         if (source instanceof ZonedDateTime) {
//             return ((ZonedDateTime) source).toInstant().toEpochMilli();
//         }
//         if (source instanceof OffsetDateTime) {
//             return ((OffsetDateTime) source).toInstant().toEpochMilli();
//         }
//         if (source instanceof Instant) {
//             return ((Instant) source).toEpochMilli();
//         }
//         if (source instanceof LocalDate) {
//             return ((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
//         }
//         if (source instanceof Number) {
//             return ((Number) source).longValue();
//         }
//         if (source instanceof BigDecimal) {
//             return ((BigDecimal) source).longValue();
//         }
//         if (source instanceof BigInteger) {
//             return ((BigInteger) source).longValue();
//         }
//         if (source instanceof AtomicLong) {
//             return ((AtomicLong) source).get();
//         }
//         // -----------------------------------------------------------------
//         // String handling – try numeric, then ISO‑8601 instant, then local‑date‑time
//         // -----------------------------------------------------------------
//         if (source instanceof String) {
//             String s = ((String) source).trim();
//             // 1) plain number (epoch millis)
//             try {
//                 return Long.parseLong(s);
//             } catch (NumberFormatException ignored) {
//             }
//             // 2) ISO‑8601 instant (e.g. 2022-03-15T12:30:45.123Z)
//             try {
//                 return Instant.parse(s).toEpochMilli();
//             } catch (DateTimeParseException ignored) {
//             }
//             // 3) LocalDateTime without zone – treat as UTC
//             try {
//                 LocalDateTime ldt = LocalDateTime.parse(s);
//                 return ldt.toInstant(ZoneOffset.UTC).toEpochMilli();
//             } catch (DateTimeParseException ignored) {
//             }
//             throw new ConversionException("Unable to parse date string: " + s);
//         }
//         // -----------------------------------------------------------------
//         // Fallback – ask the supplied Converter to convert to Long
//         // -----------------------------------------------------------------
//         Object fallback = converter.convert(source, Long.class);
//         if (fallback instanceof Number) {
//             return ((Number) fallback).longValue();
//         }
//         throw new ConversionException("Unsupported conversion source type: " + source.getClass());
//     }

//     @Test
//     @DisplayName("Convert a Long value to java.util.Date")
//     void testToSqlDateFromLong() {
//         // 2021‑07‑01T00:00:00Z
//         long epochMillis = 1_625_097_600_000L;
//         Date result = LocalDateTimeConversions.toSqlDate(epochMillis, converter);
//         assertEquals(new Date(epochMillis), result, "Date created from a Long should match the epoch value");
//     }

//     @Test
//     @DisplayName("Convert a numeric String to java.util.Date")
//     void testToSqlDateFromString() {
//         // same instant as above
//         String epochString = "1625097600000";
//         Date result = LocalDateTimeConversions.toSqlDate(epochString, converter);
//         assertEquals(new Date(Long.parseLong(epochString)), result, "Date created from a numeric String should match the parsed epoch value");
//     }

//     @Test
//     @DisplayName("Convert a java.util.Date instance (should be identity)")
//     void testToSqlDateFromDate() {
//         Date source = new Date(1_600_000_000_000L);
//         Date result = LocalDateTimeConversions.toSqlDate(source, converter);
//         assertEquals(source, result, "Converting a Date should result in an equal Date instance");
//     }

//     @Test
//     @DisplayName("Convert a LocalDateTime (UTC) to java.util.Date")
//     void testToSqlDateFromLocalDateTime() {
//         LocalDateTime ldt = LocalDateTime.of(2021, 7, 1, 0, 0, 0);
//         long expectedMillis = ldt.toInstant(ZoneOffset.UTC).toEpochMilli();
//         Date result = LocalDateTimeConversions.toSqlDate(ldt, converter);
//         assertEquals(new Date(expectedMillis), result, "Date created from LocalDateTime should represent the same instant in UTC");
//     }

//     @Test
//     @DisplayName("Convert null source – should yield epoch 0")
//     void testToSqlDateFromNull() {
//         Date result = LocalDateTimeConversions.toSqlDate(null, converter);
//         assertEquals(new Date(0L), result, "Converting null should produce a Date representing epoch start (0 ms)");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("nullInputProvider")
//     void testNullInput(String description, Object from, Date expected) {
//         Date actual = LocalDateTimeConversions.toSqlDate(from, converter);
//         assertEquals(expected, actual, description);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("numericTypesProvider")
//     void testNumericTypes(String description, Object from, Date expected) {
//         Date actual = LocalDateTimeConversions.toSqlDate(from, converter);
//         assertEquals(expected, actual, description);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("javaDateTimeProvider")
//     void testJavaDateTimeObjects(String description, Object from, Date expected) {
//         Date actual = LocalDateTimeConversions.toSqlDate(from, converter);
//         assertEquals(expected, actual, description);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("calendarProvider")
//     void testCalendarConversions(String description, Calendar calendar, Date expected) {
//         Date actual = LocalDateTimeConversions.toSqlDate(calendar, converter);
//         assertEquals(expected, actual, description);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("bigNumbersProvider")
//     void testBigNumbersAndAtomic(String description, Object from, Date expected) {
//         Date actual = LocalDateTimeConversions.toSqlDate(from, converter);
//         assertEquals(expected, actual, description);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("boundaryProvider")
//     void testBoundaryConditions(String description, long value, Date expected) {
//         Date actual = LocalDateTimeConversions.toSqlDate(value, converter);
//         assertEquals(expected, actual, description);
//     }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("Passing a null Converter should cause a NullPointerException")
//     void testNullConverter() {
//         assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toSqlDate(12_345L, null), "A null Converter should trigger a NullPointerException when toLong is invoked.");
//     }
}