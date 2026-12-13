package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_getWrappedMap_Test {

    private CaseInsensitiveMap<String, Integer> ciMap;

    private Map<String, Integer> wrappedMap;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor for the majority of tests
        ciMap = new CaseInsensitiveMap<>();
        wrappedMap = ciMap.getWrappedMap();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental cross‑test contamination
        ciMap = null;
        wrappedMap = null;
    }

    /**
     * Supplies a stream of different concrete map implementations.
     */
    private static Stream<Map<String, Integer>> mapProvider() {
        return Stream.of(new HashMap<>(), new TreeMap<>(), new ConcurrentHashMap<>(), new LinkedHashMap<>(), new WeakHashMap<>(), new ConcurrentSkipListMap<>());
    }

    @Test
    void getWrappedMap_returnsSameInstanceEachCall() {
        Map<String, Integer> first = ciMap.getWrappedMap();
        Map<String, Integer> second = ciMap.getWrappedMap();
        assertSame(first, second, "getWrappedMap should return the same underlying map instance");
    }

    @Test
    void getWrappedMap_isLinkedHashMapForDefaultConstructor() {
        assertTrue(wrappedMap instanceof LinkedHashMap, "Default constructor should wrap a LinkedHashMap");
    }

    @Test
    void modificationsThroughCaseInsensitiveMapAreVisibleInWrappedMap() {
        ciMap.put("One", 1);
        ciMap.put("Two", 2);
        assertEquals(2, wrappedMap.size(), "Wrapped map size must reflect puts on the CI map");
        assertEquals(1, wrappedMap.get("One"));
        assertEquals(2, wrappedMap.get("Two"));
    }

    @Test
    void modificationsThroughWrappedMapAreVisibleInCaseInsensitiveMap() {
        wrappedMap.put("Alpha", 10);
        wrappedMap.put("Beta", 20);
        assertEquals(2, ciMap.size(), "CI map size must reflect puts on the wrapped map");
        assertEquals(10, ciMap.get("Alpha"));
        assertEquals(20, ciMap.get("Beta"));
    }

    @Test
    void getWrappedMap_respectsInitialCapacityConstructor() {
        // The implementation uses LinkedHashMap internally, regardless of capacity,
        // but we can still verify the map type and that it is not null.
        CaseInsensitiveMap<String, String> mapWithCapacity = new CaseInsensitiveMap<>(32);
        Map<String, String> inner = mapWithCapacity.getWrappedMap();
        assertNotNull(inner, "Wrapped map must not be null");
        assertTrue(inner instanceof LinkedHashMap, "Constructor with initial capacity should still use a LinkedHashMap");
    }

    @Test
    void getWrappedMap_respectsInitialCapacityAndLoadFactorConstructor() {
        CaseInsensitiveMap<String, String> mapWithCapacityAndLoad = new CaseInsensitiveMap<>(16, 0.75f);
        Map<String, String> inner = mapWithCapacityAndLoad.getWrappedMap();
        assertNotNull(inner);
        assertTrue(inner instanceof LinkedHashMap, "Constructor with capacity and load factor should still use a LinkedHashMap");
    }

    @Test
    void getWrappedMap_returnsCorrectConcreteMapWhenSourceIsTreeMap() {
        Map<String, Integer> source = new TreeMap<>();
        source.put("a", 1);
        source.put("b", 2);
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(source, new TreeMap<>());
        Map<String, Integer> inner = map.getWrappedMap();
        assertTrue(inner instanceof TreeMap, "When source is a TreeMap, the wrapped map should be a TreeMap");
        assertEquals(source, inner, "Wrapped map must contain the same entries as the source");
    }

    @Test
    void getWrappedMap_returnsCorrectConcreteMapWhenSourceIsHashMap() {
        Map<String, Integer> source = new HashMap<>();
        source.put("x", 100);
        source.put("y", 200);
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(source);
        Map<String, Integer> inner = map.getWrappedMap();
        assertTrue(inner instanceof HashMap, "When source is a HashMap, the wrapped map should be a HashMap");
        assertEquals(source, inner, "Wrapped map must contain the same entries as the source");
    }

    @Test
    void getWrappedMap_isCaseInsensitiveForStringKeys() {
        ciMap.put("Key", 42);
        // Access via different case through the CI map – should succeed
        assertEquals(42, ciMap.get("key"));
        // Direct access to the wrapped map is case‑sensitive (it's a normal map)
        assertNull(wrappedMap.get("key"));
        // The original key string is retained
        assertTrue(wrappedMap.containsKey("Key"));
    }

    /**
     * Verify that a freshly created CaseInsensitiveMap returns a non‑null wrapped map.
     */
    @Test
    void defaultMapRetrieval_returnsNonNullMap() {
        assertNotNull(wrappedMap, "The wrapped map should never be null for the default constructor");
    }

    /**
     * Parameterized test that checks each supported concrete map type is returned
     * unchanged (reference equality) when supplied to the constructor.
     */
    @ParameterizedTest(name = "{index}: constructor with {0}")
    @MethodSource("mapProvider")
    void constructorWithSpecificMap_returnsSameInstance(Map<String, Integer> suppliedMap) {
        // Create a CI map using the supplied concrete map as the backing store.
        CaseInsensitiveMap<String, Integer> ci = new CaseInsensitiveMap<>(suppliedMap);
        // The wrapped map must be the exact same instance we passed in.
        assertSame(suppliedMap, ci.getWrappedMap(), "The wrapped map should be the same instance that was supplied to the constructor");
    }

    /**
     * Ensure that external modifications to the underlying map are reflected
     * in the CaseInsensitiveMap and that case‑insensitive lookup works for those entries.
     */
    @Test
    void wrappedMapReflectsExternalModifications_andCaseInsensitiveLookup() {
        // Prepare a base map with one entry and pass it to the CI map.
        Map<String, Integer> base = new HashMap<>();
        base.put("One", 1);
        CaseInsensitiveMap<String, Integer> ci = new CaseInsensitiveMap<>(base);
        Map<String, Integer> inner = ci.getWrappedMap();
        // Add a new entry directly to the underlying map.
        inner.put("Two", 2);
        // Verify the CI map sees the new entry.
        assertEquals(2, ci.size(), "CI map size must reflect external addition");
        // Case‑insensitive lookup should succeed.
        assertEquals(2, ci.get("two"), "Case‑insensitive get should return the value added externally");
        // Direct lookup on the wrapped map is case‑sensitive.
        assertNull(inner.get("two"));
        assertTrue(inner.containsKey("Two"));
    }

    /**
     * Verify that passing a null map to the constructor results in an exception.
     */
    @Test
    void constructorWithNullMap_throwsException() {
        // The exact exception type may be NullPointerException or IllegalArgumentException.
        // Using assertThrows with the most generic RuntimeException to cover both.
        assertThrows(RuntimeException.class, () -> new CaseInsensitiveMap<String, Integer>(null), "Passing null to the constructor should throw an exception");
    }
}
