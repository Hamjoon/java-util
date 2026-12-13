package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit test for {@link AbstractConcurrentNullSafeMap#clear()}.
 *
 * The original test tried to use a concrete implementation named {@code ConcurrentNullSafeMap},
 * which does not exist in the current source tree.  To keep the test self‑contained and still
 * exercise the abstract map’s behaviour we create a minimal concrete subclass inside the
 * test file.  The subclass does not add any new behaviour – it simply inherits the full
 * implementation from {@code AbstractConcurrentNullSafeMap}.  This is sufficient because
 * the abstract class already provides a complete, functional {@code Map} implementation.
 */
public class AbstractConcurrentNullSafeMap_clear_13_SUTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}.
     * No additional behaviour is required – the abstract class already implements
     * all {@code Map} methods.  The class exists solely so that we can instantiate
     * the map in the test.
     */
    private static class SimpleConcurrentNullSafeMap<K, V>
            extends AbstractConcurrentNullSafeMap<K, V> {
        // The abstract class supplies a no‑arg constructor; we simply expose it.
        public SimpleConcurrentNullSafeMap() {
            super();
        }
    }

    @Test
    public void testClear() {
        // Arrange: create a concrete instance of the abstract map and populate it
        AbstractConcurrentNullSafeMap<String, Integer> map = new SimpleConcurrentNullSafeMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Pre‑condition checks
        assertEquals("Map should contain three entries before clear", 3, map.size());
        assertFalse("Map should not be empty before clear", map.isEmpty());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // Act: clear the map
        map.clear();

        // Assert: map is empty and all previous keys return null
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertEquals("Size should be zero after clear", 0, map.size());
        assertNull("Key 'one' should return null after clear", map.get("one"));
        assertNull("Key 'two' should return null after clear", map.get("two"));
        assertNull("Key 'three' should return null after clear", map.get("three"));

        // Act again: clear an already empty map (should be a no‑op and not throw)
        map.clear();

        // Assert: still empty
        assertTrue("Map should remain empty after second clear", map.isEmpty());
        assertEquals("Size should remain zero after second clear", 0, map.size());
    }
}
