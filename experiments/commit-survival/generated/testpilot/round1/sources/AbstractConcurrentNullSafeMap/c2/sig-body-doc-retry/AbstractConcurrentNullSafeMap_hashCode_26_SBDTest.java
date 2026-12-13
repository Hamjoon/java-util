package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@code hashCode()} implementation of {@link AbstractConcurrentNullSafeMap}.
 * The test creates a concrete subclass that delegates to a {@link ConcurrentHashMap},
 * populates it with a mixture of null and non‑null keys/values, and verifies that the
 * computed hash code matches the specification:
 * <pre>
 *   sum over entries of (keyHash ^ valueHash)
 *   where keyHash/valueHash = 0 if the key/value is null, otherwise their hashCode()
 * </pre>
 */
public class AbstractConcurrentNullSafeMap_hashCode_26_SBDTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that forwards all operations to an internal {@link ConcurrentHashMap}.
     *
     * The superclass {@code AbstractConcurrentNullSafeMap} requires a
     * {@link ConcurrentMap} to be supplied via its constructor, so we pass the
     * internal delegate map to {@code super(...)}.
     */
    private static class SimpleMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        private final ConcurrentHashMap<K, V> delegate = new ConcurrentHashMap<>();

        SimpleMap() {
            // AbstractConcurrentNullSafeMap expects a ConcurrentMap in its constructor.
            super(delegate);
        }

        @Override public Set<Map.Entry<K, V>> entrySet() { return delegate.entrySet(); }
        @Override public int size() { return delegate.size(); }
        @Override public boolean isEmpty() { return delegate.isEmpty(); }
        @Override public boolean containsKey(Object key) { return delegate.containsKey(key); }
        @Override public boolean containsValue(Object value) { return delegate.containsValue(value); }
        @Override public V get(Object key) { return delegate.get(key); }
        @Override public V put(K key, V value) { return delegate.put(key, value); }
        @Override public V remove(Object key) { return delegate.remove(key); }
        @Override public void putAll(Map<? extends K, ? extends V> m) { delegate.putAll(m); }
        @Override public void clear() { delegate.clear(); }
        @Override public V putIfAbsent(K key, V value) { return delegate.putIfAbsent(key, value); }
        @Override public boolean remove(Object key, Object value) { return delegate.remove(key, value); }
        @Override public boolean replace(K key, V oldValue, V newValue) { return delegate.replace(key, oldValue, newValue); }
        @Override public V replace(K key, V value) { return delegate.replace(key, value); }
    }

    @Test
    public void testHashCode() {
        SimpleMap<String, Integer> map = new SimpleMap<>();

        // Populate with a mixture of null / non‑null keys and values
        map.put("a", 1);          // both non‑null
        map.put(null, 2);         // null key
        map.put("b", null);       // null value
        map.put(null, null);      // both null (overwrites previous null key entry)

        // Compute expected hash code according to the contract
        int expected = 0;
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            int keyHash   = (e.getKey()   == null) ? 0 : e.getKey().hashCode();
            int valueHash = (e.getValue() == null) ? 0 : e.getValue().hashCode();
            expected += keyHash ^ valueHash;
        }

        // Verify that the map's hashCode matches the expected value
        assertEquals("hashCode should be the sum of keyHash ^ valueHash for each entry",
                     expected, map.hashCode());

        // Verify consistency: another map with the same entries yields the same hash code
        SimpleMap<String, Integer> map2 = new SimpleMap<>();
        map2.put("a", 1);
        map2.put(null, null);
        map2.put("b", null);
        // note: map2 does not contain the (null,2) entry because the original map's null key was overwritten
        assertEquals("Two maps with identical entry sets must have identical hash codes",
                     map.hashCode(), map2.hashCode());
    }
}
