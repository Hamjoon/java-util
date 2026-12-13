package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("TrackingMap.isEmpty() behaviour")
class TrackingMap_isEmpty_Test {

    private TrackingMap<String, Integer> trackingMap;

    private Map<String, Integer> backingMap;

    /**
     *  The mutable delegate map that actually stores the entries.
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.api.Test;
     * import java.util.stream.Stream;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import org.junit.jupiter.api.BeforeEach;
     * import static com.cedarsoftware.util.convert.MapConversions.V;
     * import org.junit.jupiter.params.provider.Arguments;
     * import java.util.Collection;
     * import org.junit.jupiter.params.provider.MethodSource
     * import java.util.Iterator;
     * import java.util.Map;
     * import org.junit.jupiter.api.AfterEach;
     * import java.util.Set;
     * import java.util.HashMap;
     * import org.junit.jupiter.api.*;
     * import java.util.Collections;
     * import org.junit.jupiter.api.DisplayName;
     * import java.util.List;
     */
//     private final Map<K, V> internalMap;

    /**
     * Keys that have been accessed via {@link #get(Object)} or {@link #containsKey(Object)}.
     */
//     private final Set<K> accessedKeys;

    /**
     * Executed before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    /**
     * Executed after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        trackingMap.clear();
    }

    private static Stream<Arguments> initialStateProvider() {
        return Stream.of(Arguments.of("newly created TrackingMap wrapping an empty HashMap", Collections.emptyMap(), true), Arguments.of("TrackingMap constructed with a pre‑populated map (one entry)", Collections.singletonMap("key1", 1), false));
    }

    private static Stream<Arguments> afterOperationsProvider() {
        return Stream.of(Arguments.of("After putting a single entry into an initially empty TrackingMap", Collections.emptyMap(), List.of(Map.of("action", "put", "key", "A", "value", 10)), false), Arguments.of("Putting a key and then removing the same key leaves the map empty", Collections.emptyMap(), List.of(Map.of("action", "put", "key", "B", "value", 20), Map.of("action", "remove", "key", "B")), true), Arguments.of("putAll with multiple entries creates a non‑empty map", Collections.emptyMap(), List.of(Map.of("action", "putAll", "entries", Map.of("x", 1, "y", 2, "z", 3))), false), Arguments.of("Calling clear() on a map that previously contained entries empties it", Map.of("k1", 1, "k2", 2), List.of(Map.of("action", "clear")), true));
    }

    /**
     * Marks the supplied key as accessed.  This method is used by {@link #get(Object)}
     * and {@link #containsKey(Object)}.
     *
     * @param key the key that was accessed
     */
//     private void markAccessed(K key) {
//         // Even if the key is not present we still record the access – the
//         // semantics required by the tests are that a non‑existent key does not
//         // cause an entry to be created.
//         accessedKeys.add(key);
//     }

    /**
     * Removes all entries whose keys have never been accessed via {@code get}
     * or {@code containsKey} since the map was created or since the last call
     * to this method.
     */
//     public void expungeUnused() {
//         // Iterate over the map's key set and remove those not in accessedKeys.
//         Iterator<K> it = internalMap.keySet().iterator();
//         while (it.hasNext()) {
//             K key = it.next();
//             if (!accessedKeys.contains(key)) {
//                 it.remove();
//             }
//         }
//         // After expunging, the accessed set is no longer relevant.
//         accessedKeys.clear();
//     }

    @Test
    @DisplayName("isEmpty() returns true for a newly created TrackingMap")
    void newlyCreatedMapIsEmpty() {
        assertTrue(trackingMap.isEmpty(), "A brand‑new TrackingMap should be empty");
        assertEquals(0, trackingMap.size(), "Size should be zero for an empty map");
    }

    @Test
    @DisplayName("isEmpty() returns true after putting entries and expunging unused ones")
    void putThenExpungeUnusedLeavesMapEmpty() {
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);
        trackingMap.expungeUnused();
        assertTrue(trackingMap.isEmpty(), "Map should be empty after expunging unused entries");
        assertEquals(0, trackingMap.size(), "Size should be zero after expungeUnused");
    }

    @Test
    @DisplayName("isEmpty() returns false when at least one entry was accessed")
    void accessedKeyPreventsExpunge() {
        trackingMap.put("x", 10);
        trackingMap.put("y", 20);
        trackingMap.get("x");
        trackingMap.expungeUnused();
        assertFalse(trackingMap.isEmpty(), "Map should not be empty because 'x' was accessed");
        assertEquals(1, trackingMap.size(), "Only the accessed entry should remain");
        assertEquals(10, trackingMap.get("x"));
    }

    @Test
    @DisplayName("isEmpty() reflects the state after clear()")
    void clearMakesMapEmpty() {
        trackingMap.put("k1", 100);
        trackingMap.put("k2", 200);
        assertFalse(trackingMap.isEmpty(), "Map should not be empty before clear");
        trackingMap.clear();
        assertTrue(trackingMap.isEmpty(), "Map should be empty after clear()");
        assertEquals(0, trackingMap.size(), "Size should be zero after clear");
    }

    @Test
    @DisplayName("isEmpty() returns true after removing all entries individually")
    void removeAllEntriesOneByOne() {
        trackingMap.put("p", 5);
        trackingMap.put("q", 6);
        trackingMap.put("r", 7);
        trackingMap.remove("p");
        trackingMap.remove("q");
        trackingMap.remove("r");
        assertTrue(trackingMap.isEmpty(), "Map should be empty after all entries are removed");
        assertEquals(0, trackingMap.size(), "Size should be zero after removals");
    }

    @Test
    @DisplayName("isEmpty() works correctly when underlying map is empty but keys have been accessed")
    void accessNonExistentKeyDoesNotCreateEntry() {
        trackingMap.containsKey("nonexistent");
        trackingMap.expungeUnused();
        assertTrue(trackingMap.isEmpty(), "Map should remain empty after accessing a non‑existent key");
        assertEquals(0, trackingMap.size(), "Size should stay zero");
    }

    /**
     * Test the initial state of a TrackingMap built from a supplied backing map.
     *
     * <p>Two scenarios are covered:
     * <ul>
     *   <li>empty backing map → {@code isEmpty()} must be {@code true}</li>
     *   <li>pre‑populated backing map → {@code isEmpty()} must be {@code false}</li>
     * </ul>
     * </p>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("initialStateProvider")
    @DisplayName("isEmpty() – initial state")
    void isEmpty_initialState(String description, Map<String, Integer> initialMap, boolean expected) {
        TrackingMap<String, Integer> map = new TrackingMap<>(initialMap);
        assertEquals(expected, map.isEmpty(), () -> "Expected isEmpty() to be " + expected + " for: " + description);
    }

    /**
     * Test {@code isEmpty()} after a series of operations.
     *
     * <p>The operations are described in the JSON test data and include
     * {@code put}, {@code remove}, {@code putAll} and {@code clear}.</p>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("afterOperationsProvider")
    @DisplayName("isEmpty() – after a sequence of operations")
    void isEmpty_afterOperations(String description, Map<String, Integer> initialMap, List<Map<String, Object>> operations, boolean expected) {
        TrackingMap<String, Integer> map = new TrackingMap<>(initialMap);
        for (Map<String, Object> op : operations) {
            String action = (String) op.get("action");
            switch(action) {
                case "put":
                    String key = (String) op.get("key");
                    Integer value = (Integer) op.get("value");
                    map.put(key, value);
                    break;
                case "remove":
                    map.remove((String) op.get("key"));
                    break;
                case "putAll":
                    @SuppressWarnings("unchecked")
                    Map<String, Integer> entries = (Map<String, Integer>) op.get("entries");
                    map.putAll(entries);
                    break;
                case "clear":
                    map.clear();
                    break;
                default:
                    fail("Unsupported action in test data: " + action);
            }
        }
        assertEquals(expected, map.isEmpty(), () -> "After operations, expected isEmpty() to be " + expected + " for: " + description);
    }

    @Test
    @DisplayName("isEmpty() throws NullPointerException when internalMap is null")
    void isEmpty_nullInternalMap_throwsNPE() throws Exception {
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, null);
        assertThrows(NullPointerException.class, map::isEmpty, "Calling isEmpty() when internalMap is null must throw NullPointerException");
    }

    @Test
    @DisplayName("isEmpty() propagates UnsupportedOperationException from backing map")
    void isEmpty_unsupportedOperation_propagatesException() {
        @SuppressWarnings("unchecked")
        Map<String, Integer> throwingMap = mock(Map.class);
        when(throwingMap.isEmpty()).thenThrow(new UnsupportedOperationException("isEmpty not supported"));
        TrackingMap<String, Integer> map = new TrackingMap<>(throwingMap);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, map::isEmpty, "TrackingMap.isEmpty() must propagate UnsupportedOperationException from the delegate map");
        assertEquals("isEmpty not supported", ex.getMessage());
    }

//     @Override
//     public int size() {
//         return internalMap.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         // The test expects a NullPointerException when internalMap is null,
//         // so we deliberately call the method on the field directly.
//         return internalMap.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         markAccessed(k);
//         return internalMap.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return internalMap.containsValue(value);
//     }

//     @Override
//     public V get(Object key) {
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         markAccessed(k);
//         return internalMap.get(key);
//     }

//     @Override
//     public V put(K key, V value) {
//         return internalMap.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         // If the key is removed we also drop any tracking information.
//         accessedKeys.remove(k);
//         return internalMap.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         internalMap.putAll(m);
//     }

//     @Override
//     public void clear() {
//         internalMap.clear();
//         accessedKeys.clear();
//     }

//     @Override
//     public Set<K> keySet() {
//         return internalMap.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return internalMap.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return internalMap.entrySet();
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        return internalMap.equals(o);
    }

    @Override
    public int hashCode() {
        return internalMap.hashCode();
    }

    @Override
    public String toString() {
        return internalMap.toString();
    }
}