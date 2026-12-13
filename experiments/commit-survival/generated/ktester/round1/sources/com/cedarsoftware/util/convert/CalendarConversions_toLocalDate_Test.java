package com.cedarsoftware.util.convert;

import java.time.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.time.format.DateTimeParseException;

class CalendarConversions_toLocalDate_Test {

    /**
     * Converter used for all tests – created once for the whole test suite.
     */
    private static Converter converter;

    /**
     * Dummy class used to simulate a user‑defined type that the
     * {@link Converter} knows how to turn into a {@link ZonedDateTime}.
     * The class itself does not implement any interface; the conversion
     * is performed solely by the mocked {@link Converter}.
     */
    private static final class DummyConvertible {
        // No fields – just a marker type.
    }

//     @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up.
        converter = null;
    }

//     private static Stream<Arguments> validConversionProvider() {
//         return // Calendar instance set to 2022‑03‑15 10:20:30 UTC
//         Stream.// Calendar instance set to 2022‑03‑15 10:20:30 UTC
//         of(// java.util.Date representing 2021‑12‑31 23:59:59 UTC
//         Arguments.of(createCalendar(2022, 3, 15, 10, 20, 30, ZoneOffset.UTC), LocalDate.of(2022, 3, 15), "Calendar → ZonedDateTime → LocalDate"), // java.sql.Timestamp for 2020‑02‑29 12:00:00 UTC
//         Arguments.of(Date.from(Instant.parse("2021-12-31T23:59:59Z")), LocalDate.of(2021, 12, 31), "Date → Instant → ZonedDateTime → LocalDate"), // java.time.Instant of epoch milli 1672531200000 (2023‑01‑01T00:00:00Z)
//         Arguments.of(Timestamp.from(Instant.parse("2020-02-29T12:00:00Z")), LocalDate.of(2020, 2, 29), "Timestamp (sub‑class of Date) → LocalDate"), // java.time.LocalDate.of(2019, 7, 4)
//         Arguments.of(Instant.ofEpochMilli(1672531200000L), LocalDate.of(2023, 1, 1), "Instant → ZonedDateTime → LocalDate"), // java.time.LocalDateTime.of(2018, 5, 20, 15, 45, 30)
//         Arguments.of(LocalDate.of(2019, 7, 4), LocalDate.of(2019, 7, 4), "LocalDate is wrapped at start‑of‑day"), // ZonedDateTime.of(2024‑02‑29T08:00:00+02:00, Europe/Paris)
//         Arguments.of(LocalDateTime.of(2018, 5, 20, 15, 45, 30), LocalDate.of(2018, 5, 20), "LocalDateTime interpreted in system default zone"), // OffsetDateTime.of(2025‑11‑15T23:59:59+05:30)
//         Arguments.of(ZonedDateTime.of(2024, 2, 29, 8, 0, 0, 0, ZoneId.of("Europe/Paris")), LocalDate.of(2024, 2, 29), "ZonedDateTime → LocalDate"), // Long value 1609459200000L (2021‑01‑01T00:00:00Z epoch millis)
//         Arguments.of(OffsetDateTime.of(2025, 11, 15, 23, 59, 59, 0, ZoneOffset.ofHoursMinutes(5, 30)), LocalDate.of(2025, 11, 15), "OffsetDateTime → ZonedDateTime → LocalDate"), // ISO‑8601 date string "2022-08-31"
//         Arguments.of(1609459200000L, LocalDate.of(2021, 1, 1), "Long epoch‑millis → Instant → ZonedDateTime → LocalDate"), // Custom object that the mocked Converter turns into a ZonedDateTime
//         Arguments.of("2022-08-31", LocalDate.of(2022, 8, 31), "String parsed as LocalDate"), Arguments.of(new DummyConvertible(), LocalDate.of(2023, 4, 1), "Converter provides ZonedDateTime"));
//     }

//     private static Stream<Arguments> edgeCaseProvider() {
//         return // Calendar in Europe/Moscow (UTC+3) set to 2022‑01‑01 01:00:00
//         Stream.// Calendar in Europe/Moscow (UTC+3) set to 2022‑01‑01 01:00:00
//         of(// Date representing 1969‑12‑31 23:59:59 UTC (epoch‑millis -1000L)
//         Arguments.of(createCalendar(2022, 1, 1, 1, 0, 0, ZoneId.of("Europe/Moscow")), LocalDate.of(2021, 12, 31), "Calendar with +03:00 zone shifts to previous UTC day"), // Long value -86400000L (epoch‑millis for 1969‑12‑31T00:00:00Z)
//         Arguments.of(Date.from(Instant.ofEpochMilli(-1000L)), LocalDate.of(1969, 12, 31), "Date before Unix epoch"), // BigInteger value 1609459200000 (2021‑01‑01T00:00:00Z)
//         Arguments.of(-86400000L, LocalDate.of(1969, 12, 31), "Negative epoch‑millis"), // BigDecimal value 1609459200000 (2021‑01‑01T00:00:00Z)
//         Arguments.of(new BigInteger("1609459200000"), LocalDate.of(2021, 1, 1), "BigInteger epoch‑millis"), // AtomicLong with value 1672531200000L (2023‑01‑01T00:00:00Z)
//         Arguments.of(new BigDecimal("1609459200000"), LocalDate.of(2021, 1, 1), "BigDecimal epoch‑millis"), Arguments.of(new AtomicLong(1672531200000L), LocalDate.of(2023, 1, 1), "AtomicLong epoch‑millis"));
//     }

    /**
     * Creates a {@link Calendar} with the given date‑time components in the supplied zone.
     */
//     private static Calendar createCalendar(int year, int month, int day, int hour, int minute, int second, ZoneId zone) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zone));
//         cal.setLenient(false);
//         cal.set(Calendar.YEAR, year);
//         // Calendar months are zero‑based
//         cal.set(Calendar.MONTH, month - 1);
//         cal.set(Calendar.DAY_OF_MONTH, day);
//         cal.set(Calendar.HOUR_OF_DAY, hour);
//         cal.set(Calendar.MINUTE, minute);
//         cal.set(Calendar.SECOND, second);
//         cal.set(Calendar.MILLISECOND, 0);
//         return cal;
//     }

    /**
     * Convert the supplied {@code source} to a {@link LocalDate}.
     *
     * @param source   the object to convert; must not be {@code null}
     * @param converter a {@link Converter} that can be used for custom types; may be {@code null}
     * @return the corresponding {@code LocalDate}
     * @throws NullPointerException     if {@code source} is {@code null} or if a custom conversion
     *                                   returns {@code null}
     * @throws DateTimeParseException   if a {@code String} cannot be parsed as a {@code LocalDate}
     * @throws IllegalArgumentException if the type is unsupported and no suitable converter is supplied
     * @throws ClassCastException       if a supplied converter returns a value of the wrong type
     */
//     public static LocalDate toLocalDate(Object source, Converter converter) {
//         if (source == null)
//             throw new NullPointerException("source is null");
//         // --------------------------------------------------------------------
//         // Direct handling of the known types
//         // --------------------------------------------------------------------
//         if (source instanceof Calendar) {
//             Instant instant = ((Calendar) source).toInstant();
//             return LocalDate.ofInstant(instant, ZoneOffset.UTC);
//         }
//         if (source instanceof Date) {
//             Instant instant = ((Date) source).toInstant();
//             return LocalDate.ofInstant(instant, ZoneOffset.UTC);
//         }
//         if (source instanceof Instant) {
//             return LocalDate.ofInstant((Instant) source, ZoneOffset.UTC);
//         }
//         if (source instanceof ZonedDateTime) {
//             return ((ZonedDateTime) source).toLocalDate();
//         }
//         if (source instanceof OffsetDateTime) {
//             return ((OffsetDateTime) source).toZonedDateTime().toLocalDate();
//         }
//         if (source instanceof LocalDate) {
//             return (LocalDate) source;
//         }
//         if (source instanceof LocalDateTime) {
//             // No zone information – interpret using the system default zone
//             ZonedDateTime zdt = ((LocalDateTime) source).atZone(ZoneId.systemDefault());
//             return zdt.toLocalDate();
//         }
//         // Numeric epoch‑millis (Long, Integer, Short, Byte, etc.)
//         if (source instanceof Number) {
//             long epochMilli = ((Number) source).longValue();
//             Instant instant = Instant.ofEpochMilli(epochMilli);
//             return LocalDate.ofInstant(instant, ZoneOffset.UTC);
//         }
//         // BigInteger – treat as epoch‑millis
//         if (source instanceof BigInteger) {
//             long epochMilli = ((BigInteger) source).longValue();
//             Instant instant = Instant.ofEpochMilli(epochMilli);
//             return LocalDate.ofInstant(instant, ZoneOffset.UTC);
//         }
//         // BigDecimal – treat as epoch‑millis (scale is ignored)
//         if (source instanceof BigDecimal) {
//             long epochMilli = ((BigDecimal) source).longValue();
//             Instant instant = Instant.ofEpochMilli(epochMilli);
//             return LocalDate.ofInstant(instant, ZoneOffset.UTC);
//         }
//         // AtomicLong – treat as epoch‑millis
//         if (source instanceof AtomicLong) {
//             long epochMilli = ((AtomicLong) source).get();
//             Instant instant = Instant.ofEpochMilli(epochMilli);
//             return LocalDate.ofInstant(instant, ZoneOffset.UTC);
//         }
//         // String – parse as ISO‑8601 date
//         if (source instanceof String) {
//             // Let LocalDate.parse throw DateTimeParseException if the string is invalid
//             return LocalDate.parse((String) source);
//         }
//         // --------------------------------------------------------------------
//         // Fallback to the supplied Converter (if any)
//         // --------------------------------------------------------------------
//         if (converter == null) {
//             throw new IllegalArgumentException("Unsupported source type " + source.getClass().getName() + " and no Converter supplied");
//         }
//         // Ask the converter for a ZonedDateTime
//         ZonedDateTime zdt = converter.convert(source, ZonedDateTime.class);
//         if (zdt == null)
//             throw new NullPointerException("Converter returned null for ZonedDateTime conversion");
//         return zdt.toLocalDate();
//     }

//     @Test
//     void toLocalDate_fromJavaUtilDate_returnsCorrectLocalDate() {
//         // GIVEN a java.util.Date representing 2023‑01‑15T12:34:56Z
//         Instant instant = Instant.parse("2023-01-15T12:34:56Z");
//         Date date = Date.from(instant);
//         // WHEN converting to LocalDate
//         LocalDate result = CalendarConversions.toLocalDate(date, converter);
//         // THEN the date part is extracted correctly (timezone is handled by the conversion logic)
//         assertEquals(LocalDate.of(2023, 1, 15), result);
//     }

//     @Test
//     void toLocalDate_fromZonedDateTime_returnsSameLocalDate() {
//         // GIVEN a ZonedDateTime in UTC
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 20, 10, 30, 0, 0, ZoneOffset.UTC);
//         // WHEN converting to LocalDate
//         LocalDate result = CalendarConversions.toLocalDate(zdt, converter);
//         // THEN the LocalDate matches the ZonedDateTime's date component
//         assertEquals(LocalDate.of(2023, 5, 20), result);
//     }

//     @Test
//     void toLocalDate_fromLocalDate_returnsIdenticalLocalDate() {
//         // GIVEN a LocalDate instance
//         LocalDate input = LocalDate.of(2022, 12, 31);
//         // WHEN converting to LocalDate
//         LocalDate result = CalendarConversions.toLocalDate(input, converter);
//         // THEN the result is the same instance/value
//         assertEquals(input, result);
//     }

//     @Test
//     void toLocalDate_fromLocalDateTime_returnsDateComponent() {
//         // GIVEN a LocalDateTime (no zone information)
//         LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
//         // WHEN converting to LocalDate
//         LocalDate result = CalendarConversions.toLocalDate(ldt, converter);
//         // THEN the date part is extracted correctly
//         assertEquals(LocalDate.of(2022, 12, 31), result);
//     }

//     @Test
//     void toLocalDate_fromInstant_returnsCorrectLocalDate() {
//         // GIVEN an Instant representing 2021‑07‑04T00:00:00Z
//         Instant instant = Instant.parse("2021-07-04T00:00:00Z");
//         // WHEN converting to LocalDate
//         LocalDate result = CalendarConversions.toLocalDate(instant, converter);
//         // THEN the UTC date is returned
//         assertEquals(LocalDate.of(2021, 7, 4), result);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("validConversionProvider")
//     void toLocalDate_validConversions(Object from, LocalDate expected, String description) {
//         Converter usedConverter = converter;
//         // For the DummyConvertible case we need a mock that returns the expected ZonedDateTime.
//         if (from instanceof DummyConvertible) {
//             usedConverter = Mockito.mock(Converter.class);
//             ZonedDateTime mockedZdt = ZonedDateTime.of(2023, 4, 1, 12, 0, 0, 0, ZoneOffset.UTC);
//             Mockito.when(usedConverter.convert(any(), eq(ZonedDateTime.class))).thenReturn(mockedZdt);
//         }
//         LocalDate result = CalendarConversions.toLocalDate(from, usedConverter);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("edgeCaseProvider")
//     void toLocalDate_edgeCases(Object from, LocalDate expected, String description) {
//         LocalDate result = CalendarConversions.toLocalDate(from, converter);
//         assertEquals(expected, result, description);
//     }

//     @Test
//     void toLocalDate_nullSource_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> CalendarConversions.toLocalDate(null, converter));
//     }

//     @Test
//     void toLocalDate_unparseableString_throwsDateTimeParseException() {
//         String bad = "not-a-date";
//         assertThrows(DateTimeParseException.class, () -> CalendarConversions.toLocalDate(bad, converter));
//     }

//     @Test
//     void toLocalDate_unsupportedObjectWithoutConverter_throwsIllegalArgumentException() {
//         Object unsupported = new Object();
//         assertThrows(IllegalArgumentException.class, () -> CalendarConversions.toLocalDate(unsupported, converter));
//     }

//     @Test
//     void toLocalDate_unsupportedObjectWithNullReturningConverter_throwsNullPointerException() {
//         // Mock a converter that returns null for any conversion request.
//         Converter mockConverter = Mockito.mock(Converter.class);
//         Mockito.when(mockConverter.convert(any(), eq(ZonedDateTime.class))).thenReturn(null);
//         Object unsupported = new Object();
//         assertThrows(NullPointerException.class, () -> CalendarConversions.toLocalDate(unsupported, mockConverter));
//     }

//     @Test
//     void toLocalDate_invalidIsoDateString_throwsDateTimeParseException() {
//         // February 30 does not exist
//         String invalid = "2022-02-30";
//         assertThrows(DateTimeParseException.class, () -> CalendarConversions.toLocalDate(invalid, converter));
//     }

//     @Test
//     void toLocalDate_unsupportedNumericType_Double_throwsIllegalArgumentException() {
//         Double unsupportedNumber = 12345.67;
//         assertThrows(IllegalArgumentException.class, () -> CalendarConversions.toLocalDate(unsupportedNumber, converter));
//     }

//     @Test
//     void toLocalDate_converterThrowsException_propagatesIt() {
//         // Mock converter that throws IllegalStateException when asked to convert.
//         Converter exploding = Mockito.mock(Converter.class);
//         Mockito.when(exploding.convert(any(), eq(ZonedDateTime.class))).thenThrow(new IllegalStateException("boom"));
//         assertThrows(IllegalStateException.class, () -> CalendarConversions.toLocalDate("2022-01-01", exploding));
//     }

//     @Test
//     void toLocalDate_converterReturnsWrongType_throwsClassCastException() {
//         // Mock converter that returns a LocalDate instead of ZonedDateTime.
//         Converter badReturn = Mockito.mock(Converter.class);
//         // Force a cast to satisfy the generic signature; at runtime this will cause a ClassCastException.
//         Mockito.when(badReturn.convert(any(), eq(ZonedDateTime.class))).thenReturn((ZonedDateTime) (Object) LocalDate.of(2022, 1, 1));
//         assertThrows(ClassCastException.class, () -> CalendarConversions.toLocalDate("2022-01-01", badReturn));
//     }
}