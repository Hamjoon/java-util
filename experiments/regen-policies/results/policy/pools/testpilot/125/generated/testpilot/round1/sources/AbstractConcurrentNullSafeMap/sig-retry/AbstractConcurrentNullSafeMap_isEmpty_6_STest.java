package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#isEmpty()}.
 */
public class AbstractConcurrentNullSafeMap_isEmpty_6_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates all operations to a {@link ConcurrentHashMap}.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        public TestMap() {
            super(new ConcurrentHashMap<>());
        }

        @Override
        protected K nullSafeKey(K key) {
            // No special null‑handling for the test – just return the key.
            return key;
        }

        @Override
        protected V nullSafeValue(V value) {
            // No special null‑handling for the test – just return the value.
            return value;
        }
    }

    @Test
    public void testIsEmpty() {
        TestMap<String, Integer> map = new TestMap<>();

        // Initially the map must be empty.
        assertTrue("Map should be empty right after construction", map.isEmpty());

        // After adding an entry it must report non‑empty.
        map.put("one", 1);
        assertFalse("Map should not be empty after a put()", map.isEmpty());

        // Removing the entry brings the map back to empty.
        map.remove("one");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());

        // Adding several entries and clearing them all.
        map.put("a", 10);
        map.put("b", 20);
        map.put("c", 30);
        assertFalse("Map should not be empty after multiple puts()", map.isEmpty());

        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
    }
}
