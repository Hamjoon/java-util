package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.LinkedHashMap;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class MapConversions_initMap_Test {

    /**
     * Mocked Converter – the method under test does not interact with it.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Provides a stream of test arguments extracted from the supplied JSON.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the {@code from} value to pass to {@code initMap}</li>
     *   <li>the expected value stored under the {@code "_v"} key</li>
     *   <li>a short description (used only for readability of the test name)</li>
     * </ul>
     */
    static Stream<Arguments> initMapArguments() {
        return Stream.of(// ---- basic functionality -------------------------------------------------
        arguments("sampleString", "sampleString", "non‑null String, null Converter"), arguments(null, null, "null source object, null Converter"), // ---- primitive and wrapper types ----------------------------------------
        arguments(123, 123, "Integer primitive value"), arguments(true, true, "Boolean primitive value"), arguments(12.34, 12.34, "Double primitive value"), arguments('c', 'c', "Character primitive value"), arguments((byte) 5, (byte) 5, "Byte primitive value"), arguments((short) 7, (short) 7, "Short primitive value"), arguments(9876543210L, 9876543210L, "Long primitive value"));
    }

    @Test
    void initMap_ShouldContainValueUnderVKey_ForStringInput() {
        // given
        String source = "sample string";
        // when
        Map<String, ?> result = MapConversions.initMap(source, mockConverter);
        // then
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.V), "Map must contain the key defined by MapConversions.V");
        assertEquals(source, result.get(MapConversions.V), "Stored value must be the original source object");
        // The implementation uses LinkedHashMap – verify the concrete class (optional but useful)
        assertEquals("java.util.LinkedHashMap", result.getClass().getName(), "Implementation should return a LinkedHashMap");
    }

    @Test
    void initMap_ShouldContainNullValue_ForNullInput() {
        // given
        Object source = null;
        // when
        Map<String, ?> result = MapConversions.initMap(source, mockConverter);
        // then
        assertNotNull(result, "Resulting map must not be null even when source is null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.V), "Map must contain the key defined by MapConversions.V");
        assertNull(result.get(MapConversions.V), "Stored value must be null when source is null");
    }

    @Test
    void initMap_ShouldReturnNewMapInstance_EachCall() {
        // given
        Integer first = 42;
        Integer second = 99;
        // when
        Map<String, ?> map1 = MapConversions.initMap(first, mockConverter);
        Map<String, ?> map2 = MapConversions.initMap(second, mockConverter);
        // then
        assertNotSame(map1, map2, "Each invocation should produce a distinct map instance");
        assertEquals(first, map1.get(MapConversions.V));
        assertEquals(second, map2.get(MapConversions.V));
    }

    /**
     * Verifies that {@link MapConversions#initMap(Object, Converter)} creates a
     * {@link LinkedHashMap} containing exactly one entry with the key {@link MapConversions#V}
     * and the supplied source object as the value.
     *
     * @param from          the source object passed to {@code initMap}
     * @param expectedValue the value expected to be stored under the {@code "_v"} key
     * @param description   a human‑readable description of the test case
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("initMapArguments")
    void initMap_ShouldCreateMapWithSingleEntry(Object from, Object expectedValue, String description) {
        // The method does not use the Converter, so we deliberately pass null here
        // to also cover the "null converter" scenario from the JSON.
        Map<String, ?> result = MapConversions.initMap(from, null);
        // ---- generic assertions ----------------------------------------------------
        assertNotNull(result, "Resulting map must never be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.V), "Map must contain the key defined by MapConversions.V");
        assertEquals(expectedValue, result.get(MapConversions.V), "Stored value must match the supplied source object");
        // ---- implementation‑specific assertion (optional but useful) ---------------
        assertEquals(LinkedHashMap.class, result.getClass(), "Implementation should be a LinkedHashMap");
    }
}
