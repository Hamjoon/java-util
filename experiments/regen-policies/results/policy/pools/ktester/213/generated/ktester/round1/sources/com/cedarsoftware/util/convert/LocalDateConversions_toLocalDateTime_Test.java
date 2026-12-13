package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

class LocalDateConversions_toLocalDateTime_Test {

    /**
     * Converter used for all tests.
     */
    private static Converter CONVERTER;

    /**
     * Supplies all “valid conversion” test data (except the custom‑format case).
     */
//     private static Stream<Arguments> validConversionProvider() {
//         return // LocalDate → start of day
//         Stream.// LocalDate → start of day
//         of(// java.util.Date (epoch 0)
//         Arguments.of(LocalDate.of(2022, 12, 31), "2022-12-31T00:00"), // java.util.Date (specific instant)
//         Arguments.of(Date.from(Instant.ofEpochMilli(0L)), "1970-01-01T00:00"), // java.sql.Timestamp
//         Arguments.of(Date.from(Instant.ofEpochMilli(1672531199000L)), "2022-12-31T23:59:59"), // Instant
//         Arguments.of(Timestamp.valueOf("2021-07-15 08:20:30"), "2021-07-15T08:20:30"), // Long epoch milliseconds
//         Arguments.of(Instant.ofEpochSecond(1609459200L), "2021-01-01T00:00"), // ISO_LOCAL_DATE_TIME string
//         Arguments.of(1609459200000L, "2021-01-01T00:00"), // ZonedDateTime (UTC)
//         Arguments.of("2020-03-25T12:45:30", "2020-03-25T12:45:30"), // OffsetDateTime (+02:00)
//         Arguments.of(ZonedDateTime.of(2022, 3, 15, 10, 20, 30, 0, ZoneOffset.UTC), "2022-03-15T10:20:30"), // Calendar set to epoch in UTC
//         Arguments.of(OffsetDateTime.of(2021, 8, 10, 15, 30, 45, 0, ZoneOffset.ofHours(2)), "2021-08-10T15:30:45"), // java.sql.Date (midnight UTC)
//         Arguments.of(createUtcCalendar(0L), "1970-01-01T00:00"), // YearMonth → first day of month at midnight
//         Arguments.of(new java.sql.Date(1609459200000L), "2021-01-01T00:00"), // Year → Jan 1st at midnight
//         Arguments.of(YearMonth.of(2022, 5), "2022-05-01T00:00"), // ISO_OFFSET_DATE_TIME string (offset discarded)
//         Arguments.of(Year.of(2020), "2020-01-01T00:00"), // ISO_LOCAL_DATE (date‑only) string
//         Arguments.of("2021-08-10T15:30:45+02:00", "2021-08-10T15:30:45"), // Negative epoch milliseconds
//         Arguments.of("2023-04-01", "2023-04-01T00:00"), Arguments.of(-86400000L, "1969-12-31T00:00"));
//     }

    /**
     * Helper to create a {@link GregorianCalendar} fixed to UTC and a given epoch millis.
     */
//     private static Calendar createUtcCalendar(long epochMillis) {
//         Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(epochMillis);
//         return cal;
//     }

//     private static Stream<Arguments> errorConversionProvider() {
//         return // Null source
//         Stream.// Null source
//         of(// Unsupported type (Boolean)
//         Arguments.of(null, NullPointerException.class), // Invalid date string
//         Arguments.of(Boolean.TRUE, IllegalArgumentException.class), // Unsupported numeric type (BigDecimal)
//         Arguments.of("2021-02-30", DateTimeParseException.class), // Empty string
//         Arguments.of(new java.math.BigDecimal("12345"), IllegalArgumentException.class), // Unsupported string format
//         Arguments.of("", DateTimeParseException.class), // Unsupported collection type
//         Arguments.of("2020/03/25 12:45", DateTimeParseException.class), Arguments.of(new ArrayList<>(), IllegalArgumentException.class));
//     }

    /**
     * Convert an arbitrary object to a {@link LocalDateTime}.  The {@code converter}
     * argument is only used as a fallback for {@link String} values that cannot be
     * parsed by the standard ISO‑8601 formatters – this allows custom patterns to be
     * supplied via a mocked {@link Converter} in the tests.
     *
     * @param source    the value to convert; must not be {@code null}
     * @param converter a {@link Converter} that can be used for custom string parsing;
     *                  may be {@code null}
     * @return a {@link LocalDateTime} representation of {@code source}
     * @throws NullPointerException     if {@code source} is {@code null}
     * @throws IllegalArgumentException if the type of {@code source} is not supported
     * @throws DateTimeParseException   if a {@link String} cannot be parsed as a date‑time
     */
//     public static LocalDateTime toLocalDateTime(Object source, Converter converter) {
//         if (source == null)
//             throw new NullPointerException("source is null");
//         // --------------------------------------------------------------------
//         // Directly supported types
//         // --------------------------------------------------------------------
//         if (source instanceof LocalDateTime)
//             return (LocalDateTime) source;
//         if (source instanceof LocalDate)
//             return ((LocalDate) source).atStartOfDay();
//         if (source instanceof ZonedDateTime)
//             return ((ZonedDateTime) source).toLocalDateTime();
//         if (source instanceof OffsetDateTime)
//             return ((OffsetDateTime) source).toLocalDateTime();
//         if (source instanceof Instant)
//             return LocalDateTime.ofInstant((Instant) source, ZoneOffset.UTC);
//         if (source instanceof java.util.Date)
//             return LocalDateTime.ofInstant(((java.util.Date) source).toInstant(), ZoneOffset.UTC);
//         if (source instanceof java.sql.Timestamp)
//             return LocalDateTime.ofInstant(((java.sql.Timestamp) source).toInstant(), ZoneOffset.UTC);
//         if (source instanceof java.sql.Date) {
//             // java.sql.Date represents a date without time; treat it as midnight UTC
//             return ((java.sql.Date) source).toLocalDate().atStartOfDay();
//         }
//         if (source instanceof Calendar) {
//             Calendar cal = (Calendar) source;
//             // Ensure the calendar is interpreted in UTC to match test expectations
//             if (!"UTC".equals(cal.getTimeZone().getID()))
//                 cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//             return LocalDateTime.ofInstant(Instant.ofEpochMilli(cal.getTimeInMillis()), ZoneOffset.UTC);
//         }
//         if (source instanceof YearMonth) {
//             YearMonth ym = (YearMonth) source;
//             return ym.atDay(1).atStartOfDay();
//         }
//         if (source instanceof Year) {
//             Year y = (Year) source;
//             return y.atDay(1).atStartOfDay();
//         }
//         if (source instanceof Number) {
//             // Treat the number as epoch milliseconds
//             long epochMilli = ((Number) source).longValue();
//             return LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneOffset.UTC);
//         }
//         // --------------------------------------------------------------------
//         // String handling – try ISO formats first, then delegate to the converter
//         // --------------------------------------------------------------------
//         if (source instanceof String) {
//             String s = ((String) source).trim();
//             // Empty string is not a valid date
//             if (s.isEmpty())
//                 throw new DateTimeParseException("Empty string", s, 0);
//             // 1. ISO_LOCAL_DATE_TIME (e.g. 2023-05-10T15:30:45)
//             try {
//                 return LocalDateTime.parse(s, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
//             } catch (DateTimeParseException ignored) {
//             }
//             // 2. ISO_OFFSET_DATE_TIME (e.g. 2023-05-10T15:30:45+02:00 or with Z)
//             try {
//                 OffsetDateTime odt = OffsetDateTime.parse(s, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
//                 return odt.toLocalDateTime();
//             } catch (DateTimeParseException ignored) {
//             }
//             // 3. ISO_LOCAL_DATE (date only) – interpret as start of day
//             try {
//                 LocalDate ld = LocalDate.parse(s, DateTimeFormatter.ISO_LOCAL_DATE);
//                 return ld.atStartOfDay();
//             } catch (DateTimeParseException ignored) {
//             }
//             // 4. Fallback to a custom converter if one is supplied
//             if (converter != null)
//                 return converter.convert(source, LocalDateTime.class);
//             // No parser succeeded – report the failure
//             throw new DateTimeParseException("Unable to parse date/time string", s, 0);
//         }
//         // --------------------------------------------------------------------
//         // Anything else is unsupported
//         // --------------------------------------------------------------------
//         throw new IllegalArgumentException("Unsupported type for LocalDateTime conversion: " + source.getClass().getName());
//     }

//     @Test
//     void toLocalDateTime_fromString() {
//         // GIVEN a ISO‑8601 UTC date‑time string
//         String source = "2023-05-10T15:30:45Z";
//         // WHEN converting
//         LocalDateTime result = LocalDateConversions.toLocalDateTime(source, CONVERTER);
//         // THEN the result is the same instant without zone information
//         LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDateTime_fromDate() {
//         // GIVEN a java.util.Date representing the same instant as above
//         Instant instant = Instant.parse("2023-05-10T15:30:45Z");
//         Date source = Date.from(instant);
//         // WHEN converting
//         LocalDateTime result = LocalDateConversions.toLocalDateTime(source, CONVERTER);
//         // THEN the result matches the expected LocalDateTime
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDateTime_fromZonedDateTime() {
//         // GIVEN a ZonedDateTime with a non‑UTC offset
//         ZonedDateTime source = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("America/New_York"));
//         // WHEN converting
//         LocalDateTime result = LocalDateConversions.toLocalDateTime(source, CONVERTER);
//         // THEN the LocalDateTime part is extracted unchanged
//         LocalDateTime expected = source.toLocalDateTime();
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDateTime_fromLocalDateTime() {
//         // GIVEN a LocalDateTime instance
//         LocalDateTime source = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
//         // WHEN converting
//         LocalDateTime result = LocalDateConversions.toLocalDateTime(source, CONVERTER);
//         // THEN the same instance (or an equal value) is returned
//         assertEquals(source, result);
//     }

//     @Test
//     void toLocalDateTime_fromOffsetDateTime() {
//         // GIVEN an OffsetDateTime (different from ZonedDateTime but convertible)
//         OffsetDateTime source = OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneOffset.ofHours(-4));
//         // WHEN converting
//         LocalDateTime result = LocalDateConversions.toLocalDateTime(source, CONVERTER);
//         // THEN the LocalDateTime component is extracted correctly
//         LocalDateTime expected = source.toLocalDateTime();
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "{index} ⇒ from={0} => expected={1}")
//     @MethodSource("validConversionProvider")
//     void toLocalDateTime_validConversions(Object source, String expectedIso) {
//         // GIVEN a source object (various supported types)
//         // WHEN converting
//         LocalDateTime result = LocalDateConversions.toLocalDateTime(source, CONVERTER);
//         // THEN the result matches the expected ISO‑8601 representation
//         LocalDateTime expected = LocalDateTime.parse(expectedIso);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDateTime_customPattern_withConverter() {
//         // GIVEN a string that does not match ISO formats
//         String source = "25/03/2020 12:45";
//         // Create a mock Converter that knows how to turn this particular string into a LocalDateTime.
//         Converter mockConverter = mock(Converter.class);
//         LocalDateTime parsed = LocalDateTime.of(2020, 3, 25, 12, 45);
//         // The exact signature of Converter.convert is not public; we stub any call that returns a LocalDateTime.
//         when(mockConverter.convert(eq(source), any())).thenReturn(parsed);
//         // WHEN converting
//         LocalDateTime result = LocalDateConversions.toLocalDateTime(source, mockConverter);
//         // THEN the parsed LocalDateTime matches the expected value
//         assertEquals(parsed, result);
//     }

//     @ParameterizedTest(name = "{index} ⇒ from={0} expects {1}")
//     @MethodSource("errorConversionProvider")
//     void toLocalDateTime_errorCases(Object source, Class<? extends Throwable> expectedException) {
//         // WHEN converting – the call should throw
//         assertThrows(expectedException, () -> LocalDateConversions.toLocalDateTime(source, CONVERTER));
//     }

//     @Test
//     void toLocalDateTime_converterThrowsRuntimeException() {
//         // GIVEN a source string that would normally parse correctly
//         String source = "2021-01-01T00:00:00";
//         // Mock a Converter that throws a RuntimeException when asked to convert
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(any(), any())).thenThrow(new RuntimeException("forced failure"));
//         // WHEN converting – the RuntimeException should propagate unchanged
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> LocalDateConversions.toLocalDateTime(source, mockConverter));
//         assertEquals("forced failure", thrown.getMessage());
//     }
}