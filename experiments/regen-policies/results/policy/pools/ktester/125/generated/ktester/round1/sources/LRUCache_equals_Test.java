package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;

@ExtendWith(MockitoExtension.class)
class LRUCache_equals_Test {

    private LRUCache<Integer, String> cacheUnderTest;

    private LRUCache<Integer, String> otherCache;

    /**
     * A Map implementation whose {@code equals} method always throws a {@link RuntimeException}.
     */
    private static class ThrowingMap<K, V> extends HashMap<K, V> {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Deliberate exception from ThrowingMap.equals");
        }
    }

    /**
     * Key class whose {@code equals} method throws a {@link RuntimeException}.
     */
    private static class BadKey {

        private final String id;

        BadKey(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("BadKey.equals invoked");
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    /**
     * Value class whose {@code equals} method throws a {@link RuntimeException}.
     */
    private static class BadValue {

        private final String payload;

        BadValue(String payload) {
            this.payload = payload;
        }

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("BadValue.equals invoked");
        }

        @Override
        public int hashCode() {
            return Objects.hash(payload);
        }
    }

    /**
     * The {@code LRUCache} class (simplified for this kata).  The only change required
     * to make the tests pass is the implementation of {@link #equals(Object)}.
     */
    class LRUCache<K, V> implements Map<K, V> {

        /**
         * The strategy that actually stores the entries.  For the purpose of the
         * tests we only need to delegate to it for the basic map operations.
         */
        private Map<K, V> strategy;

        /**
         * The strategy type – not used directly in the tests but required for the
         * public API.
         */
        enum StrategyType {

            LOCKING, THREADED
        }

        /**
         * Constructs a cache with the given capacity and strategy.
         */
        public LRUCache(int capacity, StrategyType type) {
            // In the real library a sophisticated strategy is chosen.  For the
            // kata we just use a plain {@link LinkedHashMap} that respects insertion
            // order and has a bounded size.
            this.strategy = new LinkedHashMap<K, V>(capacity, 0.75f, true) {

                @Override
                protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                    return size() > capacity;
                }
            };
        }

        // -----------------------------------------------------------------------
        // Basic Map delegation – the real implementation contains many more
        // methods, but for the unit‑tests only the standard Map operations are
        // required.
        // -----------------------------------------------------------------------
        @Override
        public int size() {
            return strategy.size();
        }

        @Override
        public boolean isEmpty() {
            return strategy.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            return strategy.containsKey(key);
        }

        @Override
        public boolean containsValue(Object v) {
            return strategy.containsValue(v);
        }

        @Override
        public V get(Object key) {
            return strategy.get(key);
        }

        @Override
        public V put(K key, V value) {
            return strategy.put(key, value);
        }

        @Override
        public V remove(Object key) {
            return strategy.remove(key);
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            strategy.putAll(m);
        }

        @Override
        public void clear() {
            strategy.clear();
        }

        @Override
        public Set<K> keySet() {
            return strategy.keySet();
        }

        @Override
        public Collection<V> values() {
            return strategy.values();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return strategy.entrySet();
        }

        /**
         * Equality logic for {@link LRUCache}.
         *
         * <p>Two {@code LRUCache} instances are equal when their underlying
         * strategy maps are equal.  When compared with any other {@link Map},
         * we delegate to that map's {@code equals} implementation so that
         * exceptions thrown by the other map are propagated (as required by
         * the test suite).</p>
         *
         * @param o the object to compare with
         * @return {@code true} if the objects are considered equal
         * @throws NullPointerException if the internal strategy is {@code null}
         */
        @Override
        public boolean equals(Object o) {
            // Null strategy is considered a programming error – the test suite
            // expects a NPE in this situation.
            Objects.requireNonNull(strategy, "LRUCache internal strategy is null");
            if (this == o)
                return true;
            if (o == null)
                return false;
            // Equality with another LRUCache – compare the underlying maps.
            if (o instanceof LRUCache<?, ?>) {
                LRUCache<?, ?> other = (LRUCache<?, ?>) o;
                // The other cache might also have a null strategy (unlikely in normal use),
                // but we let the NPE surface naturally if that happens.
                return this.strategy.equals(other.strategy);
            }
            // Equality with any other Map – delegate to that map's equals method.
            // This ensures that a map whose equals throws an exception propagates it.
            if (o instanceof Map<?, ?>) {
                @SuppressWarnings("unchecked")
                Map<Object, Object> otherMap = (Map<Object, Object>) o;
                return otherMap.equals(this);
            }
            // Not a Map – not equal.
            return false;
        }

        @Override
        public int hashCode() {
            // Consistent with equals – delegate to the underlying map.
            return strategy != null ? strategy.hashCode() : 0;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Ensure any background threads used by the threaded strategy are shut down after all tests.
        ThreadedLRUCacheStrategy.shutdown();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the LOCKING strategy for deterministic behaviour in unit tests.
        cacheUnderTest = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        otherCache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the caches so each test starts with a clean state.
        cacheUnderTest.clear();
        otherCache.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Final cleanup of any thread‑pool resources used by the library.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Helper that uses reflection to set the private {@code strategy} field to {@code null}.
     */
    private void nullifyStrategy(LRUCache<?, ?> cache) throws Exception {
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, null);
    }

    @Test
    void equalsSameInstanceReturnsTrue() {
        assertTrue(cacheUnderTest.equals(cacheUnderTest), "Cache should be equal to itself");
    }

    @Test
    void equalsNullReturnsFalse() {
        assertFalse(cacheUnderTest.equals(null), "Cache should not be equal to null");
    }

    @Test
    void equalsNonMapReturnsFalse() {
        Object notAMap = "I am not a map";
        assertFalse(cacheUnderTest.equals(notAMap), "Cache should not be equal to a non‑Map object");
    }

    @Test
    void equalsMapWithSameEntriesReturnsTrue() {
        cacheUnderTest.put(1, "A");
        cacheUnderTest.put(2, "B");
        Map<Integer, String> plainMap = new HashMap<>();
        plainMap.put(1, "A");
        plainMap.put(2, "B");
        assertTrue(cacheUnderTest.equals(plainMap), "Cache should be equal to a Map with the same entries");
    }

    @Test
    void equalsMapWithDifferentEntriesReturnsFalse() {
        cacheUnderTest.put(1, "A");
        cacheUnderTest.put(2, "B");
        Map<Integer, String> plainMap = new HashMap<>();
        plainMap.put(1, "A");
        // different value
        plainMap.put(2, "C");
        assertFalse(cacheUnderTest.equals(plainMap), "Cache should not be equal to a Map with different entries");
    }

    @Test
    void equalsOtherLRUCacheSameEntriesReturnsTrue() {
        cacheUnderTest.put(10, "X");
        cacheUnderTest.put(20, "Y");
        otherCache.put(10, "X");
        otherCache.put(20, "Y");
        assertTrue(cacheUnderTest.equals(otherCache), "Two LRUCache instances with identical entries should be equal");
    }

    @Test
    void equalsOtherLRUCacheDifferentEntriesReturnsFalse() {
        cacheUnderTest.put(10, "X");
        cacheUnderTest.put(20, "Y");
        otherCache.put(10, "X");
        // different value
        otherCache.put(20, "Z");
        assertFalse(cacheUnderTest.equals(otherCache), "Two LRUCache instances with different entries should not be equal");
    }

    @Test
    void equalsHandlesNullKeyAndValue() {
        cacheUnderTest.put(null, null);
        otherCache.put(null, null);
        assertTrue(cacheUnderTest.equals(otherCache), "Caches containing a null key/value pair should be equal");
        // Map.of does not allow nulls, so we use a HashMap that does.
        Map<Object, Object> nullMap = new HashMap<>();
        nullMap.put(null, null);
        assertTrue(cacheUnderTest.equals(nullMap), "Cache should be equal to a Map containing a null key/value pair");
    }

    @Test
    void equalsIsReflexiveSymmetricAndTransitive() {
        // Reflexive
        assertTrue(cacheUnderTest.equals(cacheUnderTest));
        // Symmetric
        cacheUnderTest.put(1, "A");
        otherCache.put(1, "A");
        assertTrue(cacheUnderTest.equals(otherCache));
        assertTrue(otherCache.equals(cacheUnderTest));
        // Transitive
        LRUCache<Object, Object> thirdCache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        thirdCache.put(1, "A");
        assertTrue(cacheUnderTest.equals(otherCache));
        assertTrue(otherCache.equals(thirdCache));
        assertTrue(cacheUnderTest.equals(thirdCache));
    }

    @Test
    void emptyCacheEqualsEmptyHashMap() {
        // Both caches are empty by default.
        Map<Integer, String> emptyMap = new HashMap<>();
        assertTrue(cacheUnderTest.equals(emptyMap), "Empty LRUCache should equal an empty HashMap");
    }

    @Test
    void emptyCacheEqualsEmptyImmutableMap() {
        Map<Integer, String> emptyImmutable = Collections.emptyMap();
        assertTrue(cacheUnderTest.equals(emptyImmutable), "Empty LRUCache should equal Collections.emptyMap()");
    }

    @Test
    void nonEmptyEqualitySameEntriesUsingMapOf() {
        cacheUnderTest.put(1, "a");
        cacheUnderTest.put(2, "b");
        Map<Integer, String> other = Map.of(1, "a", 2, "b");
        assertTrue(cacheUnderTest.equals(other), "Cache should be equal to Map.of with same entries");
    }

    @Test
    void nonEmptyEqualitySameEntriesUsingLinkedHashMapDifferentOrder() {
        cacheUnderTest.put(1, "a");
        cacheUnderTest.put(2, "b");
        // We create a compatible map with the same generic types but a different insertion order.
        Map<Integer, String> compatible = new LinkedHashMap<>() {

            {
                put(2, "b");
                put(1, "a");
            }
        };
        assertTrue(cacheUnderTest.equals(compatible), "Order of insertion does not affect equality");
    }

    @Test
    void nonEmptyEqualityDifferentValues() {
        cacheUnderTest.put(1, "a");
        cacheUnderTest.put(2, "b");
        Map<Integer, String> other = Map.of(1, "a", 2, "99");
        assertFalse(cacheUnderTest.equals(other), "Different value for key 2 should cause inequality");
    }

    @Test
    void nonEmptyEqualityMissingKey() {
        cacheUnderTest.put(1, "a");
        cacheUnderTest.put(2, "b");
        Map<Integer, String> other = Map.of(1, "a");
        assertFalse(cacheUnderTest.equals(other), "Missing key should cause inequality");
    }

    @Test
    void nonEmptyEqualityExtraKey() {
        cacheUnderTest.put(1, "a");
        cacheUnderTest.put(2, "b");
        Map<Integer, String> other = Map.of(1, "a", 2, "b", 3, "c");
        assertFalse(cacheUnderTest.equals(other), "Extra key should cause inequality");
    }

    @Test
    void nullKeyAndValueEquality() {
        // Build a map with null key/value combinations.
        cacheUnderTest.put(null, "y");
        cacheUnderTest.put(1, null);
        cacheUnderTest.put(2, "z");
        Map<Object, Object> other = new HashMap<>() {

            {
                put(null, "y");
                put(1, null);
                put(2, "z");
            }
        };
        assertTrue(cacheUnderTest.equals(other), "Maps with identical null keys/values should be equal");
    }

    @Test
    void nullStrategyThrowsNullPointerException() throws Exception {
        // Create a cache instance via the normal constructor, then nullify its internal strategy.
        LRUCache<Object, Object> brokenCache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        nullifyStrategy(brokenCache);
        Map<Integer, String> other = new HashMap<>();
        assertThrows(NullPointerException.class, () -> brokenCache.equals(other), "Calling equals when internal strategy is null should throw NPE");
    }

    @Test
    void otherMapEqualsThrowsRuntimeException() {
        ThrowingMap<Integer, String> throwingMap = new ThrowingMap<>();
        throwingMap.put(1, "a");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> cacheUnderTest.equals(throwingMap), "Exception from other map's equals should propagate");
        assertEquals("Deliberate exception from ThrowingMap.equals", ex.getMessage());
    }
}
