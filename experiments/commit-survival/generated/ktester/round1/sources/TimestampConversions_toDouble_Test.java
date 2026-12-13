package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Timestamp;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.*;
import java.math.BigDecimal;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.time.format.DateTimeParseException;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toDouble_Test {

    /**
     * Shared {@link Converter} instance used for all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter requires a ConverterOptions instance; use the default options.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Supplies the arguments for {@link #toDouble_validConversions(Object, double)}.
     */
    private static List<Arguments> validConversionProvider() {
        return List.of(// Long → seconds
        arguments(Long.valueOf(12_345L), 12_345.0), // Double → seconds with fraction
        arguments(Double.valueOf(12.34), 12.34), // Duration → exact seconds + nanos
        arguments(Duration.ofSeconds(5, 500_000_000), 5.5), // java.util.Date → milliseconds → seconds
        arguments(new Date(2_000L), 2.0), // java.sql.Timestamp → seconds + nanos
        arguments(Timestamp.from(Instant.ofEpochSecond(3, 250_000_000)), 3.25), // Instant → seconds + nanos
        arguments(Instant.ofEpochSecond(10, 250_000_000), 10.25), // OffsetDateTime → instant → seconds + nanos
        arguments(OffsetDateTime.ofInstant(Instant.ofEpochSecond(7, 500_000_000), ZoneOffset.UTC), 7.5));
    }

    private static List<Arguments> unsupportedTypeProvider() {
        return List.of(arguments(Boolean.TRUE), arguments(new java.sql.Time(0L)));
    }

    private static List<Arguments> invalidStringProvider() {
        return List.of(arguments("not-a-number", NumberFormatException.class), arguments("2021-13-01T00:00:00Z", DateTimeParseException.class));
    }

    private static List<Arguments> nullConverterProvider() {
        return List.of(// Map that would require the Converter to interpret the "seconds" entry
        arguments(Collections.singletonMap("seconds", "5")), // Human‑readable duration string – only understood via a custom Converter
        arguments("5 seconds"));
    }

    @Test
    void toDouble_fromDuration_returnsExactSeconds() {
        // GIVEN
        // 5.5 seconds
        Duration duration = Duration.ofSeconds(5, 500_000_000);
        // WHEN
        double result = TimestampConversions.toDouble(duration, converter);
        // THEN
        assertEquals(5.5, result, 1e-12, "Conversion from Duration should produce the exact number of seconds as a double");
    }

    @Test
    void toDouble_fromDate_returnsMillisecondsAsSeconds() {
        // GIVEN
        // Date stores milliseconds since the epoch. 2250 ms = 2.25 seconds.
        Date date = new Date(2_250L);
        // WHEN
        double result = TimestampConversions.toDouble(date, converter);
        // THEN
        assertEquals(2.25, result, 1e-12, "Conversion from java.util.Date should translate milliseconds to seconds");
    }

    @Test
    void toDouble_fromTimestamp_returnsSecondsAndNanos() {
        // GIVEN
        // Timestamp with 10 seconds and 123,000,000 nanoseconds (0.123 seconds)
        Timestamp ts = Timestamp.from(Instant.ofEpochSecond(10, 123_000_000));
        // WHEN
        double result = TimestampConversions.toDouble(ts, converter);
        // THEN
        assertEquals(10.123, result, 1e-12, "Conversion from java.sql.Timestamp should include both seconds and nanos");
    }

    /**
     * Parameterized test that verifies correct double values for all supported
     * source types.  The expected value is the exact number of seconds
     * (including fractional nanoseconds) represented by the source object.
     */
    @ParameterizedTest(name = "{index}: toDouble({0}) = {1}")
    @MethodSource("validConversionProvider")
    void toDouble_validConversions(Object from, double expected) {
        // WHEN
        double result = TimestampConversions.toDouble(from, converter);
        // THEN
        assertEquals(expected, result, 1e-12, () -> "Conversion of " + from.getClass().getSimpleName() + " should yield " + expected);
    }

    @Test
    void toDouble_nullFromAndConverter_throwsNPE() {
        // GIVEN
        Object from = null;
        Converter conv = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimestampConversions.toDouble(from, conv), "Both arguments null should trigger NullPointerException");
    }

    @ParameterizedTest(name = "{index}: toDouble({0}) throws IAE")
    @MethodSource("unsupportedTypeProvider")
    void toDouble_unsupportedTypes_throwIllegalArgumentException(Object from) {
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> TimestampConversions.toDouble(from, converter), () -> "Unsupported type " + from.getClass().getSimpleName() + " should cause IllegalArgumentException");
    }

    @ParameterizedTest(name = "{index}: toDouble({0}) throws {1}")
    @MethodSource("invalidStringProvider")
    void toDouble_invalidStringFormats_throwException(String input, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> TimestampConversions.toDouble(input, converter), () -> "Input string \"" + input + "\" should throw " + expectedException.getSimpleName());
    }

    @ParameterizedTest(name = "{index}: toDouble({0}) with null converter throws IAE")
    @MethodSource("nullConverterProvider")
    void toDouble_nullConverterForComplexTypes_throwIllegalArgumentException(Object from) {
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> TimestampConversions.toDouble(from, null), () -> "Conversion of " + from.getClass().getSimpleName() + " without a Converter should fail");
    }
}