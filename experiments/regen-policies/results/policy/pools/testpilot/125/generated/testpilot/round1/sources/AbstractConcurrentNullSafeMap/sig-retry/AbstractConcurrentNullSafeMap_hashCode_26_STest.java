package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#hashCode()}.
 */
public class AbstractConcurrentNullSafeMap_hashCode_26_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates to a {@link ConcurrentHashMap}. This is sufficient for
     * exercising the {@code hashCode()} implementation.
     */
    private static class SimpleConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        private final ConcurrentHashMap<K, V> delegate = new ConcurrentHashMap<>();

        @SuppressWarnings("unchecked")
        SimpleConcurrentNullSafeMap() {
            // AbstractConcurrentNullSafeMap expects a ConcurrentMap<Object,Object> in its constructor.
            // The delegate map is cast to that type (the implementation is type‑erased at runtime).
            super((ConcurrentMap<Object, Object>) (ConcurrentMap<?, ?>) delegate);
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
        public void clear() {
            delegate.clear();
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
        public void putAll(Map<? extends K, ? extends V> m) {
            delegate.putAll(m);
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return delegate.entrySet();
        }

        // ConcurrentMap methods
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
    public void testHashCode() {
        SimpleConcurrentNullSafeMap<String, Integer> map1 = new SimpleConcurrentNullSafeMap<>();
        SimpleConcurrentNullSafeMap<String, Integer> map2 = new SimpleConcurrentNullSafeMap<>();

        // Empty maps must have a hash code of 0 (sum of no entries)
        assertEquals(0, map1.hashCode());
        assertEquals(map1.hashCode(), map2.hashCode());

        // Populate both maps with the same entries, order does not matter
        map1.put("a", 1);
        map1.put("b", 2);
        map2.put("b", 2);
        map2.put("a", 1);

        // Hash codes should be equal for maps with identical entry sets
        assertEquals(map1.hashCode(), map2.hashCode());

        // Verify that the hash code equals the sum of the entry hash codes
        int expected = 0;
        for (Map.Entry<String, Integer> e : map1.entrySet()) {
            expected += e.hashCode();
        }
        assertEquals(expected, map1.hashCode());

        // Changing one map must change its hash code
        map2.put("c", 3);
        assertNotEquals(map1.hashCode(), map2.hashCode());
    }
}
