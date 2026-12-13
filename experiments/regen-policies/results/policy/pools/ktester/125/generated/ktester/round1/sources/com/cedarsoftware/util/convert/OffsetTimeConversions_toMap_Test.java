package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class OffsetTimeConversions_toMap_Test {

    /**
     * The (mocked) Converter that will be passed to the method under test.
     */
//     @Mock
    private static Converter converter;

    /**
     * Minimal stub for {@link Converter}.  The real class has many methods,
     * but they are irrelevant for the {@code toMap} implementation, which never
     * invokes the converter.  An empty subclass is sufficient.
     */
//     private static class MockConverter extends Converter {
        // No additional behavior – this class exists solely to satisfy the type system.
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static mock reference.
        converter = null;
    }

    /**
     * Supplies the arguments for {@link #toMap_validInputs_returnsExpectedMap}.
     */
    private static Stream<Arguments> validInputProvider() {
        // case 1 – normal UTC time, converter is null
        OffsetTime utc = OffsetTime.of(12, 30, 45, 0, ZoneOffset.UTC);
        String utcString = utc.toString();
        // case 2 – offset with nanoseconds, custom (dummy) converter
        OffsetTime offset = OffsetTime.of(23, 59, 59, 999_999_999, ZoneOffset.ofHoursMinutes(5, 30));
        String offsetString = offset.toString();
        // a Mockito mock of Converter – the implementation is irrelevant
        Converter dummyConverter = Mockito.mock(Converter.class);
        return Stream.of(Arguments.of(utc, null, utcString), Arguments.of(offset, dummyConverter, offsetString));
    }

    @Test
    void toMap_returnsMapWithTimeKeyAndStringValue() {
        // GIVEN – an OffsetTime instance
        OffsetTime offsetTime = OffsetTime.of(12, 34, 56, 0, ZoneOffset.UTC);
        // WHEN – the static conversion method is invoked
        Map<String, Object> result = OffsetTimeConversions.toMap(offsetTime, null);
        // THEN – the map contains exactly one entry with the correct key and value
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.TIME), "Map must contain the TIME key");
        assertEquals(offsetTime.toString(), result.get(MapConversions.TIME), "Value associated with TIME key must be the OffsetTime string representation");
    }

    @Test
    void toMap_throwsClassCastExceptionWhenSourceIsNotOffsetTime() {
        // GIVEN – an object that is NOT an OffsetTime
        Object notAnOffsetTime = "2023-01-01T12:00:00Z";
        // WHEN / THEN – a ClassCastException is expected
        assertThrows(ClassCastException.class, () -> OffsetTimeConversions.toMap(notAnOffsetTime, null), "Calling toMap with a non‑OffsetTime source should throw ClassCastException");
    }

    /**
     * Verifies that a non‑null {@link OffsetTime} is converted into a map
     * containing a single entry with key {@link MapConversions#TIME}
     * and the ISO‑8601 string representation of the time.
     *
     * <p>The test is parameterized to cover both a {@code null} converter
     * and a custom converter implementation – the converter is ignored by the
     * method, so the output must be identical.</p>
     */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("validInputProvider")
    void toMap_validInputs_returnsExpectedMap(OffsetTime from, Converter providedConverter, String expectedString) {
        // WHEN – invoke the static conversion method
        Map<String, Object> result = OffsetTimeConversions.toMap(from, providedConverter);
        // THEN – the map must contain exactly one entry with the correct key/value
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.TIME), "Map must contain the TIME key");
        assertEquals(expectedString, result.get(MapConversions.TIME), "Value associated with TIME key must be the OffsetTime string representation");
    }

    @Test
    void toMap_nullFrom_throwsNullPointerException() {
        // GIVEN – a null source object
        Object nullSource = null;
        // WHEN / THEN – the cast succeeds (produces null) but the subsequent
        // toString() call throws NullPointerException.
        assertThrows(NullPointerException.class, () -> OffsetTimeConversions.toMap(nullSource, null), "Calling toMap with a null source should throw NullPointerException");
    }

    @Test
    void toMap_invalidType_throwsClassCastException() {
        // GIVEN – an object that is not an OffsetTime
        Object notAnOffsetTime = "Just a String";
        // WHEN / THEN – a ClassCastException is expected
        assertThrows(ClassCastException.class, () -> OffsetTimeConversions.toMap(notAnOffsetTime, null), "Calling toMap with a non‑OffsetTime source should throw ClassCastException");
    }
}