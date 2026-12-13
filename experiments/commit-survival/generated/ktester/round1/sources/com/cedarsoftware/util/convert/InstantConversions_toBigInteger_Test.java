package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toBigInteger_Test {

    @Mock
    private Converter // Converter is not used by the method, but required by signature
    mockConverter;

    /**
     * Dummy {@link Converter} implementation used for tests where a non‑null
     * converter is supplied. The conversion logic does not depend on it.
     */
//     private static class DummyConverter extends Converter {
        // No behaviour needed for the current tests.
    }

    /**
     * Successful conversion scenarios. Each argument supplies:
     * <ul>
     *   <li>the {@code Instant} to convert</li>
     *   <li>a {@code Converter} (may be {@code null} or a {@link DummyConverter})</li>
     *   <li>the expected {@link BigInteger} result</li>
     * </ul>
     */
    private static Stream<Arguments> successfulConversions() {
        return Stream.of(// Normal conversions
        Arguments.of(Instant.ofEpochSecond(0, 0), null, BigInteger.ZERO), Arguments.of(Instant.ofEpochSecond(1, 0), null, BigInteger.valueOf(1_000_000_000L)), Arguments.of(Instant.ofEpochSecond(12_345, 678_901_234), null, BigInteger.valueOf(12_345L).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(678_901_234L))), Arguments.of(Instant.ofEpochSecond(-1, 500_000_000), null, BigInteger.valueOf(-1L).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(500_000_000L))), Arguments.of(Instant.ofEpochSecond(Long.MAX_VALUE, 999_999_999), null, BigInteger.valueOf(Long.MAX_VALUE).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(999_999_999L))), // Edge‑case nanoseconds
        Arguments.of(Instant.ofEpochSecond(0, 999_999_999), null, BigInteger.valueOf(999_999_999L)), Arguments.of(Instant.ofEpochSecond(0, 1), null, BigInteger.ONE), // Negative seconds
        Arguments.of(Instant.ofEpochSecond(-5, 0), null, BigInteger.valueOf(-5L).multiply(BigInteger.valueOf(1_000_000_000L))), Arguments.of(Instant.ofEpochSecond(-123_456_789, 250_000_000), null, BigInteger.valueOf(-123_456_789L).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(250_000_000L))), // Large magnitude seconds
        Arguments.of(Instant.ofEpochSecond(42, 999_999_999), null, BigInteger.valueOf(42L).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(999_999_999L))), Arguments.of(Instant.ofEpochSecond(Long.MIN_VALUE, 0), null, BigInteger.valueOf(Long.MIN_VALUE).multiply(BigInteger.valueOf(1_000_000_000L))), // Zero‑second, zero‑nanosecond edge with a non‑null converter (using the mock)
        Arguments.of(Instant.ofEpochSecond(0, 0), null, BigInteger.ZERO));
    }

    /**
     * Exception scenarios. Each argument supplies:
     * <ul>
     *   <li>the {@code from} object (may be {@code null} or of an unexpected type)</li>
     *   <li>a {@code Converter} (always {@code null} for these cases)</li>
     *   <li>the expected {@link Throwable} class</li>
     * </ul>
     */
    private static Stream<Arguments> exceptionScenarios() {
        return Stream.of(// Null input should trigger NPE
        Arguments.of(null, null, NullPointerException.class), // Wrong type (String) should trigger ClassCastException
        Arguments.of("2020-01-01T00:00:00Z", null, ClassCastException.class));
    }

    /**
     * Verify that a normal Instant (positive seconds, positive nanos) is converted correctly.
     */
    @Test
    void testToBigInteger_PositiveValues() {
        // given
        long seconds = 12_345L;
        int nanos = 6_789;
        Instant instant = Instant.ofEpochSecond(seconds, nanos);
        BigInteger expected = BigInteger.valueOf(seconds).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(nanos));
        // when
        BigInteger actual = InstantConversions.toBigInteger(instant, mockConverter);
        // then
        assertEquals(expected, actual, "BigInteger conversion does not match expected value");
    }

    /**
     * Verify conversion when the Instant has negative seconds and a positive nanosecond adjustment.
     * This exercises the handling of the sign and the addition of the nanoseconds.
     */
    @Test
    void testToBigInteger_NegativeSecondsPositiveNanos() {
        // given
        long seconds = -1L;
        // 0.5 seconds
        int nanos = 500_000_000;
        Instant instant = Instant.ofEpochSecond(seconds, nanos);
        // Expected total nanoseconds = (-1 * 1_000_000_000) + 500_000_000 = -500_000_000
        BigInteger expected = BigInteger.valueOf(seconds).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(nanos));
        // when
        BigInteger actual = InstantConversions.toBigInteger(instant, mockConverter);
        // then
        assertEquals(expected, actual, "Conversion of negative‑second Instant is incorrect");
    }

    /**
     * Verify that an Instant representing the epoch (0 seconds, 0 nanos) yields zero.
     */
    @Test
    void testToBigInteger_EpochZero() {
        // given
        Instant instant = Instant.EPOCH;
        BigInteger expected = BigInteger.ZERO;
        // when
        BigInteger actual = InstantConversions.toBigInteger(instant, mockConverter);
        // then
        assertEquals(expected, actual, "Epoch Instant should convert to BigInteger zero");
    }

    /**
     * The method casts the input to {@link Instant} without a null check,
     * so passing {@code null} must result in a {@link NullPointerException}.
     */
    @Test
    void testToBigInteger_NullInput() {
        // given
        Object nullObject = null;
        // when / then
        assertThrows(NullPointerException.class, () -> InstantConversions.toBigInteger(nullObject, mockConverter), "Calling toBigInteger with null should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] Instant {0} with converter {1} → {2}")
    @MethodSource("successfulConversions")
    void testToBigInteger_Successful(Instant instant, Converter converter, BigInteger expected) {
        // The method does not use the converter, but we still pass it to match the signature.
        BigInteger actual = InstantConversions.toBigInteger(instant, converter);
        assertEquals(expected, actual, () -> String.format("Conversion of %s with converter %s produced %s, expected %s", instant, converter, actual, expected));
    }

    @ParameterizedTest(name = "[{index}] from={0} → throws {2}")
    @MethodSource("exceptionScenarios")
    void testToBigInteger_Exceptions(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> InstantConversions.toBigInteger(from, converter), () -> String.format("Expected %s when converting %s", expectedException.getSimpleName(), from));
    }
}