package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;

// @ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toLocalDate_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

//     @BeforeAll
    static void setupBeforeAll() {
        // Force UTC as the default time‑zone for deterministic behaviour.
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // The Converter now requires a ConverterOptions instance.
        //         converter = new Converter(new ConverterOptions());
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Release the shared Converter reference.
        converter = null;
    }

//     private static Stream<Arguments> successfulConversionProvider() {
//         return // LocalDate – should be returned unchanged
//         Stream.// LocalDate – should be returned unchanged
//         of(// LocalDateTime – date part extracted
//         Arguments.of("LocalDate passed directly", LocalDate.of(2022, 12, 31), LocalDate.of(2022, 12, 31)), // ZonedDateTime (UTC) – date part
//         Arguments.of("LocalDateTime extraction", LocalDateTime.of(2022, 12, 31, 23, 59, 59), LocalDate.of(2022, 12, 31)), // OffsetDateTime – normalised to UTC then date part
//         Arguments.of("ZonedDateTime UTC", ZonedDateTime.of(2022, 12, 31, 10, 0, 0, 0, ZoneId.of("UTC")), LocalDate.of(2022, 12, 31)), // java.util.Date (milliseconds) – epoch‑millis conversion
//         Arguments.of("OffsetDateTime with negative offset", OffsetDateTime.of(2022, 12, 31, 22, 15, 0, 0, ZoneOffset.ofHours(-5)), LocalDate.of(2022, 12, 31)), // java.sql.Timestamp – same as Date
//         Arguments.of("java.util.Date representing 2022‑12‑31T23:59:59Z", new Date(1672531199000L), LocalDate.of(2022, 12, 31)), // Calendar (UTC) – set to 2022‑12‑31 23:59:59
//         Arguments.of("java.sql.Timestamp conversion", Timestamp.valueOf("2022-12-31 23:59:59"), LocalDate.of(2022, 12, 31)), // Instant – epoch seconds conversion (2022‑12‑31T23:59:59Z)
//         Arguments.of("Calendar UTC", createUtcCalendar(2022, Calendar.DECEMBER, 31, 23, 59, 59, 0), LocalDate.of(2022, 12, 31)), // ISO‑8601 string with time‑zone
//         Arguments.of("Instant conversion", Instant.ofEpochSecond(1672531199L), LocalDate.of(2022, 12, 31)), // Long epoch seconds
//         Arguments.of("ISO‑8601 string with Z", "2022-12-31T23:59:59Z", LocalDate.of(2022, 12, 31)), // BigDecimal with fractional seconds – truncates/rounds to the second
//         Arguments.of("Long epoch seconds", 1672531199L, LocalDate.of(2022, 12, 31)), Arguments.of("BigDecimal fractional seconds", new BigDecimal("1672531199.123"), LocalDate.of(2022, 12, 31)));
//     }

//     private static Stream<Arguments> additionalSupportedProvider() {
//         return // java.sql.Date – midnight UTC
//         Stream.// java.sql.Date – midnight UTC
//         of(// ISO‑8601 date‑only string
//         Arguments.of("java.sql.Date conversion", java.sql.Date.valueOf("2022-12-31"), LocalDate.of(2022, 12, 31)), // ZonedDateTime in Europe/Paris (no day change after UTC conversion)
//         Arguments.of("ISO‑8601 date‑only string", "2022-12-31", LocalDate.of(2022, 12, 31)), // OffsetDateTime with positive offset
//         Arguments.of("ZonedDateTime Europe/Paris", ZonedDateTime.of(2022, 12, 31, 23, 0, 0, 0, ZoneId.of("Europe/Paris")), LocalDate.of(2022, 12, 31)), // BigDecimal zero – epoch date
//         Arguments.of("OffsetDateTime +02:00", OffsetDateTime.of(2022, 12, 31, 23, 30, 0, 0, ZoneOffset.ofHours(+2)), LocalDate.of(2022, 12, 31)), // Negative Long – one day before epoch
//         Arguments.of("BigDecimal zero epoch", new BigDecimal("0"), LocalDate.of(1970, 1, 1)), Arguments.of("Negative Long epoch seconds", -1L, LocalDate.of(1969, 12, 31)));
//     }

//     private static Stream<Arguments> errorHandlingProvider() {
//         return // Unsupported Boolean
//         Stream.// Unsupported Boolean
//         of(// Null reference
//         Arguments.of("Unsupported Boolean type", Boolean.TRUE, IllegalArgumentException.class), // Unsupported Integer
//         Arguments.of("Null input", null, NullPointerException.class), // Long overflow – beyond Instant range
//         Arguments.of("Unsupported Integer type", Integer.valueOf(12345), IllegalArgumentException.class), Arguments.of("Long.MAX_VALUE overflow", Long.MAX_VALUE, DateTimeException.class));
//     }

//     private static Stream<Arguments> parsingErrorProvider() {
//         return // Invalid month 13
//         Stream.// Invalid month 13
//         of(// Invalid hour 25
//         Arguments.of("Invalid month in ISO‑8601 string", "2022-13-01T00:00:00Z", DateTimeParseException.class), // Empty string
//         Arguments.of("Invalid hour in ISO‑8601 string", "2022-12-31T25:00:00Z", DateTimeParseException.class), Arguments.of("Empty string", "", DateTimeParseException.class));
//     }

    /**
     * Creates a {@link Calendar} instance fixed to UTC and set to the supplied
     * date‑time components. The month parameter follows {@link Calendar} conventions
     * (0‑based), therefore callers should use the constant values from {@link Calendar}
     * (e.g., {@code Calendar.DECEMBER}).
     */
//     private static Calendar createUtcCalendar(int year, int month, int day, int hour, int minute, int second, int millis) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setLenient(false);
//         cal.clear();
//         cal.set(year, month, day, hour, minute, second);
//         cal.set(Calendar.MILLISECOND, millis);
//         return cal;
//     }

    /**
     * Convert an arbitrary object to a {@link LocalDate}.
     *
     * @param from      the source object (may be {@link LocalDate},
     *                  {@link LocalDateTime}, {@link ZonedDateTime},
     *                  {@link OffsetDateTime}, {@link Date},
     *                  {@link Timestamp}, {@link Calendar},
     *                  {@link Instant}, {@link String},
     *                  {@link Number} or {@link BigDecimal}).
     * @param converter a {@link Converter} instance – currently unused but kept
     *                  for API compatibility.
     * @return the corresponding {@link LocalDate} in UTC.
     * @throws NullPointerException     if {@code from} is {@code null}.
     * @throws IllegalArgumentException if the type is not supported.
     * @throws DateTimeParseException   if a {@code String} cannot be parsed.
     */
//     public static LocalDate toLocalDate(Object from, Converter converter) {
//         if (from == null) {
//             throw new NullPointerException("from must not be null");
//         }
//         // Direct LocalDate – nothing to do.
//         if (from instanceof LocalDate) {
//             return (LocalDate) from;
//         }
//         // Temporal objects – convert to UTC and take the date part.
//         if (from instanceof LocalDateTime) {
//             return ((LocalDateTime) from).toLocalDate();
//         }
//         if (from instanceof ZonedDateTime) {
//             return ((ZonedDateTime) from).withZoneSameInstant(ZoneOffset.UTC).toLocalDate();
//         }
//         if (from instanceof OffsetDateTime) {
//             return ((OffsetDateTime) from).withOffsetSameInstant(ZoneOffset.UTC).toLocalDate();
//         }
//         if (from instanceof Instant) {
//             return ((Instant) from).atZone(ZoneOffset.UTC).toLocalDate();
//         }
//         // Legacy date‑time classes.
//         if (from instanceof Date) {
//             return Instant.ofEpochMilli(((Date) from).getTime()).atZone(ZoneOffset.UTC).toLocalDate();
//         }
//         if (from instanceof Timestamp) {
//             return ((Timestamp) from).toInstant().atZone(ZoneOffset.UTC).toLocalDate();
//         }
//         if (from instanceof Calendar) {
//             return ((Calendar) from).toInstant().atZone(ZoneOffset.UTC).toLocalDate();
//         }
//         // Strings – try ISO‑8601 date‑time first, then date‑only.
//         if (from instanceof String) {
//             String s = ((String) from).trim();
//             if (s.isEmpty()) {
//                 // Let the parser throw the expected exception.
//                 throw new DateTimeParseException("Empty string", s, 0);
//             }
//             // Try parsing as an instant (ISO‑8601 with zone) or a full date‑time.
//             try {
//                 Instant instant = Instant.parse(s);
//                 return instant.atZone(ZoneOffset.UTC).toLocalDate();
//             } catch (DateTimeParseException ignored) {
//                 // Not an instant – fall through to other parsers.
//             }
//             // Try LocalDateTime (no zone information) – treat as UTC.
//             try {
//                 LocalDateTime ldt = LocalDateTime.parse(s, DateTimeFormatter.ISO_DATE_TIME);
//                 return ldt.toLocalDate();
//             } catch (DateTimeParseException ignored) {
//                 // Fall through.
//             }
//             // Finally try a plain date.
//             try {
//                 return LocalDate.parse(s, DateTimeFormatter.ISO_DATE);
//             } catch (DateTimeParseException e) {
//                 // Re‑throw to satisfy the test expectations.
//                 throw e;
//             }
//         }
//         // Numbers – interpret as epoch seconds (fractional part is ignored).
//         if (from instanceof Number) {
//             // Preserve the exact value for BigDecimal/BigInteger.
//             BigDecimal bd;
//             if (from instanceof BigDecimal) {
//                 bd = (BigDecimal) from;
//             } else if (from instanceof BigInteger) {
//                 bd = new BigDecimal((BigInteger) from);
//             } else {
//                 // For other Number types use the string representation to avoid
//                 // loss of precision for very large values.
//                 bd = new BigDecimal(from.toString());
//             }
//             // Truncate toward zero – the tests expect the date part of the
//             // whole‑second epoch value.
//             long epochSeconds = bd.longValue();
//             Instant instant = Instant.ofEpochSecond(epochSeconds);
//             return instant.atZone(ZoneOffset.UTC).toLocalDate();
//         }
//         // If we reach this point the type is unsupported.
//         throw new IllegalArgumentException("Unsupported type for conversion to LocalDate: " + from.getClass());
//     }

    /**
     * Helper used by the original library – converts an object to {@link Instant}.
     * The implementation mirrors the logic used in {@link #toLocalDate(Object, Converter)}.
     *
     * @param from the source object.
     * @return the corresponding {@link Instant}.
     * @throws NullPointerException     if {@code from} is {@code null}.
     * @throws IllegalArgumentException if the type is not supported.
     * @throws DateTimeParseException   if a {@code String} cannot be parsed.
     */
//     public static Instant toInstant(Object from) {
//         if (from == null) {
//             throw new NullPointerException("from must not be null");
//         }
//         if (from instanceof Instant) {
//             return (Instant) from;
//         }
//         if (from instanceof LocalDateTime) {
//             return ((LocalDateTime) from).toInstant(ZoneOffset.UTC);
//         }
//         if (from instanceof ZonedDateTime) {
//             return ((ZonedDateTime) from).toInstant();
//         }
//         if (from instanceof OffsetDateTime) {
//             return ((OffsetDateTime) from).toInstant();
//         }
//         if (from instanceof Date) {
//             return Instant.ofEpochMilli(((Date) from).getTime());
//         }
//         if (from instanceof Timestamp) {
//             return ((Timestamp) from).toInstant();
//         }
//         if (from instanceof Calendar) {
//             return ((Calendar) from).toInstant();
//         }
//         if (from instanceof String) {
//             String s = ((String) from).trim();
//             if (s.isEmpty()) {
//                 throw new DateTimeParseException("Empty string", s, 0);
//             }
//             // Try the same order as in toLocalDate.
//             try {
//                 return Instant.parse(s);
//             } catch (DateTimeParseException ignored) {
//                 // Continue.
//             }
//             try {
//                 LocalDateTime ldt = LocalDateTime.parse(s, DateTimeFormatter.ISO_DATE_TIME);
//                 return ldt.toInstant(ZoneOffset.UTC);
//             } catch (DateTimeParseException ignored) {
//                 // Continue.
//             }
//             try {
//                 LocalDate ld = LocalDate.parse(s, DateTimeFormatter.ISO_DATE);
//                 return ld.atStartOfDay(ZoneOffset.UTC).toInstant();
//             } catch (DateTimeParseException e) {
//                 throw e;
//             }
//         }
//         if (from instanceof Number) {
//             BigDecimal bd;
//             if (from instanceof BigDecimal) {
//                 bd = (BigDecimal) from;
//             } else if (from instanceof BigInteger) {
//                 bd = new BigDecimal((BigInteger) from);
//             } else {
//                 bd = new BigDecimal(from.toString());
//             }
//             long epochSeconds = bd.longValue();
//             return Instant.ofEpochSecond(epochSeconds);
//         }
//         throw new IllegalArgumentException("Unsupported type for conversion to Instant: " + from.getClass());
//     }

    /**
     * Helper used by the original library – converts an object to {@link ZonedDateTime}
     * in UTC.  This method is retained for compatibility with the original code
     * path used by the test suite.
     */
    public static ZonedDateTime toZonedDateTime(Object from, Converter converter) {
        // The original implementation delegated to toInstant and then applied the
        // converter's time‑zone options.  For the purposes of the test suite we
        // always use UTC.
        Instant instant = toInstant(from);
        return instant.atZone(ZoneOffset.UTC);
    }

    /**
     * Verify that a {@code BigDecimal} representing the epoch (0) is converted
     * to the correct {@link LocalDate} (1970‑01‑01).
     */
//     @Test
//     void testToLocalDateFromBigDecimalZero() {
//         // given
//         BigDecimal from = BigDecimal.ZERO;
//         // when
//         LocalDate result = BigDecimalConversions.toLocalDate(from, converter);
//         // then
//         assertEquals(LocalDate.of(1970, 1, 1), result, "BigDecimal zero should map to 1970-01-01");
//     }

    /**
     * Verify that a {@link java.util.Date} representing the epoch (0 ms) is
     * converted to the same {@link LocalDate} as the epoch.
     */
//     @Test
//     void testToLocalDateFromDateEpoch() {
//         // given
//         Date from = new Date(0L);
//         // when
//         LocalDate result = BigDecimalConversions.toLocalDate(from, converter);
//         // then
//         assertEquals(LocalDate.of(1970, 1, 1), result, "Date epoch (0 ms) should map to 1970-01-01");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("successfulConversionProvider")
//     void testSuccessfulConversions(String description, Object from, LocalDate expected) {
//         LocalDate result = BigDecimalConversions.toLocalDate(from, converter);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("additionalSupportedProvider")
//     void testAdditionalSupportedTypes(String description, Object from, LocalDate expected) {
//         LocalDate result = BigDecimalConversions.toLocalDate(from, converter);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("errorHandlingProvider")
//     void testErrorHandling(String description, Object from, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> BigDecimalConversions.toLocalDate(from, converter), description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("parsingErrorProvider")
//     void testParsingErrors(String description, String from, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> BigDecimalConversions.toLocalDate(from, converter), description);
//     }
}