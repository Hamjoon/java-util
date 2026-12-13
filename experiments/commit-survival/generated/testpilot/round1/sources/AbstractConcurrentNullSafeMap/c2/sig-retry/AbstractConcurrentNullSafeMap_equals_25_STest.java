package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_equals_25_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates all operations to a {@link ConcurrentHashMap}.  This
     * allows us to exercise the {@code equals(Object)} implementation without
     * depending on any other concrete classes from the library.
     */
    private static class SimpleMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        private final ConcurrentMap<K, V> delegate;

        /** Public no‑arg constructor required by the test. */
        SimpleMap() {
            this(new ConcurrentHashMap<>());
        }

        /** Constructor that forwards the supplied map to the superclass. */
        private SimpleMap(ConcurrentMap<K, V> map) {
            super(map);
            this.delegate = map;
        }

        @Override
        public V put(K key, V value) {
            return delegate.put(key, value);
        }

        @Override
        public V get(Object key) {
            return delegate.get(key);
        }

        @Override
        public V remove(Object key) {
            return delegate.remove(key);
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
        public Set<Entry<K, V>> entrySet() {
            return delegate.entrySet();
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public void clear() {
            delegate.clear();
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
    public void testEquals() {
        // Two maps with identical contents should be equal
        SimpleMap<String, Integer> map1 = new SimpleMap<>();
        SimpleMap<String, Integer> map2 = new SimpleMap<>();

        map1.put("one", 1);
        map1.put("two", 2);
        map2.put("one", 1);
        map2.put("two", 2);

        assertTrue("Maps with same entries must be equal", map1.equals(map2));
        assertTrue("Equality must be symmetric", map2.equals(map1));

        // Maps that differ in size are not equal
        map2.put("three", 3);
        assertFalse("Maps with different sizes must not be equal", map1.equals(map2));

        // Equality with a standard HashMap that has the same entries
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("one", 1);
        hashMap.put("two", 2);
        assertTrue("AbstractConcurrentNullSafeMap should be equal to a regular Map with same entries",
                map1.equals(hashMap));

        // Equality with an object of a different type must be false
        assertFalse("Map must not be equal to an unrelated object", map1.equals("not a map"));

        // Equality with null must be false
        assertFalse("Map must not be equal to null", map1.equals(null));
    }
}
