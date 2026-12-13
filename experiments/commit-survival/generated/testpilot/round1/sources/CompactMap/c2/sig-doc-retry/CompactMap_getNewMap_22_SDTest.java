package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactMap}.
 */
public class CompactMap_getNewMap_22_SDTest {

    @Test
    public void testGetNewMap() throws Exception {
        // Create a CompactMap (the constructor does not require a size argument)
        CompactMap<String, Integer> original = new CompactMap<>();

        // Use an anonymous subclass to expose the protected getNewMap() method
        CompactMap<String, Integer> accessor = new CompactMap<String, Integer>() {
            public Map<String, Integer> exposeGetNewMap() {
                return super.getNewMap();
            }
        };

        // Invoke the exposed method
        Map<String, Integer> newMap = accessor.exposeGetNewMap();

        // Verify that the returned map is a fresh, empty instance
        assertNotNull("getNewMap() returned null", newMap);
        assertTrue("The map returned by getNewMap() should be empty", newMap.isEmpty());

        // Changes to the returned map must not affect the original CompactMap
        newMap.put("testKey", 123);
        assertFalse("Original CompactMap should not contain entries added to the map returned by getNewMap()",
                original.containsKey("testKey"));
        assertEquals("Returned map should contain the inserted entry",
                Integer.valueOf(123), newMap.get("testKey"));
    }
}
