package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Set;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#replace(Object, Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_replace_17_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates to a {@link ConcurrentHashMap}.  Only the abstract
     * {@code entrySet()} method needs to be supplied; all other map
     * operations are handled by the superclass.
     */
    private static class SimpleConcurrentNullSafeMap<K, V>
            extends AbstractConcurrentNullSafeMap<K, V>
    {
        private final ConcurrentHashMap<K, V> delegate = new ConcurrentHashMap<>();

        /** Required constructor – forwards the backing map to the superclass. */
        SimpleConcurrentNullSafeMap() {
            super((ConcurrentMap<Object, Object>) delegate);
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
        public boolean containsKey(Object key) {
            return delegate.containsKey(key);
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public Set<Map.Entry<K, V>> entrySet() {
            return delegate.entrySet();
        }
    }

    @Test
    public void testReplace() {
        SimpleConcurrentNullSafeMap<String, Integer> map = new SimpleConcurrentNullSafeMap<>();

        // 1. replace on a missing key must return false and leave the map unchanged
        assertFalse("replace should return false when key is absent", map.replace("missing", 1, 2));
        assertNull("no entry should be created for missing key", map.get("missing"));

        // 2. put a key/value pair and attempt a replace with a non‑matching old value
        map.put("key", 10);
        assertFalse("replace should return false when old value does not match", map.replace("key", 99, 20));
        assertEquals("value must remain unchanged after failed replace", Integer.valueOf(10), map.get("key"));

        // 3. successful replace when old value matches
        assertTrue("replace should return true when old value matches", map.replace("key", 10, 20));
        assertEquals("value must be updated after successful replace", Integer.valueOf(20), map.get("key"));

        // 4. replace with null new value (null‑safe maps allow null values)
        //    The underlying ConcurrentHashMap does not permit nulls, so we test
        //    that the method throws NullPointerException rather than silently failing.
        try {
            map.replace("key", 20, null);
            fail("Expected NullPointerException when attempting to store null value");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
