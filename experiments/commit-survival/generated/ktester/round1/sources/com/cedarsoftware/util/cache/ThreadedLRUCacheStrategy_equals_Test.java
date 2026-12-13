import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.Collections;
import java.util.ConcurrentModificationException;
// import java.util.ConcurrentHashMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

// @ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_equals_Test {

    /**
     * Cache instance used in most tests.
     */
//     private ThreadedLRUCacheStrategy<Integer, String> cache;

    /**
     * Capacity and cleanup delay used for the cache – values are arbitrary but valid.
     */
    private static final int CAPACITY = 5;

    private static final int CLEANUP_DELAY_MILLIS = 20;

    /**
     * Subclass that deliberately returns {@code null} from {@code entrySet()}.
     */
//     class NullEntrySetCache extends ThreadedLRUCacheStrategy<String, Integer> {

        NullEntrySetCache(int capacity, int delay) {
            super(capacity, delay);
        }

//         @Override
//         public Set<Map.Entry<String, Integer>> entrySet() {
//             // illegal but used to test NPE propagation
//             return null;
//         }
    }

    // illegal but used to test NPE propagation
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test to avoid cross‑test contamination.
//         cache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared after each test.
        cache.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared scheduler used by all ThreadedLRUCacheStrategy instances.
//         ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Supplies a stream of arguments:
     * <ul>
     *   <li>the map to compare with the cache</li>
     *   <li>the expected result of {@code cache.equals(map)}</li>
     *   <li>a short description (used only for readability)</li>
     * </ul>
     */
//     private static Stream<Arguments> equalityScenarios() {
//         // Base cache content: {"a"=1, "b"=2}
//         Map<String, Integer> base = new LinkedHashMap<>();
//         base.put("a", 1);
//         base.put("b", 2);
//         return Stream.of(Arguments.of(mapOf("a", 1, "b", 2), true, "HashMap with same entries"), Arguments.of(new ThreadedLRUCacheStrategy<String, Integer>(CAPACITY, CLEANUP_DELAY_MILLIS) {
// 
//             {
//                 putAll(base);
//             }
//         }, true, "Another ThreadedLRUCacheStrategy with same entries"), Arguments.of(mapOf("a", 1, "b", 3), false, "Different value for key 'b'"), Arguments.of(mapOfOrdered(new String[] { "b", "a" }, new Integer[] { 2, 1 }), true, "Same entries inserted in reverse order"), Arguments.of(mapOf(null, null, "x", null, null, "y"), true, "Map containing null key/value pairs that match cache"), Arguments.of(mapOf(null, "different", "x", null), false, "Map with null key mapping to a different value"), Arguments.of(new HashMap<>(), true, "Both cache and map are empty"), Arguments.of(mapOf("x", 99), false, "Cache empty, map has one entry"), Arguments.of(mapOf("a", 1, "b", 2, "c", 3), false, "Map contains an extra entry"), Arguments.of(mapOf("a", 1), false, "Map missing entry 'b'"), Arguments.of(new TreeMap<>(mapOf("a", 1, "b", 2)), true, "TreeMap with same entries"), Arguments.of(Collections.unmodifiableMap(mapOf("a", 1, "b", 2)), true, "Unmodifiable view of a HashMap with same entries"), Arguments.of(new ConcurrentHashMap<>(mapOf("a", 1, "b", 2)), true, "ConcurrentHashMap with same entries"), Arguments.of(mapOf("a", 1L, "b", 2L), false, "Values are Long while cache stores Integer"), Arguments.of(mapOf("a", 2, "b", 1), false, "Same keys but values are swapped"));
//     }

    /**
     * Helper to create a map with a specific insertion order.
     */
    private static Map<String, Integer> mapOfOrdered(String[] keys, Integer[] values) {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
        }
        return map;
    }

    @Test
    void equals_sameInstance_returnsTrue() {
        assertTrue(cache.equals(cache), "Cache should be equal to itself");
    }

    @Test
    void equals_nullObject_returnsFalse() {
        assertFalse(cache.equals(null), "Cache should not be equal to null");
    }

    @Test
    void equals_nonMapObject_returnsFalse() {
        Object notAMap = new Object();
        assertFalse(cache.equals(notAMap), "Cache should not be equal to a non‑Map object");
    }

    @Test
    void equals_equalMapContents_returnsTrue() {
        // Populate the cache.
        cache.put(1, "one");
        cache.put(2, "two");
        // Create a plain HashMap with the same entries.
        Map<Integer, String> other = new HashMap<>();
        other.put(1, "one");
        other.put(2, "two");
        assertTrue(cache.equals(other), "Cache with same entries should be equal to another Map");
        // Symmetry check – HashMap's equals should also consider the cache equal.
        assertTrue(other.equals(cache), "HashMap should be equal to the cache with same entries");
    }

    @Test
    void equals_differentMapContents_returnsFalse() {
        cache.put(1, "one");
        cache.put(2, "two");
        Map<Integer, String> other = new HashMap<>();
        other.put(1, "one");
        // different value for key 2
        other.put(2, "different");
        assertFalse(cache.equals(other), "Cache should not be equal when values differ");
    }

    @Test
    void equals_sameEntriesDifferentOrder_returnsTrue() {
        // Insertion order does not affect entrySet equality.
        cache.put(2, "two");
        cache.put(1, "one");
        Map<Integer, String> other = new HashMap<>();
        other.put(1, "one");
        other.put(2, "two");
        assertTrue(cache.equals(other), "Entry set equality should ignore insertion order");
    }

    @Test
    void equals_emptyCaches_returnTrue() {
        Map<Integer, String> other = new HashMap<>();
        assertTrue(cache.equals(other), "Two empty maps should be equal");
    }

    /**
     * Helper to create a mutable {@link HashMap} from var‑args.
     */
    @SafeVarargs
    private static <K, V> Map<K, V> mapOf(Object... kv) {
        Map<K, V> map = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            @SuppressWarnings("unchecked")
            K key = (K) kv[i];
            @SuppressWarnings("unchecked")
            V value = (V) kv[i + 1];
            map.put(key, value);
        }
        return map;
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("equalityScenarios")
    void equals_variousScenarios(Object otherMapObj, boolean expected, String description) {
        // Populate the cache with the base entries required for the scenario.
        cache.put("a", 1);
        cache.put("b", 2);
        // Mirror any null keys/values that the other map contains.
        if (otherMapObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Integer> otherMap = (Map<String, Integer>) otherMapObj;
            if (otherMap.containsKey(null) || otherMap.containsValue(null)) {
                for (Map.Entry<String, Integer> e : otherMap.entrySet()) {
                    if (e.getKey() == null || e.getValue() == null) {
                        cache.put(e.getKey(), e.getValue());
                    }
                }
            }
        }
        // Perform the equality check.
        boolean actual = cache.equals(otherMapObj);
        assertEquals(expected, actual, () -> "Equality test failed for scenario: " + description);
    }

    @Test
    void equals_mapWithEntrySetThrowingRuntimeException_propagates() {
        Map<Object, Object> badMap = new Map<>() {

            @Override
            public Set<Map.Entry<Object, Object>> entrySet() {
                throw new RuntimeException("entrySet failure");
            }

            // Minimal stub implementations – they are never called.
            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                return true;
            }

            @Override
            public boolean containsKey(Object key) {
                return false;
            }

            @Override
            public boolean containsValue(Object value) {
                return false;
            }

            @Override
            public Object get(Object key) {
                return null;
            }

            @Override
            public Object put(Object key, Object value) {
                return null;
            }

            @Override
            public Object remove(Object key) {
                return null;
            }

            @Override
            public void putAll(Map<? extends Object, ? extends Object> m) {
            }

            @Override
            public void clear() {
            }

            @Override
            public Set<Object> keySet() {
                return Collections.emptySet();
            }

            @Override
            public Collection<Object> values() {
                return Collections.emptyList();
            }
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> cache.equals(badMap), "Expected RuntimeException from entrySet()");
        assertEquals("entrySet failure", ex.getMessage());
    }

//     @Test
//     void equals_mapWithNullEntrySet_throwsNullPointerException() {
//         ThreadedLRUCacheStrategy<String, Integer> badCache = new NullEntrySetCache(CAPACITY, CLEANUP_DELAY_MILLIS);
//         badCache.put("a", 1);
//         badCache.put("b", 2);
//         assertThrows(NullPointerException.class, () -> cache.equals(badCache), "Calling equals on a Map whose entrySet() returns null should NPE");
//     }

    @Test
    void equals_mapWithEntrySetEqualsThrowingIllegalStateException_propagates() {
        Set<Map.Entry<Object, Object>> badSet = new AbstractSet<>() {

            @Override
            public Iterator<Map.Entry<Object, Object>> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean equals(Object o) {
                throw new IllegalStateException("Set equals failure");
            }
        };
        Map<Object, Object> badMap = new Map<>() {

            @Override
            public Set<Map.Entry<Object, Object>> entrySet() {
                return badSet;
            }

            // Stub methods – never reached.
            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                return true;
            }

            @Override
            public boolean containsKey(Object key) {
                return false;
            }

            @Override
            public boolean containsValue(Object value) {
                return false;
            }

            @Override
            public Object get(Object key) {
                return null;
            }

            @Override
            public Object put(Object key, Object value) {
                return null;
            }

            @Override
            public Object remove(Object key) {
                return null;
            }

            @Override
            public void putAll(Map<? extends Object, ? extends Object> m) {
            }

            @Override
            public void clear() {
            }

            @Override
            public Set<Object> keySet() {
                return Collections.emptySet();
            }

            @Override
            public Collection<Object> values() {
                return Collections.emptyList();
            }
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cache.equals(badMap), "Expected IllegalStateException from entrySet().equals()");
        assertEquals("Set equals failure", ex.getMessage());
    }
}