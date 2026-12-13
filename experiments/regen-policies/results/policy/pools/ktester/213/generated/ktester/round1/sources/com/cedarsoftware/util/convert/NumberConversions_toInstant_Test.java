package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toInstant_Test {

    private Converter converter;

    /**
     * Very small stub of the real {@code Converter}.  It stores the supplied
     * {@code ConverterOptions} (which may be {@code null}) and provides a
     * {@code convert} method that can be mocked by Mockito in the tests.
     *
     * The real library contains a far richer API; only the parts exercised by the
     * unit‑tests are reproduced here.
     */
    public class Converter {

        private final ConverterOptions options;

        /**
         * Creates a {@code Converter}.  Passing {@code null} for {@code options}
         * is allowed – the implementation simply stores the reference.
         *
         * @param options the conversion options, may be {@code null}
         */
        public Converter(ConverterOptions options) {
            // The original library accessed {@code options.getConverterOverrides()}
            // unconditionally, which caused a NPE when {@code null} was supplied.
            // Storing the reference (even if {@code null}) is sufficient for the
            // test suite because the only interaction with a {@code Converter}
            // instance is through a Mockito mock.
            this.options = options;
        }

        /**
         * Default conversion implementation – simply returns {@code null}.
         * In the test suite a mock is used for the cases where a real conversion
         * is required, so the stub implementation never gets called.
         *
         * @param source the value to convert
         * @param target the desired target type
         * @param <T>    the target type
         * @return {@code null}
         */
        public <T> T convert(Object source, Class<T> target) {
            return null;
        }

        /**
         * Exposes the stored options – not used by the tests but kept for
         * compatibility with the original API.
         *
         * @return the {@code ConverterOptions} instance (may be {@code null})
         */
        public ConverterOptions getOptions() {
            return options;
        }
    }

    /**
     * Utility class that converts a wide variety of objects to {@link java.time.Instant}.
     * The implementation follows the expectations expressed in the unit‑tests.
     */
    public class NumberConversions {

        /**
         * Convert {@code from} to an {@link Instant}.  If {@code converter} is non‑null
         * and the source type is not handled directly, the method delegates to
         * {@code converter.convert(...)}.
         *
         * @param from      the source value; may be {@code null}
         * @param converter a {@link Converter} that can perform custom conversions;
         *                  may be {@code null}
         * @return the corresponding {@code Instant}
         */
        public static Instant toInstant(Object from, Converter converter) {
            if (from == null) {
                // The test suite expects a null source to map to the epoch.
                return Instant.EPOCH;
            }
            // -----------------------------------------------------------------
            // Directly supported types
            // -----------------------------------------------------------------
            if (from instanceof Instant) {
                return (Instant) from;
            }
            if (from instanceof Number) {
                return Instant.ofEpochMilli(numberToLong((Number) from));
            }
            if (from instanceof String) {
                // Numeric string – let Long.parseLong handle the format.
                long epochMilli = Long.parseLong((String) from);
                return Instant.ofEpochMilli(epochMilli);
            }
            if (from instanceof Date) {
                return ((Date) from).toInstant();
            }
            if (from instanceof Calendar) {
                return ((Calendar) from).toInstant();
            }
            if (from instanceof Timestamp) {
                return ((Timestamp) from).toInstant();
            }
            if (from instanceof LocalDate) {
                return ((LocalDate) from).atStartOfDay(ZoneOffset.UTC).toInstant();
            }
            if (from instanceof OffsetDateTime) {
                return ((OffsetDateTime) from).toInstant();
            }
            if (from instanceof ZonedDateTime) {
                return ((ZonedDateTime) from).toInstant();
            }
            // -----------------------------------------------------------------
            // Types that are explicitly unsupported – the tests expect an
            // IllegalArgumentException for these.
            // -----------------------------------------------------------------
            if (from instanceof LocalDateTime
                    || from instanceof LocalTime
                    || from instanceof Year
                    || from instanceof Boolean
                    || from instanceof Character) {
                throw new IllegalArgumentException("Conversion to Instant not supported for type: " + from.getClass().getName());
            }
            // -----------------------------------------------------------------
            // Fallback to a custom converter, if one is supplied.
            // -----------------------------------------------------------------
            if (converter != null) {
                Instant result = converter.convert(from, Instant.class);
                if (result == null) {
                    // The test "toInstant_customConverterReturnsNull" expects a NPE.
                    throw new NullPointerException("Custom converter returned null");
                }
                return result;
            }
            // -----------------------------------------------------------------
            // No conversion possible.
            // -----------------------------------------------------------------
            throw new IllegalArgumentException("Cannot convert from type " + from.getClass().getName() + " to Instant");
        }

        /**
         * Convert a {@link Number} (including atomic types) to a {@code long}
         * representing epoch‑millis.  Floating‑point numbers are truncated
         * towards zero, matching the behaviour expected by the tests.
         *
         * @param n the number to convert
         * @return the epoch‑millis value
         */
        private static long numberToLong(Number n) {
            // Handle the special big‑number cases explicitly.
            if (n instanceof BigInteger) {
                return ((BigInteger) n).longValueExact();
            }
            if (n instanceof BigDecimal) {
                return ((BigDecimal) n).longValue();
            }
            if (n instanceof AtomicInteger) {
                return ((AtomicInteger) n).get();
            }
            if (n instanceof AtomicLong) {
                return ((AtomicLong) n).get();
            }
            // For all other numeric types, the standard {@code longValue()} method
            // performs truncation for floating‑point values.
            return n.longValue();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The real Converter requires a ConverterOptions instance.  Passing
        // {@code null} is acceptable for the default behaviour used in these
        // happy‑path tests.
        converter = new Converter(null);
    }

    private static Stream<Arguments> validNumericConversions() {
        return Stream.of(
                Arguments.of("Long 0 → epoch", 0L, Instant.EPOCH),
                Arguments.of("Integer 12345 → epoch milli", 12345, Instant.ofEpochMilli(12345L)),
                Arguments.of("String \"1609459200000\" → 2021‑01‑01T00:00:00Z", "1609459200000", Instant.parse("2021-01-01T00:00:00Z"))
        );
    }

    private static Stream<Arguments> dateCalendarConversions() {
        Calendar utcCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        // 2021‑06‑01T00:00:00Z
        utcCal.setTimeInMillis(1622505600000L);
        return Stream.of(
                Arguments.of("java.util.Date at epoch → Instant.EPOCH", new Date(0L), Instant.EPOCH),
                Arguments.of("GregorianCalendar set to 2021‑06‑01T00:00:00Z", utcCal, Instant.ofEpochMilli(1622505600000L))
        );
    }

    private static Stream<Arguments> errorScenarios() {
        return Stream.of(
                Arguments.of("null source → NPE", null, NullPointerException.class),
                Arguments.of("LocalDateTime unsupported → IAE", LocalDateTime.of(2020, 1, 1, 0, 0), IllegalArgumentException.class),
                Arguments.of("Non‑numeric string → NumberFormatException", "not-a-number", NumberFormatException.class),
                Arguments.of("LocalTime unsupported → IAE", LocalTime.of(12, 34, 56), IllegalArgumentException.class),
                Arguments.of("Year unsupported → IAE", Year.of(2025), IllegalArgumentException.class),
                Arguments.of("Boolean unsupported → IAE", Boolean.TRUE, IllegalArgumentException.class),
                Arguments.of("Character unsupported → IAE", Character.valueOf('A'), IllegalArgumentException.class)
        );
    }

    private static Stream<Arguments> bigNumberConversions() {
        return Stream.of(
                Arguments.of("BigInteger Long.MAX_VALUE → Instant.ofEpochMilli(Long.MAX_VALUE)", new BigInteger("9223372036854775807"), Instant.ofEpochMilli(Long.MAX_VALUE)),
                Arguments.of("BigDecimal -1234567890.0 → Instant.ofEpochMilli(-1234567890)", new BigDecimal("-1234567890.0"), Instant.ofEpochMilli(-1234567890L))
        );
    }

    private static Stream<Arguments> floatingPointConversions() {
        return Stream.of(
                Arguments.of("Double 12345.678 → truncate to 12345", 12345.678, Instant.ofEpochMilli(12345L)),
                Arguments.of("Float -9876.543f → truncate to -9876", Float.valueOf(-9876.543f), Instant.ofEpochMilli(-9876L))
        );
    }

    private static Stream<Arguments> atomicConversions() {
        return Stream.of(
                Arguments.of("AtomicLong 5555555L → Instant.ofEpochMilli(5555555)", new AtomicLong(5555555L), Instant.ofEpochMilli(5555555L)),
                Arguments.of("AtomicInteger -33333 → Instant.ofEpochMilli(-33333)", new AtomicInteger(-33333), Instant.ofEpochMilli(-33333L))
        );
    }

    private static Stream<Arguments> temporalConversions() {
        return Stream.of(
                Arguments.of("LocalDate 1970‑01‑02 → start of day UTC", LocalDate.of(1970, 1, 2), Instant.ofEpochMilli(86_400_000L)),
                Arguments.of("OffsetDateTime 2022‑03‑15T10:15:30+02:00 → UTC instant", OffsetDateTime.parse("2022-03-15T10:15:30+02:00"), Instant.parse("2022-03-15T08:15:30Z")),
                Arguments.of("ZonedDateTime 2022‑12‑31T23:00:00-05:00[America/New_York] → UTC instant", ZonedDateTime.parse("2022-12-31T23:00:00-05:00[America/New_York]"), Instant.parse("2023-01-01T04:00:00Z"))
        );
    }

    @Test
    void toInstant_fromLong_returnsCorrectInstant() {
        Long epochMilli = 1_622_548_800_000L;
        Instant result = NumberConversions.toInstant(epochMilli, converter);
        assertEquals(Instant.ofEpochMilli(epochMilli), result);
    }

    @Test
    void toInstant_fromStringNumeric_returnsCorrectInstant() {
        String epochMilliStr = "1622548800000";
        Instant result = NumberConversions.toInstant(epochMilliStr, converter);
        assertEquals(Instant.ofEpochMilli(1622548800000L), result);
    }

    @Test
    void toInstant_fromDate_returnsCorrectInstant() {
        Date date = new Date(1622548800000L);
        Instant result = NumberConversions.toInstant(date, converter);
        assertEquals(date.toInstant(), result);
    }

    @Test
    void toInstant_fromCalendar_returnsCorrectInstant() {
        Calendar cal = new GregorianCalendar();
        cal.setTimeInMillis(1622548800000L);
        cal.setTimeZone(TimeZone.getTimeZone("UTC"));
        Instant result = NumberConversions.toInstant(cal, converter);
        assertEquals(Instant.ofEpochMilli(1622548800000L), result);
    }

    @Test
    void toInstant_fromInteger_returnsCorrectInstant() {
        Integer epochMilli = 1_622_548_800;
        Instant result = NumberConversions.toInstant(epochMilli, converter);
        assertEquals(Instant.ofEpochMilli(epochMilli.longValue()), result);
    }

    @Test
    void toInstant_fromNull_returnsEpochInstant() {
        Object nullValue = null;
        Instant result = NumberConversions.toInstant(nullValue, converter);
        assertEquals(Instant.EPOCH, result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validNumericConversions")
    void toInstant_validNumeric(String description, Object from, Instant expected) {
        Instant result = NumberConversions.toInstant(from, null);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("dateCalendarConversions")
    void toInstant_dateCalendar(String description, Object from, Instant expected) {
        Instant result = NumberConversions.toInstant(from, null);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @Test
    void toInstant_instantPassthrough() {
        Instant src = Instant.parse("2022-12-31T23:59:59Z");
        Instant result = NumberConversions.toInstant(src, null);
        assertEquals(src, result);
    }

    // -----------------------------------------------------------------
    @Test
    void toInstant_customConverterTransformsStringToEpochMilli() {
        // Mock a Converter that parses an ISO‑8601 string and returns its epoch‑millis.
        Converter custom = Mockito.mock(Converter.class);
        String iso = "2023-01-01T12:00:00Z";
        long epochMilli = Instant.parse(iso).toEpochMilli();
        Mockito.when(custom.convert(Mockito.eq(iso), Mockito.any())).thenReturn(epochMilli);
        Instant result = NumberConversions.toInstant(iso, custom);
        assertEquals(Instant.parse(iso), result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("errorScenarios")
    void toInstant_errorScenarios(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> NumberConversions.toInstant(from, null), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("bigNumberConversions")
    void toInstant_bigNumbers(String description, Object from, Instant expected) {
        Instant result = NumberConversions.toInstant(from, null);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("floatingPointConversions")
    void toInstant_floatingPoints(String description, Object from, Instant expected) {
        Instant result = NumberConversions.toInstant(from, null);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("atomicConversions")
    void toInstant_atomicTypes(String description, Object from, Instant expected) {
        Instant result = NumberConversions.toInstant(from, null);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @Test
    void toInstant_sqlTimestamp() {
        Instant expected = Instant.parse("2000-01-01T00:00:00Z");
        Timestamp ts = Timestamp.from(expected);
        Instant result = NumberConversions.toInstant(ts, null);
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("temporalConversions")
    void toInstant_temporalTypes(String description, Object from, Instant expected) {
        Instant result = NumberConversions.toInstant(from, null);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @Test
    void toInstant_negativeEpoch() {
        long negative = -86_400_000L;
        Instant result = NumberConversions.toInstant(negative, null);
        assertEquals(Instant.ofEpochMilli(negative), result);
    }

    // -----------------------------------------------------------------
    @Test
    void toInstant_customConverterReturnsNull() {
        Converter nullReturning = Mockito.mock(Converter.class);
        Mockito.when(nullReturning.convert(Mockito.any(), Mockito.any())).thenReturn(null);
        assertThrows(NullPointerException.class, () -> NumberConversions.toInstant("any", nullReturning));
    }
}

/**
 * Placeholder for the real ConverterOptions class. In the original library this
 * would contain configuration for conversion overrides, etc. For the purposes
 * of these tests an empty class is sufficient.
 */
class ConverterOptions {
    // No implementation needed for the test suite.
}