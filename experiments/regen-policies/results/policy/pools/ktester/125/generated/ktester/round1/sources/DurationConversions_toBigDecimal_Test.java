package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.Duration;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DurationConversions_toBigDecimal_Test {

    /**
     * Shared {@link Converter} instance – the method does not use it, but a non‑null value is required.
     */
    private static Converter sharedConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use default options; the converter itself is not exercised by the method under test.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        ConverterOptions options = new ConverterOptions() {
        };
        sharedConverter = new Converter(options);
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up.
        sharedConverter = null;
    }

    /**
     * Helper to build the expected {@link BigDecimal} from seconds and nanos.
     */
    private static BigDecimal expectedFrom(Duration d) {
        // seconds part as whole number
        BigDecimal seconds = BigDecimal.valueOf(d.getSeconds());
        // nanos part as a fraction of a second (scale 9)
        BigDecimal nanos = BigDecimal.valueOf(d.getNano(), 9);
        return seconds.add(nanos);
    }

    /**
     * Supplies the arguments for {@link #toBigDecimal_validDurations}.
     */
    private static Stream<Arguments> provideValidDurations() {
        return Stream.of(// Zero duration
        Arguments.of(Duration.ofSeconds(0), "0"), // Positive duration with nanosecond fraction (5.25 seconds)
        Arguments.of(Duration.ofSeconds(5, 250_000_000), "5.25"), // Negative duration normalised to -3.5 seconds
        Arguments.of(Duration.ofSeconds(-3, -500_000_000), "-3.5"), // Maximum long seconds plus maximal nanoseconds
        Arguments.of(Duration.ofSeconds(Long.MAX_VALUE, 999_999_999), "9223372036854775807.999999999"), // Pure nanosecond duration (0.123456789 seconds)
        Arguments.of(Duration.ofNanos(123_456_789), "0.123456789"));
    }

    /**
     * Supplies the arguments for {@link #toBigDecimal_exceptionScenarios}.
     */
    private static Stream<Arguments> provideExceptionScenarios() {
        return Stream.of(// Null 'from' argument leads to NullPointerException when casting
        Arguments.of(null, NullPointerException.class), // Incompatible type (String) leads to ClassCastException during cast to Duration
        Arguments.of("not a duration", ClassCastException.class));
    }

    @Test
    void toBigDecimal_WithPositiveSecondsAndNanos() {
        // given
        // 5.25 seconds
        Duration duration = Duration.ofSeconds(5, 250_000_000);
        BigDecimal expected = expectedFrom(duration);
        // when
        BigDecimal result = DurationConversions.toBigDecimal(duration, sharedConverter);
        // then
        assertEquals(0, expected.compareTo(result), () -> "Expected " + expected + " but got " + result);
    }

    @Test
    void toBigDecimal_WithZeroDuration() {
        // given
        Duration duration = Duration.ZERO;
        // should be 0
        BigDecimal expected = expectedFrom(duration);
        // when
        BigDecimal result = DurationConversions.toBigDecimal(duration, sharedConverter);
        // then
        assertEquals(0, expected.compareTo(result), () -> "Expected zero BigDecimal but got " + result);
    }

    @Test
    void toBigDecimal_WithNegativeSecondsAndNanos() {
        // given
        // Duration normalises negative nanos, so we use a negative adjustment that results in -3.5 seconds
        Duration duration = Duration.ofSeconds(-3, -500_000_000);
        // should be -3.5
        BigDecimal expected = expectedFrom(duration);
        // when
        BigDecimal result = DurationConversions.toBigDecimal(duration, sharedConverter);
        // then
        assertEquals(0, expected.compareTo(result), () -> "Expected " + expected + " but got " + result);
    }

    @Test
    void toBigDecimal_WithLargeValues() {
        // given
        // a large but safe number of seconds
        long seconds = Long.MAX_VALUE / 1_000_000L;
        int nanos = 999_999_999;
        Duration duration = Duration.ofSeconds(seconds, nanos);
        BigDecimal expected = expectedFrom(duration);
        // when
        BigDecimal result = DurationConversions.toBigDecimal(duration, sharedConverter);
        // then
        assertEquals(0, expected.compareTo(result), () -> "Large value conversion failed. Expected " + expected + " but got " + result);
    }

    /**
     * Parameterized test that covers all valid duration scenarios defined in the JSON
     * test case group {@code toBigDecimal_validDurations}.
     *
     * Each argument consists of:
     *   – a {@link Duration} instance to convert,
     *   – the expected decimal representation as a {@link String}.
     *
     * The test asserts that the {@link BigDecimal} returned by the method matches the
     * expected value (using {@code compareTo} to ignore scale differences).
     */
    @ParameterizedTest(name = "[{index}] duration={0}, expected={1}")
    @MethodSource("provideValidDurations")
    void toBigDecimal_validDurations(Duration duration, String expectedString) {
        // given – expected value constructed from the string literal
        BigDecimal expected = new BigDecimal(expectedString);
        // when – invoke the method under test (converter argument is irrelevant, pass null)
        BigDecimal result = DurationConversions.toBigDecimal(duration, null);
        // then – compare numerically; a result of 0 indicates equality irrespective of scale
        assertEquals(0, expected.compareTo(result), () -> "Expected " + expected + " but got " + result);
    }

    /**
     * Parameterized test that verifies the method throws the expected exception
     * for each erroneous input defined in the JSON test case group
     * {@code toBigDecimal_exceptionScenarios}.
     *
     * The {@code from} argument is passed unchanged; the {@code converter}
     * argument is again {@code null} because it is not used.
     */
    @ParameterizedTest(name = "[{index}] from={0} → throws {1}")
    @MethodSource("provideExceptionScenarios")
    void toBigDecimal_exceptionScenarios(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> DurationConversions.toBigDecimal(from, null), () -> "Expected exception " + expectedException.getSimpleName() + " for input: " + from);
    }
}
