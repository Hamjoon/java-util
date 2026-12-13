package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import com.cedarsoftware.util.CompactLinkedMap;

@ExtendWith(MockitoExtension.class)
class OffsetTimeConversions_toMap_Test {

    /**
     * A mock {@link Converter} – the method under test does not use it, but it must be supplied.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Supplies all valid test cases described in the JSON input.
     */
//     private static Stream<Arguments> validInputProvider() {
//         // a simple, non‑null Converter instance (does nothing)
//         // <-- use a concrete Converter instance
//         Converter dummyConverter = new Converter();
//         return Stream.of(// Valid inputs – simple case, null converter
//         arguments(OffsetTime.parse("10:15:30+01:00"), null, "10:15:30+01:00", "Simple OffsetTime with null converter"), // Valid inputs – non‑null dummy converter (does nothing)
//         arguments(OffsetTime.parse("23:59:59.999999999-05:00"), dummyConverter, "23:59:59.999999999-05:00", "OffsetTime with dummy non‑null converter"), // Boundary offset: midnight UTC (zero offset) – toString() yields "00:00Z"
//         arguments(OffsetTime.parse("00:00Z"), null, "00:00Z", "Midnight UTC (zero offset) representation"), // Maximum positive offset (+18:00) with nanosecond precision
//         arguments(OffsetTime.parse("23:59:59.999999999+18:00"), null, "23:59:59.999999999+18:00", "Maximum positive offset with full nanosecond precision"), // Minimum negative offset (-12:00) without nanoseconds
//         arguments(OffsetTime.parse("12:00-12:00"), null, "12:00-12:00", "Minimum negative offset without nanoseconds"), // Zero offset representation: explicit +00:00 is rendered as 'Z'
//         arguments(OffsetTime.parse("01:02:03+00:00"), null, "01:02:03Z", "Explicit +00:00 should be rendered as 'Z'"), // Non‑null Converter (dummy) – should still succeed
//         arguments(OffsetTime.parse("15:30:45+02:00"), dummyConverter, "15:30:45+02:00", "Non‑null Converter (dummy) should be ignored"));
//     }

    /**
     * Supplies all invalid test cases described in the JSON input.
     */
    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// Null 'from' argument – cast to OffsetTime yields NPE on toString()
        arguments(null, null, NullPointerException.class, "Null 'from' should result in NullPointerException"), // Wrong type – a LocalDateTime instance triggers ClassCastException
        arguments(java.time.LocalDateTime.now(), null, ClassCastException.class, "Non‑OffsetTime object should trigger ClassCastException"));
    }

    @Test
    void toMap_returnsMapWithTimeKeyAndStringValue() {
        // GIVEN
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 0, ZoneOffset.ofHours(2));
        // WHEN
        Map<String, Object> result = OffsetTimeConversions.toMap(offsetTime, mockConverter);
        // THEN
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result instanceof CompactLinkedMap, "Implementation should be CompactLinkedMap");
        assertEquals(offsetTime.toString(), result.get(MapConversions.TIME), "Map value for TIME key must be the OffsetTime's ISO‑8601 string");
    }

    @Test
    void toMap_withNullConverter_stillProducesCorrectMap() {
        // GIVEN
        OffsetTime offsetTime = OffsetTime.now();
        // WHEN
        Map<String, Object> result = OffsetTimeConversions.toMap(offsetTime, null);
        // THEN
        assertNotNull(result);
        assertEquals(offsetTime.toString(), result.get(MapConversions.TIME));
    }

    @Test
    void toMap_withNonOffsetTimeObject_throwsClassCastException() {
        // GIVEN
        Object notAnOffsetTime = "2023-01-01T12:00:00+01:00";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> OffsetTimeConversions.toMap(notAnOffsetTime, mockConverter), "Passing a non‑OffsetTime object should result in ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validInputProvider")
    void toMap_validInputs_returnExpectedMap(OffsetTime from, Converter converter, String expectedValue, String description) {
        // WHEN
        Map<String, Object> result = OffsetTimeConversions.toMap(from, converter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry for key " + MapConversions.TIME);
        assertTrue(result instanceof CompactLinkedMap, "Implementation should be CompactLinkedMap");
        assertEquals(expectedValue, result.get(MapConversions.TIME), "Map value for TIME key must match OffsetTime.toString()");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("invalidInputProvider")
    void toMap_invalidInputs_throwsExpectedException(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        // WHEN / THEN
        assertThrows(expectedException, () -> OffsetTimeConversions.toMap(from, converter), description);
    }
}