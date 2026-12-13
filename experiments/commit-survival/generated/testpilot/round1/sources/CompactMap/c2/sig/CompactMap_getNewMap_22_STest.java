package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactMap}.
 * The method is accessed via a concrete subclass that exposes it as a public method.
 */
public class CompactMap_getNewMap_22_STest {

    /**
     * Simple concrete subclass that makes {@code getNewMap()} visible for testing.
     */
    private static class ExposedCompactMap<K, V> extends CompactMap<K, V> {
        public Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange: create an instance of the subclass
        ExposedCompactMap<String, Integer> map = new ExposedCompactMap<>();

        // Act: obtain two new maps from the protected method
        Map<String, Integer> first = map.exposeGetNewMap();
        Map<String, Integer> second = map.exposeGetNewMap();

        // Assert: both maps are non‑null
        assertNotNull("First map should not be null", first);
        assertNotNull("Second map should not be null", second);

        // Assert: each call returns a fresh, empty map
        assertTrue("First map should be empty", first.isEmpty());
        assertTrue("Second map should be empty", second.isEmpty());

        // Assert: the two maps are distinct instances
        assertNotSame("Each call should return a new map instance", first, second);

        // Assert: the concrete type is a HashMap (the default implementation used by CompactMap)
        assertTrue("Returned map should be a HashMap", first instanceof HashMap);
        assertTrue("Returned map should be a HashMap", second instanceof HashMap);

        // Additional sanity check: modifications to one map do not affect the other
        first.put("key", 42);
        assertEquals("First map should contain the inserted entry", Integer.valueOf(42), first.get("key"));
        assertFalse("Second map must remain unchanged", second.containsKey("key"));
    }
}
