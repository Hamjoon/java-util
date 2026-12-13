package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OffsetTimeConversions_toBigInteger_Test {

    /**
     * Mocked Converter – the method under test does not use it, but the signature requires it.
     */
    @Mock
    private Converter mockConverter;

    /* --------------------------------------------------------------
     *  Helper dummy implementation of Converter for the non‑null case
     * -------------------------------------------------------------- */
//     static class DummyConverter extends Converter {
        // No behaviour required for the current tests.
    }

    /**
     * Helper that mimics the private {@code getEpoch(OffsetTime)} logic used by the
     * {@code toBigInteger} implementation.  The original method converts the
     * {@link OffsetTime} to an {@link Instant} anchored on the epoch day
     * (1970‑01‑01).
     */
    private static Instant epochFromOffsetTime(OffsetTime ot) {
        // The epoch day is 1970‑01‑01 (LocalDate.ofEpochDay(0))
        return ot.atDate(LocalDate.ofEpochDay(0)).toInstant();
    }

    private static Stream<Arguments> validOffsetTimeProvider() {
        return Stream.of(// Group: Valid OffsetTime conversions to BigInteger
        Arguments.of("Midnight UTC on the epoch day should convert to 0", OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC), "0"), Arguments.of("01:00:00.000000000 UTC corresponds to 3 600 000 000 000 nanoseconds", OffsetTime.of(1, 0, 0, 0, ZoneOffset.UTC), "3600000000000"), Arguments.of("23:59:59.999999999 UTC is the last nanosecond of the epoch day", OffsetTime.of(23, 59, 59, 999_999_999, ZoneOffset.UTC), "86399999999999"), Arguments.of("00:00:00+02:00 translates to -7 200 seconds (negative epoch)", OffsetTime.of(0, 0, 0, 0, ZoneOffset.ofHours(2)), "-7200000000000"), Arguments.of("12:34:56.123456789-05:30 → 18:04:56.123456789 UTC", OffsetTime.of(12, 34, 56, 123_456_789, ZoneOffset.ofHoursMinutes(-5, -30)), "452967890123456789"), // Group: Extreme positive offsets
        Arguments.of("00:00:00+05:45 translates to -20 700 seconds", OffsetTime.of(0, 0, 0, 0, ZoneOffset.ofHoursMinutes(5, 45)), "-20700000000000"), Arguments.of("23:59:59.999999999+18:00 → 05:59:59.999999999 UTC (21 599 099 999 999 ns)", OffsetTime.of(23, 59, 59, 999_999_999, ZoneOffset.ofHours(18)), "21599099999999"), Arguments.of("00:00:00+18:00 translates to -64 800 seconds", OffsetTime.of(0, 0, 0, 0, ZoneOffset.ofHours(18)), "-64800000000000"), // Group: Extreme negative offsets
        Arguments.of("00:00:00‑18:00 translates to +64 800 seconds", OffsetTime.of(0, 0, 0, 0, ZoneOffset.ofHours(-18)), "64800000000000"), Arguments.of("12:00:00‑12:00 → 00:00:00 UTC next day (43 200 seconds)", OffsetTime.of(12, 0, 0, 0, ZoneOffset.ofHours(-12)), "43200000000000"), // Group: Non‑null converter argument
        Arguments.of("06:30:15.250000000+03:00 → 03:30:15.250000000 UTC (12 585 250 000 000 ns)", OffsetTime.of(6, 30, 15, 250_000_000, ZoneOffset.ofHours(3)), "23401525000000"));
    }

    @Test
    void toBigInteger_WithPositiveOffset() {
        // 12:34:56.123456789 with +02:00 offset
        OffsetTime ot = OffsetTime.of(12, 34, 56, 123_456_789, ZoneOffset.ofHours(2));
        Instant epoch = epochFromOffsetTime(ot);
        BigInteger expected = BigInteger.valueOf(epoch.getEpochSecond()).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(epoch.getNano()));
        BigInteger actual = OffsetTimeConversions.toBigInteger(ot, mockConverter);
        assertEquals(expected, actual, "BigInteger conversion with positive offset is incorrect");
    }

    @Test
    void toBigInteger_WithNegativeOffset() {
        // 23:45:01.987654321 with -05:30 offset
        OffsetTime ot = OffsetTime.of(23, 45, 1, 987_654_321, ZoneOffset.ofHoursMinutes(-5, -30));
        Instant epoch = epochFromOffsetTime(ot);
        BigInteger expected = BigInteger.valueOf(epoch.getEpochSecond()).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(epoch.getNano()));
        BigInteger actual = OffsetTimeConversions.toBigInteger(ot, mockConverter);
        assertEquals(expected, actual, "BigInteger conversion with negative offset is incorrect");
    }

    @Test
    void toBigInteger_WithZeroOffset() {
        // 00:00:00.000000000 with UTC offset
        OffsetTime ot = OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC);
        Instant epoch = epochFromOffsetTime(ot);
        BigInteger expected = BigInteger.valueOf(epoch.getEpochSecond()).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(epoch.getNano()));
        BigInteger actual = OffsetTimeConversions.toBigInteger(ot, mockConverter);
        assertEquals(expected, actual, "BigInteger conversion with zero offset is incorrect");
    }

    @Test
    void toBigInteger_NullFromThrowsNullPointerException() {
        // The method casts the argument to OffsetTime; passing null will cause
        // a NullPointerException when the private getEpoch method is invoked.
        assertThrows(NullPointerException.class, () -> OffsetTimeConversions.toBigInteger(null, mockConverter), "Expected NullPointerException when source object is null");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validOffsetTimeProvider")
    void toBigInteger_ValidOffsets(String description, OffsetTime input, String expectedString) {
        BigInteger expected = new BigInteger(expectedString);
        BigInteger actual = OffsetTimeConversions.toBigInteger(input, mockConverter);
        assertEquals(expected, actual, description);
    }

    @Test
    void toBigInteger_NonOffsetTimeThrowsClassCastException() {
        // Passing an object of the wrong type should trigger a ClassCastException.
        String notAnOffsetTime = "2020-01-01";
        assertThrows(ClassCastException.class, () -> OffsetTimeConversions.toBigInteger(notAnOffsetTime, mockConverter), "Expected ClassCastException when source object is not an OffsetTime");
    }

    @Test
    void toBigInteger_WithNonNullConverterBehavesSameAsNullConverter() {
        // Arrange
        OffsetTime ot = OffsetTime.of(6, 30, 15, 250_000_000, ZoneOffset.ofHours(3));
        BigInteger expected = new BigInteger("23401525000000");
        // Use the already‑mocked (but non‑null) converter instance.
        Converter nonNullConverter = mockConverter;
        // Act
        BigInteger actual = OffsetTimeConversions.toBigInteger(ot, nonNullConverter);
        // Assert
        assertEquals(expected, actual, "Method should ignore the converter argument and produce the same result");
    }
}