package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TrackingMap_toString_Test {

    @Mock
    private Map<String, Integer> // mock used for delegation test
    mockMap;

    private TrackingMap<String, Integer> trackingMapWithMock;

    private static class CustomToStringMap<K, V> extends HashMap<K, V> {

        @Override
        public String toString() {
            return "CustomMapString";
        }
    }

    private static class ExplodingMap<K, V> extends HashMap<K, V> {

        @Override
        public String toString() {
            throw new RuntimeException("Exploded!");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a TrackingMap that wraps the mocked map before each test
        trackingMapWithMock = new TrackingMap<>(mockMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep tests independent
        reset(mockMap);
    }

    private static Stream<Arguments> nullKeyValueProvider() {
        return Stream.of(Arguments.of(new HashMap<String, String>() {

            {
                put(null, null);
            }
        }, "{null=null}"), Arguments.of(new HashMap<String, String>() {

            {
                put(null, "valueOnly");
            }
        }, "{null=valueOnly}"), Arguments.of(new HashMap<String, String>() {

            {
                put("keyOnly", null);
            }
        }, "{keyOnly=null}"));
    }

    @Test
    void toString_ShouldDelegateToInternalMap_ToString() {
        // GIVEN – the mock map will return a predefined string when toString() is called
        when(mockMap.toString()).thenReturn("mockedMapString");
        // WHEN – calling toString() on the TrackingMap
        String result = trackingMapWithMock.toString();
        // THEN – the result should be exactly what the internal map returned
        assertEquals("mockedMapString", result);
        // Verify that the internal map's toString() was indeed invoked
        verify(mockMap, times(1)).toString();
    }

    @Test
    void toString_ShouldReturnBackingMapString_ForRealMap() {
        // GIVEN – a real backing map with known contents
        Map<String, Integer> realMap = new HashMap<>();
        realMap.put("apple", 1);
        realMap.put("banana", 2);
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(realMap);
        // WHEN – calling toString() on the TrackingMap
        String trackingMapString = trackingMap.toString();
        // THEN – it should equal the backing map's toString()
        assertEquals(realMap.toString(), trackingMapString);
    }

    @Test
    void toString_ShouldHandleEmptyBackingMap() {
        // GIVEN – an empty backing map
        Map<String, Integer> emptyMap = new HashMap<>();
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(emptyMap);
        // WHEN – calling toString()
        String result = trackingMap.toString();
        // THEN – the string representation should match the empty map's toString()
        assertEquals(emptyMap.toString(), result);
        // standard empty map representation
        assertEquals("{}", result);
    }

    @Test
    void toString_SingleEntry_ShouldReturnExactMapString() {
        // GIVEN – a map with a single entry
        Map<String, String> map = new HashMap<>();
        map.put("key1", "value1");
        TrackingMap<String, String> trackingMap = new TrackingMap<>(map);
        // WHEN
        String result = trackingMap.toString();
        // THEN – the string must match the backing map's representation
        assertEquals("{key1=value1}", result);
    }

    @Test
    void toString_MultipleEntries_OrderIndependent() {
        // GIVEN – a map with three distinct entries (order not guaranteed)
        // deterministic insertion order for setup
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(map);
        // WHEN
        String result = trackingMap.toString();
        // THEN – verify that all key=value pairs are present and braces are correct
        assertTrue(result.startsWith("{") && result.endsWith("}"), "Result should start with '{' and end with '}'");
        assertAll(() -> assertTrue(result.contains("a=1")), () -> assertTrue(result.contains("b=2")), () -> assertTrue(result.contains("c=3")));
    }

    @ParameterizedTest(name = "{index}: map={0}")
    @MethodSource("nullKeyValueProvider")
    void toString_NullKeyOrValue_StandardRepresentation(Map<String, String> backingMap, String expected) {
        // GIVEN – a TrackingMap wrapping a map that contains null keys/values
        TrackingMap<String, String> trackingMap = new TrackingMap<>(backingMap);
        // WHEN
        String result = trackingMap.toString();
        // THEN – the string must match the expected Java‑Map representation
        assertEquals(expected, result);
    }

    @Test
    void toString_CustomInternalMap_ShouldReturnOverriddenString() {
        // GIVEN – a map whose toString() is overridden
        CustomToStringMap<String, Integer> customMap = new CustomToStringMap<>();
        customMap.put("x", 42);
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(customMap);
        // WHEN
        String result = trackingMap.toString();
        // THEN – the overridden string is returned unchanged
        assertEquals("CustomMapString", result);
    }

    @Test
    void toString_DynamicUpdates_ReflectsCurrentState() {
        // GIVEN – an initially empty TrackingMap
        TrackingMap<String, String> trackingMap = new TrackingMap<>(new HashMap<>());
        // WHEN – put a single entry
        trackingMap.put("dynamicKey", "dynamicValue");
        String afterPut = trackingMap.toString();
        // THEN – the string reflects the newly added entry
        assertEquals("{dynamicKey=dynamicValue}", afterPut);
        // WHEN – remove the entry
        trackingMap.remove("dynamicKey");
        String afterRemove = trackingMap.toString();
        // THEN – the map is empty again
        assertEquals("{}", afterRemove);
    }

    @Test
    void toString_InternalMapThrowsRuntimeException_ShouldPropagate() {
        // GIVEN – a map whose toString() throws an exception
        ExplodingMap<String, Integer> explodingMap = new ExplodingMap<>();
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(explodingMap);
        // WHEN / THEN – the exception propagates unchanged
        RuntimeException thrown = assertThrows(RuntimeException.class, trackingMap::toString);
        assertEquals("Exploded!", thrown.getMessage());
    }
}
