package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class DurationConversions_toMap_Test {

    /**
     * A mock {@link Converter} – the implementation of {@code toMap} does not use it,
     *  but it is required by the method signature.
     */
    @Mock
    Converter mockConverter;

    /**
     * A simple non‑null {@link Converter} implementation used in one test case.
     */
//     private static final class DummyConverter extends Converter {
        // No behavior needed for the tests.
    }

    /**
     * Supplies all valid {@link Duration} test cases defined in the JSON specification.
     */
    private static Stream<Arguments> validDurationProvider() {
        return Stream.of(// toMap_validDurations
        Arguments.of("Zero duration (null converter)", Duration.ofSeconds(0, 0), 0L, 0), Arguments.of("Positive duration with seconds and nanos", Duration.ofSeconds(10, 500_000_000), 10L, 500_000_000), Arguments.of("Negative duration (seconds only)", Duration.ofSeconds(-5), -5L, 0), Arguments.of("Maximum long seconds with max nanos", Duration.ofSeconds(Long.MAX_VALUE, 999_999_999), Long.MAX_VALUE, 999_999_999), Arguments.of("Positive seconds with non‑null Converter", Duration.ofSeconds(3, 0), 3L, 0), // toMap_normalizationCases
        Arguments.of("Positive seconds with negative nanos (normalizes)", Duration.ofSeconds(1, -500_000_000), 0L, 500_000_000), Arguments.of("Zero seconds with exactly one billion nanos (rolls over)", Duration.ofSeconds(0, 1_000_000_000), 1L, 0), Arguments.of("Zero seconds with -1 nanos (normalizes to -1 sec)", Duration.ofSeconds(0, -1), -1L, 999_999_999), Arguments.of("Negative seconds with positive nanos (no overflow)", Duration.ofSeconds(-1, 999_999_999), -1L, 999_999_999), // toMap_boundaryLongValues
        Arguments.of("Minimum long seconds", Duration.ofSeconds(Long.MIN_VALUE, 0), Long.MIN_VALUE, 0), // Duration.ofNanos(Long.MAX_VALUE) normalizes to seconds = floor(Long.MAX_VALUE / 1_000_000_000)
        // and nanos = remainder.
        Arguments.of("Maximum long nanoseconds", Duration.ofNanos(Long.MAX_VALUE), Math.floorDiv(Long.MAX_VALUE, 1_000_000_000L), (int) (Long.MAX_VALUE % 1_000_000_000L)));
    }

    @Test
    @DisplayName("toMap returns a map with correct seconds and nanos for a positive Duration")
    void testToMapPositiveDuration() {
        // GIVEN
        Duration duration = Duration.ofSeconds(12_345L, 678_000_000L);
        // WHEN
        Map<String, Object> result = DurationConversions.toMap(duration, mockConverter);
        // THEN
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(2, result.size(), "Map should contain exactly two entries");
        assertTrue(result.containsKey("seconds"), "Map should contain key 'seconds'");
        assertTrue(result.containsKey("nanos"), "Map should contain key 'nanos'");
        assertEquals(12_345L, result.get("seconds"));
        assertEquals(678_000_000, result.get("nanos"));
    }

    @Test
    @DisplayName("toMap returns correct values for a negative Duration")
    void testToMapNegativeDuration() {
        // GIVEN
        // -10.5 seconds expressed with a negative nano adjustment
        Duration duration = Duration.ofSeconds(-10L, -500_000_000);
        // WHEN
        Map<String, Object> result = DurationConversions.toMap(duration, mockConverter);
        // THEN
        assertNotNull(result);
        // Duration normalizes the values: -10 sec - 0.5 sec => -11 sec + 0.5 sec
        assertEquals(-11L, result.get("seconds"));
        assertEquals(500_000_000, result.get("nanos"));
    }

    @Test
    @DisplayName("toMap works with zero Duration")
    void testToMapZeroDuration() {
        // GIVEN
        Duration duration = Duration.ZERO;
        // WHEN
        Map<String, Object> result = DurationConversions.toMap(duration, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(0L, result.get("seconds"));
        assertEquals(0, result.get("nanos"));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validDurationProvider")
    @DisplayName("toMap returns correct seconds and nanos for various Duration instances")
    void testToMapValidDurations(String description, Duration input, long expectedSeconds, int expectedNanos) {
        // WHEN
        Map<String, Object> result = DurationConversions.toMap(input, mockConverter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(2, result.size(), "Map should contain exactly two entries");
        assertEquals(expectedSeconds, result.get("seconds"), "Seconds value does not match for case: " + description);
        assertEquals(expectedNanos, result.get("nanos"), "Nanos value does not match for case: " + description);
    }

    @Test
    @DisplayName("toMap throws NullPointerException when 'from' is null")
    void testToMapNullFrom() {
        // GIVEN
        Object nullFrom = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DurationConversions.toMap(nullFrom, mockConverter), "Expected NullPointerException when 'from' argument is null");
    }

    @Test
    @DisplayName("toMap throws ClassCastException when 'from' is not a Duration")
    void testToMapInvalidFromType() {
        // GIVEN
        Object notADuration = "not a duration";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> DurationConversions.toMap(notADuration, mockConverter), "Expected ClassCastException when 'from' is not a Duration");
    }
}