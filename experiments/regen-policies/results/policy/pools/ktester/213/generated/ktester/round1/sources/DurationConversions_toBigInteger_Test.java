package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DurationConversions_toBigInteger_Test {

    /**
     * Shared Converter instance – the method under test does not actually use it,
     *  but providing a real instance mirrors typical usage and ensures no NPEs.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions instance.
        // Using the default constructor of ConverterOptions provides the standard configuration.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static resources if any (none in this case)
        converter = null;
    }

//     private static Stream<Arguments> validDurationProvider() {
//         return Stream.of(// Positive duration: 10 seconds + 123,456,789 nanos
//         Arguments.of(Duration.ofSeconds(10, 123_456_789), null, "10123456789", "Positive duration: 10 seconds and 123,456,789 nanoseconds"), // Zero duration
//         Arguments.of(Duration.ZERO, null, "0", "Zero duration should produce a BigInteger value of 0"), // Negative duration: -3 seconds and -500 nanos
//         Arguments.of(Duration.ofSeconds(-3, -500), null, "-3000000500", "Negative duration with seconds = -3 and nanoseconds = -500"), // Very large duration: Long.MAX_VALUE seconds + 999,999,999 nanos
//         Arguments.of(Duration.ofSeconds(Long.MAX_VALUE, 999_999_999), null, "9223372036854775807999999999", "Maximum long seconds plus maximum nanos – exceeds 64‑bit range"), // Non‑null converter (unused by the method)
//         Arguments.of(Duration.ofSeconds(1, 0), new Converter(new ConverterOptions()), "1000000000", "Converter argument is non‑null but unused"));
//     }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// Null 'from' argument – NPE when method tries to call getSeconds()
        Arguments.of(null, null, NullPointerException.class, "Passing a null 'from' argument should cause NullPointerException"), // Object that is not a Duration – ClassCastException at the cast
        Arguments.of("not a duration", null, ClassCastException.class, "Providing an object that is not a Duration should result in ClassCastException"));
    }

    @Test
    void toBigInteger_positiveDuration() {
        // 2 seconds + 250,000,000 nanoseconds  => 2_250_000_000 nanoseconds
        Duration duration = Duration.ofSeconds(2, 250_000_000);
        BigInteger expected = BigInteger.valueOf(2L).multiply(BigIntegerConversions.BILLION).add(BigInteger.valueOf(250_000_000L));
        BigInteger actual = DurationConversions.toBigInteger(duration, converter);
        assertEquals(expected, actual, "Positive duration conversion to BigInteger failed");
    }

    @Test
    void toBigInteger_zeroDuration() {
        // 0 seconds, 0 nanos
        Duration duration = Duration.ZERO;
        BigInteger expected = BigInteger.ZERO;
        BigInteger actual = DurationConversions.toBigInteger(duration, converter);
        assertEquals(expected, actual, "Zero duration conversion to BigInteger failed");
    }

    @Test
    void toBigInteger_negativeDuration() {
        // -5 seconds and -500 nanoseconds => -5_000_000_500 nanoseconds
        Duration duration = Duration.ofSeconds(-5, -500);
        BigInteger expected = BigInteger.valueOf(-5L).multiply(BigIntegerConversions.BILLION).add(BigInteger.valueOf(-500L));
        BigInteger actual = DurationConversions.toBigInteger(duration, converter);
        assertEquals(expected, actual, "Negative duration conversion to BigInteger failed");
    }

    @Test
    void toBigInteger_largeDuration() {
        // Use Long.MAX_VALUE seconds + 999,999,999 nanos – this exceeds the range of long when expressed in nanoseconds
        Duration duration = Duration.ofSeconds(Long.MAX_VALUE, 999_999_999);
        BigInteger expected = BigInteger.valueOf(Long.MAX_VALUE).multiply(BigIntegerConversions.BILLION).add(BigInteger.valueOf(999_999_999L));
        BigInteger actual = DurationConversions.toBigInteger(duration, converter);
        assertEquals(expected, actual, "Large duration conversion to BigInteger failed");
    }

    @Test
    void toBigInteger_nullConverter_isHandled() {
        // The method does not use the converter, so passing null should still work
        Duration duration = Duration.ofSeconds(1, 1);
        BigInteger expected = BigInteger.ONE.multiply(BigIntegerConversions.BILLION).add(BigInteger.ONE);
        BigInteger actual = DurationConversions.toBigInteger(duration, null);
        assertEquals(expected, actual, "Conversion with null converter should succeed");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validDurationProvider")
    void toBigInteger_validDurations(Duration from, Converter conv, String expectedStr, String description) {
        // Expected value as BigInteger (the test data already provides the exact string)
        BigInteger expected = new BigInteger(expectedStr);
        // Invoke the method under test
        BigInteger actual = DurationConversions.toBigInteger(from, conv);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidInputProvider")
    void toBigInteger_invalidInputs(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
        // The cast to Duration inside the method should trigger the expected exception
        assertThrows(expectedException, () -> DurationConversions.toBigInteger(from, conv), description);
    }
}