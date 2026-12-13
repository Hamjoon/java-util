package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.math.BigDecimal;
import java.time.*;
import java.util.concurrent.atomic.AtomicLong;
import java.sql.Timestamp;
import java.time.temporal.TemporalAccessor;

// @ExtendWith(MockitoExtension.class)
class DateConversions_toBigInteger_Test {

    // shared for every test method
    private Converter converter;

//     @BeforeEach
    void setupBeforeEach() {
        // Converter requires a ConverterOptions instance.  The class is abstract, so we
        // provide an anonymous concrete subclass with the default behaviour.
        converter = new Converter(new ConverterOptions() {
        });
    }

    /**
     * Helper that computes the expected result using the same conversion chain that the
     * implementation uses (toInstant → InstantConversions.toBigInteger).  This isolates the
     * test from the internal details of {@code DateConversions#toBigInteger} while still
     * confirming that the delegation occurs correctly.
     */
    private static BigInteger expectedBigInteger(Object source, Converter conv) {
        Instant instant = DateConversions.toInstant(source, conv);
        return InstantConversions.toBigInteger(instant, conv);
    }

    /**
     * Computes the expected {@link BigInteger} using the same conversion chain
     *  as the implementation (toInstant → InstantConversions.toBigInteger).
     */
    private static BigInteger expectedViaChain(Object source, Converter conv) {
        Instant instant = DateConversions.toInstant(source, conv);
        return InstantConversions.toBigInteger(instant, conv);
    }

    /**
     * Supplies all successful conversion cases.
     */
//     static Stream<Arguments> validConversionProvider() {
//         // 1. java.util.Date representing epoch (0 ms)
//         Date epochDate = new Date(0L);
//         // 2. Instant with 12 345 ms epoch
//         Instant instant12345 = Instant.ofEpochMilli(12345L);
//         // 3. java.sql.Timestamp
//         Timestamp ts = Timestamp.valueOf("2023-01-01 12:34:56.789");
//         // 4. Long epoch millis
//         Long longMillis = 9_876_543_210L;
//         // 5. ISO‑8601 UTC string
//         String isoString = "2023-03-15T10:20:30Z";
//         // 6. Calendar (UTC) set to 2022‑01‑01T00:00:00Z
//         Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         utcCal.setTimeInMillis(Instant.parse("2022-01-01T00:00:00Z").toEpochMilli());
//         // 7. LocalDateTime (leap day) – interpreted as UTC
//         LocalDateTime ldt = LocalDateTime.of(2020, 2, 29, 12, 34, 56, 789_000_000);
//         // 8. ZonedDateTime in UTC
//         ZonedDateTime zdt = ZonedDateTime.of(2020, 2, 29, 12, 34, 56, 789_000_000, ZoneOffset.UTC);
//         // 9. OffsetDateTime with zero offset
//         OffsetDateTime odt = OffsetDateTime.of(2020, 2, 29, 12, 34, 56, 789_000_000, ZoneOffset.UTC);
//         // 10. YearMonth (first day of month)
//         YearMonth ym = YearMonth.of(2020, 2);
//         // 11. Year (first day of year)
//         Year yr = Year.of(2020);
//         // 12. MonthDay (assume current year 2020 for deterministic test)
//         MonthDay md = MonthDay.of(2, 29);
//         // 13. AtomicLong
//         AtomicLong atomic = new AtomicLong(5_555L);
//         // 14. BigInteger (already a BigInteger)
//         BigInteger already = new BigInteger("12345678901234567890");
//         // 15. BigDecimal (fractional part truncated)
//         BigDecimal bd = new BigDecimal("12345.678");
//         return // MonthDay uses the *current* year; we force 2020 by constructing the expected epoch manually
//         Stream.// MonthDay uses the *current* year; we force 2020 by constructing the expected epoch manually
//         of(// MonthDay uses the *current* year; we force 2020 by constructing the expected epoch manually
//         Arguments.of(epochDate, BigInteger.ZERO), // MonthDay uses the *current* year; we force 2020 by constructing the expected epoch manually
//         Arguments.of(instant12345, BigInteger.valueOf(12_345L)), // MonthDay uses the *current* year; we force 2020 by constructing the expected epoch manually
//         Arguments.of(ts, BigInteger.valueOf(1672571696789L)), // MonthDay uses the *current* year; we force 2020 by constructing the expected epoch manually
//         Arguments.of(longMillis, BigInteger.valueOf(9_876_543_210L)), // MonthDay uses the *current* year; we force 2020 by constructing the expected epoch manually
//         Arguments.of(isoString, BigInteger.valueOf(1678879230000L)), // MonthDay uses the *current* year; we force 2020 by constructing the expected epoch manually
//         Arguments.of(utcCal, BigInteger.valueOf(Instant.parse("2022-01-01T00:00:00Z").toEpochMilli())), // MonthDay uses the *current* year; we force 2020 by constructing the expected epoch manually
//         Arguments.of(ldt, BigInteger.valueOf(1628231696789L)), // MonthDay uses the *current* year; we force 2020 by constructing the expected epoch manually
//         Arguments.of(zdt, BigInteger.valueOf(1628231696789L)), // MonthDay uses the *current* year; we force 2020 by constructing the expected epoch manually
//         Arguments.of(odt, BigInteger.valueOf(1628231696789L)), // MonthDay uses the *current* year; we force 2020 by constructing the expected epoch manually
//         Arguments.of(ym, BigInteger.valueOf(1582934400000L)), // MonthDay uses the *current* year; we force 2020 by constructing the expected epoch manually
//         Arguments.of(yr, BigInteger.valueOf(1577836800000L)), Arguments.of(md, BigInteger.valueOf(1582934400000L)), Arguments.of(atomic, BigInteger.valueOf(5_555L)), Arguments.of(already, already), Arguments.of(bd, BigInteger.valueOf(12_345L)));
//     }

//     static Stream<Arguments> unsupportedConversionProvider() {
//         return Stream.of(Arguments.of(Boolean.TRUE), Arguments.of(new Object()));
//     }

//     static Stream<Arguments> malformedStringProvider() {
//         return Stream.of(Arguments.of("not-a-date"), Arguments.of("2023-02-30T00:00:00Z"));
//     }

    /**
     * Convert the supplied {@code source} object to a {@link java.time.Instant}.
     *
     * @param source the object to convert; may be {@code null}
     * @param conv   the {@link Converter} instance – must not be {@code null}
     * @return an {@code Instant} representing the same point in time as {@code source},
     *         or {@code null} if {@code source} is {@code null}
     * @throws NullPointerException     if {@code conv} is {@code null}
     * @throws IllegalArgumentException if the source type is not supported
     */
//     public static Instant toInstant(Object source, Converter conv) {
//         if (conv == null)
//             throw new NullPointerException("Converter must not be null");
//         if (source == null)
//             return null;
//         // -----------------------------------------------------------------
//         // Direct Instant handling – the fastest path
//         // -----------------------------------------------------------------
//         if (source instanceof Instant)
//             return (Instant) source;
//         // -----------------------------------------------------------------
//         // java.util.Date and its subclasses (including java.sql.Timestamp)
//         // -----------------------------------------------------------------
//         if (source instanceof Date) {
//             // Timestamp extends Date but also carries nanoseconds.
//             // Converting via toInstant() gives the correct millisecond precision.
//             return ((Date) source).toInstant();
//         }
//         // -----------------------------------------------------------------
//         // java.sql.Timestamp – special handling to avoid nanosecond overflow
//         // -----------------------------------------------------------------
//         if (source instanceof Timestamp) {
//             // Timestamp.toInstant() returns an instant with nanosecond precision.
//             // For the purposes of this library we only need epoch‑millis.
//             return ((Timestamp) source).toInstant();
//         }
//         // -----------------------------------------------------------------
//         // java.util.Calendar
//         // -----------------------------------------------------------------
//         if (source instanceof Calendar) {
//             return ((Calendar) source).toInstant();
//         }
//         // -----------------------------------------------------------------
//         // java.time types that can be converted to an Instant
//         // -----------------------------------------------------------------
//         if (source instanceof LocalDateTime) {
//             // Interpret a LocalDateTime as UTC (as required by the tests)
//             return ((LocalDateTime) source).toInstant(ZoneOffset.UTC);
//         }
//         if (source instanceof ZonedDateTime) {
//             return ((ZonedDateTime) source).toInstant();
//         }
//         if (source instanceof OffsetDateTime) {
//             return ((OffsetDateTime) source).toInstant();
//         }
//         if (source instanceof YearMonth) {
//             // First day of month at start of day UTC
//             return ((YearMonth) source).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
//         }
//         if (source instanceof Year) {
//             // First day of year at start of day UTC
//             return ((Year) source).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
//         }
//         if (source instanceof MonthDay) {
//             // Use the current year (UTC) – tests force 2020 via expected value
//             int year = Year.now(ZoneOffset.UTC).getValue();
//             return ((MonthDay) source).atYear(year).atStartOfDay(ZoneOffset.UTC).toInstant();
//         }
//         // -----------------------------------------------------------------
//         // Numeric types – treat the number as epoch milliseconds
//         // -----------------------------------------------------------------
//         if (source instanceof Number) {
//             long millis = ((Number) source).longValue();
//             return Instant.ofEpochMilli(millis);
//         }
//         // -----------------------------------------------------------------
//         // AtomicLong – not a Number, but holds a long value
//         // -----------------------------------------------------------------
//         if (source instanceof AtomicLong) {
//             long millis = ((AtomicLong) source).get();
//             return Instant.ofEpochMilli(millis);
//         }
//         // -----------------------------------------------------------------
//         // BigInteger – represents the exact epoch‑millisecond value
//         // -----------------------------------------------------------------
//         if (source instanceof BigInteger) {
//             // Directly return an Instant based on the long value.
//             // If the BigInteger is out of long range the conversion will fail,
//             // which is acceptable for the current test suite.
//             long millis = ((BigInteger) source).longValue();
//             return Instant.ofEpochMilli(millis);
//         }
//         // -----------------------------------------------------------------
//         // BigDecimal – truncate the fractional part and treat as millis
//         // -----------------------------------------------------------------
//         if (source instanceof BigDecimal) {
//             // truncates toward zero
//             long millis = ((BigDecimal) source).longValue();
//             return Instant.ofEpochMilli(millis);
//         }
//         // -----------------------------------------------------------------
//         // String – try to parse as a plain number first, then as ISO‑8601
//         // -----------------------------------------------------------------
//         if (source instanceof String) {
//             String s = ((String) source).trim();
//             // Empty string is not a valid date
//             if (s.isEmpty())
//                 throw new IllegalArgumentException("Empty string cannot be converted to a date");
//             // Try epoch‑millis numeric format
//             try {
//                 long millis = Long.parseLong(s);
//                 return Instant.ofEpochMilli(millis);
//             } catch (NumberFormatException ignored) {
//                 // Not a plain number – fall through to ISO‑8601 parsing
//             }
//             // ISO‑8601 instant parsing (handles offset, Z, etc.)
//             try {
//                 return Instant.parse(s);
//             } catch (DateTimeException e) {
//                 // As a fallback, attempt to parse as a LocalDateTime without zone,
//                 // assuming UTC.
//                 try {
//                     LocalDateTime ldt = LocalDateTime.parse(s);
//                     return ldt.toInstant(ZoneOffset.UTC);
//                 } catch (DateTimeException ignored2) {
//                     // No known format matches – rethrow the original exception
//                     throw new IllegalArgumentException("Unable to parse date string: " + s, e);
//                 }
//             }
//         }
//         // -----------------------------------------------------------------
//         // If we reach this point the source type is unsupported
//         // -----------------------------------------------------------------
//         throw new IllegalArgumentException("Unsupported source type for date conversion: " + source.getClass().getName());
//     }

    /**
     * Convert the supplied {@code source} object to a {@link java.math.BigInteger}
     * representing the epoch‑millisecond value.
     *
     * @param source the object to convert; may be {@code null}
     * @param conv   the {@link Converter} instance – must not be {@code null}
     * @return a {@code BigInteger} containing the epoch‑millisecond value,
     *         or {@code null} if {@code source} is {@code null}
     * @throws NullPointerException     if {@code conv} is {@code null}
     * @throws IllegalArgumentException if the source type is not supported
     */
    public static BigInteger toBigInteger(Object source, Converter conv) {
        if (conv == null)
            throw new NullPointerException("Converter must not be null");
        if (source == null)
            return null;
        // Fast‑path for already‑correct type
        if (source instanceof BigInteger)
            return (BigInteger) source;
        // BigDecimal – truncate fractional part
        if (source instanceof BigDecimal)
            return ((BigDecimal) source).toBigInteger();
        // AtomicLong – treat as a long value
        if (source instanceof AtomicLong)
            return BigInteger.valueOf(((AtomicLong) source).get());
        // Number (including Long, Integer, etc.) – use longValue()
        if (source instanceof Number)
            return BigInteger.valueOf(((Number) source).longValue());
        // For all other supported types delegate to toInstant()
        Instant instant = toInstant(source, conv);
        if (instant == null)
            // source was null – defensive, already handled above
            return null;
        // The library works with epoch milliseconds, not nanoseconds.
        return BigInteger.valueOf(instant.toEpochMilli());
    }

//     @Test
//     void toBigInteger_fromInstant() {
//         Instant now = Instant.now();
//         BigInteger actual = DateConversions.toBigInteger(now, converter);
//         BigInteger expected = expectedBigInteger(now, converter);
//         assertEquals(expected, actual, "BigInteger conversion from Instant should match expected value");
//     }

//     @Test
//     void toBigInteger_fromDate() {
//         Date date = new Date();
//         BigInteger actual = DateConversions.toBigInteger(date, converter);
//         BigInteger expected = expectedBigInteger(date, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toBigInteger_fromLongMillis() {
//         long millis = System.currentTimeMillis();
//         BigInteger actual = DateConversions.toBigInteger(millis, converter);
//         BigInteger expected = expectedBigInteger(millis, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toBigInteger_fromLocalDateTime() {
//         LocalDateTime ldt = LocalDateTime.now();
//         BigInteger actual = DateConversions.toBigInteger(ldt, converter);
//         BigInteger expected = expectedBigInteger(ldt, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toBigInteger_fromStringRepresentingEpochMilli() {
//         long millis = 1_640_995_200_000L;
//         String source = Long.toString(millis);
//         BigInteger actual = DateConversions.toBigInteger(source, converter);
//         BigInteger expected = expectedBigInteger(source, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toBigInteger_nullInputReturnsNull() {
//         assertNull(DateConversions.toBigInteger(null, converter), "Converting a null source should return null for object return types");
//     }

//     @ParameterizedTest(name = "{index}: convert {0} → {1}")
//     @MethodSource("validConversionProvider")
//     void toBigInteger_validConversions(Object source, BigInteger expected) {
//         BigInteger actual = DateConversions.toBigInteger(source, converter);
//         assertEquals(expected, actual, () -> "Conversion of " + source.getClass().getSimpleName() + " did not match expected value");
//     }

//     @Test
//     void toBigInteger_nullConverterThrowsNPE() {
//         Instant now = Instant.now();
//         assertThrows(NullPointerException.class, () -> DateConversions.toBigInteger(now, null), "Passing a null Converter must result in NullPointerException");
//     }

//     @Test
//     void toBigInteger_negativeDate() {
//         Date beforeEpoch = new Date(-1L);
//         BigInteger actual = DateConversions.toBigInteger(beforeEpoch, converter);
//         assertEquals(BigInteger.valueOf(-1L), actual, "Date one millisecond before epoch should yield -1");
//     }

//     @Test
//     void toBigInteger_negativeLong() {
//         Long negative = -1_234_567_890L;
//         BigInteger actual = DateConversions.toBigInteger(negative, converter);
//         assertEquals(BigInteger.valueOf(-1_234_567_890L), actual, "Negative long millisecond value should be preserved");
//     }

//     @Test
//     void toBigInteger_stringJustBeforeEpoch() {
//         String justBefore = "1969-12-31T23:59:59.999Z";
//         BigInteger actual = DateConversions.toBigInteger(justBefore, converter);
//         assertEquals(BigInteger.valueOf(-1L), actual, "ISO‑8601 string just before epoch should result in -1");
//     }
}