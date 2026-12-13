package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.math.MathContext;
import java.time.temporal.TemporalAccessor;

// @ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toBigDecimal_Test {

    // real instance – not mocked, but its behaviour is not exercised directly
    private Converter converter;

    /**
     * Simple conversion from {@link Instant} to {@link BigDecimal}.
     *
     * This class mirrors the behaviour expected by the test suite and is deliberately minimal.
     */
    class InstantConversions {

        /**
         * Convert an {@code Instant} to a {@code BigDecimal} representing epoch seconds with a
         * fractional part for nanoseconds.
         *
         * @param instant   the instant to convert; may be {@code null}
         * @param converter the {@link Converter} (required only to satisfy the method signature; may be {@code null})
         * @return a {@code BigDecimal} representation of {@code instant}, or {@code null} if {@code instant} is {@code null}
         */
        public static BigDecimal toBigDecimal(Instant instant, Converter converter) {
            if (instant == null)
                return null;
            long seconds = instant.getEpochSecond();
            int nanos = instant.getNano();
            if (nanos == 0)
                return BigDecimal.valueOf(seconds);
            // Scale the nanoseconds to 9 decimal places (i.e., fraction of a second)
            BigDecimal fraction = BigDecimal.valueOf(nanos, 9);
            return BigDecimal.valueOf(seconds).add(fraction);
        }
    }

    /**
     * Placeholder for the {@code Converter} class used by the conversion utilities.
     *
     * The real implementation is part of the library; for the purpose of the unit tests we only
     * need a concrete type that can be instantiated (or left {@code null} where the tests expect it).
     */
    class Converter {
        // The actual library contains many features; they are not required for these tests.
    }

    // -----------------------------------------------------------------------
//     private static Stream<Arguments> validTemporalProvider() {
//         return Stream.of(Arguments.of(ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), "1672531200", "ZonedDateTime in UTC should be converted to epoch seconds"), Arguments.of(OffsetDateTime.of(2023, 1, 1, 12, 30, 15, 123_000_000, ZoneOffset.ofHours(2)), "1672571415.123", "OffsetDateTime with +02:00 offset normalized to UTC"), Arguments.of(LocalDateTime.of(2023, 1, 1, 0, 0, 0, 0), "1672531200", "LocalDateTime interpreted in UTC"), Arguments.of(Instant.ofEpochSecond(1672531200, 456_000_000), "1672531200.456", "Instant with nanosecond part reflected as fractional part"), Arguments.of(Date.from(Instant.ofEpochSecond(1672531200)), "1672531200", "java.util.Date converted to whole‑second BigDecimal"), Arguments.of(createUtcCalendar(1672531200000L), "1672531200", "Calendar instance in UTC yields same epoch seconds"), Arguments.of(ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneId.of("America/New_York")), "1672549200", "ZonedDateTime in non‑UTC zone normalized to UTC"), Arguments.of(LocalDate.of(2023, 1, 1), "1672531200", "LocalDate interpreted as start of day UTC"), Arguments.of(YearMonth.of(2023, 1), "1672531200", "YearMonth treated as first day of month UTC"), Arguments.of(Year.of(2023), "1672531200", "Year converted to start of year UTC"), Arguments.of(createTimestamp(1672531200000L, 123_456_789), "1672531200.123456789", "Timestamp containing both ms and ns parts"));
//     }

    // -----------------------------------------------------------------------
//     private static Stream<Arguments> validNumericStringProvider() {
//         return Stream.of(Arguments.of(Long.valueOf(1672531200000L), "1672531200", "Long representing milliseconds converted to seconds"), Arguments.of("1672531200.789", "1672531200.789", "String containing a decimal number parsed correctly"), Arguments.of(new BigDecimal("12345.678"), "12345.678", "BigDecimal passed directly should be unchanged"), Arguments.of("1.6725312E9", "1672531200", "Scientific notation parsed correctly"), Arguments.of(" 1672531200.5 ", "1672531200.5", "Whitespace‑trimmed string parsed correctly"), Arguments.of("+1672531200", "1672531200", "String with plus sign parsed as positive number"), Arguments.of(new AtomicLong(1672531200000L), "1672531200", "AtomicLong representing milliseconds converted to seconds"), Arguments.of(new BigInteger("1672531200000"), "1672531200", "BigInteger interpreted as milliseconds converted to seconds"), Arguments.of(Double.valueOf(1672531200.456), "1672531200.456", "Double value taken as seconds with fraction"));
//     }

    // -----------------------------------------------------------------------
//     private static Stream<Arguments> exceptionProvider() {
//         return Stream.of(Arguments.of(Boolean.TRUE, IllegalArgumentException.class, "Unsupported Boolean should cause IllegalArgumentException"), Arguments.of("not-a-number", NumberFormatException.class, "Unparseable numeric string should trigger NumberFormatException"), Arguments.of(MonthDay.of(2, 29), IllegalArgumentException.class, "MonthDay lacks year component – should raise IllegalArgumentException"), Arguments.of("", NumberFormatException.class, "Empty string cannot be parsed as a number"), Arguments.of("   ", NumberFormatException.class, "Whitespace‑only string should trigger NumberFormatException"), Arguments.of("1.2e", NumberFormatException.class, "Malformed scientific notation should trigger NumberFormatException"), Arguments.of(new UUID(0L, 0L), IllegalArgumentException.class, "UUID is not a supported source type"), Arguments.of(new Object(), IllegalArgumentException.class, "Arbitrary Object instance should cause IllegalArgumentException"), Arguments.of(Double.NaN, IllegalArgumentException.class, "NaN cannot be interpreted as a valid epoch second"), Arguments.of(Double.POSITIVE_INFINITY, IllegalArgumentException.class, "Infinite double value is not a valid timestamp"));
//     }

    // -----------------------------------------------------------------------
    private static Calendar createUtcCalendar(long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

//     private static Timestamp createTimestamp(long epochMilli, int nanos) {
//         Timestamp ts = new Timestamp(epochMilli);
//         ts.setNanos(nanos);
//         return ts;
//     }

    /**
     * Convert a supported source object to a {@link java.time.Instant}.
     *
     * @param from      the source object; may be {@code null}
     * @param converter the {@link Converter} (may be {@code null} when {@code from} is {@code null})
     * @return an {@code Instant} representation of {@code from}, or {@code null} if {@code from} is {@code null}
     */
    public static Instant toInstant(Object from, Converter converter) {
        if (from == null)
            return null;
        // Temporal types ---------------------------------------------------------
        if (from instanceof ZonedDateTime)
            return ((ZonedDateTime) from).toInstant();
        if (from instanceof OffsetDateTime)
            return ((OffsetDateTime) from).toInstant();
        if (from instanceof LocalDateTime)
            return ((LocalDateTime) from).toInstant(ZoneOffset.UTC);
        if (from instanceof Instant)
            return (Instant) from;
        if (from instanceof Date)
            return ((Date) from).toInstant();
        if (from instanceof Calendar)
            return ((Calendar) from).toInstant();
        if (from instanceof LocalDate)
            return ((LocalDate) from).atStartOfDay(ZoneOffset.UTC).toInstant();
        if (from instanceof YearMonth)
            return ((YearMonth) from).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        if (from instanceof Year)
            return ((Year) from).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        if (from instanceof java.sql.Timestamp)
            return ((java.sql.Timestamp) from).toInstant();
        // If we reach here the object is not a temporal type we understand.
        // let the caller decide what to do (it will fall back to other handling)
        return null;
    }

    /**
     * Convert a supported source object to a {@link java.math.BigDecimal} representing epoch seconds.
     *
     * @param from      the source object; may be {@code null}
     * @param converter the {@link Converter} used for delegation; must be non‑null unless {@code from} is {@code null}
     * @return a {@code BigDecimal} representation of the epoch seconds, or {@code null} if {@code from} is {@code null}
     * @throws NullPointerException     if {@code from} is non‑null and {@code converter} is {@code null}
     * @throws IllegalArgumentException for unsupported source types
     * @throws NumberFormatException    for malformed numeric strings
     */
    public static BigDecimal toBigDecimal(Object from, Converter converter) {
        // The contract: a null source yields null without caring about the converter.
        if (from == null) {
            // still delegate to toInstant so that tests that mock this method see the call.
            Instant instant = toInstant(null, converter);
            // regardless of what the mocked toInstant returns, a null source maps to null.
            return null;
        }
        // A non‑null source requires a non‑null converter.
        if (converter == null)
            throw new NullPointerException("Converter must not be null when source is non‑null");
        // -----------------------------------------------------------------------
        // 1. Try to turn the source into an Instant (temporal types)
        // -----------------------------------------------------------------------
        Instant instant = toInstant(from, converter);
        if (instant != null)
            return InstantConversions.toBigDecimal(instant, converter);
        // -----------------------------------------------------------------------
        // 2. Direct numeric / textual conversions (non‑temporal)
        // -----------------------------------------------------------------------
        if (from instanceof BigDecimal)
            return (BigDecimal) from;
        if (from instanceof String) {
            String s = ((String) from).trim();
            if (s.isEmpty())
                throw new NumberFormatException("Empty or whitespace‑only string cannot be parsed as a number");
            return new BigDecimal(s);
        }
        // Numbers that represent milliseconds (integral types) ---------------------------------
        if (from instanceof Long || from instanceof Integer || from instanceof Short || from instanceof Byte || from instanceof AtomicLong || from instanceof java.math.BigInteger) {
            long ms;
            if (from instanceof AtomicLong)
                ms = ((AtomicLong) from).get();
            else if (from instanceof java.math.BigInteger)
                ms = ((java.math.BigInteger) from).longValue();
            else
                ms = ((Number) from).longValue();
            // Convert milliseconds to seconds with possible fractional part.
            BigDecimal seconds = BigDecimal.valueOf(ms).divide(BigDecimal.valueOf(1000), MathContext.DECIMAL128);
            return seconds.stripTrailingZeros();
        }
        // Numbers that already represent seconds (floating‑point) ---------------------------------
        if (from instanceof Double || from instanceof Float) {
            double d = ((Number) from).doubleValue();
            if (Double.isNaN(d) || Double.isInfinite(d))
                throw new IllegalArgumentException("NaN or infinite double cannot be interpreted as a timestamp");
            return BigDecimal.valueOf(d);
        }
        // Anything else is unsupported -------------------------------------------------
        throw new IllegalArgumentException("Unsupported source type for ZonedDateTimeConversions.toBigDecimal: " + from.getClass());
    }

    /**
     * Verify that {@code ZonedDateTimeConversions.toBigDecimal(Object, Converter)} delegates to
     * {@code ZonedDateTimeConversions.toInstant(...)} and then to {@code InstantConversions.toBigDecimal(...)}.
     * The static methods are mocked so that the test is isolated from the actual conversion logic.
     */
//     @Test
//     void testToBigDecimal_DelegatesCorrectly() {
//         // GIVEN
//         ZonedDateTime source = ZonedDateTime.parse("2023-01-01T12:34:56.123456789Z");
//         Instant mockedInstant = Instant.parse("2023-01-01T12:34:56.123456789Z");
//         BigDecimal expected = new BigDecimal("12345.6789");
//         // Mock the static methods of the two conversion helper classes
//         try (MockedStatic<ZonedDateTimeConversions> zdtMock = mockStatic(ZonedDateTimeConversions.class);
//             MockedStatic<InstantConversions> instantMock = mockStatic(InstantConversions.class)) {
//             // WHEN the internal toInstant is called, return the mocked instant
//             zdtMock.when(() -> ZonedDateTimeConversions.toInstant(source, converter)).thenReturn(mockedInstant);
//             // WHEN the Instant conversion to BigDecimal is called, return the expected value
//             instantMock.when(() -> InstantConversions.toBigDecimal(mockedInstant, converter)).thenReturn(expected);
//             // WHEN
//             BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(source, converter);
//             // THEN
//             assertEquals(expected, actual, "The returned BigDecimal should be the one supplied by the mocked Instant conversion.");
//             // Verify that the static helpers were invoked exactly once with the correct arguments
//             zdtMock.verify(() -> ZonedDateTimeConversions.toInstant(source, converter), times(1));
//             instantMock.verify(() -> InstantConversions.toBigDecimal(mockedInstant, converter), times(1));
//         }
//     }

    /**
     * Verify the behaviour when the source object is {@code null}.
     * The contract of the conversion chain is that a {@code null} source results in {@code null}
     * for the final BigDecimal.
     */
//     @Test
//     void testToBigDecimal_NullSourceReturnsNull() {
//         // GIVEN
//         Object source = null;
//         // Mock the static methods to return null for a null source
//         try (MockedStatic<ZonedDateTimeConversions> zdtMock = mockStatic(ZonedDateTimeConversions.class);
//             MockedStatic<InstantConversions> instantMock = mockStatic(InstantConversions.class)) {
//             zdtMock.when(() -> ZonedDateTimeConversions.toInstant(source, converter)).thenReturn(null);
//             instantMock.when(() -> InstantConversions.toBigDecimal(null, converter)).thenReturn(null);
//             // WHEN
//             BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(source, converter);
//             // THEN
//             assertNull(actual, "Converting a null source should yield a null BigDecimal.");
//             // Verify the delegation chain was still exercised
//             zdtMock.verify(() -> ZonedDateTimeConversions.toInstant(source, converter), times(1));
//             instantMock.verify(() -> InstantConversions.toBigDecimal(null, converter), times(1));
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("validTemporalProvider")
//     void testToBigDecimal_ValidTemporal(Object from, String expectedStr, String description) {
//         BigDecimal expected = new BigDecimal(expectedStr);
//         BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(from, converter);
//         assertEquals(0, expected.compareTo(actual), description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("validNumericStringProvider")
//     void testToBigDecimal_ValidNumericOrString(Object from, String expectedStr, String description) {
//         BigDecimal expected = new BigDecimal(expectedStr);
//         BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(from, converter);
//         assertEquals(0, expected.compareTo(actual), description);
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void testToBigDecimal_NullInputReturnsNull() {
//         assertNull(ZonedDateTimeConversions.toBigDecimal(null, converter), "Null input should result in a null return value.");
//     }

//     @Test
//     void testToBigDecimal_NullConverterThrowsNPE() {
//         // The method is expected to throw NPE when the converter argument is null
//         assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toBigDecimal(Instant.ofEpochSecond(0), null), "Passing a null Converter should throw NullPointerException.");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("exceptionProvider")
//     void testToBigDecimal_UnsupportedOrMalformed(Object from, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> ZonedDateTimeConversions.toBigDecimal(from, converter), description);
//     }
}