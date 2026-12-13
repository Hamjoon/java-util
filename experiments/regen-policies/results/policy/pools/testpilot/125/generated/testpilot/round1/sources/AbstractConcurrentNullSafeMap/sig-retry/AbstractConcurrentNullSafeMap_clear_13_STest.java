package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Fixed test for {@link AbstractConcurrentNullSafeMap#clear()}.
 * <p>
 * The original test referenced a non‑existent {@code ConcurrentNullSafeHashMap}
 * implementation.  To keep the test self‑contained we provide a minimal concrete
 * subclass of {@code AbstractConcurrentNullSafeMap} that uses a standard
 * {@link ConcurrentHashMap} as the backing store.
 */
public class AbstractConcurrentNullSafeMap_clear_13_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates to a {@link ConcurrentHashMap}.  This is sufficient for
     * exercising the {@code clear()} behaviour required by the test.
     */
    private static class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        public TestConcurrentNullSafeMap() {
            super();
        }

        @Override
        protected Map<K, V> newMap() {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testClear() {
        // Use the concrete test implementation of the abstract map
        AbstractConcurrentNullSafeMap<String, Integer> map = new TestConcurrentNullSafeMap<>();

        // Populate the map with a few entries
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify the map contains the expected entries
        assertEquals("Map should contain three entries before clear", 3, map.size());
        assertTrue("Map should contain key 'one'", map.containsKey("one"));
        assertTrue("Map should contain key 'two'", map.containsKey("two"));
        assertTrue("Map should contain key 'three'", map.containsKey("three"));
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // Clear the map
        map.clear();

        // After clear the map must be empty and all look‑ups must return null
        assertEquals("Map should be empty after clear", 0, map.size());
        assertTrue("Map should report empty after clear", map.isEmpty());
        assertNull("Lookup after clear should return null for former key 'one'", map.get("one"));
        assertNull("Lookup after clear should return null for former key 'two'", map.get("two"));
        assertNull("Lookup after clear should return null for former key 'three'", map.get("three"));

        // Calling clear on an already empty map must be a no‑op and must not throw
        map.clear();
        assertEquals("Map should remain empty after second clear", 0, map.size());
        assertTrue("Map should still report empty after second clear", map.isEmpty());
    }
}
