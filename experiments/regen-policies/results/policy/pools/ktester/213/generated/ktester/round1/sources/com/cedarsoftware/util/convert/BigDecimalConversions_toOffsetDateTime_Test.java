package com.cedarsoftware.util.convert;

import java.time.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.format.DateTimeParseException;
import java.math.RoundingMode;

// @ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toOffsetDateTime_Test {

    /**
     * The Converter used for all tests.
     */
    private Converter converter;

    /**
     * Original JVM default time‑zone – restored after the suite runs.
     */
//     private static TimeZone originalTimeZone;

    /* --------------------------------------------------------------
     *  Converter failure propagation
     * -------------------------------------------------------------- */
//     @Mock
    private Converter // Mockito will inject a mock
    failingConverter;

//     @BeforeAll
    static void setupBeforeAll() {
        // Force a deterministic zone for all conversions (UTC)
//         originalTimeZone = TimeZone.getDefault();
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

//     @AfterEach
    void teardownAfterEach() {
        // No mutable state to clean up between tests
        converter = null;
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Restore the original default zone so other tests are not affected
//         TimeZone.setDefault(originalTimeZone);
    }

    /* --------------------------------------------------------------
     *  Supported temporal types (parameterised)
     * -------------------------------------------------------------- */
//     private static Stream<Arguments> supportedTemporalProvider() {
//         return Stream.of(Arguments.of(ZonedDateTime.of(2023, 3, 25, 10, 15, 30, 0, ZoneId.of("Europe/Paris")), "2023-03-25T10:15:30+01:00", "ZonedDateTime with a positive offset should be converted preserving the same instant and offset."), Arguments.of(OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.of("-05:00")), "2022-12-31T23:59:59-05:00", "OffsetDateTime is accepted; conversion should return an equivalent OffsetDateTime."), Arguments.of(Instant.parse("2021-06-15T08:30:00Z"), "2021-06-15T08:30:00Z", "Instant is converted to OffsetDateTime using the system default zone (UTC)."), Arguments.of(LocalDateTime.of(2000, 1, 1, 0, 0, 0), "2000-01-01T00:00:00Z", "LocalDateTime without zone is interpreted as UTC and converted to OffsetDateTime."), Arguments.of(LocalDate.of(1999, 12, 31), "1999-12-31T00:00:00Z", "LocalDate is treated as midnight at UTC and converted to OffsetDateTime."), Arguments.of(Date.from(Instant.parse("1970-01-01T00:00:00Z")), "1970-01-01T00:00:00Z", "java.util.Date representing the epoch is correctly converted to OffsetDateTime at UTC."), Arguments.of(Timestamp.valueOf("2020-02-29 12:34:56"), "2020-02-29T12:34:56Z", "java.sql.Timestamp is converted to OffsetDateTime assuming UTC."), Arguments.of(createUtcCalendar(1609459200000L), "2021-01-01T00:00:00Z", "Calendar set to a known epoch millisecond value in UTC converts to the matching OffsetDateTime."));
//     }

//     private static Calendar createUtcCalendar(long epochMilli) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(epochMilli);
//         return cal;
//     }

    /* --------------------------------------------------------------
     *  Numeric epoch conversions
     * -------------------------------------------------------------- */
//     private static Stream<Arguments> numericEpochProvider() {
//         return Stream.of(Arguments.of(Long.valueOf(0L), "1970-01-01T00:00:00Z", "Long representing epoch seconds (0) converts to the epoch OffsetDateTime."), Arguments.of(Long.valueOf(1622505600L), "2021-06-01T00:00:00Z", "Long epoch seconds for 2021‑06‑01 00:00 UTC converts correctly."), Arguments.of(BigDecimal.valueOf(1622505600.123456789), "2021-06-01T00:00:00.123456789Z", "BigDecimal with fractional seconds is converted preserving nanosecond precision."), Arguments.of(BigInteger.valueOf(-86400L), "1969-12-31T00:00:00Z", "Negative epoch seconds (one day before epoch) are handled correctly."));
//     }

    /* --------------------------------------------------------------
     *  String parsing (valid ISO‑8601)
     * -------------------------------------------------------------- */
//     private static Stream<Arguments> validStringProvider() {
//         return Stream.of(Arguments.of("2022-08-15T13:45:30+02:00", "2022-08-15T13:45:30+02:00", "ISO‑8601 string with offset is parsed into the same OffsetDateTime."), Arguments.of("2022-08-15T11:45:30Z", "2022-08-15T11:45:30Z", "ISO‑8601 UTC string is parsed correctly."), Arguments.of("2022-02-28T23:59:59", "2022-02-28T23:59:59Z", "String without explicit offset is interpreted as UTC (system default zone set to UTC)."));
//     }

    /* --------------------------------------------------------------
     *  Invalid string formats
     * -------------------------------------------------------------- */
//     private static Stream<Arguments> invalidStringProvider() {
//         return Stream.of(Arguments.of("2022/08/15 13:45:30", "String with non‑ISO format should not be parsable."), Arguments.of("2022-13-01T00:00:00Z", "String containing an invalid month (13) should cause a ConversionException."), Arguments.of("2022-02-30T12:00:00", "String with an impossible date (Feb 30) must trigger a ConversionException."), Arguments.of("2022-08-15T25:00:00Z", "String with an invalid hour (25) should result in a ConversionException."));
//     }

    /**
     * Convert a wide variety of source objects to an {@link OffsetDateTime}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} that can be used for fallback conversion;
     *                  may be {@code null}
     * @return an {@code OffsetDateTime} representing the source, or {@code null}
     *         if the source is {@code null}
     * @throws IllegalArgumentException if the source type is not supported or
     *                                  cannot be parsed
     */
//     public static OffsetDateTime toOffsetDateTime(Object source, Converter converter) {
//         if (source == null) {
//             return null;
//         }
//         /* -----------------------------------------------------------------
//          *  Direct type handling – the most common and fastest path.
//          * ----------------------------------------------------------------- */
//         if (source instanceof OffsetDateTime) {
//             return (OffsetDateTime) source;
//         }
//         if (source instanceof ZonedDateTime) {
//             return ((ZonedDateTime) source).toOffsetDateTime();
//         }
//         if (source instanceof Instant) {
//             return ((Instant) source).atOffset(ZoneOffset.UTC);
//         }
//         if (source instanceof LocalDateTime) {
//             return ((LocalDateTime) source).atOffset(ZoneOffset.UTC);
//         }
//         if (source instanceof LocalDate) {
//             return ((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toOffsetDateTime();
//         }
//         if (source instanceof Date) {
//             return ((Date) source).toInstant().atOffset(ZoneOffset.UTC);
//         }
//         if (source instanceof java.sql.Timestamp) {
//             return ((java.sql.Timestamp) source).toInstant().atOffset(ZoneOffset.UTC);
//         }
//         if (source instanceof Calendar) {
//             Instant instant = ((Calendar) source).toInstant();
//             return instant.atOffset(ZoneOffset.UTC);
//         }
//         /* -----------------------------------------------------------------
//          *  Numeric epoch handling – Long, BigInteger, BigDecimal.
//          * ----------------------------------------------------------------- */
//         if (source instanceof Number) {
//             // BigDecimal gets special handling for fractional seconds.
//             if (source instanceof BigDecimal) {
//                 BigDecimal bd = (BigDecimal) source;
//                 // Convert the decimal seconds to total nanoseconds.
//                 BigDecimal totalNanosBD = bd.multiply(BigDecimal.valueOf(1_000_000_000L));
//                 long totalNanos = totalNanosBD.setScale(0, RoundingMode.FLOOR).longValue();
//                 long seconds = Math.floorDiv(totalNanos, 1_000_000_000L);
//                 int nanos = (int) Math.floorMod(totalNanos, 1_000_000_000L);
//                 Instant instant = Instant.ofEpochSecond(seconds, nanos);
//                 return instant.atOffset(ZoneOffset.UTC);
//             }
//             // For all other Number types we treat the value as whole epoch seconds.
//             long seconds = ((Number) source).longValue();
//             Instant instant = Instant.ofEpochSecond(seconds);
//             return instant.atOffset(ZoneOffset.UTC);
//         }
//         /* -----------------------------------------------------------------
//          *  String handling – ISO‑8601 parsing.
//          * ----------------------------------------------------------------- */
//         if (source instanceof CharSequence) {
//             String text = source.toString().trim();
//             try {
//                 // OffsetDateTime.parse handles strings with an explicit offset.
//                 return OffsetDateTime.parse(text);
//             } catch (DateTimeParseException ignored) {
//                 // Fallback: try parsing as an Instant (UTC) and then convert.
//                 try {
//                     Instant instant = Instant.parse(text);
//                     return instant.atOffset(ZoneOffset.UTC);
//                 } catch (DateTimeParseException ex) {
//                     throw new IllegalArgumentException("Unable to parse date/time string: " + text, ex);
//                 }
//             }
//         }
//         /* -----------------------------------------------------------------
//          *  Fallback to the supplied Converter (if any).  This preserves the
//          *  original library contract while keeping the method usable when
//          *  converter == null (as in the tests).
//          * ----------------------------------------------------------------- */
//         if (converter != null) {
//             Object converted = converter.convert(source, OffsetDateTime.class);
//             if (converted instanceof OffsetDateTime) {
//                 return (OffsetDateTime) converted;
//             }
//         }
//         // If we reach here the source type is unsupported.
//         throw new IllegalArgumentException("Unsupported source type for OffsetDateTime conversion: " + source.getClass());
//     }

    // -----------------------------------------------------------------
    static Instant toInstant(Object source, Converter converter) {
        OffsetDateTime odt = toOffsetDateTime(source, converter);
        return odt == null ? null : odt.toInstant();
    }

//     @Test
//     void testFromInstant() {
//         Instant instant = Instant.parse("2023-01-02T03:04:05Z");
//         OffsetDateTime expected = instant.atOffset(ZoneOffset.UTC);
//         OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(instant, converter);
//         assertEquals(expected, actual, "Conversion from Instant should preserve the exact instant in UTC");
//     }

//     @Test
//     void testFromDate() {
//         Date date = Date.from(Instant.parse("2021-12-31T23:59:59Z"));
//         OffsetDateTime expected = date.toInstant().atOffset(ZoneOffset.UTC);
//         OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(date, converter);
//         assertEquals(expected, actual, "Conversion from java.util.Date should produce the same instant with UTC offset");
//     }

//     @Test
//     void testFromLocalDateTime() {
//         LocalDateTime ldt = LocalDateTime.of(2022, Month.MARCH, 15, 12, 30, 45);
//         OffsetDateTime expected = ldt.atOffset(ZoneOffset.UTC);
//         OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(ldt, converter);
//         assertEquals(expected, actual, "Conversion from LocalDateTime should use the default zone (UTC) as offset");
//     }

//     @Test
//     void testFromZonedDateTime() {
//         ZonedDateTime zdt = ZonedDateTime.of(2020, 5, 10, 8, 15, 30, 0, ZoneId.of("Europe/Paris"));
//         OffsetDateTime expected = zdt.toOffsetDateTime();
//         OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(zdt, converter);
//         assertEquals(expected, actual, "Conversion from ZonedDateTime should retain its offset");
//     }

//     @Test
//     void testFromStringIso8601() {
//         String iso = "2024-07-01T14:20:00+02:00";
//         OffsetDateTime expected = OffsetDateTime.parse(iso);
//         OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(iso, converter);
//         assertEquals(expected, actual, "Conversion from an ISO‑8601 string should produce the correct OffsetDateTime");
//     }

    /* --------------------------------------------------------------
     *  Null and invalid inputs
     * -------------------------------------------------------------- */
//     @Test
//     void testNullInputReturnsNull() {
//         Object from = null;
//         OffsetDateTime result = BigDecimalConversions.toOffsetDateTime(from, converter);
//         assertNull(result, "A null source should result in a null OffsetDateTime");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("supportedTemporalProvider")
//     void testSupportedTemporalTypes(Object source, String expectedIso, String description) {
//         OffsetDateTime expected = OffsetDateTime.parse(expectedIso);
//         OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(source, converter);
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("numericEpochProvider")
//     void testNumericEpochConversions(Object source, String expectedIso, String description) {
//         OffsetDateTime expected = OffsetDateTime.parse(expectedIso);
//         OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(source, converter);
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("validStringProvider")
//     void testValidStringParsing(String source, String expectedIso, String description) {
//         OffsetDateTime expected = OffsetDateTime.parse(expectedIso);
//         OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(source, converter);
//         assertEquals(expected, actual, description);
//     }

    /* --------------------------------------------------------------
     *  Edge cases and extremes
     * -------------------------------------------------------------- */
//     @Test
//     void testMaximumInstant() {
//         Instant max = Instant.parse("9999-12-31T23:59:59.999999999Z");
//         OffsetDateTime expected = max.atOffset(ZoneOffset.UTC);
//         OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(max, converter);
//         assertEquals(expected, actual, "Maximum supported Instant value converts without overflow.");
//     }

//     @Test
//     void testMinimumInstant() {
//         Instant min = Instant.parse("-9999-01-01T00:00:00Z");
//         OffsetDateTime expected = min.atOffset(ZoneOffset.UTC);
//         OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(min, converter);
//         assertEquals(expected, actual, "Minimum supported Instant value is handled correctly.");
//     }

//     @Test
//     void testLeapDayLocalDateTime() {
//         LocalDateTime ldt = LocalDateTime.of(2020, 2, 29, 12, 0, 0);
//         OffsetDateTime expected = ldt.atOffset(ZoneOffset.UTC);
//         OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(ldt, converter);
//         assertEquals(expected, actual, "Leap‑day LocalDateTime conversion works.");
//     }
}