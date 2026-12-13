package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code hashCode()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_hashCode_26_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates all operations to an internal {@link ConcurrentMap}.
     */
    private static class SimpleMap<K, V> extends AbstractConcurrentNullSafeMap<K, V>
            implements ConcurrentMap<K, V> {

        private final ConcurrentMap<K, V> delegate = new ConcurrentHashMap<>();

        /** Pass the delegate to the superclass constructor. */
        SimpleMap() {
            super(delegate);
        }

        @Override public Set<Entry<K, V>> entrySet() { return delegate.entrySet(); }
        @Override public int size() { return delegate.size(); }
        @Override public boolean isEmpty() { return delegate.isEmpty(); }
        @Override public boolean containsKey(Object key) { return delegate.containsKey(key); }
        @Override public boolean containsValue(Object value) { return delegate.containsValue(value); }
        @Override public V get(Object key) { return delegate.get(key); }
        @Override public V put(K key, V value) { return delegate.put(key, value); }
        @Override public V remove(Object key) { return delegate.remove(key); }
        @Override public void clear() { delegate.clear(); }

        // ConcurrentMap methods – simple delegation
        @Override public V putIfAbsent(K key, V value) { return delegate.putIfAbsent(key, value); }

        @Override public boolean remove(Object key, Object value) {
            return delegate.remove(key, value);
        }

        @Override public boolean replace(K key, V oldValue, V newValue) {
            return delegate.replace(key, oldValue, newValue);
        }

        @Override public V replace(K key, V value) {
            return delegate.replace(key, value);
        }
    }

    @Test
    public void testHashCode() {
        SimpleMap<String, String> map = new SimpleMap<>();

        // Populate the map with a mixture of null and non‑null keys/values
        map.put("a", "1");
        map.put(null, "2");
        map.put("b", null);
        map.put(null, null); // this will replace the previous null key entry

        // Expected hash calculation follows the implementation in AbstractConcurrentNullSafeMap
        int expected = 0;
        for (Map.Entry<String, String> e : map.entrySet()) {
            String key = e.getKey();
            String value = e.getValue();
            int keyHash = (key == null) ? 0 : key.hashCode();
            int valueHash = (value == null) ? 0 : value.hashCode();
            expected += keyHash ^ valueHash;
        }

        assertEquals("hashCode should match the sum of keyHash ^ valueHash for each entry",
                     expected, map.hashCode());
    }
}
