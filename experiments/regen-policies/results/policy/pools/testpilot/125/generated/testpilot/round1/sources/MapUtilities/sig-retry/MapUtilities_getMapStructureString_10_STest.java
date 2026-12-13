package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#getMapStructureString(Map)}.
 */
public class MapUtilities_getMapStructureString_10_STest {

    @Test
    public void testGetMapStructureString_returnsImplementationName() {
        // Build a simple map – the actual contents are irrelevant for the current
        // implementation of getMapStructureString, which only returns the map's class name.
        Map<String, Object> map = new HashMap<>();
        map.put("key", "value");

        // Invoke the method under test
        String result = MapUtilities.getMapStructureString(map);

        // The result should never be null
        assertNotNull("Result should never be null", result);

        // The current implementation returns the fully‑qualified class name of the map
        assertEquals("Result should be the map implementation name",
                HashMap.class.getName(), result);
    }
}
