package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_equals_25_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap} that
     * forwards all operations to an internal {@link ConcurrentHashMap}.  The
     * abstract base class requires a {@code ConcurrentMap} to be supplied via its
     * constructor, so this subclass provides a no‑arg constructor that creates
     * the delegate map and passes it to {@code super(...)}.
     */
    private static class SimpleConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        private final ConcurrentHashMap<K, V> delegate;

        /** Public no‑arg constructor required by the test. */
        SimpleConcurrentNullSafeMap() {
            this(new ConcurrentHashMap<>());
        }

        /** Private constructor that does the actual wiring. */
        private SimpleConcurrentNullSafeMap(ConcurrentHashMap<K, V> map) {
            super(map);               // required by AbstractConcurrentNullSafeMap
            this.delegate = map;      // keep a reference for the overridden methods
        }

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

        @Override
        public Set<Entry<K, V>> entrySet() {
            return delegate.entrySet();
        }

        // --- ConcurrentMap specific methods ---------------------------------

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
    }

    @Test
    public void testEquals() {
        // --- Setup maps -------------------------------------------------------
        SimpleConcurrentNullSafeMap<String, Integer> mapA = new SimpleConcurrentNullSafeMap<>();
        mapA.put("one", 1);
        mapA.put("two", null);          // include a null value
        mapA.put("three", 3);

        // Equal map using a different concrete implementation (HashMap)
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("one", 1);
        hashMap.put("two", null);
        hashMap.put("three", 3);

        // Different size
        SimpleConcurrentNullSafeMap<String, Integer> mapDiffSize = new SimpleConcurrentNullSafeMap<>();
        mapDiffSize.put("one", 1);
        mapDiffSize.put("two", null);

        // Same size but different value for a key
        SimpleConcurrentNullSafeMap<String, Integer> mapDiffValue = new SimpleConcurrentNullSafeMap<>();
        mapDiffValue.put("one", 1);
        mapDiffValue.put("two", 99);    // different from null in mapA
        mapDiffValue.put("three", 3);

        // Same size, same keys, same values (different instance)
        SimpleConcurrentNullSafeMap<String, Integer> mapSameContent = new SimpleConcurrentNullSafeMap<>();
        mapSameContent.put("one", 1);
        mapSameContent.put("two", null);
        mapSameContent.put("three", 3);

        // --- Equality checks --------------------------------------------------
        // Reflexive
        assertTrue("Map should be equal to itself", mapA.equals(mapA));

        // Equality with a different Map implementation having identical content
        assertTrue("Map should be equal to a HashMap with the same entries", mapA.equals(hashMap));
        assertTrue("HashMap should be equal to the AbstractConcurrentNullSafeMap with the same entries",
                hashMap.equals(mapA));

        // Equality with another instance of the same concrete subclass
        assertTrue("Two maps with identical content should be equal", mapA.equals(mapSameContent));

        // Inequality due to different size
        assertFalse("Maps with different sizes must not be equal", mapA.equals(mapDiffSize));

        // Inequality due to differing value for an existing key
        assertFalse("Maps with same keys but different values must not be equal", mapA.equals(mapDiffValue));

        // Inequality when compared with a non‑Map object
        assertFalse("Map should not be equal to an object of a different type", mapA.equals("not a map"));

        // Inequality when compared with null
        assertFalse("Map should not be equal to null", mapA.equals(null));
    }
}
