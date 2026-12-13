package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#isEmpty()}.
 */
public class AbstractConcurrentNullSafeMap_isEmpty_6_SUTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates to a {@link ConcurrentHashMap}.
     */
    private static class SimpleConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        private final ConcurrentMap<K, V> delegate = new ConcurrentHashMap<>();

        @Override
        protected ConcurrentMap<K, V> getDelegate() {
            return delegate;
        }
    }

    @Test
    public void testIsEmpty() {
        SimpleConcurrentNullSafeMap<String, Integer> map = new SimpleConcurrentNullSafeMap<>();

        // 1. freshly created map must be empty
        assertTrue("Map should be empty immediately after construction", map.isEmpty());

        // 2. after adding an entry, map must report non‑empty
        map.put("one", 1);
        assertFalse("Map should not be empty after a put()", map.isEmpty());

        // 3. after removing the entry, map must be empty again
        map.remove("one");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());

        // 4. bulk operations – add several entries then clear
        map.put("a", 10);
        map.put("b", 20);
        map.put("c", 30);
        assertFalse("Map should not be empty after multiple puts", map.isEmpty());

        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
    }
}
