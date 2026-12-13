package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class TTLCache_equals_Test {

    private TTLCache<Integer, String> ttlCache;

    /**
     * Minimal Map implementation that returns an {@link Set} whose {@link Iterator}
     * throws {@link ConcurrentModificationException} on the first call to {@code next()}.
     * Only the methods required for the test are implemented.
     */
    private static class ThrowingMap<K, V> implements Map<K, V> {

        private final Map<K, V> delegate;

        ThrowingMap(Map<K, V> delegate) {
            this.delegate = delegate;
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    return new Iterator<>() {

                        private boolean first = true;

                        private final Iterator<Entry<K, V>> it = delegate.entrySet().iterator();

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public Entry<K, V> next() {
                            if (first) {
                                first = false;
                                throw new ConcurrentModificationException("Injected for test");
                            }
                            return it.next();
                        }
                    };
                }

                @Override
                public int size() {
                    return delegate.size();
                }
            };
        }

        /* The remaining Map methods delegate to the wrapped map – they are not used by the test. */
        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            return delegate.containsKey(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return delegate.containsValue(value);
        }

        @Override
        public V get(Object key) {
            return delegate.get(key);
        }

        @Override
        public V put(K key, V value) {
            return delegate.put(key, value);
        }

        @Override
        public V remove(Object key) {
            return delegate.remove(key);
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            delegate.putAll(m);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public Set<K> keySet() {
            return delegate.keySet();
        }

        @Override
        public Collection<V> values() {
            return delegate.values();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test with a long TTL so entries do not expire during the test.
        ttlCache = new TTLCache<>(60_000, -1);
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared so that subsequent tests start clean.
        ttlCache.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the background purge thread used by TTLCache.
        TTLCache.shutdown();
    }

    private static Stream<Arguments> sameEntriesProvider() {
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("a", 1);
        hashMap.put("b", 2);
        Map<String, Integer> linkedHashMap = new LinkedHashMap<>();
        linkedHashMap.put("b", 2);
        linkedHashMap.put("a", 1);
        return Stream.of(Arguments.of("HashMap with same entries", hashMap), Arguments.of("LinkedHashMap with same entries (different insertion order)", linkedHashMap));
    }

    private static Stream<Arguments> differentEntriesProvider() {
        Map<String, Integer> missingKey = new HashMap<>();
        missingKey.put("a", 1);
        // 'b' missing, 'c' extra
        missingKey.put("c", 3);
        Map<String, Integer> differentValue = new HashMap<>();
        differentValue.put("a", 10);
        differentValue.put("b", 2);
        return Stream.of(Arguments.of("Map missing key 'b' and having extra key 'c'", missingKey), Arguments.of("Map with same keys but different value for 'a'", differentValue));
    }

    private static Stream<Arguments> nonMapArgumentsProvider() {
        return Stream.of(Arguments.of("String argument", "some string"), Arguments.of("ArrayList argument", new ArrayList<>()));
    }

    private static Stream<Arguments> nullHandlingDifferencesProvider() {
        Map<String, Integer> nullValueDiff = new HashMap<>();
        // null key but different value
        nullValueDiff.put(null, 5);
        nullValueDiff.put("x", 5);
        Map<String, Integer> missingNullKey = new HashMap<>();
        // no null entry
        missingNullKey.put("x", 5);
        return Stream.of(Arguments.of("Map with null key but different value", nullValueDiff), Arguments.of("Map missing the null key entry", missingNullKey));
    }

    @Test
    void testEqualsSameInstance() {
        assertTrue(ttlCache.equals(ttlCache), "Cache should be equal to itself");
    }

    @Test
    void testEqualsAnotherTTLCacheWithSameEntries() {
        TTLCache<Integer, String> other = new TTLCache<>(60_000, -1);
        other.put(1, "A");
        other.put(2, "B");
        other.put(3, "C");
        assertTrue(ttlCache.equals(other), "Two TTLCache instances with identical entries should be equal");
        assertTrue(other.equals(ttlCache), "Equality should be symmetric");
    }

    @Test
    void testEqualsStandardMapWithSameEntries() {
        Map<Integer, String> hashMap = new HashMap<>();
        hashMap.put(1, "A");
        hashMap.put(2, "B");
        hashMap.put(3, "C");
        assertTrue(ttlCache.equals(hashMap), "TTLCache should be equal to any Map with the same entry set");
        assertTrue(hashMap.equals(ttlCache), "Equality should be symmetric with standard Map implementations");
    }

    @Test
    void testEqualsDifferentEntries() {
        TTLCache<Integer, String> other = new TTLCache<>(60_000, -1);
        other.put(1, "A");
        other.put(2, "B");
        other.put(3, "DIFFERENT");
        assertFalse(ttlCache.equals(other), "Caches with differing values should not be equal");
    }

    @Test
    void testEqualsDifferentSize() {
        TTLCache<Integer, String> other = new TTLCache<>(60_000, -1);
        other.put(1, "A");
        // only two entries
        other.put(2, "B");
        assertFalse(ttlCache.equals(other), "Caches with different number of entries should not be equal");
    }

    @Test
    void testEqualsNonMapObject() {
        Object notAMap = "I am not a map";
        assertFalse(ttlCache.equals(notAMap), "TTLCache should not be equal to an object that is not a Map");
    }

    @Test
    void testEqualsNull() {
        assertFalse(ttlCache.equals(null), "TTLCache should not be equal to null");
    }

    /**
     * Equality with another Map having the same entries **
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("sameEntriesProvider")
    void testEqualsWithSameEntries(String description, Map<String, Integer> other) {
        TTLCache<String, Integer> cache = new TTLCache<>(60_000, -1);
        cache.put("a", 1);
        cache.put("b", 2);
        assertTrue(cache.equals(other), description);
        // Symmetry check – most standard maps implement equals symmetrically.
        assertTrue(other.equals(cache), "Symmetry: " + description);
    }

    /**
     * Inequality with another Map having different entries **
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("differentEntriesProvider")
    void testEqualsWithDifferentEntries(String description, Map<String, Integer> other) {
        TTLCache<String, Integer> cache = new TTLCache<>(60_000, -1);
        cache.put("a", 1);
        cache.put("b", 2);
        assertFalse(cache.equals(other), description);
    }

    /**
     * Equality with empty map **
     */
    @Test
    void testEqualsWithEmptyMapWhenCacheIsEmpty() {
        TTLCache<String, Integer> emptyCache = new TTLCache<>(60_000, -1);
        assertTrue(emptyCache.equals(Collections.emptyMap()), "Both maps empty → should be equal");
        assertTrue(Collections.emptyMap().equals(emptyCache), "Symmetry for empty maps");
    }

    /**
     * Inequality when one map is empty and the other is not **
     */
    @Test
    void testEqualsEmptyMapVsNonEmptyCache() {
        assertFalse(ttlCache.equals(Collections.emptyMap()), "Non‑empty cache vs empty map → should be false");
    }

    /**
     * Null argument handling **
     */
    @Test
    void testEqualsNullArgument() {
        assertFalse(ttlCache.equals(null), "Passing null must return false");
    }

    /**
     * Non‑Map argument handling **
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nonMapArgumentsProvider")
    void testEqualsWithNonMapArgument(String description, Object other) {
        assertFalse(ttlCache.equals(other), description);
    }

    /**
     * Equality with null keys/values **
     */
    @Test
    void testEqualsWithNullKeyAndNullValue() {
        TTLCache<String, Integer> cache = new TTLCache<>(60_000, -1);
        cache.put(null, null);
        cache.put("x", 5);
        Map<String, Integer> map = new HashMap<>();
        map.put(null, null);
        map.put("x", 5);
        assertTrue(cache.equals(map), "Both contain null→null and x→5 entries");
        assertTrue(map.equals(cache), "Symmetry with null key/value");
    }

    /**
     * Inequality when null handling differs **
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullHandlingDifferencesProvider")
    void testInequalityWhenNullHandlingDiffers(String description, Map<String, Integer> other) {
        TTLCache<String, Integer> cache = new TTLCache<>(60_000, -1);
        cache.put(null, null);
        cache.put("x", 5);
        assertFalse(cache.equals(other), description);
    }

    /**
     * Propagation of ConcurrentModificationException from the argument map **
     */
    @Test
    void testEqualsPropagatesConcurrentModificationException() {
        // Build a TTLCache with a single entry.
        TTLCache<String, String> cache = new TTLCache<>(60_000, -1);
        cache.put("k", "v");
        // Create a custom Map whose entrySet iterator throws CME.
        Map<String, String> throwingMap = new ThrowingMap<>(Collections.singletonMap("k", "v"));
        // The exception should bubble out of TTLCache.equals().
        assertThrows(ConcurrentModificationException.class, () -> cache.equals(throwingMap), "equals should propagate ConcurrentModificationException from the argument map");
    }
}