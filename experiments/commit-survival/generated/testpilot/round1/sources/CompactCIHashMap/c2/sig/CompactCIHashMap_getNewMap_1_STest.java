package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactCIHashMap}.
 * The method is accessed via a concrete subclass that exposes it publicly.
 */
public class CompactCIHashMap_getNewMap_1_STest {

    /**
     * Simple concrete subclass that makes {@code getNewMap()} visible for testing.
     */
    private static class TestableCompactCIHashMap<K, V> extends CompactCIHashMap<K, V> {
        /**
         * Exposes the protected {@code getNewMap()} method.
         *
         * @return a fresh, empty {@link Map} instance used internally by the map.
         */
        public Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange: create a testable instance
        TestableCompactCIHashMap<String, Integer> map = new TestableCompactCIHashMap<>();

        // Act: obtain two fresh maps
        Map<String, Integer> first = map.exposeGetNewMap();
        Map<String, Integer> second = map.exposeGetNewMap();

        // Assert: both maps are non‑null
        assertNotNull("First map should not be null", first);
        assertNotNull("Second map should not be null", second);

        // Assert: both maps are empty initially
        assertTrue("First map should be empty", first.isEmpty());
        assertTrue("Second map should be empty", second.isEmpty());

        // Assert: the two calls return distinct map instances
        assertNotSame("Each call should return a new map instance", first, second);

        // Additional sanity check: mutating one map does not affect the other
        first.put("key", 42);
        assertEquals("First map should contain the inserted entry", Integer.valueOf(42), first.get("key"));
        assertTrue("Second map must remain empty after mutating the first", second.isEmpty());
    }
}
