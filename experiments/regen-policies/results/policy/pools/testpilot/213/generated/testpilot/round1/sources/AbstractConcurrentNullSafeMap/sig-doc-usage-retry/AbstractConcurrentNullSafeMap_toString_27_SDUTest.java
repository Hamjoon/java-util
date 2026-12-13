package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

/**
 * Tests the {@code toString()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_toString_27_SDUTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates to a {@link ConcurrentHashMap}. This is sufficient for
     * exercising the {@code toString()} logic without pulling in any of the
     * library's own concrete map types.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        /**
         * The underlying map used for delegation.
         * The {@code AbstractConcurrentNullSafeMap} constructor requires a
         * {@link ConcurrentMap} to be supplied, so we create one here and
         * pass it to {@code super}. The field is then used for all map
         * operations.
         */
        private final ConcurrentMap<K, V> delegate;

        public TestMap() {
            // Create the delegate first, then pass it to the superclass.
            this.delegate = new ConcurrentHashMap<>();
            super(delegate);
        }

        @Override public int size() { return delegate.size(); }
        @Override public boolean isEmpty() { return delegate.isEmpty(); }
        @Override public boolean containsKey(Object key) { return delegate.containsKey(key); }
        @Override public boolean containsValue(Object value) { return delegate.containsValue(value); }
        @Override public V get(Object key) { return delegate.get(key); }
        @Override public V put(K key, V value) { return delegate.put(key, value); }
        @Override public V remove(Object key) { return delegate.remove(key); }
        @Override public void putAll(Map<? extends K, ? extends V> m) { delegate.putAll(m); }
        @Override public void clear() { delegate.clear(); }
        @Override public Set<Map.Entry<K, V>> entrySet() { return delegate.entrySet(); }

        // The following methods are part of ConcurrentMap; they are not abstract in the
        // JDK 8+ default implementation, but older versions of the library may declare
        // them abstract. Providing simple delegations keeps the class concrete.
        @Override public V putIfAbsent(K key, V value) { return delegate.putIfAbsent(key, value); }
        @Override public boolean remove(Object key, Object value) { return delegate.remove(key, value); }
        @Override public boolean replace(K key, V oldValue, V newValue) { return delegate.replace(key, oldValue, newValue); }
        @Override public V replace(K key, V value) { return delegate.replace(key, value); }
    }

    @Test
    public void testToString() {
        TestMap<String, Integer> map = new TestMap<>();

        // Empty map should be represented as "{}"
        assertEquals("{}", map.toString());

        // Populate the map with a few entries
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Build the expected string using the same iteration order that the map uses.
        String expected = map.entrySet()
                .stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(Collectors.joining(", ", "{", "}"));

        assertEquals(expected, map.toString());
    }
}
