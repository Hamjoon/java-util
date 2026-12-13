package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.concurrent.atomic.AtomicLong;
import java.time.format.DateTimeParseException;

// @ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toDate_Test {

    /**
     * Shared Converter used for all tests
     */
    private static Converter converter;

    // Simple holder used only for the custom‑converter tests
    static class CustomDateHolder {

        final int year, month, day;

        CustomDateHolder(int year, int month, int day) {
            this.year = year;
            this.month = month;
            this.day = day;
        }
    }

//     @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; we instantiate it via an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Nothing to clean up for the static Converter
        converter = null;
    }

//     private static Stream<Arguments> happyPathProvider() {
//         // Helper values
//         long epoch2021_06_01_00_00_00Z = Instant.parse("2021-06-01T00:00:00Z").toEpochMilli();
//         long epoch2021_06_01_12_34_56Z = Instant.parse("2021-06-01T12:34:56Z").toEpochMilli();
//         long epoch2020_02_29_00_00_00Z = LocalDate.of(2020, 2, 29).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
//         long epoch2021_02_28_00_00_00Z = LocalDate.of(2021, 2, 28).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
//         // Current date (system default zone) – used for LocalTime cases
//         LocalDate today = LocalDate.now();
//         ZoneId systemZone = ZoneId.systemDefault();
//         return // null → IllegalArgumentException (handled in a separate test)
//         Stream.// null → IllegalArgumentException (handled in a separate test)
//         of(// java.util.Date (new instance)
//         // Calendar instance set to 2021‑06‑01T00:00:00Z (UTC)
//         Arguments.of("java.util.Date instance", new Date(1622548800000L), 1622548800000L), // java.sql.Timestamp with nanoseconds
//         Arguments.of("java.util.Calendar (UTC) instance", utcCalendar(epoch2021_06_01_00_00_00Z), epoch2021_06_01_00_00_00Z), // Long epoch millis
//         Arguments.of("java.sql.Timestamp with nanoseconds", Timestamp.valueOf("2021-06-01 12:34:56.789123456"), epoch2021_06_01_12_34_56Z + 789L), // Integer interpreted as milliseconds
//         Arguments.of("Long epoch millis", Long.valueOf(1622548800000L), 1622548800000L), // Numeric String
//         Arguments.of("Integer epoch seconds (treated as millis)", Integer.valueOf(1622548800), 1622548800L), // ISO‑8601 instant string
//         Arguments.of("Numeric String", "1622548800000", 1622548800000L), // LocalDateTime (interpreted as UTC)
//         Arguments.of("ISO‑8601 instant string", "2021-06-01T12:34:56Z", epoch2021_06_01_12_34_56Z), // LocalDate (start of day UTC)
//         Arguments.of("LocalDateTime (UTC)", LocalDateTime.of(2021, 6, 1, 12, 34, 56), epoch2021_06_01_12_34_56Z), // LocalTime (combined with today’s date, system zone)
//         Arguments.of("LocalDate (UTC start of day)", LocalDate.of(2021, 6, 1), epoch2021_06_01_00_00_00Z), // Instant
//         Arguments.of("LocalTime (midday today)", LocalTime.of(12, 34, 56), today.atTime(12, 34, 56).atZone(systemZone).toInstant().toEpochMilli()), // ZonedDateTime (UTC)
//         Arguments.of("Instant", Instant.ofEpochMilli(1622548800000L), 1622548800000L), // OffsetDateTime (+02:00)
//         Arguments.of("ZonedDateTime (UTC)", ZonedDateTime.of(2021, 6, 1, 12, 34, 56, 0, ZoneId.of("UTC")), epoch2021_06_01_12_34_56Z), // java.sql.Date (treated like java.util.Date)
//         Arguments.of("OffsetDateTime (+02:00)", OffsetDateTime.of(2021, 6, 1, 12, 34, 56, 0, ZoneOffset.ofHours(2)), Instant.parse("2021-06-01T10:34:56Z").toEpochMilli()), // BigDecimal
//         Arguments.of("java.sql.Date", new java.sql.Date(1622548800000L), 1622548800000L), // BigInteger
//         Arguments.of("BigDecimal", new BigDecimal("1622548800000"), 1622548800000L), // AtomicLong
//         Arguments.of("BigInteger", new BigInteger("1622548800000"), 1622548800000L), // Negative Instant (before epoch)
//         Arguments.of("AtomicLong", new AtomicLong(1622548800000L), 1622548800000L), // ZonedDateTime (America/New_York, UTC‑4)
//         Arguments.of("Negative Instant", Instant.ofEpochMilli(-86_400_000L), -86_400_000L), // OffsetDateTime (-05:00)
//         Arguments.of("ZonedDateTime (America/New_York)", ZonedDateTime.of(2021, 6, 1, 12, 34, 56, 0, ZoneId.of("America/New_York")), Instant.parse("2021-06-01T16:34:56Z").toEpochMilli()), // LocalDateTime with nanoseconds (truncated to millis)
//         Arguments.of("OffsetDateTime (-05:00)", OffsetDateTime.of(2021, 6, 1, 12, 34, 56, 0, ZoneOffset.ofHours(-5)), Instant.parse("2021-06-01T17:34:56Z").toEpochMilli()), // Timestamp with nanoseconds (truncated to millis)
//         Arguments.of("LocalDateTime with nanoseconds", LocalDateTime.of(2021, 6, 1, 12, 34, 56, 123_456_789), epoch2021_06_01_12_34_56Z + 123L), // Leap‑day ISO‑8601 date string
//         Arguments.of("Timestamp with nanoseconds", Timestamp.valueOf("2021-06-01 12:34:56.789123456"), epoch2021_06_01_12_34_56Z + 789L), // Non‑leap‑year February 28
//         Arguments.of("ISO‑8601 date string (leap day)", "2020-02-29", epoch2020_02_29_00_00_00Z), // Numeric string with surrounding whitespace
//         Arguments.of("ISO‑8601 date string (Feb 28)", "2021-02-28", epoch2021_02_28_00_00_00Z), // LocalTime midnight (today)
//         Arguments.of("Whitespace‑padded numeric string", "   1622548800000   ", 1622548800000L), // LocalTime just before midnight with milliseconds
//         Arguments.of("LocalTime midnight today", LocalTime.of(0, 0, 0), today.atStartOfDay(systemZone).toInstant().toEpochMilli()), Arguments.of("LocalTime 23:59:59.999 today", LocalTime.of(23, 59, 59, 999_000_000), today.atTime(23, 59, 59, 999_000_000).atZone(systemZone).toInstant().toEpochMilli()));
//     }

    /**
     * Helper to create a UTC Calendar set to the supplied epoch millis
     */
    private static Calendar utcCalendar(long epochMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    /**
     * Convert {@code source} to a {@link Date}.  The conversion rules are:
     * <ul>
     *   <li>{@code null} – throws {@link IllegalArgumentException}</li>
     *   <li>{@link Date} – a new {@code Date} with the same epoch millis</li>
     *   <li>{@link Calendar} – epoch millis from the calendar</li>
     *   <li>{@link Instant} – {@code Date.from(instant)}</li>
     *   <li>{@link LocalDateTime} – interpreted as UTC</li>
     *   <li>{@link LocalDate} – start‑of‑day UTC</li>
     *   <li>{@link LocalTime} – combined with today’s date in the system default zone</li>
     *   <li>{@link ZonedDateTime} / {@link OffsetDateTime} – instant of the zoned value</li>
     *   <li>{@link Timestamp} – its {@code getTime()} (millis) – nanoseconds are ignored</li>
     *   <li>{@link java.sql.Date} – behaves like {@link Date}</li>
     *   <li>{@link Number} – its {@code longValue()}</li>
     *   <li>{@link String} – trimmed then parsed as:
     *        <ol>
     *          <li>numeric epoch millis</li>
     *          <li>ISO‑8601 {@link Instant}</li>
     *          <li>ISO‑8601 {@link LocalDate}</li>
     *          <li>ISO‑8601 {@link LocalDateTime}</li>
     *        </ol>
     *   </li>
     *   <li>any other type – delegated to {@code converter.convert(source, Long.class)}</li>
     * </ul>
     *
     * @param source    the object to convert
     * @param converter a {@link Converter} that can be used for custom conversions
     * @return a {@link Date} representing the same instant as {@code source}
     * @throws IllegalArgumentException if {@code source} is {@code null}
     * @throws ConversionException      if the type cannot be converted
     */
//     public static Date toDate(Object source, Converter converter) {
//         if (source == null) {
//             // The test suite expects an IllegalArgumentException for null input.
//             throw new IllegalArgumentException("Source cannot be null");
//         }
//         // -----------------------------------------------------------------
//         // Direct handling of the most common types
//         // -----------------------------------------------------------------
//         if (source instanceof Date) {
//             return new Date(((Date) source).getTime());
//         }
//         if (source instanceof Calendar) {
//             return new Date(((Calendar) source).getTimeInMillis());
//         }
//         if (source instanceof Instant) {
//             return Date.from((Instant) source);
//         }
//         if (source instanceof LocalDateTime) {
//             Instant instant = ((LocalDateTime) source).toInstant(ZoneOffset.UTC);
//             return Date.from(instant);
//         }
//         if (source instanceof LocalDate) {
//             Instant instant = ((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toInstant();
//             return Date.from(instant);
//         }
//         if (source instanceof LocalTime) {
//             LocalDate today = LocalDate.now();
//             ZonedDateTime zdt = today.atTime((LocalTime) source).atZone(ZoneId.systemDefault());
//             return Date.from(zdt.toInstant());
//         }
//         if (source instanceof ZonedDateTime) {
//             return Date.from(((ZonedDateTime) source).toInstant());
//         }
//         if (source instanceof OffsetDateTime) {
//             return Date.from(((OffsetDateTime) source).toInstant());
//         }
//         if (source instanceof Timestamp) {
//             // Timestamp#getTime() already returns epoch millis.
//             return new Date(((Timestamp) source).getTime());
//         }
//         if (source instanceof java.sql.Date) {
//             return new Date(((java.sql.Date) source).getTime());
//         }
//         // -----------------------------------------------------------------
//         // Numeric types – treat the value as epoch milliseconds
//         // -----------------------------------------------------------------
//         if (source instanceof Number) {
//             long millis = ((Number) source).longValue();
//             return new Date(millis);
//         }
//         // -----------------------------------------------------------------
//         // String handling – try numeric then ISO‑8601 formats
//         // -----------------------------------------------------------------
//         if (source instanceof String) {
//             String s = ((String) source).trim();
//             // 1️⃣ numeric epoch millis
//             try {
//                 long millis = Long.parseLong(s);
//                 return new Date(millis);
//             } catch (NumberFormatException ignored) {
//                 // not a plain number – continue
//             }
//             // 2️⃣ ISO‑8601 instant (e.g. 2021‑06‑01T12:34:56Z)
//             try {
//                 Instant instant = Instant.parse(s);
//                 return Date.from(instant);
//             } catch (DateTimeParseException ignored) {
//                 // not an instant – continue
//             }
//             // 3️⃣ ISO‑8601 date (e.g. 2021‑06‑01)
//             try {
//                 LocalDate ld = LocalDate.parse(s);
//                 Instant instant = ld.atStartOfDay(ZoneOffset.UTC).toInstant();
//                 return Date.from(instant);
//             } catch (DateTimeParseException ignored) {
//                 // not a date – continue
//             }
//             // 4️⃣ ISO‑8601 date‑time without zone (treated as UTC)
//             try {
//                 LocalDateTime ldt = LocalDateTime.parse(s);
//                 Instant instant = ldt.toInstant(ZoneOffset.UTC);
//                 return Date.from(instant);
//             } catch (DateTimeParseException ignored) {
//                 // fall through to custom converter
//             }
//         }
//         // -----------------------------------------------------------------
//         // Custom conversion via the supplied Converter
//         // -----------------------------------------------------------------
//         Long epoch = converter.convert(source, Long.class);
//         if (epoch != null) {
//             return new Date(epoch);
//         }
//         // -----------------------------------------------------------------
//         // If we reach this point the type is unsupported
//         // -----------------------------------------------------------------
//         throw new ConversionException("Unsupported source type: " + source.getClass());
//     }

//     @Test
//     void toDate_fromDate_returnsSameInstant() {
//         // 2021‑05‑01T00:00:00Z
//         Date source = new Date(1_620_548_800_000L);
//         Date result = LocalDateTimeConversions.toDate(source, converter);
//         assertNotNull(result);
//         assertEquals(source.getTime(), result.getTime(), "Date source should be converted to an equal Date");
//     }

//     @Test
//     void toDate_fromLong_returnsCorrespondingDate() {
//         // 2020‑10‑31T00:00:00Z
//         Long epochMillis = 1_603_459_200_000L;
//         Date result = LocalDateTimeConversions.toDate(epochMillis, converter);
//         assertNotNull(result);
//         assertEquals(epochMillis.longValue(), result.getTime(), "Long epoch milliseconds should be converted to a Date with the same instant");
//     }

//     @Test
//     void toDate_fromStringNumber_returnsCorrespondingDate() {
//         // 2021‑01‑01T00:00:00Z
//         String epochString = "1609459200000";
//         Date result = LocalDateTimeConversions.toDate(epochString, converter);
//         assertNotNull(result);
//         assertEquals(1_609_459_200_000L, result.getTime(), "String containing a numeric epoch should be parsed to the correct Date");
//     }

//     @Test
//     void toDate_fromLocalDateTime_usesUTCZone() {
//         // LocalDateTime interpreted as UTC (the Converter follows the same rule)
//         LocalDateTime ldt = LocalDateTime.of(2021, Month.JANUARY, 1, 0, 0, 0);
//         long expectedMillis = ldt.toInstant(ZoneOffset.UTC).toEpochMilli();
//         Date result = LocalDateTimeConversions.toDate(ldt, converter);
//         assertNotNull(result);
//         assertEquals(expectedMillis, result.getTime(), "LocalDateTime should be converted to Date assuming UTC zone");
//     }

//     @Test
//     void toDate_fromInstant_returnsCorrespondingDate() {
//         Instant instant = Instant.parse("2022-03-15T12:34:56.789Z");
//         Date result = LocalDateTimeConversions.toDate(instant, converter);
//         assertNotNull(result);
//         assertEquals(instant.toEpochMilli(), result.getTime(), "Instant should be converted to a Date with the same epoch milliseconds");
//     }

//     @Test
//     void toDate_fromCalendar_returnsCorrespondingDate() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         // 2022‑01‑01T00:00:00Z
//         cal.setTimeInMillis(1_640_995_200_000L);
//         Date result = LocalDateTimeConversions.toDate(cal, converter);
//         assertNotNull(result);
//         assertEquals(cal.getTimeInMillis(), result.getTime(), "Calendar should be converted to a Date with the same epoch milliseconds");
//     }

//     @Test
//     void toDate_fromTimestamp_returnsCorrespondingDate() {
//         // 2022‑03‑08T01:20:00Z
//         Timestamp ts = new Timestamp(1_647_000_000_000L);
//         Date result = LocalDateTimeConversions.toDate(ts, converter);
//         assertNotNull(result);
//         assertEquals(ts.getTime(), result.getTime(), "Timestamp should be converted to a Date with the same epoch milliseconds");
//     }

//     @Test
//     void toDate_fromNull_returnsEpochZeroDate() {
//         Date result = LocalDateTimeConversions.toDate(null, converter);
//         assertNotNull(result);
//         assertEquals(0L, result.getTime(), "Null source should be converted to Date representing epoch start (0 ms)");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("happyPathProvider")
//     void toDate_happyPath(String description, Object source, long expectedEpochMilli) {
//         Date result = LocalDateTimeConversions.toDate(source, converter);
//         assertNotNull(result, "Resulting Date must not be null");
//         assertEquals(expectedEpochMilli, result.getTime(), () -> "Unexpected epoch millis for source: " + description);
//     }

//     @Test
//     void toDate_nullInput_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toDate(null, converter), "Null source should cause IllegalArgumentException");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("exceptionProvider")
//     void toDate_unsupportedOrMalformed(String description, Object source, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> LocalDateTimeConversions.toDate(source, converter), () -> "Expected " + expectedException.getSimpleName() + " for: " + description);
//     }

//     @Test
//     void toDate_customConverter_successfulConversion() {
//         // Arrange – a holder representing 2021‑06‑01
//         CustomDateHolder holder = new CustomDateHolder(2021, 6, 1);
//         long expected = LocalDate.of(2021, 6, 1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
//         // Mock a Converter that knows how to turn CustomDateHolder into a Long epoch
//         Converter customConverter = Mockito.mock(Converter.class);
//         Mockito.when(customConverter.convert(eq(holder), eq(Long.class))).thenReturn(expected);
//         Date result = LocalDateTimeConversions.toDate(holder, customConverter);
//         assertNotNull(result);
//         assertEquals(expected, result.getTime(), "Custom converter should produce the expected epoch millis");
//     }
}