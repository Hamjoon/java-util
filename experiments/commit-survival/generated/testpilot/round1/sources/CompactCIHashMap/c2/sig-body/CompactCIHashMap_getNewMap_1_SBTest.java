package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashMap;
import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class CompactCIHashMap_getNewMap_1_SBTest {

    /**
     * Subclass that makes the protected getNewMap() method visible for testing.
     */
    private static class TestableCompactCIHashMap extends CompactCIHashMap<String, Integer> {
        public TestableCompactCIHashMap() {
            super();
        }

        @SuppressWarnings("unchecked")
        public Map<String, Integer> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        TestableCompactCIHashMap map = new TestableCompactCIHashMap();

        // First call – obtain a new map instance
        Map<String, Integer> newMap1 = map.exposeGetNewMap();

        // Verify the concrete type is CaseInsensitiveMap
        assertTrue("Returned map should be a CaseInsensitiveMap",
                newMap1 instanceof CaseInsensitiveMap);

        // Verify the map is initially empty
        assertTrue("Returned map should be empty", newMap1.isEmpty());

        // Verify case‑insensitive behaviour
        newMap1.put("Foo", 42);
        assertEquals("Map should retrieve value case‑insensitively",
                Integer.valueOf(42), newMap1.get("foo"));
        assertEquals("Map size should be 1 after one insertion", 1, newMap1.size());

        // Second call – should produce a different (fresh) map instance
        Map<String, Integer> newMap2 = map.exposeGetNewMap();
        assertNotSame("Each call to getNewMap() should return a new map instance",
                newMap1, newMap2);
        assertTrue("Second map should also be empty initially", newMap2.isEmpty());
    }
}
