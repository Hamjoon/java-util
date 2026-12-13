package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DurationConversions_toMap_Test {

    /**
     * Converter used for the calls – the implementation does not use it, but the method requires a non‑null instance.
     */
    private static Converter converter;

    /**
     * Mocked {@link ConverterOptions} required to construct a {@link Converter}.
     */
    @Mock
    private static ConverterOptions mockOptions;

    /**
     * Converter used for the majority of the calls – the implementation does not use it,
     *  but the method signature requires a non‑null instance.
     */
    private static Converter defaultConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Stub the options so that the Converter constructor does not fail.
        when(mockOptions.getConverterOverrides()).thenReturn(new HashMap<>());
        defaultConverter = new Converter(mockOptions);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Stub the options so that the Converter constructor does not fail.
        when(mockOptions.getConverterOverrides()).thenReturn(new HashMap<>());
        defaultConverter = new Converter(mockOptions);
        // alias – tests may use either name.
        converter = defaultConverter;
    }

//     static Stream<Arguments> typicalValuesProvider() {
//         return // Positive duration with both seconds and nanos set
//         Stream.// Positive duration with both seconds and nanos set
//         of(// Zero duration
//         Arguments.of(Duration.ofSeconds(10, 500), null, 10L, 500), // Maximum long seconds with maximum nanos
//         Arguments.of(Duration.ofSeconds(0, 0), null, 0L, 0), Arguments.of(Duration.ofSeconds(Long.MAX_VALUE, 999_999_999), null, Long.MAX_VALUE, 999_999_999));
//     }

    @Test
    void toMap_returnsMapWithSecondsAndNanos_forPositiveDuration() {
        // given
        Duration duration = Duration.ofSeconds(123, 456);
        // when
        Map<String, Object> result = DurationConversions.toMap(duration, defaultConverter);
        // then
        assertNotNull(result, "Resulting map must not be null");
        assertTrue(result instanceof CompactLinkedMap, "Result should be a CompactLinkedMap");
        assertEquals(2, result.size(), "Map should contain exactly two entries");
        assertEquals(123L, result.get("seconds"));
        assertEquals(456, result.get("nanos"));
    }

    @Test
    void toMap_returnsMapWithSecondsAndNanos_forNegativeDuration() {
        // given – Duration normalises the values internally
        Duration duration = Duration.ofSeconds(-5, -200);
        // when
        Map<String, Object> result = DurationConversions.toMap(duration, defaultConverter);
        // then
        assertNotNull(result);
        assertEquals(duration.getSeconds(), result.get("seconds"));
        assertEquals(duration.getNano(), result.get("nanos"));
    }

    @Test
    void toMap_throwsClassCastException_whenInputIsNotDuration() {
        // given
        Object notADuration = "I am not a Duration";
        // when / then
        assertThrows(ClassCastException.class, () -> DurationConversions.toMap(notADuration, defaultConverter));
    }

    /**
     * Negative duration where nanos are also negative – Duration normalizes.
     */
    @Test
    void toMap_negativeAndNormalizedValues() {
        // Duration.ofSeconds(-5).plusNanos(-500) normalises to -6 seconds + 999_999_500 nanos
        Duration input = Duration.ofSeconds(-5).plusNanos(-500);
        Map<String, Object> result = DurationConversions.toMap(input, null);
        assertEquals(-6L, result.get("seconds"));
        assertEquals(999_999_500, result.get("nanos"));
    }

    /**
     * Null and invalid inputs – expect exceptions.
     */
    @Test
    void toMap_nullFrom_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> DurationConversions.toMap(null, null));
    }

    @Test
    void toMap_invalidFrom_throwsClassCastException() {
        assertThrows(ClassCastException.class, () -> DurationConversions.toMap("not a duration", null));
    }

    /**
     * Non‑null converter (unused) – behaviour identical to null converter.
     */
    @Test
    void toMap_nonNullConverterUnused() {
        // any non‑null instance – the method must ignore it
        Converter dummy = new Converter(mockOptions);
        Duration input = Duration.ofSeconds(3, 250);
        Map<String, Object> result = DurationConversions.toMap(input, dummy);
        assertEquals(3L, result.get("seconds"));
        assertEquals(250, result.get("nanos"));
    }

    /**
     * Duration with seconds only (no nanos).
     */
    @Test
    void toMap_secondsOnly() {
        Duration input = Duration.ofSeconds(5);
        Map<String, Object> result = DurationConversions.toMap(input, null);
        assertEquals(5L, result.get("seconds"));
        assertEquals(0, result.get("nanos"));
    }

    /**
     * Positive nanos only – seconds should be zero.
     */
    @Test
    void toMap_positiveNanosOnly() {
        Duration input = Duration.ofNanos(123_456_789);
        Map<String, Object> result = DurationConversions.toMap(input, null);
        assertEquals(0L, result.get("seconds"));
        assertEquals(123_456_789, result.get("nanos"));
    }

    /**
     * Negative nanos only – Duration normalizes to seconds=-1, nanos=876543211.
     */
    @Test
    void toMap_negativeNanosOnly_normalized() {
        Duration input = Duration.ofNanos(-123_456_789);
        Map<String, Object> result = DurationConversions.toMap(input, null);
        assertEquals(-1L, result.get("seconds"));
        assertEquals(876_543_211, result.get("nanos"));
    }

    /**
     * Negative seconds with zero nanos.
     */
    @Test
    void toMap_negativeSecondsZeroNanos() {
        Duration input = Duration.ofSeconds(-5);
        Map<String, Object> result = DurationConversions.toMap(input, null);
        assertEquals(-5L, result.get("seconds"));
        assertEquals(0, result.get("nanos"));
    }

    /**
     * Minimum long seconds – edge case.
     */
    @Test
    void toMap_minimumLongSeconds() {
        Duration input = Duration.ofSeconds(Long.MIN_VALUE);
        Map<String, Object> result = DurationConversions.toMap(input, null);
        assertEquals(Long.MIN_VALUE, result.get("seconds"));
        assertEquals(0, result.get("nanos"));
    }

    /**
     * Verify the concrete map implementation type.
     */
    @Test
    void toMap_returnsCompactLinkedMapInstance() {
        Duration input = Duration.ofSeconds(1, 1);
        Map<String, Object> result = DurationConversions.toMap(input, null);
        assertTrue(result instanceof CompactLinkedMap, "Returned map should be an instance of CompactLinkedMap");
    }

    /**
     * Converter that throws if any method is invoked – ensures toMap does not use it.
     */
    @Test
    void toMap_converterUnused_exceptionThrowingStub() {
        // Create a mock Converter that throws on any interaction.
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("Should not be called");
        });
        Duration input = Duration.ofSeconds(2, 250);
        // The method should complete without touching the converter.
        Map<String, Object> result = DurationConversions.toMap(input, throwingConverter);
        assertEquals(2L, result.get("seconds"));
        assertEquals(250, result.get("nanos"));
    }
}