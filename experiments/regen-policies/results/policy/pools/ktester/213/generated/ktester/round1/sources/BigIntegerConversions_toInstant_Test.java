package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.DateTimeException;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toInstant_Test {

    @Mock
    private Converter // not used by toInstant, but required by signature
    converter;

    /**
     * Supplies all normal (non‑exception) test cases extracted from the JSON.
     * Each entry contains the nanoseconds as a decimal string and the expected
     * ISO‑8601 representation of the resulting {@link Instant}.
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// group: toInstant conversion tests
        arguments("0", "1970-01-01T00:00:00Z"), arguments("500000000", "1970-01-01T00:00:00.500Z"), arguments("1000000000", "1970-01-01T00:00:01Z"), arguments("1234567890123456789", "2009-02-13T23:31:30.123456789Z"), arguments("-500000000", "1969-12-31T23:59:59.500Z"), arguments("-2000000000", "1969-12-31T23:59:58Z"), // group: toInstant additional edge cases
        arguments("1", "1970-01-01T00:00:00.000000001Z"), arguments("-1", "1969-12-31T23:59:59.999999999Z"), arguments("5000000000", "1970-01-01T00:00:05Z"), arguments("-2500000000", "1969-12-31T23:59:57.500Z"));
    }

    /**
     * Supplies all cases that are expected to result in an exception.
     * The first argument is the raw {@code Object} that will be passed to the
     * method (either a {@link BigInteger}, {@code null}, or a {@link String}),
     * and the second argument is the expected exception class.
     */
    private static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(// Values that exceed Instant's epoch‑second limits
        arguments(new BigInteger("9223372036854775807000000000"), DateTimeException.class), arguments(new BigInteger("-9223372036854775808000000000"), DateTimeException.class), // Null argument – the cast to BigInteger triggers NPE
        arguments(null, NullPointerException.class), // Wrong type – casting a String to BigInteger triggers ClassCastException
        arguments("notABigInteger", ClassCastException.class));
    }

    @Test
    void toInstant_convertsPositiveNanosecondsCorrectly() {
        // given
        // 1 sec + 500,000,000 ns
        BigInteger nanoseconds = BigInteger.valueOf(1_500_000_000L);
        // when
        Instant result = BigIntegerConversions.toInstant(nanoseconds, converter);
        // then
        Instant expected = Instant.ofEpochSecond(1, 500_000_000);
        assertEquals(expected, result, "Instant should represent 1.5 seconds since epoch");
    }

    @Test
    void toInstant_convertsZeroNanosecondsToEpoch() {
        // given
        BigInteger nanoseconds = BigInteger.ZERO;
        // when
        Instant result = BigIntegerConversions.toInstant(nanoseconds, converter);
        // then
        Instant expected = Instant.EPOCH;
        assertEquals(expected, result, "Zero nanoseconds must map to the epoch");
    }

    @Test
    void toInstant_convertsNegativeNanosecondsCorrectly() {
        // given
        // -1 sec - 500,000,000 ns
        BigInteger nanoseconds = BigInteger.valueOf(-1_500_000_000L);
        // when
        Instant result = BigIntegerConversions.toInstant(nanoseconds, converter);
        // then
        // Java's Instant normalises negative nanos, so -1 sec -500_000_000 ns becomes -2 sec +500_000_000 ns
        Instant expected = Instant.ofEpochSecond(-2, 500_000_000);
        assertEquals(expected, result, "Negative nanoseconds must be normalised correctly");
    }

    @Test
    void toInstant_handlesLargeNanosecondsBeyondIntRange() {
        // given
        // 5,000 seconds = 5_000_000_000_000 nanoseconds
        BigInteger nanoseconds = BigInteger.valueOf(5_000L).multiply(BigIntegerConversions.BILLION);
        // when
        Instant result = BigIntegerConversions.toInstant(nanoseconds, converter);
        // then
        Instant expected = Instant.ofEpochSecond(5_000L, 0);
        assertEquals(expected, result, "Large whole‑second values should be handled correctly");
    }

    /**
     * Valid conversions where the expected result is an {@link Instant}.
     */
    @ParameterizedTest(name = "[{index}] toInstant({0}) → {1}")
    @MethodSource("validConversionProvider")
    void toInstant_convertsCorrectly(String nanosecondsStr, String expectedIso) {
        // Arrange
        BigInteger nanoseconds = new BigInteger(nanosecondsStr);
        Instant expected = Instant.parse(expectedIso);
        // Act
        Instant actual = BigIntegerConversions.toInstant(nanoseconds, converter);
        // Assert
        assertEquals(expected, actual, () -> "Conversion of " + nanosecondsStr + " ns should yield " + expectedIso);
    }

    /**
     * Conversions that are expected to throw a specific exception.
     */
    @ParameterizedTest(name = "[{index}] toInstant({0}) throws {1}")
    @MethodSource("exceptionConversionProvider")
    void toInstant_throwsExpectedException(Object from, Class<? extends Throwable> expectedException) {
        // Act & Assert
        assertThrows(expectedException, () -> BigIntegerConversions.toInstant(from, converter), () -> "Calling toInstant with " + from + " should throw " + expectedException.getSimpleName());
    }
}
