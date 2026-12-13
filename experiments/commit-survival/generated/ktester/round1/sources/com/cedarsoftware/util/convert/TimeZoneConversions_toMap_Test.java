package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import java.util.TimeZone;
import static com.cedarsoftware.util.convert.MapConversions.ZONE;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimeZoneConversions_toMap_Test {

    @Mock
    private Converter // not used by the method, but required by signature
    mockConverter;

    private static Stream<Arguments> validTimeZoneProvider() {
        return Stream.of(// UTC – the canonical UTC zone
        Arguments.of(TimeZone.getTimeZone("UTC"), "UTC", "Converts a standard UTC TimeZone to a map; verifies ZONE key with value \"UTC\""), // America/New_York – a typical non‑UTC zone
        Arguments.of(TimeZone.getTimeZone("America/New_York"), "America/New_York", "Converts a non‑UTC TimeZone and checks that the ID is preserved"), // Empty ID – TimeZone.getTimeZone(\"\") falls back to \"GMT\"
        Arguments.of(TimeZone.getTimeZone(""), "GMT", "Empty ID falls back to the default \"GMT\" ID"));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// Null reference – should cause NullPointerException when getID() is invoked
        Arguments.of(null, NullPointerException.class, "Passing a null TimeZone reference should cause NullPointerException"), // Object that is not a TimeZone – unchecked cast triggers ClassCastException
        Arguments.of(new Object(), ClassCastException.class, "Providing a non‑TimeZone object should result in ClassCastException"));
    }

    @Test
    void toMap_returnsMapContainingZoneId() {
        // given
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        // when
        Map<String, Object> result = TimeZoneConversions.toMap(tz, mockConverter);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertTrue(result instanceof CompactLinkedMap, "Result should be a CompactLinkedMap");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertEquals(tz.getID(), result.get(ZONE), "Map should contain the correct zone ID");
    }

    @Test
    void toMap_throwsClassCastException_whenObjectIsNotTimeZone() {
        // given
        Object notATimeZone = new Object();
        // when / then
        assertThrows(ClassCastException.class, () -> TimeZoneConversions.toMap(notATimeZone, mockConverter), "Passing a non‑TimeZone object should result in ClassCastException");
    }

    /**
     * Parameterised test that checks the map returned for a variety of
     * {@link TimeZone} instances.  The expected map should contain exactly
     * one entry with key {@code ZONE} and the correct zone ID as value.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validTimeZoneProvider")
    void toMap_returnsCorrectMapForValidTimeZone(TimeZone tz, String expectedId, String description) {
        // when
        Map<String, Object> result = TimeZoneConversions.toMap(tz, mockConverter);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertTrue(result instanceof CompactLinkedMap, "Result should be an instance of CompactLinkedMap");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertEquals(expectedId, result.get(ZONE), "Map should contain the correct zone ID");
    }

    /**
     * Parameterised test that verifies the method throws the expected
     * exception when the input is {@code null} or not a {@link TimeZone}.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidInputProvider")
    void toMap_throwsExpectedExceptionForInvalidInput(Object from, Class<? extends Throwable> expectedException, String description) {
        // when / then
        assertThrows(expectedException, () -> TimeZoneConversions.toMap(from, mockConverter), description);
    }
}
