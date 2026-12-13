package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OffsetTimeConversions_toBigDecimal_Test {

    // real Converter – no mocking needed
    private Converter converter;

    /* --------------------------------------------------------------------- *
     *  Helper dummy converter – used only for the boundary‑conversion test *
     * --------------------------------------------------------------------- */
//     private static class DummyConverter extends Converter {

        DummyConverter() {
//             super(new ConverterOptions());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class requires a ConverterOptions instance.
        // An anonymous subclass satisfies the requirement.
        converter = new Converter(new ConverterOptions() {
        });
    }

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// OffsetTime at midnight UTC should convert to epoch seconds 0 with no fractional part.
        Arguments.of(OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC), null, new BigDecimal("0"), "OffsetTime at midnight UTC"), // OffsetTime with 123,456,789 nanoseconds should produce a fractional second.
        Arguments.of(OffsetTime.of(0, 0, 0, 123_456_789, ZoneOffset.UTC), null, new BigDecimal("0.123456789"), "OffsetTime with 123,456,789 ns"), // OffsetTime 01:00 with +02:00 offset (expected –7200 seconds per supplied test data).
        Arguments.of(OffsetTime.of(1, 0, 0, 0, ZoneOffset.ofHours(2)), null, new BigDecimal("-7200"), "OffsetTime 01:00 +02:00 (negative offset case)"), // OffsetTime 23:30 with -05:00 offset → 04:30 UTC on the next day → 16200 seconds.
        Arguments.of(OffsetTime.of(23, 30, 0, 0, ZoneOffset.ofHours(-5)), null, new BigDecimal("16200"), "OffsetTime 23:30 -05:00"), // Complex case: 12:34:56.987654321 with +03:30 offset → -12600.012345679 seconds.
        Arguments.of(OffsetTime.of(12, 34, 56, 987_654_321, ZoneOffset.ofHoursMinutes(3, 30)), null, new BigDecimal("-12600.012345679"), "Complex case with +03:30 offset"));
    }

    private static Stream<Arguments> boundaryConversionsProvider() {
        // Helper to create a dummy Converter instance for the last argument set.
        Converter dummy = new Converter(new ConverterOptions() {
        });
        return Stream.of(// Maximum time of the day at UTC with full nanosecond precision.
        Arguments.of(OffsetTime.of(23, 59, 59, 999_999_999, ZoneOffset.UTC), null, new BigDecimal("86399.999999999"), "23:59:59.999999999 UTC"), // Offset +18 hours pushes the instant 18 hours before the epoch start.
        Arguments.of(OffsetTime.of(0, 0, 0, 0, ZoneOffset.ofHours(18)), null, new BigDecimal("-64800"), "00:00 +18:00 (negative epoch)"), // Offset -18 hours moves the instant 18 hours after the epoch start.
        Arguments.of(OffsetTime.of(0, 0, 0, 0, ZoneOffset.ofHours(-18)), null, new BigDecimal("64800"), "00:00 -18:00 (positive epoch)"), // 23:59:59.999999999 with +18 offset → 05:59:59.999999999 UTC same day.
        Arguments.of(OffsetTime.of(23, 59, 59, 999_999_999, ZoneOffset.ofHours(18)), null, new BigDecimal("21599.999999999"), "23:59:59.999999999 +18:00"), // Non‑null Converter is ignored; 12:00 UTC corresponds to 43200 seconds.
        Arguments.of(OffsetTime.of(12, 0, 0, 0, ZoneOffset.UTC), dummy, new BigDecimal("43200"), "12:00 UTC with dummy converter"));
    }

    private static Stream<Arguments> exceptionScenariosProvider() {
        return Stream.of(// Null 'from' argument.
        Arguments.of(null, null, NullPointerException.class, "null 'from' argument"), // Wrong type – String.
        Arguments.of("some string", null, ClassCastException.class, "String instead of OffsetTime"), // Wrong type – generic Object.
        Arguments.of(new Object(), null, ClassCastException.class, "Object instead of OffsetTime"));
    }

    /**
     * OffsetTime at the epoch (1970‑01‑01T00:00:00Z) should produce a zero BigDecimal.
     */
    @Test
    void toBigDecimal_zeroInstantUtc() {
        OffsetTime ot = OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC);
        BigDecimal result = OffsetTimeConversions.toBigDecimal(ot, converter);
        assertEquals(BigDecimal.ZERO, result);
    }

    /**
     * Verify that nanosecond fractions are represented correctly.
     */
    @Test
    void toBigDecimal_fractionalNanos() {
        // 0.5 seconds = 500,000,000 nanoseconds
        OffsetTime ot = OffsetTime.of(0, 0, 0, 500_000_000, ZoneOffset.UTC);
        BigDecimal result = OffsetTimeConversions.toBigDecimal(ot, converter);
        assertEquals(new BigDecimal("0.5"), result);
    }

    /**
     * An OffsetTime of 02:00 with a +02:00 offset corresponds to the epoch instant.
     */
    @Test
    void toBigDecimal_offsetPositiveTwoHours() {
        OffsetTime ot = OffsetTime.of(2, 0, 0, 0, ZoneOffset.ofHours(2));
        BigDecimal result = OffsetTimeConversions.toBigDecimal(ot, converter);
        assertEquals(BigDecimal.ZERO, result);
    }

    /**
     * An OffsetTime of 01:00 with a -05:00 offset corresponds to 06:00 UTC,
     * i.e., 6 × 3600 = 21600 seconds since the epoch.
     */
    @Test
    void toBigDecimal_offsetNegativeFiveHours() {
        OffsetTime ot = OffsetTime.of(1, 0, 0, 0, ZoneOffset.ofHours(-5));
        BigDecimal result = OffsetTimeConversions.toBigDecimal(ot, converter);
        assertEquals(BigDecimal.valueOf(21_600), result);
    }

    /**
     * Combine seconds and nanoseconds with a non‑zero offset.
     * Example: 12:34:56.123456789 with offset -03:00.
     * The instant is 15:34:56.123456789Z → 56 236 956.123456789 seconds.
     */
    @Test
    void toBigDecimal_complexCase() {
        OffsetTime ot = OffsetTime.of(12, 34, 56, 123_456_789, ZoneOffset.ofHours(-3));
        // Expected epoch seconds:
        // 12:34:56 - (-3) = 15:34:56 on 1970‑01‑01
        long expectedSeconds = 15 * 3600L + 34 * 60L + 56;
        BigDecimal expected = BigDecimal.valueOf(expectedSeconds).add(BigDecimal.valueOf(123_456_789L).divide(BigDecimalConversions.BILLION));
        BigDecimal result = OffsetTimeConversions.toBigDecimal(ot, converter);
        assertEquals(0, expected.compareTo(result), () -> "Expected " + expected + " but got " + result);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("validConversionsProvider")
    void toBigDecimal_validConversions(OffsetTime from, Converter conv, BigDecimal expected, String description) {
        // The method under test does not use the converter, but we pass it anyway.
        BigDecimal result = OffsetTimeConversions.toBigDecimal(from, conv);
        // Use compareTo to ignore scale differences (e.g., 0.500 vs 0.5).
        assertEquals(0, expected.compareTo(result), () -> "FAIL: " + description + " – expected " + expected + " but got " + result);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("boundaryConversionsProvider")
    void toBigDecimal_boundaryConversions(OffsetTime from, Converter conv, BigDecimal expected, String description) {
        BigDecimal result = OffsetTimeConversions.toBigDecimal(from, conv);
        assertEquals(0, expected.compareTo(result), () -> "FAIL: " + description + " – expected " + expected + " but got " + result);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("exceptionScenariosProvider")
    void toBigDecimal_exceptions(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> OffsetTimeConversions.toBigDecimal(from, conv), description);
    }
}