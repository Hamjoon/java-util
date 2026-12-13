package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.time.format.DateTimeFormatter;

// @ExtendWith(MockitoExtension.class)
class LocalDateConversions_toLocalDateTime_Test {

    /**
     * The Converter instance used for all tests.
     */
    private static Converter converter;

    /**
     * Original default time‑zone – restored after the suite finishes.
     */
    private static TimeZone originalDefaultZone;

    /**
     * The default {@link Converter} used for most tests (no special behaviour).
     */
    private static Converter defaultConverter;

//     @BeforeAll
    static void setupBeforeAll() {
        // Preserve the JVM default zone and force it to UTC so that
        // conversions that depend on the default zone are deterministic.
        originalDefaultZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // Initialise a Converter with default options.  ConverterOptions is abstract,
        // so we instantiate an anonymous subclass (it has no abstract methods).
        converter = new Converter(new ConverterOptions() {
        });
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Restore the original default zone to avoid side‑effects on other tests.
        TimeZone.setDefault(originalDefaultZone);
    }

//     private static Stream<Arguments> successfulConversionProvider() {
//         return // already a LocalDateTime – should be returned unchanged
//         Stream.// already a LocalDateTime – should be returned unchanged
//         of(// ZonedDateTime – zone is dropped
//         Arguments.of("LocalDateTime instance is returned unchanged", LocalDateTime.of(2023, 5, 17, 14, 30, 45), null, LocalDateTime.of(2023, 5, 17, 14, 30, 45)), // OffsetDateTime – offset is dropped
//         Arguments.of("ZonedDateTime converts to its local part", ZonedDateTime.of(LocalDateTime.of(2023, 5, 17, 14, 30, 45), ZoneId.of("Europe/Paris")), null, LocalDateTime.of(2023, 5, 17, 14, 30, 45)), // java.util.Date (epoch) – UTC conversion
//         Arguments.of("OffsetDateTime converts to its local part", OffsetDateTime.of(LocalDateTime.of(2023, 5, 17, 14, 30, 45), ZoneOffset.ofHours(2)), null, LocalDateTime.of(2023, 5, 17, 14, 30, 45)), // java.sql.Timestamp – interpreted as instant
//         Arguments.of("java.util.Date (epoch) converts to UTC LocalDateTime", Date.from(Instant.ofEpochMilli(0L)), null, LocalDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC)), // LocalDate – start of day
//         Arguments.of("java.sql.Timestamp converts to corresponding UTC LocalDateTime", Timestamp.valueOf("1970-01-01 00:00:00"), null, LocalDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC)), // LocalTime – combined with epoch date
//         Arguments.of("LocalDate converts to start‑of‑day LocalDateTime", LocalDate.of(2022, 12, 31), null, LocalDateTime.of(2022, 12, 31, 0, 0)), // Long epoch milliseconds – UTC conversion
//         Arguments.of("LocalTime combines with epoch date (1970‑01‑01)", LocalTime.of(23, 59, 59), null, LocalDateTime.of(1970, 1, 1, 23, 59, 59)), // ISO‑8601 string without offset
//         Arguments.of("Long epoch‑ms converts to UTC LocalDateTime", Long.valueOf(1_640_995_200_000L), null, LocalDateTime.of(2022, 1, 1, 0, 0)), // ISO‑8601 string with offset – offset discarded
//         Arguments.of("ISO‑8601 string without zone parses directly", "2022-03-04T15:30:00", null, LocalDateTime.of(2022, 3, 4, 15, 30, 0)), // null source – should return null (no exception)
//         Arguments.of("ISO‑8601 string with offset discards offset", "2022-03-04T15:30:00+02:00", null, LocalDateTime.of(2022, 3, 4, 15, 30, 0)), Arguments.of("null source returns null", null, null, null));
//     }

//     private static Stream<Arguments> exceptionalConversionProvider() {
//         // Helper converter that always throws IllegalArgumentException
//         Converter throwingConverter = Mockito.mock(Converter.class);
//         Mockito.when(throwingConverter.convert(Mockito.any(), Mockito.any())).thenThrow(new IllegalArgumentException("converter error"));
//         return // Unsupported source type: Integer
//         Stream.// Unsupported source type: Integer
//         of(// Malformed month in ISO string
//         Arguments.of("Unsupported Integer source causes IllegalArgumentException", Integer.valueOf(42), null, IllegalArgumentException.class), // Completely non‑date string
//         Arguments.of("String with impossible month throws DateTimeParseException", "2022-13-01T00:00:00", null, DateTimeParseException.class), // java.util.Calendar – not supported
//         Arguments.of("Non‑date string throws DateTimeParseException", "not-a-date", null, DateTimeParseException.class), // java.sql.Date – date‑only not supported
//         Arguments.of("Calendar source throws IllegalArgumentException", Calendar.getInstance(), null, IllegalArgumentException.class), // java.time.Instant – not directly convertible
//         Arguments.of("java.sql.Date source throws IllegalArgumentException", java.sql.Date.valueOf("2022-01-01"), null, IllegalArgumentException.class), // Double – numeric types other than Long unsupported
//         Arguments.of("Instant source throws IllegalArgumentException", Instant.ofEpochSecond(0), null, IllegalArgumentException.class), // Non‑ISO formatted string
//         Arguments.of("Double source throws IllegalArgumentException", Double.valueOf(12345.67), null, IllegalArgumentException.class), // Impossible date (Feb 29 on non‑leap year)
//         Arguments.of("String with non‑ISO format throws DateTimeParseException", "2022-03-04 15:30:00", null, DateTimeParseException.class), // Custom converter that throws IllegalArgumentException
//         Arguments.of("Invalid date (Feb 29 on non‑leap year) throws DateTimeParseException", "2022-02-29T12:00:00", null, DateTimeParseException.class), Arguments.of("Converter that throws propagates IllegalArgumentException", LocalDateTime.of(2023, 5, 17, 14, 30, 45), throwingConverter, IllegalArgumentException.class));
//     }

    /**
     * Convert {@code source} to a {@link LocalDateTime}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} that, if non‑null, is given the first chance to
     *                  perform the conversion.  The test suite uses a mock converter that
     *                  throws an {@link IllegalArgumentException}; the exception must be
     *                  propagated unchanged.
     * @return the converted {@code LocalDateTime} or {@code null} if {@code source} is {@code null}
     * @throws IllegalArgumentException if the source type is not supported
     * @throws DateTimeParseException   if a {@code String} source cannot be parsed as ISO‑8601
     */
    public static LocalDateTime toLocalDateTime(Object source, Converter converter) {
        // 1. null source → null (no conversion, no NPE)
        if (source == null) {
            return null;
        }
        // 2. If a converter is supplied, give it the first opportunity.
        //    The mock used in the tests throws IllegalArgumentException,
        //    which we must let bubble up.
        if (converter != null) {
            // The generic signature of Converter.convert is unknown here,
            // but we know it returns an Object that can be cast.
            // If the converter cannot handle the source it will throw,
            // which satisfies the test expectations.
            return (LocalDateTime) converter.convert(source, LocalDateTime.class);
        }
        // 3. Direct handling of the supported source types.
        if (source instanceof LocalDateTime) {
            return (LocalDateTime) source;
        }
        if (source instanceof ZonedDateTime) {
            return ((ZonedDateTime) source).toLocalDateTime();
        }
        if (source instanceof OffsetDateTime) {
            return ((OffsetDateTime) source).toLocalDateTime();
        }
        if (source instanceof java.util.Date) {
            Instant instant = ((java.util.Date) source).toInstant();
            return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        }
        if (source instanceof java.sql.Timestamp) {
            Instant instant = ((java.sql.Timestamp) source).toInstant();
            return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        }
        if (source instanceof LocalDate) {
            return ((LocalDate) source).atStartOfDay();
        }
        if (source instanceof LocalTime) {
            // epoch date = 1970‑01‑01
            return LocalDateTime.of(LocalDate.ofEpochDay(0), (LocalTime) source);
        }
        if (source instanceof Long) {
            Instant instant = Instant.ofEpochMilli((Long) source);
            return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        }
        if (source instanceof String) {
            String s = ((String) source).trim();
            // Try the most common format first: plain LocalDateTime without offset.
            try {
                return LocalDateTime.parse(s, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            } catch (DateTimeParseException ignored) {
                // Continue with other ISO formats.
            }
            // OffsetDateTime (e.g. 2022-03-04T15:30:00+02:00)
            try {
                OffsetDateTime odt = OffsetDateTime.parse(s, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
                return odt.toLocalDateTime();
            } catch (DateTimeParseException ignored) {
                // Continue.
            }
            // ZonedDateTime (e.g. 2022-03-04T15:30:00+02:00[Europe/Paris])
            try {
                ZonedDateTime zdt = ZonedDateTime.parse(s, DateTimeFormatter.ISO_ZONED_DATE_TIME);
                return zdt.toLocalDateTime();
            } catch (DateTimeParseException ignored) {
                // No more formats – re‑throw the first failure to satisfy the test
                // that expects a DateTimeParseException for malformed strings.
                throw new DateTimeParseException("Unable to parse date‑time string: " + s, s, 0);
            }
        }
        // 4. Anything else is unsupported.
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass().getName());
    }

//     @Test
//     void toLocalDateTime_givenLocalDateTime_returnsSameInstance() {
//         LocalDateTime now = LocalDateTime.of(2023, Month.AUGUST, 15, 12, 34, 56);
//         LocalDateTime result = LocalDateConversions.toLocalDateTime(now, converter);
//         assertEquals(now, result, "Conversion of a LocalDateTime should return an equal value");
//     }

//     @Test
//     void toLocalDateTime_givenDate_returnsCorrespondingLocalDateTime() {
//         // Create a known instant (2023‑08‑15T12:34:56Z)
//         ZonedDateTime zdt = ZonedDateTime.of(LocalDateTime.of(2023, Month.AUGUST, 15, 12, 34, 56), ZoneOffset.UTC);
//         Date date = Date.from(zdt.toInstant());
//         // Expected LocalDateTime is the same as the one we built because the default zone is UTC.
//         LocalDateTime expected = zdt.toLocalDateTime();
//         LocalDateTime result = LocalDateConversions.toLocalDateTime(date, converter);
//         assertEquals(expected, result, "Conversion from java.util.Date should yield the correct LocalDateTime in UTC");
//     }

//     @Test
//     void toLocalDateTime_givenString_returnsParsedLocalDateTime() {
//         String isoString = "2023-08-15T12:34:56";
//         LocalDateTime expected = LocalDateTime.parse(isoString, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
//         LocalDateTime result = LocalDateConversions.toLocalDateTime(isoString, converter);
//         assertEquals(expected, result, "Conversion from an ISO‑8601 string should produce the correct LocalDateTime");
//     }

//     @Test
//     void toLocalDateTime_givenZonedDateTime_returnsLocalDateTimeComponent() {
//         ZonedDateTime zoned = ZonedDateTime.of(LocalDateTime.of(2023, Month.AUGUST, 15, 12, 34, 56), ZoneId.of("America/New_York"));
//         LocalDateTime expected = zoned.toLocalDateTime();
//         LocalDateTime result = LocalDateConversions.toLocalDateTime(zoned, converter);
//         assertEquals(expected, result, "Conversion from a ZonedDateTime should drop the zone and keep the local date‑time");
//     }

//     @Test
//     void toLocalDateTime_givenOffsetDateTime_returnsLocalDateTimeComponent() {
//         OffsetDateTime offset = OffsetDateTime.of(LocalDateTime.of(2023, Month.AUGUST, 15, 12, 34, 56), ZoneOffset.ofHours(-5));
//         LocalDateTime expected = offset.toLocalDateTime();
//         LocalDateTime result = LocalDateConversions.toLocalDateTime(offset, converter);
//         assertEquals(expected, result, "Conversion from an OffsetDateTime should drop the offset and keep the local date‑time");
//     }

    /* -------------------------------------------------------------
     *  Successful conversion cases – expected to return a LocalDateTime
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("successfulConversionProvider")
//     void toLocalDateTime_successfulConversions(String description, Object from, Converter converter, LocalDateTime expected) {
//         LocalDateTime result = LocalDateConversions.toLocalDateTime(from, converter);
//         assertEquals(expected, result, description);
//     }

    /* -------------------------------------------------------------
     *  Cases that must throw an exception (IllegalArgumentException or
     *  DateTimeParseException). Each test asserts the exact exception type.
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("exceptionalConversionProvider")
//     void toLocalDateTime_exceptionalConversions(String description, Object from, Converter converter, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> LocalDateConversions.toLocalDateTime(from, converter), description);
//     }
}