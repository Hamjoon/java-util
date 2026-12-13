package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import java.util.Map;
import java.util.HashMap;
import static org.junit.Assert.*;

public class CompactMap_getNewMap_21_SBDTest {

    /**
     * Subclass of CompactMap that makes the protected getNewMap() method public for testing.
     */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {
        public Map<K, V> exposedGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange
        TestCompactMap<String, String> compactMap = new TestCompactMap<>();

        // Act
        Map<String, String> map1 = compactMap.exposedGetNewMap();
        Map<String, String> map2 = compactMap.exposedGetNewMap();

        // Assert: map instances are created, non‑null, empty and distinct
        assertNotNull("First map should not be null", map1);
        assertNotNull("Second map should not be null", map2);
        assertTrue("First map should be empty", map1.isEmpty());
        assertTrue("Second map should be empty", map2.isEmpty());
        assertNotSame("Each call should return a new map instance", map1, map2);
        assertEquals("First map should have size 0", 0, map1.size());
        assertEquals("Second map should have size 0", 0, map2.size());

        // Assert: default implementation returns a HashMap
        assertTrue("Default map should be a HashMap", map1 instanceof HashMap);

        // Additional sanity check: modifications to one map do not affect the other
        map1.put("key", "value");
        assertEquals("First map should contain the added entry", 1, map1.size());
        assertEquals("Second map should remain unchanged", 0, map2.size());
    }
}
