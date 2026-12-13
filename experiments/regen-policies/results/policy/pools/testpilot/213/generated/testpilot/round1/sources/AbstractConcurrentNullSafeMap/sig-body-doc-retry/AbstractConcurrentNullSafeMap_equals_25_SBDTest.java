package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code equals(Object)} implementation of {@link AbstractConcurrentNullSafeMap}.
 *
 * This version provides its own minimal concrete implementation of
 * {@link AbstractConcurrentNullSafeMap} because the original concrete class
 * {@code ConcurrentNullSafeHashMap} is not available in the compilation class‑path.
 */
public class AbstractConcurrentNullSafeMap_equals_25_SBDTest {

    /**
     * A tiny concrete map that extends {@link AbstractConcurrentNullSafeMap}.
     * It simply delegates all operations to an internal {@link HashMap}.
     * Only {@link #entrySet()} needs to be supplied because the abstract
     * superclass implements the rest of the {@link Map} contract.
     */
    private static class SimpleConcurrentNullSafeHashMap<K, V>
            extends AbstractConcurrentNullSafeMap<K, V>
    {
        private final Map<K, V> delegate = new HashMap<>();

        @Override
        public V put(K key, V value) {
            return delegate.put(key, value);
        }

        @Override
        public V get(Object key) {
            return delegate.get(key);
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return delegate.entrySet();
        }

        // The remaining Map methods (size, containsKey, etc.) are already
        // correctly handled by AbstractConcurrentNullSafeMap using the
        // implementations above, so no further overrides are required.
    }

    @Test
    public void testEquals() {
        // Create a concrete instance of the abstract map.
        AbstractConcurrentNullSafeMap<String, Integer> map = new SimpleConcurrentNullSafeHashMap<>();
        map.put("x", 10);
        map.put("y", 20);

        // 1. Reflexivity – a map must be equal to itself.
        assertTrue("Map should be equal to itself", map.equals(map));

        // 2. Equality with another map that has the same key‑value pairs.
        Map<String, Integer> same = new HashMap<>();
        same.put("x", 10);
        same.put("y", 20);
        assertTrue("Map should be equal to another map with identical entries", map.equals(same));

        // 3. Inequality when the other map contains an extra entry.
        same.put("z", 30);
        assertFalse("Map should not be equal to a map with a different size", map.equals(same));

        // 4. Inequality with an object that is not a Map.
        assertFalse("Map should not be equal to a non‑map object", map.equals("some string"));

        // 5. Proper handling of null values.
        map.put("z", null);
        same.remove("z");
        same.put("z", null);
        assertTrue("Map should correctly handle null values during equality check", map.equals(same));
    }
}
