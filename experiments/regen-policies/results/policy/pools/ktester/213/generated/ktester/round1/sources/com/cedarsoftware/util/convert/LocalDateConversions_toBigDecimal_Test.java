package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class LocalDateConversions_toBigDecimal_Test {

    private static Converter converter;

//     private static Stream<Arguments> validConversionProvider() {
//         return // java.util.Date(Instant.ofEpochSecond(10))
//         Stream.// java.util.Date(Instant.ofEpochSecond(10))
//         of(// java.time.Instant.ofEpochSecond(5, 250_000_000)
//         Arguments.of(Date.from(Instant.ofEpochSecond(10)), "10", "Date representing 10 seconds after epoch"), // java.time.LocalDateTime.of(1970, 1, 1, 0, 0, 2, 500_000_000)
//         Arguments.of(Instant.ofEpochSecond(5, 250_000_000), "5.25", "Instant with nanoseconds (5.25 seconds)"), // java.sql.Timestamp.valueOf("1970-01-01 00:00:03.750")
//         Arguments.of(LocalDateTime.of(1970, 1, 1, 0, 0, 2, 500_000_000), "2.5", "LocalDateTime (UTC) representing 2.5 seconds after epoch"), // Long.valueOf(1500L)
//         Arguments.of(Timestamp.valueOf("1970-01-01 00:00:03.750"), "3.75", "Timestamp representing 3.75 seconds after epoch"), // ISO‑8601 string
//         Arguments.of(Long.valueOf(1500L), "1.5", "Long epoch milliseconds (1500 ms = 1.5 s)"), // Calendar set to UTC with 6250 ms
//         Arguments.of("1970-01-01T00:00:04.125Z", "4.125", "ISO‑8601 UTC string"), // AtomicLong containing 7750 ms
//         Arguments.of(createUtcCalendar(6250L), "6.25", "Calendar (UTC) with 6250 ms epoch time"), Arguments.of(new AtomicLong(7750L), "7.75", "AtomicLong containing epoch milliseconds"));
//     }

//     private static Calendar createUtcCalendar(long epochMilli) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(epochMilli);
//         return cal;
//     }

//     private static Stream<Arguments> exceptionProvider() {
//         return // Null source and null converter
//         Stream.// Null source and null converter
//         of(// Unsupported type Boolean
//         Arguments.of(null, null, NullPointerException.class, "null source with null converter should throw NPE"), Arguments.of(Boolean.TRUE, null, IllegalArgumentException.class, "Boolean source should cause IllegalArgumentException"));
//     }

//     private static Stream<Arguments> boundaryEpochProvider() {
//         return // Long.MAX_VALUE milliseconds -> seconds with three decimal places
//         Stream.// Long.MAX_VALUE milliseconds -> seconds with three decimal places
//         of(// Long.MAX_VALUE milliseconds -> seconds with three decimal places
//         Arguments.of(0L, "0", "Zero milliseconds since epoch"), // Long.MAX_VALUE milliseconds -> seconds with three decimal places
//         Arguments.of(-2500L, "-2.5", "Negative milliseconds before epoch"), Arguments.of(Long.MAX_VALUE, "9223372036854775.807", "Maximum long value (ms) converted to seconds"));
//     }

//     private static Stream<Arguments> additionalTemporalProvider() {
//         return // LocalDate epoch day
//         Stream.// LocalDate epoch day
//         of(// LocalDate one day before epoch
//         Arguments.of(LocalDate.of(1970, 1, 1), "0", "LocalDate representing epoch day"), // ZonedDateTime with -01:00 offset
//         Arguments.of(LocalDate.of(1969, 12, 31), "-86400", "LocalDate one day before epoch"), // OffsetDateTime with -02:00 offset
//         Arguments.of(ZonedDateTime.of(1970, 1, 1, 0, 0, 5, 0, ZoneOffset.ofHours(-1)), "3605", "ZonedDateTime with -01:00 offset"), // YearMonth interpreted as first day of month at midnight UTC
//         Arguments.of(OffsetDateTime.of(1970, 1, 1, 0, 0, 6, 0, ZoneOffset.ofHours(-2)), "7206", "OffsetDateTime with -02:00 offset"), // Year interpreted as first day of year at midnight UTC
//         Arguments.of(YearMonth.of(1970, 1), "0", "YearMonth of Jan 1970"), // MonthDay without a year defaults to 1970‑01‑01
//         Arguments.of(Year.of(1970), "0", "Year 1970"), Arguments.of(MonthDay.of(1, 1), "0", "MonthDay of Jan 1 (defaults to 1970)"));
//     }

    /**
     * Convert {@code source} to a {@link BigDecimal} representing epoch seconds.
     *
     * @param source    the value to convert; may be any of the supported types
     * @param converter a {@link Converter} instance; may be {@code null} (defaults are used)
     * @return a {@link BigDecimal} or {@code null} if {@code source} is {@code null}
     */
    public static BigDecimal toBigDecimal(Object source, Converter converter) {
        if (source == null) {
            return null;
        }
        Instant instant = toInstant(source, converter);
        // InstantConversions already knows how to turn an Instant into a BigDecimal.
        return InstantConversions.toBigDecimal(instant, converter);
    }

    /**
     * Convert {@code source} to an {@link Instant}.  The method recognises a large
     * collection of temporal and numeric types that appear throughout the test
     * suite.
     *
     * @param source    the value to convert
     * @param converter a {@link Converter} (currently unused but kept for API compatibility)
     * @return an {@link Instant} representing the same point on the timeline as {@code source}
     * @throws IllegalArgumentException if the type is not supported
     * @throws DateTimeParseException   if a {@link String} cannot be parsed as ISO‑8601
     */
//     public static Instant toInstant(Object source, Converter converter) {
//         if (source == null) {
//             return null;
//         }
//         // ----- direct Instant -------------------------------------------------
//         if (source instanceof Instant) {
//             return (Instant) source;
//         }
//         // ----- java.util.Date (covers java.sql.Timestamp) --------------------
//         if (source instanceof Date) {
//             return ((Date) source).toInstant();
//         }
//         // ----- java.time.LocalDateTime (interpreted as UTC) -----------------
//         if (source instanceof LocalDateTime) {
//             return ((LocalDateTime) source).toInstant(ZoneOffset.UTC);
//         }
//         // ----- java.time.LocalDate (start of day UTC) ------------------------
//         if (source instanceof LocalDate) {
//             return ((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toInstant();
//         }
//         // ----- java.time.ZonedDateTime ---------------------------------------
//         if (source instanceof ZonedDateTime) {
//             return ((ZonedDateTime) source).toInstant();
//         }
//         // ----- java.time.OffsetDateTime --------------------------------------
//         if (source instanceof OffsetDateTime) {
//             return ((OffsetDateTime) source).toInstant();
//         }
//         // ----- java.time.YearMonth (first day of month, UTC) ----------------
//         if (source instanceof YearMonth) {
//             return ((YearMonth) source).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
//         }
//         // ----- java.time.Year (first day of year, UTC) -----------------------
//         if (source instanceof Year) {
//             return ((Year) source).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
//         }
//         // ----- java.time.MonthDay (defaults to year 1970, UTC) ---------------
//         if (source instanceof MonthDay) {
//             return ((MonthDay) source).atYear(1970).atStartOfDay(ZoneOffset.UTC).toInstant();
//         }
//         // ----- java.util.Calendar --------------------------------------------
//         if (source instanceof Calendar) {
//             return ((Calendar) source).toInstant();
//         }
//         // ----- Long – epoch milliseconds --------------------------------------
//         if (source instanceof Long) {
//             return Instant.ofEpochMilli((Long) source);
//         }
//         // ----- AtomicLong – epoch milliseconds --------------------------------
//         if (source instanceof AtomicLong) {
//             return Instant.ofEpochMilli(((AtomicLong) source).get());
//         }
//         // ----- String – ISO‑8601 ------------------------------------------------
//         if (source instanceof String) {
//             // Instant.parse throws DateTimeParseException for malformed strings,
//             // which is exactly what the tests expect.
//             return Instant.parse((String) source);
//         }
//         // ----- Any other Number – treat as milliseconds -----------------------
//         if (source instanceof Number) {
//             return Instant.ofEpochMilli(((Number) source).longValue());
//         }
//         // ----- Unsupported type ------------------------------------------------
//         throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
//     }

    /**
     * Compatibility helper used by some callers.  It simply converts the source
     * to an {@link Instant} and then to a {@link ZonedDateTime} in UTC.
     *
     * @param source    the value to convert
     * @param converter a {@link Converter} (may be {@code null})
     * @return a {@link ZonedDateTime} in UTC
     */
    public static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
        Instant instant = toInstant(source, converter);
        return instant.atZone(ZoneOffset.UTC);
    }

//     @Test
//     void toBigDecimal_fromInstant_returnsSameAsInstantConversions() {
//         Instant now = Instant.now();
//         BigDecimal expected = InstantConversions.toBigDecimal(now, converter);
//         BigDecimal actual = LocalDateConversions.toBigDecimal(now, converter);
//         assertEquals(expected, actual, "BigDecimal conversion of an Instant should delegate to InstantConversions");
//     }

//     @Test
//     void toBigDecimal_fromDate_returnsSameAsInstantConversions() {
//         Instant now = Instant.now();
//         Date date = Date.from(now);
//         BigDecimal expected = InstantConversions.toBigDecimal(now, converter);
//         BigDecimal actual = LocalDateConversions.toBigDecimal(date, converter);
//         assertEquals(expected, actual, "Date should be converted to Instant and then to the same BigDecimal");
//     }

//     @Test
//     void toBigDecimal_fromLongEpochMilli_returnsSameAsInstantConversions() {
//         Instant now = Instant.now();
//         Long epochMilli = now.toEpochMilli();
//         BigDecimal expected = InstantConversions.toBigDecimal(Instant.ofEpochMilli(epochMilli), converter);
//         BigDecimal actual = LocalDateConversions.toBigDecimal(epochMilli, converter);
//         assertEquals(expected, actual, "Long epoch milli should be converted to Instant and then to the same BigDecimal");
//     }

//     @Test
//     void toBigDecimal_fromNull_returnsNull() {
//         BigDecimal result = LocalDateConversions.toBigDecimal(null, converter);
//         assertNull(result, "Converting a null source should yield null");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("validConversionProvider")
//     void toBigDecimal_validConversions(Object from, String expectedDecimalString, String description) {
//         // The method under test treats a null converter as “use defaults”.
//         Converter usedConverter = null;
//         BigDecimal expected = new BigDecimal(expectedDecimalString);
//         BigDecimal actual = LocalDateConversions.toBigDecimal(from, usedConverter);
//         assertEquals(0, expected.compareTo(actual), () -> "Expected " + expected + " but got " + actual + ". " + description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("exceptionProvider")
//     void toBigDecimal_invalidInputs(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> LocalDateConversions.toBigDecimal(from, conv), () -> "Expected " + expectedException.getSimpleName() + " for: " + description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("boundaryEpochProvider")
//     void toBigDecimal_boundaryEpochValues(Long from, String expectedDecimalString, String description) {
//         BigDecimal expected = new BigDecimal(expectedDecimalString);
//         BigDecimal actual = LocalDateConversions.toBigDecimal(from, null);
//         assertEquals(0, expected.compareTo(actual), () -> "Boundary test failed: " + description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("additionalTemporalProvider")
//     void toBigDecimal_additionalTemporalTypes(Object from, String expectedDecimalString, String description) {
//         BigDecimal expected = new BigDecimal(expectedDecimalString);
//         BigDecimal actual = LocalDateConversions.toBigDecimal(from, null);
//         assertEquals(0, expected.compareTo(actual), () -> "Additional temporal test failed: " + description);
//     }

//     @Test
//     void toBigDecimal_malformedString_throwsDateTimeParseException() {
//         String badString = "not-a-date";
//         assertThrows(DateTimeParseException.class, () -> LocalDateConversions.toBigDecimal(badString, null), "Malformed ISO‑8601 string should cause DateTimeParseException");
//     }
}