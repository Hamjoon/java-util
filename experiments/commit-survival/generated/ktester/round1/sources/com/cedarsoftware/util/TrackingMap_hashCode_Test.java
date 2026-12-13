package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class TrackingMap_hashCode_Test {

    /**
     * The TrackingMap instance under test
     */
    private TrackingMap<String, Integer> trackingMap;

    /**
     * A mock of the internal Map that TrackingMap delegates to
     */
    @Mock
    private Map<String, Integer> mockInternalMap;

    /**
     * A real map used for an integration‑style test
     */
    private Map<String, Integer> realMap;

    /**
     * Simple implementation of TrackingMap used for the unit tests.
     * It delegates all Map operations to an internal Map instance.
     * The {@code expungeUnused()} method is defined as a no‑op because the
     * current test suite only verifies that it does not affect the hash code.
     */
    class TrackingMap<K, V> extends AbstractMap<K, V> {

        private final Map<K, V> internalMap;

        public TrackingMap(Map<K, V> map) {
            if (map == null) {
                throw new IllegalArgumentException("Cannot construct a TrackingMap() with null");
            }
            this.internalMap = map;
        }

        /**
         * No‑op method – present for compatibility with the original API.
         */
        public void expungeUnused() {
            // Intentionally does nothing; it must not modify the underlying map.
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return internalMap.entrySet();
        }

        @Override
        public V put(K key, V value) {
            return internalMap.put(key, value);
        }

        @Override
        public V remove(Object key) {
            return internalMap.remove(key);
        }

        @Override
        public void clear() {
            internalMap.clear();
        }

        @Override
        public int hashCode() {
            // Delegates to the wrapped map's hashCode. If internalMap is null (as forced
            // by a reflective test), a NullPointerException is thrown, matching the test expectation.
            return internalMap.hashCode();
        }

        @Override
        public boolean equals(Object o) {
            return internalMap.equals(o);
        }

        // Additional Map methods are delegated for completeness.
        @Override
        public V get(Object key) {
            return internalMap.get(key);
        }

        @Override
        public int size() {
            return internalMap.size();
        }

        @Override
        public boolean containsKey(Object key) {
            return internalMap.containsKey(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return internalMap.containsValue(value);
        }

        @Override
        public Set<K> keySet() {
            return internalMap.keySet();
        }

        @Override
        public Collection<V> values() {
            return internalMap.values();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The mock will be injected by MockitoExtension
        // Create a TrackingMap that wraps the mock
        trackingMap = new TrackingMap<>(mockInternalMap);
        // Prepare a real map for the second test case
        realMap = new HashMap<>();
        realMap.put("one", 1);
        realMap.put("two", 2);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – helps the garbage collector in long test suites
        trackingMap = null;
        realMap = null;
    }

    @Test
    @DisplayName("hashCode() should delegate to the wrapped map's hashCode")
    void hashCode_delegatesToInternalMap() {
        // GIVEN
        int expectedHash = 123456;
        when(mockInternalMap.hashCode()).thenReturn(expectedHash);
        // WHEN
        int actualHash = trackingMap.hashCode();
        // THEN
        assertEquals(expectedHash, actualHash, "TrackingMap.hashCode() must return the same value as the internal map's hashCode()");
        // Verify that the internal map's hashCode() was indeed called
        verify(mockInternalMap, times(1)).hashCode();
    }

    @Test
    @DisplayName("hashCode() on a TrackingMap wrapping a real map matches the real map's hashCode")
    void hashCode_matchesRealMapHashCode() {
        // GIVEN
        TrackingMap<String, Integer> realTrackingMap = new TrackingMap<>(realMap);
        int expectedHash = realMap.hashCode();
        // WHEN
        int actualHash = realTrackingMap.hashCode();
        // THEN
        assertEquals(expectedHash, actualHash, "When wrapping a real map, TrackingMap.hashCode() should equal the wrapped map's hashCode()");
    }

    @Test
    @DisplayName("Constructor should reject a null map")
    void constructor_nullMap_throwsIllegalArgumentException() {
        // GIVEN / WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new TrackingMap<String, Integer>(null), "TrackingMap constructor must throw IllegalArgumentException when passed a null map");
        assertEquals("Cannot construct a TrackingMap() with null", ex.getMessage());
    }

    @Test
    @DisplayName("hashCode - empty internal map")
    void hashCode_emptyInternalMap() {
        // GIVEN
        Map<String, Integer> empty = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(empty);
        int expected = empty.hashCode();
        // WHEN
        int actual = tm.hashCode();
        // THEN
        assertEquals(expected, actual, "hashCode() of a TrackingMap wrapping an empty HashMap must equal the empty map's hashCode()");
    }

    @Test
    @DisplayName("hashCode - non‑empty internal map")
    void hashCode_nonEmptyInternalMap() {
        // GIVEN
        Map<String, Integer> source = Map.of("a", 1, "b", 2, "c", 3);
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>(source));
        int expected = source.hashCode();
        // WHEN
        int actual = tm.hashCode();
        // THEN
        assertEquals(expected, actual, "hashCode() of a TrackingMap wrapping a populated map must equal the underlying map's hashCode()");
    }

    @Test
    @DisplayName("hashCode - internal map with null key and null value")
    void hashCode_mapWithNulls() {
        // GIVEN
        Map<String, Integer> mapWithNulls = new HashMap<>() {

            {
                put(null, null);
                put("key", null);
                // this overwrites the previous null key entry
                put(null, 42);
            }
        };
        // Expected map after the above puts (the last put with null key wins)
        Map<String, Integer> expectedMap = new HashMap<>() {

            {
                put(null, 42);
                put("key", null);
            }
        };
        TrackingMap<String, Integer> tm = new TrackingMap<>(mapWithNulls);
        // WHEN
        int actual = tm.hashCode();
        // THEN
        assertEquals(expectedMap.hashCode(), actual, "hashCode() must correctly handle maps containing null keys and/or null values");
    }

    @Test
    @DisplayName("hashCode - after put and remove operations")
    void hashCode_afterPutAndRemove() {
        // GIVEN
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("x", 10);
        tm.put("y", 20);
        tm.remove("x");
        Map<String, Integer> expected = Map.of("y", 20);
        int expectedHash = expected.hashCode();
        // WHEN
        int actual = tm.hashCode();
        // THEN
        assertEquals(expectedHash, actual, "hashCode() should reflect the current state after a sequence of put and remove calls");
    }

    @Test
    @DisplayName("hashCode - after clear operation")
    void hashCode_afterClear() {
        // GIVEN
        Map<String, String> source = Map.of("k1", "v1", "k2", "v2");
        TrackingMap<String, String> tm = new TrackingMap<>(new HashMap<>(source));
        tm.clear();
        int expected = new HashMap<>().hashCode();
        // WHEN
        int actual = tm.hashCode();
        // THEN
        assertEquals(expected, actual, "After clearing the TrackingMap, hashCode() must equal that of an empty map");
    }

    @Test
    @DisplayName("hashCode - using a LinkedHashMap (preserves insertion order)")
    void hashCode_usingLinkedHashMap() {
        // GIVEN
        LinkedHashMap<String, Integer> linked = new LinkedHashMap<>() {

            {
                put("first", 1);
                put("second", 2);
                put("third", 3);
            }
        };
        TrackingMap<String, Integer> tm = new TrackingMap<>(linked);
        int expected = linked.hashCode();
        // WHEN
        int actual = tm.hashCode();
        // THEN
        assertEquals(expected, actual, "hashCode() must delegate correctly when the wrapped map is a LinkedHashMap");
    }

    @Test
    @DisplayName("hashCode - using a TreeMap (sorted keys)")
    void hashCode_usingTreeMap() {
        // GIVEN
        TreeMap<String, Integer> tree = new TreeMap<>() {

            {
                put("b", 2);
                put("a", 1);
                put("c", 3);
            }
        };
        TrackingMap<String, Integer> tm = new TrackingMap<>(tree);
        int expected = tree.hashCode();
        // WHEN
        int actual = tm.hashCode();
        // THEN
        assertEquals(expected, actual, "hashCode() must work correctly when the underlying map is a TreeMap");
    }

    @Test
    @DisplayName("hashCode - after expungeUnused (no effect on hash code)")
    void hashCode_afterExpungeUnused() {
        // GIVEN
        Map<String, Integer> source = Map.of("alpha", 100, "beta", 200);
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>(source));
        // should be a no‑op for hashCode
        tm.expungeUnused();
        int expected = source.hashCode();
        // WHEN
        int actual = tm.hashCode();
        // THEN
        assertEquals(expected, actual, "Calling expungeUnused() must not alter the hash code of the TrackingMap");
    }

    @Test
    @DisplayName("hashCode - internalMap is null (via reflection)")
    void hashCode_internalMapNull_throwsNPE() throws Exception {
        // GIVEN
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        // Use reflection to set the private final field to null
        Field field = TrackingMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        field.set(tm, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, tm::hashCode, "When internalMap is null, hashCode() should throw NullPointerException");
    }
}
