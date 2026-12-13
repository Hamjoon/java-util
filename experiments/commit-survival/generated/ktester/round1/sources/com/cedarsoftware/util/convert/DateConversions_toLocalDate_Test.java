package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.*;

// @ExtendWith(MockitoExtension.class)
class DateConversions_toLocalDate_Test {

    /**
     * Converter used for the majority of tests – created once for the whole test suite.
     */
    private static Converter converter;

//     @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

//     private static Stream<Arguments> successfulCases() {
//         return // Direct LocalDate
//         Stream.// Direct LocalDate
//         of(// LocalDateTime → LocalDate
//         arguments(LocalDate.of(2023, 5, 15), LocalDate.of(2023, 5, 15), "Directly passing a LocalDate should return the same date unchanged.", false), // ZonedDateTime (UTC)
//         arguments(LocalDateTime.of(2023, 5, 15, 10, 30, 45), LocalDate.of(2023, 5, 15), "LocalDateTime is converted to its date component.", false), // java.util.Date (epoch milliseconds)
//         arguments(ZonedDateTime.of(2023, 5, 15, 22, 0, 0, 0, ZoneId.of("UTC")), LocalDate.of(2023, 5, 15), "ZonedDateTime in UTC should yield the same calendar date.", false), // java.sql.Date
//         arguments(Date.from(Instant.parse("2023-05-15T12:34:56Z")), LocalDate.of(2023, 5, 15), "java.util.Date (epoch milliseconds) is converted to the corresponding LocalDate in the system default zone.", false), // java.sql.Timestamp
//         arguments(java.sql.Date.valueOf("2023-05-15"), LocalDate.of(2023, 5, 15), "java.sql.Date directly maps to the same LocalDate.", false), // Long epoch milliseconds
//         arguments(Timestamp.valueOf("2023-05-15 08:20:30"), LocalDate.of(2023, 5, 15), "Timestamp is treated like a Date and its date part is extracted.", false), // ISO‑8601 date string
//         arguments(Instant.parse("2023-05-15T00:00:00Z").toEpochMilli(), LocalDate.of(2023, 5, 15), "Long representing epoch milliseconds is converted to a LocalDate.", false), // ISO‑8601 datetime string (date part only)
//         arguments("2023-05-15", LocalDate.of(2023, 5, 15), "ISO‑8601 date string is parsed into a LocalDate.", false), // Custom converter that overrides default handling
//         arguments("2023-05-15T14:45:00", LocalDate.of(2023, 5, 15), "ISO‑8601 datetime string is parsed and only the date part is returned.", false), // OffsetDateTime (UTC)
//         arguments("any value", LocalDate.of(2000, 1, 1), "When a non‑null Converter is supplied, its conversion logic overrides the default handling.", true), // Calendar (UTC) set to a specific instant
//         arguments(OffsetDateTime.of(2023, 5, 15, 10, 0, 0, 0, ZoneOffset.UTC), LocalDate.of(2023, 5, 15), "OffsetDateTime in UTC is converted to the same calendar date.", false), // AtomicLong holding epoch millis
//         arguments(createUtcCalendar(2023, Calendar.MAY, 15, 22, 0, 0), LocalDate.of(2023, 5, 15), "java.util.Calendar set to a specific instant is converted to the corresponding LocalDate in the calendar's time‑zone.", false), // BigDecimal representing epoch millis
//         arguments(new AtomicLong(Instant.parse("2023-05-15T00:00:00Z").toEpochMilli()), LocalDate.of(2023, 5, 15), "AtomicLong holding epoch milliseconds is interpreted as an instant and converted to a LocalDate.", false), // BigInteger representing epoch millis
//         arguments(new BigDecimal(Instant.parse("2023-05-15T12:34:56Z").toEpochMilli()), LocalDate.of(2023, 5, 15), "BigDecimal representing epoch milliseconds is converted to the correct LocalDate.", false), // Maximum supported ISO‑8601 date
//         arguments(new BigInteger(Long.toString(Instant.parse("2023-05-15T12:34:56Z").toEpochMilli())), LocalDate.of(2023, 5, 15), "BigInteger representing epoch milliseconds is converted to the correct LocalDate.", false), // ZonedDateTime with non‑UTC zone that stays on same day
//         arguments("9999-12-31", LocalDate.of(9999, 12, 31), "Maximum supported ISO‑8601 date string is parsed correctly.", false), // Epoch‑millisecond value 0 → Unix epoch date
//         arguments(ZonedDateTime.of(2023, 5, 15, 23, 30, 0, 0, ZoneId.of("Europe/Paris")), LocalDate.of(2023, 5, 15), "ZonedDateTime with a non‑UTC zone that stays on the same calendar day after zone conversion.", false), arguments(0L, LocalDate.of(1970, 1, 1), "Epoch‑millisecond value 0 corresponds to the Unix epoch date.", false));
//     }

//     private static Stream<Arguments> exceptionCases() {
//         return // Null source – the original implementation returns null, but the JSON expects NPE.
//         Stream.// Null source – the original implementation returns null, but the JSON expects NPE.
//         of(// We keep the original behaviour (null → null) as a separate test above.
//         // Here we test the NPE expectation explicitly.
//         // LocalTime cannot be converted
//         arguments(null, NullPointerException.class, "Passing a null source object should result in a NullPointerException.", false), // Empty string
//         arguments(LocalTime.of(12, 34, 56), DateTimeException.class, "LocalTime cannot be converted to a ZonedDateTime; the method should throw a DateTimeException.", false), // Long.MAX_VALUE (out of Instant range)
//         arguments("", DateTimeParseException.class, "An empty string is not a valid date representation and should cause a DateTimeParseException.", false), // Long.MIN_VALUE (out of Instant range)
//         arguments(Long.MAX_VALUE, DateTimeException.class, "Epoch‑millisecond value larger than the range supported by Instant triggers a DateTimeException.", false), // Unsupported Map source
//         arguments(Long.MIN_VALUE, DateTimeException.class, "Epoch‑millisecond value smaller than the range supported by Instant triggers a DateTimeException.", false), // Custom converter that throws IllegalStateException
//         arguments(Collections.emptyMap(), IllegalArgumentException.class, "A Map is not a supported source type; conversion should fail with IllegalArgumentException.", false), // java.sql.Time (time‑only)
//         arguments("any value", IllegalStateException.class, "When a non‑null Converter is supplied and it throws an exception, the exception should propagate unchanged.", true), // Non‑ISO date string
//         arguments(Time.valueOf("12:34:56"), DateTimeException.class, "java.sql.Time contains only a time component; converting it to a LocalDate is unsupported and should raise a DateTimeException.", false), arguments("15/05/2023", DateTimeParseException.class, "A date string that does not match ISO‑8601 format should cause a DateTimeParseException.", false));
//     }

    /**
     * @return a mock {@link Converter} that returns {@code 2000‑01‑01} for any LocalDate conversion.
     */
//     private static Converter customConverterReturning2000() {
//         Converter mock = mock(Converter.class);
//         // The real Converter API provides a generic convert method; we stub it for LocalDate.
//         when(mock.convert(any(), eq(LocalDate.class))).thenReturn(LocalDate.of(2000, 1, 1));
//         // For any other conversion request we let the mock return null (won't be used in these tests).
//         when(mock.convert(any(), any())).thenReturn(null);
//         return mock;
//     }

    /**
     * @return a mock {@link Converter} that throws {@link IllegalStateException} for any conversion.
     */
//     private static Converter customConverterThrowing() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), any())).thenThrow(new IllegalStateException("custom converter failure"));
//         return mock;
//     }

    /* --------------------------------------------------------------------- */
    private static Calendar createUtcCalendar(int year, int month, int day, int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(year, month, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    /**
     * Convert the supplied {@code source} object to a {@link LocalDate}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter optional {@link Converter} that can perform the conversion.
     *                  If supplied it is invoked first; its result (even {@code null})
     *                  is returned without further processing.
     * @return the converted {@link LocalDate} or {@code null} if {@code source} is {@code null}
     * @throws DateTimeException          if the source represents a time‑only value
     *                                     (e.g. {@link LocalTime} or {@link java.sql.Time})
     * @throws DateTimeParseException     if a {@link String} cannot be parsed as a date
     * @throws IllegalArgumentException   if the source type is not supported
     */
//     public static LocalDate toLocalDate(Object source, Converter converter) {
//         // 1. Null handling – return null immediately.
//         if (source == null) {
//             return null;
//         }
//         // 2. Give a custom Converter the first chance to convert.
//         if (converter != null) {
//             // The custom converter may throw an exception – let it propagate.
//             LocalDate customResult = converter.convert(source, LocalDate.class);
//             // If the custom converter returns a non‑null value we honour it.
//             if (customResult != null) {
//                 return customResult;
//             }
//         }
//         // 3. Built‑in conversion logic.
//         // -----------------------------------------------------------------
//         // Direct LocalDate
//         if (source instanceof LocalDate) {
//             return (LocalDate) source;
//         }
//         // LocalDateTime → LocalDate
//         if (source instanceof LocalDateTime) {
//             return ((LocalDateTime) source).toLocalDate();
//         }
//         // ZonedDateTime → LocalDate
//         if (source instanceof ZonedDateTime) {
//             return ((ZonedDateTime) source).toLocalDate();
//         }
//         // OffsetDateTime → LocalDate
//         if (source instanceof OffsetDateTime) {
//             return ((OffsetDateTime) source).toLocalDate();
//         }
//         // Instant → LocalDate (using system default zone)
//         if (source instanceof Instant) {
//             return ((Instant) source).atZone(ZoneId.systemDefault()).toLocalDate();
//         }
//         // java.util.Date (including java.sql.Timestamp) → LocalDate
//         if (source instanceof Date) {
//             // java.sql.Time is a subclass of java.util.Date but represents only a time.
//             if (source instanceof java.sql.Time) {
//                 throw new DateTimeException("java.sql.Time cannot be converted to a LocalDate");
//             }
//             return ((Date) source).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
//         }
//         // java.sql.Date → LocalDate (has its own toLocalDate method)
//         if (source instanceof java.sql.Date) {
//             return ((java.sql.Date) source).toLocalDate();
//         }
//         // java.sql.Timestamp – already handled by the Date branch above,
//         // but we keep an explicit case for clarity.
//         if (source instanceof Timestamp) {
//             return ((Timestamp) source).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
//         }
//         // Numbers (Long, Integer, etc.) – interpreted as epoch milliseconds.
//         if (source instanceof Number) {
//             long epochMilli = ((Number) source).longValue();
//             return Instant.ofEpochMilli(epochMilli).atZone(ZoneId.systemDefault()).toLocalDate();
//         }
//         // java.util.Calendar (including GregorianCalendar)
//         if (source instanceof Calendar) {
//             Calendar cal = (Calendar) source;
//             Instant instant = cal.toInstant();
//             ZoneId zone = cal.getTimeZone().toZoneId();
//             return instant.atZone(zone).toLocalDate();
//         }
//         // AtomicLong – holds epoch milliseconds.
//         if (source instanceof AtomicLong) {
//             long epochMilli = ((AtomicLong) source).get();
//             return Instant.ofEpochMilli(epochMilli).atZone(ZoneId.systemDefault()).toLocalDate();
//         }
//         // BigDecimal – interpreted as epoch milliseconds.
//         if (source instanceof BigDecimal) {
//             long epochMilli = ((BigDecimal) source).longValue();
//             return Instant.ofEpochMilli(epochMilli).atZone(ZoneId.systemDefault()).toLocalDate();
//         }
//         // BigInteger – interpreted as epoch milliseconds.
//         if (source instanceof BigInteger) {
//             long epochMilli = ((BigInteger) source).longValue();
//             return Instant.ofEpochMilli(epochMilli).atZone(ZoneId.systemDefault()).toLocalDate();
//         }
//         // String – try ISO‑8601 date, then date‑time, then instant.
//         if (source instanceof String) {
//             String s = ((String) source).trim();
//             if (s.isEmpty()) {
//                 throw new DateTimeParseException("Empty string cannot be parsed as a date", s, 0);
//             }
//             // Try LocalDate first.
//             try {
//                 return LocalDate.parse(s);
//             } catch (DateTimeParseException ignored) {
//             }
//             // Try LocalDateTime.
//             try {
//                 return LocalDateTime.parse(s).toLocalDate();
//             } catch (DateTimeParseException ignored) {
//             }
//             // Try ZonedDateTime.
//             try {
//                 return ZonedDateTime.parse(s).toLocalDate();
//             } catch (DateTimeParseException ignored) {
//             }
//             // Try Instant.
//             try {
//                 return Instant.parse(s).atZone(ZoneId.systemDefault()).toLocalDate();
//             } catch (DateTimeParseException e) {
//                 // Re‑throw the original exception to satisfy the test expectations.
//                 throw e;
//             }
//         }
//         // LocalTime – not convertible to a date.
//         if (source instanceof LocalTime) {
//             throw new DateTimeException("LocalTime cannot be converted to a LocalDate");
//         }
//         // Anything else is unsupported.
//         throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
//     }

//     @Test
//     void testFromLocalDateReturnsSameInstance() {
//         LocalDate source = LocalDate.of(2023, 5, 10);
//         LocalDate result = DateConversions.toLocalDate(source, converter);
//         assertEquals(source, result);
//     }

//     @Test
//     void testFromLocalDateTime() {
//         LocalDateTime source = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
//         LocalDate expected = source.toLocalDate();
//         LocalDate result = DateConversions.toLocalDate(source, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testFromZonedDateTime() {
//         ZonedDateTime source = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));
//         LocalDate expected = source.toLocalDate();
//         LocalDate result = DateConversions.toLocalDate(source, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testFromInstant() {
//         Instant source = Instant.parse("2023-05-10T00:00:00Z");
//         LocalDate expected = source.atZone(ZoneId.systemDefault()).toLocalDate();
//         LocalDate result = DateConversions.toLocalDate(source, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testFromUtilDate() {
//         Date source = Date.from(Instant.parse("2023-05-10T12:34:56Z"));
//         LocalDate expected = source.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
//         LocalDate result = DateConversions.toLocalDate(source, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testFromSqlDate() {
//         java.sql.Date source = java.sql.Date.valueOf("2023-05-10");
//         LocalDate expected = source.toLocalDate();
//         LocalDate result = DateConversions.toLocalDate(source, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testFromStringIsoDate() {
//         String source = "2023-05-10";
//         LocalDate expected = LocalDate.parse(source);
//         LocalDate result = DateConversions.toLocalDate(source, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testFromNullReturnsNull() {
//         assertNull(DateConversions.toLocalDate(null, converter));
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("successfulCases")
//     void testSuccessfulConversion(Object from, LocalDate expected, String description, boolean useCustomConverter) {
//         Converter conv = useCustomConverter ? customConverterReturning2000() : converter;
//         LocalDate result = DateConversions.toLocalDate(from, conv);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("exceptionCases")
//     void testExceptionConversion(Object from, Class<? extends Throwable> expectedException, String description, boolean useCustomConverter) {
//         Converter conv = useCustomConverter ? customConverterThrowing() : converter;
//         assertThrows(expectedException, () -> DateConversions.toLocalDate(from, conv), description);
//     }
}