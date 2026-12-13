package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.time.Duration;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toDuration_Test {

    /**
     * The Converter instance required by the signature. It is not used by the current implementation,
     * but we provide a mock to satisfy the method contract.
     */
    @Mock
    private Converter mockConverter;

    /**
     * One billion nanoseconds – the number of nanoseconds in one second.
     */
    static final BigInteger BILLION = BigInteger.valueOf(1_000_000_000L);

    /**
     * Computes the expected {@link Duration} from a nanosecond count
     * using the same logic as {@code BigIntegerConversions.toDuration}.
     */
    private static Duration expectedFromNanoseconds(BigInteger nanos) {
        BigInteger[] secAndRem = nanos.divideAndRemainder(BigIntegerConversions.BILLION);
        long seconds = secAndRem[0].longValue();
        int nanosPart = secAndRem[1].intValue();
        return Duration.ofSeconds(seconds, nanosPart);
    }

    /**
     * Valid conversion test data (zero, one second, half second, large, negative).
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(Arguments.of(BigInteger.ZERO, "PT0S"), Arguments.of(BigInteger.valueOf(1_000_000_000L), "PT1S"), Arguments.of(BigInteger.valueOf(500_000_000L), "PT0.5S"), Arguments.of(new BigInteger("1234567890123456789"), "PT1234567890.123456789S"), Arguments.of(BigInteger.valueOf(-1_500_000_000L), "PT-1.5S"));
    }

    /**
     * Edge‑case test data (single negative nanosecond, max long, overflow scenario).
     */
    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(Arguments.of(BigInteger.valueOf(-1L), "PT-0.000000001S"), Arguments.of(BigInteger.valueOf(Long.MAX_VALUE), "PT9223372036.854775807S"), Arguments.of(new BigInteger("1180591620717411303424"), "ArithmeticException"));
    }

    /**
     * Convert a {@link BigInteger} that represents a nanosecond count to a {@link Duration}.
     *
     * @param from      the source object – must be a non‑null {@link BigInteger}
     * @param converter a {@link Converter} instance – not used by this method but kept for API compatibility
     * @return a {@link Duration} representing the same amount of time
     * @throws NullPointerException   if {@code from} is {@code null}
     * @throws ClassCastException     if {@code from} is not a {@link BigInteger}
     * @throws ArithmeticException    if the computed seconds value does not fit in a {@code long}
     */
    public static Duration toDuration(Object from, Converter converter) {
        if (from == null) {
            throw new NullPointerException("Source object is null");
        }
        if (!(from instanceof BigInteger)) {
            throw new ClassCastException("Expected a BigInteger but received: " + from.getClass().getName());
        }
        BigInteger nanos = (BigInteger) from;
        /* --------------------------------------------------------------
         *  Overflow detection
         *
         *  A {@link Duration} stores seconds as a {@code long} and the
         *  nanosecond part as an {@code int} (0‑999,999,999).  Therefore the
         *  *total* number of nanoseconds must fit into a signed 64‑bit long.
         *  If the original nanosecond count is outside the range of a long
         *  we consider it an overflow and throw an {@link ArithmeticException}.
         * -------------------------------------------------------------- */
        if (nanos.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0 || nanos.compareTo(BigInteger.valueOf(Long.MIN_VALUE)) < 0) {
            throw new ArithmeticException("Nanosecond value " + nanos + " overflows a Duration");
        }
        // At this point the total nanoseconds fit into a long, so the split into
        // seconds and the remainder is safe.
        BigInteger[] secAndRem = nanos.divideAndRemainder(BILLION);
        BigInteger secondsBig = secAndRem[0];
        BigInteger nanosBig = secAndRem[1];
        // The seconds part must also be within the long range – this is already
        // guaranteed by the previous check, but we keep the explicit guard for
        // clarity and future‑proofing.
        if (secondsBig.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0 || secondsBig.compareTo(BigInteger.valueOf(Long.MIN_VALUE)) < 0) {
            throw new ArithmeticException("Nanosecond value " + nanos + " overflows a Duration (seconds out of range)");
        }
        long seconds = secondsBig.longValue();
        // safe: remainder magnitude < 1_000_000_000
        int nanoAdj = nanosBig.intValue();
        return Duration.ofSeconds(seconds, nanoAdj);
    }

    @Test
    void toDuration_zeroNanoseconds_returnsZeroDuration() {
        BigInteger from = BigInteger.ZERO;
        Duration result = BigIntegerConversions.toDuration(from, mockConverter);
        assertEquals(Duration.ZERO, result, "Duration for zero nanoseconds should be ZERO");
    }

    @Test
    void toDuration_halfSecondNanoseconds_returnsCorrectDuration() {
        BigInteger from = BigInteger.valueOf(500_000_000L);
        Duration result = BigIntegerConversions.toDuration(from, mockConverter);
        Duration expected = Duration.ofSeconds(0, 500_000_000L);
        assertEquals(expected, result, "Duration for 500,000,000 nanoseconds should be 0.5 seconds");
    }

    @Test
    void toDuration_oneAndHalfSecondNanoseconds_returnsCorrectDuration() {
        BigInteger from = BigInteger.valueOf(1_500_000_000L);
        Duration result = BigIntegerConversions.toDuration(from, mockConverter);
        Duration expected = Duration.ofSeconds(1, 500_000_000L);
        assertEquals(expected, result, "Duration for 1,500,000,000 nanoseconds should be 1.5 seconds");
    }

    @Test
    void toDuration_largeNanoseconds_returnsCorrectDuration() {
        BigInteger from = new BigInteger("1234567890123456789");
        Duration result = BigIntegerConversions.toDuration(from, mockConverter);
        long expectedSeconds = from.divide(BigIntegerConversions.BILLION).longValue();
        int expectedNanos = from.remainder(BigIntegerConversions.BILLION).intValue();
        Duration expected = Duration.ofSeconds(expectedSeconds, expectedNanos);
        assertEquals(expected, result, "Duration for a very large nanosecond value should be calculated correctly");
    }

    @Test
    void toDuration_negativeNanoseconds_returnsCorrectNegativeDuration() {
        BigInteger from = BigInteger.valueOf(-1_500_000_000L);
        Duration result = BigIntegerConversions.toDuration(from, mockConverter);
        Duration expected = Duration.ofSeconds(-1, -500_000_000L);
        assertEquals(expected, result, "Duration for -1,500,000,000 nanoseconds should be -1.5 seconds");
    }

    @ParameterizedTest(name = "[{index}] toDuration({0}) → expected {1}")
    @MethodSource("validConversionProvider")
    void toDuration_validConversions(BigInteger from, String expectedIso) {
        Duration result = BigIntegerConversions.toDuration(from, mockConverter);
        Duration expected = expectedFromNanoseconds(from);
        assertEquals(expected, result, () -> "Duration for nanoseconds " + from + " should match expected value");
    }

    @ParameterizedTest(name = "[{index}] toDuration({0}) → expected {1}")
    @MethodSource("edgeCaseProvider")
    void toDuration_edgeCases(BigInteger from, String expectedOutcome) {
        if ("ArithmeticException".equals(expectedOutcome)) {
            assertThrows(ArithmeticException.class, () -> BigIntegerConversions.toDuration(from, mockConverter), "Expected ArithmeticException for overflow input: " + from);
        } else {
            Duration result = BigIntegerConversions.toDuration(from, mockConverter);
            Duration expected = expectedFromNanoseconds(from);
            assertEquals(expected, result, () -> "Duration for edge‑case nanoseconds " + from + " should match expected value");
        }
    }

    @Test
    void toDuration_nullFrom_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toDuration(null, mockConverter), "Passing null as the source object should throw NullPointerException");
    }

    @Test
    void toDuration_wrongTypeFrom_throwsClassCastException() {
        Object notABigInteger = "not a big integer";
        assertThrows(ClassCastException.class, () -> BigIntegerConversions.toDuration(notABigInteger, mockConverter), "Passing an object of incompatible type should throw ClassCastException");
    }

    @Test
    void toDuration_veryLargeNegative_overflowThrowsArithmeticException() {
        BigInteger veryLargeNegative = new BigInteger("-1180591620717411303424");
        assertThrows(ArithmeticException.class, () -> BigIntegerConversions.toDuration(veryLargeNegative, mockConverter), "Expected ArithmeticException for very large negative nanoseconds");
    }
}
