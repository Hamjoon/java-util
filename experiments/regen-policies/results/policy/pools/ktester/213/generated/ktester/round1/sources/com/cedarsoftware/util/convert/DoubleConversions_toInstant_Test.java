package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.DateTimeException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toInstant_Test {

    // shared for all test methods
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class now requires a ConverterOptions instance.
        // Using a default‑constructed options object provides the standard behaviour.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        converter = null;
    }

    /**
     * Supplies the successful test cases.
     *
     * <p>All values are supplied as {@link Object} because the method signature
     * accepts {@code Object}.  The JSON cases use {@code Double} values,
     * {@code Double.NaN}, and the special constant {@code Double.POSITIVE_INFINITY}
     * (which is covered in the exception group).</p>
     *
     * @return a stream of arguments for {@link #toInstant_validValues(Object, String)}
     */
    private static Stream<Arguments> validCases() {
        return Stream.of(// Whole positive double – zero nanos
        Arguments.of(10.0, "1970-01-01T00:00:10Z"), // Positive double with .5 fraction – 500,000,000 nanos
        Arguments.of(1.5, "1970-01-01T00:00:01.500000000Z"), // Fractional part rounds up to next whole second
        Arguments.of(1.9999999996, "1970-01-01T00:00:02Z"), // Very small fractional part that rounds to 1 nanosecond
        Arguments.of(1.0000000005, "1970-01-01T00:00:01.000000001Z"), // Whole negative double – epoch seconds before the epoch
        Arguments.of(-3.0, "1969-12-31T23:59:57Z"), // Negative double with fractional part – normalized instant
        Arguments.of(-1.5, "1969-12-31T23:59:58.500000000Z"), // Zero value – epoch instant
        Arguments.of(0.0, "1970-01-01T00:00:00Z"), // NaN – casts to double, (long)NaN == 0, nanos == 0
        Arguments.of(Double.NaN, "1970-01-01T00:00:00Z"));
    }

    /**
     * Supplies the exceptional test cases.
     *
     * @return a stream of arguments for {@link #toInstant_exceptions(Object, Class)}
     */
    private static Stream<Arguments> exceptionCases() {
        return Stream.of(// Null source – unboxing a null Double triggers NPE
        Arguments.of(null, NullPointerException.class), // Wrong type – String cannot be cast to Double
        Arguments.of("not a double", ClassCastException.class), // Wrong type – Integer cannot be cast to Double
        Arguments.of(42, ClassCastException.class), // Wrong type – generic Object cannot be cast to Double
        Arguments.of(new Object(), ClassCastException.class), // Positive infinity – out‑of‑range instant
        Arguments.of(Double.POSITIVE_INFINITY, DateTimeException.class), // Negative infinity – out‑of‑range instant
        Arguments.of(Double.NEGATIVE_INFINITY, DateTimeException.class));
    }

    @Test
    void toInstant_positiveDoubleWithFraction() {
        // 123 seconds + 0.456789012 fraction
        Double source = 123.456789012;
        Instant expected = Instant.ofEpochSecond(123, Math.round(0.456789012 * 1_000_000_000L));
        Instant actual = DoubleConversions.toInstant(source, converter);
        assertEquals(expected, actual, "Instant should match seconds and rounded nanos");
    }

    @Test
    void toInstant_negativeDouble() {
        // -42 seconds and -0.75 fraction → -43 seconds + 250_000_000 nanos
        Double source = -42.75;
        Instant expected = Instant.ofEpochSecond(-42, Math.round((-0.75) * 1_000_000_000L));
        Instant actual = DoubleConversions.toInstant(source, converter);
        assertEquals(expected, actual, "Negative double should be correctly normalised");
    }

    @Test
    void toInstant_zero() {
        Double source = 0.0;
        Instant expected = Instant.ofEpochSecond(0, 0);
        Instant actual = DoubleConversions.toInstant(source, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toInstant_roundingCausesSecondOverflow() {
        // 1.9999999995 seconds → 1 second + 0.9999999995 fraction
        // Rounded nanos = 1_000_000_000 → overflow to next second.
        Double source = 1.9999999995;
        long seconds = (long) source.doubleValue();
        long nanos = Math.round((source - seconds) * 1_000_000_000L);
        Instant expected = Instant.ofEpochSecond(seconds, nanos);
        Instant actual = DoubleConversions.toInstant(source, converter);
        assertEquals(expected, actual);
        assertEquals(2L, actual.getEpochSecond(), "Overflow should increase the epoch second");
        assertEquals(0L, actual.getNano(), "Overflow should reset nanos to zero");
    }

    @Test
    void toInstant_largeValue() {
        // close to Long.MAX_VALUE seconds (for sanity)
        Double source = 9_223_372_036_854.775807;
        long seconds = (long) source.doubleValue();
        long nanos = Math.round((source - seconds) * 1_000_000_000L);
        Instant expected = Instant.ofEpochSecond(seconds, nanos);
        Instant actual = DoubleConversions.toInstant(source, converter);
        assertEquals(expected, actual);
    }

    /**
     * Parameterized test covering all successful conversion scenarios
     * described in the JSON test case list.
     *
     * @param from         the source object passed to {@code toInstant}
     * @param expectedIso  the expected ISO‑8601 representation of the resulting {@link Instant}
     */
    @ParameterizedTest(name = "[{index}] toInstant({0}) => {1}")
    @MethodSource("validCases")
    void toInstant_validValues(Object from, String expectedIso) {
        Instant expected = Instant.parse(expectedIso);
        Instant actual = DoubleConversions.toInstant(from, converter);
        assertEquals(expected, actual, () -> "Instant produced from " + from + " should be " + expectedIso);
    }

    /**
     * Parameterized test covering all error conditions described in the JSON
     * test case list.  Each case asserts that the expected exception type is
     * thrown.
     *
     * @param from               the source object passed to {@code toInstant}
     * @param expectedException  the class of the exception that should be thrown
     */
    @ParameterizedTest(name = "[{index}] toInstant({0}) throws {1}")
    @MethodSource("exceptionCases")
    void toInstant_exceptions(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> DoubleConversions.toInstant(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }

    @Test
    void toInstant_positiveDoubleWithFraction_manual() {
        Double source = 123.456789012;
        Instant expected = Instant.ofEpochSecond(123, Math.round(0.456789012 * 1_000_000_000L));
        Instant actual = DoubleConversions.toInstant(source, converter);
        assertEquals(expected, actual, "Instant should match seconds and rounded nanos");
    }

    @Test
    void toInstant_negativeDouble_manual() {
        Double source = -42.75;
        Instant expected = Instant.ofEpochSecond(-42, Math.round((-0.75) * 1_000_000_000L));
        Instant actual = DoubleConversions.toInstant(source, converter);
        assertEquals(expected, actual, "Negative double should be correctly normalised");
    }

    @Test
    void toInstant_roundingCausesSecondOverflow_manual() {
        Double source = 1.9999999995;
        long seconds = (long) source.doubleValue();
        long nanos = Math.round((source - seconds) * 1_000_000_000L);
        Instant expected = Instant.ofEpochSecond(seconds, nanos);
        Instant actual = DoubleConversions.toInstant(source, converter);
        assertEquals(expected, actual);
        assertEquals(2L, actual.getEpochSecond(), "Overflow should increase the epoch second");
        assertEquals(0L, actual.getNano(), "Overflow should reset nanos to zero");
    }
}