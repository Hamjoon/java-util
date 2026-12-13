package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.Calendar;
import java.time.format.DateTimeParseException;
import java.util.Date;

// @ExtendWith(MockitoExtension.class)
class DateConversions_toLocalDateTime_Test {

    /**
     * Shared Converter used by all test cases.
     */
    private static Converter converter;

//     @Mock
    Converter // Mockito will inject a mock
    throwingConverter;

    /**
     * Simple holder for parameterised test arguments.
     */
    private static final class ArgumentsHolder {

        final Object from;

        final LocalDateTime expected;

        final String description;

        ArgumentsHolder(Object from, LocalDateTime expected, String description) {
            this.from = from;
            this.expected = expected;
            this.description = description;
        }
    }

//     private static Stream<ArgumentsHolder> validConversionProvider() {
//         return // LocalDateTime – identity conversion
//         Stream.// LocalDateTime – identity conversion
//         of(// ZonedDateTime – zone is discarded
//         new ArgumentsHolder(LocalDateTime.of(2023, 5, 10, 15, 30, 45), LocalDateTime.of(2023, 5, 10, 15, 30, 45), "LocalDateTime should be returned unchanged"), // OffsetDateTime – offset ignored
//         new ArgumentsHolder(ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("Europe/Paris")), LocalDateTime.of(2023, 5, 10, 15, 30, 45), "ZonedDateTime should be converted to its LocalDateTime part"), // Instant – interpreted in the JVM default zone
//         new ArgumentsHolder(OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneOffset.ofHours(2)), LocalDateTime.of(2023, 5, 10, 15, 30, 45), "OffsetDateTime should be converted to a plain LocalDateTime"), // java.util.Date – same as Instant conversion
//         new ArgumentsHolder(Instant.parse("2023-05-10T13:30:45Z"), LocalDateTime.ofInstant(Instant.parse("2023-05-10T13:30:45Z"), ZoneId.systemDefault()), "Instant should be converted using the system default zone"), // Calendar – respects its own time‑zone
//         new ArgumentsHolder(java.util.Date.from(Instant.parse("2023-05-10T13:30:45Z")), LocalDateTime.ofInstant(Instant.parse("2023-05-10T13:30:45Z"), ZoneId.systemDefault()), "java.util.Date should be converted via its epoch millis"), // ISO‑LOCAL‑DATE‑TIME string
//         new ArgumentsHolder(calendarWithInstantAndZone(Instant.parse("2023-05-10T13:30:45Z"), TimeZone.getTimeZone("UTC")), LocalDateTime.ofInstant(Instant.parse("2023-05-10T13:30:45Z"), ZoneId.of("UTC")), "Calendar should be converted using its embedded time‑zone"), // Long epoch milliseconds – system default zone
//         new ArgumentsHolder("2023-05-10T15:30:45", LocalDateTime.parse("2023-05-10T15:30:45"), "String in ISO_LOCAL_DATE_TIME format should be parsed"), new ArgumentsHolder(Long.valueOf(Instant.parse("2023-05-10T13:30:45Z").toEpochMilli()), LocalDateTime.ofInstant(Instant.ofEpochMilli(Instant.parse("2023-05-10T13:30:45Z").toEpochMilli()), ZoneId.systemDefault()), "Long epoch millis should be interpreted as an Instant"));
//     }

//     private static Stream<String> invalidStringProvider() {
//         return // wrong delimiter
//         Stream.// wrong delimiter
//         of(// hour/minute out of range
//         "2023/05/10 15:30:45", // empty string
//         "2023-05-10T25:61:00", "");
//     }

    /**
     * Utility to create a Calendar with a given instant and time‑zone.
     */
//     private static Calendar calendarWithInstantAndZone(Instant instant, TimeZone tz) {
//         Calendar cal = new GregorianCalendar(tz);
//         cal.setTimeInMillis(instant.toEpochMilli());
//         return cal;
//     }

    /**
     * Convert an arbitrary object to a {@link LocalDateTime}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} that can be used for custom conversion paths;
     *                  may be {@code null}
     * @return the converted {@code LocalDateTime} or {@code null} if {@code source} is {@code null}
     * @throws IllegalArgumentException if the source type is not supported
     * @throws DateTimeParseException   if a {@code String} cannot be parsed
     * @throws DateTimeException        if a numeric epoch value is out of range
     */
    public static LocalDateTime toLocalDateTime(Object source, Converter converter) {
        if (source == null) {
            return null;
        }
        // 1. Direct matches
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
            return LocalDateTime.ofInstant((Instant) source, ZoneId.systemDefault());
        }
        if (source instanceof java.sql.Timestamp) {
            return ((java.sql.Timestamp) source).toLocalDateTime();
        }
        // 2. Legacy date / calendar types
        if (source instanceof Date) {
            Instant instant = ((Date) source).toInstant();
            return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        }
        if (source instanceof Calendar) {
            Calendar cal = (Calendar) source;
            Instant instant = cal.toInstant();
            ZoneId zone = cal.getTimeZone().toZoneId();
            return LocalDateTime.ofInstant(instant, zone);
        }
        // 3. String – ISO_LOCAL_DATE_TIME
        if (source instanceof String) {
            // Let the parser throw DateTimeParseException if the format is wrong
            return LocalDateTime.parse((String) source);
        }
        // 4. Numeric epoch milliseconds
        if (source instanceof Number) {
            long epochMilli = ((Number) source).longValue();
            try {
                Instant instant = Instant.ofEpochMilli(epochMilli);
                return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
            } catch (DateTimeException e) {
                // Propagate as required by the tests
                throw e;
            }
        }
        // 5. Custom converter fallback
        if (converter != null) {
            // The real library uses a generic convert method; we mimic the contract.
            // If the custom converter throws, the exception will bubble up unchanged.
            return (LocalDateTime) converter.convert(source, LocalDateTime.class);
        }
        // 6. Anything else is unsupported
        throw new IllegalArgumentException("Unsupported conversion source: " + source.getClass());
    }

    /**
     * Helper used by {@link #toLocalDateTime(Object, Converter)} for the legacy
     * {@code java.util.Date}/{@code Calendar}/{@code Long}/{@code String} paths.
     *
     * @param source    the object to convert
     * @param converter a custom {@link Converter} (may be {@code null})
     * @return a {@link ZonedDateTime} representation of {@code source}
     */
    public static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
        if (source == null) {
            return null;
        }
        if (source instanceof ZonedDateTime) {
            return (ZonedDateTime) source;
        }
        if (source instanceof Instant) {
            return ZonedDateTime.ofInstant((Instant) source, ZoneId.systemDefault());
        }
        if (source instanceof Date) {
            Instant instant = ((Date) source).toInstant();
            return ZonedDateTime.ofInstant(instant, ZoneId.systemDefault());
        }
        if (source instanceof Calendar) {
            Calendar cal = (Calendar) source;
            Instant instant = cal.toInstant();
            ZoneId zone = cal.getTimeZone().toZoneId();
            return ZonedDateTime.ofInstant(instant, zone);
        }
        if (source instanceof Number) {
            long epochMilli = ((Number) source).longValue();
            Instant instant = Instant.ofEpochMilli(epochMilli);
            return ZonedDateTime.ofInstant(instant, ZoneId.systemDefault());
        }
        if (source instanceof String) {
            // Let the parser decide – any format that ZonedDateTime.parse accepts is fine.
            return ZonedDateTime.parse((String) source);
        }
        // Fallback to custom converter if supplied
        if (converter != null) {
            return (ZonedDateTime) converter.convert(source, ZonedDateTime.class);
        }
        throw new IllegalArgumentException("Unsupported conversion source for ZonedDateTime: " + source.getClass());
    }

//     @Test
//     void shouldReturnSameLocalDateTimeWhenSourceIsLocalDateTime() {
//         LocalDateTime source = LocalDateTime.of(2023, Month.MARCH, 15, 10, 30, 45, 123_000_000);
//         LocalDateTime result = DateConversions.toLocalDateTime(source, converter);
//         assertEquals(source, result, "Conversion from LocalDateTime should return the same value");
//     }

//     @Test
//     void shouldConvertZonedDateTimeToLocalDateTime() {
//         ZonedDateTime source = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("America/New_York"));
//         LocalDateTime expected = source.toLocalDateTime();
//         LocalDateTime result = DateConversions.toLocalDateTime(source, converter);
//         assertEquals(expected, result, "ZonedDateTime should be converted to its LocalDateTime component");
//     }

//     @Test
//     void shouldConvertInstantToLocalDateTimeUsingSystemDefaultZone() {
//         Instant instant = Instant.parse("2021-06-01T12:34:56Z");
//         ZoneId systemZone = ZoneId.systemDefault();
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, systemZone);
//         LocalDateTime result = DateConversions.toLocalDateTime(instant, converter);
//         assertEquals(expected, result, "Instant should be converted to LocalDateTime in the system default zone");
//     }

//     @Test
//     void shouldConvertJavaUtilDateToLocalDateTime() {
//         // java.util.Date stores milliseconds since epoch.
//         // 2021‑09‑01T00:00:00Z
//         java.util.Date source = new java.util.Date(1630454400000L);
//         ZoneId systemZone = ZoneId.systemDefault();
//         LocalDateTime expected = LocalDateTime.ofInstant(source.toInstant(), systemZone);
//         LocalDateTime result = DateConversions.toLocalDateTime(source, converter);
//         assertEquals(expected, result, "java.util.Date should be converted to LocalDateTime using system default zone");
//     }

//     @Test
//     void shouldConvertSqlTimestampToLocalDateTime() {
//         Timestamp ts = Timestamp.valueOf("2020-02-29 15:45:30.123456789");
//         LocalDateTime expected = ts.toLocalDateTime();
//         LocalDateTime result = DateConversions.toLocalDateTime(ts, converter);
//         assertEquals(expected, result, "SQL Timestamp should be converted to the same LocalDateTime");
//     }

//     @Test
//     void shouldConvertCalendarToLocalDateTime() {
//         Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//         cal.set(2022, Calendar.JULY, 4, 9, 15, 30);
//         cal.set(Calendar.MILLISECOND, 250);
//         Instant instant = cal.toInstant();
//         ZoneId systemZone = ZoneId.systemDefault();
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, systemZone);
//         LocalDateTime result = DateConversions.toLocalDateTime(cal, converter);
//         assertEquals(expected, result, "Calendar should be converted to LocalDateTime respecting the system zone");
//     }

//     @Test
//     void shouldReturnNullWhenSourceIsNull() {
//         LocalDateTime result = DateConversions.toLocalDateTime(null, converter);
//         assertNull(result, "Conversion of null should yield null");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("validConversionProvider")
//     void shouldConvertVariousSourcesToLocalDateTime(ArgumentsHolder holder) {
//         Object source = holder.from;
//         LocalDateTime expected = holder.expected;
//         LocalDateTime result = DateConversions.toLocalDateTime(source, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void shouldThrowWhenSourceIsBoolean() {
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toLocalDateTime(Boolean.TRUE, converter), "Boolean source should trigger IllegalArgumentException");
//     }

//     @Test
//     void shouldThrowWhenSourceIsPlainObject() {
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toLocalDateTime(new Object(), converter), "Unsupported object type should trigger IllegalArgumentException");
//     }

//     @ParameterizedTest
//     @MethodSource("invalidStringProvider")
//     void shouldThrowDateTimeParseExceptionForBadStrings(String badString) {
//         assertThrows(DateTimeParseException.class, () -> DateConversions.toLocalDateTime(badString, converter), "Parsing an invalid date‑time string must throw DateTimeParseException");
//     }

//     @Test
//     void shouldThrowDateTimeExceptionForLongMaxValue() {
//         assertThrows(DateTimeException.class, () -> DateConversions.toLocalDateTime(Long.MAX_VALUE, converter), "Long.MAX_VALUE epoch millis is out of the supported range");
//     }

//     @Test
//     void shouldThrowDateTimeExceptionForLongMinValue() {
//         assertThrows(DateTimeException.class, () -> DateConversions.toLocalDateTime(Long.MIN_VALUE, converter), "Long.MIN_VALUE epoch millis is out of the supported range");
//     }

//     @Test
//     void shouldPropagateExceptionFromCustomConverter() {
//         // Arrange – make the mock throw when any conversion is attempted.
//         when(throwingConverter.convert(any(), any())).thenThrow(new IllegalArgumentException("converter failure"));
//         // Act & Assert – the exception must bubble up unchanged.
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> DateConversions.toLocalDateTime("2023-05-10T15:30:45", throwingConverter));
//         assertEquals("converter failure", ex.getMessage());
//     }
}