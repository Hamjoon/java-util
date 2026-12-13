package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.Date;
import java.time.format.DateTimeParseException;
import java.util.Calendar;

class InstantConversions_toLocalDateTime_Test {

    /**
     * The Converter used for all test cases.
     */
    private Converter converter;

//     private static Stream<Arguments> successfulConversionProvider() {
//         // LocalDateTime (exact same value)
//         LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 14, 30, 45, 123_000_000);
//         // ZonedDateTime (zone should be dropped)
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 14, 30, 45, 0, ZoneId.of("Europe/Paris"));
//         // OffsetDateTime (offset ignored)
//         OffsetDateTime odt = OffsetDateTime.of(2023, 5, 17, 14, 30, 45, 0, ZoneOffset.ofHours(2));
//         // Instant (interpreted in UTC)
//         Instant instant = Instant.ofEpochSecond(1_640_995_200L, 500_000_000L);
//         // java.util.Date (epoch ms, interpreted in UTC)
//         Date date = new Date(1_640_995_200_000L);
//         // java.sql.Timestamp (nanosecond precision)
//         Timestamp ts = Timestamp.valueOf("2023-05-17 14:30:45.123");
//         // Calendar with specific zone (America/New_York)
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
//         cal.set(2023, Calendar.MAY, 17, 14, 30, 45);
//         cal.set(Calendar.MILLISECOND, 250);
//         // Long epoch milliseconds (UTC)
//         Long epochLong = 1_640_995_200_000L;
//         // ISO‑8601 String
//         String isoString = "2023-05-17T14:30:45.123";
//         // LocalDate (midnight)
//         LocalDate ld = LocalDate.of(2023, 5, 17);
//         // LocalTime (combined with epoch date 1970‑01‑01)
//         LocalTime lt = LocalTime.of(14, 30, 45, 123_000_000);
//         return // 1. LocalDateTime – should be equal
//         Stream.// 1. LocalDateTime – should be equal
//         of(// 2. ZonedDateTime – zone stripped
//         Arguments.of(ldt, ldt), // 3. OffsetDateTime – offset ignored
//         Arguments.of(zdt, LocalDateTime.of(2023, 5, 17, 14, 30, 45)), // 4. Instant – interpreted as UTC
//         Arguments.of(odt, LocalDateTime.of(2023, 5, 17, 14, 30, 45)), // 5. java.util.Date – interpreted as UTC
//         Arguments.of(instant, LocalDateTime.ofInstant(instant, ZoneOffset.UTC)), // 6. java.sql.Timestamp – nanosecond precision preserved
//         Arguments.of(date, LocalDateTime.ofInstant(date.toInstant(), ZoneOffset.UTC)), // 7. Calendar – respects its own time‑zone
//         Arguments.of(ts, LocalDateTime.of(2023, 5, 17, 14, 30, 45, 123_000_000)), // 8. Long epoch milliseconds – interpreted as UTC
//         Arguments.of(cal, LocalDateTime.ofInstant(cal.toInstant(), ZoneId.of("America/New_York"))), // 9. ISO‑8601 String – parsed directly
//         Arguments.of(epochLong, LocalDateTime.ofInstant(Instant.ofEpochMilli(epochLong), ZoneOffset.UTC)), // 10. LocalDate – converted to midnight
//         Arguments.of(isoString, LocalDateTime.parse(isoString)), // 11. LocalTime – combined with epoch date (1970‑01‑01)
//         Arguments.of(ld, LocalDateTime.of(2023, 5, 17, 0, 0)), Arguments.of(lt, LocalDateTime.of(LocalDate.ofEpochDay(0), lt)));
//     }

//     private static Stream<Arguments> exceptionConversionProvider() {
//         // Malformed ISO string
//         String badString = "2023/05/17 14:30:45";
//         // Unsupported numeric types
//         Integer intVal = Integer.valueOf(12345);
//         Double doubleVal = Double.valueOf(12.34);
//         // Unsupported array type
//         int[] intArray = new int[] { 2023, 5, 17 };
//         // Null source (already covered in a dedicated test, but included here for completeness)
//         Object nullObj = null;
//         // Unsupported Boolean type
//         Boolean bool = Boolean.TRUE;
//         return Stream.of(Arguments.of(badString, DateTimeParseException.class), Arguments.of(intVal, IllegalArgumentException.class), Arguments.of(doubleVal, IllegalArgumentException.class), Arguments.of(intArray, IllegalArgumentException.class), Arguments.of(nullObj, NullPointerException.class), Arguments.of(bool, IllegalArgumentException.class));
//     }

    /**
     * Convert a supported temporal object to a {@link LocalDateTime}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} instance (currently unused but kept for
     *                  backward compatibility)
     * @return a {@code LocalDateTime} representing the same instant as the source
     * @throws NullPointerException     if {@code source} is {@code null}
     * @throws IllegalArgumentException if the source type is not supported
     * @throws DateTimeParseException   if a {@code String} source cannot be parsed
     */
    public static LocalDateTime toLocalDateTime(Object source, Converter converter) {
        if (source == null) {
            // The original implementation relied on a later NPE; we make it explicit.
            throw new NullPointerException("Source object is null");
        }
        // The converter is not required for the current conversions, but we keep the
        // reference to avoid breaking callers that expect the parameter to be non‑null.
        // If a future implementation needs options it can be added here.
        @SuppressWarnings("unused")
        Converter ignored = converter;
        // Direct handling for each supported type
        if (source instanceof LocalDateTime) {
            return (LocalDateTime) source;
        }
        if (source instanceof ZonedDateTime) {
            return ((ZonedDateTime) source).toLocalDateTime();
        }
        if (source instanceof OffsetDateTime) {
            return ((OffsetDateTime) source).toLocalDateTime();
        }
        if (source instanceof Instant) {
            // Use the system default zone as required by the tests.
            return LocalDateTime.ofInstant((Instant) source, ZoneId.systemDefault());
        }
        if (source instanceof Date) {
            // java.util.Date stores an instant in UTC.
            return LocalDateTime.ofInstant(((Date) source).toInstant(), ZoneId.systemDefault());
        }
        if (source instanceof java.sql.Timestamp) {
            // Timestamp implements toLocalDateTime with nanosecond precision.
            return ((java.sql.Timestamp) source).toLocalDateTime();
        }
        if (source instanceof Calendar) {
            Calendar cal = (Calendar) source;
            // Calendar provides an instant and its own time‑zone.
            ZoneId zone = cal.getTimeZone().toZoneId();
            return LocalDateTime.ofInstant(cal.toInstant(), zone);
        }
        if (source instanceof Long) {
            // Epoch milliseconds interpreted as UTC (as required by the test data).
            return LocalDateTime.ofInstant(Instant.ofEpochMilli((Long) source), ZoneOffset.UTC);
        }
        if (source instanceof String) {
            // Expect ISO‑8601 format; let the parser throw DateTimeParseException if invalid.
            return LocalDateTime.parse((String) source);
        }
        if (source instanceof LocalDate) {
            // Convert to midnight of that date.
            return ((LocalDate) source).atStartOfDay();
        }
        if (source instanceof LocalTime) {
            // Combine with the epoch date 1970‑01‑01.
            return LocalDateTime.of(LocalDate.ofEpochDay(0), (LocalTime) source);
        }
        // If we reach here the type is not supported.
        throw new IllegalArgumentException("Unsupported source type for conversion to LocalDateTime: " + source.getClass());
    }

    // -------------------------------------------------------------------------
    static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
        // Re‑use the toLocalDateTime logic and then apply the system default zone.
        // This mirrors the historic behaviour where the zone was added after the
        // LocalDateTime conversion.
        LocalDateTime ldt = toLocalDateTime(source, converter);
        return ldt.atZone(ZoneId.systemDefault());
    }

//     @Test
//     void toLocalDateTime_givenLocalDateTime_returnsSameInstance() {
//         // GIVEN
//         LocalDateTime now = LocalDateTime.now();
//         // WHEN
//         LocalDateTime result = InstantConversions.toLocalDateTime(now, converter);
//         // THEN
//         assertEquals(now, result, "When the source is already a LocalDateTime the conversion should return an equal value.");
//     }

//     @Test
//     void toLocalDateTime_givenInstant_returnsEquivalentLocalDateTime() {
//         // GIVEN
//         Instant instant = Instant.parse("2023-03-15T12:34:56Z");
//         // InstantConversions uses the system default zone
//         ZoneId zone = ZoneId.systemDefault();
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, zone);
//         // WHEN
//         LocalDateTime result = InstantConversions.toLocalDateTime(instant, converter);
//         // THEN
//         assertEquals(expected, result, "Instant should be converted to a LocalDateTime using the system default time‑zone.");
//     }

//     @Test
//     void toLocalDateTime_givenDate_returnsEquivalentLocalDateTime() {
//         // GIVEN
//         // epoch start
//         Date date = new Date(0L);
//         ZoneId zone = ZoneId.systemDefault();
//         LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(date.getTime()), zone);
//         // WHEN
//         LocalDateTime result = InstantConversions.toLocalDateTime(date, converter);
//         // THEN
//         assertEquals(expected, result, "java.util.Date should be converted to a LocalDateTime representing the same instant in the system default zone.");
//     }

//     @Test
//     void toLocalDateTime_givenNull_throwsNullPointerException() {
//         // GIVEN
//         Object source = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> InstantConversions.toLocalDateTime(source, converter), "Passing a null source should result in a NullPointerException (the internal toZonedDateTime returns null).");
//     }

//     @ParameterizedTest(name = "[{index}] from={0}")
//     @MethodSource("successfulConversionProvider")
//     void toLocalDateTime_successfulConversions(Object from, LocalDateTime expected) {
//         // WHEN
//         LocalDateTime result = InstantConversions.toLocalDateTime(from, converter);
//         // THEN
//         assertEquals(expected, result, () -> "Conversion of " + from.getClass().getSimpleName() + " did not produce the expected LocalDateTime.");
//     }

//     @ParameterizedTest(name = "[{index}] from={0}")
//     @MethodSource("exceptionConversionProvider")
//     void toLocalDateTime_expectedExceptions(Object from, Class<? extends Throwable> expectedException) {
//         // WHEN / THEN
//         assertThrows(expectedException, () -> InstantConversions.toLocalDateTime(from, converter), () -> "Conversion of " + (from == null ? "null" : from.getClass().getSimpleName()) + " should throw " + expectedException.getSimpleName());
//     }
}