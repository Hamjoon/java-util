package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TrackingMap_getWrappedMap_Test {

    private TrackingMap<String, Integer> trackingMap;

    private Map<String, Integer> backingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh backing map and TrackingMap for each test
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental cross‑test state
        trackingMap = null;
        backingMap = null;
    }

    private static Stream<Map<String, Integer>> provideDifferentMapImplementations() {
        // LinkedHashMap with known order
        Map<String, Integer> linked = new LinkedHashMap<>();
        linked.put("first", 1);
        linked.put("second", 2);
        // TreeMap with custom comparator (reverse order)
        Comparator<String> reverse = Comparator.reverseOrder();
        Map<String, Integer> tree = new TreeMap<>(reverse);
        tree.put("a", 10);
        tree.put("b", 20);
        return Stream.of(linked, tree);
    }

    @Test
    @DisplayName("getWrappedMap returns the exact map supplied to the constructor")
    void testGetWrappedMapReturnsOriginal() {
        assertSame(backingMap, trackingMap.getWrappedMap(), "The wrapped map should be the same instance passed to the constructor");
    }

    @Test
    @DisplayName("setWrappedMap changes the reference returned by getWrappedMap")
    void testSetWrappedMapUpdatesReference() {
        Map<String, Integer> newMap = new LinkedHashMap<>();
        newMap.put("x", 42);
        trackingMap.setWrappedMap(newMap);
        assertSame(newMap, trackingMap.getWrappedMap(), "After setWrappedMap, getWrappedMap must return the newly supplied map");
    }

    @Test
    @DisplayName("Modifications through the wrapped map are reflected in the TrackingMap")
    void testModificationThroughWrappedMapAffectsTrackingMap() {
        // Populate via TrackingMap API
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);
        // Obtain the underlying map and modify it directly
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();
        wrapped.put("c", 3);
        // Verify that TrackingMap sees the change
        assertEquals(3, trackingMap.get("c"));
        assertEquals(3, wrapped.size());
    }

    @Test
    @DisplayName("getWrappedMap works with a CaseInsensitiveMap backing implementation")
    void testGetWrappedMapWithCaseInsensitiveMap() {
        TrackingMap<String, Object> ciTrackingMap = new TrackingMap<>(new CaseInsensitiveMap<>());
        assertTrue(ciTrackingMap.getWrappedMap() instanceof CaseInsensitiveMap, "Wrapped map should be an instance of CaseInsensitiveMap");
    }

    @Test
    @DisplayName("Constructor throws IllegalArgumentException when given a null map")
    void testConstructorNullThrows() {
        assertThrows(IllegalArgumentException.class, () -> new TrackingMap<>(null), "Creating a TrackingMap with a null backing map must throw IllegalArgumentException");
    }

    @Test
    @DisplayName("setWrappedMap with non‑empty HashMap returns the same instance")
    void testSetWrappedMapNonEmptyHashMap() {
        Map<String, Integer> nonEmpty = new HashMap<>();
        nonEmpty.put("one", 1);
        nonEmpty.put("two", 2);
        trackingMap.setWrappedMap(nonEmpty);
        Map<String, Integer> result = trackingMap.getWrappedMap();
        assertSame(nonEmpty, result, "Returned map should be the exact instance supplied via setWrappedMap");
        assertEquals(2, result.size(), "Returned map should retain its original size");
    }

    @Test
    @DisplayName("setWrappedMap with empty HashMap returns the same empty instance")
    void testSetWrappedMapEmptyHashMap() {
        Map<String, Integer> empty = new HashMap<>();
        trackingMap.setWrappedMap(empty);
        Map<String, Integer> result = trackingMap.getWrappedMap();
        assertSame(empty, result, "Returned map should be the exact empty instance supplied");
        assertTrue(result.isEmpty(), "Returned map should be empty (size 0)");
    }

    @Test
    @DisplayName("setWrappedMap(null) propagates NullPointerException")
    void testSetWrappedMapNullThrows() {
        assertThrows(NullPointerException.class, () -> trackingMap.setWrappedMap(null), "Setting a null wrapped map must throw NullPointerException");
    }

    @Test
    @DisplayName("After clear(), getWrappedMap returns the original map now empty")
    void testGetWrappedMapAfterClear() {
        // Populate the map first
        Map<String, Integer> original = new HashMap<>();
        original.put("a", 10);
        original.put("b", 20);
        trackingMap.setWrappedMap(original);
        // Clear via TrackingMap API
        trackingMap.clear();
        Map<String, Integer> result = trackingMap.getWrappedMap();
        assertSame(original, result, "The underlying map reference must stay the same after clear()");
        assertTrue(result.isEmpty(), "The underlying map should be empty after clear()");
    }

    @Test
    @DisplayName("External modification of the wrapped map is visible through TrackingMap")
    void testExternalModificationReflectedInTrackingMap() {
        Map<String, Integer> newMap = new HashMap<>();
        trackingMap.setWrappedMap(newMap);
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();
        wrapped.put("externalKey", 99);
        assertEquals(99, trackingMap.get("externalKey"), "Value added directly to the wrapped map must be retrievable via TrackingMap");
    }

    @ParameterizedTest(name = "{index} => mapType={0}")
    @MethodSource("provideDifferentMapImplementations")
    @DisplayName("getWrappedMap returns the exact instance for various map implementations")
    void testGetWrappedMapDifferentImplementations(Map<String, Integer> suppliedMap) {
        trackingMap.setWrappedMap(suppliedMap);
        Map<String, Integer> result = trackingMap.getWrappedMap();
        assertSame(suppliedMap, result, "The returned map should be the exact same instance as the one supplied");
    }

    @Test
    @DisplayName("Multiple invocations of getWrappedMap return the same reference")
    void testMultipleInvocationsReturnSameReference() {
        Map<String, Integer> customMap = new HashMap<>();
        customMap.put("x", 5);
        trackingMap.setWrappedMap(customMap);
        Map<String, Integer> first = trackingMap.getWrappedMap();
        Map<String, Integer> second = trackingMap.getWrappedMap();
        Map<String, Integer> third = trackingMap.getWrappedMap();
        assertAll(() -> assertSame(first, second, "First and second calls should return the same instance"), () -> assertSame(second, third, "Second and third calls should return the same instance"));
    }
}
