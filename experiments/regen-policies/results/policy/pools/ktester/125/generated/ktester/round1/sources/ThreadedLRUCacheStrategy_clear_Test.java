package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_clear_Test {

    /**
     * Cache instance used in each test.
     */
    private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * Simple wrapper that implements {@link ConcurrentMap} but delegates all
     * operations to an underlying map except {@code clear()}, which throws
     * {@link UnsupportedOperationException}. Used for the unmodifiable‑cache test.
     */
    private static class UnmodifiableConcurrentMap<K, V> implements ConcurrentMap<K, V> {

        private final ConcurrentMap<K, V> delegate;

        UnmodifiableConcurrentMap(ConcurrentMap<K, V> delegate) {
            this.delegate = delegate;
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }

        // All other methods simply delegate.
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
        public java.util.Set<K> keySet() {
            return delegate.keySet();
        }

        @Override
        public java.util.Collection<V> values() {
            return delegate.values();
        }

        @Override
        public java.util.Set<Entry<K, V>> entrySet() {
            return delegate.entrySet();
        }

        @Override
        public V putIfAbsent(K key, V value) {
            return delegate.putIfAbsent(key, value);
        }

        @Override
        public boolean remove(Object key, Object value) {
            return delegate.remove(key, value);
        }

        @Override
        public boolean replace(K key, V oldValue, V newValue) {
            return delegate.replace(key, oldValue, newValue);
        }

        @Override
        public V replace(K key, V value) {
            return delegate.replace(key, value);
        }

        @Override
        public V getOrDefault(Object key, V defaultValue) {
            return delegate.getOrDefault(key, defaultValue);
        }

        @Override
        public void forEach(java.util.function.BiConsumer<? super K, ? super V> action) {
            delegate.forEach(action);
        }

        @Override
        public void replaceAll(java.util.function.BiFunction<? super K, ? super V, ? extends V> function) {
            delegate.replaceAll(function);
        }

        @Override
        public V computeIfAbsent(K key, java.util.function.Function<? super K, ? extends V> mappingFunction) {
            return delegate.computeIfAbsent(key, mappingFunction);
        }

        @Override
        public V computeIfPresent(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            return delegate.computeIfPresent(key, remappingFunction);
        }

        @Override
        public V compute(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            return delegate.compute(key, remappingFunction);
        }

        @Override
        public V merge(K key, V value, java.util.function.BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
            return delegate.merge(key, value, remappingFunction);
        }
    }

    /**
     * ConcurrentMap implementation whose {@code clear()} method always throws
     * a {@link RuntimeException}. Used for the RuntimeException propagation test.
     */
    private static class ExplodingConcurrentMap<K, V> extends ConcurrentHashMap<K, V> {

        @Override
        public void clear() {
            throw new RuntimeException("clear failed");
        }
    }

    /**
     * Creates a fresh cache before each test. The chosen capacity and cleanup
     * delay are arbitrary but valid (capacity ≥ 1, delay ≥ 10 ms) and keep the
     * internal scheduler from throwing IllegalArgumentException.
     */
    @BeforeEach
    void setupBeforeEach() {
        cache = new ThreadedLRUCacheStrategy<>(5, 50);
    }

    /**
     * Clears the cache after each test to avoid cross‑test contamination.
     * The {@code clear()} method itself is under test, but invoking it here
     * does not affect the assertions made in the test methods because it runs
     * after the test completes.
     */
    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            // Guard against a deliberately‑null internal cache (see the NPE test).
            try {
                cache.clear();
            } catch (Throwable ignored) {
                // The test already verified the expected exception.
            }
        }
    }

    /**
     * Shuts down the shared scheduler used by all {@link ThreadedLRUCacheStrategy}
     * instances. This prevents thread‑leak warnings when the test suite finishes.
     */
    @AfterAll
    static void teardownAfterAll() {
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Verifies that {@code clear()} removes all entries from a populated cache.
     */
    @Test
    void clear_RemovesAllEntries_WhenCacheIsPopulated() {
        // given: a cache containing three entries
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        assertEquals(3, cache.size(), "Pre‑condition: cache should contain three items");
        // when: clear is invoked
        cache.clear();
        // then: the cache reports as empty
        assertTrue(cache.isEmpty(), "Cache should be empty after clear()");
        assertEquals(0, cache.size(), "Size must be zero after clear()");
        assertFalse(cache.containsKey("one"), "Previously stored key must be absent");
    }

    /**
     * Verifies that invoking {@code clear()} on an already empty cache does
     * not cause errors and leaves the cache empty.
     */
    @Test
    void clear_OnEmptyCacheLeavesItEmpty() {
        // given: a newly created cache (implicitly empty)
        assertTrue(cache.isEmpty(), "Cache should start empty");
        // when: clear is invoked
        cache.clear();
        // then: the cache remains empty
        assertTrue(cache.isEmpty(), "Cache should remain empty after clear()");
        assertEquals(0, cache.size(), "Size must stay zero after clear()");
    }

    /**
     * After a clear, the cache must accept new entries normally.
     */
    @Test
    void clear_SubsequentPutWorks_AfterCacheWasCleared() {
        // given: a populated cache
        cache.put("a", 10);
        cache.put("b", 20);
        assertEquals(2, cache.size());
        // when: clear is called
        cache.clear();
        // then: cache is empty
        assertTrue(cache.isEmpty());
        // and when: a new entry is put
        cache.put("c", 30);
        // then: the new entry is stored correctly
        assertEquals(1, cache.size(), "Size after new put must be 1");
        assertEquals(30, cache.get("c"));
    }

    /**
     * Populate the cache using {@code putAll()}, then clear and verify emptiness.
     */
    @Test
    void clear_AfterPutAll_RemovesAllEntries() {
        // given: a map with several entries
        Map<String, Integer> source = new HashMap<>();
        source.put("x", 100);
        source.put("y", 200);
        source.put("z", 300);
        // when: putAll is used to fill the cache
        cache.putAll(source);
        assertEquals(3, cache.size());
        // and when: clear is invoked
        cache.clear();
        // then: cache must be empty and previously stored keys absent
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());
        assertFalse(cache.containsKey("x"));
        assertNull(cache.get("x"));
    }

    /**
     * Setting the internal {@code cache} field to {@code null} must cause NPE on clear().
     */
    @Test
    void clear_NullInternalCache_ThrowsNullPointerException() throws Exception {
        // given: a cache instance with its internal map nulled via reflection
        setInternalCache(cache, null);
        // when / then: clear() should throw NullPointerException
        assertThrows(NullPointerException.class, cache::clear, "Calling clear() when internal cache is null must throw NPE");
        // restore a valid map so that @AfterEach does not fail
        setInternalCache(cache, new ConcurrentHashMap<>());
    }

    /**
     * Using an unmodifiable underlying map must cause UnsupportedOperationException on clear().
     */
    @Test
    void clear_UnmodifiableCache_ThrowsUnsupportedOperationException() throws Exception {
        // given: a ConcurrentMap whose clear() throws UnsupportedOperationException
        ConcurrentMap<String, Integer> delegate = new ConcurrentHashMap<>();
        ConcurrentMap<String, Integer> unmodifiable = new UnmodifiableConcurrentMap<>(delegate);
        setInternalCache(cache, unmodifiable);
        // when / then: clear() propagates the UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, cache::clear, "clear() should propagate UnsupportedOperationException from underlying map");
    }

    /**
     * A custom cache whose clear() throws RuntimeException must propagate that exception.
     */
    @Test
    void clear_CustomCacheThrowsRuntimeException_Propagates() throws Exception {
        // given: a ConcurrentMap that deliberately throws RuntimeException on clear()
        ConcurrentMap<String, Integer> explodingMap = new ExplodingConcurrentMap<>();
        setInternalCache(cache, explodingMap);
        // when / then: clear() propagates the RuntimeException
        RuntimeException ex = assertThrows(RuntimeException.class, cache::clear, "clear() should propagate RuntimeException from underlying map");
        assertEquals("clear failed", ex.getMessage());
    }

    /**
     * Replaces the private final field {@code cache} inside a
     * {@link ThreadedLRUCacheStrategy} instance via reflection.
     *
     * @param target the cache instance whose internal map is to be replaced
     * @param newMap the new map (may be {@code null})
     */
    @SuppressWarnings("unchecked")
    private static void setInternalCache(ThreadedLRUCacheStrategy<?, ?> target, ConcurrentMap<?, ?> newMap) throws Exception {
        Field field = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        field.setAccessible(true);
        field.set(target, newMap);
    }
}
