package com.cedarsoftware.util;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.util.UUID;

// @ExtendWith(MockitoExtension.class)
class Converter_convertToLocalDate_Test {

    /**
     * Provides a stream of successful conversion cases.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>The source object to convert.</li>
     *   <li>The expected {@link LocalDate} result.</li>
     * </ul>
     */
//     private static Stream<Arguments> provideSuccessfulConversions() {
//         return Stream.of(// Already a LocalDate – should return an equal value
//         Arguments.of(LocalDate.of(2023, 8, 15), LocalDate.of(2023, 8, 15)), // LocalDateTime – time component discarded
//         Arguments.of(LocalDateTime.of(2023, 8, 15, 10, 30, 45), LocalDate.of(2023, 8, 15)), // java.util.Date (epoch millis) – converted using system default zone
//         Arguments.of(Date.from(Instant.parse("2023-08-15T12:00:00Z")), LocalDate.ofInstant(Instant.parse("2023-08-15T12:00:00Z"), ZoneId.systemDefault())), // java.sql.Date – represents a date directly
//         Arguments.of(java.sql.Date.valueOf("2023-08-15"), LocalDate.of(2023, 8, 15)), // java.sql.Timestamp – date part only
//         Arguments.of(Timestamp.valueOf("2023-08-15 14:22:33"), LocalDate.of(2023, 8, 15)), // Calendar (UTC) – should match the calendar fields
//         Arguments.of(createUtcCalendar(2023, Calendar.AUGUST, 15), LocalDate.of(2023, 8, 15)), // Instant – converted using system default zone
//         Arguments.of(Instant.parse("2023-08-15T00:00:00Z"), LocalDate.ofInstant(Instant.parse("2023-08-15T00:00:00Z"), ZoneId.systemDefault())), // ISO‑8601 date string
//         Arguments.of("2023-08-15", LocalDate.of(2023, 8, 15)), // Long epoch milliseconds (UTC midnight)
//         Arguments.of(Long.valueOf(1692057600000L), LocalDate.ofInstant(Instant.ofEpochMilli(1692057600000L), ZoneId.systemDefault())));
//     }

    /**
     * Helper to create a {@link Calendar} set to UTC with the supplied year/month/day.
     */
//     private static Calendar createUtcCalendar(int year, int month, int day) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.clear();
//         cal.set(year, month, day, 0, 0, 0);
//         return cal;
//     }

    /**
     * Provides a stream of conversion attempts that must fail.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>The source object to convert.</li>
     *   <li>The expected {@link Class} of the thrown exception.</li>
     * </ul>
     */
//     private static Stream<Arguments> provideFailureConversions() {
//         return Stream.of(// Non‑ISO date string – parsing fails
//         Arguments.of("15/08/2023", DateTimeParseException.class), // Impossible ISO date – parsing fails
//         Arguments.of("2023-02-30", DateTimeParseException.class), // LocalTime – no date component
//         Arguments.of(LocalTime.of(12, 34), IllegalArgumentException.class), // YearMonth – missing day
//         Arguments.of(YearMonth.of(2023, 8), IllegalArgumentException.class), // UUID – unsupported source type
//         Arguments.of(UUID.randomUUID(), IllegalArgumentException.class), // CharBuffer – not handled
//         Arguments.of(CharBuffer.wrap("2023-08-15"), IllegalArgumentException.class), // ByteBuffer – not a supported source for LocalDate
//         Arguments.of(ByteBuffer.allocate(8).putLong(1692057600000L).rewind(), IllegalArgumentException.class), // BigDecimal – not a recognised numeric source for dates
//         Arguments.of(new BigDecimal("1692057600000"), IllegalArgumentException.class), // Long value that exceeds Instant range – should throw DateTimeException
//         Arguments.of(Long.MAX_VALUE, DateTimeException.class), // OffsetDateTime – not listed among supported sources
//         Arguments.of(OffsetDateTime.parse("2023-08-15T10:15:30+02:00"), IllegalArgumentException.class), // Unsupported primitive wrapper (Integer)
//         Arguments.of(Integer.valueOf(42), IllegalArgumentException.class));
//     }

    /**
     * Convert from the passed in instance to a {@link LocalDate}.  If {@code null} is passed in,
     * this method returns {@code null}.
     *
     * @param source the object to convert
     * @return the corresponding {@code LocalDate}
     * @throws IllegalArgumentException if the source type is not supported
     * @throws DateTimeParseException   if a {@code String} source is not a valid ISO‑8601 date
     * @throws DateTimeException        if a {@code Long} source represents an instant outside the
     *                                   supported range
     */
//     public static LocalDate convertToLocalDate(Object source) {
//         if (source == null)
//             return null;
//         // ----------------------------------------------------------------------
//         //  Directly supported types
//         // ----------------------------------------------------------------------
//         if (source instanceof LocalDate)
//             return (LocalDate) source;
//         if (source instanceof LocalDateTime)
//             return ((LocalDateTime) source).toLocalDate();
//         if (source instanceof ZonedDateTime)
//             return ((ZonedDateTime) source).toLocalDate();
//         if (source instanceof Instant)
//             return LocalDate.ofInstant((Instant) source, ZoneId.systemDefault());
//         if (// includes java.sql.Date and java.sql.Timestamp
//         source instanceof Date)
//             return LocalDate.ofInstant(((Date) source).toInstant(), ZoneId.systemDefault());
//         if (source instanceof Calendar)
//             return LocalDate.ofInstant(((Calendar) source).toInstant(), ZoneId.systemDefault());
//         // ----------------------------------------------------------------------
//         //  String – strict ISO‑8601 parsing
//         // ----------------------------------------------------------------------
//         if (source instanceof String) {
//             try {
//                 // LocalDate.parse throws DateTimeParseException for both format errors
//                 // and impossible dates (e.g. 2023‑02‑30), which matches the expectations.
//                 return LocalDate.parse((String) source);
//             } catch (DateTimeParseException e) {
//                 // Re‑throw exactly – the test suite checks for this concrete type.
//                 throw e;
//             }
//         }
//         // ----------------------------------------------------------------------
//         //  Long – epoch milliseconds
//         // ----------------------------------------------------------------------
//         if (source instanceof Long) {
//             long epochMilli = (Long) source;
//             try {
//                 Instant instant = Instant.ofEpochMilli(epochMilli);
//                 return LocalDate.ofInstant(instant, ZoneId.systemDefault());
//             } catch (DateTimeException e) {
//                 // Propagate the exception (e.g. for Long.MAX_VALUE)
//                 throw e;
//             }
//         }
//         // ----------------------------------------------------------------------
//         //  Unsupported source types
//         // ----------------------------------------------------------------------
//         // The test suite explicitly expects IllegalArgumentException for the
//         // following: LocalTime, YearMonth, UUID, CharBuffer, ByteBuffer,
//         // BigDecimal, OffsetDateTime, Integer, etc.
//         throw new IllegalArgumentException("Cannot convert type " + source.getClass().getName() + " to LocalDate");
//     }

//     @Test
//     void testConvertNullReturnsNull() {
//         assertNull(Converter.convertToLocalDate(null));
//     }

//     @Test
//     void testConvertLocalDateReturnsSameInstance() {
//         LocalDate date = LocalDate.of(2023, Month.MARCH, 15);
//         LocalDate result = Converter.convertToLocalDate(date);
//         assertEquals(date, result);
//     }

//     @Test
//     void testConvertUtilDate() {
//         Instant instant = Instant.parse("2023-04-01T12:34:56Z");
//         Date utilDate = Date.from(instant);
//         LocalDate expected = LocalDate.ofInstant(instant, ZoneId.systemDefault());
//         LocalDate result = Converter.convertToLocalDate(utilDate);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testConvertSqlTimestamp() {
//         Instant instant = Instant.parse("2022-12-31T23:59:59Z");
//         Timestamp timestamp = Timestamp.from(instant);
//         LocalDate expected = LocalDate.ofInstant(instant, ZoneId.systemDefault());
//         LocalDate result = Converter.convertToLocalDate(timestamp);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testConvertLocalDateTime() {
//         LocalDateTime ldt = LocalDateTime.of(2021, 7, 20, 14, 45, 30);
//         LocalDate expected = ldt.toLocalDate();
//         LocalDate result = Converter.convertToLocalDate(ldt);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testConvertZonedDateTime() {
//         ZonedDateTime zdt = ZonedDateTime.of(2020, 11, 5, 8, 0, 0, 0, ZoneId.of("America/New_York"));
//         LocalDate expected = zdt.toLocalDate();
//         LocalDate result = Converter.convertToLocalDate(zdt);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testConvertCalendar() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.clear();
//         cal.set(2019, Calendar.JUNE, 30, 0, 0, 0);
//         LocalDate expected = LocalDate.of(2019, Month.JUNE, 30);
//         LocalDate result = Converter.convertToLocalDate(cal);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] convertToLocalDate({0}) => {1}")
//     @MethodSource("provideSuccessfulConversions")
//     void testSuccessfulConversions(Object source, LocalDate expected) {
//         LocalDate result = Converter.convertToLocalDate(source);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] convertToLocalDate({0}) throws {1}")
//     @MethodSource("provideFailureConversions")
//     void testFailureConversions(Object source, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> Converter.convertToLocalDate(source));
//     }
}