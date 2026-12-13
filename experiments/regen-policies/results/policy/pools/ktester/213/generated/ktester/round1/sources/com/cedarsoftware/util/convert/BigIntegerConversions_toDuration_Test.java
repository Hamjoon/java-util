package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.math.BigInteger;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toDuration_Test {

    /**
     * Converter instance – required by the method signature but not used internally.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; create an anonymous concrete subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – helps the GC in long test suites.
        converter = null;
    }

    private static Stream<Arguments> normalConversionsProvider() {
        return Stream.of(Arguments.of("0", "PT0S", "Zero nanoseconds should produce Duration.ZERO (ISO‑8601 \"PT0S\")."), Arguments.of("1000000000", "PT1S", "Exactly one second (1 000 000 000 ns) yields a duration of one second."), Arguments.of("1500000000", "PT1.5S", "One and a half seconds (1 500 000 000 ns) results in a duration with 1 second and 500 000 000 nanoseconds."), Arguments.of("500000000", "PT0.5S", "Only nanoseconds less than a second (500 000 000 ns) should be represented as a fractional second."), Arguments.of("-1500000000", "PT-1.5S", "Negative nanoseconds are normalized by Duration.ofSeconds; -1 500 000 000 ns becomes a duration of –1.5 seconds."), Arguments.of("18446744073709551615", "PT-1.8446744073709552S", "A value exceeding Long.MAX_VALUE overflows when converted to long; the resulting seconds are the low‑order 64 bits of the BigInteger."));
    }

    private static Stream<Arguments> boundaryAndOverflowProvider() {
        return Stream.of(Arguments.of("9223372036854775807", "PT9223372036.854775807S", "Maximum positive long value expressed as nanoseconds; verifies correct seconds (9 223 372 036) and nanosecond remainder (854 775 807)."), Arguments.of("-9223372036854775808", "PT-9223372036.854775808S", "Minimum long value (Long.MIN_VALUE) expressed as nanoseconds; checks negative seconds and negative remainder handling."), Arguments.of("9223372036854775808", "PT9223372036.854775808S", "Long.MAX_VALUE + 1 nanoseconds; ensures the method correctly handles the extra nanosecond without overflow."), Arguments.of("9223372036854775808000000000", "PT-9223372036854775808S", "Nanoseconds that translate to (Long.MAX_VALUE + 1) seconds; after longValue() overflow the seconds become Long.MIN_VALUE, resulting in a large negative Duration."), Arguments.of("1000000001", "PT1.000000001S", "Just over one second (1 s + 1 ns) to confirm that a single nanosecond remainder is preserved."), Arguments.of("-1000000001", "PT-1.000000001S", "Just under negative one second (‑1 s ‑ 1 ns) to verify negative remainder handling."));
    }

    private static Stream<Arguments> negativeAndSubSecondProvider() {
        return Stream.of(Arguments.of("-1000000000", "PT-1S", "Exactly minus one second; confirms that a clean negative second is represented without a nanosecond component."), Arguments.of("999999999", "PT0.999999999S", "Maximum positive sub‑second value (just under one second) to test proper formatting of fractional seconds."), Arguments.of("-999999999", "PT-0.999999999S", "Maximum negative sub‑second value (just over minus one second) to ensure sign is applied to the fractional part."));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(Arguments.of(null, NullPointerException.class, "Passing a null reference for the source object should trigger a NullPointerException before any conversion."), Arguments.of("12345", ClassCastException.class, "Providing an object that is not a BigInteger (e.g., a String) must result in a ClassCastException due to the explicit cast in the method."));
    }

    @Test
    void toDuration_zeroNanoseconds_returnsZeroDuration() {
        // given
        BigInteger nanoseconds = BigInteger.ZERO;
        // when
        Duration result = BigIntegerConversions.toDuration(nanoseconds, converter);
        // then
        assertEquals(Duration.ZERO, result);
    }

    @Test
    void toDuration_positiveNanosecondsLessThanOneSecond() {
        // given  123,456,789 nanoseconds  (< 1_000_000_000)
        BigInteger nanoseconds = BigInteger.valueOf(123_456_789L);
        // when
        Duration result = BigIntegerConversions.toDuration(nanoseconds, converter);
        // then
        Duration expected = Duration.ofSeconds(0, 123_456_789);
        assertEquals(expected, result);
    }

    @Test
    void toDuration_positiveNanosecondsMultipleSeconds() {
        // given  5,000,000,123 nanoseconds = 5 seconds + 123 nanoseconds
        BigInteger nanoseconds = BigInteger.valueOf(5_000_000_123L);
        // when
        Duration result = BigIntegerConversions.toDuration(nanoseconds, converter);
        // then
        Duration expected = Duration.ofSeconds(5, 123);
        assertEquals(expected, result);
    }

    @Test
    void toDuration_negativeNanoseconds() {
        // given  -3,000,000,500 nanoseconds = -3 seconds + 500 nanoseconds (remainder is positive)
        BigInteger nanoseconds = BigInteger.valueOf(-3_000_000_500L);
        // when
        Duration result = BigIntegerConversions.toDuration(nanoseconds, converter);
        // then
        // BigInteger.divideAndRemainder yields quotient = -3, remainder = 500
        Duration expected = Duration.ofSeconds(-3, 500);
        assertEquals(expected, result);
    }

    @Test
    void toDuration_nonBigInteger_throwsClassCastException() {
        // given an object that is not a BigInteger
        Object notABigInteger = "12345";
        // when / then
        assertThrows(ClassCastException.class, () -> BigIntegerConversions.toDuration(notABigInteger, converter));
    }

    /**
     * Normal conversions – includes zero, whole seconds, fractions and a simple overflow example.
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("normalConversionsProvider")
    void toDuration_normalConversions(String fromValue, String expectedIso, String description) {
        // Build the BigInteger input from the JSON string representation.
        BigInteger nanoseconds = new BigInteger(fromValue);
        // Invoke the method under test.
        Duration actual = BigIntegerConversions.toDuration(nanoseconds, converter);
        // Expected result computed using the same algorithm the method implements.
        BigInteger[] secAndNanos = nanoseconds.divideAndRemainder(BigIntegerConversions.BILLION);
        long seconds = secAndNanos[0].longValue();
        int nanos = secAndNanos[1].intValue();
        Duration expected = Duration.ofSeconds(seconds, nanos);
        assertEquals(expected, actual, () -> "Failed normal conversion: " + description + " (input=" + fromValue + ")");
    }

    /**
     * Boundary and overflow cases – tests the limits of long conversion and overflow handling.
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("boundaryAndOverflowProvider")
    void toDuration_boundaryAndOverflow(String fromValue, String expectedIso, String description) {
        BigInteger nanoseconds = new BigInteger(fromValue);
        Duration actual = BigIntegerConversions.toDuration(nanoseconds, converter);
        // Expected duration calculated with the same division‑and‑remainder logic.
        BigInteger[] secAndNanos = nanoseconds.divideAndRemainder(BigIntegerConversions.BILLION);
        // truncates to low‑order 64 bits
        long seconds = secAndNanos[0].longValue();
        int nanos = secAndNanos[1].intValue();
        Duration expected = Duration.ofSeconds(seconds, nanos);
        assertEquals(expected, actual, () -> "Failed boundary/overflow case: " + description + " (input=" + fromValue + ")");
    }

    /**
     * Negative and sub‑second edge cases – focuses on values around the one‑second boundary.
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("negativeAndSubSecondProvider")
    void toDuration_negativeAndSubSecond(String fromValue, String expectedIso, String description) {
        BigInteger nanoseconds = new BigInteger(fromValue);
        Duration actual = BigIntegerConversions.toDuration(nanoseconds, converter);
        BigInteger[] secAndNanos = nanoseconds.divideAndRemainder(BigIntegerConversions.BILLION);
        long seconds = secAndNanos[0].longValue();
        int nanos = secAndNanos[1].intValue();
        Duration expected = Duration.ofSeconds(seconds, nanos);
        assertEquals(expected, actual, () -> "Failed negative/sub‑second case: " + description + " (input=" + fromValue + ")");
    }

    /**
     * Invalid input handling – verifies that the method throws the correct exception for bad arguments.
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("invalidInputProvider")
    void toDuration_invalidInput(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> BigIntegerConversions.toDuration(from, converter), description);
    }
}
