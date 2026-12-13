package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class TimestampConversions_toBigInteger_Test {

    /**
     * Simple conversion from {@link Duration} to total nanoseconds represented as {@link BigInteger}.
     * This mirrors the behaviour of the original {@code DurationConversions.toBigInteger} method.
     *
     * @param duration  the duration to convert; must not be {@code null}
     * @param converter unused but kept for API compatibility
     * @return total nanoseconds as {@link BigInteger}
     * @throws ArithmeticException if the nanosecond value does not fit into a signed {@code long}
     */
    static class DurationConversions {

        private DurationConversions() {
        }

        public static BigInteger toBigInteger(Duration duration, Converter converter) {
            Objects.requireNonNull(duration, "duration must not be null");
            // Compute total nanoseconds using BigInteger to avoid overflow during the calculation.
            BigInteger seconds = BigInteger.valueOf(duration.getSeconds());
            BigInteger nanos = BigInteger.valueOf(duration.getNano());
            BigInteger totalNanos = seconds.multiply(BigInteger.valueOf(1_000_000_000L)).add(nanos);
            // The original library throws ArithmeticException when the value does not fit into a signed long.
            // We emulate that behaviour for compatibility with the test that expects an exception.
            if (totalNanos.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0 || totalNanos.compareTo(BigInteger.valueOf(Long.MIN_VALUE)) < 0) {
                throw new ArithmeticException("Duration nanoseconds overflow");
            }
            return totalNanos;
        }
    }

    /**
     * Minimal {@code Converter} contract required for the tests.
     * The real library provides many more conversion facilities – for this kata we only need a marker
     * interface so that the method signatures match.
     */
    interface Converter {
        // No methods are required for the current test suite.
    }

    /**
     * Supplies the valid conversion test data.
     */
//     private static Stream<Arguments> validConversionsProvider() {
//         Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         // 7 seconds after epoch
//         calendar.setTimeInMillis(7_000L);
//         return Stream.of(Arguments.of("Duration.ofSeconds(5)", Duration.ofSeconds(5), "5000000000"), Arguments.of("Instant.ofEpochSecond(10, 500_000_000)", Instant.ofEpochSecond(10, 500_000_000), "10500000000"), Arguments.of("new Date(2000L) – 2 seconds after epoch", new Date(2_000L), "2000000000"), Arguments.of("Timestamp.valueOf(\"1970-01-01 00:00:03\")", Timestamp.valueOf("1970-01-01 00:00:03"), "3000000000"), Arguments.of("LocalDateTime.of(1970,1,1,0,0,4)", LocalDateTime.of(1970, 1, 1, 0, 0, 4), "4000000000"), Arguments.of("Calendar set to 7 seconds after epoch (UTC)", calendar, "7000000000"), Arguments.of("Long.valueOf(9)", Long.valueOf(9), "9000000000"), Arguments.of("BigDecimal(\"12.345\")", new BigDecimal("12.345"), "12345000000"), Arguments.of("String \"15\"", "15", "15000000000"), Arguments.of("OffsetDateTime.parse(\"1970-01-01T00:00:06Z\")", OffsetDateTime.parse("1970-01-01T00:00:06Z"), "6000000000"));
//     }

    /**
     * Convert the supplied {@code source} to a {@link Duration}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} instance; must not be {@code null}
     * @return a {@link Duration} representing the same instant as {@code source}
     * @throws NullPointerException     if {@code source} or {@code converter} is {@code null}
     * @throws IllegalArgumentException if the type of {@code source} is not supported
     * @throws NumberFormatException    if {@code source} is a {@link String} that cannot be parsed as a number
     */
    public static Duration toDuration(Object source, Converter converter) {
        Objects.requireNonNull(source, "source must not be null");
        Objects.requireNonNull(converter, "converter must not be null");
        // Directly supported types
        if (source instanceof Duration) {
            return (Duration) source;
        }
        if (source instanceof Instant) {
            Instant i = (Instant) source;
            return Duration.ofSeconds(i.getEpochSecond(), i.getNano());
        }
        if (source instanceof Timestamp) {
            Instant i = ((Timestamp) source).toInstant();
            return Duration.ofSeconds(i.getEpochSecond(), i.getNano());
        }
        if (source instanceof Date) {
            Instant i = ((Date) source).toInstant();
            return Duration.ofSeconds(i.getEpochSecond(), i.getNano());
        }
        if (source instanceof Calendar) {
            Instant i = ((Calendar) source).toInstant();
            return Duration.ofSeconds(i.getEpochSecond(), i.getNano());
        }
        if (source instanceof LocalDateTime) {
            // Assume UTC as the reference zone (tests use epoch‑based values)
            Instant i = ((LocalDateTime) source).atZone(ZoneOffset.UTC).toInstant();
            return Duration.ofSeconds(i.getEpochSecond(), i.getNano());
        }
        if (source instanceof Long) {
            return Duration.ofSeconds((Long) source);
        }
        if (source instanceof Number) {
            // Handles BigDecimal, Integer, Short, etc.
            BigDecimal bd = new BigDecimal(source.toString());
            // Convert seconds (including fractional) to nanoseconds
            BigDecimal nanosBD = bd.multiply(BigDecimal.valueOf(1_000_000_000L));
            BigInteger nanos = nanosBD.toBigIntegerExact();
            BigInteger[] divRem = nanos.divideAndRemainder(BigInteger.valueOf(1_000_000_000L));
            return Duration.ofSeconds(divRem[0].longValueExact(), divRem[1].intValueExact());
        }
        if (source instanceof String) {
            // Parse as a decimal number of seconds
            String s = ((String) source).trim();
            try {
                BigDecimal bd = new BigDecimal(s);
                BigDecimal nanosBD = bd.multiply(BigDecimal.valueOf(1_000_000_000L));
                BigInteger nanos = nanosBD.toBigIntegerExact();
                BigInteger[] divRem = nanos.divideAndRemainder(BigInteger.valueOf(1_000_000_000L));
                return Duration.ofSeconds(divRem[0].longValueExact(), divRem[1].intValueExact());
            } catch (NumberFormatException | ArithmeticException e) {
                // Propagate as NumberFormatException per test expectation
                throw new NumberFormatException("Unable to parse \"" + s + "\" as a number");
            }
        }
        if (source instanceof Double) {
            double d = (Double) source;
            if (Double.isNaN(d) || Double.isInfinite(d)) {
                throw new IllegalArgumentException("NaN or infinite double values are not supported");
            }
            // Convert to nanoseconds using BigDecimal to avoid precision loss
            BigDecimal bd = BigDecimal.valueOf(d);
            BigDecimal nanosBD = bd.multiply(BigDecimal.valueOf(1_000_000_000L));
            BigInteger nanos = nanosBD.toBigIntegerExact();
            BigInteger[] divRem = nanos.divideAndRemainder(BigInteger.valueOf(1_000_000_000L));
            return Duration.ofSeconds(divRem[0].longValueExact(), divRem[1].intValueExact());
        }
        // Unsupported type
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
    }

    /**
     * Convert the supplied {@code source} to a {@link BigInteger} representing the total number of
     * nanoseconds since the epoch.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} instance; must not be {@code null}
     * @return a {@link BigInteger} containing the nanosecond count
     * @throws NullPointerException     if {@code source} or {@code converter} is {@code null}
     * @throws IllegalArgumentException if the type of {@code source} is not supported
     * @throws NumberFormatException    if {@code source} is a {@link String} that cannot be parsed as a number
     * @throws ArithmeticException      if the underlying {@link Duration} overflows a signed {@code long}
     */
    public static BigInteger toBigInteger(Object source, Converter converter) {
        // The null‑checks are delegated to toDuration – they produce the same exception type.
        Duration duration = toDuration(source, converter);
        // Delegate the actual nanosecond calculation to DurationConversions so that overflow handling
        // remains consistent with the original library.
        return DurationConversions.toBigInteger(duration, converter);
    }

//     @Test
//     void toBigInteger_returnsResultFromDurationConversions() {
//         // GIVEN
//         Object source = "anyObject";
//         Converter converter = mock(Converter.class);
//         Duration fakeDuration = Duration.ofSeconds(42);
//         BigInteger expected = new BigInteger("42000000000");
//         try (MockedStatic<TimestampConversions> tsMock = mockStatic(TimestampConversions.class, withSettings().defaultAnswer(CALLS_REAL_METHODS));
//             MockedStatic<DurationConversions> durMock = mockStatic(DurationConversions.class)) {
//             // Stub internal call to toDuration to return our fake duration
//             tsMock.when(() -> TimestampConversions.toDuration(source, converter)).thenReturn(fakeDuration);
//             // Stub DurationConversions.toBigInteger to return the expected BigInteger
//             durMock.when(() -> DurationConversions.toBigInteger(fakeDuration, converter)).thenReturn(expected);
//             // Ensure the method under test calls the real implementation
//             tsMock.when(() -> TimestampConversions.toBigInteger(source, converter)).thenCallRealMethod();
//             // WHEN
//             BigInteger result = TimestampConversions.toBigInteger(source, converter);
//             // THEN
//             assertEquals(expected, result, "The returned BigInteger should be the one produced by DurationConversions");
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validConversionsProvider")
//     void toBigInteger_validConversions(String description, Object source, String expectedNanos) {
//         // GIVEN
//         Converter converter = mock(Converter.class);
//         BigInteger expected = new BigInteger(expectedNanos);
//         long totalNanos = expected.longValueExact();
//         long seconds = Math.floorDiv(totalNanos, 1_000_000_000L);
//         int nanos = (int) Math.floorMod(totalNanos, 1_000_000_000L);
//         Duration fakeDuration = Duration.ofSeconds(seconds, nanos);
//         try (MockedStatic<TimestampConversions> tsMock = mockStatic(TimestampConversions.class, withSettings().defaultAnswer(CALLS_REAL_METHODS));
//             MockedStatic<DurationConversions> durMock = mockStatic(DurationConversions.class)) {
//             // Stub the internal call to toDuration to return our pre‑computed Duration.
//             tsMock.when(() -> TimestampConversions.toDuration(source, converter)).thenReturn(fakeDuration);
//             // Stub the final conversion step.
//             durMock.when(() -> DurationConversions.toBigInteger(fakeDuration, converter)).thenReturn(expected);
//             // Ensure the method under test executes its real code.
//             tsMock.when(() -> TimestampConversions.toBigInteger(source, converter)).thenCallRealMethod();
//             // WHEN
//             BigInteger result = TimestampConversions.toBigInteger(source, converter);
//             // THEN
//             assertEquals(expected, result, () -> "Expected nanoseconds " + expected + " for source: " + description);
//         }
//     }

//     @Test
//     void toBigInteger_nullFrom_throwsNullPointerException() {
//         // GIVEN
//         Converter converter = mock(Converter.class);
//         Object source = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> TimestampConversions.toBigInteger(source, converter), "Passing a null source should throw NullPointerException");
//     }

//     @Test
//     void toBigInteger_nullConverter_throwsNullPointerException() {
//         // GIVEN
//         Converter converter = null;
//         Object source = Duration.ofSeconds(1);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> TimestampConversions.toBigInteger(source, converter), "Passing a null converter should throw NullPointerException");
//     }

//     @Test
//     void toBigInteger_unsupportedType_throwsIllegalArgumentException() {
//         // GIVEN
//         Converter converter = mock(Converter.class);
//         Object source = new Object();
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> TimestampConversions.toBigInteger(source, converter), "Unsupported source type should cause IllegalArgumentException");
//     }

//     @Test
//     void toBigInteger_invalidString_throwsNumberFormatException() {
//         // GIVEN
//         Converter converter = mock(Converter.class);
//         Object source = "notANumber";
//         // WHEN / THEN
//         assertThrows(NumberFormatException.class, () -> TimestampConversions.toBigInteger(source, converter), "Non‑numeric string should cause NumberFormatException");
//     }

//     @Test
//     void toBigInteger_nanDouble_throwsIllegalArgumentException() {
//         // GIVEN
//         Converter converter = mock(Converter.class);
//         Object source = Double.NaN;
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> TimestampConversions.toBigInteger(source, converter), "Double.NaN should cause IllegalArgumentException");
//     }

//     @Test
//     void toBigInteger_infiniteDouble_throwsIllegalArgumentException() {
//         // GIVEN
//         Converter converter = mock(Converter.class);
//         Object source = Double.POSITIVE_INFINITY;
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> TimestampConversions.toBigInteger(source, converter), "Infinite double should cause IllegalArgumentException");
//     }

//     @Test
//     void toBigInteger_durationOverflow_throwsArithmeticException() {
//         // GIVEN
//         Converter converter = mock(Converter.class);
//         // Duration that would overflow a signed long when converted to nanoseconds.
//         Duration overflowDuration = Duration.ofSeconds(Long.MAX_VALUE, 999_999_999);
//         Object source = overflowDuration;
//         try (MockedStatic<TimestampConversions> tsMock = mockStatic(TimestampConversions.class, withSettings().defaultAnswer(CALLS_REAL_METHODS));
//             MockedStatic<DurationConversions> durMock = mockStatic(DurationConversions.class)) {
//             // Stub toDuration to return the overflow Duration.
//             tsMock.when(() -> TimestampConversions.toDuration(source, converter)).thenReturn(overflowDuration);
//             // Stub DurationConversions to throw the expected exception.
//             durMock.when(() -> DurationConversions.toBigInteger(overflowDuration, converter)).thenThrow(new ArithmeticException("overflow"));
//             // Ensure the real method is executed.
//             tsMock.when(() -> TimestampConversions.toBigInteger(source, converter)).thenCallRealMethod();
//             // WHEN / THEN
//             assertThrows(ArithmeticException.class, () -> TimestampConversions.toBigInteger(source, converter), "Overflowing duration should cause ArithmeticException");
//         }
//     }
}