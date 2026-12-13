package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toDuration_Test {

    /**
     * The {@link Converter} dependency – not used by the method but required for the signature.
     */
    @Mock
    private Converter converter;

    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// Positive nanoseconds less than one second
        Arguments.of(BigInteger.valueOf(500_000_000L), "PT0.5S", "Positive nanoseconds less than one second – should produce a Duration of 0 seconds and 500,000,000 nanos."), // Exactly one second
        Arguments.of(BigInteger.valueOf(1_000_000_000L), "PT1S", "Exactly one second in nanoseconds – should produce a Duration of 1 second."), // More than one second with a remainder
        Arguments.of(BigInteger.valueOf(3_500_000_000L), "PT3.5S", "More than one second with a remainder – should produce 3 seconds and 500,000,000 nanos."), // Zero nanoseconds
        Arguments.of(BigInteger.ZERO, "PT0S", "Zero nanoseconds – should produce a zero Duration."));
    }

    private static Stream<Arguments> negativeCasesProvider() {
        return Stream.of(// Negative nanoseconds less than one second
        Arguments.of(BigInteger.valueOf(-500_000_000L), "-PT0.5S", "Negative nanoseconds less than one second – should produce a Duration of -0.5 seconds."), // Exactly negative one second
        Arguments.of(BigInteger.valueOf(-1_000_000_000L), "-PT1S", "Exactly negative one second in nanoseconds – should produce a Duration of -1 second."), // More than one negative second with a remainder
        Arguments.of(BigInteger.valueOf(-3_500_000_000L), "-PT3.5S", "More than one negative second with a remainder – should produce -3 seconds and -500,000,000 nanos."));
    }

    @Test
    void toDuration_zeroNanoseconds_returnsZeroDuration() {
        // GIVEN
        BigInteger nanoseconds = BigInteger.ZERO;
        // WHEN
        Duration result = BigIntegerConversions.toDuration(nanoseconds, converter);
        // THEN
        Duration expected = Duration.ofSeconds(0, 0);
        assertEquals(expected, result, "Duration for zero nanoseconds should be zero");
    }

    @Test
    void toDuration_oneAndHalfSeconds_returnsCorrectDuration() {
        // GIVEN
        // 1.5 seconds = 1_500_000_000 nanoseconds
        BigInteger nanoseconds = BigInteger.valueOf(1_500_000_000L);
        // WHEN
        Duration result = BigIntegerConversions.toDuration(nanoseconds, converter);
        // THEN
        Duration expected = Duration.ofSeconds(1, 500_000_000);
        assertEquals(expected, result, "Duration for 1.5 seconds should be 1 second + 500,000,000 nanos");
    }

    @Test
    void toDuration_largeNanoseconds_returnsCorrectDuration() {
        // GIVEN
        // A large number of nanoseconds that exceeds the range of a long when expressed as total nanos.
        BigInteger nanoseconds = new BigInteger("1234567890123456789");
        // Compute expected seconds and nanos using the same arithmetic the method uses.
        BigInteger[] divRem = nanoseconds.divideAndRemainder(BigInteger.valueOf(1_000_000_000L));
        long expectedSeconds = divRem[0].longValue();
        int expectedNanos = divRem[1].intValue();
        // WHEN
        Duration result = BigIntegerConversions.toDuration(nanoseconds, converter);
        // THEN
        Duration expected = Duration.ofSeconds(expectedSeconds, expectedNanos);
        assertEquals(expected, result, "Duration for a large nanosecond value should be correctly split into seconds and nanos");
    }

    @Test
    void toDuration_negativeNanoseconds_returnsCorrectDuration() {
        // GIVEN
        // -1.5 seconds = -1_500_000_000 nanoseconds
        BigInteger nanoseconds = BigInteger.valueOf(-1_500_000_000L);
        // Compute expected seconds and nanos (BigInteger division truncates toward zero).
        BigInteger[] divRem = nanoseconds.divideAndRemainder(BigInteger.valueOf(1_000_000_000L));
        // -1
        long expectedSeconds = divRem[0].longValue();
        // -500_000_000
        int expectedNanos = divRem[1].intValue();
        // WHEN
        Duration result = BigIntegerConversions.toDuration(nanoseconds, converter);
        // THEN
        Duration expected = Duration.ofSeconds(expectedSeconds, expectedNanos);
        assertEquals(expected, result, "Duration for negative nanoseconds should preserve sign and be normalized by Duration");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalCasesProvider")
    void toDuration_normalCases(BigInteger from, String expectedIso, String description) {
        // WHEN
        Duration result = BigIntegerConversions.toDuration(from, converter);
        // THEN
        Duration expected = Duration.parse(expectedIso);
        assertEquals(expected, result, () -> "Failed for case: " + description + " – expected " + expected + " but got " + result);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("negativeCasesProvider")
    void toDuration_negativeCases(BigInteger from, String expectedIso, String description) {
        // WHEN
        Duration result = BigIntegerConversions.toDuration(from, converter);
        // THEN
        Duration expected = Duration.parse(expectedIso);
        assertEquals(expected, result, () -> "Failed for case: " + description + " – expected " + expected + " but got " + result);
    }

    @Test
    void toDuration_nullInput_throwsNullPointerException() {
        // GIVEN
        BigInteger from = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toDuration(from, converter), "Passing null should result in a NullPointerException");
    }

    @Test
    void toDuration_wrongType_Integer_throwsClassCastException() {
        // GIVEN
        Integer from = Integer.valueOf(123);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> BigIntegerConversions.toDuration(from, converter), "Providing an Integer should cause a ClassCastException");
    }

    @Test
    void toDuration_wrongType_String_throwsClassCastException() {
        // GIVEN
        String from = "12345";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> BigIntegerConversions.toDuration(from, converter), "Providing a String should cause a ClassCastException");
    }

    @Test
    void toDuration_positiveOverflow_throwsArithmeticException() {
        // GIVEN
        // (Long.MAX_VALUE seconds * 1_000_000_000) + 1 nanosecond
        BigInteger from = new BigInteger(Long.toString(Long.MAX_VALUE)).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.ONE);
        // WHEN / THEN
        assertThrows(ArithmeticException.class, () -> BigIntegerConversions.toDuration(from, converter), "Overflowing positive range should throw ArithmeticException");
    }

    @Test
    void toDuration_negativeOverflow_throwsArithmeticException() {
        // GIVEN
        // (Long.MIN_VALUE seconds * 1_000_000_000) - 1 nanosecond
        BigInteger from = new BigInteger(Long.toString(Long.MIN_VALUE)).multiply(BigInteger.valueOf(1_000_000_000L)).subtract(BigInteger.ONE);
        // WHEN / THEN
        assertThrows(ArithmeticException.class, () -> BigIntegerConversions.toDuration(from, converter), "Overflowing negative range should throw ArithmeticException");
    }
}