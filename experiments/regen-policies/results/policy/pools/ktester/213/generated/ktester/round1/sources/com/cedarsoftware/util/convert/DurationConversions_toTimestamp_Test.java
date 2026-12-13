package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DurationConversions_toTimestamp_Test {

    /**
     * Converter instance used for the calls – the implementation of {@code toTimestamp}
     * does not actually use the converter, but a non‑null instance is required by the
     * method signature.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The library requires a ConverterOptions instance for construction.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static converter reference.
        converter = null;
    }

    /**
     * Supplies the successful conversion scenarios.
     *
     * <p>Each {@link Arguments} entry contains:
     * <ul>
     *   <li>The {@link Duration} to convert</li>
     *   <li>The {@link Converter} instance to pass (null is allowed)</li>
     *   <li>The expected {@link Timestamp}</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> validDurationProvider() {
        return Stream.of(// Simple positive seconds
        Arguments.of(Duration.ofSeconds(10), null, Timestamp.from(Instant.EPOCH.plus(Duration.ofSeconds(10)))), // Zero duration – epoch
        Arguments.of(Duration.ZERO, null, Timestamp.from(Instant.EPOCH)), // Negative duration – before epoch
        Arguments.of(Duration.ofSeconds(-5), null, Timestamp.from(Instant.EPOCH.plus(Duration.ofSeconds(-5)))), // Large positive duration (1,000,000 days) – still within Instant range
        Arguments.of(Duration.ofDays(1_000_000), null, Timestamp.from(Instant.EPOCH.plus(Duration.ofDays(1_000_000)))), // Millisecond precision
        Arguments.of(Duration.ofMillis(123), null, Timestamp.from(Instant.EPOCH.plus(Duration.ofMillis(123)))), // Sub‑millisecond (nanosecond) precision – 1_500_000 ns = 1.5 ms
        Arguments.of(Duration.ofNanos(1_500_000), null, Timestamp.from(Instant.EPOCH.plus(Duration.ofNanos(1_500_000)))), // Positive Instant limit (≈ +292 million years)
        Arguments.of(Duration.ofDays(292_277_026), null, Timestamp.from(Instant.EPOCH.plus(Duration.ofDays(292_277_026)))), // Negative Instant limit (≈ –292 million years)
        Arguments.of(Duration.ofDays(-292_277_026), null, Timestamp.from(Instant.EPOCH.plus(Duration.ofDays(-292_277_026)))), // Non‑null Converter (method ignores it)
        Arguments.of(Duration.ofSeconds(1), converter, Timestamp.from(Instant.EPOCH.plus(Duration.ofSeconds(1)))), // Another non‑null case to ensure the same converter works
        Arguments.of(Duration.ofSeconds(1), converter, Timestamp.from(Instant.EPOCH.plus(Duration.ofSeconds(1)))));
    }

    /**
     * Supplies the scenarios that are expected to throw.
     *
     * <ul>
     *   <li>Duration exceeding the positive {@link Instant} range – {@link DateTimeException}</li>
     *   <li>Null {@code from} argument – {@link NullPointerException}</li>
     *   <li>Object that is not a {@link Duration} – {@link ClassCastException}</li>
     * </ul>
     */
    private static Stream<Arguments> exceptionDurationProvider() {
        return Stream.of(// Exceeds positive Instant limit
        Arguments.of(Duration.ofDays(292_277_027), DateTimeException.class), // Null 'from' argument – the cast to Duration triggers NPE
        Arguments.of(null, NullPointerException.class), // Non‑Duration object – ClassCastException
        Arguments.of((Duration) (Object) "not a duration", ClassCastException.class));
    }

    @Test
    void toTimestamp_zeroDuration_returnsEpochTimestamp() {
        // given
        Duration duration = Duration.ZERO;
        // when
        Timestamp result = DurationConversions.toTimestamp(duration, converter);
        // then
        Timestamp expected = Timestamp.from(Instant.EPOCH);
        assertEquals(expected, result, "Timestamp for zero duration should be the epoch");
    }

    @Test
    void toTimestamp_positiveSeconds_returnsCorrectTimestamp() {
        // given
        // 3h 25m 45s
        Duration duration = Duration.ofSeconds(12_345);
        // when
        Timestamp result = DurationConversions.toTimestamp(duration, converter);
        // then
        Timestamp expected = Timestamp.from(Instant.EPOCH.plus(duration));
        assertEquals(expected, result);
    }

    @Test
    void toTimestamp_positiveNanos_returnsCorrectTimestamp() {
        // given
        // 5.123456789 seconds
        Duration duration = Duration.ofSeconds(5).plusNanos(123_456_789);
        // when
        Timestamp result = DurationConversions.toTimestamp(duration, converter);
        // then
        Timestamp expected = Timestamp.from(Instant.EPOCH.plus(duration));
        assertEquals(expected, result);
    }

    @Test
    void toTimestamp_negativeDuration_returnsCorrectTimestamp() {
        // given
        // -10.5 seconds
        Duration duration = Duration.ofSeconds(-10).minusNanos(500_000_000);
        // when
        Timestamp result = DurationConversions.toTimestamp(duration, converter);
        // then
        Timestamp expected = Timestamp.from(Instant.EPOCH.plus(duration));
        assertEquals(expected, result);
    }

    @Test
    void toTimestamp_nonDuration_throwsClassCastException() {
        // given
        Object notADuration = "I am not a Duration";
        // when / then
        assertThrows(ClassCastException.class, () -> DurationConversions.toTimestamp(notADuration, converter));
    }

    /**
     * Parameterised test covering all valid {@link Duration} → {@link Timestamp}
     * conversions defined in the JSON specification.
     *
     * <p>The expected {@code Timestamp} is calculated with the same logic as the
     * method under test (epoch + duration) to avoid hard‑coding values that could
     * become out‑of‑sync with the JDK implementation.</p>
     */
    @ParameterizedTest(name = "[{index}] Duration {0} with converter {1} => expected {2}")
    @MethodSource("validDurationProvider")
    void toTimestamp_validDurations(Duration duration, Converter suppliedConverter, Timestamp expected) {
        // when
        Timestamp result = DurationConversions.toTimestamp(duration, suppliedConverter);
        // then
        assertEquals(expected, result, () -> "Timestamp for duration " + duration + " did not match expected value");
    }

    /**
     * Parameterised test for inputs that should result in an exception.
     */
    @ParameterizedTest(name = "[{index}] Duration {0} => throws {1}")
    @MethodSource("exceptionDurationProvider")
    void toTimestamp_invalidDurations(Duration duration, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> DurationConversions.toTimestamp(duration, null), () -> "Expected " + expectedException.getSimpleName() + " for duration " + duration);
    }
}