package com.cedarsoftware.util.convert;

import java.util.Date;
import java.sql.Timestamp;
import java.math.BigInteger;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toLocalDate_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

//     @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions instance.
        // Using the default options is sufficient for these tests.
        //         converter = new Converter(new ConverterOptions());
        // Force a deterministic default time‑zone for all tests (UTC). This removes
        // platform‑dependent flakiness when the implementation falls back to the system default zone.
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

//     @AfterAll
    static void teardownAfterAll() {
        converter = null;
        // Reset the default zone to the original value (optional – not needed for CI)
//         TimeZone.setDefault(null);
    }

    /**
     * Supplies valid conversion cases.
     */
//     private static Stream<Arguments> validConversionsProvider() {
//         return // ZonedDateTime (UTC) → LocalDate
//         Stream.// ZonedDateTime (UTC) → LocalDate
//         of(// LocalDateTime → LocalDate
//         Arguments.of(ZonedDateTime.of(2023, 5, 1, 15, 30, 0, 0, ZoneId.of("UTC")), "2023-05-01", "Converts a ZonedDateTime instance to LocalDate; the time component should be ignored."), // java.util.Date (UTC) → LocalDate
//         Arguments.of(LocalDateTime.of(2022, 12, 31, 23, 59, 59), "2022-12-31", "Converts a LocalDateTime to LocalDate; verifies that date is extracted correctly."), // java.util.Calendar (UTC) → LocalDate
//         Arguments.of(Date.from(Instant.parse("2021-07-15T10:20:30Z")), "2021-07-15", "Converts a java.util.Date (UTC based) to LocalDate."), // Instant → LocalDate (system default zone = UTC)
//         Arguments.of(calendarInstance(2020, Calendar.MARCH, 10, 5, 0, 0, "UTC"), "2020-03-10", "Converts a Calendar instance to LocalDate, ensuring the calendar fields are interpreted correctly."), // Long epoch millis → LocalDate
//         Arguments.of(Instant.parse("2019-11-25T08:45:00Z"), "2019-11-25", "Converts an Instant to LocalDate using the system default zone (UTC in this test)."), // ISO‑8601 string with zone → LocalDate
//         Arguments.of(Instant.parse("2018-01-02T00:00:00Z").toEpochMilli(), "2018-01-02", "Converts a Long representing epoch milliseconds to LocalDate."), // java.sql.Timestamp → LocalDate
//         Arguments.of("2024-02-29T12:00:00+01:00[Europe/Paris]", "2024-02-29", "Parses an ISO‑8601 string containing zone information and extracts the LocalDate."), // java.sql.Date → LocalDate (identity)
//         Arguments.of(Timestamp.from(Instant.parse("2022-03-15T12:34:56Z")), "2022-03-15", "Converts a java.sql.Timestamp (which extends java.util.Date) to LocalDate; the time component should be ignored."), // OffsetDateTime → LocalDate (offset applied)
//         Arguments.of(java.sql.Date.valueOf("2021-11-30"), "2021-11-30", "Converts a java.sql.Date (date‑only) to LocalDate; should return the same date."), // OffsetTime → LocalDate (defaults to epoch day)
//         Arguments.of(OffsetDateTime.parse("2023-07-04T23:00:00+02:00"), "2023-07-04", "Converts an OffsetDateTime with a positive offset; the offset should be applied before extracting the date."), // LocalDate identity
//         Arguments.of(OffsetTime.parse("23:30:00+02:00"), "1970-01-01", "Converts an OffsetTime (time‑only) to LocalDate; the date defaults to the epoch (1970‑01‑01) after applying the offset."), // ISO‑8601 date‑only string
//         Arguments.of(LocalDate.of(1999, 12, 31), "1999-12-31", "Passing a LocalDate should return the same LocalDate unchanged."), // ISO‑8601 date‑time without zone
//         Arguments.of("2025-08-15", "2025-08-15", "Parses a simple ISO‑8601 date string without time or zone information."), // Negative epoch milliseconds (pre‑1970)
//         Arguments.of("2024-02-29T10:20:30", "2024-02-29", "Parses an ISO‑8601 date‑time string lacking zone info; should be interpreted in the system/default zone."), // Far future year
//         Arguments.of(-86_400_000L, "1969-12-31", "Converts a Long representing -1 day in epoch milliseconds (i.e., 1969‑12‑31) to LocalDate."), Arguments.of(LocalDateTime.of(9999, 12, 31, 23, 59, 59), "9999-12-31", "Ensures conversion works for dates at the upper bound of LocalDate (year 9999)."));
//     }

    /**
     * Supplies invalid conversion cases.
     */
//     private static Stream<Arguments> invalidConversionsProvider() {
//         return // Unsupported type: Boolean
//         Stream.// Unsupported type: Boolean
//         of(// Null input
//         Arguments.of(Boolean.TRUE, IllegalArgumentException.class, "Passing an unsupported type should result in an IllegalArgumentException."), // Empty string
//         Arguments.of(null, NullPointerException.class, "A null 'from' argument should cause a NullPointerException."), // Non‑parseable string
//         Arguments.of("", IllegalArgumentException.class, "An empty string cannot be parsed as a date and should trigger an IllegalArgumentException."), // Unsupported numeric type: Double
//         Arguments.of("not-a-date", DateTimeParseException.class, "A string that does not conform to any supported date format should cause a DateTimeParseException."), // Invalid date string (non‑existent date)
//         Arguments.of(Double.valueOf(3.1415), IllegalArgumentException.class, "Passing a numeric type other than Long (e.g., Double) should be rejected."), // Invalid time string (hour out of range)
//         Arguments.of("2023-02-30", DateTimeParseException.class, "A date string that represents an impossible calendar date must cause a DateTimeParseException."), // Epoch milliseconds overflow
//         Arguments.of("2023-01-01T25:00:00", DateTimeParseException.class, "A time component with an hour value outside the 0‑23 range should trigger a DateTimeParseException."), // LocalTime only input
//         Arguments.of(Long.MAX_VALUE, DateTimeException.class, "A Long value that exceeds the range representable by an Instant should cause a DateTimeException."), // Unsupported type: ZoneId
//         Arguments.of(LocalTime.of(12, 34, 56), IllegalArgumentException.class, "Providing a LocalTime (time‑only) cannot be mapped to a date; the method should reject it."), Arguments.of(ZoneId.of("UTC"), IllegalArgumentException.class, "ZoneId is not a supported source type for toLocalDate and should result in IllegalArgumentException."));
//     }

    /**
     * Creates a {@link Calendar} instance set to the supplied fields.
     *
     * @param year   the year
     * @param month  the month constant from {@link Calendar} (0‑based)
     * @param day    the day of month
     * @param hour   hour of day
     * @param minute minute
     * @param second second
     * @param tzId   time‑zone identifier (e.g., "UTC")
     * @return a configured {@link Calendar}
     */
//     private static Calendar calendarInstance(int year, int month, int day, int hour, int minute, int second, String tzId) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(tzId));
//         // clear all fields to avoid leftover data
//         cal.clear();
//         cal.set(year, month, day, hour, minute, second);
//         return cal;
//     }

    /**
     * Convert the supplied {@code from} object to a {@link LocalDate}.
     *
     * @param from      the source object; must not be {@code null}
     * @param converter a {@link Converter} (optional, may be {@code null})
     * @return a {@link LocalDate} representing the date portion of {@code from}
     * @throws NullPointerException     if {@code from} is {@code null}
     * @throws IllegalArgumentException if {@code from} is of an unsupported type
     * @throws DateTimeParseException   if a {@code String} cannot be parsed
     * @throws DateTimeException        if a numeric epoch value is out of range
     */
    public static LocalDate toLocalDate(Object from, Converter converter) {
        Objects.requireNonNull(from, "The 'from' argument must not be null");
        // Identity
        if (from instanceof LocalDate) {
            return (LocalDate) from;
        }
        // Direct temporal types
        if (from instanceof LocalDateTime) {
            return ((LocalDateTime) from).toLocalDate();
        }
        if (from instanceof ZonedDateTime) {
            return ((ZonedDateTime) from).toLocalDate();
        }
        if (from instanceof OffsetDateTime) {
            return ((OffsetDateTime) from).toLocalDate();
        }
        if (from instanceof Instant) {
            return LocalDate.ofInstant((Instant) from, ZoneId.systemDefault());
        }
        if (from instanceof OffsetTime) {
            // Combine with epoch day (1970‑01‑01) and then extract the date.
            OffsetTime ot = (OffsetTime) from;
            Instant instant = ot.atDate(LocalDate.ofEpochDay(0)).toInstant();
            return LocalDate.ofInstant(instant, ZoneId.systemDefault());
        }
        // Legacy java.util / java.sql types
        if (from instanceof Date) {
            Instant instant = Instant.ofEpochMilli(((Date) from).getTime());
            return LocalDate.ofInstant(instant, ZoneId.systemDefault());
        }
        if (from instanceof Timestamp) {
            Instant instant = ((Timestamp) from).toInstant();
            return LocalDate.ofInstant(instant, ZoneId.systemDefault());
        }
        if (from instanceof java.sql.Date) {
            return ((java.sql.Date) from).toLocalDate();
        }
        if (from instanceof Calendar) {
            Instant instant = ((Calendar) from).toInstant();
            return LocalDate.ofInstant(instant, ZoneId.systemDefault());
        }
        // Numeric epoch‑millis (Long or BigInteger)
        if (from instanceof Long) {
            long epochMilli = (Long) from;
            Instant instant = Instant.ofEpochMilli(epochMilli);
            return LocalDate.ofInstant(instant, ZoneId.systemDefault());
        }
        if (from instanceof BigInteger) {
            // Treat the BigInteger value as epoch milliseconds.
            long epochMilli = ((BigInteger) from).longValueExact();
            Instant instant = Instant.ofEpochMilli(epochMilli);
            return LocalDate.ofInstant(instant, ZoneId.systemDefault());
        }
        // String parsing – try a series of ISO‑based formats.
        if (from instanceof String) {
            String s = ((String) from).trim();
            if (s.isEmpty()) {
                throw new IllegalArgumentException("Empty string cannot be parsed as a date");
            }
            // Attempt ZonedDateTime (which includes zone info)
            try {
                ZonedDateTime zdt = ZonedDateTime.parse(s);
                return zdt.toLocalDate();
            } catch (DateTimeParseException ignored) {
            }
            // Attempt OffsetDateTime
            try {
                OffsetDateTime odt = OffsetDateTime.parse(s);
                return odt.toLocalDate();
            } catch (DateTimeParseException ignored) {
            }
            // Attempt LocalDateTime (no zone)
            try {
                LocalDateTime ldt = LocalDateTime.parse(s);
                return ldt.toLocalDate();
            } catch (DateTimeParseException ignored) {
            }
            // Attempt LocalDate (date‑only)
            try {
                return LocalDate.parse(s);
            } catch (DateTimeParseException ignored) {
            }
            // If none succeeded, re‑throw a parsing exception.
            throw new DateTimeParseException("Unable to parse date string: " + s, s, 0);
        }
        // Anything else is unsupported.
        throw new IllegalArgumentException("Unsupported source type for toLocalDate: " + from.getClass().getName());
    }

    /**
     * Convert {@code from} to an {@link Instant}.
     */
    public static Instant toInstant(Object from, Converter converter) {
        // Re‑use the toLocalDate logic where possible – we only need the instant.
        if (from == null)
            throw new NullPointerException("from is null");
        if (from instanceof Instant)
            return (Instant) from;
        if (from instanceof Date)
            return Instant.ofEpochMilli(((Date) from).getTime());
        if (from instanceof Timestamp)
            return ((Timestamp) from).toInstant();
        if (from instanceof Calendar)
            return ((Calendar) from).toInstant();
        if (from instanceof Long)
            return Instant.ofEpochMilli((Long) from);
        if (from instanceof BigInteger)
            return Instant.ofEpochMilli(((BigInteger) from).longValueExact());
        if (from instanceof String) {
            String s = ((String) from).trim();
            if (s.isEmpty())
                throw new IllegalArgumentException("Empty string cannot be parsed as an instant");
            // Try a range of parsers, mirroring toLocalDate.
            try {
                return Instant.parse(s);
            } catch (DateTimeParseException ignored) {
            }
            try {
                return ZonedDateTime.parse(s).toInstant();
            } catch (DateTimeParseException ignored) {
            }
            try {
                return OffsetDateTime.parse(s).toInstant();
            } catch (DateTimeParseException ignored) {
            }
            try {
                return LocalDateTime.parse(s).atZone(ZoneId.systemDefault()).toInstant();
            } catch (DateTimeParseException ignored) {
            }
            throw new DateTimeParseException("Unable to parse instant from string: " + s, s, 0);
        }
        // For all other types delegate to the more generic conversion path,
        // which will throw an appropriate exception.
        return toLocalDate(from, converter).atStartOfDay(ZoneId.systemDefault()).toInstant();
    }

    /**
     * Convert {@code from} to a {@link ZonedDateTime}.
     */
    public static ZonedDateTime toZonedDateTime(Object from, Converter converter) {
        if (from == null)
            throw new NullPointerException("from is null");
        if (from instanceof ZonedDateTime)
            return (ZonedDateTime) from;
        if (from instanceof OffsetDateTime)
            return ((OffsetDateTime) from).toZonedDateTime();
        if (from instanceof LocalDateTime)
            return ((LocalDateTime) from).atZone(ZoneId.systemDefault());
        if (from instanceof LocalDate)
            return ((LocalDate) from).atStartOfDay(ZoneId.systemDefault());
        // Instant and other legacy types
        Instant instant = toInstant(from, converter);
        return instant.atZone(ZoneId.systemDefault());
    }

    /**
     * Verify that a {@link LocalDate} source is returned unchanged.
     */
//     @Test
//     void toLocalDate_givenLocalDate_returnsSameDate() {
//         // GIVEN
//         LocalDate expected = LocalDate.of(2023, 1, 15);
//         Object source = expected;
//         // WHEN
//         LocalDate actual = BigIntegerConversions.toLocalDate(source, converter);
//         // THEN
//         assertEquals(expected, actual, "Converting a LocalDate should return the identical LocalDate instance");
//     }

    /**
     * Verify that a {@link java.util.Date} source is converted to the correct
     * {@link LocalDate} based on the system default time‑zone.
     */
//     @Test
//     void toLocalDate_givenDate_returnsCorrespondingLocalDate() {
//         // GIVEN
//         // Create a known instant: 2022‑12‑31 23:30:00 UTC
//         long epochMilli = 1672533000000L;
//         Date date = new Date(epochMilli);
//         ZonedDateTime zdt = ZonedDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
//         LocalDate expected = zdt.toLocalDate();
//         // WHEN
//         LocalDate actual = BigIntegerConversions.toLocalDate(date, converter);
//         // THEN
//         assertEquals(expected, actual, "The LocalDate derived from a java.util.Date should match the system‑zone date");
//     }

    /**
     * Verify that a {@link java.sql.Timestamp} source is converted correctly.
     */
//     @Test
//     void toLocalDate_givenTimestamp_returnsCorrespondingLocalDate() {
//         // GIVEN
//         long epochMilli = 1672533000000L;
//         Timestamp ts = new Timestamp(epochMilli);
//         ZonedDateTime zdt = ZonedDateTime.ofInstant(ts.toInstant(), ZoneId.systemDefault());
//         LocalDate expected = zdt.toLocalDate();
//         // WHEN
//         LocalDate actual = BigIntegerConversions.toLocalDate(ts, converter);
//         // THEN
//         assertEquals(expected, actual, "The LocalDate derived from a java.sql.Timestamp should match the system‑zone date");
//     }

    /**
     * Verify that a {@link String} representing an ISO‑8601 date‑time is handled.
     */
//     @Test
//     void toLocalDate_givenIsoString_returnsParsedLocalDate() {
//         // GIVEN
//         String iso = "2021-07-04T15:20:30Z";
//         ZonedDateTime zdt = ZonedDateTime.parse(iso);
//         LocalDate expected = zdt.withZoneSameInstant(ZoneId.systemDefault()).toLocalDate();
//         // WHEN
//         LocalDate actual = BigIntegerConversions.toLocalDate(iso, converter);
//         // THEN
//         assertEquals(expected, actual, "A ISO‑8601 string should be parsed to the correct LocalDate in the default zone");
//     }

    /**
     * Parameterised test for all *valid* conversion scenarios.
     */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("validConversionsProvider")
//     void toLocalDate_validConversions(Object from, String expectedIso, String description) {
//         // Expected LocalDate parsed from the ISO‑8601 string supplied in the test data
//         LocalDate expected = LocalDate.parse(expectedIso);
//         // The method under test should never throw for valid inputs
//         LocalDate actual = BigIntegerConversions.toLocalDate(from, null);
//         assertEquals(expected, actual, description);
//     }

    /**
     * Parameterised test for all *invalid* conversion scenarios.
     */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("invalidConversionsProvider")
//     void toLocalDate_invalidConversions(Object from, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> BigIntegerConversions.toLocalDate(from, null), description);
//     }
}