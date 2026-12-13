package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class DurationConversions_toMap_Test {

    @Mock
    private Converter // not used by toMap, but required by signature
    mockConverter;

    /**
     * Supplies a stream of valid {@link Duration} instances together with the
     * expected ISO‑8601 string that {@code toMap} must place under the
     * {@link MapConversions#DURATION} key.
     */
    private static Stream<Arguments> validDurationProvider() {
        return Stream.of(// zero‑second duration
        arguments(Duration.ofSeconds(0), "PT0S"), // positive duration (3 minutes 15 seconds)
        arguments(Duration.ofMinutes(3).plusSeconds(15), "PT3M15S"), // negative nanos duration (‑5 µs)
        arguments(Duration.ofNanos(-5_000), "-PT0.000005S"), // large duration spanning several days
        arguments(Duration.ofDays(10).plusHours(5).plusMinutes(30).plusSeconds(45), "PT245H30M45S"), // duration with nanosecond precision (positive)
        arguments(Duration.ofSeconds(2).plusNanos(123_456_789), "PT2.123456789S"), // duration with nanosecond precision (negative)
        arguments(Duration.ofSeconds(-2).minusNanos(123_456_789), "-PT2.123456789S"));
    }

    @Test
    void toMap_returnsMapContainingDurationString() {
        // GIVEN
        Duration duration = Duration.ofHours(5).plusMinutes(30).plusSeconds(15);
        // WHEN
        Map<String, Object> result = DurationConversions.toMap(duration, mockConverter);
        // THEN
        assertNotNull(result, "Result map should not be null");
        assertEquals(1, result.size(), "Result map should contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.DURATION), "Result map should contain the DURATION key");
        assertEquals(duration.toString(), result.get(MapConversions.DURATION), "The stored value must be the string representation of the Duration");
    }

    @Test
    void toMap_nullFrom_throwsNullPointerException() {
        // GIVEN
        Duration nullDuration = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DurationConversions.toMap(nullDuration, mockConverter), "Passing null as the source should result in a NullPointerException");
    }

    @Test
    void toMap_invalidType_throwsClassCastException() {
        // GIVEN
        Object notADuration = "PT10M";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> DurationConversions.toMap(notADuration, mockConverter), "Passing an object that is not a Duration should result in a ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] Duration: {0} → Expected map value: {1}")
    @MethodSource("validDurationProvider")
    void toMap_validDurations_returnsCorrectMap(Duration input, String expectedString) {
        // WHEN
        // converter argument is ignored by the implementation
        Map<String, Object> result = DurationConversions.toMap(input, null);
        // THEN
        assertNotNull(result, "Result map should never be null");
        assertEquals(1, result.size(), "Result map must contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.DURATION), "Result map should contain the DURATION key");
        assertEquals(expectedString, result.get(MapConversions.DURATION), "The map value must match the ISO‑8601 string of the Duration");
    }

    @Test
    void toMap_converterNonNull_hasNoEffectOnResult() {
        // GIVEN
        Duration duration = Duration.ofHours(1);
        // a real (non‑mock) instance – Converter requires a ConverterOptions argument;
        // we can satisfy the abstract class via an anonymous subclass
        Converter realConverter = new Converter(new ConverterOptions() {
        });
        // WHEN
        Map<String, Object> result = DurationConversions.toMap(duration, realConverter);
        // THEN
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("PT1H", result.get(MapConversions.DURATION), "Converter argument is ignored – the map should contain the correct string");
    }
}
