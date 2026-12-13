package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactCIHashMap}.
 * The method is accessed via a simple subclass that exposes it publicly.
 */
public class CompactCIHashMap_getNewMap_1_STest {

    /** Simple subclass that makes the protected method visible for testing. */
    private static class ExposedMap<K, V> extends CompactCIHashMap<K, V> {
        public Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Create an instance of the exposed subclass.
        ExposedMap<String, String> map = new ExposedMap<>();

        // Populate the original map with a couple of entries.
        map.put("One", "1");
        map.put("Two", "2");

        // Obtain a fresh map via the protected method.
        Map<String, String> fresh = map.exposeGetNewMap();

        // The returned map must be non‑null and initially empty.
        assertNotNull("getNewMap() should not return null", fresh);
        assertTrue("The new map should be empty", fresh.isEmpty());

        // A second call must return a different instance (no shared state).
        Map<String, String> fresh2 = map.exposeGetNewMap();
        assertNotSame("Each call to getNewMap() should return a new instance", fresh, fresh2);

        // Modifying the fresh map must not affect the original CompactCIHashMap.
        fresh.put("Three", "3");
        assertFalse("Original map must not contain the entry added to the fresh map",
                map.containsKey("Three"));
        assertEquals("Original map size must remain unchanged", 2, map.size());

        // Likewise, modifications to the original map must not appear in the fresh map.
        map.put("Four", "4");
        assertFalse("Fresh map must not see entries added to the original map after creation",
                fresh.containsKey("Four"));
        assertEquals("Fresh map size must remain unchanged", 1, fresh.size());
    }
}
