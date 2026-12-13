package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class AbstractConcurrentNullSafeMap_equals_Test {

    private TestMap map;

    /**
     * Concrete implementation used for testing.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestMap();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid cross‑test contamination.
        map.clear();
    }

    private static List<Arguments> identicalMapProvider() {
        Map<String, String> m1 = new HashMap<>();
        m1.put("x", "1");
        m1.put(null, "nullKey");
        m1.put("y", null);
        // empty map case
        // (already covered by equalsEmptyMap, but kept for completeness)
        return List.of(
                Arguments.of(m1, "Identical entries including null key/value should be equal"),
                Arguments.of(new HashMap<>(), "Both maps empty – should be equal")
        );
    }

    @Test
    void equalsSameInstance_returnsTrue() {
        assertTrue(map.equals(map), "Map should be equal to itself");
    }

    @Test
    void equalsNonMapObject_returnsFalse() {
        assertFalse(map.equals("not a map"), "Map should not be equal to a non‑Map object");
    }

    @Test
    void equalsDifferentSize_returnsFalse() {
        map.put("a", "1");
        Map<String, String> other = new HashMap<>();
        other.put("a", "1");
        // extra entry
        other.put("b", "2");
        assertFalse(map.equals(other), "Maps of different sizes must not be equal");
    }

    @Test
    void equalsMissingKeyInOther_returnsFalse() {
        map.put("a", "1");
        Map<String, String> other = new HashMap<>();
        // different key
        other.put("b", "1");
        assertFalse(map.equals(other), "If the other map lacks a key, equality must be false");
    }

    @Test
    void equalsDifferentValueForSameKey_returnsFalse() {
        map.put("a", "1");
        Map<String, String> other = new HashMap<>();
        // same key, different value
        other.put("a", "2");
        assertFalse(map.equals(other), "Maps with differing values for the same key must not be equal");
    }

    @Test
    void equalsAllEntriesMatchIncludingNulls_returnsTrue() {
        map.put("a", "1");
        map.put(null, "nullKey");
        map.put("b", null);
        Map<String, String> other = new HashMap<>();
        other.put("a", "1");
        other.put(null, "nullKey");
        other.put("b", null);
        assertTrue(map.equals(other), "Maps with identical entries (including nulls) must be equal");
    }

    @Test
    void equalsOtherMapIsNull_returnsFalse() {
        assertFalse(map.equals(null), "Map should not be equal to null");
    }

    @Test
    void equalsEmptyMap_returnsTrue() {
        Map<String, String> other = new HashMap<>();
        assertTrue(map.equals(other), "Two empty maps must be equal");
    }

    @Test
    void equalsHashMapSameEntries_returnsTrue() {
        map.put("a", "1");
        map.put(null, "nullKey");
        map.put("b", null);
        Map<String, String> other = new HashMap<>();
        other.put("a", "1");
        other.put(null, "nullKey");
        other.put("b", null);
        assertTrue(map.equals(other), "Equality must succeed against a plain HashMap with identical entries");
    }

    @Test
    void equalsMapWithNullKeyAndValue_returnsTrue() {
        map.put(null, null);
        Map<String, String> other = new HashMap<>();
        other.put(null, null);
        assertTrue(map.equals(other), "Both maps contain a null key and a null value – should be equal");
    }

    @Test
    void equalsMapNullValueVsNonNull_returnsFalse() {
        map.put("k", null);
        Map<String, String> other = new HashMap<>();
        other.put("k", "v");
        assertFalse(map.equals(other), "Null value vs non‑null value must result in inequality");
    }

    @Test
    void equalsMapNullKeyNonNullValue_returnsTrue() {
        map.put(null, "v");
        Map<String, String> other = new HashMap<>();
        other.put(null, "v");
        assertTrue(map.equals(other), "Null key with matching non‑null value should be considered equal");
    }

    @Test
    void equalsConcurrentHashMapWithNullKey_throwsNullPointerException() {
        // Our map contains a null key → other.containsKey(null) on a CHM throws NPE
        map.put(null, "nullKey");
        Map<String, String> other = new ConcurrentHashMap<>();
        // any entry – the NPE occurs before lookup succeeds
        other.put("x", "y");
        assertThrows(NullPointerException.class, () -> map.equals(other), "Calling equals with a ConcurrentHashMap should propagate NPE when null key is queried");
    }

    @Test
    void equalsTreeMapWithStringComparator_throwsClassCastException() {
        // Insert a non‑String key (Integer) directly into the internal map via protected field
        // bypass generic type safety
        map.internalMap.put(1, "intValue");
        // TreeMap that expects String keys only
        TreeMap<String, String> other = new TreeMap<>((o1, o2) -> ((String) o1).compareTo((String) o2));
        // dummy entry
        other.put("a", "a");
        assertThrows(ClassCastException.class, () -> map.equals(other), "TreeMap with a String‑only comparator should throw CCE when queried with an Integer key");
    }

    @Test
    void equalsMapThrowingCMEOnContainsKey_throwsConcurrentModificationException() {
        // Map whose containsKey method always throws CME
        Map<String, String> other = new AbstractMap<>() {

            @Override
            public Set<Entry<String, String>> entrySet() {
                return Collections.emptySet();
            }

            @Override
            public boolean containsKey(Object key) {
                throw new ConcurrentModificationException("forced CME");
            }
        };
        map.put("a", "1");
        assertThrows(ConcurrentModificationException.class, () -> map.equals(other), "equals should propagate CME thrown by other.containsKey");
    }

    @Test
    void equalsMapThrowingRuntimeExceptionOnSize_throwsRuntimeException() {
        // Map whose size() method throws a RuntimeException
        Map<String, String> other = new AbstractMap<>() {

            @Override
            public Set<Entry<String, String>> entrySet() {
                return Collections.emptySet();
            }

            @Override
            public int size() {
                throw new RuntimeException("forced exception");
            }
        };
        map.put("a", "1");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> map.equals(other), "equals should propagate RuntimeException thrown by other.size()");
        assertEquals("forced exception", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Parameterised test for the “identical map” scenario with variations
     * -------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("identicalMapProvider")
    void equalsIdenticalMap_variations(Map<String, String> other, String description) {
        // Populate the map with the same entries as the supplied other map
        for (Map.Entry<String, String> e : other.entrySet()) {
            map.put(e.getKey(), e.getValue());
        }
        assertTrue(map.equals(other), description);
    }
}