package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_getNewMap_22_SBTest {

    /**
     * Subclass that makes the protected {@code getNewMap()} method visible for testing.
     */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {
        @Override
        public Map<K, V> getNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange – create an instance of the test subclass
        TestCompactMap<String, Integer> compactMap = new TestCompactMap<>();

        // Act – obtain two fresh maps from the protected method
        Map<String, Integer> mapA = compactMap.getNewMap();
        Map<String, Integer> mapB = compactMap.getNewMap();

        // Assert – both maps are non‑null, empty, distinct and are HashMap instances
        assertNotNull("First map should not be null", mapA);
        assertNotNull("Second map should not be null", mapB);
        assertTrue("First map should be a HashMap", mapA instanceof HashMap);
        assertTrue("Second map should be a HashMap", mapB instanceof HashMap);
        assertTrue("First map should be empty", mapA.isEmpty());
        assertTrue("Second map should be empty", mapB.isEmpty());
        assertNotSame("Each call should return a new map instance", mapA, mapB);

        // Additional sanity check – modifications to one map must not affect the other
        mapA.put("key", 42);
        assertEquals("First map should contain the inserted entry", 1, mapA.size());
        assertEquals("Second map must remain unchanged", 0, mapB.size());
    }
}
