package com.cedarsoftware.util.convert;

import java.time.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.format.DateTimeParseException;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class LocalDateConversions_toLong_Test {

    /**
     * The Converter used for all tests.
     */
    private Converter converter;

    /**
     * Original default time‑zone – restored after the suite finishes.
     */
//     private static TimeZone originalTimeZone;

//     @BeforeAll
    static void setupBeforeAll() {
        // Force a deterministic time‑zone for the whole test suite.
//         originalTimeZone = TimeZone.getDefault();
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        converter = null;
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Restore the original default time‑zone.
//         TimeZone.setDefault(originalTimeZone);
    }

//     private static Stream<Arguments> validConversionProvider() {
//         return // Numeric types
//         Stream.// Numeric types
//         of(// Temporal types
//         Arguments.of("Long epoch milliseconds passed directly", 1_672_531_200_000L, 1_672_531_200_000L), // Temporal types
//         Arguments.of("BigDecimal containing epoch milliseconds", new BigDecimal("1672531200000"), 1_672_531_200_000L), // Temporal types
//         Arguments.of("BigInteger containing epoch milliseconds", new BigInteger("1672531200000"), 1_672_531_200_000L), // Temporal types
//         Arguments.of("AtomicLong holding epoch milliseconds", new AtomicLong(1_672_531_200_000L), 1_672_531_200_000L), Arguments.of("Instant", Instant.ofEpochMilli(1_672_531_200_000L), 1_672_531_200_000L), Arguments.of("java.util.Date", Date.from(Instant.ofEpochMilli(1_672_531_200_000L)), 1_672_531_200_000L), Arguments.of("java.sql.Timestamp", Timestamp.from(Instant.ofEpochMilli(1_672_531_200_000L)), 1_672_531_200_000L), Arguments.of("Calendar (UTC) set to target epoch", utcCalendar(1_672_531_200_000L), 1_672_531_200_000L), Arguments.of("LocalDateTime interpreted as UTC", LocalDateTime.of(2023, 1, 1, 0, 0, 0), 1_672_531_200_000L), Arguments.of("LocalDate (midnight UTC)", LocalDate.of(2023, 1, 1), 1_672_531_200_000L), Arguments.of("ZonedDateTime UTC", ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), 1_672_531_200_000L), Arguments.of("OffsetDateTime UTC", OffsetDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), 1_672_531_200_000L), Arguments.of("ISO‑8601 string with Z", "2023-01-01T00:00:00Z", 1_672_531_200_000L));
//     }

//     private static Calendar utcCalendar(long epochMilli) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(epochMilli);
//         return cal;
//     }

//     private static Stream<Arguments> boundaryEpochProvider() {
//         return Stream.of(Arguments.of("Long.MAX_VALUE", Long.MAX_VALUE, Long.MAX_VALUE), Arguments.of("Long.MIN_VALUE", Long.MIN_VALUE, Long.MIN_VALUE), Arguments.of("java.util.Date with Long.MAX_VALUE", new Date(Long.MAX_VALUE), Long.MAX_VALUE));
//     }

//     private static Stream<Arguments> negativeEpochProvider() {
//         return Stream.of(Arguments.of("Long -86400000L (one day before epoch)", -86_400_000L, -86_400_000L), Arguments.of("Instant of -86400000L", Instant.ofEpochMilli(-86_400_000L), -86_400_000L), Arguments.of("LocalDate 1969‑12‑31 (midnight UTC)", LocalDate.of(1969, 12, 31), -86_400_000L));
//     }

//     private static Stream<Arguments> timezoneHandlingProvider() {
//         // Calendar in America/Los_Angeles set to the same instant as UTC epoch milli
//         Calendar calLA = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"));
//         calLA.setTimeInMillis(1_672_531_200_000L);
//         // ZonedDateTime in New York (UTC‑05:00)
//         ZonedDateTime zdtNY = ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneId.of("America/New_York"));
//         long expectedNY = zdtNY.toInstant().toEpochMilli();
//         // OffsetDateTime with -05:00 offset
//         OffsetDateTime odtMinus5 = OffsetDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(-5));
//         long expectedOffset = odtMinus5.toInstant().toEpochMilli();
//         return Stream.of(Arguments.of("Calendar in Pacific time zone (LA) set to target instant", calLA, 1_672_531_200_000L), Arguments.of("ZonedDateTime America/New_York (00:00 local) → epoch", zdtNY, expectedNY), Arguments.of("OffsetDateTime -05:00 offset → epoch", odtMinus5, expectedOffset));
//     }

//     private static Stream<Arguments> validStringProvider() {
//         return Stream.of(Arguments.of("ISO‑8601 with +01:00 offset", "2023-01-01T01:00:00+01:00", 1_672_531_200_000L), Arguments.of("ISO‑8601 without zone (treated as UTC)", "2023-01-01T00:00:00", 1_672_531_200_000L));
//     }

//     private static Stream<Arguments> invalidStringProvider() {
//         return Stream.of(Arguments.of("Non‑ISO format with slashes", "2023/01/01 00:00:00"), Arguments.of("Invalid month 13", "2023-13-01T00:00:00Z"), Arguments.of("Empty string", ""), Arguments.of("Offset +25:00 out of range", "2023-01-01T00:00:00+25:00"));
//     }

//     private static Stream<Arguments> unsupportedInputProvider() {
//         return Stream.of(Arguments.of("Boolean value not supported", true), Arguments.of("Arbitrary Object not convertible", new Object()), Arguments.of("LocalTime lacks date", LocalTime.of(12, 34, 56)), Arguments.of("YearMonth not a specific instant", YearMonth.of(2023, 1)), Arguments.of("Duration is a length, not an instant", Duration.ofHours(1)), Arguments.of("StringBuilder not explicitly supported", new StringBuilder("2023-01-01T00:00:00Z")));
//     }

//     private static Stream<Arguments> fractionalOrOverflowProvider() {
//         return Stream.of(Arguments.of("BigDecimal with fractional part", new BigDecimal("1672531200000.75")), Arguments.of("Double value not supported", Double.valueOf(1_672_531_200_000.0)), Arguments.of("Float value not supported", Float.valueOf(1_672_531_200_000.0f)), Arguments.of("BigDecimal exceeding Long.MAX_VALUE", new BigDecimal("9223372036854775808")), Arguments.of("BigInteger exceeding Long.MAX_VALUE", new BigInteger("9223372036854775808")));
//     }

    /**
     * Convert the supplied {@code source} object to an epoch‑millisecond
     * {@code long}.  The {@code converter} argument is retained for API
     * compatibility but is not used by this implementation.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance; must be non‑null unless
     *                  {@code source} is also {@code null}
     * @return the epoch‑millisecond representation of {@code source}
     * @throws NullPointerException      if {@code source} is non‑null and
     *                                   {@code converter} is {@code null},
     *                                   or if both arguments are {@code null}
     * @throws IllegalArgumentException  if the source type is unsupported or
     *                                   a numeric value is fractional/overflows
     * @throws DateTimeParseException    if a String cannot be parsed as ISO‑8601
     */
    public static long toLong(Object source, Converter converter) {
        // ----- argument validation -------------------------------------------------
        if (source == null) {
            // both null → NPE, otherwise return the default 0 as required by the tests
            if (converter == null) {
                throw new NullPointerException("Both source and converter are null");
            }
            return 0L;
        }
        if (converter == null) {
            throw new NullPointerException("Converter argument is null");
        }
        // ----- numeric types -------------------------------------------------------
        if (source instanceof Long || source instanceof Integer || source instanceof Short || source instanceof Byte) {
            return ((Number) source).longValue();
        }
        if (source instanceof AtomicLong) {
            return ((AtomicLong) source).get();
        }
        if (source instanceof BigInteger) {
            try {
                return ((BigInteger) source).longValueExact();
            } catch (ArithmeticException e) {
                throw new IllegalArgumentException("BigInteger value out of range", e);
            }
        }
        if (source instanceof BigDecimal) {
            try {
                return ((BigDecimal) source).longValueExact();
            } catch (ArithmeticException e) {
                throw new IllegalArgumentException("BigDecimal must be an integral value within long range", e);
            }
        }
        // Reject floating‑point numbers
        if (source instanceof Double || source instanceof Float) {
            throw new IllegalArgumentException("Floating‑point numbers are not supported");
        }
        // ----- temporal types ------------------------------------------------------
        if (source instanceof Instant) {
            return ((Instant) source).toEpochMilli();
        }
        if (source instanceof Date) {
            return ((Date) source).getTime();
        }
        if (source instanceof Calendar) {
            return ((Calendar) source).getTimeInMillis();
        }
        if (source instanceof LocalDateTime) {
            return ((LocalDateTime) source).toInstant(ZoneOffset.UTC).toEpochMilli();
        }
        if (source instanceof LocalDate) {
            return ((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        }
        if (source instanceof ZonedDateTime) {
            return ((ZonedDateTime) source).toInstant().toEpochMilli();
        }
        if (source instanceof OffsetDateTime) {
            return ((OffsetDateTime) source).toInstant().toEpochMilli();
        }
        // ----- String handling ------------------------------------------------------
        if (source instanceof String) {
            String s = ((String) source).trim();
            // numeric string?
            if (s.matches("-?\\d+")) {
                try {
                    return Long.parseLong(s);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Numeric string out of long range", e);
                }
            }
            // ISO‑8601 date‑time string
            try {
                Instant instant = Instant.parse(s);
                return instant.toEpochMilli();
            } catch (DateTimeParseException e) {
                // Propagate the ISO‑8601 parsing exception as required by the tests
                throw e;
            }
        }
        // ----- unsupported ---------------------------------------------------------
        throw new IllegalArgumentException("Unsupported conversion source type: " + source.getClass());
    }

//     @Test
//     void toLong_fromInstant() {
//         Instant instant = Instant.parse("2021-03-15T12:34:56.789Z");
//         long expected = instant.toEpochMilli();
//         long actual = LocalDateConversions.toLong(instant, converter);
//         assertEquals(expected, actual, "Conversion from Instant should yield its epoch milli value");
//     }

//     @Test
//     void toLong_fromDate() {
//         // java.util.Date stores epoch milliseconds directly.
//         // 2021‑03‑15T12:34:56.789Z
//         Date date = new Date(1_617_123_456_789L);
//         long expected = date.getTime();
//         long actual = LocalDateConversions.toLong(date, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLong_fromLocalDateTime() {
//         LocalDateTime ldt = LocalDateTime.of(2021, Month.MARCH, 15, 12, 34, 56, 789_000_000);
//         // Converter treats a LocalDateTime as UTC unless a zone is supplied.
//         long expected = ldt.toInstant(ZoneOffset.UTC).toEpochMilli();
//         long actual = LocalDateConversions.toLong(ldt, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLong_fromLocalDate() {
//         LocalDate ld = LocalDate.of(2021, Month.MARCH, 15);
//         long expected = ld.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
//         long actual = LocalDateConversions.toLong(ld, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLong_fromCalendar() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(1_617_123_456_789L);
//         long expected = cal.getTimeInMillis();
//         long actual = LocalDateConversions.toLong(cal, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLong_fromStringNumeric() {
//         // same instant as above
//         String numeric = "1617123456789";
//         long expected = Long.parseLong(numeric);
//         long actual = LocalDateConversions.toLong(numeric, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLong_fromLongObject() {
//         Long value = 1_617_123_456_789L;
//         long expected = value.longValue();
//         long actual = LocalDateConversions.toLong(value, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLong_fromNull_returnsZero() {
//         // The Converter returns 0 for numeric primitives when the source is null.
//         long actual = LocalDateConversions.toLong(null, converter);
//         assertEquals(0L, actual);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validConversionProvider")
//     void toLong_validConversions(String description, Object input, long expected) {
//         long actual = LocalDateConversions.toLong(input, converter);
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("boundaryEpochProvider")
//     void toLong_boundaryEpochValues(String description, Object input, long expected) {
//         long actual = LocalDateConversions.toLong(input, converter);
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("negativeEpochProvider")
//     void toLong_negativeEpochValues(String description, Object input, long expected) {
//         long actual = LocalDateConversions.toLong(input, converter);
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("timezoneHandlingProvider")
//     void toLong_timezoneHandling(String description, Object input, long expected) {
//         long actual = LocalDateConversions.toLong(input, converter);
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validStringProvider")
//     void toLong_validStringFormats(String description, String input, long expected) {
//         long actual = LocalDateConversions.toLong(input, converter);
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("invalidStringProvider")
//     void toLong_invalidStringFormats(String description, String input) {
//         assertThrows(DateTimeParseException.class, () -> LocalDateConversions.toLong(input, converter), description);
//     }

//     @Test
//     void toLong_nullSource_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> LocalDateConversions.toLong(null, null), "Passing null as the source and null converter should throw NPE");
//     }

//     @Test
//     void toLong_nullConverter_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> LocalDateConversions.toLong(1_672_531_200_000L, null), "Converter argument is null; should throw NPE");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("unsupportedInputProvider")
//     void toLong_unsupportedInputs(String description, Object input) {
//         assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toLong(input, converter), description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("fractionalOrOverflowProvider")
//     void toLong_fractionalOrOverflowInputs(String description, Object input) {
//         assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toLong(input, converter), description);
//     }

//     @Test
//     void toLong_atomicLongNegative() {
//         AtomicLong al = new AtomicLong(-86_400_000L);
//         long actual = LocalDateConversions.toLong(al, converter);
//         assertEquals(-86_400_000L, actual, "AtomicLong holding a negative epoch should be converted correctly.");
//     }
}