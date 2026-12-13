package com.cedarsoftware.util;

import org.junit.Test;

import java.util.AbstractMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.assertEquals;

/**
 * Test that {@link AbstractConcurrentNullSafeMap#hashCode()} computes the hash code as the sum of
 * {@code keyHash ^ valueHash} for each entry, handling {@code null} keys and values correctly.
 */
public class AbstractConcurrentNullSafeMap_hashCode_26_SBDTest {

    /**
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap} that simply
     * delegates to an internal {@link ConcurrentHashMap}.  This avoids the need for mocking
     * and ensures the internal map is properly initialised.
     */
    private static class ConcreteNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        private final ConcurrentHashMap<K, V> internalMap = new ConcurrentHashMap<>();

        ConcreteNullSafeMap() {
            super(); // calls the default constructor of the abstract class
        }

        @Override
        public Set<Map.Entry<K, V>> entrySet() {
            return internalMap.entrySet();
        }

        @Override
        public V get(Object key) {
            return internalMap.get(key);
        }

        @Override
        public boolean containsKey(Object key) {
            return internalMap.containsKey(key);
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
        public void putAll(Map<? extends K, ? extends V> m) {
            internalMap.putAll(m);
        }

        @Override
        public void clear() {
            internalMap.clear();
        }

        @Override
        public int size() {
            return internalMap.size();
        }

        @Override
        public boolean isEmpty() {
            return internalMap.isEmpty();
        }

        @Override
        public boolean containsValue(Object value) {
            return internalMap.containsValue(value);
        }

        // The remaining ConcurrentMap methods are already implemented in the abstract class
        // using the protected {@code internalMap} field, so no further overrides are needed.
    }

    @Test
    public void testHashCode() {
        // Create a concrete instance of the abstract map
        ConcreteNullSafeMap<String, Integer> map = new ConcreteNullSafeMap<>();

        // Populate the map with deterministic entries, including null key/value
        map.put("a", 1);          // both non‑null
        map.put(null, 2);         // null key
        map.put("c", null);       // null value

        // Manually compute the expected hash code according to the implementation:
        // h = Σ (keyHash ^ valueHash)
        // "a".hashCode() = 97, 1.hashCode() = 1   => 97 ^ 1 = 96
        // null key => 0, 2.hashCode() = 2        => 0 ^ 2 = 2
        // "c".hashCode() = 99, null value => 0   => 99 ^ 0 = 99
        // Total = 96 + 2 + 99 = 197
        int expectedHash = 197;

        // Verify that the real hashCode() produces the expected result
        assertEquals("Hash code should be the sum of keyHash ^ valueHash for each entry",
                expectedHash, map.hashCode());
    }
}
