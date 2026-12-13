package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;

// keep the extension from the template (no mocks used here)
@ExtendWith(MockitoExtension.class)
class MapUtilities_getMapStructureString_Test {

    /**
     * Verify that a {@code null} argument returns the literal string "null".
     */
    @Test
    void shouldReturnNullStringWhenMapIsNull() {
        assertEquals("null", MapUtilities.getMapStructureString(null));
    }

    /**
     * Verify that a plain {@link HashMap} is reported by its simple class name.
     */
    @Test
    void shouldReportSimpleHashMap() {
        Map<String, Integer> map = new HashMap<>();
        assertEquals("HashMap", MapUtilities.getMapStructureString(map));
    }

    /**
     * Verify that a {@link LinkedHashMap} is reported by its simple class name.
     */
    @Test
    void shouldReportSimpleLinkedHashMap() {
        Map<String, String> map = new LinkedHashMap<>();
        assertEquals("LinkedHashMap", MapUtilities.getMapStructureString(map));
    }

    /**
     * Verify that a {@link TreeMap}, which implements {@link java.util.NavigableMap},
     * appends the "(NavigableMap)" suffix.
     */
    @Test
    void shouldReportNavigableMapSuffix() {
        Map<String, String> map = new TreeMap<>();
        assertEquals("TreeMap(NavigableMap)", MapUtilities.getMapStructureString(map));
    }

    /**
     * Verify that the method correctly walks through a wrapper map such as
     * {@link CaseInsensitiveMap} or {@link TrackingMap} when they are present.
     * The library ships with these classes; they both expose a {@code getWrappedMap()}
     * method that returns the underlying map.  The test creates a {@code TrackingMap}
     * around a {@code HashMap} and checks that the structure string reflects the
     * wrapper followed by the wrapped map's class name.
     */
    @Test
    void shouldUnwrapTrackingMap() {
        // The library provides TrackingMap – it has a public constructor that accepts a map.
        Map<String, String> inner = new HashMap<>();
        TrackingMap<String, String> wrapper = new TrackingMap<>(inner);
        // Expected: "TrackingMap -> HashMap"
        assertEquals("TrackingMap -> HashMap", MapUtilities.getMapStructureString(wrapper));
    }

    /**
     * Verify that a {@link CaseInsensitiveMap} is unwrapped in the same way.
     */
    @Test
    void shouldUnwrapCaseInsensitiveMap() {
        // The library provides CaseInsensitiveMap – it also accepts a map in its constructor.
        Map<String, String> inner = new HashMap<>();
        CaseInsensitiveMap<String, String> wrapper = new CaseInsensitiveMap<>(inner);
        // Expected: "CaseInsensitiveMap -> HashMap"
        assertEquals("CaseInsensitiveMap -> HashMap", MapUtilities.getMapStructureString(wrapper));
    }

    /**
     * CompactMap handling – when the logical value type is {@code MAP}
     * but the internal {@code val} field does **not** hold a {@link Map},
     * the method attempts a cast and a {@link ClassCastException} is thrown.
     */
    @Test
    void shouldThrowClassCastExceptionWhenCompactMapValIsNotMap() throws Exception {
        // Create a real CompactMap instance (public no‑arg constructor exists in the library)
        CompactMap<String, String> real = new CompactMap<>();
        // Spy the instance so we can stub methods while keeping the real field layout.
        CompactMap<String, String> compact = Mockito.spy(real);
        // Stub getLogicalValueType() to return MAP so the code follows the MAP branch.
        Mockito.doReturn(CompactMap.LogicalValueType.MAP).when(compact).getLogicalValueType();
        // Stub getOrdering() – the exact value is not important for this test.
        Mockito.doReturn("INSERT").when(compact).getOrdering();
        // Force the private field 'val' to hold a non‑Map value (a plain String).
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);
        valField.set(compact, "not a map");
        // The method should now throw a ClassCastException when it tries to cast the String to Map.
        assertThrows(ClassCastException.class, () -> MapUtilities.getMapStructureString(compact));
    }

    /**
     * CompactMap handling – when the logical value type is {@code MAP}
     * and the internal {@code val} field holds a genuine {@link Map},
     * the method should continue traversal and report the nested map class name.
     */
    @Test
    void shouldReportNestedMapWhenCompactMapValIsMap() throws Exception {
        CompactMap<String, String> real = new CompactMap<>();
        CompactMap<String, String> compact = Mockito.spy(real);
        Mockito.doReturn(CompactMap.LogicalValueType.MAP).when(compact).getLogicalValueType();
        Mockito.doReturn("INSERT").when(compact).getOrdering();
        Map<String, Integer> inner = new HashMap<>();
        // Set the private 'val' field to the inner map.
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);
        valField.set(compact, inner);
        // Expected structure: CompactMap(ordering) -> HashMap
        assertEquals("CompactMap(INSERT) -> HashMap", MapUtilities.getMapStructureString(compact));
    }

    /**
     * Cycle detection – a CompactMap whose {@code val} field points to itself.
     * The method should detect the cycle and emit a "CYCLE -> CompactMap" token.
     */
    @Test
    void shouldDetectCycleInMapStructure() throws Exception {
        CompactMap<String, String> real = new CompactMap<>();
        CompactMap<String, String> compact = Mockito.spy(real);
        Mockito.doReturn(CompactMap.LogicalValueType.MAP).when(compact).getLogicalValueType();
        Mockito.doReturn("INSERT").when(compact).getOrdering();
        // Make the map reference itself.
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);
        valField.set(compact, compact);
        // Expected: first the CompactMap description, then the cycle marker.
        String expected = "CompactMap(INSERT) -> CYCLE -> CompactMap";
        assertEquals(expected, MapUtilities.getMapStructureString(compact));
    }
}
