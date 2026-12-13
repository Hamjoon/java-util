package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#equals(Object)}.
 */
public class AbstractConcurrentNullSafeMap_equals_25_SBUTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates to an internal {@link ConcurrentHashMap}.
     */
    private static class SimpleMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        private final ConcurrentHashMap<String, Integer> delegate = new ConcurrentHashMap<>();

        SimpleMap() {
            // AbstractConcurrentNullSafeMap expects a backing ConcurrentMap in its constructor.
            super(delegate);
        }

        @Override
        public Integer get(Object key) {
            return delegate.get(key);
        }

        @Override
        public boolean containsKey(Object key) {
            return delegate.containsKey(key);
        }

        @Override
        public Integer put(String key, Integer value) {
            return delegate.put(key, value);
        }

        @Override
        public Integer remove(Object key) {
            return delegate.remove(key);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public Set<Entry<String, Integer>> entrySet() {
            return delegate.entrySet();
        }

        @Override
        public int size() {
            return delegate.size();
        }
    }

    @Test
    public void testEquals() {
        // Prepare the AbstractConcurrentNullSafeMap instance
        SimpleMap map = new SimpleMap();
        map.put("a", 1);
        map.put("b", 2);

        // 1. Equality with another map having the same entries
        Map<String, Integer> same = new HashMap<>();
        same.put("a", 1);
        same.put("b", 2);
        assertTrue("Map should be equal to another map with identical entries", map.equals(same));

        // 2. Equality with itself
        assertTrue("Map should be equal to itself", map.equals(map));

        // 3. Not equal to a map with a missing key
        Map<String, Integer> missingKey = new HashMap<>();
        missingKey.put("a", 1);
        assertFalse("Map should not be equal when the other map is missing a key", map.equals(missingKey));

        // 4. Not equal to a map with a different value for an existing key
        Map<String, Integer> differentValue = new HashMap<>();
        differentValue.put("a", 1);
        differentValue.put("b", 3);
        assertFalse("Map should not be equal when values differ", map.equals(differentValue));

        // 5. Not equal to a map with a different size
        Map<String, Integer> extraEntry = new HashMap<>();
        extraEntry.put("a", 1);
        extraEntry.put("b", 2);
        extraEntry.put("c", 3);
        assertFalse("Map should not be equal when sizes differ", map.equals(extraEntry));

        // 6. Not equal to a non‑Map object
        Object notAMap = new Object();
        assertFalse("Map should not be equal to an object that is not a Map", map.equals(notAMap));

        // 7. Not equal to null
        assertFalse("Map should not be equal to null", map.equals(null));
    }
}
