package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_equals_Test {

    private static final int CAPACITY = 10;

    private static final int CLEANUP_DELAY_MS = 50;

    private ThreadedLRUCacheStrategy<String, Integer> cache;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test to avoid cross‑test interference.
        cache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache so that any scheduled purge task works on an empty map.
        cache.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared scheduler used by all ThreadedLRUCacheStrategy instances.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for normal equality scenarios
     * ------------------------------------------------------------- */
    private static Stream<Arguments> equalityScenarios() {
        return Stream.of(// both empty
        Arguments.of(// cache entries
        Map.of(), // other map entries
        Map.of(), true, "Both the cache and the other map are empty"), // same content, different implementations
        Arguments.of(Map.of("a", 1, "b", 2), new HashMap<>(Map.of("a", 1, "b", 2)), true, "Identical entry sets with HashMap"), // same content, other map is LinkedHashMap (order‑independent)
        Arguments.of(Map.of("a", 1), new LinkedHashMap<>(Map.of("a", 1)), true, "Identical entry sets with LinkedHashMap"), // same content, other map is TreeMap (sorted)
        Arguments.of(Map.of("a", 1), new TreeMap<>(Map.of("a", 1)), true, "Identical entry sets with TreeMap"), // different content
        Arguments.of(Map.of("a", 1, "b", 2), new HashMap<>(Map.of("a", 1, "c", 3)), false, "Different entry sets"), // other map is a superset
        Arguments.of(Map.of("a", 1), new HashMap<>(Map.of("a", 1, "b", 2)), false, "Other map contains extra entry"), // null value handling
        Arguments.of(Collections.singletonMap("a", null), new HashMap<>(Collections.singletonMap("a", null)), true, "Both maps contain a null value"), // null key handling
        Arguments.of(Collections.singletonMap(null, 42), new HashMap<>(Collections.singletonMap(null, 42)), true, "Both maps contain a null key"), // cache empty, other non‑empty
        Arguments.of(Map.of(), new HashMap<>(Map.of("a", 1)), false, "Empty cache vs non‑empty map"), // cache non‑empty, other empty
        Arguments.of(Map.of("a", 1), new HashMap<>(), false, "Non‑empty cache vs empty map"));
    }

    @Test
    void equals_sameInstance_returnsTrue() {
        assertTrue(cache.equals(cache), "A cache should be equal to itself");
    }

    @Test
    void equals_null_returnsFalse() {
        assertFalse(cache.equals(null), "A cache should not be equal to null");
    }

    @Test
    void equals_differentClass_returnsFalse() {
        Object other = new Object();
        assertFalse(cache.equals(other), "A cache should not be equal to an object of a different class");
    }

    @Test
    void equals_sameContentDifferentMapImplementation_returnsTrue() {
        // Populate the ThreadedLRUCacheStrategy
        cache.put("one", 1);
        cache.put("two", 2);
        // Create a plain HashMap with the same entries
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("one", 1);
        hashMap.put("two", 2);
        assertTrue(cache.equals(hashMap), "Cache should be equal to another Map with identical entry set");
        // Symmetry check
        assertTrue(hashMap.equals(cache), "Other Map should be equal to the cache (symmetry)");
    }

    @Test
    void equals_differentContent_returnsFalse() {
        cache.put("a", 10);
        cache.put("b", 20);
        Map<String, Integer> other = new HashMap<>();
        other.put("a", 10);
        // different key/value
        other.put("c", 30);
        assertFalse(cache.equals(other), "Cache should not be equal when entry sets differ");
    }

    @Test
    void equals_sameContentSameImplementation_returnsTrue() {
        cache.put("x", 100);
        cache.put("y", 200);
        ThreadedLRUCacheStrategy<String, Integer> otherCache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MS);
        otherCache.put("x", 100);
        otherCache.put("y", 200);
        assertTrue(cache.equals(otherCache), "Two caches with identical entries should be equal");
        // Also verify symmetry
        assertTrue(otherCache.equals(cache), "Equality should be symmetric");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("equalityScenarios")
    void equals_variousScenarios(Map<String, Integer> cacheData, Map<?, ?> otherMap, boolean expected, String description) {
        // Populate the cache with the supplied data
        cacheData.forEach(cache::put);
        // The other map may be of any implementation; we already have it ready.
        boolean result = cache.equals(otherMap);
        assertEquals(expected, result, description);
    }

    /* -------------------------------------------------------------
     *  Equality between two distinct ThreadedLRUCacheStrategy instances
     * ------------------------------------------------------------- */
    @Test
    void equals_twoCachesIdenticalContent_returnsTrue() {
        cache.put("x", 10);
        cache.put("y", 20);
        ThreadedLRUCacheStrategy<String, Integer> otherCache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MS);
        otherCache.put("x", 10);
        otherCache.put("y", 20);
        assertTrue(cache.equals(otherCache), "Two caches with identical entries should be equal");
        assertTrue(otherCache.equals(cache), "Equality should be symmetric");
    }

    @Test
    void equals_twoCachesDifferentContent_returnsFalse() {
        cache.put("x", 10);
        ThreadedLRUCacheStrategy<String, Integer> otherCache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MS);
        // different value
        otherCache.put("x", 20);
        assertFalse(cache.equals(otherCache), "Caches with different values for the same key must not be equal");
    }

    /* -------------------------------------------------------------
     *  Exception propagation tests
     * ------------------------------------------------------------- */
    @Test
    void equals_cacheEntrySetThrows_NullPointerExceptionPropagated() {
        ThreadedLRUCacheStrategy<Object, Object> brokenCache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MS) {

            @Override
            public Set<Map.Entry<Object, Object>> entrySet() {
                throw new NullPointerException("entrySet broken");
            }
        };
        Map<Object, Object> other = new HashMap<>();
        NullPointerException ex = assertThrows(NullPointerException.class, () -> brokenCache.equals(other), "Exception from cache.entrySet() should propagate");
        assertEquals("entrySet broken", ex.getMessage());
    }

    @Test
    void equals_otherEntrySetThrows_IllegalStateExceptionPropagated() {
        ThreadedLRUCacheStrategy<Object, Object> normalCache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MS);
        Map<Object, Object> brokenOther = new Map<>() {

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
            public void putAll(java.util.Map<?, ?> m) {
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

            @Override
            public Set<Map.Entry<Object, Object>> entrySet() {
                throw new IllegalStateException("entrySet broken");
            }
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> normalCache.equals(brokenOther), "Exception from other.entrySet() should propagate");
        assertEquals("entrySet broken", ex.getMessage());
    }

    @Test
    void equals_cacheEntrySetEqualsThrows_UnsupportedOperationExceptionPropagated() {
        ThreadedLRUCacheStrategy<Object, Object> brokenCache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MS) {

            @Override
            public Set<Map.Entry<Object, Object>> entrySet() {
                return new AbstractSet<>() {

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
                        throw new UnsupportedOperationException("equals broken");
                    }
                };
            }
        };
        Map<Object, Object> other = new HashMap<>();
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> brokenCache.equals(other), "Exception from entrySet.equals() should propagate");
        assertEquals("equals broken", ex.getMessage());
    }

    /* -------------------------------------------------------------
     *  Additional explicit tests from the JSON that are not covered
     *  by the parameterized suite (e.g., cast to Map, removal case)
     * ------------------------------------------------------------- */
    @Test
    void equals_sameInstanceCastedToMap_returnsTrue() {
        // implicit cast
        Map<String, Integer> asMap = cache;
        assertTrue(cache.equals(asMap), "Casting the same instance to Map must still be true");
    }

    @Test
    void equals_cacheAfterRemoval_notEqualToNonEmptyMap() {
        cache.put("a", 1);
        // cache becomes empty
        cache.remove("a");
        Map<String, Integer> other = new HashMap<>();
        other.put("a", 1);
        assertFalse(cache.equals(other), "Empty cache must not equal a map that still has an entry");
    }
}