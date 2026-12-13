package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#isEmpty()}.
 */
public class AbstractConcurrentNullSafeMap_isEmpty_6_SBTest {

    /**
     * Simple concrete implementation of the abstract class so that we can exercise the
     * {@code isEmpty()} method. The abstract class already provides all Map operations,
     * we only need a concrete type to instantiate.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        /**
         * The abstract class does not provide a no‑arg constructor; it requires a
         * {@code ConcurrentMap<Object,Object>} to back the implementation.  We satisfy
         * that requirement by supplying a fresh {@link ConcurrentHashMap}.
         */
        public TestMap() {
            super(new ConcurrentHashMap<>()); // works because the constructor expects a raw ConcurrentMap
        }
    }

    @Test
    public void testIsEmpty() {
        // Create an empty map and verify that isEmpty() reports true
        TestMap<String, Integer> map = new TestMap<>();
        assertTrue("Map should be empty immediately after construction", map.isEmpty());

        // Add an entry and verify that isEmpty() reports false
        map.put("one", 1);
        assertFalse("Map should not be empty after adding an element", map.isEmpty());

        // Remove the entry and verify that isEmpty() reports true again
        map.remove("one");
        assertTrue("Map should be empty after removing the only element", map.isEmpty());

        // Add two entries, remove one, still not empty
        map.put("a", 10);
        map.put("b", 20);
        map.remove("a");
        assertFalse("Map should not be empty when at least one entry remains", map.isEmpty());

        // Clear the map and verify emptiness
        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
    }
}
