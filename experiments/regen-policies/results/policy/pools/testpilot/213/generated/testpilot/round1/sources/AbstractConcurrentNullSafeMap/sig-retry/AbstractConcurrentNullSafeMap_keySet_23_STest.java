package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#keySet()}.
 */
public class AbstractConcurrentNullSafeMap_keySet_23_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates all operations to a {@link ConcurrentHashMap}.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        private final ConcurrentMap<K, V> delegate;

        /**
         * Constructs the test map and passes the underlying {@link ConcurrentHashMap}
         * to the {@link AbstractConcurrentNullSafeMap} constructor.
         */
        public TestMap() {
            super(delegate = new ConcurrentHashMap<>());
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
        public java.util.Set<java.util.Map.Entry<K, V>> entrySet() {
            return delegate.entrySet();
        }
    }

    @Test
    public void testKeySet() {
        // Arrange: create map and populate it
        TestMap<String, Integer> map = new TestMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);

        // Act: obtain the key set view
        Set<String> keys = map.keySet();

        // Assert: basic properties of the key set
        assertNotNull("keySet() must not return null", keys);
        assertEquals("keySet size must match map size", 2, keys.size());
        assertTrue("keySet must contain 'alpha'", keys.contains("alpha"));
        assertTrue("keySet must contain 'beta'", keys.contains("beta"));

        // Remove a key via the key set and verify map reflects the change
        assertTrue("keySet.remove should succeed for existing key", keys.remove("alpha"));
        assertFalse("Map must no longer contain removed key", map.containsKey("alpha"));
        assertEquals("Map size must decrease after removal via keySet", 1, map.size());
        assertFalse("keySet must no longer contain removed key", keys.contains("alpha"));

        // Add a new entry directly to the map and verify keySet reflects it
        map.put("gamma", 3);
        assertTrue("keySet must reflect newly added key", keys.contains("gamma"));
        assertEquals("keySet size must update after map put", 2, keys.size());

        // Verify iterator's remove operation also updates the map
        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("beta".equals(k)) {
                it.remove(); // should remove from both keySet and map
            }
        }
        assertFalse("Map must not contain 'beta' after iterator removal", map.containsKey("beta"));
        assertEquals("Map size must be 1 after iterator removal", 1, map.size());
        assertFalse("keySet must not contain 'beta' after iterator removal", keys.contains("beta"));
    }
}
