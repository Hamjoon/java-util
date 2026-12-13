package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code toString()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_toString_27_SDTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates all operations to an internal {@link LinkedHashMap}
     * so that iteration order is predictable.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        private final LinkedHashMap<K, V> delegate = new LinkedHashMap<>();

        /** Construct the superclass with a dummy concurrent map – the real storage is the {@code delegate}. */
        public TestMap() {
            super(new ConcurrentHashMap<>());   // satisfies the required constructor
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
    }

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        TestMap<String, Integer> map = new TestMap<>();
        assertEquals("{}", map.toString());

        // Populate map and verify the string representation respects insertion order
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertEquals("{a=1, b=2, c=3}", map.toString());

        // Modify map and ensure the representation updates accordingly
        map.remove("b");
        map.put("d", 4);
        assertEquals("{a=1, c=3, d=4}", map.toString());
    }
}
